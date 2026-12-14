// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core
enum class PartyType{CUSTOMER,SUPPLIER}
enum class EntryKind{CREDIT_GIVEN,PAYMENT_RECEIVED,CREDIT_RECEIVED,PAYMENT_MADE}
data class LedgerEntry(val amountPaisa:Long,val kind:EntryKind,val deleted:Boolean=false){init{require(amountPaisa>0)}}
object Ledger{
 private fun sign(t:PartyType,k:EntryKind)=when(t){PartyType.CUSTOMER->when(k){EntryKind.CREDIT_GIVEN->1;EntryKind.PAYMENT_RECEIVED->-1;else->error("Supplier entry for customer")};PartyType.SUPPLIER->when(k){EntryKind.CREDIT_RECEIVED->1;EntryKind.PAYMENT_MADE->-1;else->error("Customer entry for supplier")}}
 fun balance(t:PartyType,entries:Iterable<LedgerEntry>):Long{var sum=0L;entries.filterNot{it.deleted}.forEach{sum=Math.addExact(sum,Math.multiplyExact(it.amountPaisa,sign(t,it.kind).toLong()))};return sum}
}
