package com.smartyquest.core.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartyquest.core.model.UITheme

val LocalUITheme = staticCompositionLocalOf { Themes.GalaxyExplorer }

@Composable
fun SmartyQuestTheme(
    theme: UITheme = Themes.GalaxyExplorer,
    content: @Composable () -> Unit
) {
    val colorScheme = if (theme.backgroundColor == 0xFF0A0E1A) {
        darkColorScheme(
            primary = Color(theme.primaryColor),
            secondary = Color(theme.secondaryColor),
            background = Color(theme.backgroundColor),
            surface = Color(0xFF1E293B)
        )
    } else {
        lightColorScheme(
            primary = Color(theme.primaryColor),
            secondary = Color(theme.secondaryColor),
            background = Color(theme.backgroundColor),
            surface = Color.White
        )
    }

    val fontFamily = when (theme.fontStyle) {
        "Neon" -> FontFamily.Monospace
        "Comic" -> FontFamily.SansSerif
        "Bold" -> FontFamily.SansSerif
        "Cursive" -> FontFamily.Serif
        else -> FontFamily.Default
    }

    val defaultTypography = Typography()
    val typography = Typography(
        displayLarge = defaultTypography.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = defaultTypography.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = defaultTypography.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
        headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = fontFamily, fontWeight = FontWeight.Bold),
        headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = defaultTypography.titleLarge.copy(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold),
        titleMedium = defaultTypography.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = defaultTypography.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = defaultTypography.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = defaultTypography.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = defaultTypography.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = defaultTypography.labelSmall.copy(fontFamily = fontFamily)
    )

    CompositionLocalProvider(LocalUITheme provides theme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}

fun UITheme.getShape(): Shape {
    return when (focusShape) {
        "Hexagon", "CutCorner" -> CutCornerShape(12.dp)
        "Rounded" -> RoundedCornerShape(16.dp)
        else -> RoundedCornerShape(8.dp)
    }
}

fun Modifier.dpadFocusBorder(
    isFocused: Boolean,
    theme: UITheme
): Modifier {
    return if (isFocused) {
        this
            .scale(1.1f)
            .border(
                BorderStroke(4.dp, Color(theme.secondaryColor)),
                theme.getShape()
            )
            .padding(4.dp)
    } else {
        this.scale(1.0f)
    }
}
