package com.example.saiyanmodeapp.saiyanmode.ui.theme

import android.app.Activity
import android.os.Build

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.saiyanmodeapp.saiyanmode.screens.AppSettings

// ── Saiyan palette (matches mockup exactly) ──────────────────────────────────
val SaiyanGold       = Color(0xFFFFD600)   // primary yellow/gold buttons
val SaiyanOrange     = Color(0xFFFF6D00)   // accent orange
val SaiyanBackground = Color(0xFF0F0F0F)   // near-black bg
val SaiyanSurface    = Color(0xFF1A1A1A)   // card surface
val SaiyanSurface2   = Color(0xFF252525)   // slightly lighter card
val SaiyanOnSurface  = Color(0xFFEEEEEE)
val SaiyanGrey       = Color(0xFF9E9E9E)

private val DarkColorScheme = darkColorScheme(
    primary            = SaiyanGold,
    onPrimary          = Color.Black,
    primaryContainer   = Color(0xFF3D3000),
    secondary          = SaiyanOrange,
    onSecondary        = Color.Black,
    secondaryContainer = Color(0xFF3A1A00),
    tertiary           = Color(0xFF4CAF50),
    onTertiary         = Color.Black,
    background         = SaiyanBackground,
    onBackground       = SaiyanOnSurface,
    surface            = SaiyanSurface,
    onSurface          = SaiyanOnSurface,
    surfaceVariant     = SaiyanSurface2,
    onSurfaceVariant   = SaiyanGrey,
    outline            = Color(0xFF3A3A3A),
    error              = Color(0xFFCF6679)
)

// Light scheme kept minimal – mockup is dark-only, but needed for API
private val LightColorScheme = lightColorScheme(
    primary          = SaiyanOrange,
    onPrimary        = Color.White,
    secondary        = SaiyanGold,
    onSecondary      = Color.Black,
    background       = Color(0xFFFFFBFF),
    surface          = Color(0xFFFFFBFF),
    onBackground     = Color(0xFF1A1A1A),
    onSurface        = Color(0xFF1A1A1A)
)

@Composable
fun SaiyanModeTheme(
    darkTheme: Boolean = AppSettings.isDarkMode.value,          // always dark to match mockup
    dynamicColor: Boolean = false,      // off – Saiyan palette must show
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
