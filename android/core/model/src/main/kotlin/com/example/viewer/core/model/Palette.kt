package com.example.viewer.core.model

object Palette {
    // Ink of the saved signature: dark blue, readable on a white PDF page.
    const val signatureInk = 0xFF14213D.toInt()

    object Light {
        const val background = 0xFFFFFFFF.toInt()
        const val surfaceContainer = 0xFFF0F4F9.toInt()
        const val surfaceContainerHigh = 0xFFE9EEF6.toInt()
        const val surfaceContainerHighest = 0xFFDDE3EA.toInt()
        const val onSurface = 0xFF1F1F1F.toInt()
        const val onSurfaceVariant = 0xFF444746.toInt()
        const val outline = 0xFF747775.toInt()
        const val outlineVariant = 0xFFC4C7C5.toInt()
        const val primary = 0xFF0B57D0.toInt()
        const val onPrimary = 0xFFFFFFFF.toInt()
        const val primaryContainer = 0xFFD3E3FD.toInt()
        const val onPrimaryContainer = 0xFF041E49.toInt()
        const val error = 0xFFB3261E.toInt()
        const val errorContainer = 0xFFF9DEDC.toInt()
        const val onError = 0xFF410E0B.toInt()
        const val searchHighlight = 0xFFFDE293.toInt()
    }

    object Dark {
        const val background = 0xFF0B0D17.toInt()
        const val surfaceContainer = 0xFF151829.toInt()
        const val surfaceContainerHigh = 0xFF1E2237.toInt()
        const val surfaceContainerHighest = 0xFF282D47.toInt()
        const val onSurface = 0xFFE4E6F1.toInt()
        const val onSurfaceVariant = 0xFFB4B8CC.toInt()
        const val outline = 0xFF8387A0.toInt()
        const val outlineVariant = 0xFF3A3F5C.toInt()
        const val primary = 0xFFA8C7FA.toInt()
        const val onPrimary = 0xFF062E6F.toInt()
        const val primaryContainer = 0xFF0842A0.toInt()
        const val onPrimaryContainer = 0xFFD3E3FD.toInt()
        const val error = 0xFFF2B8B5.toInt()
        const val errorContainer = 0xFF8C1D18.toInt()
        const val onError = 0xFFF9DEDC.toInt()
        const val searchHighlight = 0xFF6E5600.toInt()
    }
}

fun contrastRatio(foreground: Int, background: Int): Double {
    val lighter = maxOf(relativeLuminance(foreground), relativeLuminance(background))
    val darker = minOf(relativeLuminance(foreground), relativeLuminance(background))
    return (lighter + 0.05) / (darker + 0.05)
}

fun relativeLuminance(color: Int): Double {
    fun channel(value: Int): Double {
        val s = value / 255.0
        return if (s <= 0.04045) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
    }
    val r = channel((color shr 16) and 0xff)
    val g = channel((color shr 8) and 0xff)
    val b = channel(color and 0xff)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
}
