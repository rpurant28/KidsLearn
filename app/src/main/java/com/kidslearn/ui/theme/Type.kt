package com.kidslearn.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Swap for a bundled rounded font (e.g. Baloo 2 in res/font) to change the whole app. */
val KidsFontFamily: FontFamily = FontFamily.SansSerif

private fun style(size: Int, weight: FontWeight) =
    TextStyle(fontFamily = KidsFontFamily, fontWeight = weight, fontSize = size.sp)

val KidsTypography = Typography(
    displayLarge = style(96, FontWeight.Black),
    displayMedium = style(64, FontWeight.ExtraBold),
    displaySmall = style(44, FontWeight.ExtraBold),
    headlineLarge = style(34, FontWeight.ExtraBold),
    headlineMedium = style(28, FontWeight.Bold),
    titleLarge = style(24, FontWeight.Bold),
    titleMedium = style(20, FontWeight.Bold),
    bodyLarge = style(18, FontWeight.Medium),
    bodyMedium = style(16, FontWeight.Normal),
    labelLarge = style(18, FontWeight.Bold)
)
