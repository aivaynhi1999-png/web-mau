package com.lipistudio.sellerprofitstudio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Teal = Color(0xFF0F5B6B)
val TealDark = Color(0xFF0A404C)
val Cream = Color(0xFFF8F6F1)
val Ink = Color(0xFF1F2326)
val Muted = Color(0xFF454D52)
val Soft = Color(0xFFE6EEF0)
val Good = Color(0xFF15703A)
val Bad = Color(0xFFB3261E)
val Gold = Color(0xFFF0B429)
val Card = Color(0xFFFFFFFF)
val Line = Color(0xFFD7DDE0)

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Soft,
    onPrimaryContainer = TealDark,
    secondary = Gold,
    onSecondary = Ink,
    background = Cream,
    onBackground = Ink,
    surface = Card,
    onSurface = Ink,
    surfaceVariant = Soft,
    onSurfaceVariant = Muted,
    outline = Line,
    error = Bad,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7EC8D4),
    onPrimary = Color(0xFF00363F),
    primaryContainer = TealDark,
    onPrimaryContainer = Soft,
    secondary = Gold,
    background = Color(0xFF12181A),
    onBackground = Color(0xFFE8EEEF),
    surface = Color(0xFF1B2427),
    onSurface = Color(0xFFE8EEEF),
    surfaceVariant = Color(0xFF243033),
    onSurfaceVariant = Color(0xFFC3CDD0),
    error = Color(0xFFFFB4AB),
)

@Composable
fun SellerProfitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
