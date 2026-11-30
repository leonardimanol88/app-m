
package com.example.proyect0.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(

    primary = FuellyGreen,
    onPrimary = Color.White,

    secondary = FuellyNavy,
    onSecondary = Color.White,

    tertiary = FuellyAmber,
    onTertiary = FuellyText,

    background = FuellyBackground,
    onBackground = FuellyText,

    surface = FuellySurface,
    onSurface = FuellyText,

    surfaceVariant = Color(0xFFE5ECE7),
    onSurfaceVariant = FuellyTextSecondary,

    error = Color(0xFFBA1A1A),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(

    primary = FuellyGreenLight,
    onPrimary = Color(0xFF003923),

    secondary = Color(0xFFB5CBE0),
    onSecondary = FuellyNavy,

    tertiary = Color(0xFFFFC56E),
    onTertiary = Color(0xFF432C00),

    background = FuellyDarkBackground,
    onBackground = FuellyDarkText,

    surface = FuellyDarkSurface,
    onSurface = FuellyDarkText,

    surfaceVariant = Color(0xFF344653),
    onSurfaceVariant = Color(0xFFBFCFC5),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun Proyect0Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
