package com.deepanjanxyz.skyplan.features.widgets

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceTheme
import androidx.glance.color.ColorProvider
import androidx.glance.unit.ColorProvider as FixedColorProvider
import com.deepanjanxyz.skyplan.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.skyplan.core.calendar.CalendarHighlightStyle
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import kotlinx.serialization.Serializable

enum class WidgetKind(@StringRes val titleRes: Int) {
  WEATHER(LocR.string.widget_kind_weather),
  CLOCK_DATE(LocR.string.widget_kind_clock),
  REMINDERS(LocR.string.widget_kind_reminders),
  QUICK_SET(LocR.string.widget_kind_quick_set),
  CALENDAR_GRID(LocR.string.widget_kind_calendar_grid),
  CALENDAR_AGENDA(LocR.string.widget_kind_calendar_agenda),
}

@Serializable
enum class WidgetThemeStyle(@StringRes val labelRes: Int) {
  AUTO(LocR.string.widget_theme_auto),
  LIGHT(LocR.string.widget_theme_light),
  DARK(LocR.string.widget_theme_dark),
  TINTED(LocR.string.widget_theme_tinted),
}

@Serializable
enum class WidgetUnitOverride(@StringRes val labelRes: Int) {
  FOLLOW_APP(LocR.string.widget_override_app),
  CELSIUS(LocR.string.widget_override_c),
  FAHRENHEIT(LocR.string.widget_override_f),
}

@Serializable
enum class WidgetNumeralOverride(@StringRes val labelRes: Int) {
  FOLLOW_APP(LocR.string.widget_override_app),
  BENGALI(LocR.string.widget_override_regional),
  ENGLISH(LocR.string.widget_override_english),
}

@Serializable
data class WeatherWidgetConfig(
  val themeStyle: WidgetThemeStyle = WidgetThemeStyle.AUTO,
  val unitOverride: WidgetUnitOverride = WidgetUnitOverride.FOLLOW_APP,
  val showFeelsLike: Boolean = true,
  val showRainForecast: Boolean = true,
  val showWindAndSun: Boolean = true,
  val showCoordinates: Boolean = true,
)

@Serializable
data class ClockDateWidgetConfig(
  val themeStyle: WidgetThemeStyle = WidgetThemeStyle.AUTO,
  val numeralOverride: WidgetNumeralOverride = WidgetNumeralOverride.FOLLOW_APP,
  val showClock: Boolean = true,
  val showBengaliDate: Boolean = true,
  val showSeason: Boolean = true,
  val showGregorianDate: Boolean = true,
)

@Serializable
data class RemindersWidgetConfig(
  val themeStyle: WidgetThemeStyle = WidgetThemeStyle.AUTO,
  val showRainBadge: Boolean = true,
  val showBengaliDate: Boolean = true,
)

@Serializable
data class QuickSetWidgetConfig(
  val themeStyle: WidgetThemeStyle = WidgetThemeStyle.AUTO,
  val showWeather: Boolean = true,
  val showBengaliDate: Boolean = true,
)

@Serializable
data class CalendarGridWidgetConfig(
  val themeStyle: WidgetThemeStyle = WidgetThemeStyle.AUTO,
  val numeralOverride: WidgetNumeralOverride = WidgetNumeralOverride.FOLLOW_APP,
  val displayFocus: CalendarDisplayFocus = CalendarDisplayFocus.COMBINED,
  val highlightStyle: CalendarHighlightStyle = CalendarHighlightStyle.TERRACOTTA,
  val showTithiAndSeason: Boolean = true,
  val showEventDots: Boolean = true,
)

@Serializable
data class CalendarAgendaWidgetConfig(
  val themeStyle: WidgetThemeStyle = WidgetThemeStyle.AUTO,
  val numeralOverride: WidgetNumeralOverride = WidgetNumeralOverride.FOLLOW_APP,
  val displayFocus: CalendarDisplayFocus = CalendarDisplayFocus.COMBINED,
  val showFestivals: Boolean = true,
  val showReminders: Boolean = true,
  val showRainAlerts: Boolean = true,
)

data class WidgetColorTokens(
  val surface: androidx.glance.unit.ColorProvider,
  val cardSurface: androidx.glance.unit.ColorProvider,
  val primary: androidx.glance.unit.ColorProvider,
  val onSurface: androidx.glance.unit.ColorProvider,
  val onSurfaceVariant: androidx.glance.unit.ColorProvider,
  val primaryContainer: androidx.glance.unit.ColorProvider,
  val onPrimaryContainer: androidx.glance.unit.ColorProvider,
  val secondaryContainer: androidx.glance.unit.ColorProvider,
  val onSecondaryContainer: androidx.glance.unit.ColorProvider,
  val rainContainer: androidx.glance.unit.ColorProvider,
  val onRainContainer: androidx.glance.unit.ColorProvider,
)

