package com.deepanjanxyz.weather.core.calendar

import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

object BengaliCalendarEngine {

  private val BENGALI_WEEKDAYS =
    listOf("রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার")

  private val TITHI_NAMES_ENGLISH =
    listOf(
      "Pratipada",
      "Dwitiya",
      "Tritiya",
      "Chaturthi",
      "Panchami",
      "Shashthi",
      "Saptami",
      "Ashtami",
      "Navami",
      "Dashami",
      "Ekadashi",
      "Dwadashi",
      "Trayodashi",
      "Chaturdashi",
    )

  private val TITHI_NAMES_BENGALI =
    listOf(
      "প্রতিপদ",
      "দ্বিতীয়া",
      "তৃতীয়া",
      "চতুর্থী",
      "পঞ্চমী",
      "ষষ্ঠী",
      "সপ্তমী",
      "অষ্টমী",
      "নবমী",
      "দশমী",
      "একাদশী",
      "দ্বাদশী",
      "ত্রয়োদশী",
      "চতুর্দশী",
    )

  private val NAKSHATRAS_ENGLISH =
    listOf(
      "Ashwini",
      "Bharani",
      "Krittika",
      "Rohini",
      "Mrigashira",
      "Ardra",
      "Punarvasu",
      "Pushya",
      "Ashlesha",
      "Magha",
      "Purva Phalguni",
      "Uttara Phalguni",
      "Hasta",
      "Chitra",
      "Swati",
      "Vishakha",
      "Anuradha",
      "Jyeshtha",
      "Mula",
      "Purva Ashadha",
      "Uttara Ashadha",
      "Shravana",
      "Dhanishta",
      "Shatabhisha",
      "Purva Bhadrapada",
      "Uttara Bhadrapada",
      "Revati",
    )

  private val NAKSHATRAS_BENGALI =
    listOf(
      "অশ্বিনী",
      "ভরণী",
      "কৃত্তিকা",
      "রোহিণী",
      "মৃগশিরা",
      "আর্দ্রা",
      "পুনর্বসু",
      "পুষ্যা",
      "অশ্লেষা",
      "মঘা",
      "পূর্বফাল্গুনী",
      "উত্তরফাল্গুনী",
      "হস্তা",
      "চিত্রা",
      "স্বাতী",
      "বিশাখা",
      "অনুরাধা",
      "জ্যেষ্ঠা",
      "মূলা",
      "পূর্বাষাঢ়া",
      "উত্তরাষাঢ়া",
      "শ্রবণা",
      "ধনিষ্ঠা",
      "শতভিষা",
      "পূর্বভাদ্রপদ",
      "উত্তরভাদ্রপদ",
      "রেবতী",
    )

  fun convert(
    date: GregorianDate,
    mode: BengaliCalendarMode = BengaliCalendarMode.DRIK_PANJIKA,
  ): BengaliDate {
    return when (mode) {
      BengaliCalendarMode.DRIK_PANJIKA -> convertDrikPanjika(date)
      BengaliCalendarMode.REVISED_SOLAR -> convertRevisedSolar(date)
    }
  }

  fun getDayDetail(
    date: GregorianDate,
    mode: BengaliCalendarMode = BengaliCalendarMode.DRIK_PANJIKA,
    latitude: Double = SolarTimesCalculator.KOLKATA_LAT,
    longitude: Double = SolarTimesCalculator.KOLKATA_LON,
    overrideSunrise: String? = null,
    overrideSunset: String? = null,
  ): CalendarDayDetail {
    val bengali = convert(date, mode)
    val panchang = computePanchang(date)
    val solar = SolarTimesCalculator.calculate(date, latitude, longitude)
    val events = BengaliFestivalsCatalog.eventsForDate(date, bengali, panchang)
    return CalendarDayDetail(
      gregorian = date,
      bengali = bengali,
      panchang = panchang,
      sunriseFormatted = overrideSunrise ?: solar.sunriseFormatted,
      sunsetFormatted = overrideSunset ?: solar.sunsetFormatted,
      festivalOrNote = events.firstOrNull()?.let { evt ->
        if (evt.bengaliTitle != null) "${evt.title} · ${evt.bengaliTitle}" else evt.title
      },
      events = events,
    )
  }

