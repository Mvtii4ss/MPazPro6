package com.example.mpazpro6.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.os.Build

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8AC9FF), onPrimary = Color(0xFF102E46),
    primaryContainer = Color(0xFF213C50), onPrimaryContainer = Color(0xFFE2F1FF),
    background = Color(0xFF101820), onBackground = Color(0xFFF0F5FA),
    surface = Color(0xFF101820), onSurface = Color(0xFFF0F5FA),
    surfaceVariant = Color(0xFF253746), onSurfaceVariant = Color(0xFFC6D5E2),
    secondaryContainer = Color(0xFF253746), onSecondaryContainer = Color(0xFFE1EDF7)
)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF245D8B), onPrimary = Color.White,
    primaryContainer = Color(0xFFD9EBFC), onPrimaryContainer = Color(0xFF123650),
    background = Color(0xFFF5F8FC), onBackground = Color(0xFF162636),
    surface = Color(0xFFF5F8FC), onSurface = Color(0xFF162636),
    surfaceVariant = Color(0xFFE1E9F2), onSurfaceVariant = Color(0xFF405365),
    secondaryContainer = Color(0xFFDCE8F4), onSecondaryContainer = Color(0xFF18354D)
)
@Composable
fun MPazPro6Theme(darkTheme: Boolean = isSystemInDarkTheme(), dynamicColor: Boolean = false, content: @Composable () -> Unit) {
    val esquema = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(colorScheme = esquema, typography = Typography, content = content)
}
