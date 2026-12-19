package com.example.viewer.ui

import kotlin.math.floor
import kotlin.math.sqrt

internal object PdfRenderBudget {
    const val MAX_PIXELS = 3_000_000L
    const val MAX_SIDE = 8192
    private const val MAX_WIDTH = 2400

    fun size(requestedWidth: Int, pageWidth: Int, pageHeight: Int): Pair<Int, Int> {
        val width = requestedWidth.coerceIn(1, MAX_WIDTH)
        val aspect = pageHeight.coerceAtLeast(1).toDouble() / pageWidth.coerceAtLeast(1)
        val desiredHeight = width * aspect
        val pixelScale = sqrt(MAX_PIXELS.toDouble() / (width * desiredHeight))
        val scale = minOf(1.0, pixelScale, MAX_SIDE / desiredHeight)
        val resultWidth = floor(width * scale).toInt().coerceIn(1, MAX_WIDTH)
        val heightLimit = minOf(MAX_SIDE, (MAX_PIXELS / resultWidth).toInt())
        val resultHeight = floor(desiredHeight * scale).toInt().coerceIn(1, heightLimit)
        return resultWidth to resultHeight
    }
}
