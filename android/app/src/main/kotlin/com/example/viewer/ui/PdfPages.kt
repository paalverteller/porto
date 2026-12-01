package com.example.viewer.ui

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

/**
 * An open PDF (interim viewer). PdfRenderer is not thread-safe and allows one open page at a time, so every call
 * into it runs under [lock]. close() waits for a render in progress, then releases the file and deletes the cache copy.
 */
class PdfPages private constructor(
    private val file: File,
    private val descriptor: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
    private val io: CoroutineDispatcher,
) {
    private val lock = Any()

    @Volatile
    private var closed = false

    val pageCount: Int = renderer.pageCount

    /** Width divided by height of the first page: the placeholder shape until a page is rendered. */
    val firstPageRatio: Float = firstRatio(renderer)

    /** Renders one page at [widthPx] pixels wide. Returns null when the document was closed meanwhile. */
    suspend fun render(index: Int, widthPx: Int): Bitmap? = withContext(io) {
        synchronized(lock) { if (closed) null else renderLocked(index, widthPx) }
    }

    fun close() {
        synchronized(lock) {
            if (closed) return
            closed = true
            renderer.close()
            descriptor.close()
            file.delete()
        }
    }

    private fun renderLocked(index: Int, widthPx: Int): Bitmap {
        val page = renderer.openPage(index)
        try {
            val width = widthPx.coerceAtLeast(1)
            val height = (width.toFloat() * page.height / page.width).roundToInt().coerceIn(1, MAX_HEIGHT_PX)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            return bitmap
        } finally {
            page.close()
        }
    }

    companion object {
        private const val MAX_HEIGHT_PX = 12000
        private const val DEFAULT_RATIO = 0.707f

        /**
         * Opens [file]. Throws SecurityException for a password-protected PDF and IOException for a damaged or empty one.
         */
        fun open(file: File, io: CoroutineDispatcher): PdfPages {
            val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            return runCatching { create(file, descriptor, io) }
                .onFailure { descriptor.close() }
                .getOrThrow()
        }

        private fun create(file: File, descriptor: ParcelFileDescriptor, io: CoroutineDispatcher): PdfPages {
            val renderer = PdfRenderer(descriptor)
            if (renderer.pageCount == 0) {
                renderer.close()
                throw IOException("PDF has no pages")
            }
            return PdfPages(file, descriptor, renderer, io)
        }

        private fun firstRatio(renderer: PdfRenderer): Float {
            if (renderer.pageCount == 0) return DEFAULT_RATIO
            val page = renderer.openPage(0)
            try {
                return page.width.toFloat() / page.height
            } finally {
                page.close()
            }
        }
    }
}
