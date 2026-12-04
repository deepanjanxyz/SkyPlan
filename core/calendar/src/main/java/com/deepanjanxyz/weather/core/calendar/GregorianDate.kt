package com.deepanjanxyz.weather.core.calendar

import java.util.Calendar
import java.util.Locale

data class GregorianDate(
  val year: Int,
  val month: Int, // 1..12
  val dayOfMonth: Int, // 1..31
) : Comparable<GregorianDate> {

  init {
    require(month in 1..12) { "Invalid month: $month" }
    val maxDay = daysInMonth(year, month)
    require(dayOfMonth in 1..maxDay) { "Invalid day $dayOfMonth for $year-$month" }
  }

  // ISO: 1 = Monday .. 7 = Sunday
  val dayOfWeekIso: Int
    get() {
      val jdn = toJulianDayNumber()
      return ((jdn % 7) + 1) // JDN 0 was a Monday
    }

  // 0 = Sunday .. 6 = Saturday, matches the calendar grid
  val dayOfWeekSundayZero: Int
    get() = dayOfWeekIso % 7

  val monthNameEnglish: String
    get() = ENGLISH_MONTHS[month - 1]

  val shortMonthNameEnglish: String
    get() = ENGLISH_MONTHS_SHORT[month - 1]

  val weekdayNameEnglish: String
    get() = ENGLISH_WEEKDAYS[dayOfWeekSundayZero]

  val shortWeekdayNameEnglish: String
    get() = ENGLISH_WEEKDAYS_SHORT[dayOfWeekSundayZero]

  fun plusDays(days: Int): GregorianDate = fromJulianDayNumber(toJulianDayNumber() + days)

  fun plusMonths(months: Int): GregorianDate {
    val totalMonths = (year * 12 + (month - 1)) + months
    val newYear = Math.floorDiv(totalMonths, 12)
    val newMonth = Math.floorMod(totalMonths, 12) + 1
    val clampedDay = dayOfMonth.coerceAtMost(daysInMonth(newYear, newMonth))
    return GregorianDate(newYear, newMonth, clampedDay)
  }

  fun withDayOfMonth(day: Int): GregorianDate =
    GregorianDate(year, month, day.coerceIn(1, daysInMonth(year, month)))

  fun lengthOfMonth(): Int = daysInMonth(year, month)

  fun toIsoString(): String =
    String.format(Locale.US, "%04d-%02d-%02d", year, month, dayOfMonth)

  fun toReadableString(): String = "$dayOfMonth $monthNameEnglish $year"

  fun toShortString(): String = "$dayOfMonth $shortMonthNameEnglish"

  fun toJulianDayNumber(): Int {
    val a = (14 - month) / 12
    val y = year + 4800 - a
    val m = month + 12 * a - 3
    return dayOfMonth + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
  }

  fun toEpochMillisAt(hour: Int, minute: Int): Long {
    val cal = Calendar.getInstance()
    cal.set(year, month - 1, dayOfMonth, hour, minute, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  override fun compareTo(other: GregorianDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return dayOfMonth.compareTo(other.dayOfMonth)
  }

  companion object {
    private val ENGLISH_MONTHS =
      listOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
      )

    private val ENGLISH_MONTHS_SHORT =
      listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    val ENGLISH_WEEKDAYS =
      listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    val ENGLISH_WEEKDAYS_SHORT = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    fun today(): GregorianDate {
      val cal = Calendar.getInstance()
      return GregorianDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
      )
    }

    fun fromEpochMillis(millis: Long): GregorianDate {
      val cal = Calendar.getInstance().apply { timeInMillis = millis }
      return GregorianDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
      )
    }

    fun parseIso(iso: String): GregorianDate {
      val parts = iso.split("-")
      require(parts.size == 3) { "Invalid ISO date: $iso" }
      return GregorianDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
    }

    fun isLeapYear(year: Int): Boolean =
      (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInMonth(year: Int, month: Int): Int =
      when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> throw IllegalArgumentException("Invalid month: $month")
      }

    fun fromJulianDayNumber(jdn: Int): GregorianDate {
      val a = jdn + 32044
      val b = (4 * a + 3) / 146097
      val c = a - (146097 * b) / 4
      val d = (4 * c + 3) / 1461
      val e = c - (1461 * d) / 4
      val m = (5 * e + 2) / 153
      val day = e - (153 * m + 2) / 5 + 1
      val month = m + 3 - 12 * (m / 10)
      val year = 100 * b + d - 4800 + (m / 10)
      return GregorianDate(year, month, day)
    }
  }
}
