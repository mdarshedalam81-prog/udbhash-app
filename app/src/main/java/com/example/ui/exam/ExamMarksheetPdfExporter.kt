package com.example.ui.exam

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.ExamResultOutcome
import com.example.model.StudentExamResultRecord
import com.example.ui.theme.isCurrentLocaleBengali
import com.example.ui.theme.localizeClassStatic
import com.example.ui.theme.localizeSectionStatic
import com.example.ui.theme.trStatic
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MarksheetPdfExportResult(
    val fileName: String,
    val displayPath: String,
    val contentUri: Uri?
)

interface ExamMarksheetPdfExporter {
    suspend fun exportMarksheetPdf(
        context: Context,
        result: StudentExamResultRecord
    ): Result<MarksheetPdfExportResult>
}

class AndroidExamMarksheetPdfExporter : ExamMarksheetPdfExporter {

    override suspend fun exportMarksheetPdf(
        context: Context,
        result: StudentExamResultRecord
    ): Result<MarksheetPdfExportResult> {
        return try {
            val isBn = isCurrentLocaleBengali()
            val bengaliBaseTypeface = runCatching {
                ResourcesCompat.getFont(context, R.font.hind_siliguri_regular)
            }.getOrNull() ?: Typeface.DEFAULT
            val bengaliBoldTypeface = runCatching {
                ResourcesCompat.getFont(context, R.font.hind_siliguri_bold)
            }.getOrNull() ?: Typeface.create(bengaliBaseTypeface, Typeface.BOLD)

            val logoBitmap = runCatching {
                BitmapFactory.decodeResource(context.resources, R.drawable.udbhash_app_icon_1796696575306)
            }.getOrNull()

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val cleanStudent = result.studentId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(20)
            val safeName = "Udbhash_Marksheet_${cleanStudent}_$timestamp.pdf"

            val cacheDir = File(context.cacheDir, "marksheets").apply { mkdirs() }
            val cacheFile = File(cacheDir, safeName)

            val nativePdfSucceeded = runCatching {
                val document = PdfDocument()
                try {
                    val pageWidth = 595 // A4 Portrait points
                    val pageHeight = 842
                    var pageNumber = 1

                    val navyPaint = Paint().apply {
                        color = Color.rgb(10, 25, 47)
                        style = Paint.Style.FILL
                    }
                    val royalBluePaint = Paint().apply {
                        color = Color.rgb(30, 136, 229)
                        style = Paint.Style.FILL
                    }
                    val cyanAccentPaint = Paint().apply {
                        color = Color.rgb(0, 172, 193)
                        style = Paint.Style.FILL
                    }
                    val softSurfacePaint = Paint().apply {
                        color = Color.rgb(245, 249, 255)
                        style = Paint.Style.FILL
                    }
                    val altRowPaint = Paint().apply {
                        color = Color.rgb(248, 250, 252)
                        style = Paint.Style.FILL
                    }
                    val successFillPaint = Paint().apply {
                        color = Color.rgb(236, 253, 245)
                        style = Paint.Style.FILL
                    }
                    val failFillPaint = Paint().apply {
                        color = Color.rgb(254, 242, 242)
                        style = Paint.Style.FILL
                    }
                    val borderPaint = Paint().apply {
                        color = Color.rgb(203, 213, 225)
                        strokeWidth = 1f
                        style = Paint.Style.STROKE
                    }
                    val titleWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.WHITE
                        textSize = 18f
                        typeface = bengaliBoldTypeface
                    }
                    val subWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(219, 234, 254)
                        textSize = 10.5f
                        typeface = bengaliBaseTypeface
                    }
                    val sectionHeadingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(10, 25, 47)
                        textSize = 12f
                        typeface = bengaliBoldTypeface
                    }
                    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(71, 85, 105)
                        textSize = 10f
                        typeface = bengaliBaseTypeface
                    }
                    val valueBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(10, 25, 47)
                        textSize = 10.5f
                        typeface = bengaliBoldTypeface
                    }
                    val tableHeaderTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.WHITE
                        textSize = 9.5f
                        typeface = bengaliBoldTypeface
                    }
                    val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(15, 23, 42)
                        textSize = 9.5f
                        typeface = bengaliBaseTypeface
                    }
                    val passTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(5, 150, 105)
                        textSize = 11f
                        typeface = bengaliBoldTypeface
                    }
                    val failTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(220, 38, 38)
                        textSize = 11f
                        typeface = bengaliBoldTypeface
                    }
                    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(100, 116, 139)
                        textSize = 8.5f
                        typeface = bengaliBaseTypeface
                    }

                    fun startHeaderPage(isContinuation: Boolean): Pair<PdfDocument.Page, Float> {
                        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber++).create()
                        val page = document.startPage(pageInfo)
                        val canvas = page.canvas

                        // Top Header Banner
                        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 92f, navyPaint)
                        canvas.drawRect(0f, 88f, pageWidth.toFloat(), 92f, cyanAccentPaint)

                        if (logoBitmap != null && !logoBitmap.isRecycled && logoBitmap.width > 0 && logoBitmap.height > 0) {
                            runCatching {
                                val dest = Rect(24, 16, 76, 68)
                                canvas.drawBitmap(logoBitmap, null, dest, null)
                            }
                        }

                        val textStartX = if (logoBitmap != null) 88f else 28f
                        canvas.drawText(
                            trStatic("উজানগ্রাম মাধ্যমিক বিদ্যালয় — একাডেমিক নম্বরপত্র", "Ujangram Secondary School — Academic Marksheet"),
                            textStartX,
                            38f,
                            titleWhitePaint
                        )
                        canvas.drawText(
                            trStatic(
                                "${result.examName} • শিক্ষাবর্ষ ${result.academicYear} • উদ্ভাস ডিজিটাল ক্যাম্পাস",
                                "${result.examName} • Session ${result.academicYear} • Powered by UDBHASH"
                            ),
                            textStartX,
                            58f,
                            subWhitePaint
                        )
                        val policyDisplay = result.localizedPolicyName(isBn).ifBlank {
                            trStatic("প্রাতিষ্ঠানিক গ্রেডিং স্কেল", "Institutional Grading Scale")
                        }
                        canvas.drawText(
                            trStatic("নীতিমালা: $policyDisplay", "Policy: $policyDisplay"),
                            textStartX,
                            75f,
                            subWhitePaint
                        )

                        var y = 108f
                        if (!isContinuation) {
                            // Student Information Box
                            canvas.drawRect(24f, y, (pageWidth - 24).toFloat(), y + 76f, softSurfacePaint)
                            canvas.drawRect(24f, y, (pageWidth - 24).toFloat(), y + 76f, borderPaint)

                            canvas.drawText(trStatic("শিক্ষার্থীর নাম:", "Student Name:"), 36f, y + 20f, labelPaint)
                            canvas.drawText(result.studentName.take(28), 118f, y + 20f, valueBoldPaint)

                            canvas.drawText(trStatic("আইডি নম্বর:", "Student ID:"), 330f, y + 20f, labelPaint)
                            canvas.drawText(result.studentId.take(20), 400f, y + 20f, valueBoldPaint)

                            canvas.drawText(trStatic("শ্রেণি ও শাখা:", "Class & Section:"), 36f, y + 40f, labelPaint)
                            canvas.drawText(
                                "${localizeClassStatic(result.className)} (${localizeSectionStatic(result.sectionName)})".take(28),
                                118f,
                                y + 40f,
                                valueBoldPaint
                            )

                            canvas.drawText(trStatic("রোল নম্বর:", "Roll No:"), 330f, y + 40f, labelPaint)
                            canvas.drawText(result.rollNumber.toString(), 400f, y + 40f, valueBoldPaint)

                            canvas.drawText(trStatic("অভিভাবক:", "Guardian:"), 36f, y + 60f, labelPaint)
                            canvas.drawText(result.guardianName.ifBlank { "—" }.take(28), 118f, y + 60f, valueBoldPaint)

                            canvas.drawText(trStatic("মেধা স্থান:", "Merit Rank:"), 330f, y + 60f, labelPaint)
                            val rankText = if (result.meritRank > 0) {
                                trStatic("${result.meritRank} তম", "#${result.meritRank}")
                            } else {
                                trStatic("প্রযোজ্য নয়", "N/A")
                            }
                            canvas.drawText(rankText, 400f, y + 60f, valueBoldPaint)

                            y += 92f
                        }

                        // Subject Table Header
                        val hdrTop = y
                        val hdrBottom = y + 24f
                        canvas.drawRect(24f, hdrTop, (pageWidth - 24).toFloat(), hdrBottom, royalBluePaint)
                        canvas.drawText(trStatic("বিষয়", "Subject"), 30f, hdrTop + 16f, tableHeaderTextPaint)
                        canvas.drawText(trStatic("লিখিত", "Written"), 212f, hdrTop + 16f, tableHeaderTextPaint)
                        canvas.drawText(trStatic("নৈর্ব্যক্তিক", "MCQ"), 256f, hdrTop + 16f, tableHeaderTextPaint)
                        canvas.drawText(trStatic("ব্যব.", "Pract."), 305f, hdrTop + 16f, tableHeaderTextPaint)
                        canvas.drawText(trStatic("অন্যান্য", "Other"), 345f, hdrTop + 16f, tableHeaderTextPaint)
                        canvas.drawText(trStatic("মোট / পূর্ণমান", "Total / Max"), 392f, hdrTop + 16f, tableHeaderTextPaint)
                        canvas.drawText(trStatic("গ্রেড", "Grade"), 482f, hdrTop + 16f, tableHeaderTextPaint)
                        canvas.drawText(trStatic("জিপিএ", "GPA"), 530f, hdrTop + 16f, tableHeaderTextPaint)

                        return page to hdrBottom
                    }

                    var (currentPage, currentY) = startHeaderPage(isContinuation = false)
                    val rowHeight = 24f
                    val dateFooter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())

                    val subjects = result.subjectSummaries
                    subjects.forEachIndexed { index, sub ->
                        if (currentY + rowHeight > pageHeight - 135f) {
                            currentPage.canvas.drawText(
                                trStatic("উজানগ্রাম মাধ্যমিক বিদ্যালয় • প্রস্তুতকারী উদ্ভাস প্ল্যাটফর্ম • $dateFooter", "Ujangram Secondary School • Powered by UDBHASH • $dateFooter"),
                                24f,
                                pageHeight - 20f,
                                footerPaint
                            )
                            document.finishPage(currentPage)
                            val next = startHeaderPage(isContinuation = true)
                            currentPage = next.first
                            currentY = next.second
                        }

                        val canvas = currentPage.canvas
                        val top = currentY
                        val bottom = top + rowHeight
                        if (index % 2 == 1) {
                            canvas.drawRect(24f, top, (pageWidth - 24).toFloat(), bottom, altRowPaint)
                        }
                        canvas.drawRect(24f, top, (pageWidth - 24).toFloat(), bottom, borderPaint)

                        val textY = top + 16f
                        val optionalTag = if (sub.isOptional) trStatic(" (ঐচ্ছিক)", " (Optional)") else ""
                        val title = "${sub.localizedSubjectName(isBn)}$optionalTag"
                        canvas.drawText(title.take(28), 30f, textY, cellTextPaint)
                        canvas.drawText(formatScore(sub.writtenMarks), 218f, textY, cellTextPaint)
                        canvas.drawText(formatScore(sub.mcqMarks), 264f, textY, cellTextPaint)
                        canvas.drawText(formatScore(sub.practicalMarks), 305f, textY, cellTextPaint)
                        canvas.drawText(formatScore(sub.otherMarks), 348f, textY, cellTextPaint)
                        canvas.drawText("${formatScore(sub.totalMarks)} / ${formatScore(sub.maxMarks)}", 395f, textY, valueBoldPaint)
                        canvas.drawText(sub.letterGrade, 486f, textY, if (sub.isPassed) valueBoldPaint else failTextPaint)
                        canvas.drawText(String.format(Locale.US, "%.2f", sub.gradePoint), 530f, textY, cellTextPaint)

                        currentY = bottom
                    }

                    // Summary Box
                    val summaryTop = currentY + 16f
                    val isPassed = result.resolvedOutcome == ExamResultOutcome.PASSED
                    currentPage.canvas.drawRect(
                        24f,
                        summaryTop,
                        (pageWidth - 24).toFloat(),
                        summaryTop + 86f,
                        if (isPassed) successFillPaint else failFillPaint
                    )
                    currentPage.canvas.drawRect(24f, summaryTop, (pageWidth - 24).toFloat(), summaryTop + 86f, borderPaint)

                    currentPage.canvas.drawText(
                        trStatic("চূড়ান্ত ফলাফল সারসংক্ষেপ", "Official Result Summary"),
                        36f,
                        summaryTop + 20f,
                        sectionHeadingPaint
                    )
                    currentPage.canvas.drawText(
                        trStatic(
                            "মোট প্রাপ্ত নম্বর: ${formatScore(result.totalObtainedMarks)} / ${formatScore(result.totalMaxMarks)} (${String.format(Locale.US, "%.1f", result.overallPercentage)}%)",
                            "Total Obtained: ${formatScore(result.totalObtainedMarks)} / ${formatScore(result.totalMaxMarks)} (${String.format(Locale.US, "%.1f", result.overallPercentage)}%)"
                        ),
                        36f,
                        summaryTop + 40f,
                        valueBoldPaint
                    )
                    currentPage.canvas.drawText(
                        trStatic(
                            "চূড়ান্ত জিপিএ: ${String.format(Locale.US, "%.2f", result.gpa)}   |   লেটার গ্রেড: ${result.finalGrade}",
                            "Final GPA: ${String.format(Locale.US, "%.2f", result.gpa)}   |   Letter Grade: ${result.finalGrade}"
                        ),
                        36f,
                        summaryTop + 58f,
                        valueBoldPaint
                    )
                    val statusStr = if (isPassed) {
                        trStatic(
                            "ফলাফল: উত্তীর্ণ${if (result.meritRank > 0) " • শ্রেণিতে মেধা স্থান: ${result.meritRank}" else ""}",
                            "Result: Passed${if (result.meritRank > 0) " • Class Merit Rank: #${result.meritRank}" else ""}"
                        )
                    } else {
                        trStatic(
                            "ফলাফল: অকৃতকার্য • অকৃতকার্য বিষয়: ${result.failedSubjectCount} টি",
                            "Result: Failed • Failed Subjects: ${result.failedSubjectCount}"
                        )
                    }
                    currentPage.canvas.drawText(
                        statusStr,
                        36f,
                        summaryTop + 76f,
                        if (isPassed) passTextPaint else failTextPaint
                    )

                    currentPage.canvas.drawText(
                        trStatic(
                            "উজানগ্রাম মাধ্যমিক বিদ্যালয় • উদ্ভাস প্ল্যাটফর্ম কর্তৃক স্বয়ংক্রিয়ভাবে প্রস্তুত • $dateFooter",
                            "Ujangram Secondary School • Generated by UDBHASH Smart School System • $dateFooter"
                        ),
                        24f,
                        pageHeight - 20f,
                        footerPaint
                    )
                    document.finishPage(currentPage)

                    FileOutputStream(cacheFile).use { out -> document.writeTo(out) }
                } finally {
                    runCatching { document.close() }
                }
            }.isSuccess

            if (!nativePdfSucceeded || !cacheFile.exists() || cacheFile.length() < 100L) {
                writeBasicPdfFallback(cacheFile, result)
            }

            var displayPath = cacheFile.absolutePath
            var publicUri: Uri? = null

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Udbhash")
                }
                val resolver = context.contentResolver
                val insertedUri = try {
                    resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                } catch (_: Exception) {
                    null
                }
                if (insertedUri != null) {
                    try {
                        resolver.openOutputStream(insertedUri)?.use { out ->
                            cacheFile.inputStream().use { input -> input.copyTo(out) }
                        }
                        publicUri = insertedUri
                        displayPath = "Downloads/Udbhash/$safeName"
                    } catch (_: Exception) {
                        publicUri = null
                    }
                }
            } else {
                val extDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                if (extDir != null) {
                    val outFile = File(extDir, safeName)
                    runCatching {
                        FileOutputStream(outFile).use { out ->
                            cacheFile.inputStream().use { input -> input.copyTo(out) }
                        }
                        displayPath = outFile.absolutePath
                    }
                }
            }

            val providerUri = publicUri ?: try {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
            } catch (_: Exception) {
                null
            }

            Result.success(
                MarksheetPdfExportResult(
                    fileName = safeName,
                    displayPath = displayPath,
                    contentUri = providerUri
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun formatScore(score: Double): String {
        return if (score % 1.0 == 0.0) score.toInt().toString() else String.format(Locale.US, "%.1f", score)
    }

    private fun writeBasicPdfFallback(target: File, result: StudentExamResultRecord) {
        fun escapePdfText(raw: String): String =
            raw.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)").filter { it.code in 32..126 }

        val lines = buildList {
            add("UDBHASH Academic Transcript")
            add("Student ID: ${result.studentId} | Roll: ${result.rollNumber}")
            add("Academic Year: ${result.academicYear} | School: ${result.schoolCode}")
            add("Obtained: ${formatScore(result.totalObtainedMarks)} / ${formatScore(result.totalMaxMarks)} (${String.format(Locale.US, "%.1f", result.overallPercentage)}%)")
            add("GPA: ${String.format(Locale.US, "%.2f", result.gpa)} | Grade: ${result.finalGrade} | Status: ${result.resolvedOutcome.name}")
            result.subjectSummaries.take(25).forEach { sub ->
                add("${sub.subjectCode}: ${formatScore(sub.totalMarks)}/${formatScore(sub.maxMarks)} (${sub.letterGrade})")
            }
        }
        val streamBody = buildString {
            append("BT\n/F1 11 Tf\n48 790 Td\n16 TL\n")
            lines.forEachIndexed { idx, line ->
                if (idx > 0) append("T*\n")
                append("(${escapePdfText(line)}) Tj\n")
            }
            append("ET\n")
        }
        val objs = listOf(
            "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n",
            "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n",
            "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n",
            "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n",
            "5 0 obj\n<< /Length ${streamBody.toByteArray(Charsets.US_ASCII).size} >>\nstream\n$streamBody\nendstream\nendobj\n"
        )
        val header = "%PDF-1.4\n"
        val offsets = mutableListOf<Int>()
        val content = StringBuilder(header)
        objs.forEach { obj ->
            offsets += content.toString().toByteArray(Charsets.US_ASCII).size
            content.append(obj)
        }
        val xrefStart = content.toString().toByteArray(Charsets.US_ASCII).size
        content.append("xref\n0 ${objs.size + 1}\n0000000000 65535 f \n")
        offsets.forEach { off ->
            content.append(String.format(Locale.US, "%010d 00000 n \n", off))
        }
        content.append("trailer\n<< /Size ${objs.size + 1} /Root 1 0 R >>\nstartxref\n$xrefStart\n%%EOF\n")
        target.writeBytes(content.toString().toByteArray(Charsets.US_ASCII))
    }

    companion object {
        fun openPdfIntent(context: Context, uri: Uri): Intent {
            return Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }
}
