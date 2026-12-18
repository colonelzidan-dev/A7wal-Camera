package com.a7wal.camera.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

data class WatermarkResult(
    val outputFile: File,
    val sha256: String
)

object WatermarkProcessor {

    private const val MAX_DIMENSION = 2048

    fun applyRepeatingWatermark(
        context: Context,
        sourceFile: File,
        personName: String,
        referenceCode: String,
        verificationCode: String,
        watermarkLabel: String = "كاميرا الأحوال"
    ): WatermarkResult {
        val rawBitmap = decodeScaledBitmap(sourceFile, MAX_DIMENSION)
        val rotatedBitmap = rotateIfRequired(rawBitmap, sourceFile)
        if (rotatedBitmap !== rawBitmap) {
            rawBitmap.recycle()
        }

        val mutable = rotatedBitmap.copy(Bitmap.Config.ARGB_8888, true)
        if (mutable !== rotatedBitmap) {
            rotatedBitmap.recycle()
        }

        val canvas = Canvas(mutable)
        val width = mutable.width.toFloat()
        val height = mutable.height.toFloat()
        val minSide = minOf(width, height)

        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val tileText = "$watermarkLabel | $personName | $referenceCode | $verificationCode"

        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(68, 255, 255, 255)
            textSize = max(24f, minSide * 0.032f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(2f, 1f, 1f, Color.argb(90, 0, 0, 0))
        }

        val textBounds = Rect()
        watermarkPaint.getTextBounds(tileText, 0, tileText.length, textBounds)
        val stepX = max(textBounds.width() + minSide * 0.18f, minSide * 0.55f)
        val stepY = max(textBounds.height() * 4.5f, minSide * 0.22f)

        canvas.save()
        canvas.rotate(-30f, width / 2f, height / 2f)
        val diagonal = max(width, height) * 1.6f
        var y = -diagonal / 2f
        var rowIndex = 0
        while (y < diagonal * 1.5f) {
            val offsetX = if (rowIndex % 2 == 0) 0f else stepX / 2f
            var x = -diagonal / 2f + offsetX
            while (x < diagonal * 1.5f) {
                canvas.drawText(tileText, x, y, watermarkPaint)
                x += stepX
            }
            y += stepY
            rowIndex++
        }
        canvas.restore()

        // Bottom verification stamp bar
        val barHeight = max(84f, height * 0.085f)
        val barPaint = Paint().apply {
            color = Color.argb(185, 16, 36, 52)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, height - barHeight, width, height, barPaint)

        val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = max(22f, barHeight * 0.30f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val line1 = "$personName  •  المرجع: $referenceCode"
        val line2 = "التحقق: $verificationCode  •  $timestamp"
        val paddingX = max(24f, width * 0.03f)
        canvas.drawText(line1, paddingX, height - barHeight * 0.58f, stampPaint)
        canvas.drawText(line2, paddingX, height - barHeight * 0.20f, stampPaint)

        val docsDir = File(context.filesDir, "documents").apply { mkdirs() }
        val outFile = File(docsDir, "DOC_${System.currentTimeMillis()}_$verificationCode.jpg")
        FileOutputStream(outFile).use { out ->
            mutable.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        mutable.recycle()

        val hash = CodeGenerator.sha256(outFile)
        return WatermarkResult(outputFile = outFile, sha256 = hash)
    }

    private fun decodeScaledBitmap(file: File, maxDim: Int): Bitmap {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, options)

        var inSampleSize = 1
        val longest = max(options.outWidth, options.outHeight)
        while (longest / inSampleSize > maxDim) {
            inSampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
        }
        return BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
            ?: throw IllegalStateException("تعذر قراءة الصورة الملتقطة")
    }

    private fun rotateIfRequired(bitmap: Bitmap, file: File): Bitmap {
        val exif = ExifInterface(file.absolutePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
