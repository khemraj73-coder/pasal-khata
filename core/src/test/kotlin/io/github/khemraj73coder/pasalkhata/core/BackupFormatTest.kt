// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
class BackupFormatTest{
 private val snapshot=BackupFormat.Snapshot(
  parties=listOf(
   BackupFormat.Party(1,"राम बहादुर","+977-9800000000","काठमाडौं","पुरानो उधारो","CUSTOMER",100L),
   BackupFormat.Party(2,"Supplier\\Co","","","tab\there\nnew line","SUPPLIER",200L,300L)
  ),
  entries=listOf(
   BackupFormat.Entry(5,1,12345,"CREDIT_GIVEN","उधारो दिएँ",400L),
   BackupFormat.Entry(6,2,700,"PAYMENT_MADE","",500L,600L,700L)
  )
 )
 @Test fun roundTripPreservesRowsAndEscapes(){assertEquals(snapshot,BackupFormat.decode(BackupFormat.encode(snapshot)))}
 @Test fun emptySnapshotRoundTrips(){val empty=BackupFormat.Snapshot(emptyList(),emptyList());assertEquals(empty,BackupFormat.decode(BackupFormat.encode(empty)))}
 @Test fun rejectsForeignFile(){assertFails{BackupFormat.decode("hello".toByteArray())}}
 @Test fun rejectsOrphanEntry(){assertFails{BackupFormat.decode((BackupFormat.HEADER+"\nE\t1\t2\t100\tCREDIT_GIVEN\t\t0\t-\t0\n").toByteArray())}}
 @Test fun rejectsDuplicateParty(){assertFails{BackupFormat.decode((BackupFormat.HEADER+"\nP\t1\tA\t\t\t\tCUSTOMER\t0\t-\nP\t1\tB\t\t\t\tCUSTOMER\t0\t-\n").toByteArray())}}
 @Test fun rejectsBadNumber(){assertFails{BackupFormat.decode((BackupFormat.HEADER+"\nP\tx\tA\t\t\t\tCUSTOMER\t0\t-\n").toByteArray())}}
 @Test fun rejectsNonPositiveIds(){assertFails{BackupFormat.decode((BackupFormat.HEADER+"\nP\t0\tA\t\t\t\tCUSTOMER\t0\t-\n").toByteArray())}}
 @Test fun rejectsUnknownKind(){assertFails{BackupFormat.decode((BackupFormat.HEADER+"\nP\t1\tA\t\t\t\tCUSTOMER\t0\t-\nE\t1\t1\t100\tGIFT\t\t0\t-\t0\n").toByteArray())}}
 @Test fun rejectsBadEscape(){assertFails{BackupFormat.decode((BackupFormat.HEADER+"\nP\t1\tA\\q\t\t\t\tCUSTOMER\t0\t-\n").toByteArray())}}
}
