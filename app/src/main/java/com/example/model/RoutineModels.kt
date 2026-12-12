package com.example.model

import androidx.annotation.Keep
import com.example.ui.theme.isCurrentLocaleBengali
import com.example.ui.theme.localizeClassStatic
import com.example.ui.theme.localizeSectionStatic
import com.example.ui.theme.toLatinDigitsIfNeeded
import com.example.ui.theme.trStatic
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class RoutineStatus(val titleBn: String, val titleEn: String) {
    DRAFT("খসড়া", "Draft"),
    PUBLISHED("প্রকাশিত", "Published");

    fun localizedTitle(isBn: Boolean = isCurrentLocaleBengali()): String =
        if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): RoutineStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PUBLISHED
    }
}

enum class CalendarEventCategory(val titleBn: String, val titleEn: String) {
    ACADEMIC_YEAR("শিক্ষাবর্ষ শুরু ও শেষ", "Academic Year"),
    EXAM("পরীক্ষার সময়সূচি", "Examination"),
    HOLIDAY("সরকারি ও বিদ্যালয় ছুটি", "Holiday"),
    CULTURAL_SPORTS("সাংস্কৃতিক ও ক্রীড়া", "Cultural & Sports"),
    PTM("অভিভাবক-শিক্ষক সভা", "Parent-Teacher Meeting"),
    ADMISSION("ভর্তি ও রেজিস্ট্রেশন", "Admission & Registration"),
    OTHER("অন্যান্য ইভেন্ট", "Other Event");

    fun localizedTitle(isBn: Boolean = isCurrentLocaleBengali()): String =
        if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): CalendarEventCategory = when (raw?.trim()?.uppercase()) {
            "ACADEMIC_YEAR" -> ACADEMIC_YEAR
            "EXAM" -> EXAM
            "HOLIDAY" -> HOLIDAY
            "CULTURAL_SPORTS", "EVENT" -> CULTURAL_SPORTS
            "PTM", "MEETING" -> PTM
            "ADMISSION" -> ADMISSION
            else -> OTHER
        }
    }
}

enum class RoutineNotificationType(val titleBn: String, val titleEn: String) {
    ROUTINE_UPDATE("রুটিন হালনাগাদ", "Routine Update"),
    CALENDAR_EVENT("ক্যালেন্ডার বিজ্ঞপ্তি", "Calendar Notice");

    fun localizedTitle(isBn: Boolean = isCurrentLocaleBengali()): String =
        if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): RoutineNotificationType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: CALENDAR_EVENT
    }
}

object UdbhashRoutineScheduleConstants {
    val WEEKDAYS_BN: List<String> = listOf(
        "রবিবার",
        "সোমবার",
        "মঙ্গলবার",
        "বুধবার",
        "বৃহস্পতিবার",
        "শনিবার"
    )

    val PERIOD_SUGGESTIONS_BN: List<String> = listOf(
        "১ম পিরিয়ড",
        "২য় পিরিয়ড",
        "৩য় পিরিয়ড",
        "টিফিন বিরতি",
        "৪র্থ পিরিয়ড",
        "৫ম পিরিয়ড",
        "৬ষ্ঠ পিরিয়ড"
    )

