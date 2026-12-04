package com.deepanjanxyz.weather.core.localization

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {

  @Test
  fun defaultLanguage_isEnglish() {
    assertEquals(AppLanguage.ENGLISH, AppLanguage.DEFAULT)
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag(null))
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("unknown"))
  }

  @Test
  fun fromTag_resolvesRegionalAndShortTags() {
    assertEquals(AppLanguage.BENGALI, AppLanguage.fromTag("bn"))
    assertEquals(AppLanguage.BENGALI, AppLanguage.fromTag("bn-IN"))
    assertEquals(AppLanguage.HINDI, AppLanguage.fromTag("hi"))
    assertEquals(AppLanguage.HINDI, AppLanguage.fromTag("hi_IN"))
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en-US"))
  }

  @Test
  fun localizedNumerals_formatAcrossScripts() {
    assertEquals("1433", LocalizedNumerals.formatInt(1433, NumeralScript.LATIN))
    assertEquals("১৪৩৩", LocalizedNumerals.formatInt(1433, NumeralScript.BENGALI))
    assertEquals("१४३३", LocalizedNumerals.formatInt(1433, NumeralScript.DEVANAGARI))
    assertEquals("०", LocalizedNumerals.formatInt(0, NumeralScript.DEVANAGARI))
  }
}
