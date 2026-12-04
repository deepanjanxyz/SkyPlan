package com.deepanjanxyz.weather.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.deepanjanxyz.weather.core.designsystem.theme.BangaDinContrastMode
import com.deepanjanxyz.weather.core.designsystem.theme.BangaDinTheme as CoreBangaDinTheme

@Composable
fun BangaDinTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  highContrast: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  CoreBangaDinTheme(
    darkTheme = darkTheme,
    contrastMode =
      if (highContrast) BangaDinContrastMode.HIGH else BangaDinContrastMode.STANDARD,
    dynamicColor = dynamicColor,
    content = content,
  )
}