  // Panjika rule: a solar month starts at the sunrise (about 05:30 IST) when the
  // sun enters the next sidereal sign (Lahiri ayanamsha).
  private fun convertDrikPanjika(date: GregorianDate): BengaliDate {
    val targetJdn = date.toJulianDayNumber()
    // approximate Gregorian year of Boishakh 1
    val approxStartGregYear =
      if (date.month < 4 || (date.month == 4 && date.dayOfMonth < 14)) {
        date.year - 1
      } else {
        date.year
      }

    var boishakhStartJdn = findMonthStartJdn(approxStartGregYear, 0)
    var bengaliYear = approxStartGregYear - 593
    if (targetJdn < boishakhStartJdn) {
      val prevGregYear = approxStartGregYear - 1
      boishakhStartJdn = findMonthStartJdn(prevGregYear, 0)
      bengaliYear = prevGregYear - 593
    } else {
      val nextYearBoishakh = findMonthStartJdn(approxStartGregYear + 1, 0)
      if (targetJdn >= nextYearBoishakh) {
        boishakhStartJdn = nextYearBoishakh
        bengaliYear = (approxStartGregYear + 1) - 593
      }
    }

    // start JDN of each of the 12 months, plus next Boishakh
    val monthStarts = IntArray(13)
    val baseGregYear = bengaliYear + 593
    monthStarts[0] = boishakhStartJdn
    for (m in 1..11) {
      // about 30.44 days per month
      val guessJdn = boishakhStartJdn + (m * 30.44).toInt()
      monthStarts[m] = findMonthStartJdnNear(guessJdn, m)
    }
    monthStarts[12] = findMonthStartJdn(baseGregYear + 1, 0)

    var foundMonth = 0
    for (m in 0..11) {
      if (targetJdn >= monthStarts[m] && targetJdn < monthStarts[m + 1]) {
        foundMonth = m
        break
      }
    }

    val dayOfMonth = (targetJdn - monthStarts[foundMonth]) + 1
    val monthLength = monthStarts[foundMonth + 1] - monthStarts[foundMonth]
    val yearLength = monthStarts[12] - monthStarts[0]
    val weekdayIdx = date.dayOfWeekSundayZero

    return BengaliDate(
      year = bengaliYear,
      month = BengaliMonth.fromIndex(foundMonth),
      dayOfMonth = dayOfMonth,
      monthLength = monthLength,
      isLeapYear = yearLength > 365,
      weekdayEnglish = date.weekdayNameEnglish,
      weekdayBengali = BENGALI_WEEKDAYS[weekdayIdx],
      mode = BengaliCalendarMode.DRIK_PANJIKA,
    )
  }

  // Revised Bangabda: Boishakh 1 = 14 April, first 5 months 31 days, rest 30.
  private fun convertRevisedSolar(date: GregorianDate): BengaliDate {
    val targetJdn = date.toJulianDayNumber()
    val startGregYear =
      if (date.month < 4 || (date.month == 4 && date.dayOfMonth < 14)) {
        date.year - 1
      } else {
        date.year
      }
    val boishakhStart = GregorianDate(startGregYear, 4, 14).toJulianDayNumber()
    val bengaliYear = startGregYear - 593
    val isLeap = GregorianDate.isLeapYear(startGregYear + 1)
    val lengths =
      intArrayOf(
        31,
        31,
        31,
        31,
        31,
        30,
        30,
        30,
        30,
        30,
        if (isLeap) 31 else 30,
        30,
      )

    var remaining = targetJdn - boishakhStart
    var monthIdx = 0
    while (monthIdx < 11 && remaining >= lengths[monthIdx]) {
      remaining -= lengths[monthIdx]
      monthIdx++
    }
    val weekdayIdx = date.dayOfWeekSundayZero

    return BengaliDate(
      year = bengaliYear,
      month = BengaliMonth.fromIndex(monthIdx),
      dayOfMonth = remaining + 1,
      monthLength = lengths[monthIdx],
      isLeapYear = isLeap,
      weekdayEnglish = date.weekdayNameEnglish,
      weekdayBengali = BENGALI_WEEKDAYS[weekdayIdx],
      mode = BengaliCalendarMode.REVISED_SOLAR,
    )
  }

  private fun findMonthStartJdn(gregYearForBoishakh: Int, monthIndex: Int): Int {
    val approxDate =
      GregorianDate(gregYearForBoishakh, 4, 14).plusDays((monthIndex * 30.44).toInt())
    return findMonthStartJdnNear(approxDate.toJulianDayNumber(), monthIndex)
  }

  private fun findMonthStartJdnNear(guessJdn: Int, monthIndex: Int): Int {
    val targetLon = monthIndex * 30.0
    // scan around the estimate
    for (offset in -6..6) {
      val jdn = guessJdn + offset
      val lonPrev = siderealSunLongitudeAtSunrise(jdn - 1)
      val lonCurr = siderealSunLongitudeAtSunrise(jdn)
      if (crossedDegree(lonPrev, lonCurr, targetLon)) {
        return jdn
      }
    }
    return guessJdn
  }

  private fun crossedDegree(prev: Double, curr: Double, target: Double): Boolean {
    val dPrev = normalizeDeg(prev - target)
    val dCurr = normalizeDeg(curr - target)
    // wrapped past the target: 350..360 -> 0..10
    return dPrev > 340.0 && dCurr < 20.0
  }

  // sidereal sun longitude at 00:00 UTC (sunrise IST), so JD = jdn - 0.5
  internal fun siderealSunLongitudeAtSunrise(jdn: Int): Double {
    val jd = jdn - 0.5
    val t = (jd - 2451545.0) / 36525.0
    val tropicalSun = apparentTropicalSunLongitude(jd)
    val lahiriAyanamsha = 23.857092 + 1.396971 * t
    return normalizeDeg(tropicalSun - lahiriAyanamsha)
  }

