package com.deepanjanxyz.skyplan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.deepanjanxyz.skyplan.core.designsystem.theme.SkyPlanContrastMode
import com.deepanjanxyz.skyplan.core.designsystem.theme.SkyPlanTheme as CoreSkyPlanTheme

@Composable
fun SkyPlanTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  highContrast: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  CoreSkyPlanTheme(
    darkTheme = darkTheme,
    contrastMode =
      if (highContrast) SkyPlanContrastMode.HIGH else SkyPlanContrastMode.STANDARD,
    dynamicColor = dynamicColor,
    content = content,
  )
}
