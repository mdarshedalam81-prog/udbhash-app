package com.example.ui.exam

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ExamRepository
import com.example.model.AcademicYearRecord
import com.example.model.AdminExamOverview
import com.example.model.ClassExamPerformance
import com.example.model.ClassRecord
import com.example.model.ExamAuditLog
import com.example.model.ExamIdFactory
import com.example.model.ExamLifecycleStatus
import com.example.model.ExamNotificationRecord
import com.example.model.ExamResultCalculator
import com.example.model.ExamSubjectSchedule
import com.example.model.ExaminationRecord
import com.example.model.GradingPolicyRecord
import com.example.model.MarksSubmissionStatus
import com.example.model.ResultApprovalStatus
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.StudentExamMarkRecord
import com.example.model.StudentExamResultRecord
import com.example.model.StudentRecord
import com.example.model.SubjectRecord
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.ui.theme.trStatic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MarkDraftInput(
    val written: String = "",
    val mcq: String = "",
    val practical: String = "",
    val other: String = "",
    val remarks: String = ""
)

data class ExamUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val userRole: UserRole = UserRole.EDUCATION_ENTHUSIAST,
    val profile: SchoolUserProfile = SchoolUserProfile(),
    val academicYears: List<AcademicYearRecord> = emptyList(),
    val classes: List<ClassRecord> = emptyList(),
    val sections: List<SectionRecord> = emptyList(),
    val subjects: List<SubjectRecord> = emptyList(),
    val students: List<StudentRecord> = emptyList(),
    val teachers: List<TeacherRecord> = emptyList(),
    val gradingPolicies: List<GradingPolicyRecord> = emptyList(),
    val examinations: List<ExaminationRecord> = emptyList(),
    val schedules: List<ExamSubjectSchedule> = emptyList(),
    val studentMarks: List<StudentExamMarkRecord> = emptyList(),
    val studentResults: List<StudentExamResultRecord> = emptyList(),
    val auditLogs: List<ExamAuditLog> = emptyList(),
    val examNotifications: List<ExamNotificationRecord> = emptyList(),
    val selectedAcademicYear: String = "2026",
    val selectedClassName: String = "",
    val selectedSectionName: String = "সকল শাখা",
    val selectedExamId: String = "",
    val selectedScheduleId: String = "",
    val selectedGuardianChildId: String = "",
    val markDrafts: Map<String, MarkDraftInput> = emptyMap(),
    val assignedTeacherClasses: List<String> = emptyList(),
    val teacherRecordId: String = "",
    val feedbackMessage: String? = null,
    val errorMessage: String? = null,
    val lastExportedPdf: MarksheetPdfExportResult? = null
) {
    val defaultPolicy: GradingPolicyRecord
        get() = gradingPolicies.firstOrNull { it.isDefault }
            ?: gradingPolicies.firstOrNull()
            ?: GradingPolicyRecord.nctbFivePointTemplate()

    val selectedExam: ExaminationRecord?
        get() = visibleExams.firstOrNull { it.id == selectedExamId }
            ?: visibleExams.firstOrNull()

    fun resolvePolicyForExam(exam: ExaminationRecord?): GradingPolicyRecord {
        val pid = exam?.gradingPolicyId.orEmpty()
        return gradingPolicies.firstOrNull { it.id == pid } ?: defaultPolicy
    }

    val canApproveAndPublish: Boolean
        get() = userRole == UserRole.ADMIN || userRole == UserRole.HEAD_TEACHER

    val canEnterSubjectMarks: Boolean
        get() = canApproveAndPublish || userRole == UserRole.SUBJECT_TEACHER

    val visibleExams: List<ExaminationRecord>
        get() {
            val base = when (userRole) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> examinations
                UserRole.CLASS_TEACHER -> {
                    val myClasses = assignedTeacherClasses.map { it.trim() }.toSet()
                    examinations.filter { exam ->
                        myClasses.isEmpty() || exam.className.trim() in myClasses
                    }
                }
                UserRole.SUBJECT_TEACHER -> {
                    val myClasses = assignedTeacherClasses.map { it.trim() }.toSet()
                    val mySchedules = schedules.filter { sch -> isTeacherAuthorizedForSchedule(sch) }.map { it.examId }.toSet()
                    examinations.filter { exam ->
                        exam.id in mySchedules ||
                            exam.className.trim() in myClasses ||
                            (myClasses.isEmpty() && mySchedules.isEmpty() && profile.resolvedAssignedSubjects.isEmpty())
                    }
                }
                UserRole.GUARDIAN -> {
                    examinations.filter { it.routinePublished || it.resultsPublished }
                }
                UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST -> emptyList()
            }
            return base.filter { exam ->
                (selectedAcademicYear.isBlank() || exam.academicYear == selectedAcademicYear) &&
                    (selectedClassName.isBlank() || exam.className == selectedClassName)
            }
        }

    fun isTeacherAuthorizedForSchedule(schedule: ExamSubjectSchedule): Boolean {
        if (userRole == UserRole.ADMIN || userRole == UserRole.HEAD_TEACHER) return true
        if (userRole != UserRole.SUBJECT_TEACHER) return false

        val myClasses = assignedTeacherClasses.map { it.trim().lowercase() }.toSet()
        val mySubjects = (profile.resolvedAssignedSubjects + teachers.filter {
            it.teacherId == teacherRecordId || it.fullName.equals(profile.fullName, ignoreCase = true)
        }.flatMap { it.subjectSpecialization.split(",", ";", "|") })
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .toSet()

        val idMatch = teacherRecordId.isNotBlank() && schedule.assignedTeacherId.equals(teacherRecordId, ignoreCase = true)
        val nameMatch = schedule.assignedTeacherName.isNotBlank() &&
            schedule.assignedTeacherName.equals(profile.fullName, ignoreCase = true)
        val classMatch = schedule.className.trim().lowercase() in myClasses
        val subjectMatch = schedule.subjectCode.trim().lowercase() in mySubjects ||
            schedule.subjectNameBn.trim().lowercase() in mySubjects ||
            schedule.subjectNameEn.trim().lowercase() in mySubjects

        return idMatch || nameMatch || (classMatch && (mySubjects.isEmpty() || subjectMatch))
    }

    val selectedExamSchedules: List<ExamSubjectSchedule>
        get() {
            val exam = selectedExam ?: return emptyList()
            val allForExam = schedules.filter { it.examId == exam.id }
            return when (userRole) {
                UserRole.SUBJECT_TEACHER -> allForExam.filter { isTeacherAuthorizedForSchedule(it) }
                UserRole.GUARDIAN -> allForExam.filter { it.routinePublished }
                UserRole.CLASS_TEACHER, UserRole.ADMIN, UserRole.HEAD_TEACHER -> allForExam
                else -> emptyList()
            }
        }

    val selectedSchedule: ExamSubjectSchedule?
        get() = selectedExamSchedules.firstOrNull { it.id == selectedScheduleId }
            ?: selectedExamSchedules.firstOrNull()

    val enrolledRosterForSelectedExam: List<StudentRecord>
        get() {
            val exam = selectedExam ?: return emptyList()
            return students.filter { stu ->
                stu.isActive &&
                    stu.className == exam.className &&
                    (exam.academicYear.isBlank() || stu.academicYear == exam.academicYear) &&
                    (exam.sectionName == "সকল শাখা" || exam.sectionName.isBlank() || stu.section == exam.sectionName)
            }.sortedBy { it.rollNumber }
        }

    val marksForSelectedSchedule: List<StudentExamMarkRecord>
        get() {
            val exam = selectedExam ?: return emptyList()
            val sch = selectedSchedule ?: return emptyList()
            return studentMarks.filter { it.examId == exam.id && it.subjectCode.equals(sch.subjectCode, ignoreCase = true) }
        }

    val guardianLinkedChildren: List<StudentRecord>
        get() {
            if (userRole != UserRole.GUARDIAN) return emptyList()
            val mobile = profile.mobileNumber.trim()
            if (mobile.isEmpty()) return emptyList()
            return students.filter { it.guardianMobile.trim() == mobile }.sortedBy { it.rollNumber }
        }

    val activeChildStudentId: String
        get() = when (userRole) {
            UserRole.GUARDIAN -> selectedGuardianChildId.ifBlank {
                guardianLinkedChildren.firstOrNull()?.studentId
                    ?: studentResults.firstOrNull()?.studentId.orEmpty()
            }
            else -> ""
        }

    val visibleResultsForRole: List<StudentExamResultRecord>
        get() {
            return when (userRole) {
                UserRole.GUARDIAN -> {
                    val mobile = profile.mobileNumber.trim()
                    val childId = activeChildStudentId
                    studentResults.filter {
                        it.resolvedApprovalStatus == ResultApprovalStatus.PUBLISHED &&
                            mobile.isNotEmpty() &&
                            it.guardianMobile.trim() == mobile &&
                            (childId.isBlank() || it.studentId == childId)
                    }
                }
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> {
                    val examId = selectedExam?.id.orEmpty()
                    studentResults.filter { examId.isBlank() || it.examId == examId }
                }
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> {
                    val examId = selectedExam?.id.orEmpty()
                    studentResults.filter { examId.isBlank() || it.examId == examId }
                }
                UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST -> emptyList()
            }
        }

    val adminOverview: AdminExamOverview
        get() {
            if (examinations.isEmpty()) return AdminExamOverview()
            val pendingSub = schedules.count { it.resolvedMarksStatus == MarksSubmissionStatus.DRAFT }
            val pendingApp = examinations.count {
                it.resolvedStatus == ExamLifecycleStatus.MARKS_ENTRY ||
                    it.resolvedStatus == ExamLifecycleStatus.UNDER_REVIEW
            }
            return AdminExamOverview(
                totalExams = examinations.size,
                publishedRoutines = examinations.count { it.routinePublished },
                pendingSubmissions = pendingSub,
                pendingApprovals = pendingApp,
                publishedExams = examinations.count { it.resultsPublished || it.resolvedStatus == ExamLifecycleStatus.PUBLISHED }
            )
        }

    val selectedClassPerformance: ClassExamPerformance?
        get() {
            val exam = selectedExam ?: return null
            return ExamResultCalculator.computeClassPerformance(exam, studentResults)
        }
}

