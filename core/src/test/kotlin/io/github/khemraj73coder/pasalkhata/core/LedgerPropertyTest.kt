// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.random.Random
class LedgerPropertyTest{
 @Test fun balancesEqualActiveEntrySums(){val random=Random(2083);repeat(500){
  val c=List(100){LedgerEntry(random.nextLong(1,10000000),if(random.nextBoolean())EntryKind.CREDIT_GIVEN else EntryKind.PAYMENT_RECEIVED,random.nextInt(10)==0)}
  assertEquals(c.filterNot{it.deleted}.sumOf{it.amountPaisa*(if(it.kind==EntryKind.CREDIT_GIVEN)1 else -1)},Ledger.balance(PartyType.CUSTOMER,c))
  val s=List(100){LedgerEntry(random.nextLong(1,10000000),if(random.nextBoolean())EntryKind.CREDIT_RECEIVED else EntryKind.PAYMENT_MADE,random.nextInt(10)==0)}
  assertEquals(s.filterNot{it.deleted}.sumOf{it.amountPaisa*(if(it.kind==EntryKind.CREDIT_RECEIVED)1 else -1)},Ledger.balance(PartyType.SUPPLIER,s))
 }}
 @Test fun deletedEntriesAreExcluded(){assertEquals(100,Ledger.balance(PartyType.CUSTOMER,listOf(LedgerEntry(100,EntryKind.CREDIT_GIVEN),LedgerEntry(50,EntryKind.PAYMENT_RECEIVED,true))))}
}
