package com.example.viewer.engine.api

import com.example.viewer.core.io.FileSource
import com.example.viewer.core.model.Confidence
import com.example.viewer.core.model.DocumentSession
import com.example.viewer.core.model.EngineResult
import com.example.viewer.core.model.RenderConfig

interface DocumentEngine {
    val id: String
    fun sniff(header: ByteArray, name: String?, mime: String?): Confidence
    suspend fun open(source: FileSource, config: RenderConfig): EngineResult<DocumentSession>
}