class ExamViewModel(
    private val repository: ExamRepository,
    private val userRole: UserRole,
    private val profile: SchoolUserProfile,
    private val pdfExporter: ExamMarksheetPdfExporter = AndroidExamMarksheetPdfExporter()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ExamUiState(
            userRole = userRole,
            profile = profile,
            assignedTeacherClasses = profile.resolvedAssignedClasses,
            teacherRecordId = profile.studentOrStaffId.orEmpty()
        )
    )
    val uiState: StateFlow<ExamUiState> = _uiState.asStateFlow()

    init {
        observeAllData()
    }

    private fun observeAllData() {
        val isInternalAcademic = userRole == UserRole.ADMIN ||
            userRole == UserRole.HEAD_TEACHER ||
            userRole == UserRole.CLASS_TEACHER ||
            userRole == UserRole.SUBJECT_TEACHER
        val canReadAcademicCatalog = isInternalAcademic || userRole == UserRole.GUARDIAN
        val studentsFlow = when (userRole) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER ->
                repository.getStudentsFlow()
            UserRole.GUARDIAN ->
                repository.getStudentsForGuardianFlow(profile.mobileNumber)
            UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST ->
                flowOf(emptyList())
        }
        val teachersFlow = if (isInternalAcademic) repository.getTeachersFlow() else flowOf(emptyList())

        viewModelScope.launch {
            combine(
                if (canReadAcademicCatalog) repository.getAcademicYearsFlow() else flowOf(emptyList()),
                if (canReadAcademicCatalog) repository.getClassesFlow() else flowOf(emptyList()),
                if (canReadAcademicCatalog) repository.getSectionsFlow() else flowOf(emptyList()),
                if (canReadAcademicCatalog) repository.getSubjectsFlow() else flowOf(emptyList()),
                studentsFlow,
                teachersFlow
            ) { array ->
                @Suppress("UNCHECKED_CAST")
                val years = array[0] as List<AcademicYearRecord>
                @Suppress("UNCHECKED_CAST")
                val classes = array[1] as List<ClassRecord>
                @Suppress("UNCHECKED_CAST")
                val sections = array[2] as List<SectionRecord>
                @Suppress("UNCHECKED_CAST")
                val subjects = array[3] as List<SubjectRecord>
                @Suppress("UNCHECKED_CAST")
                val students = array[4] as List<StudentRecord>
                @Suppress("UNCHECKED_CAST")
                val teachers = array[5] as List<TeacherRecord>

                val resolvedClasses = resolveAssignedTeacherClasses(teachers)
                val resolvedTeacherId = resolveTeacherRecordId(teachers)
                val activeYear = years.firstOrNull { it.isActive }?.yearName ?: years.firstOrNull()?.yearName ?: "2026"

                _uiState.update { state ->
                    state.copy(
                        academicYears = years,
                        classes = classes,
                        sections = sections,
                        subjects = subjects,
                        students = students,
                        teachers = teachers,
                        assignedTeacherClasses = resolvedClasses,
                        teacherRecordId = resolvedTeacherId,
                        selectedAcademicYear = state.selectedAcademicYear.ifBlank { activeYear }
                    )
                }
            }.catch { e ->
                val root = generateSequence(e) { it.cause }
                    .firstOrNull { it !is CancellationException }
                if (e is CancellationException && root == null) throw e
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = trStatic("ডেটা লোড করতে সমস্যা হয়েছে", "Failed to load data")
                    )
                }
            }.collect {}
        }

        viewModelScope.launch {
            val currentClasses = resolveAssignedTeacherClasses(_uiState.value.teachers)
            val currentTeacherId = _uiState.value.teacherRecordId
            combine(
                repository.observeGradingPolicies(),
                repository.observeExaminations(userRole),
                repository.observeExamSchedules(userRole),
                repository.observeStudentMarks(userRole, profile, currentClasses, currentTeacherId),
                repository.observeStudentResults(userRole, profile, currentClasses),
                repository.observeExamAuditLogs(userRole, currentClasses),
                repository.observeExamNotifications(userRole, profile)
            ) { array ->
                @Suppress("UNCHECKED_CAST")
                val policies = array[0] as List<GradingPolicyRecord>
                @Suppress("UNCHECKED_CAST")
                val exams = array[1] as List<ExaminationRecord>
                @Suppress("UNCHECKED_CAST")
                val schedules = array[2] as List<ExamSubjectSchedule>
                @Suppress("UNCHECKED_CAST")
                val marks = array[3] as List<StudentExamMarkRecord>
                @Suppress("UNCHECKED_CAST")
                val results = array[4] as List<StudentExamResultRecord>
                @Suppress("UNCHECKED_CAST")
                val audits = array[5] as List<ExamAuditLog>
                @Suppress("UNCHECKED_CAST")
                val notifications = array[6] as List<ExamNotificationRecord>

                _uiState.update { state ->
                    val nextExamId = state.selectedExamId.takeIf { id -> exams.any { it.id == id } }
                        ?: exams.firstOrNull()?.id.orEmpty()
                    val nextSchId = state.selectedScheduleId.takeIf { id -> schedules.any { it.id == id && it.examId == nextExamId } }
                        ?: schedules.firstOrNull { it.examId == nextExamId }?.id.orEmpty()

                    state.copy(
                        isLoading = false,
                        gradingPolicies = policies,
                        examinations = exams,
                        schedules = schedules,
                        studentMarks = marks,
                        studentResults = results,
                        auditLogs = audits,
                        examNotifications = notifications,
                        selectedExamId = nextExamId,
                        selectedScheduleId = nextSchId
                    )
                }
            }.catch { e ->
                val root = generateSequence(e) { it.cause }
                    .firstOrNull { it !is CancellationException }
                if (e is CancellationException && root == null) throw e
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = trStatic("পরীক্ষার তথ্য লোড করতে সমস্যা হয়েছে", "Failed to load exam data")
                    )
                }
            }.collect {}
        }
    }

    private fun resolveAssignedTeacherClasses(teachers: List<TeacherRecord>): List<String> {
        val fromProfile = profile.resolvedAssignedClasses
        val matchingTeacher = teachers.firstOrNull { teacher ->
            (profile.studentOrStaffId?.isNotBlank() == true && teacher.teacherId == profile.studentOrStaffId) ||
                (profile.mobileNumber.isNotBlank() && teacher.mobileNumber == profile.mobileNumber) ||
                teacher.fullName.equals(profile.fullName, ignoreCase = true)
        }
        val fromTeacherDir = matchingTeacher?.assignedClasses
            ?.split(",", ";", "|")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            .orEmpty()
        return (fromProfile + fromTeacherDir).distinct()
    }

    private fun resolveTeacherRecordId(teachers: List<TeacherRecord>): String {
        val explicit = profile.studentOrStaffId?.trim().orEmpty()
        if (explicit.isNotEmpty()) return explicit
        return teachers.firstOrNull {
            (profile.mobileNumber.isNotBlank() && it.mobileNumber == profile.mobileNumber) ||
                it.fullName.equals(profile.fullName, ignoreCase = true)
        }?.teacherId.orEmpty()
    }

    fun selectAcademicYear(year: String) {
        _uiState.update { it.copy(selectedAcademicYear = year, errorMessage = null) }
    }

    fun selectClassName(className: String) {
        _uiState.update { it.copy(selectedClassName = className, errorMessage = null) }
    }

    fun selectExam(examId: String) {
        _uiState.update { state ->
            val firstSch = state.schedules.firstOrNull { it.examId == examId }?.id.orEmpty()
            state.copy(selectedExamId = examId, selectedScheduleId = firstSch, errorMessage = null)
        }
    }

    fun selectSchedule(scheduleId: String) {
        _uiState.update { it.copy(selectedScheduleId = scheduleId, errorMessage = null) }
    }

    fun selectGuardianChild(studentId: String) {
        _uiState.update { it.copy(selectedGuardianChildId = studentId, errorMessage = null) }
    }

    fun draftKey(examId: String, subjectCode: String, studentId: String): String =
        "${examId.trim()}|${subjectCode.trim().uppercase()}|${studentId.trim()}"

    fun getDraftForStudent(student: StudentRecord): MarkDraftInput {
        val state = _uiState.value
        val exam = state.selectedExam ?: return MarkDraftInput()
        val sch = state.selectedSchedule ?: return MarkDraftInput()
        val key = draftKey(exam.id, sch.subjectCode, student.studentId)
        val cached = state.markDrafts[key]
        if (cached != null) return cached
        val existing = state.studentMarks.firstOrNull {
            it.examId == exam.id &&
                it.subjectCode.equals(sch.subjectCode, ignoreCase = true) &&
                it.studentId == student.studentId
        }
        return if (existing != null) {
            MarkDraftInput(
                written = formatNum(existing.writtenMarks),
                mcq = formatNum(existing.mcqMarks),
                practical = formatNum(existing.practicalMarks),
                other = formatNum(existing.otherMarks),
                remarks = existing.remarks
            )
        } else {
            MarkDraftInput()
        }
    }

    private fun formatNum(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

    fun updateMarkDraft(
        studentId: String,
        written: String,
        mcq: String,
        practical: String,
        other: String,
        remarks: String = ""
    ) {
        val state = _uiState.value
        val exam = state.selectedExam ?: return
        val sch = state.selectedSchedule ?: return
        val key = draftKey(exam.id, sch.subjectCode, studentId)
        _uiState.update { current ->
            val next = current.markDrafts.toMutableMap()
            next[key] = MarkDraftInput(written, mcq, practical, other, remarks)
            current.copy(markDrafts = next, errorMessage = null)
        }
    }

    fun saveGradingPolicy(policy: GradingPolicyRecord) {
        if (userRole != UserRole.ADMIN && userRole != UserRole.HEAD_TEACHER) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "শুধুমাত্র স্কুল অ্যাডমিন গ্রেডিং নীতিমালা পরিবর্তন করতে পারবেন।",
                        "Only School Admin can update grading policies."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val result = repository.saveGradingPolicy(policy, profile.userId)
            _uiState.update { state ->
                if (result.isSuccess) {
                    state.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic(
                            "গ্রেডিং নীতিমালা সফলভাবে সংরক্ষিত হয়েছে।",
                            "Grading policy saved successfully."
                        )
                    )
                } else {
                    state.copy(
                        isSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: trStatic(
                            "নীতিমালা সংরক্ষণে ত্রুটি।",
                            "Failed to save grading policy."
                        )
                    )
                }
            }
        }
    }

    fun saveExamination(exam: ExaminationRecord) {
        if (userRole != UserRole.SCHOOL_ADMIN && userRole != UserRole.SUPER_ADMIN) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "শুধুমাত্র স্কুল অ্যাডমিন পরীক্ষা তৈরি বা সম্পাদনা করতে পারবেন।",
                        "Only School Admin can create or edit examinations."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val resolvedPolicy = _uiState.value.resolvePolicyForExam(exam)
            val prepared = exam.copy(
                schoolCode = exam.schoolCode.ifBlank { profile.schoolCode.ifBlank { "UD-101" } },
                gradingPolicyId = exam.gradingPolicyId.ifBlank { resolvedPolicy.id },
                gradingPolicyName = exam.gradingPolicyName.ifBlank { resolvedPolicy.policyName }
            )
            val res = repository.saveExamination(prepared, profile.userId)
            _uiState.update { state ->
                if (res.isSuccess) {
                    state.copy(
                        isSubmitting = false,
                        selectedExamId = res.getOrNull() ?: state.selectedExamId,
                        feedbackMessage = trStatic(
                            "পরীক্ষা সফলভাবে সংরক্ষিত হয়েছে।",
                            "Examination saved successfully."
                        )
                    )
                } else {
                    state.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.message ?: trStatic(
                            "পরীক্ষা সংরক্ষণ ব্যর্থ হয়েছে।",
                            "Failed to save examination."
                        )
                    )
                }
            }
        }
    }

    fun cancelExamination(examId: String, reason: String) {
        if (userRole != UserRole.SCHOOL_ADMIN && userRole != UserRole.SUPER_ADMIN) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "অনুমতি নেই: শুধুমাত্র অ্যাডমিন পরীক্ষা বাতিল করতে পারবেন।",
                        "Permission denied: Only Admin can cancel examinations."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.cancelExamination(examId, reason, profile.userId)
            _uiState.update { state ->
                if (res.isSuccess) {
                    state.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic(
                            "পরীক্ষাটি বাতিল করা হয়েছে।",
                            "Examination has been cancelled."
                        )
                    )
                } else {
                    state.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message)
                }
            }
        }
    }

    fun saveSubjectSchedule(schedule: ExamSubjectSchedule) {
        if (userRole != UserRole.SCHOOL_ADMIN && userRole != UserRole.SUPER_ADMIN) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "শুধুমাত্র স্কুল অ্যাডমিন বিষয়ভিত্তিক সময়সূচি ও নম্বর নির্ধারণ করতে পারবেন।",
                        "Only School Admin can configure subject schedules and marks."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.saveSubjectSchedule(schedule, profile.userId)
            _uiState.update { state ->
                if (res.isSuccess) {
                    state.copy(
                        isSubmitting = false,
                        selectedScheduleId = res.getOrNull() ?: state.selectedScheduleId,
                        feedbackMessage = trStatic(
                            "বিষয়ের পরীক্ষার সময়সূচি ও নম্বর বণ্টন সংরক্ষিত হয়েছে।",
                            "Subject schedule and mark distribution saved."
                        )
                    )
                } else {
                    state.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message)
                }
            }
        }
    }

    fun publishExamRoutine(exam: ExaminationRecord) {
        if (userRole != UserRole.SCHOOL_ADMIN && userRole != UserRole.SUPER_ADMIN) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "শুধুমাত্র অ্যাডমিন পরীক্ষার রুটিন প্রকাশ করতে পারবেন।",
                        "Only Admin can publish exam routines."
                    )
                )
            }
            return
        }
        val examSchedules = _uiState.value.schedules.filter { it.examId == exam.id }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.publishExamRoutine(exam, examSchedules, profile.userId)
            _uiState.update { state ->
                if (res.isSuccess) {
                    state.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic(
                            "পরীক্ষার রুটিন প্রকাশিত হয়েছে এবং শিক্ষার্থী ও অভিভাবকদের জানানো হয়েছে।",
                            "Exam routine published and students & guardians notified."
                        )
                    )
                } else {
                    state.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message)
                }
            }
        }
    }

    fun saveOrSubmitSubjectMarks(submitForApproval: Boolean, correctionReason: String = "") {
        val state = _uiState.value
        val exam = state.selectedExam ?: run {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "প্রথমে একটি পরীক্ষা নির্বাচন করুন।",
                        "Please select an examination first."
                    )
                )
            }
            return
        }
        val sch = state.selectedSchedule ?: run {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "প্রথমে একটি বিষয় নির্বাচন করুন।",
                        "Please select a subject first."
                    )
                )
            }
            return
        }
        if (userRole != UserRole.SCHOOL_ADMIN && userRole != UserRole.SUPER_ADMIN &&
            !state.isTeacherAuthorizedForSchedule(sch)
        ) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "আপনি শুধুমাত্র নির্ধারিত শ্রেণি ও বিষয়ের নম্বর এন্ট্রি করতে পারবেন।",
                        "You can only enter marks for your assigned classes and subjects."
                    )
                )
            }
            return
        }
        val roster = state.enrolledRosterForSelectedExam
        if (roster.isEmpty()) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "এই শ্রেণি ও শিক্ষাবর্ষে কোনো সক্রিয় শিক্ষার্থী পাওয়া যায়নি।",
                        "No active students found for this class and academic year."
                    )
                )
            }
            return
        }

        val parsedRecords = mutableListOf<StudentExamMarkRecord>()
        for (stu in roster) {
            val draft = getDraftForStudent(stu)
            val w = draft.written.trim().ifBlank { "0" }.toDoubleOrNull()
            val m = draft.mcq.trim().ifBlank { "0" }.toDoubleOrNull()
            val p = draft.practical.trim().ifBlank { "0" }.toDoubleOrNull()
            val o = draft.other.trim().ifBlank { "0" }.toDoubleOrNull()
            if (w == null || m == null || p == null || o == null) {
                _uiState.update {
                    it.copy(
                        errorMessage = trStatic(
                            "${stu.fullName}-এর নম্বর সংখ্যায় লিখুন।",
                            "Enter numeric marks for ${stu.fullName}."
                        )
                    )
                }
                return
            }
            val err = ExamResultCalculator.validateMarkInput(w, m, p, o, sch)
            if (err != null) {
                _uiState.update { it.copy(errorMessage = "${stu.fullName}: $err") }
                return
            }
            parsedRecords.add(
                StudentExamMarkRecord(
                    id = ExamIdFactory.studentMarkId(exam.id, stu.studentId, sch.subjectCode),
                    examId = exam.id,
                    examName = exam.examName,
                    schoolCode = exam.schoolCode,
                    academicYear = exam.academicYear,
                    className = stu.className,
                    sectionName = stu.section,
                    studentId = stu.studentId,
                    studentName = stu.fullName,
                    rollNumber = stu.rollNumber,
                    guardianName = stu.guardianName,
                    guardianMobile = stu.guardianMobile,
                    subjectCode = sch.subjectCode,
                    subjectNameBn = sch.subjectNameBn,
                    subjectNameEn = sch.subjectNameEn,
                    isOptional = sch.isOptional,
                    writtenMarks = w,
                    mcqMarks = m,
                    practicalMarks = p,
                    otherMarks = o,
                    remarks = draft.remarks
                )
            )
        }

        val policy = state.resolvePolicyForExam(exam)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.saveBulkSubjectMarks(
                exam = exam,
                schedule = sch,
                policy = policy,
                marks = parsedRecords,
                submitForApproval = submitForApproval,
                actorUid = profile.userId,
                actorName = profile.fullName,
                actorRole = userRole.name,
                correctionReason = correctionReason
            )
            _uiState.update { current ->
                if (res.isSuccess) {
                    val count = res.getOrNull() ?: 0
                    val msg = if (submitForApproval) {
                        trStatic(
                            "$count জন শিক্ষার্থীর নম্বর অনুমোদনের জন্য জমা দেওয়া হয়েছে।",
                            "Marks for $count students submitted for approval."
                        )
                    } else {
                        trStatic(
                            "$count জন শিক্ষার্থীর নম্বর খসড়া হিসেবে সংরক্ষিত হয়েছে।",
                            "Marks for $count students saved as draft."
                        )
                    }
                    current.copy(isSubmitting = false, feedbackMessage = msg)
                } else {
                    current.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message)
                }
            }
        }
    }

    fun processAndApproveResults(approveResults: Boolean) {
        if (userRole != UserRole.SCHOOL_ADMIN && userRole != UserRole.SUPER_ADMIN) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "শুধুমাত্র স্কুল অ্যাডমিন ফলাফল প্রক্রিয়াকরণ ও অনুমোদন করতে পারবেন।",
                        "Only School Admin can process and approve results."
                    )
                )
            }
            return
        }
        val state = _uiState.value
        val exam = state.selectedExam ?: return
        val examMarks = state.studentMarks.filter { it.examId == exam.id }
        val policy = state.resolvePolicyForExam(exam)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.processAndSaveResults(
                exam = exam,
                allExamMarks = examMarks,
                policy = policy,
                approveResults = approveResults,
                actorUid = profile.userId
            )
            _uiState.update { current ->
                if (res.isSuccess) {
                    val count = res.getOrNull()?.size ?: 0
                    val msg = if (approveResults) {
                        trStatic(
                            "$count জন শিক্ষার্থীর ফলাফল হিসাব ও অনুমোদন সম্পন্ন হয়েছে।",
                            "Results calculated and approved for $count students."
                        )
                    } else {
                        trStatic(
                            "$count জন শিক্ষার্থীর ফলাফল খসড়া মেধা তালিকা হিসেবে প্রস্তুত হয়েছে।",
                            "Draft merit list prepared for $count students."
                        )
                    }
                    current.copy(isSubmitting = false, feedbackMessage = msg)
                } else {
                    current.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message)
                }
            }
        }
    }

    fun publishExamResults() {
        if (userRole != UserRole.SCHOOL_ADMIN && userRole != UserRole.SUPER_ADMIN) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "শুধুমাত্র স্কুল অ্যাডমিন ফলাফল প্রকাশ করতে পারবেন।",
                        "Only School Admin can publish results."
                    )
                )
            }
            return
        }
        val state = _uiState.value
        val exam = state.selectedExam ?: return
        val examMarks = state.studentMarks.filter { it.examId == exam.id }
        val examSchedules = state.schedules.filter { it.examId == exam.id }
        val policy = state.resolvePolicyForExam(exam)

        // Ensure latest calculated results are ready even if Admin publishes directly after approval
        val currentResults = state.studentResults.filter { it.examId == exam.id }.ifEmpty {
            ExamResultCalculator.assignMeritRanks(
                examMarks.groupBy { it.studentId }.values.mapNotNull {
                    ExamResultCalculator.computeStudentResult(exam, it, policy, ResultApprovalStatus.APPROVED)
                }
            )
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.publishExamResults(
                exam = exam,
                processedResults = currentResults,
                examMarks = examMarks,
                examSchedules = examSchedules,
                actorUid = profile.userId
            )
            _uiState.update { current ->
                if (res.isSuccess) {
                    val notified = res.getOrNull() ?: 0
                    current.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic(
                            "ফলাফল সফলভাবে প্রকাশিত হয়েছে এবং $notified জন শিক্ষার্থী ও অভিভাবককে নোটিফিকেশন পাঠানো হয়েছে।",
                            "Results published successfully and notifications sent to $notified students & guardians."
                        )
                    )
                } else {
                    current.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message)
                }
            }
        }
    }

    fun correctPublishedMark(
        existingMark: StudentExamMarkRecord,
        newWritten: Double,
        newMcq: Double,
        newPractical: Double,
        newOther: Double,
        reason: String
    ) {
        if (userRole != UserRole.SCHOOL_ADMIN && userRole != UserRole.SUPER_ADMIN) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "প্রকাশিত ফলাফল সংশোধনের অনুমোদন শুধুমাত্র স্কুল অ্যাডমিনের।",
                        "Only School Admin is authorized to correct published marks."
                    )
                )
            }
            return
        }
        val state = _uiState.value
        val exam = state.examinations.firstOrNull { it.id == existingMark.examId } ?: state.selectedExam ?: return
        val sch = state.schedules.firstOrNull {
            it.examId == exam.id && it.subjectCode.equals(existingMark.subjectCode, ignoreCase = true)
        } ?: return
        val policy = state.resolvePolicyForExam(exam)

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.correctPublishedMark(
                exam = exam,
                schedule = sch,
                existingMark = existingMark,
                newWritten = newWritten,
                newMcq = newMcq,
                newPractical = newPractical,
                newOther = newOther,
                reason = reason,
                policy = policy,
                allExamMarks = state.studentMarks,
                actorUid = profile.userId,
                actorName = profile.fullName,
                actorRole = userRole.name
            )
            _uiState.update { current ->
                if (res.isSuccess) {
                    current.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic(
                            "নম্বর সংশোধন ও ফলাফল পুনঃহিসাব সম্পন্ন হয়েছে।",
                            "Mark correction and result recalculation completed."
                        )
                    )
                } else {
                    current.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message)
                }
            }
        }
    }

    fun exportMarksheetPdf(context: Context, result: StudentExamResultRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val exportRes = pdfExporter.exportMarksheetPdf(context, result)
            _uiState.update { current ->
                if (exportRes.isSuccess) {
                    val info = exportRes.getOrNull()
                    current.copy(
                        isSubmitting = false,
                        lastExportedPdf = info,
                        feedbackMessage = trStatic(
                            "নম্বরপত্র PDF সংরক্ষিত হয়েছে: ${info?.displayPath.orEmpty()}",
                            "Marksheet PDF saved: ${info?.displayPath.orEmpty()}"
                        )
                    )
                } else {
                    current.copy(
                        isSubmitting = false,
                        errorMessage = exportRes.exceptionOrNull()?.message ?: trStatic(
                            "PDF তৈরিতে ত্রুটি হয়েছে।",
                            "Failed to generate PDF."
                        )
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    fun clearExportedPdf() {
        _uiState.update { it.copy(lastExportedPdf = null) }
    }

    class Factory(
        private val repository: ExamRepository,
        private val userRole: UserRole,
        private val profile: SchoolUserProfile,
        private val pdfExporter: ExamMarksheetPdfExporter = AndroidExamMarksheetPdfExporter()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExamViewModel(repository, userRole, profile, pdfExporter) as T
        }
    }
}

class UnconfiguredExamRepository : ExamRepository {
    override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> = flowOf(emptyList())
    override fun getClassesFlow(): Flow<List<ClassRecord>> = flowOf(emptyList())
    override fun getSectionsFlow(): Flow<List<SectionRecord>> = flowOf(emptyList())
    override fun getSubjectsFlow(): Flow<List<SubjectRecord>> = flowOf(emptyList())
    override fun getStudentsFlow(): Flow<List<StudentRecord>> = flowOf(emptyList())
    override fun getTeachersFlow(): Flow<List<TeacherRecord>> = flowOf(emptyList())
    override fun observeGradingPolicies(): Flow<List<GradingPolicyRecord>> = flowOf(emptyList())
    override fun observeExaminations(role: UserRole): Flow<List<ExaminationRecord>> = flowOf(emptyList())
    override fun observeExamSchedules(role: UserRole): Flow<List<ExamSubjectSchedule>> = flowOf(emptyList())
    override fun observeStudentMarks(role: UserRole, profile: SchoolUserProfile, assignedTeacherClasses: List<String>, teacherRecordId: String): Flow<List<StudentExamMarkRecord>> = flowOf(emptyList())
    override fun observeStudentResults(role: UserRole, profile: SchoolUserProfile, assignedTeacherClasses: List<String>): Flow<List<StudentExamResultRecord>> = flowOf(emptyList())
    override fun observeExamAuditLogs(role: UserRole, assignedTeacherClasses: List<String>): Flow<List<ExamAuditLog>> = flowOf(emptyList())
    override fun observeExamNotifications(role: UserRole, profile: SchoolUserProfile): Flow<List<ExamNotificationRecord>> = flowOf(emptyList())
    override suspend fun saveGradingPolicy(policy: GradingPolicyRecord, actorUid: String) = Result.failure<String>(IllegalStateException("Firebase not initialized"))
    override suspend fun saveExamination(exam: ExaminationRecord, actorUid: String) = Result.failure<String>(IllegalStateException("Firebase not initialized"))
    override suspend fun cancelExamination(examId: String, reason: String, actorUid: String) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun saveSubjectSchedule(schedule: ExamSubjectSchedule, actorUid: String) = Result.failure<String>(IllegalStateException("Firebase not initialized"))
    override suspend fun publishExamRoutine(exam: ExaminationRecord, schedules: List<ExamSubjectSchedule>, actorUid: String) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun saveBulkSubjectMarks(exam: ExaminationRecord, schedule: ExamSubjectSchedule, policy: GradingPolicyRecord, marks: List<StudentExamMarkRecord>, submitForApproval: Boolean, actorUid: String, actorName: String, actorRole: String, correctionReason: String) = Result.failure<Int>(IllegalStateException("Firebase not initialized"))
    override suspend fun processAndSaveResults(exam: ExaminationRecord, allExamMarks: List<StudentExamMarkRecord>, policy: GradingPolicyRecord, approveResults: Boolean, actorUid: String) = Result.failure<List<StudentExamResultRecord>>(IllegalStateException("Firebase not initialized"))
    override suspend fun publishExamResults(exam: ExaminationRecord, processedResults: List<StudentExamResultRecord>, examMarks: List<StudentExamMarkRecord>, examSchedules: List<ExamSubjectSchedule>, actorUid: String) = Result.failure<Int>(IllegalStateException("Firebase not initialized"))
    override suspend fun correctPublishedMark(exam: ExaminationRecord, schedule: ExamSubjectSchedule, existingMark: StudentExamMarkRecord, newWritten: Double, newMcq: Double, newPractical: Double, newOther: Double, reason: String, policy: GradingPolicyRecord, allExamMarks: List<StudentExamMarkRecord>, actorUid: String, actorName: String, actorRole: String) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
}