    fun currentWeekdayBn(calendar: Calendar = Calendar.getInstance()): String =
        when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "রবিবার"
            Calendar.MONDAY -> "সোমবার"
            Calendar.TUESDAY -> "মঙ্গলবার"
            Calendar.WEDNESDAY -> "বুধবার"
            Calendar.THURSDAY -> "বৃহস্পতিবার"
            Calendar.SATURDAY -> "শনিবার"
            else -> "রবিবার"
        }

    fun isWeeklyOffDay(calendar: Calendar = Calendar.getInstance()): Boolean =
        calendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    fun weekdayOrder(weekday: String): Int {
        val idx = WEEKDAYS_BN.indexOf(weekday.trim())
        return if (idx >= 0) idx else 99
    }

    fun localizeWeekday(raw: String, isBn: Boolean = isCurrentLocaleBengali()): String {
        val trimmed = raw.trim()
        if (isBn) {
            return when (trimmed.uppercase(Locale.US)) {
                "ALL" -> "সকল বার"
                "SUNDAY" -> "রবিবার"
                "MONDAY" -> "সোমবার"
                "TUESDAY" -> "মঙ্গলবার"
                "WEDNESDAY" -> "বুধবার"
                "THURSDAY" -> "বৃহস্পতিবার"
                "FRIDAY" -> "শুক্রবার"
                "SATURDAY" -> "শনিবার"
                else -> trimmed
            }
        }
        return when (trimmed) {
            "ALL", "সকল বার" -> "All Days"
            "রবিবার" -> "Sunday"
            "সোমবার" -> "Monday"
            "মঙ্গলবার" -> "Tuesday"
            "বুধবার" -> "Wednesday"
            "বৃহস্পতিবার" -> "Thursday"
            "শুক্রবার" -> "Friday"
            "শনিবার" -> "Saturday"
            else -> trimmed.toLatinDigitsIfNeeded()
        }
    }

    fun localizePeriod(raw: String, isBn: Boolean = isCurrentLocaleBengali()): String {
        val trimmed = raw.trim()
        if (isBn) return trimmed
        return when (trimmed) {
            "১ম পিরিয়ড", "১ম পিরিয়ড" -> "1st Period"
            "২য় পিরিয়ড", "২য় পিরিয়ড", "২য় পিরিয়ড", "২য় পিরিয়ড" -> "2nd Period"
            "৩য় পিরিয়ড", "৩য় পিরিয়ড", "৩য় পিরিয়ড", "৩য় পিরিয়ড" -> "3rd Period"
            "টিফিন বিরতি", "টিফিন বিরতি (Break)" -> "Tiffin Break"
            "৪র্থ পিরিয়ড", "৪র্থ পিরিয়ড" -> "4th Period"
            "৫ম পিরিয়ড", "৫ম পিরিয়ড" -> "5th Period"
            "৬ষ্ঠ পিরিয়ড", "৬ষ্ঠ পিরিয়ড" -> "6th Period"
            "৭ম পিরিয়ড", "৭ম পিরিয়ড" -> "7th Period"
            "৮ম পিরিয়ড", "৮ম পিরিয়ড" -> "8th Period"
            else -> trimmed
                .replace("পিরিয়ড", "Period")
                .replace("পিরিয়ড", "Period")
                .replace("বিরতি", "Break")
                .toLatinDigitsIfNeeded()
        }
    }

    fun localizeBreakSubject(raw: String, isBn: Boolean = isCurrentLocaleBengali()): String {
        val trimmed = raw.trim()
        return when (trimmed) {
            "টিফিন বিরতি", "টিফিন বিরতি (Break)", "Tiffin Break" ->
                if (isBn) "টিফিন বিরতি" else "Tiffin Break"
            "বিরতি", "Break" ->
                if (isBn) "বিরতি" else "Break"
            else -> if (isBn) trimmed else trimmed.toLatinDigitsIfNeeded()
        }
    }

    /**
     * Parses time labels like "09:00 AM", "1:30 PM", or "13:45" into minutes since midnight.
     */
    fun parseTimeToMinutes(rawTime: String): Int? {
        val trimmed = rawTime.trim().uppercase(Locale.US)
        if (trimmed.isBlank()) return null
        val isAm = trimmed.endsWith("AM")
        val isPm = trimmed.endsWith("PM")
        val clean = trimmed.removeSuffix("AM").removeSuffix("PM").trim()
        val parts = clean.split(":")
        if (parts.size != 2) return null
        val hourRaw = parts[0].trim().toIntOrNull() ?: return null
        val minuteRaw = parts[1].trim().toIntOrNull() ?: return null
        if (minuteRaw !in 0..59) return null

        val hour24 = when {
            isAm -> {
                if (hourRaw !in 1..12) return null
                if (hourRaw == 12) 0 else hourRaw
            }
            isPm -> {
                if (hourRaw !in 1..12) return null
                if (hourRaw == 12) 12 else hourRaw + 12
            }
            else -> {
                if (hourRaw !in 0..23) return null
                hourRaw
            }
        }
        return hour24 * 60 + minuteRaw
    }

    fun parseEventDateEpochMillis(rawDate: String): Long? {
        val trimmed = rawDate.trim()
        if (trimmed.isBlank()) return null
        val formats = listOf("dd-MM-yyyy", "yyyy-MM-dd", "dd/MM/yyyy")
        for (pattern in formats) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
                val parsed = parser.parse(trimmed)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return null
    }

    fun sanitizeFirestoreId(raw: String, maxLen: Int = 120): String {
        val cleaned = raw.trim()
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
        val nonEmpty = cleaned.ifBlank { "id_${Math.abs(raw.hashCode())}" }
        return nonEmpty.take(maxLen)
    }
}

