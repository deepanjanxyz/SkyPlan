package com.deepanjanxyz.weather.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.weather.core.designsystem.theme.BangaDinThemeTokens

@Composable
fun BangaDinSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  leadingIcon: ImageVector? = null,
  leadingIconTint: Color = MaterialTheme.colorScheme.primary,
  action: (@Composable () -> Unit)? = null,
) {
  val spacing = BangaDinThemeTokens.spacing
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = leadingIconTint,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(spacing.sm))
      }
      Column(
        modifier = Modifier.semantics { heading() },
        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    if (action != null) {
      Spacer(modifier = Modifier.width(spacing.sm))
      action()
    }
  }
}

// 48dp touch target
@Composable
fun BangaDinSectionHeader(
  title: String,
  actionLabel: String,
  onActionClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  leadingIcon: ImageVector? = null,
  leadingIconTint: Color = MaterialTheme.colorScheme.primary,
  actionTestTag: String = "section_header_action",
) {
  BangaDinSectionHeader(
    title = title,
    modifier = modifier,
    subtitle = subtitle,
    leadingIcon = leadingIcon,
    leadingIconTint = leadingIconTint,
    action = {
      TextButton(
        onClick = onActionClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag(actionTestTag),
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
        )
      }
    },
  )
}

@Composable
fun BangaDinDivider(
  modifier: Modifier = Modifier,
  verticalPadding: Boolean = false,
) {
  val spacing = BangaDinThemeTokens.spacing
  HorizontalDivider(
    modifier =
      if (verticalPadding) {
        modifier.padding(vertical = spacing.sm)
      } else {
        modifier
      },
    thickness = 1.dp,
    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
  )
}
