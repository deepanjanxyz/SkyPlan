package com.deepanjanxyz.skyplan.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BengaliCalendarEngineTest {

  @Test
  fun pohelaBoishakh2024_isApril14() {
    val date = GregorianDate(2024, 4, 14)
    val bd = BengaliCalendarEngine.convert(date, BengaliCalendarMode.DRIK_PANJIKA)
    assertEquals(1431, bd.year)
    assertEquals(BengaliMonth.BOISHAKH, bd.month)
    assertEquals(1, bd.dayOfMonth)
  }

  @Test
  fun pohelaBoishakh2026_isApril15() {
    val date = GregorianDate(2026, 4, 15)
    val bd = BengaliCalendarEngine.convert(date, BengaliCalendarMode.DRIK_PANJIKA)
    assertEquals(1433, bd.year)
    assertEquals(BengaliMonth.BOISHAKH, bd.month)
    assertEquals(1, bd.dayOfMonth)
    assertEquals(BengaliSeason.GRISHMO, bd.season)
  }

  @Test
  fun dec1_2026_isOgrohayon1433() {
    val date = GregorianDate(2026, 12, 1)
    val bd = BengaliCalendarEngine.convert(date, BengaliCalendarMode.DRIK_PANJIKA)
    assertEquals(1433, bd.year)
    assertEquals(BengaliMonth.OGROHAYON, bd.month)
    assertTrue(bd.dayOfMonth in 14..16)
    assertEquals(BengaliSeason.HEMONTO, bd.season)
  }

  @Test
  fun revisedSolarLeapYear_has31DaysInFalgun() {
    val bd =
      BengaliCalendarEngine.convert(
        GregorianDate(2024, 3, 14),
        BengaliCalendarMode.REVISED_SOLAR,
      )
    assertEquals(BengaliMonth.FALGUN, bd.month)
    assertTrue(bd.isLeapYear)
    assertEquals(31, bd.monthLength)
  }

  @Test
  fun bengaliNumeralsConvertCorrectly() {
    assertEquals("১৪৩৩", BengaliNumerals.toBengali(1433))
    assertEquals("০", BengaliNumerals.toBengali(0))
  }
}