@Composable
fun resolveWidgetColors(style: WidgetThemeStyle): WidgetColorTokens {
  return when (style) {
    WidgetThemeStyle.AUTO ->
      WidgetColorTokens(
        surface = GlanceTheme.colors.surface,
        cardSurface = GlanceTheme.colors.surfaceVariant,
        primary = GlanceTheme.colors.primary,
        onSurface = GlanceTheme.colors.onSurface,
        onSurfaceVariant = GlanceTheme.colors.onSurfaceVariant,
        primaryContainer = GlanceTheme.colors.primaryContainer,
        onPrimaryContainer = GlanceTheme.colors.onPrimaryContainer,
        secondaryContainer = GlanceTheme.colors.secondaryContainer,
        onSecondaryContainer = GlanceTheme.colors.onSecondaryContainer,
        rainContainer = GlanceTheme.colors.tertiaryContainer,
        onRainContainer = GlanceTheme.colors.onTertiaryContainer,
      )
    WidgetThemeStyle.LIGHT ->
      WidgetColorTokens(
        surface = FixedColorProvider(Color(0xFFFFFBF8)),
        cardSurface = FixedColorProvider(Color(0xFFF6ECE6)),
        primary = FixedColorProvider(Color(0xFFB0381F)),
        onSurface = FixedColorProvider(Color(0xFF1F1B16)),
        onSurfaceVariant = FixedColorProvider(Color(0xFF53433E)),
        primaryContainer = FixedColorProvider(Color(0xFFFFDAD2)),
        onPrimaryContainer = FixedColorProvider(Color(0xFF3E0400)),
        secondaryContainer = FixedColorProvider(Color(0xFFEBE0DA)),
        onSecondaryContainer = FixedColorProvider(Color(0xFF2B211D)),
        rainContainer = FixedColorProvider(Color(0xFFD6E6FA)),
        onRainContainer = FixedColorProvider(Color(0xFF0E2C47)),
      )
    WidgetThemeStyle.DARK ->
      WidgetColorTokens(
        surface = FixedColorProvider(Color(0xFF181312)),
        cardSurface = FixedColorProvider(Color(0xFF261E1C)),
        primary = FixedColorProvider(Color(0xFFFFB4A4)),
        onSurface = FixedColorProvider(Color(0xFFF6ECE7)),
        onSurfaceVariant = FixedColorProvider(Color(0xFFD5C3BD)),
        primaryContainer = FixedColorProvider(Color(0xFF6B1E0D)),
        onPrimaryContainer = FixedColorProvider(Color(0xFFFFDAD2)),
        secondaryContainer = FixedColorProvider(Color(0xFF3A2E2B)),
        onSecondaryContainer = FixedColorProvider(Color(0xFFF2DFD9)),
        rainContainer = FixedColorProvider(Color(0xFF1A3A54)),
        onRainContainer = FixedColorProvider(Color(0xFFCFE6FC)),
      )
    WidgetThemeStyle.TINTED ->
      WidgetColorTokens(
        surface = ColorProvider(day = Color(0xFFFFEFEA), night = Color(0xFF301712)),
        cardSurface = ColorProvider(day = Color(0xFFFFE1D8), night = Color(0xFF42211A)),
        primary = ColorProvider(day = Color(0xFFA62F17), night = Color(0xFFFFB4A4)),
        onSurface = ColorProvider(day = Color(0xFF2B120C), night = Color(0xFFFFEDE8)),
        onSurfaceVariant = ColorProvider(day = Color(0xFF663C32), night = Color(0xFFE5BEB4)),
        primaryContainer = ColorProvider(day = Color(0xFFD45235), night = Color(0xFF8C2610)),
        onPrimaryContainer = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFFFFEDE8)),
        secondaryContainer = ColorProvider(day = Color(0xFFF7D6CB), night = Color(0xFF4D2920)),
        onSecondaryContainer = ColorProvider(day = Color(0xFF381911), night = Color(0xFFFADBD1)),
        rainContainer = ColorProvider(day = Color(0xFFD2E4F8), night = Color(0xFF1F3C56)),
        onRainContainer = ColorProvider(day = Color(0xFF102A43), night = Color(0xFFD5E7FA)),
      )
  }
}
