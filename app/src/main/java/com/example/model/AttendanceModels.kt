package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class StudentAttendanceStatus(
    val titleBn: String,
    val titleEn: String,
    val shortLabel: String
) {
    PRESENT("উপস্থিত", "Present", "P"),
    ABSENT("অনুপস্থিত", "Absent", "A"),
    LATE("বিলম্ব", "Late", "L"),
    EXCUSED("অনুমোদিত ছুটি", "Excused", "E");

    fun localizedTitle(isBn: Boolean = com.example.ui.theme.isCurrentLocaleBengali()): String =
        if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): StudentAttendanceStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PRESENT
    }
}

enum class PersonnelAttendanceStatus(
    val titleBn: String,
    val titleEn: String,
    val shortLabel: String
) {
    PRESENT("উপস্থিত", "Present", "P"),
    ABSENT("অনুপস্থিত", "Absent", "A"),
    LATE("বিলম্ব", "Late", "L"),
    LEAVE("ছুটি", "Leave", "LV");

    fun localizedTitle(isBn: Boolean = com.example.ui.theme.isCurrentLocaleBengali()): String =
        if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): PersonnelAttendanceStatus = when (raw?.trim()?.uppercase()) {
            "PRESENT" -> PRESENT
            "ABSENT" -> ABSENT
            "LATE" -> LATE
            "LEAVE", "HALF_DAY", "ON_LEAVE" -> LEAVE
            else -> PRESENT
        }
    }
}

enum class AttendanceEntityType(val titleBn: String, val titleEn: String) {
    STUDENT("শিক্ষার্থী", "Student"),
    TEACHER("শিক্ষক", "Teacher"),
    STAFF("স্টাফ", "Staff");

    fun localizedTitle(isBn: Boolean = com.example.ui.theme.isCurrentLocaleBengali()): String =
        if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): AttendanceEntityType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: STUDENT
    }
}

enum class AttendanceReportPeriod(val titleBn: String, val titleEn: String) {
    DAILY("দৈনিক", "Daily"),
    WEEKLY("সাপ্তাহিক", "Weekly"),
    MONTHLY("মাসিক", "Monthly");

    fun localizedTitle(isBn: Boolean = com.example.ui.theme.isCurrentLocaleBengali()): String =
        if (isBn) titleBn else titleEn
}

object AttendanceDateUtils {
    private fun dateFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }

    private fun monthFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM", Locale.US).apply { isLenient = false }

    private fun timeFormat(): SimpleDateFormat =
        SimpleDateFormat("hh:mm a", Locale.US)

    fun todayDateStr(date: Date = Date()): String = dateFormat().format(date)

    fun currentMonthKey(dateStr: String = todayDateStr()): String =
        if (dateStr.length >= 7) dateStr.substring(0, 7) else monthFormat().format(Date())

    fun currentTimeStr(date: Date = Date()): String = timeFormat().format(date)

    fun shiftDate(baseDateStr: String, deltaDays: Int): String {
        val parsed = runCatching { dateFormat().parse(baseDateStr) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, deltaDays)
        }
        return dateFormat().format(cal.time)
    }

    fun weekRangeForDate(dateStr: String): Pair<String, String> {
        val parsed = runCatching { dateFormat().parse(dateStr) }.getOrNull() ?: Date()
        val endCal = Calendar.getInstance().apply { time = parsed }
        val startCal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, -6)
        }
        return dateFormat().format(startCal.time) to dateFormat().format(endCal.time)
    }

    fun isDateInWeeklyWindow(candidateDate: String, anchorDate: String): Boolean {
        val (start, end) = weekRangeForDate(anchorDate)
        return candidateDate in start..end
    }

    fun monthDisplayBn(monthKey: String): String {
        val parts = monthKey.split("-")
        if (parts.size != 2) return monthKey
        val monthBn = when (parts[1]) {
            "01" -> "জানুয়ারি"
            "02" -> "ফেব্রুয়ারি"
            "03" -> "মার্চ"
            "04" -> "এপ্রিল"
            "05" -> "মে"
            "06" -> "জুন"
            "07" -> "জুলাই"
            "08" -> "আগস্ট"
            "09" -> "সেপ্টেম্বর"
            "10" -> "অক্টোবর"
            "11" -> "নভেম্বর"
            "12" -> "ডিসেম্বর"
            else -> parts[1]
        }
        return "$monthBn ${parts[0]}"
    }

    fun monthDisplayEn(monthKey: String): String {
        val parts = monthKey.split("-")
        if (parts.size != 2) return monthKey
        val monthEn = when (parts[1]) {
            "01" -> "January"
            "02" -> "February"
            "03" -> "March"
            "04" -> "April"
            "05" -> "May"
            "06" -> "June"
            "07" -> "July"
            "08" -> "August"
            "09" -> "September"
            "10" -> "October"
            "11" -> "November"
            "12" -> "December"
            else -> parts[1]
        }
        return "$monthEn ${parts[0]}"
    }

    fun monthDisplay(
        monthKey: String,
        isBn: Boolean = com.example.ui.theme.isCurrentLocaleBengali()
    ): String = if (isBn) monthDisplayBn(monthKey) else monthDisplayEn(monthKey)
}

