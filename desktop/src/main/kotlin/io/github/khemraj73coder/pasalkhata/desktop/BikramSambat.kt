/*
 * Copyright © 2024 Shiva Thapa (@shivathapaa).
 * Adapted from Nepali-Date-Picker's Bikram Sambat month-length table.
 * Licensed under the Mozilla Public License, Version 2.0 (MPL-2.0).
 * Original: https://github.com/shivathapaa/Nepali-Date-Picker
 * License: https://mozilla.org/MPL/2.0/
 */
package io.github.khemraj73coder.pasalkhata.desktop

import java.time.LocalDate
import java.time.temporal.ChronoUnit

internal val daysInMonthMap: Map<Int, IntArray> = mapOf(
    1969 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    1970 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    1971 to intArrayOf(0, 31, 31, 32, 31, 32, 30, 30, 29, 30, 29, 30, 30),
    1972 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    1973 to intArrayOf(0, 30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    1974 to intArrayOf(0, 30, 32, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    1975 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    1976 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    1977 to intArrayOf(0, 30, 32, 31, 32, 31, 31, 29, 30, 29, 30, 29, 31),
    1978 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    1979 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    1980 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    1981 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
    1982 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    1983 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    1984 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    1985 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
    1986 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    1987 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    1988 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    1989 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
    1990 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    1991 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
    1992 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    1993 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
    1994 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    1995 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
    1996 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    1997 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    1998 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    1999 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2000 to intArrayOf(0, 30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2001 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2002 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2003 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2004 to intArrayOf(0, 30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2005 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2006 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2007 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2008 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 29, 31),
    2009 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2010 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2011 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2012 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
    2013 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2014 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2015 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2016 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
    2017 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2018 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2019 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2020 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
    2021 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2022 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
    2023 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2024 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
    2025 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2026 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2027 to intArrayOf(0, 30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2028 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2029 to intArrayOf(0, 31, 31, 32, 31, 32, 30, 30, 29, 30, 29, 30, 30),
    2030 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2031 to intArrayOf(0, 30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2032 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2033 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2034 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2035 to intArrayOf(0, 30, 32, 31, 32, 31, 31, 29, 30, 30, 29, 29, 31),
    2036 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2037 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2038 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2039 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
    2040 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2041 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2042 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2043 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
    2044 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2045 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2046 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2047 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
    2048 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2049 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
    2050 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2051 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
    2052 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2053 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
    2054 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2055 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2056 to intArrayOf(0, 31, 31, 32, 31, 32, 30, 30, 29, 30, 29, 30, 30),
    2057 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2058 to intArrayOf(0, 30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2059 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2060 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2061 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2062 to intArrayOf(0, 30, 32, 31, 32, 31, 31, 29, 30, 29, 30, 29, 31),
    2063 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2064 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2065 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2066 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 29, 31),
    2067 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2068 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2069 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2070 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
    2071 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2072 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2073 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2074 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
    2075 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2076 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
    2077 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2078 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
    2079 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2080 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
    2081 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2082 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2083 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2084 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2085 to intArrayOf(0, 30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2086 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2087 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2088 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2089 to intArrayOf(0, 30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
    2090 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2091 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2092 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2093 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 29, 31),
    2094 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2095 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2096 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
    2097 to intArrayOf(0, 31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
    2098 to intArrayOf(0, 31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
    2099 to intArrayOf(0, 31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
    2100 to intArrayOf(0, 31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31)
)

data class BsDate(val year:Int,val month:Int,val day:Int) {
 override fun toString() = "%04d-%02d-%02d".format(year,month,day)
}
object BikramSambat {
 private val anchor=LocalDate.of(1913,4,13) // 1970-01-01 BS
 fun toGregorian(date:BsDate):LocalDate {
  require(date.year in 1970..2100) { "वि.सं. वर्ष १९७०–२१०० बीच हुनुपर्छ" }
  val months=daysInMonthMap[date.year] ?: error("BS year table missing")
  require(date.month in 1..12) { "महिना १–१२ हुनुपर्छ" }
  require(date.day in 1..months[date.month]) { "यो महिनामा ${months[date.month]} दिन मात्र छन्" }
  var days=0L
  for(y in 1970 until date.year) days+=daysInMonthMap.getValue(y).drop(1).sum()
  for(m in 1 until date.month) days+=months[m]
  days+=date.day-1
  return anchor.plusDays(days)
 }
 fun fromGregorian(date:LocalDate):BsDate {
  require(!date.isBefore(anchor)) { "वि.सं. रूपान्तरण १९७०-०१-०१ भन्दा अगाडिको मितिका लागि उपलब्ध छैन" }
  var remaining=ChronoUnit.DAYS.between(anchor,date).toInt()
  for(y in 1970..2100) {
   val months=daysInMonthMap[y] ?: break
   val yearDays=months.drop(1).sum()
   if(remaining>=yearDays) { remaining-=yearDays;continue }
   for(m in 1..12) {
    if(remaining<months[m]) return BsDate(y,m,remaining+1)
    remaining-=months[m]
   }
  }
  error("Gregorian date supported BS table range भन्दा बाहिर छ")
 }
 fun parse(value:String):BsDate {
  val latin=value.map { ch ->
   val i="०१२३४५६७८९".indexOf(ch)
   if(i>=0) ('0'.code+i).toChar() else ch
  }.joinToString("")
  val p=latin.split("-")
  require(p.size==3) { "वि.सं. मिति YYYY-MM-DD ढाँचामा लेख्नुहोस्" }
  val d=BsDate(p[0].toInt(),p[1].toInt(),p[2].toInt())
  toGregorian(d)
  return d
 }
 fun today():BsDate=fromGregorian(LocalDate.now(java.time.ZoneId.of("Asia/Kathmandu")))
 fun devanagari(value:String):String {
  val digits="०१२३४५६७८९"
  return value.map { if(it in '0'..'9') digits[it-'0'] else it }.joinToString("")
 }
}
