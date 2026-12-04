package com.deepanjanxyz.weather.core.calendar

import android.content.Context
import com.deepanjanxyz.weather.core.localization.AppLanguage
import com.deepanjanxyz.weather.core.localization.LanguageStore
import com.deepanjanxyz.weather.core.localization.LocalizedNumerals
import com.deepanjanxyz.weather.core.localization.NumeralScript
import com.deepanjanxyz.weather.core.localization.R as LocR

object CalendarLocalizer {

  fun effectiveScript(context: Context, useRegionalNumerals: Boolean): NumeralScript {
    if (!useRegionalNumerals) return NumeralScript.LATIN
    val lang = LanguageStore.getLanguage(context)
    return if (lang == AppLanguage.ENGLISH) NumeralScript.BENGALI else lang.script
  }

  fun formatInt(context: Context, value: Int, useRegionalNumerals: Boolean): String =
    LocalizedNumerals.formatInt(value, effectiveScript(context, useRegionalNumerals))

  fun formatDigits(context: Context, input: String, useRegionalNumerals: Boolean): String =
    LocalizedNumerals.formatDigitsInString(input, effectiveScript(context, useRegionalNumerals))

  fun weekdaysShort(context: Context): List<String> =
    context.resources.getStringArray(LocR.array.weekdays_short).toList()

  fun weekdaysFull(context: Context): List<String> =
    context.resources.getStringArray(LocR.array.weekdays_full).toList()

  fun numeralsChipLabel(context: Context, useRegionalNumerals: Boolean): String =
    if (useRegionalNumerals) context.getString(LocR.string.cal_numerals_regional)
    else context.getString(LocR.string.cal_numerals_latin)
}

fun GregorianDate.localizedMonthName(context: Context): String =
  context.resources.getStringArray(LocR.array.gregorian_months)[month - 1]

fun GregorianDate.localizedShortMonthName(context: Context): String =
  context.resources.getStringArray(LocR.array.gregorian_months_short)[month - 1]

fun GregorianDate.localizedWeekdayName(context: Context): String =
  context.resources.getStringArray(LocR.array.weekdays_full)[dayOfWeekSundayZero]

fun GregorianDate.localizedShortWeekdayName(context: Context): String =
  context.resources.getStringArray(LocR.array.weekdays_short)[dayOfWeekSundayZero]

fun GregorianDate.localizedReadable(context: Context, useRegionalNumerals: Boolean = false): String {
  val d = CalendarLocalizer.formatInt(context, dayOfMonth, useRegionalNumerals)
  val y = CalendarLocalizer.formatInt(context, year, useRegionalNumerals)
  return "$d ${localizedMonthName(context)} $y"
}

fun GregorianDate.localizedShort(context: Context, useRegionalNumerals: Boolean = false): String {
  val d = CalendarLocalizer.formatInt(context, dayOfMonth, useRegionalNumerals)
  return "$d ${localizedShortMonthName(context)}"
}

fun BengaliMonth.localizedName(context: Context): String =
  context.resources.getStringArray(LocR.array.bengali_months)[indexZeroBased]

fun BengaliMonth.localizedShortName(context: Context): String =
  context.resources.getStringArray(LocR.array.bengali_months_short)[indexZeroBased]

fun BengaliSeason.localizedName(context: Context): String =
  context.resources.getStringArray(LocR.array.bengali_seasons)[ordinal]

fun BengaliCalendarMode.localizedName(context: Context): String =
  when (this) {
    BengaliCalendarMode.DRIK_PANJIKA -> context.getString(LocR.string.cal_mode_drik)
    BengaliCalendarMode.REVISED_SOLAR -> context.getString(LocR.string.cal_mode_revised)
  }

fun Paksha.localizedName(context: Context): String =
  when (this) {
    Paksha.SHUKLA -> context.getString(LocR.string.paksha_shukla)
    Paksha.KRISHNA -> context.getString(LocR.string.paksha_krishna)
  }

fun PanchangInfo.localizedTithi(context: Context): String =
  when {
    paksha == Paksha.SHUKLA && tithiNumber == 15 -> context.getString(LocR.string.tithi_purnima)
    paksha == Paksha.KRISHNA && tithiNumber == 15 -> context.getString(LocR.string.tithi_amavasya)
    else -> context.resources.getStringArray(LocR.array.tithi_names)[(tithiNumber - 1).coerceIn(0, 14)]
  }