object AttendanceIdFactory {
    private fun asciiSlug(raw: String, maxLen: Int = 18): String {
        val clean = raw.trim()
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
        return clean.take(maxLen).ifBlank { "u" }
    }

    private fun shortHash(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(12)
    }

    fun studentSessionId(
        schoolCode: String,
        academicYear: String,
        className: String,
        sectionName: String,
        date: String
    ): String {
        val key = "${schoolCode.trim()}|${academicYear.trim()}|${className.trim()}|${sectionName.trim()}|${date.trim()}"
        return "att_sess_${asciiSlug(schoolCode, 12)}_${asciiSlug(academicYear, 8)}_${asciiSlug(date, 12)}_${shortHash(key)}"
            .take(120)
    }

    fun studentAttendanceId(
        schoolCode: String,
        academicYear: String,
        studentId: String,
        date: String
    ): String {
        val key = "${schoolCode.trim()}|${academicYear.trim()}|${studentId.trim()}|${date.trim()}"
        return "stu_att_${asciiSlug(schoolCode, 10)}_${asciiSlug(academicYear, 6)}_${asciiSlug(studentId, 20)}_${asciiSlug(date, 12)}_${shortHash(key)}"
            .take(120)
    }

    fun teacherAttendanceId(
        schoolCode: String,
        academicYear: String,
        teacherId: String,
        date: String
    ): String {
        val key = "${schoolCode.trim()}|${academicYear.trim()}|${teacherId.trim()}|${date.trim()}"
        return "tea_att_${asciiSlug(schoolCode, 10)}_${asciiSlug(academicYear, 6)}_${asciiSlug(teacherId, 20)}_${asciiSlug(date, 12)}_${shortHash(key)}"
            .take(120)
    }

    fun staffAttendanceId(
        schoolCode: String,
        academicYear: String,
        staffId: String,
        date: String
    ): String {
        val key = "${schoolCode.trim()}|${academicYear.trim()}|${staffId.trim()}|${date.trim()}"
        return "stf_att_${asciiSlug(schoolCode, 10)}_${asciiSlug(academicYear, 6)}_${asciiSlug(staffId, 20)}_${asciiSlug(date, 12)}_${shortHash(key)}"
            .take(120)
    }

    fun guardianAbsenceNotificationId(studentId: String, date: String): String {
        val key = "ABS|${studentId.trim()}|${date.trim()}"
        return "abs_${asciiSlug(studentId, 24)}_${asciiSlug(date, 12)}_${shortHash(key)}".take(120)
    }

    fun personnelUpdateNotificationId(
        entityType: AttendanceEntityType,
        personId: String,
        date: String,
        status: String
    ): String {
        val key = "UPD|${entityType.name}|${personId.trim()}|${date.trim()}|${status.trim()}"
        return "att_upd_${asciiSlug(entityType.name, 8)}_${asciiSlug(personId, 20)}_${asciiSlug(date, 12)}_${shortHash(key)}"
            .take(120)
    }
}

