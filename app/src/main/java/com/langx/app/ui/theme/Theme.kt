package com.langx.app.ui.theme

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

// Colores personalizados para el tema oscuro de LangX
private val LangXDarkColorScheme = darkColorScheme(
    primary = Color(0xFF4A90E2), // Azul de los botones
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E1E1E), // Gris oscuro para cards
    onPrimaryContainer = Color.White,
    
    secondary = Color(0xFF4A90E2),
    onSecondary = Color.White,
    
    background = Color.Black, // Fondo negro
    onBackground = Color.White,
    
    surface = Color(0xFF1E1E1E), // Superficie de cards
    onSurface = Color.White,
    
    surfaceVariant = Color(0xFF2D2D2D),
    onSurfaceVariant = Color(0xFFB0B0B0),
    
    outline = Color(0xFF3D3D3D),
    outlineVariant = Color(0xFF2D2D2D),
    
    error = Color(0xFFCF6679),
    onError = Color.Black
)

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun LangXTheme(
    darkTheme: Boolean = true, // Siempre usar tema oscuro
    dynamicColor: Boolean = false, // Desactivar colores dinámicos para usar nuestro tema
    content: @Composable () -> Unit
) {
    val colorScheme = LangXDarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}