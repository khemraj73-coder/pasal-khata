package io.github.khemraj73coder.pasalkhata.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.time.LocalDateTime

private data class Party(val id:Long,val name:String,val phone:String,val kind:String,val balance:Long)
private data class Tx(val type:String,val paisa:Long,val note:String,val date:String)
private class Store {
 private val dir=Path.of(System.getProperty("user.home"),"AppData","Roaming","PasalKhata")
 private val file:Path
 init {
  Files.createDirectories(dir); file=dir.resolve("pasal-khata.db")
  db().use { c -> c.createStatement().use { s ->
   s.executeUpdate("CREATE TABLE IF NOT EXISTS parties(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT NOT NULL DEFAULT '',kind TEXT NOT NULL,created TEXT NOT NULL)")
   s.executeUpdate("CREATE TABLE IF NOT EXISTS entries(id INTEGER PRIMARY KEY AUTOINCREMENT,party_id INTEGER NOT NULL,amount_paisa INTEGER NOT NULL CHECK(amount_paisa>0),type TEXT NOT NULL,note TEXT NOT NULL DEFAULT '',created TEXT NOT NULL,FOREIGN KEY(party_id) REFERENCES parties(id))")
   s.execute("PRAGMA foreign_keys=ON")
  } }
 }
 private fun db()=DriverManager.getConnection("jdbc:sqlite:$file")
 fun parties():List<Party> = db().use { c -> c.prepareStatement("SELECT p.id,p.name,p.phone,p.kind,COALESCE(SUM(CASE WHEN e.type IN ('GAVE','PURCHASE') THEN e.amount_paisa ELSE -e.amount_paisa END),0) bal FROM parties p LEFT JOIN entries e ON e.party_id=p.id GROUP BY p.id ORDER BY p.name").use { q -> q.executeQuery().use { r -> buildList { while(r.next()) add(Party(r.getLong(1),r.getString(2),r.getString(3),r.getString(4),r.getLong(5))) } } } }
 fun addParty(n:String,p:String,k:String) { db().use { c -> c.prepareStatement("INSERT INTO parties(name,phone,kind,created) VALUES(?,?,?,?)").use { q -> q.setString(1,n.trim());q.setString(2,p.trim());q.setString(3,k);q.setString(4,LocalDateTime.now().toString());q.executeUpdate() } } }
 fun addTx(id:Long,a:Long,t:String,n:String) { require(a>0);db().use { c -> c.prepareStatement("INSERT INTO entries(party_id,amount_paisa,type,note,created) VALUES(?,?,?,?,?)").use { q -> q.setLong(1,id);q.setLong(2,a);q.setString(3,t);q.setString(4,n);q.setString(5,LocalDateTime.now().toString());q.executeUpdate() } } }
 fun tx(id:Long):List<Tx> = db().use { c -> c.prepareStatement("SELECT type,amount_paisa,note,created FROM entries WHERE party_id=? ORDER BY id DESC LIMIT 250").use { q -> q.setLong(1,id);q.executeQuery().use { r -> buildList { while(r.next()) add(Tx(r.getString(1),r.getLong(2),r.getString(3),r.getString(4))) } } } }
 fun export() { val target=Path.of(System.getProperty("user.home"),"Desktop","pasal-khata-export.csv");Files.createDirectories(target.toAbsolutePath().parent);db().use { c -> c.createStatement().use { s -> s.executeQuery("SELECT p.name,p.phone,p.kind,e.type,e.amount_paisa,e.note,e.created FROM entries e JOIN parties p ON p.id=e.party_id ORDER BY e.id").use { r -> Files.newBufferedWriter(target).use { w -> w.appendLine("Party,Phone,Kind,Type,AmountPaisa,Note,Date");while(r.next()) { val row=(1..7).map { "\"" + (r.getString(it)?: "").replace("\"","\"\"") + "\"" };w.appendLine(row.joinToString(",")) } } } } } }
}
internal fun cash(p:Long):String {
 val n=kotlin.math.abs(p);val rupees=(n/100).toString()
 val grouped=if(rupees.length<=3)rupees else { val tail=rupees.takeLast(3);var head=rupees.dropLast(3);val groups=mutableListOf<String>();while(head.length>2){groups.add(0,head.takeLast(2));head=head.dropLast(2)};if(head.isNotEmpty())groups.add(0,head);(groups+tail).joinToString(",") }
 return (if(p<0)"−" else "")+"रु. "+grouped+"."+ (n%100).toString().padStart(2,'0')
}
internal fun paisa(s:String):Long {
 val clean=s.trim().replace(",","");val negative=clean.startsWith("-");val body=clean.removePrefix("-").removePrefix("+");val x=body.split(".")
 require(x.size<=2){"रकम सही ढाँचामा लेख्नुहोस्"}
 val ru=x[0].ifBlank{"0"}.toLong();val decimals=x.getOrNull(1)?:""
 require(decimals.length<=2&&decimals.all{it.isDigit()}){"रकममा बढीमा दुई दशमलव अंक राख्नुहोस्"}
 val value=Math.addExact(Math.multiplyExact(ru,100),decimals.padEnd(2,'0').toLong())
 return if(negative)-value else value
}

