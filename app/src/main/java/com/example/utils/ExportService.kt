package com.example.utils

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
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
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.local.entities.SmartNoteEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportService {

    fun hasStoragePermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            true
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun exportNotesToPdf(context: Context, notes: List<SmartNoteEntity>): File? {
        if (notes.isEmpty()) {
            Toast.makeText(context, "No notes available to export", Toast.LENGTH_SHORT).show()
            return null
        }

        return try {
            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 40
            val contentWidth = pageWidth - (margin * 2)

            val textPaint = TextPaint().apply {
                color = Color.BLACK
                textSize = 11f
                isAntiAlias = true
            }

            val titlePaint = TextPaint().apply {
                color = Color.rgb(24, 88, 180)
                textSize = 22f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val noteHeaderPaint = TextPaint().apply {
                color = Color.rgb(30, 41, 59)
                textSize = 15f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val metaPaint = TextPaint().apply {
                color = Color.rgb(100, 116, 139)
                textSize = 10f
                isAntiAlias = true
            }

            val headerPaint = TextPaint().apply {
                color = Color.rgb(71, 85, 105)
                textSize = 10f
                isAntiAlias = true
            }

            var currentPageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNumber).create()
            var currentPage = pdfDocument.startPage(pageInfo)
            var canvas = currentPage.canvas

            // Header Banner
            val brandPaint = Paint().apply { color = Color.rgb(238, 242, 255) }
            canvas.drawRoundRect(RectF(margin.toFloat(), 20f, (pageWidth - margin).toFloat(), 65f), 12f, 12f, brandPaint)
            canvas.drawText("STUDYFLOW AI TUTOR • COMPLETE SMART NOTES EXPORT", (margin + 16).toFloat(), 46f, headerPaint)

            canvas.drawText("All Smart Notes Summary", margin.toFloat(), 95f, titlePaint)
            val exportDateStr = SimpleDateFormat("MMMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Exported on $exportDateStr • Total Notes: ${notes.size}", margin.toFloat(), 115f, metaPaint)

            val linePaint = Paint().apply {
                color = Color.rgb(203, 213, 225)
                strokeWidth = 1.5f
            }
            canvas.drawLine(margin.toFloat(), 128f, (pageWidth - margin).toFloat(), 128f, linePaint)

            var currentY = 145f

            for ((index, note) in notes.withIndex()) {
                val cleanContent = note.content.replace("**", "").replace("`", "")
                val noteDateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(note.createdAt))

                val noteTitleText = "${index + 1}. ${note.title}"
                val noteMetaText = "Subject: ${note.subject}  |  Topic: ${note.topic}  |  Date: $noteDateStr"

                val staticLayout = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    StaticLayout.Builder.obtain(cleanContent, 0, cleanContent.length, textPaint, contentWidth - 24)
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                        .setLineSpacing(0f, 1.2f)
                        .setIncludePad(true)
                        .build()
                } else {
                    @Suppress("DEPRECATION")
                    StaticLayout(cleanContent, textPaint, contentWidth - 24, Layout.Alignment.ALIGN_NORMAL, 1.2f, 0f, true)
                }

                val estimatedNoteHeight = 50f + staticLayout.height + 15f

                if (currentY + estimatedNoteHeight > pageHeight - 50) {
                    drawFooter(canvas, currentPageNumber, pageWidth, pageHeight, margin)
                    pdfDocument.finishPage(currentPage)

                    currentPageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNumber).create()
                    currentPage = pdfDocument.startPage(pageInfo)
                    canvas = currentPage.canvas
                    currentY = 40f
                }

                val cardBg = Paint().apply { color = Color.rgb(248, 250, 252) }
                canvas.drawRoundRect(
                    RectF(margin.toFloat(), currentY, (pageWidth - margin).toFloat(), currentY + estimatedNoteHeight - 8f),
                    10f, 10f, cardBg
                )

                canvas.drawText(noteTitleText, (margin + 12).toFloat(), currentY + 22f, noteHeaderPaint)
                canvas.drawText(noteMetaText, (margin + 12).toFloat(), currentY + 38f, metaPaint)

                canvas.save()
                canvas.translate((margin + 12).toFloat(), currentY + 46f)
                staticLayout.draw(canvas)
                canvas.restore()

                currentY += estimatedNoteHeight + 10f
            }

            drawFooter(canvas, currentPageNumber, pageWidth, pageHeight, margin)
            pdfDocument.finishPage(currentPage)

            val fileName = "SmartNotes_Export_${System.currentTimeMillis()}.pdf"
            val pdfFile = File(context.cacheDir, fileName)

            FileOutputStream(pdfFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Export error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            null
        }
    }

    private fun drawFooter(canvas: Canvas, pageNum: Int, pageWidth: Int, pageHeight: Int, margin: Int) {
        val footerPaint = TextPaint().apply {
            color = Color.GRAY
            textSize = 9f
        }
        canvas.drawText("Page $pageNum", (pageWidth - margin - 40).toFloat(), (pageHeight - 20).toFloat(), footerPaint)
        canvas.drawText("StudyFlow AI Tutor • Smart Notes", margin.toFloat(), (pageHeight - 20).toFloat(), footerPaint)
    }

    fun openOrSharePdf(context: Context, pdfFile: File) {
        try {
            val authority = "${context.packageName}.provider"
            val uri: Uri = FileProvider.getUriForFile(context, authority, pdfFile)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Smart Notes Export")
                putExtra(Intent.EXTRA_TEXT, "Exported Smart Notes PDF document from StudyFlow AI Tutor.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(intent, "Download or Share Smart Notes PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open PDF viewer: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
