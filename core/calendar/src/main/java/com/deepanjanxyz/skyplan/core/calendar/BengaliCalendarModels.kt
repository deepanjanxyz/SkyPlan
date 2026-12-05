package com.deepanjanxyz.skyplan.core.calendar

enum class BengaliCalendarMode(val displayName: String, val subtitle: String) {
  DRIK_PANJIKA(
    displayName = "Indian Panjika (Drik)",
    subtitle = "Traditional West Bengal astronomical solar calendar",
  ),
  REVISED_SOLAR(
    displayName = "Revised Bangabda",
    subtitle = "Fixed 31/30-day solar calendar with leap-year Falgun",
  ),
}

enum class BengaliMonth(
  val indexZeroBased: Int,
  val englishName: String,
  val bengaliName: String,
  val season: BengaliSeason,
) {
  BOISHAKH(0, "Boishakh", "বৈশাখ", BengaliSeason.GRISHMO),
  JOISHTHO(1, "Joishtho", "জ্যৈষ্ঠ", BengaliSeason.GRISHMO),
  ASHARH(2, "Asharh", "আষাঢ়", BengaliSeason.BORSHA),
  SHRABON(3, "Shrabon", "শ্রাবণ", BengaliSeason.BORSHA),
  BHADRO(4, "Bhadro", "ভাদ্র", BengaliSeason.SHOROT),
  ASHWIN(5, "Ashwin", "আশ্বিন", BengaliSeason.SHOROT),
  KARTIK(6, "Kartik", "কার্তিক", BengaliSeason.HEMONTO),
  OGROHAYON(7, "Ogrohayon", "অগ্রহায়ণ", BengaliSeason.HEMONTO),
  POUSH(8, "Poush", "পৌষ", BengaliSeason.SHEET),
  MAGH(9, "Magh", "মাঘ", BengaliSeason.SHEET),
  FALGUN(10, "Falgun", "ফাল্গুন", BengaliSeason.BOSONTO),
  CHOITRO(11, "Choitro", "চৈত্র", BengaliSeason.BOSONTO);

  companion object {
    fun fromIndex(index: Int): BengaliMonth = entries[Math.floorMod(index, 12)]
  }
}

enum class BengaliSeason(val englishName: String, val bengaliName: String) {
  GRISHMO("Grishmo (Summer)", "গ্রীষ্ম"),
  BORSHA("Borsha (Monsoon)", "বর্ষা"),
  SHOROT("Shorot (Autumn)", "শরৎ"),
  HEMONTO("Hemonto (Late Autumn)", "হেমন্ত"),
  SHEET("Sheet (Winter)", "শীত"),
  BOSONTO("Bosonto (Spring)", "বসন্ত"),
}

enum class Paksha(val englishName: String, val bengaliName: String) {
  SHUKLA("Shukla Paksha", "শুক্লপক্ষ"),
  KRISHNA("Krishna Paksha", "কৃষ্ণপক্ষ"),
}

enum class CalendarDisplayFocus {
  COMBINED,
  BENGALI,
  ENGLISH,
}

enum class CalendarLayoutMode {
  MONTH_GRID,
  WEEK_STRIP,
  AGENDA,
}

enum class CalendarHighlightStyle(
  val todayAccentArgb: Long,
  val todayContainerArgb: Long,
) {
  TERRACOTTA(0xFFB0381FL, 0xFFFFDAD2L),
  SAFFRON_GOLD(0xFFB26A00L, 0xFFFFE6BDL),
  MONSOON_TEAL(0xFF006874L, 0xFFBCEBF2L),
  DEEP_INDIGO(0xFF3949ABL, 0xFFDCE1FFL),
}

data class PanchangInfo(
  val paksha: Paksha,
  val tithiNumber: Int, // 1..15
  val tithiEnglish: String,
  val tithiBengali: String,
  val nakshatraEnglish: String,
  val nakshatraBengali: String,
  val nakshatraIndex: Int = 0,
)

data class BengaliDate(
  val year: Int,
  val month: BengaliMonth,
  val dayOfMonth: Int,
  val monthLength: Int,
  val isLeapYear: Boolean,
  val weekdayEnglish: String,
  val weekdayBengali: String,
  val mode: BengaliCalendarMode,
) {
  val season: BengaliSeason
    get() = month.season

  fun formattedBengali(): String =
    "${BengaliNumerals.toBengali(dayOfMonth)} ${month.bengaliName}, ${BengaliNumerals.toBengali(year)} বঙ্গাব্দ"

  fun formattedEnglish(): String = "$dayOfMonth ${month.englishName} $year BS"
}

data class CalendarDayDetail(
  val gregorian: GregorianDate,
  val bengali: BengaliDate,
  val panchang: PanchangInfo,
  val sunriseFormatted: String,
  val sunsetFormatted: String,
  val festivalOrNote: String? = null,
  val events: List<CalendarMarkerEvent> = emptyList(),
)

object BengaliNumerals {
  private val DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

  fun toBengali(value: Int): String {
    if (value == 0) return "০"
    val neg = value < 0
    val absStr = kotlin.math.abs(value).toString()
    val sb = StringBuilder(if (neg) "-" else "")
    for (ch in absStr) {
      sb.append(if (ch in '0'..'9') DIGITS[ch - '0'] else ch)
    }
    return sb.toString()
  }

  fun toBengaliString(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      sb.append(if (ch in '0'..'9') DIGITS[ch - '0'] else ch)
    }
    return sb.toString()
  }
}
