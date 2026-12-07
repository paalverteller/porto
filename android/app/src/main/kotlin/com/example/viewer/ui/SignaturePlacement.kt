package com.example.viewer.ui

/** Where the signature goes: a page (0-based) and a box in fractions of that page, measured from its top left corner. */
class SignaturePlacement(
    val page: Int,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
)
