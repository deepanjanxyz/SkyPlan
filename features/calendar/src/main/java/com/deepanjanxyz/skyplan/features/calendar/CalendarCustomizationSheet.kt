package com.deepanjanxyz.skyplan.features.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarMode
import com.deepanjanxyz.skyplan.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.skyplan.core.calendar.CalendarHighlightStyle
import com.deepanjanxyz.skyplan.core.calendar.CalendarLayoutMode
import com.deepanjanxyz.skyplan.core.calendar.localizedLabel
import com.deepanjanxyz.skyplan.core.calendar.localizedName
import com.deepanjanxyz.skyplan.core.localization.AppLanguage
import com.deepanjanxyz.skyplan.core.localization.R as LocR

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CalendarCustomizationSheet(
  state: CalendarUiState,
  onLayoutModeChange: (CalendarLayoutMode) -> Unit,
  onDisplayFocusChange: (CalendarDisplayFocus) -> Unit,
  onHighlightStyleChange: (CalendarHighlightStyle) -> Unit,
  onCalendarModeChange: (BengaliCalendarMode) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onToggleNumerals: () -> Unit,
  onToggleBengaliDetails: (Boolean) -> Unit,
  onToggleGregorianDates: (Boolean) -> Unit,
  onTogglePujasAndFestivals: (Boolean) -> Unit,
  onToggleUserEventsAndReminders: (Boolean) -> Unit,
  onToggleWeatherIndicators: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(LocR.string.cal_customize_title),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
      )

      Text(
        text = stringResource(LocR.string.cal_layout_label),
        style = MaterialTheme.typography.labelLarge,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CalendarLayoutMode.entries.forEach { mode ->
          FilterChip(
            selected = state.layoutMode == mode,
            onClick = { onLayoutModeChange(mode) },
            label = { Text(mode.localizedLabel(context)) },
            modifier = Modifier.testTag("cal_layout_${mode.name.lowercase()}"),
          )
        }
      }

      Text(
        text = stringResource(LocR.string.cal_primary_focus_label),
        style = MaterialTheme.typography.labelLarge,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CalendarDisplayFocus.entries.forEach { focus ->
          FilterChip(
            selected = state.displayFocus == focus,
            onClick = { onDisplayFocusChange(focus) },
            label = { Text(focus.localizedLabel(context)) },
            modifier = Modifier.testTag("cal_focus_${focus.name.lowercase()}"),
          )
        }
      }

      Text(
        text = stringResource(LocR.string.cal_highlight_style_label),
        style = MaterialTheme.typography.labelLarge,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CalendarHighlightStyle.entries.forEach { style ->
          val swatchColor = Color(style.todayAccentArgb)
          FilterChip(
            selected = state.highlightStyle == style,
            onClick = { onHighlightStyleChange(style) },
            leadingIcon = {
              Box(
                modifier = Modifier.size(12.dp).clip(CircleShape).background(swatchColor)
              )
            },
            label = { Text(style.localizedLabel(context)) },
            modifier = Modifier.testTag("cal_highlight_${style.name.lowercase()}"),
          )
        }
      }

      HorizontalDivider()

      Text(
        text = stringResource(LocR.string.cal_visibility_layers_label),
        style = MaterialTheme.typography.labelLarge,
      )
      LayerSwitchRow(
        label = stringResource(LocR.string.cal_toggle_bengali_details),
        checked = state.showBengaliDetails,
        onCheckedChange = onToggleBengaliDetails,
      )
      LayerSwitchRow(
        label = stringResource(LocR.string.cal_toggle_gregorian_dates),
        checked = state.showGregorianDates,
        onCheckedChange = onToggleGregorianDates,
      )
      LayerSwitchRow(
        label = stringResource(LocR.string.cal_toggle_pujas_festivals),
        checked = state.showPujasAndFestivals,
        onCheckedChange = onTogglePujasAndFestivals,
      )
      LayerSwitchRow(
        label = stringResource(LocR.string.cal_toggle_user_events),
        checked = state.showUserEventsAndReminders,
        onCheckedChange = onToggleUserEventsAndReminders,
      )
      LayerSwitchRow(
        label = stringResource(LocR.string.cal_toggle_weather_rain),
        checked = state.showWeatherIndicators,
        onCheckedChange = onToggleWeatherIndicators,
      )

      HorizontalDivider()

      Text(
        text = stringResource(LocR.string.settings_calendar_system),
        style = MaterialTheme.typography.labelLarge,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BengaliCalendarMode.entries.forEach { calMode ->
          FilterChip(
            selected = state.calendarMode == calMode,
            onClick = { onCalendarModeChange(calMode) },
            label = { Text(calMode.localizedName(context)) },
          )
        }
      }

      LayerSwitchRow(
        label = stringResource(LocR.string.settings_regional_numerals),
        checked = state.useBengaliNumerals,
        onCheckedChange = { onToggleNumerals() },
      )

      Text(
        text = stringResource(LocR.string.settings_language_title),
        style = MaterialTheme.typography.labelLarge,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppLanguage.entries.forEach { lang ->
          FilterChip(
            selected = state.language == lang,
            onClick = { onLanguageChange(lang) },
            label = { Text(lang.nativeName) },
          )
        }
      }

      Spacer(Modifier.height(4.dp))
    }
  }
}

@Composable
private fun LayerSwitchRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.weight(1f).padding(end = 12.dp),
    )
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
