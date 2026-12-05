package com.kidslearn.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kidslearn.data.l10n.EnglishOnlyLocalization
import com.kidslearn.domain.l10n.Texts

/** Strings for the current language. Defaults to English so previews work without Hilt. */
val LocalTexts = compositionLocalOf { UiTexts(Texts(EnglishOnlyLocalization), com.kidslearn.domain.model.AppLanguage.ENGLISH) }

private val KidsColors = lightColorScheme(
    primary = SkyBlue,
    onPrimary = Color.White,
    secondary = SunYellow,
    onSecondary = Ink,
    tertiary = Berry,
    onTertiary = Color.White,
    background = Cream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink
)

private val KidsShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp)
)

@Composable
fun KidsLearnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KidsColors,
        typography = KidsTypography,
        shapes = KidsShapes,
        content = content
    )
}
