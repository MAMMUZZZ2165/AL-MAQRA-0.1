package com.example.core

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.model.Certificate
import java.io.File
import java.io.FileOutputStream

object CertificatePdfExporter {

    private const val PAGE_WIDTH = 842  // A4 Landscape (points)
    private const val PAGE_HEIGHT = 595

    /**
     * Generates a high-resolution AL MAQRA Certificate PDF and saves it directly
     * to the device's Downloads folder using zero-permission MediaStore.Downloads
     * on Android 10+ (API 29+) or app-specific Downloads directory on older versions.
     */
    fun downloadCertificatePdf(context: Context, cert: Certificate): Result<String> {
        return runCatching {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            drawCertificatePage(page.canvas, cert)
            pdfDocument.finishPage(page)

            val safeNum = cert.certificateNumber
                .ifBlank { cert.id.take(8).uppercase() }
                .replace(Regex("[^A-Za-z0-9_-]"), "_")
            val fileName = "AL_MAQRA_Certificate_$safeNum.pdf"

            val savedLocation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/AL_MAQRA")
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Unable to create Downloads entry.")
                resolver.openOutputStream(uri)?.use { out ->
                    pdfDocument.writeTo(out)
                } ?: error("Unable to write certificate file.")
                "Downloads/AL_MAQRA/$fileName"
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir,
                    "AL_MAQRA"
                )
                if (!dir.exists()) dir.mkdirs()
                val outFile = File(dir, fileName)
                FileOutputStream(outFile).use { out ->
                    pdfDocument.writeTo(out)
                }
                outFile.name
            }

            pdfDocument.close()
            savedLocation
        }
    }

    private fun drawCertificatePage(canvas: Canvas, cert: Certificate) {
        val creamColor = Color.parseColor("#F5F0E3")
        val forestGreen = Color.parseColor("#1A422F")
        val goldAccent = Color.parseColor("#B58E43")
        val mutedGreen = Color.parseColor("#476253")
        val white = Color.WHITE

        // 1. Warm Cream Certificate Canvas
        val bgPaint = Paint().apply { color = creamColor; style = Paint.Style.FILL }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        // Inner White Parchment Panel
        val panelRect = RectF(34f, 34f, PAGE_WIDTH - 34f, PAGE_HEIGHT - 34f)
        val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = white; style = Paint.Style.FILL }
        canvas.drawRoundRect(panelRect, 14f, 14f, panelPaint)

        // 2. Ornate Double Border (Deep Forest Green outer + Heritage Gold inner)
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = forestGreen
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawRoundRect(RectF(26f, 26f, PAGE_WIDTH - 26f, PAGE_HEIGHT - 26f), 16f, 16f, outerBorder)

        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(RectF(42f, 42f, PAGE_WIDTH - 42f, PAGE_HEIGHT - 42f), 10f, 10f, innerBorder)

        // Top Deep Forest Ribbon Header
        val headerRect = RectF(42f, 42f, PAGE_WIDTH - 42f, 138f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = forestGreen; style = Paint.Style.FILL }
        canvas.drawRoundRect(headerRect, 10f, 10f, headerPaint)
        // Flatten bottom corners of ribbon
        canvas.drawRect(42f, 120f, PAGE_WIDTH - 42f, 138f, headerPaint)

        // Gold accent divider under ribbon
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            strokeWidth = 2.5f
        }
        canvas.drawLine(42f, 139f, PAGE_WIDTH - 42f, 139f, linePaint)

        val centerX = PAGE_WIDTH / 2f

        // Header Text
        val bismillahPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = creamColor
            textSize = 18f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيم", centerX, 74f, bismillahPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = white
            textSize = 26f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("AL MAQRA QUR'AN ACADEMY", centerX, 108f, brandPaint)

        val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = creamColor
            textSize = 11.5f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.16f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("LEARN. RECITE. REFLECT.", centerX, 127f, taglinePaint)

        // 3. Certificate Title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            textSize = 15f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("OFFICIAL CERTIFICATE OF COMPLETION", centerX, 184f, titlePaint)

        val presentedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedGreen
            textSize = 14f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }
        canvas.drawText("This certificate is proudly presented to", centerX, 218f, presentedPaint)

        // 4. Student Name
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = forestGreen
            textSize = 36f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val studentName = cert.studentName.ifBlank { "AL MAQRA Scholar" }
        canvas.drawText(studentName, centerX, 268f, namePaint)

        // Decorative underline below student name
        canvas.drawLine(centerX - 180f, 282f, centerX + 180f, 282f, linePaint)

        // 5. Course Title & Achievement Body
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedGreen
            textSize = 14f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("for successfully completing the structured Qur'anic program", centerX, 314f, bodyPaint)

        val coursePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = forestGreen
            textSize = 23f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(cert.courseTitle.ifBlank { "Qur'an & Tajweed Program" }, centerX, 348f, coursePaint)

        // Optional Remarks (wrapped up to 2 lines cleanly)
        val cleanRemarks = cert.remarks.trim()
        if (cleanRemarks.isNotBlank()) {
            val remarksPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedGreen
                textSize = 12.5f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            }
            val lines = wrapText(cleanRemarks, 82)
            var yPos = 380f
            lines.take(2).forEach { line ->
                canvas.drawText(line, centerX, yPos, remarksPaint)
                yPos += 18f
            }
        }

        // 6. Official Gold Seal (Bottom Center)
        val sealCenterY = 472f
        val sealOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = forestGreen; style = Paint.Style.FILL }
        val sealRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(centerX, sealCenterY, 38f, sealOuter)
        canvas.drawCircle(centerX, sealCenterY, 33f, sealRing)

        val sealTextTop = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = creamColor
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("VERIFIED", centerX, sealCenterY - 4f, sealTextTop)
        canvas.drawText("AL MAQRA", centerX, sealCenterY + 10f, sealTextTop)

        // 7. Footer Signature & Metadata Columns
        val metaLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedGreen
            textSize = 10.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val metaValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = forestGreen
            textSize = 13.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val sigLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = forestGreen
            strokeWidth = 1.2f
        }

        // Left: Certifying Instructor
        val leftX = 185f
        canvas.drawText(cert.teacherName.ifBlank { "AL MAQRA Faculty" }, leftX, 474f, metaValuePaint)
        canvas.drawLine(leftX - 95f, 484f, leftX + 95f, 484f, sigLinePaint)
        canvas.drawText("Certifying Instructor", leftX, 502f, metaLabelPaint)

        // Right: Certificate Number & Issue Date
        val rightX = PAGE_WIDTH - 185f
        val certNo = cert.certificateNumber.ifBlank { "MAQRA-VERIFIED" }
        val issuedLabel = cert.issuedDateLabel.ifBlank { "Official Issue" }
        canvas.drawText(certNo, rightX, 464f, metaValuePaint)
        canvas.drawText(issuedLabel, rightX, 480f, metaLabelPaint)
        canvas.drawLine(rightX - 95f, 488f, rightX + 95f, 488f, sigLinePaint)
        canvas.drawText("Certificate ID & Date", rightX, 505f, metaLabelPaint)
    }

    private fun wrapText(text: String, maxCharsPerLine: Int): List<String> {
        val words = text.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        val current = StringBuilder()
        for (word in words) {
            if (current.length + word.length + 1 > maxCharsPerLine && current.isNotEmpty()) {
                lines.add(current.toString())
                current.clear()
            }
            if (current.isNotEmpty()) current.append(' ')
            current.append(word)
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}
