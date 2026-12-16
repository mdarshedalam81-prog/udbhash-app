package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class SystemAuditLogRecord(
    @DocumentId val id: String = "",
    val actionType: String = "",
    val targetCollection: String = "",
    val targetEntityId: String = "",
    val summary: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val actorRole: String = "",
    val schoolCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "actionType" to actionType.trim().take(80),
        "targetCollection" to targetCollection.trim().take(80),
        "targetEntityId" to targetEntityId.trim().take(128),
        "summary" to summary.trim().take(400),
        "actorUid" to uid,
        "actorName" to actorName.trim().take(120),
        "actorRole" to actorRole.trim().take(40),
        "schoolCode" to schoolCode.trim().take(40),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SchoolSettingsRecord(
    @DocumentId val id: String = "",
    val schoolNameBn: String = "",
    val schoolNameEn: String = "",
    val schoolCode: String = "",
    val eiin: String = "",
    val establishedYear: String = "",
    val activeSession: String = "",
    val address: String = "",
    val contactEmail: String = "",
    val contactPhone: String = "",
    val allowPublicFeedback: Boolean = true,
    val autoBackupEnabled: Boolean = true,
    val lastBackupNote: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUpsertMap(actorUid: String): Map<String, Any> = mapOf(
        "schoolNameBn" to schoolNameBn.trim(),
        "schoolNameEn" to schoolNameEn.trim(),
        "schoolCode" to schoolCode.trim(),
        "eiin" to eiin.trim(),
        "establishedYear" to establishedYear.trim(),
        "activeSession" to activeSession.trim(),
        "address" to address.trim(),
        "contactEmail" to contactEmail.trim(),
        "contactPhone" to contactPhone.trim(),
        "allowPublicFeedback" to allowPublicFeedback,
        "autoBackupEnabled" to autoBackupEnabled,
        "lastBackupNote" to lastBackupNote.trim(),
        "updatedByUid" to actorUid,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class BehaviourProgressRecord(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val className: String = "",
    val sectionName: String = "",
    val subjectName: String = "",
    val recordType: String = "BEHAVIOUR", // BEHAVIOUR, PROGRESS, FEEDBACK
    val rating: String = "GOOD", // EXCELLENT, GOOD, NEEDS_ATTENTION
    val notes: String = "",
    val schoolCode: String = "",
    val recordedByUid: String = "",
    val recordedByName: String = "",
    val recordedByRole: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(actorUid: String): Map<String, Any> = mapOf(
        "studentId" to studentId.trim(),
        "studentName" to studentName.trim(),
        "className" to className.trim(),
        "sectionName" to sectionName.trim(),
        "subjectName" to subjectName.trim(),
        "recordType" to recordType.trim().uppercase(),
        "rating" to rating.trim().uppercase(),
        "notes" to notes.trim().take(600),
        "schoolCode" to schoolCode.trim(),
        "recordedByUid" to actorUid,
        "recordedByName" to recordedByName.trim(),
        "recordedByRole" to recordedByRole.trim(),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class TeacherSubmittedReport(
    @DocumentId val id: String = "",
    val reportType: String = "CLASS_REPORT", // CLASS_REPORT or SUBJECT_REPORT
    val title: String = "",
    val className: String = "",
    val sectionName: String = "",
    val subjectName: String = "",
    val summary: String = "",
    val attendanceSummary: String = "",
    val academicHighlights: String = "",
    val concerns: String = "",
    val status: String = "SUBMITTED", // SUBMITTED, REVIEWED, ACKNOWLEDGED
    val headTeacherRemarks: String = "",
    val schoolCode: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorRole: String = "",
    val reviewedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "reportType" to reportType.trim().uppercase(),
        "title" to title.trim().take(160),
        "className" to className.trim(),
        "sectionName" to sectionName.trim(),
        "subjectName" to subjectName.trim(),
        "summary" to summary.trim().take(1000),
        "attendanceSummary" to attendanceSummary.trim().take(240),
        "academicHighlights" to academicHighlights.trim().take(500),
        "concerns" to concerns.trim().take(500),
        "status" to "SUBMITTED",
        "headTeacherRemarks" to "",
        "schoolCode" to schoolCode.trim(),
        "authorUid" to uid,
        "authorName" to authorName.trim(),
        "authorRole" to authorRole.trim(),
        "reviewedByUid" to "",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class StudentLeaveRequestRecord(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val className: String = "",
    val sectionName: String = "",
    val guardianUid: String = "",
    val guardianName: String = "",
    val guardianMobile: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val daysCount: Long = 1L,
    val reason: String = "",
    val status: String = "PENDING", // PENDING, FORWARDED, APPROVED, REJECTED
    val forwardedByUid: String = "",
    val forwardedNote: String = "",
    val decisionByUid: String = "",
    val decisionRemarks: String = "",
    val schoolCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "studentId" to studentId.trim(),
        "studentName" to studentName.trim(),
        "className" to className.trim(),
        "sectionName" to sectionName.trim(),
        "guardianUid" to uid,
        "guardianName" to guardianName.trim(),
        "guardianMobile" to guardianMobile.trim(),
        "startDate" to startDate.trim(),
        "endDate" to endDate.trim(),
        "daysCount" to daysCount.coerceAtLeast(1L),
        "reason" to reason.trim().take(600),
        "status" to "PENDING",
        "forwardedByUid" to "",
        "forwardedNote" to "",
        "decisionByUid" to "",
        "decisionRemarks" to "",
        "schoolCode" to schoolCode.trim(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SmcReportRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "INSTITUTIONAL", // INSTITUTIONAL, ACADEMIC, FINANCIAL_SUMMARY, INFRASTRUCTURE
    val sessionYear: String = "",
    val summary: String = "",
    val financialOverview: String = "",
    val academicOverview: String = "",
    val attendanceRateSummary: String = "",
    val status: String = "PUBLISHED",
    val schoolCode: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "title" to title.trim().take(180),
        "category" to category.trim().uppercase(),
        "sessionYear" to sessionYear.trim(),
        "summary" to summary.trim().take(1500),
        "financialOverview" to financialOverview.trim().take(600),
        "academicOverview" to academicOverview.trim().take(600),
        "attendanceRateSummary" to attendanceRateSummary.trim().take(200),
        "status" to status.trim().uppercase(),
        "schoolCode" to schoolCode.trim(),
        "authorUid" to uid,
        "authorName" to authorName.trim(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SmcMeetingRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val meetingDate: String = "",
    val agenda: String = "",
    val decisionsSummary: String = "",
    val venue: String = "",
    val status: String = "SCHEDULED", // SCHEDULED, COMPLETED
    val schoolCode: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "title" to title.trim().take(180),
        "meetingDate" to meetingDate.trim(),
        "agenda" to agenda.trim().take(1000),
        "decisionsSummary" to decisionsSummary.trim().take(1000),
        "venue" to venue.trim().take(160),
        "status" to status.trim().uppercase(),
        "schoolCode" to schoolCode.trim(),
        "createdBy" to uid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SmcSuggestionRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "DEVELOPMENT", // DEVELOPMENT, QUALITY, DISCIPLINE, INFRASTRUCTURE
    val suggestionText: String = "",
    val status: String = "OPEN", // OPEN, UNDER_REVIEW, ADDRESSED
    val responseNote: String = "",
    val respondedByUid: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val schoolCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "title" to title.trim().take(160),
        "category" to category.trim().uppercase(),
        "suggestionText" to suggestionText.trim().take(1200),
        "status" to "OPEN",
        "responseNote" to "",
        "respondedByUid" to "",
        "authorUid" to uid,
        "authorName" to authorName.trim(),
        "schoolCode" to schoolCode.trim(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PublicSchoolInfoRecord(
    @DocumentId val id: String = "",
    val schoolNameBn: String = "",
    val schoolNameEn: String = "",
    val eiin: String = "",
    val establishedYear: String = "",
    val aboutBn: String = "",
    val visionBn: String = "",
    val headTeacherMessageBn: String = "",
    val campusSummaryBn: String = "",
    val addressBn: String = "",
    val contactEmail: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUpsertMap(uid: String): Map<String, Any> = mapOf(
        "schoolNameBn" to schoolNameBn.trim(),
        "schoolNameEn" to schoolNameEn.trim(),
        "eiin" to eiin.trim(),
        "establishedYear" to establishedYear.trim(),
        "aboutBn" to aboutBn.trim().take(1500),
        "visionBn" to visionBn.trim().take(1000),
        "headTeacherMessageBn" to headTeacherMessageBn.trim().take(1200),
        "campusSummaryBn" to campusSummaryBn.trim().take(1000),
        "addressBn" to addressBn.trim(),
        "contactEmail" to contactEmail.trim(),
        "updatedByUid" to uid,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PublicAchievementRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "ACADEMIC", // ACADEMIC, SPORTS, CO_CURRICULAR, DIGITAL
    val year: String = "",
    val description: String = "",
    val highlightMetric: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "title" to title.trim().take(180),
        "category" to category.trim().uppercase(),
        "year" to year.trim().take(20),
        "description" to description.trim().take(1000),
        "highlightMetric" to highlightMetric.trim().take(80),
        "createdBy" to uid,
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PublicFeedbackRecord(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val topic: String = "",
    val message: String = "",
    val status: String = "OPEN", // OPEN, REVIEWED
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "authorUid" to uid,
        "authorName" to authorName.trim(),
        "topic" to topic.trim().take(160),
        "message" to message.trim().take(1000),
        "status" to "OPEN",
        "adminReply" to "",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
