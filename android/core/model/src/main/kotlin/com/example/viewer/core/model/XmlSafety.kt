package com.example.viewer.core.model

object XmlSafety {
    const val MAX_DEPTH = 100

    fun rejectDangerous(xml: String) {
        val lowered = xml.lowercase()
        if (lowered.contains("<!entity") || lowered.contains("<!doctype") && lowered.contains("entity")) {
            throw EngineException(EngineError.CorruptedOrUnsupported(IllegalArgumentException("entity expansion")))
        }
    }
}
