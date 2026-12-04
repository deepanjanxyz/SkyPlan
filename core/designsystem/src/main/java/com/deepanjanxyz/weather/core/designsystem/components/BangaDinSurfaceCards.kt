package com.deepanjanxyz.weather.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.weather.core.designsystem.theme.BangaDinThemeTokens

// tonal container levels, low to high emphasis
enum class SurfaceTone {
  SURFACE,
  LOWEST,
  LOW,
  DEFAULT,
  HIGH,
  HIGHEST,
}

@Composable
fun surfaceColorFor(tone: SurfaceTone): Color =
  when (tone) {
    SurfaceTone.SURFACE -> MaterialTheme.colorScheme.surface
    SurfaceTone.LOWEST -> MaterialTheme.colorScheme.surfaceContainerLowest
    SurfaceTone.LOW -> MaterialTheme.colorScheme.surfaceContainerLow
    SurfaceTone.DEFAULT -> MaterialTheme.colorScheme.surfaceContainer
    SurfaceTone.HIGH -> MaterialTheme.colorScheme.surfaceContainerHigh
    SurfaceTone.HIGHEST -> MaterialTheme.colorScheme.surfaceContainerHighest
  }

@Immutable
data class BangaDinCardColors(
  val containerColor: Color,
  val contentColor: Color,
  val borderColor: Color?,
)

@Composable
fun resolveCardColors(
  tone: SurfaceTone = SurfaceTone.LOW,
  outlined: Boolean = false,
): BangaDinCardColors {
  val extended = BangaDinThemeTokens.extendedColors
  val container = surfaceColorFor(tone)
  val border =
    when {
      outlined || extended.isHighContrast -> MaterialTheme.colorScheme.outlineVariant
      else -> null
    }
  return BangaDinCardColors(
    containerColor = container,
    contentColor = MaterialTheme.colorScheme.onSurface,
    borderColor = border,
  )
}

@Composable
fun BangaDinCard(
  modifier: Modifier = Modifier,
  tone: SurfaceTone = SurfaceTone.LOW,
  shape: Shape = MaterialTheme.shapes.large,
  tonalElevation: Dp = BangaDinThemeTokens.elevation.cardResting,
  shadowElevation: Dp = BangaDinThemeTokens.elevation.none,
  outlined: Boolean = false,
  contentPadding: PaddingValues? = null,
  onClick: (() -> Unit)? = null,
  testTag: String? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val spacing = BangaDinThemeTokens.spacing
  val resolvedPadding = contentPadding ?: PaddingValues(spacing.cardPadding)
  val colors = resolveCardColors(tone = tone, outlined = outlined)
  val border = colors.borderColor?.let { BorderStroke(1.dp, it) }
  val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier

  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = taggedModifier.minimumInteractiveComponentSize(),
      shape = shape,
      color = colors.containerColor,
      contentColor = colors.contentColor,
      tonalElevation = tonalElevation,
      shadowElevation = shadowElevation,
      border = border,
    ) {
      Column(
        modifier = Modifier.padding(resolvedPadding),
        content = content,
      )
    }
  } else {
    Surface(
      modifier = taggedModifier,
      shape = shape,
      color = colors.containerColor,
      contentColor = colors.contentColor,
      tonalElevation = tonalElevation,
      shadowElevation = shadowElevation,
      border = border,
    ) {
      Column(
        modifier = Modifier.padding(resolvedPadding),
        content = content,
      )
    }
  }
}

@Composable
fun BangaDinHeroCard(
  modifier: Modifier = Modifier,
  shape: Shape = MaterialTheme.shapes.extraLarge,
  accentColor: Color = MaterialTheme.colorScheme.primaryContainer,
  baseColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
  borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
  onClick: (() -> Unit)? = null,
  testTag: String? = null,
  header: (@Composable () -> Unit)? = null,
  footer: (@Composable () -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val spacing = BangaDinThemeTokens.spacing
  val elevation = BangaDinThemeTokens.elevation
  val extended = BangaDinThemeTokens.extendedColors
  val gradientBrush =
    Brush.linearGradient(
      colors =
        listOf(
          accentColor.copy(alpha = if (extended.isHighContrast) 0.45f else 0.32f),
          baseColor,
        )
    )

  val innerContent: @Composable () -> Unit = {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(gradientBrush)
          .padding(spacing.xl),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
      ) {
        if (header != null) {
          header()
        }
        content()
        if (footer != null) {
          footer()
        }
      }
    }
  }

  val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
  val border = BorderStroke(1.dp, borderColor)

  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = taggedModifier.fillMaxWidth().minimumInteractiveComponentSize(),
      shape = shape,
      color = baseColor,
      contentColor = MaterialTheme.colorScheme.onSurface,
      tonalElevation = elevation.cardRaised,
      border = border,
      content = innerContent,
    )
  } else {
    Surface(
      modifier = taggedModifier.fillMaxWidth(),
      shape = shape,
      color = baseColor,
      contentColor = MaterialTheme.colorScheme.onSurface,
      tonalElevation = elevation.cardRaised,
      border = border,
      content = innerContent,
    )
  }
}

@Composable
fun BangaDinMetricTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  supportingText: String? = null,
  icon: ImageVector? = null,
  iconTint: Color = MaterialTheme.colorScheme.primary,
  tone: SurfaceTone = SurfaceTone.DEFAULT,
  onClick: (() -> Unit)? = null,
  testTag: String? = null,
) {
  val spacing = BangaDinThemeTokens.spacing
  BangaDinCard(
    modifier = modifier,
    tone = tone,
    shape = MaterialTheme.shapes.medium,
    contentPadding = PaddingValues(spacing.md),
    onClick = onClick,
    testTag = testTag,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(16.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(modifier = Modifier.height(spacing.xs))
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    if (!supportingText.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(spacing.xxs))
      Text(
        text = supportingText,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
