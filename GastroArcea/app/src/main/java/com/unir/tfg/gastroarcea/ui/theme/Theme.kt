package com.unir.tfg.gastroarcea.ui.theme

import android.app.Activity
import androidx.compose.ui.graphics.Color
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = NavyPrimaryLight,
    secondary = SlateSecondaryLight,
    onSecondary = Color.White,
    background = CreamBackgroundLight,
    onBackground = Color(0xFF191C20),
    surface = PureWhiteSurface,
    onSurface = Color(0xFF191C20),
    surfaceVariant = SoftVariantLight,
    onSurfaceVariant = Color(0xFF43474E),
    outline = Color(0xFF73777F),
    error = Color(0xFFBA1A1A)
)

private val DarkColorScheme = darkColorScheme(
    primary = NavyPrimaryDark,
    onPrimary = OnNavyPrimaryDark,
    primaryContainer = NavyPrimaryLight, // Mantiene tu azul marino en contenedores
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = SlateSecondaryDark,
    onSecondary = Color(0xFF00315F),
    background = DarkBackground,
    onBackground = Color(0xFFE2E2E9),
    surface = DarkSurfaceCard,
    onSurface = Color(0xFFE2E2E9),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC3C6CF),
    outline = Color(0xFF8D9199),
    error = Color(0xFFFFB4AB)
)

@Composable
fun GastroArceaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}