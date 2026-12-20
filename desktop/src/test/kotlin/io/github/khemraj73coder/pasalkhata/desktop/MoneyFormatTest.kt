package io.github.khemraj73coder.pasalkhata.desktop

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class MoneyFormatTest {
 @Test fun nepaliLakhGrouping() {
  assertEquals("रु. 1,23,45,678.00", cash(1234567800))
  assertEquals("रु. 12,34,567.00", cash(123456700))
  assertEquals("रु. 12,345.00", cash(1234500))
  assertEquals("रु. 0.05", cash(5))
 }
 @Test fun rupeeParsingIsExact() {
  assertEquals(123456L, paisa("1,234.56"))
  assertEquals(150L, paisa("1.5"))
  assertEquals(1200L, paisa("12."))
  assertEquals(50L, paisa(".50"))
  assertFails { paisa("1.005") }
  assertFails { paisa("1.2.3") }
 }
 @Test fun negativeAmountsKeepTheirSign() {
  assertEquals(-150L, paisa("-1.50"))
  assertEquals(-50L, paisa("-0.50"))
 }
}
