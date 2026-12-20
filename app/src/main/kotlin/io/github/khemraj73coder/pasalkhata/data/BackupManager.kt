// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.data
import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import io.github.khemraj73coder.pasalkhata.core.BackupCrypto
import io.github.khemraj73coder.pasalkhata.core.BackupFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Encrypted, validated export/restore of the Room ledger through Storage Access Framework URIs. */
object BackupManager{
 const val MIME="application/octet-stream"
 fun suggestedName()="pasal-khata-backup-"+SimpleDateFormat("yyyyMMdd-HHmm",Locale.US).format(Date())+".pkb"

 suspend fun export(context:Context,db:AppDatabase,uri:Uri,password:CharArray):BackupFormat.Snapshot=withContext(Dispatchers.IO){
  val dao=db.dao()
  val snapshot=db.withTransaction{BackupFormat.Snapshot(dao.allParties().map{BackupFormat.Party(it.id,it.name,it.phone,it.address,it.note,it.type,it.createdAt,it.deletedAt)},dao.allEntries().map{BackupFormat.Entry(it.id,it.partyId,it.amountPaisa,it.kind,it.note,it.createdAt,it.deletedAt,it.updatedAt)})}
  val blob=BackupCrypto.encrypt(BackupFormat.encode(snapshot),password)
  context.contentResolver.openOutputStream(uri)?.use{it.write(blob)}?:error("फाइल लेख्न सकिएन")
  snapshot
 }

 suspend fun restore(context:Context,db:AppDatabase,uri:Uri,password:CharArray):BackupFormat.Snapshot=withContext(Dispatchers.IO){
  val blob=context.contentResolver.openInputStream(uri)?.use{it.readBytes()}?:error("फाइल पढ्न सकिएन")
  val clear=runCatching{BackupCrypto.decrypt(blob,password)}.getOrElse{throw IllegalArgumentException("पासवर्ड मिलेन वा ब्याकअप फाइल बिग्रिएको छ",it)}
  val snapshot=BackupFormat.decode(clear)
  val dao=db.dao()
  db.withTransaction{
   dao.deleteAllEntries();dao.deleteAllParties()
   dao.addParties(snapshot.parties.map{PartyEntity(it.id,it.name,it.phone,it.address,it.note,it.type,it.createdAt,it.deletedAt)})
   dao.addEntries(snapshot.entries.map{EntryEntity(it.id,it.partyId,it.amountPaisa,it.kind,it.note,it.createdAt,it.deletedAt,it.updatedAt)})
  }
  snapshot
 }

 suspend fun deleteAll(db:AppDatabase)=withContext(Dispatchers.IO){
  val dao=db.dao()
  db.withTransaction{dao.deleteAllEntries();dao.deleteAllParties()}
 }
}
