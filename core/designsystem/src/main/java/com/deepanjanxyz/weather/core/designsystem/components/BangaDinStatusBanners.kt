package com.deepanjanxyz.weather.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.weather.core.designsystem.theme.BangaDinThemeTokens
import com.deepanjanxyz.weather.core.localization.R as LocR

@Composable
private fun defaultIconAndDescriptionFor(tone: SemanticTone): Pair<ImageVector, String> =
  when (tone) {
    SemanticTone.SUCCESS ->
      Icons.Outlined.CheckCircle to stringResource(LocR.string.ds_cd_status_success)
    SemanticTone.WARNING ->
      Icons.Outlined.WarningAmber to stringResource(LocR.string.ds_cd_status_warning)
    SemanticTone.ERROR ->
      Icons.Outlined.ErrorOutline to stringResource(LocR.string.ds_cd_status_error)
    SemanticTone.NEUTRAL,
    SemanticTone.PRIMARY,
    SemanticTone.SECONDARY,
    SemanticTone.TERTIARY,
    SemanticTone.INFO ->
      Icons.Outlined.Info to stringResource(LocR.string.ds_cd_status_info)
  }

@Composable
fun BangaDinStatusBanner(
  message: String,
  modifier: Modifier = Modifier,
  title: String? = null,
  tone: SemanticTone = SemanticTone.INFO,
  icon: ImageVector? = null,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  onDismiss: (() -> Unit)? = null,
  testTag: String = "status_banner",
) {
  val spacing = BangaDinThemeTokens.spacing
  val corners = BangaDinThemeTokens.corners
  val colors = resolveSemanticColors(tone)
  val (defaultIcon, defaultCd) = defaultIconAndDescriptionFor(tone)

  Surface(
    modifier = modifier.fillMaxWidth().testTag(testTag),
    shape = RoundedCornerShape(corners.banner),
    color = colors.container,
    contentColor = colors.content,
    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.28f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(spacing.md),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = icon ?: defaultIcon,
        contentDescription = defaultCd,
        tint = colors.accent,
        modifier = Modifier.padding(top = spacing.xxs).size(20.dp),
      )
      Spacer(modifier = Modifier.width(spacing.md))
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
      ) {
        if (!title.isNullOrBlank()) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = colors.content,
          )
        }
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = colors.content,
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
          TextButton(
            onClick = onAction,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTag}_action"),
          ) {
            Text(
              text = actionLabel,
              style = MaterialTheme.typography.labelLarge,
              color = colors.accent,
            )
          }
        }
      }
      if (onDismiss != null) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTag}_dismiss"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(LocR.string.ds_action_dismiss),
            tint = colors.content,
          )
        }
      }
    }
  }
}
