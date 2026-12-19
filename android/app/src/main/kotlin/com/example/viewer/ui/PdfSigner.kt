package com.example.viewer.ui

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Writes a signed copy of a PDF with the platform classes only (no new library). The platform cannot edit a PDF, so every
 * page is rendered to an image (about 144 dpi) and written into a new PDF, and the signature is drawn on its page.
 * The copy looks like the original but its text cannot be selected or searched. Blocks on disk: call it off the main thread.
 */
@Singleton
class PdfSigner @Inject constructor() {
    /** Returns false when the PDF has no pages, too many pages, or [placement] is outside it. [input] must be a real file. */
    fun sign(
        input: File,
        signature: Bitmap,
        placement: SignaturePlacement,
        output: OutputStream,
        checkpoint: () -> Unit = {},
    ): Boolean {
        checkpoint()
        val descriptor = ParcelFileDescriptor.open(input, ParcelFileDescriptor.MODE_READ_ONLY)
        var opened: PdfRenderer? = null
        try {
            val renderer = PdfRenderer(descriptor)
            opened = renderer
            val pages = renderer.pageCount
            if (pages !in 1..MAX_PAGES || placement.page !in 0 until pages) return false
            val document = PdfDocument()
            try {
                for (index in 0 until pages) {
                    checkpoint()
                    copyPage(renderer, document, index, if (index == placement.page) signature else null, placement)
                }
                checkpoint()
                document.writeTo(output)
                checkpoint()
                return true
            } finally {
                document.close()
            }
        } finally {
            if (opened == null) descriptor.close() else opened.close()
        }
    }

    private fun copyPage(
        renderer: PdfRenderer,
        document: PdfDocument,
        index: Int,
        signature: Bitmap?,
        placement: SignaturePlacement,
    ) {
        val page = renderer.openPage(index)
        try {
            val width = page.width
            val height = page.height
            val scale = min(RENDER_SCALE, MAX_SIDE_PX / max(width, height).toFloat())
            val bitmap = Bitmap.createBitmap(
                (width * scale).roundToInt().coerceAtLeast(1),
                (height * scale).roundToInt().coerceAtLeast(1),
                Bitmap.Config.ARGB_8888,
            )
            try {
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                val info = PdfDocument.PageInfo.Builder(width, height, index + 1).create()
                drawSignedPage(document, info, bitmap, signature, placement)
            } finally {
                bitmap.recycle()
            }
        } finally {
            page.close()
        }
    }

    private fun drawSignedPage(
        document: PdfDocument,
        info: PdfDocument.PageInfo,
        bitmap: Bitmap,
        signature: Bitmap?,
        placement: SignaturePlacement,
    ) {
        val target = document.startPage(info)
        try {
            val width = info.pageWidth
            val height = info.pageHeight
            val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
            target.canvas.drawBitmap(bitmap, null, Rect(0, 0, width, height), paint)
            if (signature != null) {
                val box = RectF(
                    placement.left * width,
                    placement.top * height,
                    (placement.left + placement.width) * width,
                    (placement.top + placement.height) * height,
                )
                target.canvas.drawBitmap(signature, null, box, paint)
            }
        } finally {
            document.finishPage(target)
        }
    }

    private companion object {
        const val RENDER_SCALE = 2f
        const val MAX_SIDE_PX = 2600f
        const val MAX_PAGES = 300
    }
}
