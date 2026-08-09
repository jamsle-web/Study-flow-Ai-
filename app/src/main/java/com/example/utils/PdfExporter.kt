package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.local.entities.SmartNoteEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    fun generateNotePdf(context: Context, note: SmartNoteEntity): File? {
        return try {
            val pdfDocument = PdfDocument()

            val pageWidth = 595 // A4 width in points at 72dpi
            val pageHeight = 842 // A4 height in points at 72dpi
            val margin = 40
            val contentWidth = pageWidth - (margin * 2)

            val textPaint = TextPaint().apply {
                color = Color.BLACK
                textSize = 12f
                isAntiAlias = true
            }

            val titlePaint = TextPaint().apply {
                color = Color.rgb(24, 88, 180) // Primary Deep Blue
                textSize = 20f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val headerPaint = TextPaint().apply {
                color = Color.rgb(80, 100, 130)
                textSize = 10f
                isAntiAlias = true
            }

            val metaPaint = TextPaint().apply {
                color = Color.rgb(100, 110, 125)
                textSize = 11f
                isAntiAlias = true
            }

            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(note.createdAt))

            // Clean markdown asterisks from note content for PDF readability
            val cleanContent = note.content.replace("**", "").replace("`", "")

            // Build StaticLayout for content wrapping
            val staticLayout = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                StaticLayout.Builder.obtain(cleanContent, 0, cleanContent.length, textPaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(0f, 1.25f)
                    .setIncludePad(true)
                    .build()
            } else {
                @Suppress("DEPRECATION")
                StaticLayout(
                    cleanContent,
                    textPaint,
                    contentWidth,
                    Layout.Alignment.ALIGN_NORMAL,
                    1.25f,
                    0f,
                    true
                )
            }

            val totalContentHeight = staticLayout.height
            val headerAreaHeight = 150
            val footerAreaHeight = 50
            val usableHeightPerPage = pageHeight - headerAreaHeight - footerAreaHeight

            val lineCount = staticLayout.lineCount
            var currentLine = 0
            var pageNumber = 1

            while (currentLine < lineCount || pageNumber == 1) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas

                // Draw Top Branding Banner
                val brandPaint = Paint().apply {
                    color = Color.rgb(238, 242, 255)
                }
                canvas.drawRoundRect(RectF(margin.toFloat(), 25f, (pageWidth - margin).toFloat(), 70f), 12f, 12f, brandPaint)

                canvas.drawText("STUDYFLOW AI TUTOR • SMART NOTE PDF EXPORT", (margin + 16).toFloat(), 52f, headerPaint)

                // Note Title
                canvas.drawText(note.title, margin.toFloat(), 100f, titlePaint)

                // Metadata
                val metaText = "Subject: ${note.subject}   |   Topic: ${note.topic}   |   Date: $dateStr"
                canvas.drawText(metaText, margin.toFloat(), 122f, metaPaint)

                // Divider Line
                val linePaint = Paint().apply {
                    color = Color.rgb(210, 220, 235)
                    strokeWidth = 1.5f
                }
                canvas.drawLine(margin.toFloat(), 135f, (pageWidth - margin).toFloat(), 135f, linePaint)

                // Draw Content Lines for this page
                val startY = 150f
                val startLineForPage = currentLine
                var heightUsedOnPage = 0

                while (currentLine < lineCount) {
                    val lineBottom = staticLayout.getLineBottom(currentLine)
                    val lineTop = staticLayout.getLineTop(currentLine)
                    val lineHeight = lineBottom - lineTop

                    if (heightUsedOnPage + lineHeight > usableHeightPerPage && currentLine > startLineForPage) {
                        break // Fill remaining onto next page
                    }

                    heightUsedOnPage += lineHeight
                    currentLine++
                }

                canvas.save()
                canvas.translate(margin.toFloat(), startY)

                val clipTop = staticLayout.getLineTop(startLineForPage)
                val clipBottom = if (currentLine > 0) staticLayout.getLineBottom(currentLine - 1) else clipTop
                canvas.clipRect(0, 0, contentWidth, clipBottom - clipTop)
                canvas.translate(0f, -clipTop.toFloat())
                staticLayout.draw(canvas)
                canvas.restore()

                // Footer
                val footerPaint = TextPaint().apply {
                    color = Color.GRAY
                    textSize = 9f
                }
                canvas.drawText("Page $pageNumber", (pageWidth - margin - 40).toFloat(), (pageHeight - 25).toFloat(), footerPaint)
                canvas.drawText("Saved via StudyFlow AI App", margin.toFloat(), (pageHeight - 25).toFloat(), footerPaint)

                pdfDocument.finishPage(page)
                pageNumber++

                if (currentLine >= lineCount) break
            }

            // Save PDF file in application cache directory
            val sanitizedTitle = note.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(30)
            val fileName = "Note_${sanitizedTitle}_${System.currentTimeMillis()}.pdf"
            val pdfFile = File(context.cacheDir, fileName)

            FileOutputStream(pdfFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun sharePdf(context: Context, pdfFile: File) {
        try {
            val authority = "${context.packageName}.provider"
            val uri: Uri = FileProvider.getUriForFile(context, authority, pdfFile)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Smart Note PDF Document")
                putExtra(Intent.EXTRA_TEXT, "Exported Smart Note study document from StudyFlow AI Tutor.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Save or Share Smart Note PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to share PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