@Keep
@IgnoreExtraProperties
data class StudentAttendanceSession(
    @DocumentId val id: String = "",
    val schoolCode: String = "UD-101",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "",
    val date: String = AttendanceDateUtils.todayDateStr(),
    @get:PropertyName("isFinalized") @PropertyName("isFinalized")
    val isFinalized: Boolean = false,
    val totalStudents: Int = 0,
    val presentCount: Int = 0,
    val absentCount: Int = 0,
    val lateCount: Int = 0,
    val excusedCount: Int = 0,
    val createdBy: String = "",
    val createdByName: String = "",
    val modifiedBy: String = "",
    val modifiedByName: String = "",
    val finalizedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toWriteMap(
        actorUid: String,
        actorName: String,
        isCreate: Boolean
    ): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
            "academicYear" to academicYear.trim().ifBlank { "2026" },
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "date" to date.trim(),
            "isFinalized" to isFinalized,
            "totalStudents" to totalStudents.coerceAtLeast(0),
            "presentCount" to presentCount.coerceAtLeast(0),
            "absentCount" to absentCount.coerceAtLeast(0),
            "lateCount" to lateCount.coerceAtLeast(0),
            "excusedCount" to excusedCount.coerceAtLeast(0),
            "modifiedBy" to actorUid,
            "modifiedByName" to actorName.trim(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isFinalized) {
            map["finalizedAt"] = FieldValue.serverTimestamp()
        }
        if (isCreate) {
            map["createdBy"] = actorUid
            map["createdByName"] = actorName.trim()
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class StudentAttendanceRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "UD-101",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "",
    val date: String = AttendanceDateUtils.todayDateStr(),
    val monthKey: String = AttendanceDateUtils.currentMonthKey(),
    val studentId: String = "",
    val studentName: String = "",
    val rollNumber: Int = 1,
    val photoUrl: String? = null,
    val guardianName: String = "",
    val guardianMobile: String = "",
    val status: String = StudentAttendanceStatus.PRESENT.name,
    val remarks: String = "",
    @get:PropertyName("isFinalized") @PropertyName("isFinalized")
    val isFinalized: Boolean = false,
    val createdBy: String = "",
    val createdByName: String = "",
    val createdByRole: String = "",
    val modifiedBy: String = "",
    val modifiedByName: String = "",
    val correctionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @get:Exclude
    val isPendingLocalSync: Boolean = false
) {
    val resolvedStatus: StudentAttendanceStatus
        get() = StudentAttendanceStatus.fromRaw(status)

    fun toWriteMap(
        actorUid: String,
        actorName: String,
        actorRole: String,
        isCreate: Boolean
    ): Map<String, Any> {
        val cleanDate = date.trim().ifBlank { AttendanceDateUtils.todayDateStr() }
        val map = mutableMapOf<String, Any>(
            "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
            "academicYear" to academicYear.trim().ifBlank { "2026" },
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "date" to cleanDate,
            "monthKey" to AttendanceDateUtils.currentMonthKey(cleanDate),
            "studentId" to studentId.trim(),
            "studentName" to studentName.trim(),
            "rollNumber" to rollNumber.coerceIn(1, 500),
            "guardianName" to guardianName.trim(),
            "guardianMobile" to guardianMobile.trim(),
            "status" to resolvedStatus.name,
            "remarks" to remarks.trim().take(250),
            "isFinalized" to isFinalized,
            "modifiedBy" to actorUid,
            "modifiedByName" to actorName.trim(),
            "correctionReason" to correctionReason.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        photoUrl?.trim()?.takeIf { it.isNotBlank() }?.let { map["photoUrl"] = it }
        if (isCreate) {
            map["createdBy"] = actorUid
            map["createdByName"] = actorName.trim()
            map["createdByRole"] = actorRole.trim()
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class TeacherDailyAttendanceRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "UD-101",
    val academicYear: String = "2026",
    val date: String = AttendanceDateUtils.todayDateStr(),
    val monthKey: String = AttendanceDateUtils.currentMonthKey(),
    val teacherId: String = "",
    val teacherUserId: String = "",
    val teacherName: String = "",
    val designation: String = "",
    val status: String = PersonnelAttendanceStatus.PRESENT.name,
    val attendanceTime: String = AttendanceDateUtils.currentTimeStr(),
    val checkOutTime: String = "",
    val remarks: String = "",
    val createdBy: String = "",
    val createdByName: String = "",
    val modifiedBy: String = "",
    val modifiedByName: String = "",
    val correctionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @get:Exclude
    val isPendingLocalSync: Boolean = false
) {
    val resolvedStatus: PersonnelAttendanceStatus
        get() = PersonnelAttendanceStatus.fromRaw(status)

    fun toWriteMap(
        actorUid: String,
        actorName: String,
        isCreate: Boolean
    ): Map<String, Any> {
        val cleanDate = date.trim().ifBlank { AttendanceDateUtils.todayDateStr() }
        val map = mutableMapOf<String, Any>(
            "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
            "academicYear" to academicYear.trim().ifBlank { "2026" },
            "date" to cleanDate,
            "monthKey" to AttendanceDateUtils.currentMonthKey(cleanDate),
            "teacherId" to teacherId.trim(),
            "teacherUserId" to teacherUserId.trim(),
            "teacherName" to teacherName.trim(),
            "designation" to designation.trim(),
            "status" to resolvedStatus.name,
            "attendanceTime" to attendanceTime.trim().ifBlank { AttendanceDateUtils.currentTimeStr() },
            "checkOutTime" to checkOutTime.trim(),
            "remarks" to remarks.trim().take(250),
            "modifiedBy" to actorUid,
            "modifiedByName" to actorName.trim(),
            "correctionReason" to correctionReason.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            map["createdBy"] = actorUid
            map["createdByName"] = actorName.trim()
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class InstitutionalStaffAttendanceRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "UD-101",
    val academicYear: String = "2026",
    val date: String = AttendanceDateUtils.todayDateStr(),
    val monthKey: String = AttendanceDateUtils.currentMonthKey(),
    val staffId: String = "",
    val staffUserId: String = "",
    val staffName: String = "",
    val staffCategory: String = StaffCategory.OFFICE_ASSISTANT.name,
    val designation: String = "",
    val department: String = "",
    val status: String = PersonnelAttendanceStatus.PRESENT.name,
    val attendanceTime: String = AttendanceDateUtils.currentTimeStr(),
    val remarks: String = "",
    val createdBy: String = "",
    val createdByName: String = "",
    val modifiedBy: String = "",
    val modifiedByName: String = "",
    val correctionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val isPendingLocalSync: Boolean = false
) {
    val resolvedStatus: PersonnelAttendanceStatus
        get() = PersonnelAttendanceStatus.fromRaw(status)

    val resolvedCategory: StaffCategory
        get() = StaffCategory.fromRaw(staffCategory)

    fun toWriteMap(
        actorUid: String,
        actorName: String,
        isCreate: Boolean
    ): Map<String, Any> {
        val cleanDate = date.trim().ifBlank { AttendanceDateUtils.todayDateStr() }
        val map = mutableMapOf<String, Any>(
            "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
            "academicYear" to academicYear.trim().ifBlank { "2026" },
            "date" to cleanDate,
            "monthKey" to AttendanceDateUtils.currentMonthKey(cleanDate),
            "staffId" to staffId.trim(),
            "staffUserId" to staffUserId.trim(),
            "staffName" to staffName.trim(),
            "staffCategory" to resolvedCategory.name,
            "designation" to designation.trim(),
            "department" to department.trim(),
            "status" to resolvedStatus.name,
            "attendanceTime" to attendanceTime.trim().ifBlank { AttendanceDateUtils.currentTimeStr() },
            "remarks" to remarks.trim().take(250),
            "modifiedBy" to actorUid,
            "modifiedByName" to actorName.trim(),
            "correctionReason" to correctionReason.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            map["createdBy"] = actorUid
            map["createdByName"] = actorName.trim()
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class AttendanceAuditLog(
    @DocumentId val id: String = "",
    val entityType: String = AttendanceEntityType.STUDENT.name,
    val recordId: String = "",
    val targetPersonId: String = "",
    val targetPersonName: String = "",
    val date: String = "",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "",
    val previousStatus: String = "",
    val newStatus: String = "",
    val reason: String = "",
    val changedByUid: String = "",
    val changedByName: String = "",
    val changedByRole: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedEntityType: AttendanceEntityType
        get() = AttendanceEntityType.fromRaw(entityType)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "entityType" to resolvedEntityType.name,
        "recordId" to recordId.trim(),
        "targetPersonId" to targetPersonId.trim(),
        "targetPersonName" to targetPersonName.trim(),
        "date" to date.trim(),
        "academicYear" to academicYear.trim(),
        "className" to className.trim(),
        "sectionName" to sectionName.trim(),
        "previousStatus" to previousStatus.trim(),
        "newStatus" to newStatus.trim(),
        "reason" to reason.trim().take(300),
        "changedByUid" to changedByUid.trim(),
        "changedByName" to changedByName.trim(),
        "changedByRole" to changedByRole.trim(),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

enum class AttendanceNotificationType(val titleBn: String, val titleEn: String) {
    GUARDIAN_ABSENCE("অনুপস্থিতি বিজ্ঞপ্তি", "Absence Notification"),
    TEACHER_UPDATE("শিক্ষক উপস্থিতি আপডেট", "Teacher Attendance Update"),
    STAFF_UPDATE("স্টাফ উপস্থিতি আপডেট", "Staff Attendance Update");

    fun localizedTitle(isBn: Boolean = com.example.ui.theme.isCurrentLocaleBengali()): String =
        if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): AttendanceNotificationType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: GUARDIAN_ABSENCE
    }
}

@Keep
@IgnoreExtraProperties
data class AttendanceNotificationRecord(
    @DocumentId val id: String = "",
    val dedupeKey: String = "",
    val title: String = "",
    val message: String = "",
    val notificationType: String = AttendanceNotificationType.GUARDIAN_ABSENCE.name,
    val targetRoles: List<String> = listOf("GUARDIAN"),
    val targetStudentId: String = "",
    val targetPersonId: String = "",
    val targetUserId: String = "",
    val guardianMobile: String = "",
    val className: String = "",
    val sectionName: String = "",
    val date: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedType: AttendanceNotificationType
        get() = AttendanceNotificationType.fromRaw(notificationType)

    fun toCreateMap(actorUid: String): Map<String, Any> {
        val safeRoles = targetRoles.map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(8)
            .ifEmpty { listOf("GUARDIAN") }
        return mapOf(
            "dedupeKey" to dedupeKey.trim().take(120),
            "title" to title.trim().take(200),
            "message" to message.trim().take(800),
            "notificationType" to resolvedType.name,
            "targetRoles" to safeRoles,
            "targetStudentId" to targetStudentId.trim().take(60),
            "targetPersonId" to targetPersonId.trim().take(60),
            "targetUserId" to targetUserId.trim().take(128),
            "guardianMobile" to guardianMobile.trim().take(25),
            "className" to className.trim().take(60),
            "sectionName" to sectionName.trim().take(40),
            "date" to date.trim().take(20),
            "createdBy" to actorUid,
            "createdAt" to FieldValue.serverTimestamp()
        )
    }
}

// --- ANALYTICS & REPORT MODELS (STRICTLY COMPUTED FROM REAL RECORDS) ---

data class StudentAttendanceSummary(
    val studentId: String,
    val studentName: String,
    val rollNumber: Int,
    val className: String,
    val sectionName: String,
    val totalDays: Int,
    val presentDays: Int,
    val absentDays: Int,
    val lateDays: Int,
    val excusedDays: Int,
    val attendancePercentage: Double
)

data class ClassAttendanceSummary(
    val className: String,
    val enrolledCount: Int,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
    val excusedCount: Int,
    val recordedTodayCount: Int,
    val attendancePercentage: Double
)

data class PersonnelSummary(
    val totalEnrolled: Int,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
    val leaveCount: Int,
    val recordedCount: Int,
    val attendancePercentage: Double
)

data class MonthlyAttendanceTrendPoint(
    val monthKey: String,
    val labelBn: String,
    val totalRecords: Int,
    val attendedRecords: Int,
    val percentage: Double
)

data class AdminAttendanceOverview(
    val date: String = AttendanceDateUtils.todayDateStr(),
    val totalEnrolledStudents: Int = 0,
    val studentsPresentToday: Int = 0,
    val studentsAbsentToday: Int = 0,
    val studentsLateToday: Int = 0,
    val studentsExcusedToday: Int = 0,
    val teacherSummary: PersonnelSummary = PersonnelSummary(0, 0, 0, 0, 0, 0, 0.0),
    val staffSummary: PersonnelSummary = PersonnelSummary(0, 0, 0, 0, 0, 0, 0.0),
    val classSummaries: List<ClassAttendanceSummary> = emptyList(),
    val monthlyTrends: List<MonthlyAttendanceTrendPoint> = emptyList()
)

object AttendanceAnalyticsCalculator {

    fun studentPercentage(present: Int, late: Int, excused: Int, total: Int): Double {
        if (total <= 0) return 0.0
        val effectivePresent = present + late + excused
        return ((effectivePresent.toDouble() / total.toDouble()) * 100.0)
            .coerceIn(0.0, 100.0)
    }

    fun personnelPercentage(present: Int, late: Int, total: Int): Double {
        if (total <= 0) return 0.0
        val effectivePresent = present + late
        return ((effectivePresent.toDouble() / total.toDouble()) * 100.0)
            .coerceIn(0.0, 100.0)
    }

    fun buildStudentSummaries(
        students: List<StudentRecord>,
        records: List<StudentAttendanceRecord>,
        period: AttendanceReportPeriod,
        anchorDate: String,
        monthKey: String
    ): List<StudentAttendanceSummary> {
        val scopedRecords = filterStudentRecordsByPeriod(records, period, anchorDate, monthKey)
        val byStudent = scopedRecords.groupBy { it.studentId }

        return students.map { student ->
            val recs = byStudent[student.studentId].orEmpty()
            val present = recs.count { it.resolvedStatus == StudentAttendanceStatus.PRESENT }
            val absent = recs.count { it.resolvedStatus == StudentAttendanceStatus.ABSENT }
            val late = recs.count { it.resolvedStatus == StudentAttendanceStatus.LATE }
            val excused = recs.count { it.resolvedStatus == StudentAttendanceStatus.EXCUSED }
            val total = recs.size
            StudentAttendanceSummary(
                studentId = student.studentId,
                studentName = student.fullName,
                rollNumber = student.rollNumber,
                className = student.className,
                sectionName = student.section,
                totalDays = total,
                presentDays = present,
                absentDays = absent,
                lateDays = late,
                excusedDays = excused,
                attendancePercentage = studentPercentage(present, late, excused, total)
            )
        }.sortedBy { it.rollNumber }
    }

    fun filterStudentRecordsByPeriod(
        records: List<StudentAttendanceRecord>,
        period: AttendanceReportPeriod,
        anchorDate: String,
        monthKey: String
    ): List<StudentAttendanceRecord> = when (period) {
        AttendanceReportPeriod.DAILY -> records.filter { it.date == anchorDate }
        AttendanceReportPeriod.WEEKLY -> records.filter { AttendanceDateUtils.isDateInWeeklyWindow(it.date, anchorDate) }
        AttendanceReportPeriod.MONTHLY -> records.filter { it.monthKey == monthKey || it.date.startsWith(monthKey) }
    }

    fun computeAdminOverview(
        date: String,
        academicYear: String,
        enrolledStudents: List<StudentRecord>,
        enrolledTeachers: List<TeacherRecord>,
        enrolledStaff: List<StaffRecord>,
        studentRecords: List<StudentAttendanceRecord>,
        teacherRecords: List<TeacherDailyAttendanceRecord>,
        staffRecords: List<InstitutionalStaffAttendanceRecord>
    ): AdminAttendanceOverview {
        val activeStudents = enrolledStudents.filter {
            it.isActive && (academicYear.isBlank() || it.academicYear == academicYear)
        }
        val activeTeachers = enrolledTeachers.filter { it.isActive }
        val activeStaff = enrolledStaff.filter { it.isActive }

        val yearStudentRecords = studentRecords.filter {
            academicYear.isBlank() || it.academicYear == academicYear
        }
        val todayStudentRecords = yearStudentRecords.filter { it.date == date }
        val stuPresent = todayStudentRecords.count { it.resolvedStatus == StudentAttendanceStatus.PRESENT }
        val stuAbsent = todayStudentRecords.count { it.resolvedStatus == StudentAttendanceStatus.ABSENT }
        val stuLate = todayStudentRecords.count { it.resolvedStatus == StudentAttendanceStatus.LATE }
        val stuExcused = todayStudentRecords.count { it.resolvedStatus == StudentAttendanceStatus.EXCUSED }

        val todayTeacherRecords = teacherRecords.filter {
            it.date == date && (academicYear.isBlank() || it.academicYear == academicYear)
        }
        val teaPresent = todayTeacherRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.PRESENT }
        val teaAbsent = todayTeacherRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.ABSENT }
        val teaLate = todayTeacherRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.LATE }
        val teaLeave = todayTeacherRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.LEAVE }
        val teacherSummary = PersonnelSummary(
            totalEnrolled = activeTeachers.size,
            presentCount = teaPresent,
            absentCount = teaAbsent,
            lateCount = teaLate,
            leaveCount = teaLeave,
            recordedCount = todayTeacherRecords.size,
            attendancePercentage = personnelPercentage(teaPresent, teaLate, todayTeacherRecords.size)
        )

        val todayStaffRecords = staffRecords.filter {
            it.date == date && (academicYear.isBlank() || it.academicYear == academicYear)
        }
        val stfPresent = todayStaffRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.PRESENT }
        val stfAbsent = todayStaffRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.ABSENT }
        val stfLate = todayStaffRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.LATE }
        val stfLeave = todayStaffRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.LEAVE }
        val staffSummary = PersonnelSummary(
            totalEnrolled = activeStaff.size,
            presentCount = stfPresent,
            absentCount = stfAbsent,
            lateCount = stfLate,
            leaveCount = stfLeave,
            recordedCount = todayStaffRecords.size,
            attendancePercentage = personnelPercentage(stfPresent, stfLate, todayStaffRecords.size)
        )

        val allClassNames = (activeStudents.map { it.className } + todayStudentRecords.map { it.className })
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

        val classSummaries = allClassNames.map { cls ->
            val clsStudents = activeStudents.filter { it.className == cls }
            val clsToday = todayStudentRecords.filter { it.className == cls }
            val p = clsToday.count { it.resolvedStatus == StudentAttendanceStatus.PRESENT }
            val a = clsToday.count { it.resolvedStatus == StudentAttendanceStatus.ABSENT }
            val l = clsToday.count { it.resolvedStatus == StudentAttendanceStatus.LATE }
            val e = clsToday.count { it.resolvedStatus == StudentAttendanceStatus.EXCUSED }
            ClassAttendanceSummary(
                className = cls,
                enrolledCount = clsStudents.size,
                presentCount = p,
                absentCount = a,
                lateCount = l,
                excusedCount = e,
                recordedTodayCount = clsToday.size,
                attendancePercentage = studentPercentage(p, l, e, clsToday.size)
            )
        }

        val monthlyTrends = yearStudentRecords
            .groupBy { it.monthKey.ifBlank { AttendanceDateUtils.currentMonthKey(it.date) } }
            .toSortedMap()
            .map { (mKey, recs) ->
                val attended = recs.count {
                    it.resolvedStatus == StudentAttendanceStatus.PRESENT ||
                        it.resolvedStatus == StudentAttendanceStatus.LATE ||
                        it.resolvedStatus == StudentAttendanceStatus.EXCUSED
                }
                MonthlyAttendanceTrendPoint(
                    monthKey = mKey,
                    labelBn = AttendanceDateUtils.monthDisplayBn(mKey),
                    totalRecords = recs.size,
                    attendedRecords = attended,
                    percentage = if (recs.isEmpty()) 0.0 else (attended.toDouble() / recs.size.toDouble()) * 100.0
                )
            }
            .takeLast(6)

        return AdminAttendanceOverview(
            date = date,
            totalEnrolledStudents = activeStudents.size,
            studentsPresentToday = stuPresent,
            studentsAbsentToday = stuAbsent,
            studentsLateToday = stuLate,
            studentsExcusedToday = stuExcused,
            teacherSummary = teacherSummary,
            staffSummary = staffSummary,
            classSummaries = classSummaries,
            monthlyTrends = monthlyTrends
        )
    }
}
