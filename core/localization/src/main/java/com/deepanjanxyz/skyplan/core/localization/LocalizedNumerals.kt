package com.deepanjanxyz.skyplan.core.localization

import android.content.Context

object LocalizedNumerals {

  fun formatInt(value: Int, script: NumeralScript): String {
    if (script == NumeralScript.LATIN) return value.toString()
    if (value == 0) return script.digits[0].toString()
    val neg = value < 0
    val absStr = kotlin.math.abs(value).toString()
    val sb = StringBuilder(if (neg) "-" else "")
    for (ch in absStr) {
      sb.append(if (ch in '0'..'9') script.digits[ch - '0'] else ch)
    }
    return sb.toString()
  }

  fun formatDigitsInString(input: String, script: NumeralScript): String {
    if (script == NumeralScript.LATIN) return input
    val sb = StringBuilder(input.length)
    for (ch in input) {
      sb.append(if (ch in '0'..'9') script.digits[ch - '0'] else ch)
    }
    return sb.toString()
  }

  fun formatHour24(
    context: Context,
    hour24: Int,
    script: NumeralScript = NumeralScript.LATIN,
  ): String {
    val amPm =
      if (hour24 < 12) context.getString(R.string.time_period_am)
      else context.getString(R.string.time_period_pm)
    val h12 =
      when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
      }
    return formatDigitsInString(context.getString(R.string.fmt_hour_period, h12, amPm), script)
  }

  fun formatHourMinute(
    context: Context,
    hour24: Int,
    minute: Int,
    script: NumeralScript = NumeralScript.LATIN,
  ): String {
    val amPm =
      if (hour24 < 12) context.getString(R.string.time_period_am)
      else context.getString(R.string.time_period_pm)
    val h12 =
      when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
      }
    return formatDigitsInString(
      context.getString(R.string.fmt_hour_minute_period, h12, minute, amPm),
      script,
    )
  }
}
