package com.deepanjanxyz.skyplan.core.localization

import org.junit.Assert.assertEquals
import org.junit.Test

class NumeralScriptTest {

  @Test
  fun englishKeepsLatinDigitsEvenWithRegionalNumeralsEnabled() {
    assertEquals(NumeralScript.LATIN, AppLanguage.ENGLISH.numeralScript(true))
  }

  @Test
  fun bengaliAndHindiUseTheirOwnScriptsWhenEnabled() {
    assertEquals(NumeralScript.BENGALI, AppLanguage.BENGALI.numeralScript(true))
    assertEquals(NumeralScript.DEVANAGARI, AppLanguage.HINDI.numeralScript(true))
  }

  @Test
  fun everyLanguageFallsBackToLatinWhenRegionalNumeralsAreOff() {
    AppLanguage.entries.forEach { lang ->
      assertEquals(lang.name, NumeralScript.LATIN, lang.numeralScript(false))
    }
  }

  @Test
  fun formatIntHandlesZeroNegativeAndMultiDigitValues() {
    assertEquals("০", LocalizedNumerals.formatInt(0, NumeralScript.BENGALI))
    assertEquals("১২৩", LocalizedNumerals.formatInt(123, NumeralScript.BENGALI))
    assertEquals("-৪৫", LocalizedNumerals.formatInt(-45, NumeralScript.BENGALI))
    assertEquals("१२३", LocalizedNumerals.formatInt(123, NumeralScript.DEVANAGARI))
    assertEquals("123", LocalizedNumerals.formatInt(123, NumeralScript.LATIN))
  }

  @Test
  fun formatDigitsInStringOnlyRewritesAsciiDigits() {
    assertEquals("৯:০৫ AM", LocalizedNumerals.formatDigitsInString("9:05 AM", NumeralScript.BENGALI))
    assertEquals("9:05 AM", LocalizedNumerals.formatDigitsInString("9:05 AM", NumeralScript.LATIN))
  }
}
