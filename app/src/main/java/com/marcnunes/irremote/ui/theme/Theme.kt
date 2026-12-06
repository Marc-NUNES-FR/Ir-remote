package com.marcnunes.irremote.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val IrBlue = Color(0xFF1565C0)
val IrBlueLight = Color(0xFF5E92F3)
val IrBlueDark = Color(0xFF003B8E)
val IrSurfaceBlue = Color(0xFFE3EDFB)

private val LightColors = lightColorScheme(
    primary = IrBlue,
    onPrimary = Color.White,
    primaryContainer = IrSurfaceBlue,
    onPrimaryContainer = IrBlueDark,
    secondary = Color(0xFF45608A),
    secondaryContainer = Color(0xFFDCE4F5),
    surface = Color.White,
    background = Color(0xFFF7F9FD),
    surfaceVariant = Color(0xFFEEF1F6),
    onSurfaceVariant = Color(0xFF5B6572),
)

private val DarkColors = darkColorScheme(
    primary = IrBlueLight,
    onPrimary = Color(0xFF002F66),
    primaryContainer = IrBlueDark,
    onPrimaryContainer = Color(0xFFD6E3FF),
)

@Composable
fun IrRemoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}

val RemoteShape = RoundedCornerShape(20.dp)
val CardShape = RoundedCornerShape(24.dp)
val PillShape = RoundedCornerShape(50)
