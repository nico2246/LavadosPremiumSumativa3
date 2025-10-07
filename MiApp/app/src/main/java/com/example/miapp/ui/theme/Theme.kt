package com.example.miapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Negro,
    onPrimary = Blanco,
    background = Color(0xFF121212),
    onBackground = Blanco,
    surface = Color(0xFF1E1E1E),
    onSurface = Blanco,
    secondary = AzulEnlace,
    onSecondary = Blanco,
    error = Color(0xFFD32F2F),
    onError = Blanco
)

private val LightColorScheme = lightColorScheme(
    primary = Negro,       // Botones, AppBar
    onPrimary = Blanco,    // Texto sobre primary
    background = Blanco,   // Fondo general
    onBackground = Negro,  // Texto sobre fondo
    surface = GrisClaro,   // Fondo de inputs/cards
    onSurface = Negro,     // Texto sobre inputs/cards
    secondary = AzulEnlace,
    onSecondary = Blanco,
    error = Color(0xFFD32F2F),
    onError = Blanco
)
@Composable
fun MiAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // 👈 desactivado para respetar tu paleta
    content: @Composable () -> Unit
) {
    val colorScheme =
        if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}


    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */


