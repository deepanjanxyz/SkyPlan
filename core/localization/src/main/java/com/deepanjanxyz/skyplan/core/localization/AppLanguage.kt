package com.deepanjanxyz.skyplan.core.localization

import java.util.Locale

enum class NumeralScript(val digits: CharArray) {
  LATIN(charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')),
  BENGALI(charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')),
  DEVANAGARI(charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')),
}

// adding a language: an entry here plus res/values-<tag>/strings.xml
enum class AppLanguage(
  val tag: String,
  val nativeName: String,
  val script: NumeralScript,
  val supportsRegionalNumeralsByDefault: Boolean,
) {
  ENGLISH(
    tag = "en",
    nativeName = "English",
    script = NumeralScript.LATIN,
    supportsRegionalNumeralsByDefault = false,
  ),
  BENGALI(
    tag = "bn",
    nativeName = "বাংলা",
    script = NumeralScript.BENGALI,
    supportsRegionalNumeralsByDefault = true,
  ),
  HINDI(
    tag = "hi",
    nativeName = "हिन्दी",
    script = NumeralScript.DEVANAGARI,
    supportsRegionalNumeralsByDefault = true,
  );

  fun toLocale(): Locale = Locale.forLanguageTag(tag)

  /**
   * The digit script this language should render numbers in. English keeps Latin
   * digits even when regional numerals are enabled, which the calendar layer used
   * to get wrong by forcing Bengali digits on English.
   */
  fun numeralScript(useRegionalNumerals: Boolean): NumeralScript =
    if (useRegionalNumerals) script else NumeralScript.LATIN

  companion object {
    val DEFAULT: AppLanguage = ENGLISH

    val supportedLanguages: List<AppLanguage>
      get() = entries

    fun fromTag(tag: String?): AppLanguage {
      if (tag.isNullOrBlank()) return DEFAULT
      val normalized = tag.trim().lowercase(Locale.US)
      val base = normalized.substringBefore('-').substringBefore('_')
      return entries.firstOrNull { it.tag.equals(normalized, ignoreCase = true) || it.tag == base }
        ?: DEFAULT
    }
  }
}
