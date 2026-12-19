package com.example.viewer.ui

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class PdfPages private constructor(
    private val file: File,
    private val renderer: PdfRenderer,
    private val io: CoroutineDispatcher,
) {
    private val lock = Any()

    @Volatile
    private var closed = false

    val pageCount: Int = renderer.pageCount
    val firstPageRatio: Float = firstRatio(renderer)

    suspend fun render(index: Int, widthPx: Int): Bitmap? = withContext(io) {
        val task = currentCoroutineContext()
        task.ensureActive()
        synchronized(lock) {
            task.ensureActive()
            if (closed || index !in 0 until pageCount) {
                null
            } else {
                renderLocked(index, widthPx)
            }
        }
    }

    fun close() {
        synchronized(lock) {
            if (closed) return
            closed = true
            try {
                renderer.close()
            } finally {
                file.delete()
            }
        }
    }

    private fun renderLocked(index: Int, widthPx: Int): Bitmap {
        val page = renderer.openPage(index)
        try {
            val (width, height) = PdfRenderBudget.size(widthPx, page.width, page.height)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            var completed = false
            try {
                bitmap.eraseColor(android.graphics.Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                completed = true
                return bitmap
            } finally {
                if (!completed) bitmap.recycle()
            }
        } finally {
            page.close()
        }
    }

    companion object {
        private const val DEFAULT_RATIO = 0.707f

        fun open(file: File, io: CoroutineDispatcher): PdfPages {
            val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            var renderer: PdfRenderer? = null
            var transferred = false
            try {
                val opened = PdfRenderer(descriptor)
                renderer = opened
                if (opened.pageCount == 0) throw IOException("PDF has no pages")
                val pages = PdfPages(file, opened, io)
                transferred = true
                return pages
            } finally {
                if (!transferred) {
                    if (renderer == null) descriptor.close() else renderer.close()
                }
            }
        }

        private fun firstRatio(renderer: PdfRenderer): Float {
            val page = renderer.openPage(0)
            try {
                if (page.width <= 0 || page.height <= 0) return DEFAULT_RATIO
                return (page.width.toFloat() / page.height).coerceIn(0.01f, 100f)
            } finally {
                page.close()
            }
        }
    }
}
