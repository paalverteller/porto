package com.example.viewer.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.viewer.core.model.Palette

private fun Color.Companion.from(argb: Int) = Color(argb)

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
)

private val LightColors = lightColorScheme(
    background = Color.from(Palette.Light.background),
    surface = Color.from(Palette.Light.background),
    surfaceContainer = Color.from(Palette.Light.surfaceContainer),
    surfaceContainerHigh = Color.from(Palette.Light.surfaceContainerHigh),
    surfaceContainerHighest = Color.from(Palette.Light.surfaceContainerHighest),
    onSurface = Color.from(Palette.Light.onSurface),
    onSurfaceVariant = Color.from(Palette.Light.onSurfaceVariant),
    outline = Color.from(Palette.Light.outline),
    primary = Color.from(Palette.Light.primary),
    onPrimary = Color.from(Palette.Light.onPrimary),
    primaryContainer = Color.from(Palette.Light.primaryContainer),
    onPrimaryContainer = Color.from(Palette.Light.onPrimaryContainer),
    error = Color.from(Palette.Light.error),
    errorContainer = Color.from(Palette.Light.errorContainer),
    onError = Color.from(Palette.Light.onError),
)

private val DarkColors = darkColorScheme(
    background = Color.from(Palette.Dark.background),
    surface = Color.from(Palette.Dark.background),
    surfaceContainer = Color.from(Palette.Dark.surfaceContainer),
    surfaceContainerHigh = Color.from(Palette.Dark.surfaceContainerHigh),
    surfaceContainerHighest = Color.from(Palette.Dark.surfaceContainerHighest),
    onSurface = Color.from(Palette.Dark.onSurface),
    onSurfaceVariant = Color.from(Palette.Dark.onSurfaceVariant),
    outline = Color.from(Palette.Dark.outline),
    primary = Color.from(Palette.Dark.primary),
    onPrimary = Color.from(Palette.Dark.onPrimary),
    primaryContainer = Color.from(Palette.Dark.primaryContainer),
    onPrimaryContainer = Color.from(Palette.Dark.onPrimaryContainer),
    error = Color.from(Palette.Dark.error),
    errorContainer = Color.from(Palette.Dark.errorContainer),
    onError = Color.from(Palette.Dark.onError),
)

private val PortoType = Typography(
    displaySmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 36.sp, lineHeight = 44.sp),
    headlineSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp),
    bodyLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
    labelMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
)

@Composable
fun PortoTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = PortoType,
        content = content,
    )
}
