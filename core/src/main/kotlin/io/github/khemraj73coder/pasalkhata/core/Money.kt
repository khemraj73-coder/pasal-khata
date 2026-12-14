// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core
import java.math.BigDecimal
import java.math.RoundingMode
@JvmInline value class Money(val paisa:Long):Comparable<Money>{
 override fun compareTo(other:Money)=paisa.compareTo(other.paisa)
 operator fun plus(other:Money)=Money(Math.addExact(paisa,other.paisa))
 operator fun minus(other:Money)=Money(Math.subtractExact(paisa,other.paisa))
 companion object { val ZERO=Money(0); fun fromRupees(s:String):Money { val d=BigDecimal(s.replace(",","")).setScale(2,RoundingMode.UNNECESSARY);return Money(d.movePointRight(2).longValueExact()) } }
}
object NepaliNumbers {
 private const val DIGITS="०१२३४५६७८९"
 fun localizeDigits(s:String)=s.map{if(it in '0'..'9')DIGITS[it-'0'] else it}.joinToString("")
 fun groupIndian(value:Long):String { val s=kotlin.math.abs(value).toString();if(s.length<=3)return (if(value<0)"-" else "")+s
  val tail=s.takeLast(3);var head=s.dropLast(3);val groups=mutableListOf<String>();while(head.length>2){groups.add(0,head.takeLast(2));head=head.dropLast(2)};if(head.isNotEmpty())groups.add(0,head)
  return (if(value<0)"-" else "")+(groups+tail).joinToString(",")
 }
 fun format(m:Money,nepali:Boolean=false):String {val a=kotlin.math.abs(m.paisa);val s=(if(m.paisa<0)"-" else "")+"Rs. "+groupIndian(a/100)+"."+ (a%100).toString().padStart(2,'0');return if(nepali)localizeDigits(s)else s}
}
object NepaliWords {
 private val small=listOf("शून्य","एक","दुई","तीन","चार","पाँच","छ","सात","आठ","नौ","दश","एघार","बाह्र","तेह्र","चौध","पन्ध्र","सोह्र","सत्र","अठार","उन्नाइस")
 private val tens=listOf("","","बीस","तीस","चालीस","पचास","साठी","सत्तरी","असी","नब्बे")
 private fun under100(n:Int)=when{n<20->small[n];n%10==0->tens[n/10];else->tens[n/10]+" "+small[n%10]}
 private fun words(n:Long):String=when{n<0->"ऋण "+words(-n);n<100->under100(n.toInt());n<1000->under100((n/100).toInt())+" सय"+if(n%100==0L)"" else " "+words(n%100);n<100000->words(n/1000)+" हजार"+if(n%1000==0L)"" else " "+words(n%1000);n<10000000->words(n/100000)+" लाख"+if(n%100000==0L)"" else " "+words(n%100000);else->words(n/10000000)+" करोड"+if(n%10000000==0L)"" else " "+words(n%10000000)}
 fun amount(m:Money):String {val a=kotlin.math.abs(m.paisa);val r=a/100;val p=a%100;return (if(m.paisa<0)"ऋण " else "")+words(r)+" रुपैयाँ"+if(p>0)" "+words(p)+" पैसा" else " मात्र"}
}
