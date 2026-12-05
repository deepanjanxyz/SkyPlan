package com.deepanjanxyz.skyplan.features.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.weather.HourlyForecastItem
import com.deepanjanxyz.skyplan.core.weather.TemperatureFormatter
import com.deepanjanxyz.skyplan.core.weather.WeatherCondition
import com.deepanjanxyz.skyplan.core.weather.localizedHour
import com.deepanjanxyz.skyplan.core.weather.localizedLabel

fun weatherIconFor(condition: WeatherCondition, isDay: Boolean = true): ImageVector =
  when (condition) {
    WeatherCondition.CLEAR_SKY -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    WeatherCondition.PARTLY_CLOUDY -> Icons.Rounded.FilterDrama
    WeatherCondition.OVERCAST -> Icons.Rounded.Cloud
    WeatherCondition.FOG -> Icons.Rounded.BlurOn
    WeatherCondition.DRIZZLE -> Icons.Rounded.Grain
    WeatherCondition.RAIN, WeatherCondition.HEAVY_RAIN -> Icons.Rounded.Umbrella
    WeatherCondition.SNOW -> Icons.Rounded.AcUnit
    WeatherCondition.THUNDERSTORM -> Icons.Rounded.Thunderstorm
  }

@Composable
fun HourlyWeatherTimelineStrip(
  hourly: List<HourlyForecastItem>,
  useFahrenheit: Boolean,
  modifier: Modifier = Modifier,
) {
  if (hourly.isEmpty()) return
  val context = LocalContext.current
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(horizontal = 2.dp),
  ) {
    items(hourly, key = { it.timeIso }) { item ->
      val isRainy = item.precipitationProbability >= 35 || item.precipitationMm >= 0.2
      Card(
        colors =
          CardDefaults.cardColors(
            containerColor =
              if (isRainy) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
              else MaterialTheme.colorScheme.surfaceContainerHigh,
          ),
        modifier = Modifier.width(76.dp),
      ) {
        Column(
          modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = item.localizedHour(context),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Icon(
            imageVector = weatherIconFor(item.condition, item.isDay),
            contentDescription = item.condition.localizedLabel(context),
            modifier = Modifier.size(22.dp),
            tint =
              if (isRainy) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.primary,
          )
          Text(
            text = TemperatureFormatter.formatValueOnly(item.temperatureCelsius, useFahrenheit),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.WaterDrop,
              contentDescription = stringResource(LocR.string.weather_rain_prob_cd),
              modifier = Modifier.size(11.dp),
              tint = MaterialTheme.colorScheme.secondary,
            )
            Text(
              text = "${item.precipitationProbability}%",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = if (isRainy) FontWeight.Bold else FontWeight.Normal,
            )
          }
        }
      }
    }
  }
}
