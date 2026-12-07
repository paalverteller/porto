package com.example.viewer.core.designsystem

/** One entry of a [PortoSelect]. [swatch] is an ARGB colour shown as a dot before the label. */
data class PortoChoice<T>(val value: T, val label: String, val swatch: Int? = null)
