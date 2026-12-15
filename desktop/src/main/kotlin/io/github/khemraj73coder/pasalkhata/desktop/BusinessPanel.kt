package io.github.khemraj73coder.pasalkhata.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.nio.file.Path

@Composable
fun BusinessPanel(store:DesktopFeatures) {
 var tab by remember { mutableStateOf("STOCK") }
 val scope= rememberCoroutineScope()
 var products by remember { mutableStateOf(emptyList<ProductRow>()) }
 var cashRows by remember { mutableStateOf(emptyList<CashRow>()) }
 var auditRows by remember { mutableStateOf(emptyList<String>()) }
 var summary by remember { mutableStateOf(BusinessSummary(0,0,0,0,0)) }
 var loading by remember { mutableStateOf(true) }
 var name by remember { mutableStateOf("") };var sku by remember { mutableStateOf("") }
 var qty by remember { mutableStateOf("1") };var price by remember { mutableStateOf("") }
 var customer by remember { mutableStateOf("") };var selectedProduct by remember { mutableStateOf<Long?>(null) }
 var cashAmount by remember { mutableStateOf("") };var category by remember { mutableStateOf("") };var note by remember { mutableStateOf("") }
 var bsDate by remember { mutableStateOf(BikramSambat.devanagari(BikramSambat.today().toString())) };var direction by remember { mutableStateOf("IN") }
 var password by remember { mutableStateOf("") };var backupPath by remember { mutableStateOf(Path.of(System.getProperty("user.home"),"Desktop","pasal-khata-backup.pkb").toString()) }
 var message by remember { mutableStateOf("") }
 fun refresh(){
  scope.launch {
   loading=true
   runCatching { withContext(Dispatchers.IO) {
    val snapshot=Triple(store.products(),store.cashRows(),store.summary())
    snapshot to store.auditRows()
   } }.onSuccess { (snapshot,logs)->
    products=snapshot.first;cashRows=snapshot.second;summary=snapshot.third;auditRows=logs
   }.onFailure { message=it.message?: "डाटा लोड भएन" }
   loading=false
  }
 }
 LaunchedEffect(store) { refresh() }
 Column(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Text("व्यवसाय व्यवस्थापन",style=MaterialTheme.typography.headlineMedium)
  if(loading) LinearProgressIndicator(Modifier.fillMaxWidth())
  Text("बिक्री, स्टक, नगद, प्रतिवेदन र डाटा सुरक्षा · वि.सं. मिति",color=MaterialTheme.colorScheme.primary)
  ScrollableTabRow(selectedTabIndex=listOf("STOCK","SALES","CASH","REPORT","SECURITY","AUDIT").indexOf(tab)) {
   listOf("STOCK" to "स्टक","SALES" to "बिक्री","CASH" to "नगद","REPORT" to "रिपोर्ट","SECURITY" to "Backup / Lock","AUDIT" to "Audit / Undo").forEach{(key,label)->Tab(selected=tab==key,onClick={tab=key},text={Text(label)})}
  }
  when(tab) {
   "STOCK" -> {
    Text("सामान / Inventory",style=MaterialTheme.typography.titleLarge)
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
     OutlinedTextField(name,{name=it},label={Text("सामानको नाम")},modifier=Modifier.weight(2f))
     OutlinedTextField(sku,{sku=it},label={Text("SKU")},modifier=Modifier.weight(1f))
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
     OutlinedTextField(qty,{qty=it},label={Text("प्रारम्भिक Qty")},modifier=Modifier.weight(1f))
     OutlinedTextField(price,{price=it},label={Text("प्रति एकाइ रु.")},modifier=Modifier.weight(1f))
     Button(onClick={runCatching{store.addProduct(name,sku,qty.toLong(),paisa(price));name="";sku="";refresh();message="सामान थपियो"}.onFailure{message=it.message?:"जाँच गर्नुहोस्"}}) { Text("थप्नुहोस्")}
    }
    LazyColumn(Modifier.weight(1f)){items(products,key={it.id}){p->ListItem(headlineContent={Text(p.name)},supportingContent={Text("SKU: ${p.sku} · स्टक: ${p.quantity} · मूल्य: ${cash(p.pricePaisa)}")})}}
   }
   "SALES" -> {
    Text("नयाँ बिक्री",style=MaterialTheme.typography.titleLarge)
    OutlinedTextField(customer,{customer=it},label={Text("ग्राहकको नाम")},modifier=Modifier.fillMaxWidth())
    var productMenu by remember { mutableStateOf(false) }
    Box {
     OutlinedButton(onClick={productMenu=true}){Text(products.find{it.id==selectedProduct}?.name ?: "सामान छान्नुहोस्")}
     DropdownMenu(expanded=productMenu,onDismissRequest={productMenu=false}){products.forEach{p->DropdownMenuItem(text={Text("${p.name} (स्टक ${p.quantity})")},onClick={selectedProduct=p.id;productMenu=false;price=(p.pricePaisa/100.0).toString()})}}
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
     OutlinedTextField(qty,{qty=it},label={Text("परिमाण")},modifier=Modifier.weight(1f))
     OutlinedTextField(price,{price=it},label={Text("प्रति एकाइ रु.")},modifier=Modifier.weight(1f))
    }
    OutlinedTextField(bsDate,{bsDate=it},label={Text("वि.सं. मिति (YYYY-MM-DD)")},modifier=Modifier.fillMaxWidth())
    Button(onClick={runCatching{store.addSale(customer,selectedProduct?:error("सामान छान्नुहोस्"),qty.toLong(),paisa(price),bsDate);refresh();message="बिक्री सुरक्षित भयो"}.onFailure{message=it.message?:"बिक्री असफल"}}) { Text("बिक्री सुरक्षित गर्नुहोस्")}
    Text("हालको बिक्री: ${cash(summary.sales)}")
   }
   "CASH" -> {
    Text("Cashbook / नगद किताब",style=MaterialTheme.typography.titleLarge)
    Row { FilterChip(direction=="IN",{direction="IN"},label={Text("आम्दानी")});Spacer(Modifier.width(8.dp));FilterChip(direction=="OUT",{direction="OUT"},label={Text("खर्च")}) }
    OutlinedTextField(cashAmount,{cashAmount=it},label={Text("रकम रु.")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(category,{category=it},label={Text("शीर्षक / Category")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(note,{note=it},label={Text("कैफियत")},modifier=Modifier.fillMaxWidth())
    OutlinedTextField(bsDate,{bsDate=it},label={Text("वि.सं. मिति (स्वचालित आजको मिति)")},modifier=Modifier.fillMaxWidth())
    Button(onClick={runCatching{store.addCash(direction,paisa(cashAmount),category,note,bsDate);cashAmount="";refresh();message="नगद कारोबार सुरक्षित भयो"}.onFailure{message=it.message?:"रकम जाँच गर्नुहोस्"}}) { Text("नगद कारोबार थप्नुहोस्")}
    Text("आम्दानी: ${cash(summary.cashIn)}   खर्च: ${cash(summary.cashOut)}")
    LazyColumn(Modifier.weight(1f)){items(cashRows,key={it.id}){r->ListItem(headlineContent={Text("${if(r.direction=="IN")"आम्दानी" else "खर्च"} · ${cash(r.amount)}")},supportingContent={Text("${r.category} · ${r.bsDate} · ${r.note}")})}}
   }
   "REPORT" -> {
    Text("व्यवसाय रिपोर्ट",style=MaterialTheme.typography.titleLarge)
    listOf("कुल बिक्री" to cash(summary.sales),"नगद आम्दानी" to cash(summary.cashIn),"नगद खर्च" to cash(summary.cashOut),"स्टकको मूल्य" to cash(summary.stockValue),"सामानका प्रकार" to summary.stockItems.toString()).forEach{(k,v)->ListItem(headlineContent={Text(k)},trailingContent={Text(v)})}
    Button(onClick={runCatching{store.exportReportCsv(Path.of(System.getProperty("user.home"),"Desktop","pasal-khata-report.csv"));message="रिपोर्ट CSV export भयो"}.onFailure{message=it.message?:"Export असफल"}}) { Text("CSV रिपोर्ट Export")}
    Button(onClick={runCatching{store.exportSalesPdf(Path.of(System.getProperty("user.home"),"Desktop","pasal-khata-invoice.pdf"));message="पछिल्लो बिक्रीको PDF invoice Desktop मा बन्यो"}.onFailure{message=it.message?:"PDF export असफल"}}) { Text("पछिल्लो बिक्रीको PDF बिल")}
    Text("PDF मा Windows को Nirmala UI font उपलब्ध भए नेपाली अक्षर देखिन्छन्।")
   }
   "SECURITY" -> {
    Text("Backup / Restore र App Lock",style=MaterialTheme.typography.titleLarge)
    OutlinedTextField(password,{password=it},label={Text("पासवर्ड (कम्तीमा ८ अक्षर)")},modifier=Modifier.fillMaxWidth())
    Button(onClick={runCatching{store.setAppPassword(password);message="App Lock पासवर्ड सेट भयो"}.onFailure{message=it.message?:"पासवर्ड सेट भएन"}}) { Text("App Lock पासवर्ड सेट / परिवर्तन")}
    OutlinedTextField(backupPath,{backupPath=it},label={Text("Backup फाइल Path")},modifier=Modifier.fillMaxWidth())
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
     Button(onClick={runCatching{store.backupEncrypted(Path.of(backupPath),password);message="Encrypted backup सुरक्षित भयो"}.onFailure{message=it.message?:"Backup असफल"}}) { Text("Encrypted Backup")}
     OutlinedButton(onClick={runCatching{store.restoreEncrypted(Path.of(backupPath),password);refresh();message="Backup Restore भयो"}.onFailure{message=it.message?:"Restore असफल"}}) { Text("Restore")}
    }
    Text("Backup AES-GCM encryption र PBKDF2 पासवर्डबाट सुरक्षित हुन्छ। Restore गर्दा हालको डाटाबेस प्रतिस्थापन हुन्छ।")
   }
   "AUDIT" -> {
    Text("Audit Log / Undo",style=MaterialTheme.typography.titleLarge)
    Button(onClick={runCatching{message=store.undoLast();refresh()}.onFailure{message=it.message?:"Undo असफल"}}) { Text("पछिल्लो बिक्री / नगद कारोबार Undo")}
    LazyColumn(Modifier.weight(1f)){items(auditRows){Text(it,modifier=Modifier.padding(vertical=5.dp));HorizontalDivider()}}
   }
  }
  if(message.isNotBlank())Text(message,color=MaterialTheme.colorScheme.primary)
 }
}
