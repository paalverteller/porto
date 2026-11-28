package com.example.viewer.core.model

import java.io.FileNotFoundException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

sealed interface EngineResult<out T> {
    data class Ok<T>(val value: T) : EngineResult<T>
    data class Err(val error: EngineError) : EngineResult<Nothing>
}

sealed interface EngineError {
    data object PasswordRequired : EngineError
    data object PermissionRevoked : EngineError
    data object NotFound : EngineError
    data object Rejected : EngineError
    data class TooLarge(val limitBytes: Long) : EngineError
    data class InsufficientStorage(val needed: Long, val available: Long) : EngineError
    data class ZipBombDetected(val reason: String) : EngineError
    data class CorruptedOrUnsupported(val cause: Throwable? = null) : EngineError
    data class Io(val cause: Throwable) : EngineError
}

class EngineException(val error: EngineError) : Exception()

inline fun <T> engineCall(block: () -> T): EngineResult<T> =
    try {
        EngineResult.Ok(block())
    } catch (e: EngineException) {
        EngineResult.Err(e.error)
    } catch (e: SecurityException) {
        EngineResult.Err(EngineError.PermissionRevoked)
    } catch (e: FileNotFoundException) {
        EngineResult.Err(EngineError.NotFound)
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        EngineResult.Err(EngineError.Io(e))
    }

enum class Confidence { NONE, LOW, HIGH, EXACT }

data class RenderConfig(
    val fontScale: Float = 1f,
    val darkMode: Boolean = false,
    val invertPdfColors: Boolean = false,
    val lineSpacing: Float = 1f,
    val maxLineWidthDp: Int = 680,
)

data class DocumentMetadata(
    val title: String,
    val format: String,
    val sizeBytes: Long?,
    val pageCount: Int?,
)
