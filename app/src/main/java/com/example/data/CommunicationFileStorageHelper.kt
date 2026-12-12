package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.model.CommunicationAttachment
import com.example.model.CommunicationAttachmentValidator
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

enum class CommunicationFileScope {
    NOTICE_ATTACHMENT,
    MESSAGE_ATTACHMENT
}

interface CommunicationFileGateway {
    suspend fun inspectPickedUri(uri: Uri): Result<LocalPickedFile>

    suspend fun uploadAttachment(
        localFile: LocalPickedFile,
        scope: CommunicationFileScope,
        schoolCode: String,
        entityId: String,
        uploadedByUid: String,
        recipientUid: String = ""
    ): Result<CommunicationAttachment>

    suspend fun downloadOrOpenAttachment(attachment: CommunicationAttachment): Result<Uri>

    fun createOpenFileIntent(uri: Uri, mimeType: String): Intent
}

class FirebaseCommunicationFileGateway(
    private val context: Context,
    private val storageProvider: () -> FirebaseStorage = { Firebase.storage }
) : CommunicationFileGateway {

    override suspend fun inspectPickedUri(uri: Uri): Result<LocalPickedFile> = withContext(Dispatchers.IO) {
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
                        if (total > CommunicationAttachmentValidator.MAX_ATTACHMENT_BYTES) break
                    }
                    total
                } ?: 0L
            }

            val mime = CommunicationAttachmentValidator.normalizeMimeType(resolver.getType(uri), cleanName)
            val validationError = CommunicationAttachmentValidator.validateFile(cleanName, mime, actualSize)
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
            Result.failure(
                IllegalStateException(
                    trStatic(
                        "নির্বাচিত ফাইলটি পড়া যায়নি: ${e.localizedMessage ?: "ত্রুটি"}",
                        "Could not read selected file: ${e.localizedMessage ?: "Error"}"
                    ),
                    e
                )
            )
        }
    }

    override suspend fun uploadAttachment(
        localFile: LocalPickedFile,
        scope: CommunicationFileScope,
        schoolCode: String,
        entityId: String,
        uploadedByUid: String,
        recipientUid: String
    ): Result<CommunicationAttachment> = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.parse(localFile.uriString)
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(
                    IllegalStateException(trStatic("নির্বাচিত ফাইলটি খোলা যায়নি।", "Could not open selected file."))
                )

            val validationError = CommunicationAttachmentValidator.validateFile(
                localFile.fileName,
                localFile.mimeType,
                bytes.size.toLong()
            )
            if (validationError != null) {
                return@withContext Result.failure(IllegalArgumentException(validationError))
            }

            val safeSchool = sanitizeSegment(schoolCode.ifBlank { "SYSTEM_WIDE" })
            val safeEntity = sanitizeSegment(entityId.ifBlank { "item_${System.currentTimeMillis()}" })
            val safeFile = "${System.currentTimeMillis()}_${sanitizeFileName(localFile.fileName)}"

            val storagePath = when (scope) {
                CommunicationFileScope.NOTICE_ATTACHMENT ->
                    "notice_attachments/$safeSchool/$safeEntity/$safeFile"
                CommunicationFileScope.MESSAGE_ATTACHMENT ->
                    "message_attachments/$safeSchool/$safeEntity/$safeFile"
            }

            val metadata = storageMetadata {
                contentType = localFile.mimeType
                setCustomMetadata("uploadedByUid", uploadedByUid)
                if (scope == CommunicationFileScope.MESSAGE_ATTACHMENT) {
                    setCustomMetadata("senderUid", uploadedByUid)
                    if (recipientUid.isNotBlank()) {
                        setCustomMetadata("recipientUid", recipientUid)
                    }
                }
            }

            storageProvider().reference.child(storagePath).putBytes(bytes, metadata).await()

            Result.success(
                CommunicationAttachment(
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
                        "ফাইল আপলোড ব্যর্থ হয়েছে (Firebase Storage সক্রিয় আছে কিনা পরীক্ষা করুন): ${e.localizedMessage ?: "স্টোরেজ ত্রুটি"}",
                        "File upload failed (check Firebase Storage configuration): ${e.localizedMessage ?: "Storage error"}"
                    ),
                    e
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    trStatic(
                        "ফাইল আপলোড সম্পন্ন হয়নি: ${e.localizedMessage ?: "অজানা ত্রুটি"}",
                        "File upload did not complete: ${e.localizedMessage ?: "Unknown error"}"
                    ),
                    e
                )
            )
        }
    }

    override suspend fun downloadOrOpenAttachment(attachment: CommunicationAttachment): Result<Uri> =
        withContext(Dispatchers.IO) {
            try {
                if (attachment.localUriString.isNotBlank()) {
                    val localUri = Uri.parse(attachment.localUriString)
                    val canRead = runCatching {
                        context.contentResolver.openInputStream(localUri)?.use { true } ?: false
                    }.getOrDefault(false)
                    if (canRead) return@withContext Result.success(localUri)
                }

                if (attachment.storagePath.isBlank()) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            trStatic("এই ফাইলের স্টোরেজ পাথ পাওয়া যায়নি।", "Storage path for this file was not found.")
                        )
                    )
                }

                val cacheDir = File(context.cacheDir, "communication_downloads").apply {
                    if (!exists()) mkdirs()
                }
                val safeName = sanitizeFileName(attachment.fileName.ifBlank { "udbhash_attachment" })
                val targetFile = File(cacheDir, "${attachment.storagePath.hashCode().toUInt()}_$safeName")

                if (!targetFile.exists() || targetFile.length() <= 0L) {
                    val bytes = storageProvider().reference.child(attachment.storagePath)
                        .getBytes(CommunicationAttachmentValidator.MAX_ATTACHMENT_BYTES)
                        .await()
                    FileOutputStream(targetFile).use { out -> out.write(bytes) }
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
                            "ফাইল ডাউনলোড করা যায়নি (অনুমতি অথবা Storage সেটআপ পরীক্ষা করুন): ${e.localizedMessage ?: "স্টোরেজ ত্রুটি"}",
                            "Could not download file (check permissions or Storage setup): ${e.localizedMessage ?: "Storage error"}"
                        ),
                        e
                    )
                )
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(
                        trStatic(
                            "ফাইল খোলা যায়নি: ${e.localizedMessage ?: "অজানা ত্রুটি"}",
                            "Could not open file: ${e.localizedMessage ?: "Unknown error"}"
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

    private fun sanitizeSegment(raw: String): String =
        raw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").replace(Regex("_+"), "_").trim('_').take(48).ifBlank { "default" }

    private fun sanitizeFileName(raw: String): String =
        raw.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_").replace(Regex("_+"), "_").take(80).ifBlank { "file.bin" }
}

class NoOpCommunicationFileGateway : CommunicationFileGateway {
    override suspend fun inspectPickedUri(uri: Uri): Result<LocalPickedFile> =
        Result.failure(IllegalStateException(trStatic("ফাইল সার্ভিস সংযুক্ত নয়।", "File service is not connected.")))

    override suspend fun uploadAttachment(
        localFile: LocalPickedFile,
        scope: CommunicationFileScope,
        schoolCode: String,
        entityId: String,
        uploadedByUid: String,
        recipientUid: String
    ): Result<CommunicationAttachment> =
        Result.failure(IllegalStateException(trStatic("ফাইল সার্ভিস সংযুক্ত নয়।", "File service is not connected.")))

    override suspend fun downloadOrOpenAttachment(attachment: CommunicationAttachment): Result<Uri> =
        Result.failure(IllegalStateException(trStatic("ফাইল ডাউনলোড সার্ভিস সংযুক্ত নয়।", "File download service is not connected.")))

    override fun createOpenFileIntent(uri: Uri, mimeType: String): Intent =
        Intent(Intent.ACTION_VIEW, uri)
}
