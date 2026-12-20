package io.github.khemraj73coder.pasalkhata.desktop

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.file.Files
import java.nio.file.Path
import java.security.SecureRandom
import java.sql.DriverManager
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDType0Font
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.font.Standard14Fonts

data class ProductRow(val id:Long,val name:String,val sku:String,val quantity:Long,val pricePaisa:Long)
data class CashRow(val id:Long,val direction:String,val amount:Long,val category:String,val note:String,val bsDate:String,val created:String)
data class BusinessSummary(val sales:Long,val cashIn:Long,val cashOut:Long,val stockItems:Long,val stockValue:Long)

class DesktopFeatures(private val database:Path = Path.of(System.getProperty("user.home"),"AppData","Roaming","PasalKhata","pasal-khata.db")) {
 init {
  Files.createDirectories(database.parent)
  connect().use { c -> c.createStatement().use { s ->
   s.execute("PRAGMA foreign_keys=ON")
   s.executeUpdate("CREATE TABLE IF NOT EXISTS products(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,sku TEXT NOT NULL DEFAULT '',quantity INTEGER NOT NULL DEFAULT 0 CHECK(quantity>=0),price_paisa INTEGER NOT NULL CHECK(price_paisa>=0),created TEXT NOT NULL)")
   s.executeUpdate("CREATE TABLE IF NOT EXISTS sales(id INTEGER PRIMARY KEY AUTOINCREMENT,invoice_no TEXT NOT NULL UNIQUE,customer TEXT NOT NULL,amount_paisa INTEGER NOT NULL,bs_date TEXT NOT NULL DEFAULT '',created TEXT NOT NULL,voided INTEGER NOT NULL DEFAULT 0)")
   s.executeUpdate("CREATE TABLE IF NOT EXISTS sale_items(id INTEGER PRIMARY KEY AUTOINCREMENT,sale_id INTEGER NOT NULL REFERENCES sales(id),product_id INTEGER NOT NULL REFERENCES products(id),quantity INTEGER NOT NULL,unit_paisa INTEGER NOT NULL,total_paisa INTEGER NOT NULL)")
   s.executeUpdate("CREATE TABLE IF NOT EXISTS cashbook(id INTEGER PRIMARY KEY AUTOINCREMENT,direction TEXT NOT NULL CHECK(direction IN ('IN','OUT')),amount_paisa INTEGER NOT NULL CHECK(amount_paisa>0),category TEXT NOT NULL,note TEXT NOT NULL DEFAULT '',bs_date TEXT NOT NULL DEFAULT '',created TEXT NOT NULL,voided INTEGER NOT NULL DEFAULT 0)")
   s.executeUpdate("CREATE TABLE IF NOT EXISTS audit_log(id INTEGER PRIMARY KEY AUTOINCREMENT,action TEXT NOT NULL,entity TEXT NOT NULL,entity_id INTEGER NOT NULL,detail TEXT NOT NULL,created TEXT NOT NULL,undone INTEGER NOT NULL DEFAULT 0)")
   s.executeUpdate("CREATE TABLE IF NOT EXISTS app_config(key TEXT PRIMARY KEY,value TEXT NOT NULL)")
   // Match the desktop's bounded list and summary queries without changing stored data.
   s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_products_name ON products(name)")
   s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_cashbook_active_recent ON cashbook(voided,id DESC)")
   s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_sales_active_recent ON sales(voided,id DESC)")
   s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_audit_recent ON audit_log(id DESC)")
  } }
 }
 private fun connect()=DriverManager.getConnection("jdbc:sqlite:$database").also { connection ->
  connection.createStatement().use { it.execute("PRAGMA busy_timeout=5000") }
  connection.createStatement().use { it.execute("PRAGMA foreign_keys=ON") }
 }
 private fun audit(c:java.sql.Connection,action:String,entity:String,id:Long,detail:String) {
  c.prepareStatement("INSERT INTO audit_log(action,entity,entity_id,detail,created) VALUES(?,?,?,?,?)").use { q -> q.setString(1,action);q.setString(2,entity);q.setLong(3,id);q.setString(4,detail);q.setString(5,LocalDateTime.now().toString());q.executeUpdate() }
 }
 fun products():List<ProductRow> = connect().use { c -> c.createStatement().use { s -> s.executeQuery("SELECT id,name,sku,quantity,price_paisa FROM products ORDER BY name").use { r -> buildList { while(r.next()) add(ProductRow(r.getLong(1),r.getString(2),r.getString(3),r.getLong(4),r.getLong(5))) } } } }
 fun addProduct(name:String,sku:String,qty:Long,price:Long) {
  require(name.isNotBlank() && qty>=0 && price>=0)
  connect().use { c -> c.autoCommit=false;try {
   val id=c.prepareStatement("INSERT INTO products(name,sku,quantity,price_paisa,created) VALUES(?,?,?,?,?)",java.sql.Statement.RETURN_GENERATED_KEYS).use { q -> q.setString(1,name.trim());q.setString(2,sku.trim());q.setLong(3,qty);q.setLong(4,price);q.setString(5,LocalDateTime.now().toString());q.executeUpdate();q.generatedKeys.use { it.next();it.getLong(1) } }
   audit(c,"CREATE","PRODUCT",id,"$name; qty=$qty");c.commit()
  } catch(e:Exception){c.rollback();throw e} }
 }
 fun addSale(customer:String,productId:Long,qty:Long,unitPrice:Long,bsDate:String):String {
  require(qty>0 && unitPrice>=0 && customer.isNotBlank())
  val validBsDate=BikramSambat.parse(bsDate.ifBlank { BikramSambat.today().toString() }).toString()
  val total=Math.multiplyExact(qty,unitPrice);val invoice="PK-"+LocalDate.now().toString().replace("-","")+"-"+(System.currentTimeMillis()%100000).toString().padStart(5,'0')
  connect().use { c -> c.autoCommit=false;try {
   val available=c.prepareStatement("SELECT quantity FROM products WHERE id=?").use { q -> q.setLong(1,productId);q.executeQuery().use { r -> require(r.next()){"सामान भेटिएन"};r.getLong(1) } }
   require(available>=qty){"स्टक पर्याप्त छैन"}
   val id=c.prepareStatement("INSERT INTO sales(invoice_no,customer,amount_paisa,bs_date,created) VALUES(?,?,?,?,?)",java.sql.Statement.RETURN_GENERATED_KEYS).use { q -> q.setString(1,invoice);q.setString(2,customer);q.setLong(3,total);q.setString(4,validBsDate);q.setString(5,LocalDateTime.now().toString());q.executeUpdate();q.generatedKeys.use{it.next();it.getLong(1)} }
   c.prepareStatement("INSERT INTO sale_items(sale_id,product_id,quantity,unit_paisa,total_paisa) VALUES(?,?,?,?,?)").use { q -> q.setLong(1,id);q.setLong(2,productId);q.setLong(3,qty);q.setLong(4,unitPrice);q.setLong(5,total);q.executeUpdate() }
   c.prepareStatement("UPDATE products SET quantity=quantity-? WHERE id=?").use { q -> q.setLong(1,qty);q.setLong(2,productId);q.executeUpdate() }
   audit(c,"CREATE","SALE",id,"$invoice; customer=$customer; total=$total; bs=$bsDate");c.commit()
  } catch(e:Exception){c.rollback();throw e} }
  return invoice
 }
 fun addCash(direction:String,amount:Long,category:String,note:String,bsDate:String) {
  require(direction in listOf("IN","OUT") && amount>0 && category.isNotBlank())
  val validBsDate=BikramSambat.parse(bsDate.ifBlank { BikramSambat.today().toString() }).toString()
  connect().use { c -> c.autoCommit=false;try {
   val id=c.prepareStatement("INSERT INTO cashbook(direction,amount_paisa,category,note,bs_date,created) VALUES(?,?,?,?,?,?)",java.sql.Statement.RETURN_GENERATED_KEYS).use { q -> q.setString(1,direction);q.setLong(2,amount);q.setString(3,category);q.setString(4,note);q.setString(5,validBsDate);q.setString(6,LocalDateTime.now().toString());q.executeUpdate();q.generatedKeys.use{it.next();it.getLong(1)} }
   audit(c,"CREATE","CASH",id,"$direction; amount=$amount; $category; bs=$bsDate");c.commit()
  }catch(e:Exception){c.rollback();throw e} }
 }
 fun cashRows():List<CashRow> = connect().use { c -> c.createStatement().use { s -> s.executeQuery("SELECT id,direction,amount_paisa,category,note,bs_date,created FROM cashbook WHERE voided=0 ORDER BY id DESC LIMIT 200").use { r -> buildList { while(r.next()) add(CashRow(r.getLong(1),r.getString(2),r.getLong(3),r.getString(4),r.getString(5),r.getString(6),r.getString(7))) } } } }
 fun summary():BusinessSummary = connect().use { c ->
  fun sum(sql:String)=c.createStatement().use{s->s.executeQuery(sql).use{r->if(r.next())r.getLong(1) else 0L}}
  BusinessSummary(sum("SELECT COALESCE(SUM(amount_paisa),0) FROM sales WHERE voided=0"),sum("SELECT COALESCE(SUM(amount_paisa),0) FROM cashbook WHERE direction='IN' AND voided=0"),sum("SELECT COALESCE(SUM(amount_paisa),0) FROM cashbook WHERE direction='OUT' AND voided=0"),sum("SELECT COUNT(*) FROM products"),sum("SELECT COALESCE(SUM(quantity*price_paisa),0) FROM products"))
 }
 fun auditRows():List<String> = connect().use { c -> c.createStatement().use{s->s.executeQuery("SELECT created||' · '||action||' · '||entity||' #'||entity_id||' · '||detail FROM audit_log ORDER BY id DESC LIMIT 100").use{r->buildList{while(r.next())add(r.getString(1))}}} }
 fun undoLast():String {
  connect().use { c -> c.autoCommit=false;try {
   val row=c.createStatement().use{s->s.executeQuery("SELECT id,entity,entity_id FROM audit_log WHERE undone=0 AND action='CREATE' AND entity IN ('SALE','CASH') ORDER BY id DESC LIMIT 1").use{r->if(r.next()) Triple(r.getLong(1),r.getString(2),r.getLong(3)) else null}} ?: error("Undo गर्न कारोबार छैन")
   when(row.second) {
    "CASH" -> c.prepareStatement("UPDATE cashbook SET voided=1 WHERE id=?").use{it.setLong(1,row.third);it.executeUpdate()}
    "SALE" -> {
     val items=c.prepareStatement("SELECT product_id,quantity FROM sale_items WHERE sale_id=?").use{q->q.setLong(1,row.third);q.executeQuery().use{r->buildList{while(r.next())add(r.getLong(1) to r.getLong(2))}}}
     items.forEach{(pid,qty)->c.prepareStatement("UPDATE products SET quantity=quantity+? WHERE id=?").use{q->q.setLong(1,qty);q.setLong(2,pid);q.executeUpdate()}}
     c.prepareStatement("UPDATE sales SET voided=1 WHERE id=?").use{it.setLong(1,row.third);it.executeUpdate()}
    }
    else -> error("यस प्रकारको कारोबारको Undo हाल उपलब्ध छैन")
   }
   c.prepareStatement("UPDATE audit_log SET undone=1 WHERE id=?").use{it.setLong(1,row.first);it.executeUpdate()}
   audit(c,"UNDO",row.second,row.third,"Last operation reversed");c.commit();return "पछिल्लो कारोबार Undo भयो"
  }catch(e:Exception){c.rollback();throw e} }
 }
 fun setAppPassword(password:String) {
  require(password.length>=8){"कम्तीमा ८ अक्षरको पासवर्ड राख्नुहोस्"}
  val salt=ByteArray(16).also{SecureRandom().nextBytes(it)};val hash=derive(password,salt)
  val value=Base64.getEncoder().encodeToString(salt)+"."+Base64.getEncoder().encodeToString(hash)
  connect().use{c->c.prepareStatement("INSERT INTO app_config(key,value) VALUES('app_lock',?) ON CONFLICT(key) DO UPDATE SET value=excluded.value").use{it.setString(1,value);it.executeUpdate()}}
 }
 fun hasAppPassword():Boolean=connect().use{c->c.prepareStatement("SELECT 1 FROM app_config WHERE key='app_lock'").use{it.executeQuery().use{r->r.next()}}}
 fun verifyAppPassword(password:String):Boolean=connect().use{c->c.prepareStatement("SELECT value FROM app_config WHERE key='app_lock'").use{q->q.executeQuery().use{r->if(!r.next())true else {val p=r.getString(1).split(".");val salt=Base64.getDecoder().decode(p[0]);val hash=Base64.getDecoder().decode(p[1]);java.security.MessageDigest.isEqual(hash,derive(password,salt))}}}}
 private fun derive(password:String,salt:ByteArray):ByteArray { val spec=PBEKeySpec(password.toCharArray(),salt,210000,256);return try{SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded}finally{spec.clearPassword()} }
 fun backupEncrypted(destination:Path,password:String) {
  require(password.length>=8){"ब्याकअप पासवर्ड कम्तीमा ८ अक्षरको हुनुपर्छ"}
  val salt=ByteArray(16).also{SecureRandom().nextBytes(it)};val nonce=ByteArray(12).also{SecureRandom().nextBytes(it)}
  val key=derive(password,salt);val cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,SecretKeySpec(key,"AES"),GCMParameterSpec(128,nonce))
  val bytes=Files.readAllBytes(database);val encrypted=cipher.doFinal(bytes)
  Files.createDirectories(destination.toAbsolutePath().parent)
  Files.write(destination,byteArrayOf(80,75,66,49)+salt+nonce+encrypted)
 }
 fun restoreEncrypted(source:Path,password:String) {
  val all=Files.readAllBytes(source);require(all.size>32 && all.copyOfRange(0,4).contentEquals(byteArrayOf(80,75,66,49))){"यो Pasal Khata backup फाइल होइन"}
  val salt=all.copyOfRange(4,20);val nonce=all.copyOfRange(20,32);val encrypted=all.copyOfRange(32,all.size)
  val cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,SecretKeySpec(derive(password,salt),"AES"),GCMParameterSpec(128,nonce))
  val clear=cipher.doFinal(encrypted);val temp=database.resolveSibling("restore-validation.db");Files.write(temp,clear)
  try {
   DriverManager.getConnection("jdbc:sqlite:$temp").use{c->c.createStatement().use{s->s.executeQuery("PRAGMA integrity_check").use{r->require(r.next() && r.getString(1)=="ok"){"ब्याकअप Database ठीक छैन"}}}}
   Files.copy(temp,database,java.nio.file.StandardCopyOption.REPLACE_EXISTING)
  } finally {Files.deleteIfExists(temp)}
 }
 fun exportReportCsv(destination:Path) {
  Files.createDirectories(destination.toAbsolutePath().parent)
  connect().use{c->c.createStatement().use{s->s.executeQuery("SELECT 'SALE' AS kind,invoice_no AS ref,customer AS detail,amount_paisa,bs_date,created FROM sales WHERE voided=0 UNION ALL SELECT 'CASH-'||direction,id,category||' '||note,amount_paisa,bs_date,created FROM cashbook WHERE voided=0 ORDER BY created DESC").use{r->Files.newBufferedWriter(destination).use{w->w.appendLine("Type,Reference,Details,AmountPaisa,BSDate,Created");while(r.next()){val row=(1..6).map{"\""+(r.getString(it)?: "").replace("\"","\"\"")+"\""};w.appendLine(row.joinToString(","))}}}}}
 }
 fun exportSalesPdf(destination:Path) {
  val sales=connect().use{c->c.prepareStatement("SELECT invoice_no,customer,amount_paisa,bs_date,created FROM sales WHERE voided=0 ORDER BY id DESC LIMIT 1").use{q->q.executeQuery().use{r->if(r.next())listOf(r.getString(1),r.getString(2),r.getLong(3).toString(),r.getString(4),r.getString(5)) else emptyList()}}}
  require(sales.isNotEmpty()){"PDF बनाउन बिक्री रेकर्ड छैन"}
  PDDocument().use{doc->
   val page=PDPage(PDRectangle.A4);doc.addPage(page)
   val fontPath=listOf("C:/Windows/Fonts/Nirmala.ttf","C:/Windows/Fonts/NirmalaS.ttf","C:/Windows/Fonts/arial.ttf").map{Path.of(it)}.firstOrNull{Files.exists(it)}
   val font=if(fontPath!=null)Files.newInputStream(fontPath).use{PDType0Font.load(doc,it)} else PDType1Font(Standard14Fonts.FontName.HELVETICA)
   PDPageContentStream(doc,page).use{cs->cs.beginText();cs.setFont(font,16f);cs.newLineAtOffset(52f,760f);cs.showText("PASAL KHATA  |  SALES INVOICE");cs.setFont(font,11f);cs.newLineAtOffset(0f,-34f);cs.showText("Invoice: "+sales[0]);cs.newLineAtOffset(0f,-22f);cs.showText("Customer: "+sales[1]);cs.newLineAtOffset(0f,-22f);cs.showText("Amount: NPR "+(sales[2].toLong()/100)+"."+(sales[2].toLong()%100).toString().padStart(2,'0'));cs.newLineAtOffset(0f,-22f);cs.showText("BS Date: "+sales[3]);cs.newLineAtOffset(0f,-22f);cs.showText("Created: "+sales[4]);cs.endText()}
   Files.createDirectories(destination.toAbsolutePath().parent);doc.save(destination.toFile())
  }
 }
}
