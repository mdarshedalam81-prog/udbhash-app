package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.model.HomeworkAttachment
import com.example.model.HomeworkAttachmentValidator
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class HomeworkFileScope {
    TEACHER_HOMEWORK,
    STUDENT_SUBMISSION,
    LEARNING_MATERIAL
}

data class LocalPickedFile(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val uriString: String
)

interface HomeworkFileGateway {
    suspend fun inspectPickedUri(uri: Uri, scope: HomeworkFileScope): Result<LocalPickedFile>

    suspend fun uploadAttachment(
        localFile: LocalPickedFile,
        scope: HomeworkFileScope,
        schoolCode: String,
        contextKey: String,
        itemId: String,
        studentId: String = "",
        teacherUid: String = "",
        uploadedByUid: String
    ): Result<HomeworkAttachment>

    suspend fun downloadOrOpenAttachment(attachment: HomeworkAttachment): Result<Uri>

    fun createOpenFileIntent(uri: Uri, mimeType: String): Intent
    fun createOpenHttpsIntent(url: String): Intent
}

class FirebaseHomeworkFileGateway(
    private val context: Context,
    private val storageProvider: () -> FirebaseStorage = { Firebase.storage }
) : HomeworkFileGateway {

    override suspend fun inspectPickedUri(
        uri: Uri,
        scope: HomeworkFileScope
    ): Result<LocalPickedFile> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            var displayName = ""
            var reportedSize = -1L

            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) displayName = cursor.getString(nameIdx).orEmpty()
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) reportedSize = cursor.getLong(sizeIdx)
                    }
                }

            val cleanName = displayName.trim().ifBlank {
                uri.lastPathSegment?.substringAfterLast('/')?.trim().orEmpty().ifBlank {
                    "attachment_${System.currentTimeMillis()}"
                }
            }

            val maxAllowed = when (scope) {
                HomeworkFileScope.LEARNING_MATERIAL -> HomeworkAttachmentValidator.MAX_LEARNING_MATERIAL_BYTES
                HomeworkFileScope.TEACHER_HOMEWORK, HomeworkFileScope.STUDENT_SUBMISSION ->
                    HomeworkAttachmentValidator.MAX_HOMEWORK_FILE_BYTES
            }

            val actualSize = if (reportedSize > 0L) {
                reportedSize
            } else {
                resolver.openInputStream(uri)?.use { stream ->
                    val buffer = ByteArray(16 * 1024)
                    var total = 0L
                    while (true) {
                        val read = stream.read(buffer)
                        if (read == -1) break
                        total += read
                        if (total > maxAllowed) break
                    }
                    total
                } ?: 0L
            }

            val mime = HomeworkAttachmentValidator.normalizeMimeType(resolver.getType(uri), cleanName)
            val validationError = when (scope) {
                HomeworkFileScope.TEACHER_HOMEWORK ->
                    HomeworkAttachmentValidator.validateTeacherHomeworkFile(cleanName, mime, actualSize)
                HomeworkFileScope.STUDENT_SUBMISSION ->
                    HomeworkAttachmentValidator.validateStudentSubmissionFile(cleanName, mime, actualSize)
                HomeworkFileScope.LEARNING_MATERIAL ->
                    HomeworkAttachmentValidator.validateLearningMaterialFile(cleanName, mime, actualSize)
            }

            if (validationError != null) {
                return@withContext Result.failure(IllegalArgumentException(validationError))
            }

            Result.success(
                LocalPickedFile(
                    fileName = cleanName,
                    mimeType = mime,
                    sizeBytes = actualSize,
                    uriString = uri.toString()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val fallback = trStatic("ত্রুটি", "Error")
            Result.failure(
                IllegalStateException(
                    trStatic(
                        "নির্বাচিত ফাইলটি পড়া যায়নি: ${e.localizedMessage ?: fallback}",
                        "Could not read selected file: ${e.localizedMessage ?: fallback}"
                    ),
                    e
                )
            )
        }
    }

    override suspend fun uploadAttachment(
        localFile: LocalPickedFile,
        scope: HomeworkFileScope,
        schoolCode: String,
        contextKey: String,
        itemId: String,
        studentId: String,
        teacherUid: String,
        uploadedByUid: String
    ): Result<HomeworkAttachment> = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.parse(localFile.uriString)
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(
                    IllegalStateException(
                        trStatic("নির্বাচিত ফাইলটি খোলা যায়নি।", "Could not open the selected file.")
                    )
                )

            val validationError = when (scope) {
                HomeworkFileScope.TEACHER_HOMEWORK ->
                    HomeworkAttachmentValidator.validateTeacherHomeworkFile(localFile.fileName, localFile.mimeType, bytes.size.toLong())
                HomeworkFileScope.STUDENT_SUBMISSION ->
                    HomeworkAttachmentValidator.validateStudentSubmissionFile(localFile.fileName, localFile.mimeType, bytes.size.toLong())
                HomeworkFileScope.LEARNING_MATERIAL ->
                    HomeworkAttachmentValidator.validateLearningMaterialFile(localFile.fileName, localFile.mimeType, bytes.size.toLong())
            }
            if (validationError != null) {
                return@withContext Result.failure(IllegalArgumentException(validationError))
            }

            val safeSchool = sanitizeSegment(schoolCode.ifBlank { "UD-101" })
            val safeContext = sanitizeSegment(contextKey.ifBlank { "general" })
            val safeItem = sanitizeSegment(itemId.ifBlank { "item_${System.currentTimeMillis()}" })
            val safeStudent = sanitizeSegment(studentId.ifBlank { uploadedByUid })
            val safeFileName = "${System.currentTimeMillis()}_${sanitizeFileName(localFile.fileName)}"

            val storagePath = when (scope) {
                HomeworkFileScope.TEACHER_HOMEWORK ->
                    "homework_attachments/$safeSchool/$safeContext/$safeItem/$safeFileName"
                HomeworkFileScope.STUDENT_SUBMISSION ->
                    "homework_submissions/$safeSchool/$safeContext/$safeStudent/$safeItem/$safeFileName"
                HomeworkFileScope.LEARNING_MATERIAL ->
                    "learning_materials/$safeSchool/$safeContext/$safeItem/$safeFileName"
            }

            val metadataBuilder = storageMetadata {
                contentType = localFile.mimeType
                setCustomMetadata("uploadedByUid", uploadedByUid)
                if (scope == HomeworkFileScope.STUDENT_SUBMISSION) {
                    setCustomMetadata("studentUid", uploadedByUid)
                    if (teacherUid.isNotBlank()) {
                        setCustomMetadata("teacherUid", teacherUid)
                    }
                }
            }

            val storageRef = storageProvider().reference.child(storagePath)
            storageRef.putBytes(bytes, metadataBuilder).await()

            Result.success(
                HomeworkAttachment(
                    fileName = localFile.fileName,
                    mimeType = localFile.mimeType,
                    sizeBytes = bytes.size.toLong(),
                    storagePath = storagePath,
                    uploadedByUid = uploadedByUid,
                    localUriString = localFile.uriString
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: StorageException) {
            Result.failure(
                IllegalStateException(
                    trStatic(
                        "ফাইল আপলোড ব্যর্থ হয়েছে (সার্ভার স্টোরেজ সক্রিয় আছে কিনা পরীক্ষা করুন): ${e.localizedMessage ?: "Storage error"}",
                        "File upload failed (verify Firebase Storage configuration): ${e.localizedMessage ?: "Storage error"}"
                    ),
                    e
                )
            )
        } catch (e: Exception) {
            val unknownErr = trStatic("অজানা ত্রুটি", "Unknown error")
            Result.failure(
                IllegalStateException(
                    trStatic(
                        "ফাইল আপলোড সম্পন্ন হয়নি: ${e.localizedMessage ?: unknownErr}",
                        "File upload could not be completed: ${e.localizedMessage ?: unknownErr}"
                    ),
                    e
                )
            )
        }
    }

    override suspend fun downloadOrOpenAttachment(attachment: HomeworkAttachment): Result<Uri> =
        withContext(Dispatchers.IO) {
            try {
                if (attachment.localUriString.isNotBlank()) {
                    val localUri = Uri.parse(attachment.localUriString)
                    val canRead = runCatching {
                        context.contentResolver.openInputStream(localUri)?.use { true } ?: false
                    }.getOrDefault(false)
                    if (canRead) {
                        return@withContext Result.success(localUri)
                    }
                }

                if (attachment.storagePath.isBlank()) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            trStatic("এই ফাইলের স্টোরেজ পাথ পাওয়া যায়নি।", "Storage path not found for this file.")
                        )
                    )
                }

                val cacheDir = File(context.cacheDir, "learning_downloads").apply {
                    if (!exists()) mkdirs()
                }
                val safeName = sanitizeFileName(attachment.fileName.ifBlank { "udbhash_file" })
                val targetFile = File(cacheDir, "${attachment.storagePath.hashCode().toUInt()}_$safeName")

                if (!targetFile.exists() || targetFile.length() <= 0L) {
                    val maxDownload = HomeworkAttachmentValidator.MAX_LEARNING_MATERIAL_BYTES
                    val bytes = storageProvider().reference.child(attachment.storagePath)
                        .getBytes(maxDownload)
                        .await()
                    FileOutputStream(targetFile).use { out ->
                        out.write(bytes)
                    }
                }

                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    targetFile
                )
                Result.success(contentUri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: StorageException) {
                Result.failure(
                    IllegalStateException(
                        trStatic(
                            "ফাইল ডাউনলোড করা যায়নি (অনুমতি অথবা স্টোরেজ সেটআপ পরীক্ষা করুন): ${e.localizedMessage ?: "Storage error"}",
                            "Could not download file (check permissions or storage setup): ${e.localizedMessage ?: "Storage error"}"
                        ),
                        e
                    )
                )
            } catch (e: Exception) {
                val unknownErr = trStatic("অজানা ত্রুটি", "Unknown error")
                Result.failure(
                    IllegalStateException(
                        trStatic(
                            "ফাইল খোলা যায়নি: ${e.localizedMessage ?: unknownErr}",
                            "Could not open file: ${e.localizedMessage ?: unknownErr}"
                        ),
                        e
                    )
                )
            }
        }

    override fun createOpenFileIntent(uri: Uri, mimeType: String): Intent =
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    override fun createOpenHttpsIntent(url: String): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    private fun sanitizeSegment(raw: String): String =
        raw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").replace(Regex("_+"), "_").trim('_').take(48).ifBlank { "default" }

    private fun sanitizeFileName(raw: String): String =
        raw.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_").replace(Regex("_+"), "_").take(80).ifBlank { "file.bin" }
}

class NoOpHomeworkFileGateway : HomeworkFileGateway {
    override suspend fun inspectPickedUri(uri: Uri, scope: HomeworkFileScope): Result<LocalPickedFile> =
        Result.failure(IllegalStateException(trStatic("ফাইল সার্ভিস সংযুক্ত নয়।", "File service is not connected.")))

    override suspend fun uploadAttachment(
        localFile: LocalPickedFile,
        scope: HomeworkFileScope,
        schoolCode: String,
        contextKey: String,
        itemId: String,
        studentId: String,
        teacherUid: String,
        uploadedByUid: String
    ): Result<HomeworkAttachment> = Result.failure(
        IllegalStateException(trStatic("ফাইল সার্ভিস সংযুক্ত নয়।", "File service is not connected."))
    )

    override suspend fun downloadOrOpenAttachment(attachment: HomeworkAttachment): Result<Uri> =
        Result.failure(IllegalStateException(trStatic("ফাইল ডাউনলোড সার্ভিস সংযুক্ত নয়।", "File download service is not connected.")))

    override fun createOpenFileIntent(uri: Uri, mimeType: String): Intent = Intent(Intent.ACTION_VIEW, uri)
    override fun createOpenHttpsIntent(url: String): Intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
}
