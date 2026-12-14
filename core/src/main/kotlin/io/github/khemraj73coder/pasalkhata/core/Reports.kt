// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core
data class PartyBalance(val id:Long,val type:PartyType,val balancePaisa:Long)
data class LedgerSummary(val receivablePaisa:Long,val payablePaisa:Long)
object Reports{fun summarize(rows:Iterable<PartyBalance>):LedgerSummary{var r=0L;var p=0L;rows.forEach{if(it.type==PartyType.CUSTOMER&&it.balancePaisa>0)r=Math.addExact(r,it.balancePaisa);if(it.type==PartyType.SUPPLIER&&it.balancePaisa>0)p=Math.addExact(p,it.balancePaisa)};return LedgerSummary(r,p)}}
