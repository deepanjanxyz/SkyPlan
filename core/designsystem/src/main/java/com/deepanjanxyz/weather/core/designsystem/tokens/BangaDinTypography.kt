package com.deepanjanxyz.weather.core.designsystem.tokens

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.deepanjanxyz.weather.core.designsystem.R

object BangaDinFontFamilies {
  val Display =
    FontFamily(
      Font(R.font.playfair_display, FontWeight.Normal),
      Font(R.font.playfair_display, FontWeight.Bold),
    )

  val Body =
    FontFamily(
      Font(R.font.plus_jakarta_sans, FontWeight.Normal),
      Font(R.font.plus_jakarta_sans, FontWeight.Medium),
      Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
      Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    )

  val Mono =
    FontFamily(
      Font(R.font.jetbrains_mono, FontWeight.Normal),
      Font(R.font.jetbrains_mono, FontWeight.Bold),
    )

  val Bengali =
    FontFamily(
      Font(R.font.noto_sans_bengali, FontWeight.Normal),
      Font(R.font.noto_sans_bengali, FontWeight.Bold),
    )
}

// line heights tuned for Bengali and Hindi
val BangaDinTypography =
  Typography(
    displayLarge =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 56.sp,
        letterSpacing = (-0.25).sp,
      ),
    displayMedium =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        letterSpacing = 0.sp,
      ),
    displaySmall =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp,
      ),
    headlineLarge =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.sp,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.2.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = BangaDinFontFamilies.Body,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
      ),
  )

// tabular mono for numeric readouts
val BangaDinMonoNumericStyle =
  TextStyle(
    fontFamily = BangaDinFontFamilies.Mono,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    fontFeatureSettings = "tnum",
  )
