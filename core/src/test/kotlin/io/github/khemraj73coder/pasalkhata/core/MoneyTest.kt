// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
class MoneyTest{
 @Test fun exactPaisa(){assertEquals(123456,Money.fromRupees("1,234.56").paisa);assertFails{Money.fromRupees("1.005")}}
 @Test fun groupingAndDigits(){assertEquals("1,23,45,678",NepaliNumbers.groupIndian(12345678));assertEquals("०",NepaliNumbers.localizeDigits("0"))}
 @Test fun formattingAndWords(){assertEquals("Rs. 12,345.60",NepaliNumbers.format(Money(1234560)));assert(NepaliWords.amount(Money(10000)).contains("रुपैयाँ"))}
}
