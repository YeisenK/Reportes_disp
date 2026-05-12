package com.pryfinadisp.reportes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = BlueSecondary,
    secondary = BluePrimaryDark,
    background = Surface,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = OnSurface,
    error = Error,
)

private val DarkColors = darkColorScheme(
    primary = BlueSecondary,
    onPrimary = androidx.compose.ui.graphics.Color.Black,
    primaryContainer = BluePrimaryDark,
    secondary = BluePrimary,
    error = Error,
)

@Composable
fun ReportesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ReportesTypography,
        content = content,
    )
}
