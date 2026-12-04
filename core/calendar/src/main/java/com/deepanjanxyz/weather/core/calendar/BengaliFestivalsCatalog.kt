package com.deepanjanxyz.weather.core.calendar

import androidx.annotation.StringRes
import com.deepanjanxyz.weather.core.localization.R as LocR

enum class CalendarEventType {
  BENGALI_FESTIVAL,
  SANKRANTI,
  PUBLIC_HOLIDAY,
  CUSTOM_EVENT,
}

enum class FestivalKey(@StringRes val titleRes: Int) {
  POHELA_BOISHAKH(LocR.string.fest_pohela_boishakh),
  RABINDRA_JAYANTI(LocR.string.fest_rabindra_jayanti),
  NAZRUL_JAYANTI(LocR.string.fest_nazrul_jayanti),
  BAISHE_SHRABON(LocR.string.fest_baishe_shrabon),
  BHADRO_AUTUMN(LocR.string.fest_bhadro_autumn),
  POUSH_SANKRANTI(LocR.string.fest_poush_sankranti),
  CHOITRO_SANKRANTI(LocR.string.fest_choitro_sankranti),
  BHADRO_SANKRANTI(LocR.string.fest_bhadro_sankranti),
  MONTH_SANKRANTI(LocR.string.fest_month_sankranti_fmt),
  JAMAI_SHASHTHI(LocR.string.fest_jamai_shashthi),
  RATH_YATRA(LocR.string.fest_rath_yatra),
  JHULAN_RAKHI(LocR.string.fest_jhulan_rakhi),
  JANMASHTAMI(LocR.string.fest_janmashtami),
  MAHALAYA(LocR.string.fest_mahalaya),
  DURGA_SHASHTHI(LocR.string.fest_durga_shashthi),
  DURGA_SAPTAMI(LocR.string.fest_durga_saptami),
  DURGA_ASHTAMI(LocR.string.fest_durga_ashtami),
  DURGA_NAVAMI(LocR.string.fest_durga_navami),
  VIJAYA_DASHAMI(LocR.string.fest_vijaya_dashami),
  LAKSHMI_PUJA(LocR.string.fest_lakshmi_puja),
  KALI_PUJA(LocR.string.fest_kali_puja),
  BHAI_PHONTA(LocR.string.fest_bhai_phonta),
  JAGADDHATRI_PUJA(LocR.string.fest_jagaddhatri_puja),
  SARASWATI_PUJA(LocR.string.fest_saraswati_puja),
  SHIVARATRI(LocR.string.fest_shivaratri),
  DOL_JATRA(LocR.string.fest_dol_jatra),
  ENGLISH_NEW_YEAR(LocR.string.fest_english_new_year),
  VIVEKANANDA_JAYANTI(LocR.string.fest_vivekananda_jayanti),
  NETAJI_JAYANTI(LocR.string.fest_netaji_jayanti),
  REPUBLIC_DAY(LocR.string.fest_republic_day),
  EKUSHEY_FEBRUARY(LocR.string.fest_ekushey_february),
  INDEPENDENCE_DAY(LocR.string.fest_independence_day),
  GANDHI_JAYANTI(LocR.string.fest_gandhi_jayanti),
  CHRISTMAS(LocR.string.fest_christmas),
  PURNIMA(LocR.string.fest_purnima),
  AMAVASYA(LocR.string.fest_amavasya),
  EKADASHI(LocR.string.fest_ekadashi),
}

data class CalendarMarkerEvent(
  val title: String,
  val bengaliTitle: String? = null,
  val type: CalendarEventType,
  val festivalKey: FestivalKey? = null,
  val sankrantiMonth: BengaliMonth? = null,
)

object BengaliFestivalsCatalog {

