// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName="parties") data class PartyEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val name:String,val phone:String="",val address:String="",val note:String="",val type:String="CUSTOMER",val createdAt:Long=System.currentTimeMillis(),val deletedAt:Long?=null)
@Entity(tableName="entries") data class EntryEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val partyId:Long,val amountPaisa:Long,val kind:String,val note:String="",val createdAt:Long=System.currentTimeMillis(),val deletedAt:Long?=null,val updatedAt:Long=System.currentTimeMillis())
