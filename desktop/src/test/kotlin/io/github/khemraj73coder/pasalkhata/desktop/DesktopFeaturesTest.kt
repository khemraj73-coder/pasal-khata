package io.github.khemraj73coder.pasalkhata.desktop

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesktopFeaturesTest {
 @Test fun inventorySaleAndUndoRestoreStock() {
  val dir=Files.createTempDirectory("pasal-test")
  val db=dir.resolve("ledger.db")
  val store=DesktopFeatures(db)
  store.addProduct("चामल","RICE",10,12500)
  val product=store.products().single()
  assertEquals(10L,product.quantity)
  store.addSale("राम",product.id,3,12500,"2083-09-29")
  assertEquals(7L,store.products().single().quantity)
  assertEquals(37500L,store.summary().sales)
  store.undoLast()
  assertEquals(10L,store.products().single().quantity)
  assertEquals(0L,store.summary().sales)
 }
 @Test fun cashbookAndUndo() {
  val dir=Files.createTempDirectory("pasal-cash-test")
  val store=DesktopFeatures(dir.resolve("ledger.db"))
  store.addCash("IN",25000,"पूँजी","opening","2083-09-29")
  assertEquals(25000L,store.summary().cashIn)
  store.undoLast()
  assertEquals(0L,store.summary().cashIn)
 }
 @Test fun passwordAndEncryptedBackupRoundTrip() {
  val dir=Files.createTempDirectory("pasal-backup-test")
  val db=dir.resolve("ledger.db")
  val store=DesktopFeatures(db)
  store.addProduct("तेल","OIL",5,20000)
  store.setAppPassword("secure-pass-123")
  assertTrue(store.verifyAppPassword("secure-pass-123"))
  assertFalse(store.verifyAppPassword("wrong-pass"))
  val backup=dir.resolve("backup.pkb")
  store.backupEncrypted(backup,"backup-pass-123")
  store.addProduct("नुन","SALT",2,5000)
  assertEquals(2,store.products().size)
  store.restoreEncrypted(backup,"backup-pass-123")
  assertEquals(listOf("तेल"),store.products().map{it.name})
 }

 @Test fun createsIndexesForRecentLedgerQueries() {
  val dir=Files.createTempDirectory("pasal-index-test")
  val db=dir.resolve("ledger.db")
  DesktopFeatures(db)
  java.sql.DriverManager.getConnection("jdbc:sqlite:$db").use { connection ->
   fun indexes(table:String):Set<String> = connection.createStatement().use { statement ->
    statement.executeQuery("PRAGMA index_list('$table')").use { rows ->
     buildSet { while(rows.next()) add(rows.getString("name")) }
    }
   }
   assertTrue("idx_products_name" in indexes("products"))
   assertTrue("idx_cashbook_active_recent" in indexes("cashbook"))
   assertTrue("idx_sales_active_recent" in indexes("sales"))
   assertTrue("idx_audit_recent" in indexes("audit_log"))
  }
 }

}
