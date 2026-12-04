package com.deepanjanxyz.weather.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.weather.core.designsystem.theme.BangaDinThemeTokens
import com.deepanjanxyz.weather.core.localization.R as LocR

@Composable
fun BangaDinLoadingState(
  modifier: Modifier = Modifier,
  message: String = stringResource(LocR.string.ds_loading_default),
  supportingText: String? = null,
  testTag: String = "loading_state",
) {
  val spacing = BangaDinThemeTokens.spacing
  BangaDinCard(
    modifier = modifier.fillMaxWidth(),
    tone = SurfaceTone.LOW,
    testTag = testTag,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = spacing.lg),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
      CircularProgressIndicator(
        modifier = Modifier.size(36.dp),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
      )
      Text(
        text = message,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      if (!supportingText.isNullOrBlank()) {
        Text(
          text = supportingText,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
fun BangaDinEmptyState(
  modifier: Modifier = Modifier,
  title: String = stringResource(LocR.string.ds_empty_title_default),
  message: String = stringResource(LocR.string.ds_empty_message_default),
  icon: ImageVector = Icons.Outlined.Inbox,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  testTag: String = "empty_state",
) {
  val spacing = BangaDinThemeTokens.spacing
  BangaDinCard(
    modifier = modifier.fillMaxWidth(),
    tone = SurfaceTone.LOW,
    outlined = true,
    testTag = testTag,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = spacing.md),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
      Box(
        modifier =
          Modifier.size(56.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = stringResource(LocR.string.ds_cd_empty_state),
          tint = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.size(28.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (!actionLabel.isNullOrBlank() && onAction != null) {
        Spacer(modifier = Modifier.height(spacing.xs))
        Button(
          onClick = onAction,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTag}_action"),
        ) {
          Text(text = actionLabel)
        }
      }
    }
  }
}

@Composable
fun BangaDinErrorState(
  modifier: Modifier = Modifier,
  title: String = stringResource(LocR.string.ds_error_title_default),
  message: String = stringResource(LocR.string.ds_error_message_default),
  retryLabel: String = stringResource(LocR.string.ds_action_retry),
  icon: ImageVector = Icons.Outlined.ErrorOutline,
  onRetry: (() -> Unit)? = null,
  testTag: String = "error_state",
) {
  val spacing = BangaDinThemeTokens.spacing
  val errorColors = resolveSemanticColors(SemanticTone.ERROR)
  BangaDinCard(
    modifier = modifier.fillMaxWidth(),
    tone = SurfaceTone.LOW,
    outlined = true,
    testTag = testTag,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = spacing.md),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
      Box(
        modifier =
          Modifier.size(56.dp).clip(CircleShape).background(errorColors.container),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = stringResource(LocR.string.ds_cd_status_error),
          tint = errorColors.accent,
          modifier = Modifier.size(28.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (onRetry != null) {
        Spacer(modifier = Modifier.height(spacing.xs))
        OutlinedButton(
          onClick = onRetry,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTag}_retry"),
        ) {
          Text(text = retryLabel)
        }
      }
    }
  }
}
