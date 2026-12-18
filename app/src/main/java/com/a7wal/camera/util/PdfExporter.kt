package com.a7wal.camera.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.a7wal.camera.data.local.DocumentEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    fun exportDocumentToPdf(context: Context, document: DocumentEntity): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val headerBgPaint = Paint().apply {
            color = Color.rgb(27, 73, 101)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 76f, headerBgPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("تقرير وثيقة موثقة - كاميرا الأحوال", MARGIN, 34f, titlePaint)

        val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(210, 230, 245)
            textSize = 11f
        }
        val dateText = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            .format(Date(document.createdAt))
        canvas.drawText("تاريخ التوثيق: $dateText", MARGIN, 56f, subTitlePaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 30, 30)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(60, 60, 60)
            textSize = 11.5f
        }

        var y = 104f
        val lineHeight = 20f
        canvas.drawText("عنوان الوثيقة: ${document.title}", MARGIN, y, labelPaint)
        y += lineHeight
        canvas.drawText("الشخص: ${document.personName}", MARGIN, y, labelPaint)
        y += lineHeight
        canvas.drawText("الرمز المرجعي: ${document.referenceCode}", MARGIN, y, valuePaint)
        y += lineHeight
        canvas.drawText("كود التحقق: ${document.verificationCode}", MARGIN, y, valuePaint)
        y += lineHeight
        if (document.notes.isNotBlank()) {
            canvas.drawText("ملاحظات: ${document.notes}", MARGIN, y, valuePaint)
            y += lineHeight
        }

        val dividerPaint = Paint().apply {
            color = Color.rgb(200, 210, 220)
            strokeWidth = 1f
        }
        y += 6f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
        y += 14f

        val imageFile = File(document.imagePath)
        if (imageFile.exists()) {
            val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
            if (bitmap != null) {
                val availableWidth = PAGE_WIDTH - MARGIN * 2
                val availableHeight = PAGE_HEIGHT - y - 48f
                val scale = minOf(
                    availableWidth / bitmap.width.toFloat(),
                    availableHeight / bitmap.height.toFloat()
                )
                val drawWidth = bitmap.width * scale
                val drawHeight = bitmap.height * scale
                val left = (PAGE_WIDTH - drawWidth) / 2f
                val destRect = RectF(left, y, left + drawWidth, y + drawHeight)
                canvas.drawBitmap(bitmap, null, destRect, null)
                bitmap.recycle()
            }
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            textSize = 9f
        }
        canvas.drawText(
            "SHA-256: ${document.sha256.take(32)}...",
            MARGIN,
            PAGE_HEIGHT - 18f,
            footerPaint
        )

        pdfDocument.finishPage(page)

        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val pdfFile = File(exportsDir, "A7wal_${document.verificationCode}.pdf")
        FileOutputStream(pdfFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        return pdfFile
    }
}
