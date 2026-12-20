// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core

/**
 * Line-based ledger snapshot used inside encrypted Android backups.
 *
 * The Android app backs up logical rows instead of the live SQLite file because Room keeps the
 * database open (and may hold data in WAL files). A snapshot can be decoded and validated before
 * anything is written, so a corrupt or foreign backup never touches the current data.
 *
 * Layout (UTF-8, tab separated, one record per line):
 * ```
 * PASAL-KHATA-BACKUP 1
 * P <id> <name> <phone> <address> <note> <type> <createdAt> <deletedAt|->
 * E <id> <partyId> <amountPaisa> <kind> <note> <createdAt> <deletedAt|-> <updatedAt>
 * ```
 * Backslash, tab, newline and carriage return inside text fields are escaped as `\\`, `\t`, `\n`
 * and `\r`.
 */
object BackupFormat{
 data class Party(val id:Long,val name:String,val phone:String="",val address:String="",val note:String="",val type:String="CUSTOMER",val createdAt:Long,val deletedAt:Long?=null)
 data class Entry(val id:Long,val partyId:Long,val amountPaisa:Long,val kind:String,val note:String="",val createdAt:Long,val deletedAt:Long?=null,val updatedAt:Long=createdAt)
 data class Snapshot(val parties:List<Party>,val entries:List<Entry>)

 const val HEADER="PASAL-KHATA-BACKUP 1"
 private val PARTY_TYPES=setOf("CUSTOMER","SUPPLIER")
 private val ENTRY_KINDS=setOf("CREDIT_GIVEN","CREDIT_RECEIVED","PAYMENT_RECEIVED","PAYMENT_MADE")

 fun encode(snapshot:Snapshot):ByteArray{
  val out=StringBuilder(HEADER).append('\n')
  snapshot.parties.forEach{out.append("P\t").append(it.id).append('\t').append(esc(it.name)).append('\t').append(esc(it.phone)).append('\t').append(esc(it.address)).append('\t').append(esc(it.note)).append('\t').append(esc(it.type)).append('\t').append(it.createdAt).append('\t').append(it.deletedAt?.toString()?:"-").append('\n')}
  snapshot.entries.forEach{out.append("E\t").append(it.id).append('\t').append(it.partyId).append('\t').append(it.amountPaisa).append('\t').append(esc(it.kind)).append('\t').append(esc(it.note)).append('\t').append(it.createdAt).append('\t').append(it.deletedAt?.toString()?:"-").append('\t').append(it.updatedAt).append('\n')}
  return out.toString().toByteArray(Charsets.UTF_8)
 }

 fun decode(bytes:ByteArray):Snapshot{
  val lines=String(bytes,Charsets.UTF_8).split('\n')
  require(lines.firstOrNull()==HEADER){"यो Pasal Khata ब्याकअप फाइल होइन"}
  val parties=mutableListOf<Party>();val entries=mutableListOf<Entry>()
  lines.drop(1).filter{it.isNotEmpty()}.forEach{line->
   val f=line.split('\t')
   when(f[0]){
    "P"->{require(f.size==9){"पार्टी रेकर्ड बिग्रिएको छ"};parties+=Party(num(f[1]),unesc(f[2]),unesc(f[3]),unesc(f[4]),unesc(f[5]),unesc(f[6]),num(f[7]),opt(f[8]))}
    "E"->{require(f.size==9){"कारोबार रेकर्ड बिग्रिएको छ"};entries+=Entry(num(f[1]),num(f[2]),num(f[3]),unesc(f[4]),unesc(f[5]),num(f[6]),opt(f[7]),num(f[8]))}
    else->error("अज्ञात ब्याकअप रेकर्ड: ${f[0]}")
   }
  }
  val partyIds=parties.map{it.id}.toSet()
  require(partyIds.size==parties.size){"ब्याकअपमा दोहोरिएको पार्टी छ"}
  require(entries.map{it.id}.toSet().size==entries.size){"ब्याकअपमा दोहोरिएको कारोबार छ"}
  require(entries.all{it.partyId in partyIds}){"कारोबारको पार्टी ब्याकअपमा भेटिएन"}
  require(parties.all{it.id>0}){"पार्टी id मान्य छैन"}
  require(entries.all{it.id>0&&it.partyId>0}){"कारोबार id मान्य छैन"}
  require(parties.all{it.name.isNotBlank()}){"पार्टीको नाम खाली छ"}
  require(parties.all{it.type in PARTY_TYPES}){"अज्ञात पार्टी प्रकार"}
  require(entries.all{it.kind in ENTRY_KINDS}){"अज्ञात कारोबार प्रकार"}
  require(entries.all{it.amountPaisa>0}){"कारोबार रकम मान्य छैन"}
  return Snapshot(parties,entries)
 }

 private fun num(s:String):Long=s.toLongOrNull()?:error("ब्याकअपमा अमान्य संख्या: $s")
 private fun opt(s:String):Long?=if(s=="-")null else num(s)
 private fun esc(s:String):String=if(s.none{it=='\\'||it=='\t'||it=='\n'||it=='\r'})s else buildString{s.forEach{c->when(c){'\\'->append("\\\\");'\t'->append("\\t");'\n'->append("\\n");'\r'->append("\\r");else->append(c)}}}
 private fun unesc(s:String):String=buildString{
  var i=0
  while(i<s.length){
   val c=s[i]
   if(c=='\\'){
    i++
    require(i<s.length){"ब्याकअप escape बिग्रिएको छ"}
    append(when(s[i]){'\\'->'\\';'t'->'\t';'n'->'\n';'r'->'\r';else->error("अज्ञात escape: \\${s[i]}")})
   }else append(c)
   i++
  }
 }
}
