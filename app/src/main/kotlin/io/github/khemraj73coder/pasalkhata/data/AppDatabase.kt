// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities=[PartyEntity::class,EntryEntity::class],version=1,exportSchema=true)
abstract class AppDatabase:RoomDatabase(){
 abstract fun dao():KhataDao
 companion object{@Volatile private var INSTANCE:AppDatabase?=null
  fun get(context:Context):AppDatabase=INSTANCE?: synchronized(this){INSTANCE?:Room.databaseBuilder(context.applicationContext,AppDatabase::class.java,"pasal-khata.db").build().also{INSTANCE=it}}
 }
}
