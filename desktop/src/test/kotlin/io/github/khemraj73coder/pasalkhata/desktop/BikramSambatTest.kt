package io.github.khemraj73coder.pasalkhata.desktop

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class BikramSambatTest {
 @Test fun newYear2082MapsToApril14_2025() {
  assertEquals(LocalDate.of(2025,4,14),BikramSambat.toGregorian(BsDate(2082,1,1)))
  assertEquals(BsDate(2082,1,1),BikramSambat.fromGregorian(LocalDate.of(2025,4,14)))
 }
 @Test fun devanagariInputAndInvalidDate() {
  assertEquals(BsDate(2082,1,1),BikramSambat.parse("२०८२-०१-०१"))
  assertFails { BikramSambat.parse("२०८२-१३-०१") }
 }
 @Test fun fullTableRangeRoundTripsDayByDay() {
  var expected=BikramSambat.toGregorian(BsDate(1970,1,1))
  for(y in 1970..2100) for(m in 1..12) for(d in 1..daysInMonthMap.getValue(y)[m]) {
   val bs=BsDate(y,m,d)
   assertEquals(expected,BikramSambat.toGregorian(bs))
   assertEquals(bs,BikramSambat.fromGregorian(expected))
   expected=expected.plusDays(1)
  }
 }
}