fun main()=application {
 val store=remember{Store()};val features=remember{DesktopFeatures()};var showBusiness by remember{mutableStateOf(false)};var unlocked by remember{mutableStateOf(!features.hasAppPassword())};var loginPassword by remember{mutableStateOf("")};var list by remember{mutableStateOf(store.parties())};var chosen by remember{mutableStateOf<Party?>(null)}
 var name by remember{mutableStateOf("")};var phone by remember{mutableStateOf("")};var kind by remember{mutableStateOf("CUSTOMER")}
 var amount by remember{mutableStateOf("")};var note by remember{mutableStateOf("")};var txType by remember{mutableStateOf("GAVE")};var msg by remember{mutableStateOf("")};var revision by remember{mutableIntStateOf(0)}
 fun refresh(){list=store.parties();chosen=chosen?.let{old->list.find{it.id==old.id}};revision++}
 Window(onCloseRequest=::exitApplication,title="पसल खाता · Pasal Khata") {
  MaterialTheme {
   if(!unlocked) {
    Column(Modifier.fillMaxSize().padding(32.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
     Text("पसल खाता लक गरिएको छ",style=MaterialTheme.typography.headlineMedium)
     OutlinedTextField(loginPassword,{loginPassword=it},label={Text("App Lock पासवर्ड")},singleLine=true)
     Button(onClick={if(features.verifyAppPassword(loginPassword)){unlocked=true;loginPassword="";msg=""}else msg="पासवर्ड मिलेन"}) { Text("Unlock") }
     if(msg.isNotBlank()) Text(msg,color=MaterialTheme.colorScheme.error)
    }
   } else {
   Row(Modifier.fillMaxSize().padding(18.dp),horizontalArrangement=Arrangement.spacedBy(18.dp)) {
    Column(Modifier.width(310.dp).fillMaxHeight()) {
     Text("पसल खाता",style=MaterialTheme.typography.headlineMedium);Text("अफलाइन पसल व्यवस्थापन")
     Spacer(Modifier.height(12.dp));Text("नयाँ खाता",style=MaterialTheme.typography.titleMedium)
     OutlinedTextField(name,{name=it},label={Text("नाम")},singleLine=true,modifier=Modifier.fillMaxWidth())
     OutlinedTextField(phone,{phone=it},label={Text("फोन")},singleLine=true,modifier=Modifier.fillMaxWidth())
     Row { FilterChip(kind=="CUSTOMER",{kind="CUSTOMER"},label={Text("ग्राहक")});Spacer(Modifier.width(8.dp));FilterChip(kind=="SUPPLIER",{kind="SUPPLIER"},label={Text("सप्लायर")}) }
     Button(onClick={runCatching{require(name.isNotBlank()){"नाम लेख्नुहोस्"};store.addParty(name,phone,kind);name="";phone="";refresh();msg="खाता सुरक्षित भयो"}.onFailure{msg=it.message?:"त्रुटि"}},modifier=Modifier.fillMaxWidth()){Text("खाता थप्नुहोस्")}
     Spacer(Modifier.height(12.dp));Text("ग्राहक तथा सप्लायर",style=MaterialTheme.typography.titleMedium)
     LazyColumn { items(list,key={it.id}) { p -> ElevatedCard(onClick={chosen=p},modifier=Modifier.fillMaxWidth().padding(bottom=6.dp)) { Column(Modifier.padding(10.dp)) { Text(p.name,style=MaterialTheme.typography.titleMedium);Text(if(p.kind=="CUSTOMER")"ग्राहक" else "सप्लायर");Text(cash(p.balance)) } } } }
    }
    VerticalDivider()
    Column(Modifier.weight(1f).fillMaxHeight()) {
     Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) { Text("खाता विवरण",style=MaterialTheme.typography.headlineSmall);Spacer(Modifier.weight(1f));Button(onClick={showBusiness=true}){Text("व्यवसाय व्यवस्थापन")};OutlinedButton(onClick={if(features.hasAppPassword()){unlocked=false;showBusiness=false}else msg="पहिले App Lock पासवर्ड सेट गर्नुहोस्"}){Text("Lock")} }
     if(chosen==null) { Spacer(Modifier.height(20.dp));Text("खाता छान्नुहोस् वा नयाँ खाता थप्नुहोस्।");Text("तपाईंको डाटा यस कम्प्युटरमै सुरक्षित रहन्छ।") }
     else {
      Text(chosen!!.name,style=MaterialTheme.typography.titleLarge);Text("बाँकी: "+cash(chosen!!.balance),style=MaterialTheme.typography.titleMedium)
      Spacer(Modifier.height(12.dp));Text("कारोबार थप्नुहोस्",style=MaterialTheme.typography.titleMedium)
      val choices=if(chosen!!.kind=="CUSTOMER")listOf("GAVE" to "दिएको","GOT" to "पाएको") else listOf("PURCHASE" to "खरिद","PAYMENT" to "भुक्तानी")
      Row { choices.forEach{(v,l)->FilterChip(txType==v,{txType=v},label={Text(l)});Spacer(Modifier.width(8.dp))} }
      OutlinedTextField(amount,{amount=it},label={Text("रकम (रु.)")},singleLine=true)
      OutlinedTextField(note,{note=it},label={Text("कैफियत")},singleLine=true,modifier=Modifier.fillMaxWidth())
      Button(onClick={runCatching { store.addTx(chosen!!.id,paisa(amount),txType,note);amount="";note="";refresh();msg="कारोबार सुरक्षित भयो" }.onFailure { msg=it.message?:"रकम जाँच गर्नुहोस्" }}) { Text("सुरक्षित गर्नुहोस्") }
      key(revision) { LazyColumn(Modifier.weight(1f)) { items(store.tx(chosen!!.id)){t->ListItem(headlineContent={Text("${t.type} · ${cash(t.paisa)}")},supportingContent={Text(listOf(t.note,t.date.replace('T',' ')).filter{it.isNotBlank()}.joinToString(" · "))});HorizontalDivider()} } }
     }
     Spacer(Modifier.weight(1f));Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton(onClick={refresh()}){Text("Refresh")};OutlinedButton(onClick={runCatching { store.export();msg="Desktop मा CSV export भयो" }.onFailure { msg=it.message?:"Export असफल" }}) { Text("CSV Export") }}
     if(msg.isNotBlank())Text(msg,color=MaterialTheme.colorScheme.primary)
     Text("स्थानीय डाटाबेस: %APPDATA%\\PasalKhata\\pasal-khata.db",style=MaterialTheme.typography.labelSmall)
    }
   }
   }
  }
 }
 if(showBusiness) Window(onCloseRequest={showBusiness=false},title="Pasal Khata · Business Management") { MaterialTheme { BusinessPanel(features) } }
}