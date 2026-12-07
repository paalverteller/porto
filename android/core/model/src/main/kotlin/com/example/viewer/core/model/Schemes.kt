package com.example.viewer.core.model

/** How the app picks light or dark: follow the phone, or force one of them. */
enum class ThemeMode(val id: String) {
    System("system"),
    Light("light"),
    Dark("dark"),
    ;

    companion object {
        fun fromId(id: String?): ThemeMode = entries.firstOrNull { it.id == id } ?: System
    }
}

/** The colours that follow the page background. Error colours are shared and stay in [Palette]. */
class SchemeColors(
    val background: Int,
    val surfaceContainer: Int,
    val surfaceContainerHigh: Int,
    val surfaceContainerHighest: Int,
    val onSurface: Int,
    val onSurfaceVariant: Int,
    val outline: Int,
    val outlineVariant: Int,
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
)

private val WhiteSailColors = SchemeColors(
    background = Palette.Light.background,
    surfaceContainer = Palette.Light.surfaceContainer,
    surfaceContainerHigh = Palette.Light.surfaceContainerHigh,
    surfaceContainerHighest = Palette.Light.surfaceContainerHighest,
    onSurface = Palette.Light.onSurface,
    onSurfaceVariant = Palette.Light.onSurfaceVariant,
    outline = Palette.Light.outline,
    outlineVariant = Palette.Light.outlineVariant,
    primary = Palette.Light.primary,
    onPrimary = Palette.Light.onPrimary,
    primaryContainer = Palette.Light.primaryContainer,
    onPrimaryContainer = Palette.Light.onPrimaryContainer,
)

private val QuietHarborColors = SchemeColors(
    background = 0xFF8CB2F2.toInt(),
    surfaceContainer = 0xFFA3C2F5.toInt(),
    surfaceContainerHigh = 0xFFB5D0F8.toInt(),
    surfaceContainerHighest = 0xFFC7DCFA.toInt(),
    onSurface = 0xFF0E1626.toInt(),
    onSurfaceVariant = 0xFF1B2A44.toInt(),
    outline = 0xFF2F4A7A.toInt(),
    outlineVariant = 0xFF6A8CC4.toInt(),
    primary = 0xFF0A3480.toInt(),
    onPrimary = 0xFFFFFFFF.toInt(),
    primaryContainer = 0xFFD4E3FB.toInt(),
    onPrimaryContainer = 0xFF0A2A63.toInt(),
)

private val DocksideSunsetColors = SchemeColors(
    background = 0xFFFFDECC.toInt(),
    surfaceContainer = 0xFFFFE8DB.toInt(),
    surfaceContainerHigh = 0xFFFFF0E6.toInt(),
    surfaceContainerHighest = 0xFFFFF7F1.toInt(),
    onSurface = 0xFF241A14.toInt(),
    onSurfaceVariant = 0xFF4A3428.toInt(),
    outline = 0xFF7A5240.toInt(),
    outlineVariant = 0xFFD2AE9A.toInt(),
    primary = 0xFF0B57D0.toInt(),
    onPrimary = 0xFFFFFFFF.toInt(),
    primaryContainer = 0xFFFFEDE3.toInt(),
    onPrimaryContainer = 0xFF3A1A0A.toInt(),
)

private val PortoRooftopsColors = SchemeColors(
    background = 0xFFE2A58B.toInt(),
    surfaceContainer = 0xFFE9B9A3.toInt(),
    surfaceContainerHigh = 0xFFEFCBB9.toInt(),
    surfaceContainerHighest = 0xFFF4DACC.toInt(),
    onSurface = 0xFF2B140B.toInt(),
    onSurfaceVariant = 0xFF4A2517.toInt(),
    outline = 0xFF6E3A26.toInt(),
    outlineVariant = 0xFFC58C73.toInt(),
    primary = 0xFF7A2810.toInt(),
    onPrimary = 0xFFFFFFFF.toInt(),
    primaryContainer = 0xFFF6E0D4.toInt(),
    onPrimaryContainer = 0xFF3F1507.toInt(),
)

/**
 * The page background of the light theme that the reader can pick ("colour scheme" in the settings). The dark theme
 * has one fixed look ([Palette.Dark]). To add a background: add a [SchemeColors] value, an entry here, its name in
 * both strings files and a name in `SettingsScreen.kt`; `SchemeContrastTest` checks the text colours.
 */
enum class Backdrop(val id: String, val colors: SchemeColors) {
    WhiteSail("white-sail", WhiteSailColors),
    QuietHarbor("quiet-harbor", QuietHarborColors),
    DocksideSunset("dockside-sunset", DocksideSunsetColors),
    PortoRooftops("porto-rooftops", PortoRooftopsColors),
    ;

    companion object {
        fun fromId(id: String?): Backdrop = entries.firstOrNull { it.id == id } ?: WhiteSail
    }
}
