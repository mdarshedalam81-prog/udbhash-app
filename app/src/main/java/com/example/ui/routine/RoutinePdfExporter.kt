package com.example.ui.routine

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.RoutineSlotRecord
import com.example.model.UdbhashRoutineScheduleConstants
import com.example.ui.theme.isCurrentLocaleBengali
import com.example.ui.theme.localizeClassStatic
import com.example.ui.theme.localizeSectionStatic
import com.example.ui.theme.trStatic
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfExportResult(
    val fileName: String,
    val displayPath: String,
    val contentUri: Uri?
)

interface RoutinePdfExporter {
    suspend fun exportRoutinePdf(
        context: Context,
        title: String,
        subtitle: String,
        slots: List<RoutineSlotRecord>
    ): Result<PdfExportResult>
}

class AndroidRoutinePdfExporter : RoutinePdfExporter {

    override suspend fun exportRoutinePdf(
        context: Context,
        title: String,
        subtitle: String,
        slots: List<RoutineSlotRecord>
    ): Result<PdfExportResult> {
        return try {
            val document = PdfDocument()
            val pageWidth = 842 // A4 Landscape in points
            val pageHeight = 595
            var pageNumber = 1

            val sortedSlots = slots.sortedWith(
                compareBy<RoutineSlotRecord> { UdbhashRoutineScheduleConstants.weekdayOrder(it.weekday) }
                    .thenBy { it.startMinutes }
                    .thenBy { it.periodOrder }
            )

            val navyPaint = Paint().apply {
                color = Color.rgb(13, 27, 62)
                style = Paint.Style.FILL
            }
            val royalBluePaint = Paint().apply {
                color = Color.rgb(37, 99, 235)
                style = Paint.Style.FILL
            }
            val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(219, 234, 254)
                textSize = 11f
            }
            val tableHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 23, 42)
                textSize = 10f
            }
            val breakTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(180, 83, 9)
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val rowAltPaint = Paint().apply {
                color = Color.rgb(248, 250, 252)
                style = Paint.Style.FILL
            }
            val breakRowPaint = Paint().apply {
                color = Color.rgb(255, 251, 235)
                style = Paint.Style.FILL
            }
            val borderPaint = Paint().apply {
                color = Color.rgb(203, 213, 225)
                strokeWidth = 1f
                style = Paint.Style.STROKE
            }
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(100, 116, 139)
                textSize = 9f
            }

            fun startNewPage(): Pair<PdfDocument.Page, Float> {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber++).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas

                // Top Brand Banner
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 74f, navyPaint)
                canvas.drawRect(0f, 70f, pageWidth.toFloat(), 74f, royalBluePaint)
                canvas.drawText(
                    trStatic("উজানগ্রাম মাধ্যমিক বিদ্যালয় — $title", "Ujangram Secondary School — $title"),
                    28f,
                    32f,
                    headerTitlePaint
                )
                canvas.drawText(subtitle, 28f, 54f, headerSubPaint)

                // Table header
                val headerTop = 92f
                val headerBottom = 118f
                canvas.drawRect(28f, headerTop, (pageWidth - 28).toFloat(), headerBottom, royalBluePaint)
                canvas.drawText(trStatic("বার", "Day"), 36f, 109f, tableHeaderPaint)
                canvas.drawText(trStatic("পিরিয়ড", "Period"), 122f, 109f, tableHeaderPaint)
                canvas.drawText(trStatic("সময়", "Time"), 216f, 109f, tableHeaderPaint)
                canvas.drawText(trStatic("বিষয়", "Subject"), 344f, 109f, tableHeaderPaint)
                canvas.drawText(trStatic("শিক্ষক", "Teacher"), 520f, 109f, tableHeaderPaint)
                canvas.drawText(trStatic("শ্রেণি / কক্ষ", "Class / Room"), 688f, 109f, tableHeaderPaint)

                return page to headerBottom
            }

            var (currentPage, currentY) = startNewPage()
            val rowHeight = 26f
            val isBn = isCurrentLocaleBengali()
            val dateFooter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val footerBrandText = trStatic(
                "উজানগ্রাম মাধ্যমিক বিদ্যালয় • উদ্ভাস প্ল্যাটফর্ম কর্তৃক প্রস্তুতকৃত • $dateFooter",
                "Ujangram Secondary School • Generated by UDBHASH • $dateFooter"
            )

            if (sortedSlots.isEmpty()) {
                currentPage.canvas.drawText(
                    trStatic("কোনো রুটিন স্লট পাওয়া যায়নি।", "No routine slots found."),
                    36f,
                    currentY + 28f,
                    cellTextPaint
                )
                currentPage.canvas.drawText(footerBrandText, 28f, pageHeight - 20f, footerPaint)
                document.finishPage(currentPage)
            } else {
                sortedSlots.forEachIndexed { index, slot ->
                    if (currentY + rowHeight > pageHeight - 44f) {
                        currentPage.canvas.drawText(footerBrandText, 28f, pageHeight - 20f, footerPaint)
                        document.finishPage(currentPage)
                        val next = startNewPage()
                        currentPage = next.first
                        currentY = next.second
                    }

                    val canvas = currentPage.canvas
                    val rowTop = currentY
                    val rowBottom = rowTop + rowHeight

                    if (slot.isBreakPeriod) {
                        canvas.drawRect(28f, rowTop, (pageWidth - 28).toFloat(), rowBottom, breakRowPaint)
                    } else if (index % 2 == 1) {
                        canvas.drawRect(28f, rowTop, (pageWidth - 28).toFloat(), rowBottom, rowAltPaint)
                    }
                    canvas.drawRect(28f, rowTop, (pageWidth - 28).toFloat(), rowBottom, borderPaint)

                    val textY = rowTop + 17f
                    val paint = if (slot.isBreakPeriod) breakTextPaint else cellTextPaint
                    canvas.drawText(
                        UdbhashRoutineScheduleConstants.localizeWeekday(slot.weekday, isBn).take(12),
                        36f,
                        textY,
                        paint
                    )
                    canvas.drawText(
                        UdbhashRoutineScheduleConstants.localizePeriod(slot.periodName, isBn).take(14),
                        122f,
                        textY,
                        paint
                    )
                    canvas.drawText("${slot.startTime} - ${slot.endTime}".take(20), 216f, textY, paint)
                    val subjectLabel = if (slot.isBreakPeriod) {
                        val breakText = UdbhashRoutineScheduleConstants.localizeBreakSubject(slot.subjectName, isBn)
                        trStatic("বিরতি ($breakText)", "Break ($breakText)")
                    } else {
                        slot.subjectName
                    }
                    canvas.drawText(subjectLabel.take(26), 344f, textY, paint)
                    canvas.drawText(if (slot.isBreakPeriod) "—" else slot.teacherName.take(24), 520f, textY, paint)
                    val roomClassLabel = "${localizeClassStatic(slot.className)} ${localizeSectionStatic(slot.sectionName)}".trim() +
                        if (slot.roomNumber.isNotBlank()) " (${slot.roomNumber})" else ""
                    canvas.drawText(roomClassLabel.take(24), 688f, textY, paint)

                    currentY = rowBottom
                }
                currentPage.canvas.drawText(footerBrandText, 28f, pageHeight - 20f, footerPaint)
                document.finishPage(currentPage)
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val safeName = "Udbhash_Routine_$timestamp.pdf"

            // Write to app cache for FileProvider instant view/share
            val cacheDir = File(context.cacheDir, "routines").apply { mkdirs() }
            val cacheFile = File(cacheDir, safeName)
            FileOutputStream(cacheFile).use { out ->
                document.writeTo(out)
            }

            // Also attempt MediaStore Downloads save on Q+ or app-specific Download directory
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
                            document.writeTo(out)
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
                    FileOutputStream(outFile).use { out ->
                        document.writeTo(out)
                    }
                    displayPath = outFile.absolutePath
                }
            }

            document.close()

            val providerUri = publicUri ?: try {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
            } catch (_: Exception) {
                null
            }

            Result.success(
                PdfExportResult(
                    fileName = safeName,
                    displayPath = displayPath,
                    contentUri = providerUri
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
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
