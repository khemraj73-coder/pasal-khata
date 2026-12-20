// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface KhataDao{
 @Query("SELECT * FROM parties WHERE deletedAt IS NULL ORDER BY name COLLATE NOCASE") fun parties():Flow<List<PartyEntity>>
 @Insert suspend fun addParty(p:PartyEntity):Long
 @Query("SELECT * FROM entries WHERE partyId=:partyId AND deletedAt IS NULL ORDER BY createdAt DESC") fun entries(partyId:Long):Flow<List<EntryEntity>>
 @Insert suspend fun addEntry(e:EntryEntity):Long
 @Query("UPDATE entries SET deletedAt=:at,updatedAt=:at WHERE id=:id AND deletedAt IS NULL") suspend fun softDeleteEntry(id:Long,at:Long=System.currentTimeMillis())
 @Query("UPDATE parties SET deletedAt=:at WHERE id=:id AND deletedAt IS NULL") suspend fun softDeleteParty(id:Long,at:Long=System.currentTimeMillis())
 @Query("SELECT COALESCE(SUM(CASE WHEN kind IN ('CREDIT_GIVEN','CREDIT_RECEIVED') THEN amountPaisa ELSE -amountPaisa END),0) FROM entries WHERE partyId=:partyId AND deletedAt IS NULL") suspend fun balance(partyId:Long):Long
 @Query("DELETE FROM entries") suspend fun deleteAllEntries()
 @Query("DELETE FROM parties") suspend fun deleteAllParties()
 @Query("SELECT * FROM parties ORDER BY id") suspend fun allParties():List<PartyEntity>
 @Query("SELECT * FROM entries ORDER BY id") suspend fun allEntries():List<EntryEntity>
 @Insert suspend fun addParties(p:List<PartyEntity>)
 @Insert suspend fun addEntries(e:List<EntryEntity>)
}
