// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core
import java.time.LocalDate
import java.time.ZoneId
data class BsDate(val year:Int,val month:Int,val day:Int)
data class VerifiedDatePair(val bs:BsDate,val ad:LocalDate,val verified:Boolean,val sources:List<String>)
class BsAdCalendar(private val pairs:List<VerifiedDatePair>){
 init{val verified=pairs.filter{it.verified};require(verified.map{it.bs}.distinct().size==verified.size){"Duplicate verified BS date"};require(verified.map{it.ad}.distinct().size==verified.size){"Duplicate verified AD date"}}
 fun toAd(bs:BsDate)=pairs.firstOrNull{it.verified&&it.bs==bs}?.ad?:error("No verified BS mapping for $bs")
 fun toBs(ad:LocalDate)=pairs.firstOrNull{it.verified&&it.ad==ad}?.bs?:error("No verified BS mapping for $ad")
}
object NepalTime{val zone:ZoneId=ZoneId.of("Asia/Kathmandu")}
