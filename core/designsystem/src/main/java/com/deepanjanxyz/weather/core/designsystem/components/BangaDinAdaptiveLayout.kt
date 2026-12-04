package com.deepanjanxyz.weather.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.weather.core.designsystem.theme.BangaDinThemeTokens

enum class AdaptiveWidthClass {
  COMPACT,
  MEDIUM,
  EXPANDED,
}

@Immutable
data class AdaptiveLayoutScope(
  val widthClass: AdaptiveWidthClass,
  val availableWidth: Dp,
  val contentPadding: PaddingValues,
) {
  val isCompact: Boolean
    get() = widthClass == AdaptiveWidthClass.COMPACT

  val isExpanded: Boolean
    get() = widthClass == AdaptiveWidthClass.EXPANDED
}

fun classifyAdaptiveWidth(availableWidth: Dp): AdaptiveWidthClass =
  when {
    availableWidth >= 840.dp -> AdaptiveWidthClass.EXPANDED
    availableWidth >= 600.dp -> AdaptiveWidthClass.MEDIUM
    else -> AdaptiveWidthClass.COMPACT
  }

// width class comes from the container, not the display
@Composable
fun BangaDinAdaptiveContainer(
  modifier: Modifier = Modifier,
  maxContentWidth: Dp? = null,
  content: @Composable AdaptiveLayoutScope.() -> Unit,
) {
  val spacing = BangaDinThemeTokens.spacing
  BoxWithConstraints(
    modifier = modifier.fillMaxWidth(),
    contentAlignment = Alignment.TopCenter,
  ) {
    val widthClass = classifyAdaptiveWidth(maxWidth)
    val horizontalPadding =
      when (widthClass) {
        AdaptiveWidthClass.COMPACT -> spacing.lg
        AdaptiveWidthClass.MEDIUM -> spacing.xl
        AdaptiveWidthClass.EXPANDED -> spacing.xxl
      }
    val resolvedMaxWidth =
      maxContentWidth
        ?: when (widthClass) {
          AdaptiveWidthClass.COMPACT -> spacing.maxCompactContentWidth
          AdaptiveWidthClass.MEDIUM -> spacing.maxExpandedContentWidth
          AdaptiveWidthClass.EXPANDED -> spacing.maxExpandedContentWidth
        }

    val scope =
      AdaptiveLayoutScope(
        widthClass = widthClass,
        availableWidth = maxWidth,
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = spacing.lg),
      )

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = resolvedMaxWidth)
          .padding(horizontal = horizontalPadding),
    ) {
      scope.content()
    }
  }
}

// stacked on compact, side by side from medium up
@Composable
fun BangaDinTwoPaneLayout(
  modifier: Modifier = Modifier,
  primaryWeight: Float = 0.55f,
  secondaryWeight: Float = 0.45f,
  paneSpacing: Dp? = null,
  primaryContent: @Composable () -> Unit,
  secondaryContent: @Composable () -> Unit,
) {
  val spacing = BangaDinThemeTokens.spacing
  val gap = paneSpacing ?: spacing.lg
  BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
    val widthClass = classifyAdaptiveWidth(maxWidth)
    if (widthClass == AdaptiveWidthClass.COMPACT) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap),
      ) {
        primaryContent()
        secondaryContent()
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.Top,
      ) {
        Box(modifier = Modifier.weight(primaryWeight)) {
          primaryContent()
        }
        Box(modifier = Modifier.weight(secondaryWeight)) {
          secondaryContent()
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BangaDinFlowGroup(
  modifier: Modifier = Modifier,
  horizontalGap: Dp? = null,
  verticalGap: Dp? = null,
  content: @Composable FlowRowScope.() -> Unit,
) {
  val spacing = BangaDinThemeTokens.spacing
  FlowRow(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(horizontalGap ?: spacing.sm),
    verticalArrangement = Arrangement.spacedBy(verticalGap ?: spacing.sm),
    content = content,
  )
}
