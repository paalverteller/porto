package com.example.viewer.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import com.example.viewer.core.model.Palette
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The reader's signature: one transparent PNG in the app-private storage (`filesDir/signature.png`). It is drawn from the
 * strokes the reader makes on the signature page, cropped to the ink and scaled down when it is large. It never leaves
 * the app except inside a PDF that the reader signs and saves. Methods block on disk: call them off the main thread.
 */
@Singleton
class SignatureStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val file: File get() = File(context.filesDir, FILE_NAME)
    private val mutable = MutableStateFlow<Bitmap?>(null)
    val signature: StateFlow<Bitmap?> = mutable.asStateFlow()

    /** Reads the saved picture into [signature]. */
    fun refresh() {
        mutable.value = if (file.exists()) BitmapFactory.decodeFile(file.path) else null
    }

    /** Draws [strokes] (points in pixels of the drawing area) into a picture and saves it. Returns false on failure. */
    fun save(strokes: List<List<PointF>>): Boolean {
        val bitmap = render(strokes) ?: return false
        return try {
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
            mutable.value = bitmap
            true
        } catch (expected: IOException) {
            false
        }
    }

    fun delete() {
        file.delete()
        mutable.value = null
    }

    private fun render(strokes: List<List<PointF>>): Bitmap? {
        val points = strokes.flatten()
        if (points.isEmpty()) return null
        val minX = points.minOf { it.x }
        val minY = points.minOf { it.y }
        val rawW = points.maxOf { it.x } - minX + 2 * PAD
        val rawH = points.maxOf { it.y } - minY + 2 * PAD
        val scale = min(1f, MAX_SIDE / max(rawW, rawH))
        val bitmap = Bitmap.createBitmap(
            (rawW * scale).roundToInt().coerceAtLeast(1),
            (rawH * scale).roundToInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
        val canvas = Canvas(bitmap)
        canvas.scale(scale, scale)
        canvas.translate(PAD - minX, PAD - minY)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Palette.signatureInk
            strokeWidth = INK_WIDTH
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        strokes.forEach { stroke -> drawStroke(canvas, stroke, paint) }
        return bitmap
    }

    private fun drawStroke(canvas: Canvas, stroke: List<PointF>, paint: Paint) {
        val first = stroke.firstOrNull() ?: return
        if (stroke.size == 1) {
            canvas.drawPoint(first.x, first.y, paint)
            return
        }
        val path = Path().apply {
            moveTo(first.x, first.y)
            stroke.drop(1).forEach { lineTo(it.x, it.y) }
        }
        paint.style = Paint.Style.STROKE
        canvas.drawPath(path, paint)
    }

    private companion object {
        const val FILE_NAME = "signature.png"
        const val PNG_QUALITY = 100
        const val INK_WIDTH = 6f
        const val PAD = 12f
        const val MAX_SIDE = 1200f
    }
}