@Keep
@IgnoreExtraProperties
data class RoutineSlotRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "UD-101",
    val academicYear: String = "2026",
    val className: String = "শ্রেণি ১০",
    val sectionName: String = "শাখা ক",
    val weekday: String = "রবিবার",
    val periodOrder: Int = 1,
    val periodName: String = "১ম পিরিয়ড",
    val subjectName: String = "পদার্থবিজ্ঞান",
    val teacherId: String = "",
    val teacherName: String = "",
    val startTime: String = "09:00 AM",
    val endTime: String = "09:45 AM",
    val roomNumber: String = "",
    @get:PropertyName("isBreakPeriod") @PropertyName("isBreakPeriod")
    val isBreakPeriod: Boolean = false,
    val status: String = RoutineStatus.PUBLISHED.name,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedStatus: RoutineStatus
        get() = RoutineStatus.fromRaw(status)

    val startMinutes: Int
        get() = UdbhashRoutineScheduleConstants.parseTimeToMinutes(startTime) ?: (periodOrder * 60)

    val endMinutes: Int
        get() = UdbhashRoutineScheduleConstants.parseTimeToMinutes(endTime) ?: (startMinutes + 45)

    fun toCreateMap(updatedByUid: String): Map<String, Any> = mapOf(
        "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
        "academicYear" to academicYear.trim().ifBlank { "2026" },
        "className" to className.trim(),
        "sectionName" to sectionName.trim(),
        "weekday" to weekday.trim(),
        "periodOrder" to periodOrder.coerceIn(1, 20),
        "periodName" to periodName.trim(),
        "subjectName" to if (isBreakPeriod && subjectName.isBlank()) "টিফিন বিরতি" else subjectName.trim(),
        "teacherId" to teacherId.trim(),
        "teacherName" to if (isBreakPeriod) "" else teacherName.trim(),
        "startTime" to startTime.trim(),
        "endTime" to endTime.trim(),
        "roomNumber" to roomNumber.trim(),
        "isBreakPeriod" to isBreakPeriod,
        "status" to resolvedStatus.name,
        "updatedBy" to updatedByUid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(updatedByUid: String): Map<String, Any> = mapOf(
        "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
        "academicYear" to academicYear.trim().ifBlank { "2026" },
        "className" to className.trim(),
        "sectionName" to sectionName.trim(),
        "weekday" to weekday.trim(),
        "periodOrder" to periodOrder.coerceIn(1, 20),
        "periodName" to periodName.trim(),
        "subjectName" to if (isBreakPeriod && subjectName.isBlank()) "টিফিন বিরতি" else subjectName.trim(),
        "teacherId" to teacherId.trim(),
        "teacherName" to if (isBreakPeriod) "" else teacherName.trim(),
        "startTime" to startTime.trim(),
        "endTime" to endTime.trim(),
        "roomNumber" to roomNumber.trim(),
        "isBreakPeriod" to isBreakPeriod,
        "status" to resolvedStatus.name,
        "updatedBy" to updatedByUid,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CalendarEventRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "UD-101",
    val academicYear: String = "2026",
    val title: String = "",
    val eventDate: String = "",
    val endDate: String = "",
    val category: String = CalendarEventCategory.HOLIDAY.name,
    @get:PropertyName("isImportant") @PropertyName("isImportant")
    val isImportant: Boolean = false,
    val description: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedCategory: CalendarEventCategory
        get() = CalendarEventCategory.fromRaw(category)

    val eventDateMillis: Long?
        get() = UdbhashRoutineScheduleConstants.parseEventDateEpochMillis(eventDate)

    fun toCreateMap(createdByUid: String): Map<String, Any> = mapOf(
        "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
        "academicYear" to academicYear.trim().ifBlank { "2026" },
        "title" to title.trim(),
        "eventDate" to eventDate.trim(),
        "endDate" to endDate.trim(),
        "category" to resolvedCategory.name,
        "isImportant" to isImportant,
        "description" to description.trim(),
        "createdBy" to createdByUid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
        "academicYear" to academicYear.trim().ifBlank { "2026" },
        "title" to title.trim(),
        "eventDate" to eventDate.trim(),
        "endDate" to endDate.trim(),
        "category" to resolvedCategory.name,
        "isImportant" to isImportant,
        "description" to description.trim(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class RoutineCalendarNotification(
    @DocumentId val id: String = "",
    val dedupeKey: String = "",
    val title: String = "",
    val message: String = "",
    val notificationType: String = RoutineNotificationType.ROUTINE_UPDATE.name,
    val targetRoles: List<String> = listOf("TEACHER", "STUDENT", "GUARDIAN"),
    val targetClassName: String = "",
    val targetSectionName: String = "",
    val relatedEventDate: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedType: RoutineNotificationType
        get() = RoutineNotificationType.fromRaw(notificationType)

    fun toCreateMap(createdByUid: String): Map<String, Any> {
        val safeRoles = targetRoles.map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(10)
            .ifEmpty { listOf("STUDENT") }
        return mapOf(
            "dedupeKey" to dedupeKey.trim().take(140),
            "title" to title.trim().take(200),
            "message" to message.trim().take(1000),
            "notificationType" to resolvedType.name,
            "targetRoles" to safeRoles,
            "targetClassName" to targetClassName.trim().take(60),
            "targetSectionName" to targetSectionName.trim().take(40),
            "relatedEventDate" to relatedEventDate.trim().take(30),
            "createdBy" to createdByUid,
            "createdAt" to FieldValue.serverTimestamp()
        )
    }
}

data class RoutineConflictResult(
    val hasConflict: Boolean = false,
    val teacherConflictMessage: String? = null,
    val roomConflictMessage: String? = null,
    val classSectionConflictMessage: String? = null,
    val timeValidationError: String? = null
) {
    val allMessages: List<String>
        get() = listOfNotNull(
            timeValidationError,
            classSectionConflictMessage,
            teacherConflictMessage,
            roomConflictMessage
        )
}

object RoutineConflictDetector {
    fun detectConflicts(
        candidate: RoutineSlotRecord,
        existingSlots: List<RoutineSlotRecord>
    ): RoutineConflictResult {
        val candStart = UdbhashRoutineScheduleConstants.parseTimeToMinutes(candidate.startTime)
        val candEnd = UdbhashRoutineScheduleConstants.parseTimeToMinutes(candidate.endTime)

        if (candStart == null || candEnd == null) {
            return RoutineConflictResult(
                hasConflict = true,
                timeValidationError = trStatic(
                    "শুরু এবং শেষের সঠিক সময় উল্লেখ করুন (যেমন: 09:00 AM - 09:45 AM)।",
                    "Please enter valid start and end times (e.g., 09:00 AM - 09:45 AM)."
                )
            )
        }
        if (candEnd <= candStart) {
            return RoutineConflictResult(
                hasConflict = true,
                timeValidationError = trStatic(
                    "ক্লাস শেষের সময় অবশ্যই শুরুর সময়ের পরবর্তী হতে হবে।",
                    "Class end time must be after the start time."
                )
            )
        }

        val sameDaySlots = existingSlots.filter { other ->
            (candidate.id.isBlank() || other.id != candidate.id) &&
                other.academicYear.equals(candidate.academicYear, ignoreCase = true) &&
                other.weekday.equals(candidate.weekday, ignoreCase = true)
        }

        var classSectionMsg: String? = null
        var teacherMsg: String? = null
        var roomMsg: String? = null

        for (other in sameDaySlots) {
            val overlaps = slotsOverlap(candidate, candStart, candEnd, other)
            if (!overlaps) continue

            val sameClassSection = other.className.equals(candidate.className, ignoreCase = true) &&
                other.sectionName.equals(candidate.sectionName, ignoreCase = true)

            val otherClassDisplay = localizeClassStatic(other.className)
            val otherSectionDisplay = localizeSectionStatic(other.sectionName)
            val otherDayDisplay = UdbhashRoutineScheduleConstants.localizeWeekday(other.weekday)

            if (sameClassSection && classSectionMsg == null) {
                classSectionMsg = trStatic(
                    "শ্রেণি/শাখা সংঘাত: ${other.className} (${other.sectionName})-এ ${other.weekday} ${other.startTime}–${other.endTime} সময়ে '${other.subjectName}' নির্ধারিত আছে।",
                    "Class/Section conflict: '$otherClassDisplay ($otherSectionDisplay)' already has '${other.subjectName}' on $otherDayDisplay at ${other.startTime}–${other.endTime}."
                )
            }

            if (!candidate.isBreakPeriod && !other.isBreakPeriod) {
                val sameTeacher = (candidate.teacherId.isNotBlank() &&
                    other.teacherId.isNotBlank() &&
                    candidate.teacherId.equals(other.teacherId, ignoreCase = true)) ||
                    (candidate.teacherName.isNotBlank() &&
                        other.teacherName.equals(candidate.teacherName, ignoreCase = true))

                if (sameTeacher && teacherMsg == null) {
                    teacherMsg = trStatic(
                        "শিক্ষক সময়-সংঘাত: ${candidate.teacherName} একই সময়ে (${other.weekday}, ${other.startTime}–${other.endTime}) ${other.className} (${other.sectionName})-এ ক্লাস নিচ্ছেন।",
                        "Teacher schedule conflict: ${candidate.teacherName} is already assigned to $otherClassDisplay ($otherSectionDisplay) on $otherDayDisplay at ${other.startTime}–${other.endTime}."
                    )
                }

                val sameRoom = candidate.roomNumber.isNotBlank() &&
                    other.roomNumber.isNotBlank() &&
                    candidate.roomNumber.equals(other.roomNumber, ignoreCase = true) &&
                    !sameClassSection

                if (sameRoom && roomMsg == null) {
                    roomMsg = trStatic(
                        "কক্ষ সংঘাত: ${candidate.roomNumber} একই সময়ে (${other.weekday}, ${other.startTime}–${other.endTime}) ${other.className} (${other.sectionName})-এর জন্য বরাদ্দ আছে।",
                        "Room conflict: ${candidate.roomNumber} is already booked for $otherClassDisplay ($otherSectionDisplay) on $otherDayDisplay at ${other.startTime}–${other.endTime}."
                    )
                }
            }
        }

        return RoutineConflictResult(
            hasConflict = classSectionMsg != null || teacherMsg != null || roomMsg != null,
            teacherConflictMessage = teacherMsg,
            roomConflictMessage = roomMsg,
            classSectionConflictMessage = classSectionMsg
        )
    }

    private fun slotsOverlap(
        candidate: RoutineSlotRecord,
        candStart: Int,
        candEnd: Int,
        other: RoutineSlotRecord
    ): Boolean {
        val otherStart = UdbhashRoutineScheduleConstants.parseTimeToMinutes(other.startTime)
        val otherEnd = UdbhashRoutineScheduleConstants.parseTimeToMinutes(other.endTime)
        return if (otherStart != null && otherEnd != null && otherEnd > otherStart) {
            candStart < otherEnd && otherStart < candEnd
        } else {
            other.periodName.equals(candidate.periodName, ignoreCase = true)
        }
    }
}
