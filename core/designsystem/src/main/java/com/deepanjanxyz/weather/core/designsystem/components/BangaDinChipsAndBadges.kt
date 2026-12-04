package com.deepanjanxyz.weather.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.weather.core.designsystem.theme.BangaDinThemeTokens

// shared tone for badges, pills and banners
enum class SemanticTone {
  NEUTRAL,
  PRIMARY,
  SECONDARY,
  TERTIARY,
  INFO,
  SUCCESS,
  WARNING,
  ERROR,
}

@Immutable
data class ToneColorPair(
  val container: Color,
  val content: Color,
  val accent: Color,
)

@Composable
fun resolveSemanticColors(tone: SemanticTone): ToneColorPair {
  val scheme = MaterialTheme.colorScheme
  val extended = BangaDinThemeTokens.extendedColors
  return when (tone) {
    SemanticTone.NEUTRAL ->
      ToneColorPair(
        container = scheme.surfaceContainerHigh,
        content = scheme.onSurfaceVariant,
        accent = scheme.outline,
      )
    SemanticTone.PRIMARY ->
      ToneColorPair(
        container = scheme.primaryContainer,
        content = scheme.onPrimaryContainer,
        accent = scheme.primary,
      )
    SemanticTone.SECONDARY ->
      ToneColorPair(
        container = scheme.secondaryContainer,
        content = scheme.onSecondaryContainer,
        accent = scheme.secondary,
      )
    SemanticTone.TERTIARY ->
      ToneColorPair(
        container = scheme.tertiaryContainer,
        content = scheme.onTertiaryContainer,
        accent = scheme.tertiary,
      )
    SemanticTone.INFO ->
      ToneColorPair(
        container = extended.infoContainer,
        content = extended.onInfoContainer,
        accent = extended.info,
      )
    SemanticTone.SUCCESS ->
      ToneColorPair(
        container = extended.successContainer,
        content = extended.onSuccessContainer,
        accent = extended.success,
      )
    SemanticTone.WARNING ->
      ToneColorPair(
        container = extended.warningContainer,
        content = extended.onWarningContainer,
        accent = extended.warning,
      )
    SemanticTone.ERROR ->
      ToneColorPair(
        container = scheme.errorContainer,
        content = scheme.onErrorContainer,
        accent = scheme.error,
      )
  }
}

@Composable
fun BangaDinBadge(
  label: String,
  modifier: Modifier = Modifier,
  tone: SemanticTone = SemanticTone.PRIMARY,
  icon: ImageVector? = null,
) {
  val spacing = BangaDinThemeTokens.spacing
  val corners = BangaDinThemeTokens.corners
  val extended = BangaDinThemeTokens.extendedColors
  val colors = resolveSemanticColors(tone)
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(corners.pill),
    color = colors.container,
    contentColor = colors.content,
    border =
      if (extended.isHighContrast) {
        BorderStroke(1.dp, colors.accent.copy(alpha = 0.6f))
      } else {
        null
      },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = colors.accent,
          modifier = Modifier.size(14.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun BangaDinInfoPill(
  text: String,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  tone: SemanticTone = SemanticTone.NEUTRAL,
) {
  val spacing = BangaDinThemeTokens.spacing
  val corners = BangaDinThemeTokens.corners
  val colors = resolveSemanticColors(tone)
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(corners.chip),
    color = colors.container,
    contentColor = colors.content,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = colors.accent,
          modifier = Modifier.size(14.dp),
        )
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

// enforces a 48dp touch target
@Composable
fun BangaDinFilterChip(
  selected: Boolean,
  onClick: () -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  enabled: Boolean = true,
  testTag: String? = null,
) {
  val corners = BangaDinThemeTokens.corners
  val taggedModifier =
    (if (testTag != null) modifier.testTag(testTag) else modifier)
      .minimumInteractiveComponentSize()

  FilterChip(
    selected = selected,
    onClick = onClick,
    enabled = enabled,
    modifier = taggedModifier,
    shape = RoundedCornerShape(corners.chip),
    colors =
      FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
      ),
    leadingIcon =
      leadingIcon?.let { icon ->
        {
          Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(FilterChipDefaults.IconSize),
          )
        }
      },
    label = {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
  )
}