  private fun apparentTropicalSunLongitude(jd: Double): Double {
    val n = jd - 2451545.0
    val t = n / 36525.0
    val l0 = normalizeDeg(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
    val m = normalizeDeg(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
    val mRad = Math.toRadians(m)
    val c =
      (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(mRad) +
        (0.019993 - 0.000101 * t) * sin(2.0 * mRad) +
        0.000289 * sin(3.0 * mRad)
    val trueLon = l0 + c
    val omega = Math.toRadians(125.04 - 1934.136 * t)
    return normalizeDeg(trueLon - 0.00569 - 0.00478 * sin(omega))
  }

  private fun moonTropicalLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val lPrime = normalizeDeg(218.3164477 + 481267.88123421 * t)
    val d = Math.toRadians(normalizeDeg(297.8501921 + 445267.1114034 * t))
    val m = Math.toRadians(normalizeDeg(357.5291092 + 35999.0502909 * t))
    val mPrime = Math.toRadians(normalizeDeg(134.9633964 + 477198.8675055 * t))
    val f = Math.toRadians(normalizeDeg(93.2720950 + 483202.0175233 * t))

    val lonCorrection =
      6.288774 * sin(mPrime) +
        1.274027 * sin(2.0 * d - mPrime) +
        0.658314 * sin(2.0 * d) +
        0.213618 * sin(2.0 * mPrime) -
        0.185116 * sin(m) -
        0.114332 * sin(2.0 * f) +
        0.058793 * sin(2.0 * d - 2.0 * mPrime) +
        0.057066 * sin(2.0 * d - m - mPrime) +
        0.053322 * sin(2.0 * d + mPrime) +
        0.045758 * sin(2.0 * d - m)

    return normalizeDeg(lPrime + lonCorrection)
  }

  fun computePanchang(date: GregorianDate): PanchangInfo {
    val jd = date.toJulianDayNumber() - 0.5 // 05:30 IST
    val t = (jd - 2451545.0) / 36525.0
    val sunLon = apparentTropicalSunLongitude(jd)
    val moonLon = moonTropicalLongitude(jd)
    val lahiri = 23.857092 + 1.396971 * t

    val elongation = normalizeDeg(moonLon - sunLon)
    val tithiIndexZeroBased = floor(elongation / 12.0).toInt().coerceIn(0, 29)
    val paksha = if (tithiIndexZeroBased < 15) Paksha.SHUKLA else Paksha.KRISHNA
    val tithiInPaksha = (tithiIndexZeroBased % 15) + 1

    val (tithiEn, tithiBn) =
      when {
        tithiIndexZeroBased == 14 -> "Purnima" to "পূর্ণিমা"
        tithiIndexZeroBased == 29 -> "Amavasya" to "অমাবস্যা"
        else -> TITHI_NAMES_ENGLISH[tithiInPaksha - 1] to TITHI_NAMES_BENGALI[tithiInPaksha - 1]
      }

    val siderealMoon = normalizeDeg(moonLon - lahiri)
    val nakshatraIdx = floor(siderealMoon / (360.0 / 27.0)).toInt().coerceIn(0, 26)

    return PanchangInfo(
      paksha = paksha,
      tithiNumber = tithiInPaksha,
      tithiEnglish = tithiEn,
      tithiBengali = tithiBn,
      nakshatraEnglish = NAKSHATRAS_ENGLISH[nakshatraIdx],
      nakshatraBengali = NAKSHATRAS_BENGALI[nakshatraIdx],
      nakshatraIndex = nakshatraIdx,
    )
  }

  private fun notableDay(bengali: BengaliDate, panchang: PanchangInfo): String? {
    return when {
      bengali.month == BengaliMonth.BOISHAKH && bengali.dayOfMonth == 1 ->
        "Pohela Boishakh · শুভ নববর্ষ"
      bengali.month == BengaliMonth.BOISHAKH && bengali.dayOfMonth == 25 ->
        "Rabindra Jayanti · রবীন্দ্র জয়ন্তী"
      bengali.month == BengaliMonth.POUSH && bengali.dayOfMonth == bengali.monthLength ->
        "Poush Sankranti · পৌষ সংক্রান্তি"
      bengali.month == BengaliMonth.CHOITRO && bengali.dayOfMonth == bengali.monthLength ->
        "Chaitra Sankranti · চৈত্র সংক্রান্তি"
      panchang.tithiEnglish == "Purnima" -> "Purnima · পূর্ণিমা"
      panchang.tithiEnglish == "Amavasya" -> "Amavasya · অমাবস্যা"
      panchang.tithiNumber == 11 -> "Ekadashi · একাদশী"
      else -> null
    }
  }

  private fun normalizeDeg(angle: Double): Double {
    val mod = angle % 360.0
    return if (mod < 0.0) mod + 360.0 else mod
  }
}