  fun eventsForDate(
    date: GregorianDate,
    bengali: BengaliDate,
    panchang: PanchangInfo,
  ): List<CalendarMarkerEvent> {
    val result = mutableListOf<CalendarMarkerEvent>()

    // 1. Solar Sankrantis
    if (bengali.dayOfMonth == 1 && bengali.month == BengaliMonth.BOISHAKH) {
      result += CalendarMarkerEvent(
        "Pohela Boishakh (Bengali New Year)",
        "পহেলা বৈশাখ · শুভ নববর্ষ",
        CalendarEventType.BENGALI_FESTIVAL,
        FestivalKey.POHELA_BOISHAKH,
      )
    } else if (bengali.dayOfMonth == 25 && bengali.month == BengaliMonth.BOISHAKH) {
      result += CalendarMarkerEvent(
        "Rabindra Jayanti",
        "রবীন্দ্র জয়ন্তী",
        CalendarEventType.BENGALI_FESTIVAL,
        FestivalKey.RABINDRA_JAYANTI,
      )
    } else if (bengali.dayOfMonth == 11 && bengali.month == BengaliMonth.JOISHTHO) {
      result += CalendarMarkerEvent(
        "Nazrul Jayanti",
        "নজরুল জয়ন্তী",
        CalendarEventType.BENGALI_FESTIVAL,
        FestivalKey.NAZRUL_JAYANTI,
      )
    } else if (bengali.dayOfMonth == 22 && bengali.month == BengaliMonth.SHRABON) {
      result += CalendarMarkerEvent(
        "Baishe Shrabon",
        "বাইশে শ্রাবণ",
        CalendarEventType.BENGALI_FESTIVAL,
        FestivalKey.BAISHE_SHRABON,
      )
    } else if (bengali.dayOfMonth == 15 && bengali.month == BengaliMonth.BHADRO) {
      result += CalendarMarkerEvent(
        "Bhadro Mid-Autumn",
        "ভাদ্র উৎসব",
        CalendarEventType.BENGALI_FESTIVAL,
        FestivalKey.BHADRO_AUTUMN,
      )
    } else if (bengali.dayOfMonth == bengali.monthLength) {
      val label = when (bengali.month) {
        BengaliMonth.POUSH -> CalendarMarkerEvent(
          "Poush Sankranti (Makar Sankranti)",
          "পৌষ সংক্রান্তি",
          CalendarEventType.SANKRANTI,
          FestivalKey.POUSH_SANKRANTI,
        )
        BengaliMonth.CHOITRO -> CalendarMarkerEvent(
          "Chaitra Sankranti (Charak Puja)",
          "চৈত্র সংক্রান্তি · চড়ক পূজা",
          CalendarEventType.SANKRANTI,
          FestivalKey.CHOITRO_SANKRANTI,
        )
        BengaliMonth.BHADRO -> CalendarMarkerEvent(
          "Vishwakarma Puja / Bhadro Sankranti",
          "বিশ্বকর্মা পূজা · ভাদ্র সংক্রান্তি",
          CalendarEventType.SANKRANTI,
          FestivalKey.BHADRO_SANKRANTI,
        )
        else -> CalendarMarkerEvent(
          "${bengali.month.englishName} Sankranti",
          "${bengali.month.bengaliName} সংক্রান্তি",
          CalendarEventType.SANKRANTI,
          FestivalKey.MONTH_SANKRANTI,
          sankrantiMonth = bengali.month,
        )
      }
      result += label
    }

    // 2. Lunar-Solar Festivals
    when {
      bengali.month == BengaliMonth.JOISHTHO && panchang.paksha == Paksha.SHUKLA && panchang.tithiNumber == 6 ->
        result += CalendarMarkerEvent("Jamai Shashthi", "জামাই ষষ্ঠী", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.JAMAI_SHASHTHI)

      bengali.month == BengaliMonth.ASHARH && panchang.paksha == Paksha.SHUKLA && panchang.tithiNumber == 2 ->
        result += CalendarMarkerEvent("Rath Yatra", "রথযাত্রা", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.RATH_YATRA)

      bengali.month == BengaliMonth.SHRABON && panchang.paksha == Paksha.SHUKLA && panchang.tithiNumber == 15 ->
        result += CalendarMarkerEvent("Jhulan & Rakhi Purnima", "ঝুলন পূর্ণিমা · রাখী বন্ধন", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.JHULAN_RAKHI)

      bengali.month == BengaliMonth.BHADRO && panchang.paksha == Paksha.KRISHNA && panchang.tithiNumber == 8 ->
        result += CalendarMarkerEvent("Janmashtami", "জন্মাষ্টমী", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.JANMASHTAMI)

      (bengali.month == BengaliMonth.BHADRO || bengali.month == BengaliMonth.ASHWIN) &&
        panchang.paksha == Paksha.KRISHNA && panchang.tithiNumber == 15 ->
        result += CalendarMarkerEvent("Mahalaya (Pitri Paksha Ends)", "মহালয়া", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.MAHALAYA)

      bengali.month == BengaliMonth.ASHWIN && panchang.paksha == Paksha.SHUKLA -> {
        when (panchang.tithiNumber) {
          6 -> result += CalendarMarkerEvent("Durga Puja · Maha Shashthi", "দুর্গাপূজা · মহাষষ্ঠী", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.DURGA_SHASHTHI)
          7 -> result += CalendarMarkerEvent("Durga Puja · Maha Saptami", "দুর্গাপূজা · মহাসপ্তমী", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.DURGA_SAPTAMI)
          8 -> result += CalendarMarkerEvent("Durga Puja · Maha Ashtami", "দুর্গাপূজা · মহাষ্টমী", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.DURGA_ASHTAMI)
          9 -> result += CalendarMarkerEvent("Durga Puja · Maha Navami", "দুর্গাপূজা · মহানবমী", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.DURGA_NAVAMI)
          10 -> result += CalendarMarkerEvent("Vijaya Dashami", "বিজয়া দশমী", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.VIJAYA_DASHAMI)
          15 -> result += CalendarMarkerEvent("Kojagori Lakshmi Puja", "কোজাগরী লক্ষ্মীপূজা", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.LAKSHMI_PUJA)
        }
      }

      bengali.month == BengaliMonth.KARTIK && panchang.paksha == Paksha.KRISHNA && panchang.tithiNumber == 15 ->
        result += CalendarMarkerEvent("Kali Puja & Deepavali", "শ্যামা পূজা · দীপাবলি", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.KALI_PUJA)

      bengali.month == BengaliMonth.KARTIK && panchang.paksha == Paksha.SHUKLA && panchang.tithiNumber == 2 ->
        result += CalendarMarkerEvent("Bhai Phonta", "ভাইফোঁটা", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.BHAI_PHONTA)

      bengali.month == BengaliMonth.KARTIK && panchang.paksha == Paksha.SHUKLA && panchang.tithiNumber == 9 ->
        result += CalendarMarkerEvent("Jagaddhatri Puja (Navami)", "জগদ্ধাত্রী পূজা", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.JAGADDHATRI_PUJA)

      (bengali.month == BengaliMonth.MAGH && panchang.paksha == Paksha.SHUKLA && panchang.tithiNumber == 5) ->
        result += CalendarMarkerEvent("Saraswati Puja (Vasant Panchami)", "সরস্বতী পূজা · বসন্ত পঞ্চমী", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.SARASWATI_PUJA)

      (bengali.month == BengaliMonth.FALGUN && panchang.paksha == Paksha.KRISHNA && panchang.tithiNumber == 14) ->
        result += CalendarMarkerEvent("Maha Shivaratri", "মহাশিবরাত্রি", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.SHIVARATRI)

      (bengali.month == BengaliMonth.FALGUN && panchang.paksha == Paksha.SHUKLA && panchang.tithiNumber == 15) ->
        result += CalendarMarkerEvent("Dol Jatra (Holi)", "দোলযাত্রা · হোলি", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.DOL_JATRA)
    }

    // 3. Public & Cultural Holidays
    when {
      date.month == 1 && date.dayOfMonth == 1 ->
        result += CalendarMarkerEvent("English New Year", "ইংরেজি নববর্ষ", CalendarEventType.PUBLIC_HOLIDAY, FestivalKey.ENGLISH_NEW_YEAR)
      date.month == 1 && date.dayOfMonth == 12 ->
        result += CalendarMarkerEvent("Swami Vivekananda Jayanti", "স্বামী বিবেকানন্দ জয়ন্তী", CalendarEventType.PUBLIC_HOLIDAY, FestivalKey.VIVEKANANDA_JAYANTI)
      date.month == 1 && date.dayOfMonth == 23 ->
        result += CalendarMarkerEvent("Netaji Subhas Chandra Bose Jayanti", "নেতাজি জয়ন্তী", CalendarEventType.PUBLIC_HOLIDAY, FestivalKey.NETAJI_JAYANTI)
      date.month == 1 && date.dayOfMonth == 26 ->
        result += CalendarMarkerEvent("Republic Day of India", "প্রজাতন্ত্র দিবস", CalendarEventType.PUBLIC_HOLIDAY, FestivalKey.REPUBLIC_DAY)
      date.month == 2 && date.dayOfMonth == 21 ->
        result += CalendarMarkerEvent("Ekushey February (Mother Language Day)", "আন্তর্জাতিক মাতৃভাষা দিবস", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.EKUSHEY_FEBRUARY)
      date.month == 8 && date.dayOfMonth == 15 ->
        result += CalendarMarkerEvent("Independence Day of India", "স্বাধীনতা দিবস", CalendarEventType.PUBLIC_HOLIDAY, FestivalKey.INDEPENDENCE_DAY)
      date.month == 10 && date.dayOfMonth == 2 ->
        result += CalendarMarkerEvent("Gandhi Jayanti", "গান্ধী জয়ন্তী", CalendarEventType.PUBLIC_HOLIDAY, FestivalKey.GANDHI_JAYANTI)
      date.month == 12 && date.dayOfMonth == 25 ->
        result += CalendarMarkerEvent("Christmas Day (Boro Din)", "বড়দিন", CalendarEventType.PUBLIC_HOLIDAY, FestivalKey.CHRISTMAS)
    }

    // 4. Ekadashi / Purnima / Amavasya
    if (result.isEmpty()) {
      when {
        panchang.tithiEnglish == "Purnima" ->
          result += CalendarMarkerEvent("Purnima", "পূর্ণিমা", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.PURNIMA)
        panchang.tithiEnglish == "Amavasya" ->
          result += CalendarMarkerEvent("Amavasya", "অমাবস্যা", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.AMAVASYA)
        panchang.tithiNumber == 11 ->
          result += CalendarMarkerEvent("Ekadashi", "একাদশী", CalendarEventType.BENGALI_FESTIVAL, FestivalKey.EKADASHI)
      }
    }

    return result
  }
}