fun PanchangInfo.localizedNakshatra(context: Context): String =
  context.resources.getStringArray(LocR.array.nakshatra_names)[nakshatraIndex.coerceIn(0, 26)]

fun PanchangInfo.localizedLine(context: Context): String =
  context.getString(
    LocR.string.cal_panchang_line_fmt,
    paksha.localizedName(context),
    localizedTithi(context),
    localizedNakshatra(context),
  )

fun BengaliDate.localizedFull(context: Context, useRegionalNumerals: Boolean): String {
  val d = CalendarLocalizer.formatInt(context, dayOfMonth, useRegionalNumerals)
  val y = CalendarLocalizer.formatInt(context, year, useRegionalNumerals)
  val era = context.getString(LocR.string.cal_era_bangabda)
  return context.getString(LocR.string.cal_bangabda_full_fmt, d, month.localizedName(context), y, era)
}

fun BengaliDate.localizedDayMonth(context: Context, useRegionalNumerals: Boolean): String {
  val d = CalendarLocalizer.formatInt(context, dayOfMonth, useRegionalNumerals)
  return "$d ${month.localizedName(context)}"
}

fun BengaliDate.localizedMonthYear(context: Context, useRegionalNumerals: Boolean): String {
  val y = CalendarLocalizer.formatInt(context, year, useRegionalNumerals)
  return "${month.localizedName(context)} $y"
}

fun CalendarMarkerEvent.localizedTitle(context: Context): String {
  val key = festivalKey ?: return title
  return if (key == FestivalKey.MONTH_SANKRANTI && sankrantiMonth != null) {
    context.getString(key.titleRes, sankrantiMonth.localizedName(context))
  } else {
    context.getString(key.titleRes)
  }
}

fun CalendarMarkerEvent.localizedTypeBadge(context: Context): String =
  when (type) {
    CalendarEventType.BENGALI_FESTIVAL -> context.getString(LocR.string.cal_puja_badge)
    CalendarEventType.SANKRANTI -> context.getString(LocR.string.cal_sankranti_badge)
    CalendarEventType.PUBLIC_HOLIDAY -> context.getString(LocR.string.cal_holiday_badge)
    CalendarEventType.CUSTOM_EVENT -> context.getString(LocR.string.cal_custom_badge)
  }

fun CalendarDisplayFocus.localizedLabel(context: Context): String =
  when (this) {
    CalendarDisplayFocus.COMBINED -> context.getString(LocR.string.cal_focus_combined)
    CalendarDisplayFocus.BENGALI -> context.getString(LocR.string.cal_focus_bengali)
    CalendarDisplayFocus.ENGLISH -> context.getString(LocR.string.cal_focus_english)
  }

fun CalendarDisplayFocus.localizedDesc(context: Context): String =
  when (this) {
    CalendarDisplayFocus.COMBINED -> context.getString(LocR.string.cal_focus_combined_desc)
    CalendarDisplayFocus.BENGALI -> context.getString(LocR.string.cal_focus_bengali_desc)
    CalendarDisplayFocus.ENGLISH -> context.getString(LocR.string.cal_focus_english_desc)
  }

fun CalendarLayoutMode.localizedLabel(context: Context): String =
  when (this) {
    CalendarLayoutMode.MONTH_GRID -> context.getString(LocR.string.cal_month_grid)
    CalendarLayoutMode.WEEK_STRIP -> context.getString(LocR.string.cal_layout_week)
    CalendarLayoutMode.AGENDA -> context.getString(LocR.string.cal_layout_agenda)
  }

fun CalendarHighlightStyle.localizedLabel(context: Context): String =
  when (this) {
    CalendarHighlightStyle.TERRACOTTA -> context.getString(LocR.string.cal_highlight_terracotta)
    CalendarHighlightStyle.SAFFRON_GOLD -> context.getString(LocR.string.cal_highlight_saffron)
    CalendarHighlightStyle.MONSOON_TEAL -> context.getString(LocR.string.cal_highlight_teal)
    CalendarHighlightStyle.DEEP_INDIGO -> context.getString(LocR.string.cal_highlight_indigo)
  }
