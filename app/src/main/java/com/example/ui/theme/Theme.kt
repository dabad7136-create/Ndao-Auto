package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class NdaoBrandColors(
    val headerContainer: Color = Color(0xFF082B36),
    val onHeaderContainer: Color = Color.White
)

val LocalNdaoBrandColors = staticCompositionLocalOf { NdaoBrandColors() }

val NdaoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun NdaoAutoTheme(
    darkTheme: Boolean = false,
    themeId: Int = 0,
    content: @Composable () -> Unit
) {
    val spec = NdaoThemes.getOrElse(themeId.coerceIn(0, NdaoThemes.lastIndex)) { NdaoThemes.first() }
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = spec.darkPrimary,
            onPrimary = spec.darkOnPrimary,
            primaryContainer = spec.darkPrimaryContainer,
            onPrimaryContainer = spec.darkOnPrimaryContainer,
            secondary = spec.darkPrimary,
            onSecondary = spec.darkOnPrimary,
            secondaryContainer = spec.darkSurfaceVariant,
            onSecondaryContainer = spec.darkOnBackground,
            tertiary = EmeraldSuccess,
            onTertiary = spec.darkOnPrimary,
            background = spec.darkBackground,
            onBackground = spec.darkOnBackground,
            surface = spec.darkSurface,
            onSurface = spec.darkOnBackground,
            surfaceVariant = spec.darkSurfaceVariant,
            onSurfaceVariant = spec.darkOnSurfaceVariant,
            outline = spec.darkOutline,
            outlineVariant = spec.darkOutline,
            error = CrimsonError,
            onError = spec.darkOnBackground
        )
    } else {
        lightColorScheme(
            primary = spec.lightPrimary,
            onPrimary = spec.lightOnPrimary,
            primaryContainer = spec.lightPrimaryContainer,
            onPrimaryContainer = spec.lightOnPrimaryContainer,
            secondary = spec.lightPrimary,
            onSecondary = spec.lightOnPrimary,
            secondaryContainer = spec.lightSurfaceVariant,
            onSecondaryContainer = spec.lightOnBackground,
            tertiary = EmeraldSuccess,
            onTertiary = spec.lightOnPrimary,
            background = spec.lightBackground,
            onBackground = spec.lightOnBackground,
            surface = spec.lightSurface,
            onSurface = spec.lightOnBackground,
            surfaceVariant = spec.lightSurfaceVariant,
            onSurfaceVariant = spec.lightOnSurfaceVariant,
            outline = spec.lightOutline,
            outlineVariant = spec.lightOutline,
            error = CrimsonError,
            onError = spec.lightOnPrimary
        )
    }

    val brandColors = NdaoBrandColors(
        headerContainer = spec.headerContainer,
        onHeaderContainer = spec.onHeaderContainer
    )

    CompositionLocalProvider(LocalNdaoBrandColors provides brandColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = NdaoShapes,
            content = content
        )
    }
}
