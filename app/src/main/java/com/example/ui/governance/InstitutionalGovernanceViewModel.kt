package com.example.ui.governance

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceRepository
import com.example.data.FirebaseAttendanceRepository
import com.example.data.FirebaseInstitutionalGovernanceRepository
import com.example.data.FirebaseSchoolUserRepository
import com.example.data.InstitutionalGovernanceRepository
import com.example.data.SchoolUserRepository
import com.example.model.AccountStatus
import com.example.model.BehaviourProgressRecord
import com.example.model.ClassRecord
import com.example.model.PublicAchievementRecord
import com.example.model.PublicFeedbackRecord
import com.example.model.PublicSchoolInfoRecord
import com.example.model.RegistrationRequest
import com.example.model.SchoolSettingsRecord
import com.example.model.SchoolUserProfile
import com.example.model.SmcMeetingRecord
import com.example.model.SmcReportRecord
import com.example.model.SmcSuggestionRecord
import com.example.model.StaffLeaveRequest
import com.example.model.StudentLeaveRequestRecord
import com.example.model.StudentRecord
import com.example.model.SubjectRecord
import com.example.model.SystemAuditLogRecord
import com.example.model.TeacherSubmittedReport
import com.example.model.UserRole
import com.example.security.AppPermission
import com.example.security.UdbhashPermissionEvaluator
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InstitutionalGovernanceUiState(
    val profile: SchoolUserProfile = SchoolUserProfile(),
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null,
    val schoolSettings: SchoolSettingsRecord? = null,
    val auditLogs: List<SystemAuditLogRecord> = emptyList(),
    val allUsers: List<SchoolUserProfile> = emptyList(),
    val registrationRequests: List<RegistrationRequest> = emptyList(),
    val students: List<StudentRecord> = emptyList(),
    val classes: List<ClassRecord> = emptyList(),
    val subjects: List<SubjectRecord> = emptyList(),
    val behaviourRecords: List<BehaviourProgressRecord> = emptyList(),
    val classReports: List<TeacherSubmittedReport> = emptyList(),
    val subjectReports: List<TeacherSubmittedReport> = emptyList(),
    val studentLeaveRequests: List<StudentLeaveRequestRecord> = emptyList(),
    val staffLeaveRequests: List<StaffLeaveRequest> = emptyList(),
    val smcReports: List<SmcReportRecord> = emptyList(),
    val smcMeetings: List<SmcMeetingRecord> = emptyList(),
    val smcSuggestions: List<SmcSuggestionRecord> = emptyList(),
    val publicSchoolInfo: PublicSchoolInfoRecord? = null,
    val publicAchievements: List<PublicAchievementRecord> = emptyList(),
    val publicFeedback: List<PublicFeedbackRecord> = emptyList()
) {
    val linkedChildren: List<StudentRecord>
        get() {
            if (profile.resolvedRole != UserRole.GUARDIAN) return emptyList()
            val mobile = profile.mobileNumber.trim()
            if (mobile.isBlank()) return emptyList()
            return students.filter { it.guardianMobile.trim() == mobile }.sortedBy { it.rollNumber }
        }

    val assignedClassStudents: List<StudentRecord>
        get() {
            val role = profile.resolvedRole
            if (role == UserRole.ADMIN || role == UserRole.HEAD_TEACHER || role == UserRole.STAFF) {
                return students.filter { it.isActive }.sortedBy { it.rollNumber }
            }
            val assigned = profile.resolvedAssignedClasses
            if (assigned.isEmpty()) return emptyList()
            return students.filter { stu ->
                stu.isActive && assigned.any { cls ->
                    stu.className.contains(cls, ignoreCase = true) || cls.contains(stu.className, ignoreCase = true)
                }
            }.sortedBy { it.rollNumber }
        }

    val pendingRegistrationCount: Int
        get() = registrationRequests.count { AccountStatus.fromRaw(it.status) == AccountStatus.PENDING }

    val pendingStaffLeaveCount: Int
        get() = staffLeaveRequests.count { it.status.equals("PENDING", ignoreCase = true) }

    val pendingStudentLeaveCount: Int
        get() = studentLeaveRequests.count {
            it.status.equals("PENDING", ignoreCase = true) || it.status.equals("FORWARDED", ignoreCase = true)
        }
}

class InstitutionalGovernanceViewModel(
    private val governanceRepository: InstitutionalGovernanceRepository,
    private val userRepository: SchoolUserRepository,
    private val attendanceRepository: AttendanceRepository?,
    private val profile: SchoolUserProfile
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        InstitutionalGovernanceUiState(profile = profile, isLoading = true)
    )
    val uiState: StateFlow<InstitutionalGovernanceUiState> = _uiState.asStateFlow()

    init {
        observeGovernanceData()
    }

    private fun observeGovernanceData() {
        val role = profile.resolvedRole
        val active = profile.isAccountActive

        viewModelScope.launch {
            governanceRepository.observePublicSchoolInfo()
                .catch { emit(null) }
                .collect { info ->
                    _uiState.update { it.copy(publicSchoolInfo = info, isLoading = false) }
                }
        }
        viewModelScope.launch {
            governanceRepository.observePublicAchievements()
                .catch { emit(emptyList()) }
                .collect { list ->
                    _uiState.update { it.copy(publicAchievements = list, isLoading = false) }
                }
        }
        viewModelScope.launch {
            governanceRepository.observePublicFeedback(profile)
                .catch { emit(emptyList()) }
                .collect { list ->
                    _uiState.update { it.copy(publicFeedback = list) }
                }
        }

        if (!active) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }

        viewModelScope.launch {
            governanceRepository.observeSchoolSettings(profile)
                .catch { emit(null) }
                .collect { settings ->
                    _uiState.update { it.copy(schoolSettings = settings) }
                }
        }

        if (UdbhashPermissionEvaluator.canViewAuditLogs(profile)) {
            viewModelScope.launch {
                governanceRepository.observeSystemAuditLogs(profile)
                    .catch { emit(emptyList()) }
                    .collect { logs ->
                        _uiState.update { it.copy(auditLogs = logs) }
                    }
            }
        }

        if (UdbhashPermissionEvaluator.canManageUserAccounts(profile) ||
            role == UserRole.ADMIN ||
            role == UserRole.HEAD_TEACHER
        ) {
            viewModelScope.launch {
                userRepository.observeAllUsers()
                    .catch { emit(emptyList()) }
                    .collect { users ->
                        _uiState.update { it.copy(allUsers = users) }
                    }
            }
        }

        if (role == UserRole.ADMIN || role == UserRole.HEAD_TEACHER) {
            viewModelScope.launch {
                userRepository.observeRegistrationRequests()
                    .catch { emit(emptyList()) }
                    .collect { reqs ->
                        _uiState.update { it.copy(registrationRequests = reqs) }
                    }
            }
        }

        if (attendanceRepository != null && role != UserRole.EDUCATION_ENTHUSIAST) {
            val studentsFlow = when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER ->
                    attendanceRepository.getStudentsFlow()
                UserRole.GUARDIAN ->
                    attendanceRepository.getStudentsForGuardianFlow(profile.mobileNumber)
                UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST ->
                    kotlinx.coroutines.flow.flowOf(emptyList())
            }
            if (role != UserRole.STAFF && role != UserRole.SMC_MEMBER) {
                viewModelScope.launch {
                    studentsFlow
                        .catch { emit(emptyList()) }
                        .collect { list ->
                            _uiState.update { it.copy(students = list) }
                        }
                }
            }
            viewModelScope.launch {
                attendanceRepository.getClassesFlow()
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _uiState.update { it.copy(classes = list) }
                    }
            }
        }

        if (role == UserRole.ADMIN || role == UserRole.HEAD_TEACHER || role == UserRole.CLASS_TEACHER || role == UserRole.SUBJECT_TEACHER) {
            viewModelScope.launch {
                governanceRepository.observeBehaviourProgressRecords(profile)
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _uiState.update { it.copy(behaviourRecords = list) }
                    }
            }
            viewModelScope.launch {
                governanceRepository.observeTeacherReports(profile, "CLASS_REPORT")
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _uiState.update { it.copy(classReports = list) }
                    }
            }
            viewModelScope.launch {
                governanceRepository.observeTeacherReports(profile, "SUBJECT_REPORT")
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _uiState.update { it.copy(subjectReports = list) }
                    }
            }
        }

        if (role == UserRole.ADMIN || role == UserRole.HEAD_TEACHER || role == UserRole.CLASS_TEACHER || role == UserRole.GUARDIAN) {
            viewModelScope.launch {
                governanceRepository.observeStudentLeaveRequests(profile)
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _uiState.update { it.copy(studentLeaveRequests = list) }
                    }
            }
        }

        if (UdbhashPermissionEvaluator.canApproveLeave(profile)) {
            viewModelScope.launch {
                governanceRepository.observeAllStaffLeaveRequests(profile)
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _uiState.update { it.copy(staffLeaveRequests = list) }
                    }
            }
        }

        if (UdbhashPermissionEvaluator.hasPermission(profile, AppPermission.VIEW_SMC_REPORTS) ||
            UdbhashPermissionEvaluator.hasPermission(profile, AppPermission.VIEW_SMC_MEETINGS)
        ) {
            viewModelScope.launch {
                governanceRepository.observeSmcReports(profile)
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _uiState.update { it.copy(smcReports = list) }
                    }
            }
            viewModelScope.launch {
                governanceRepository.observeSmcMeetings(profile)
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _uiState.update { it.copy(smcMeetings = list) }
                    }
            }
            viewModelScope.launch {
                governanceRepository.observeSmcSuggestions(profile)
                    .catch { emit(emptyList()) }
                    .collect { list ->
                        _uiState.update { it.copy(smcSuggestions = list) }
                    }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    fun updateUserAccountAdmin(
        targetUserId: String,
        newRole: UserRole,
        newStatus: AccountStatus,
        isActive: Boolean,
        assignedClassesList: List<String>,
        assignedSubjectsList: List<String>,
        designation: String?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = userRepository.updateUserAccountAdmin(
                targetUserId = targetUserId,
                newRole = newRole,
                newStatus = newStatus,
                isActive = isActive,
                assignedClassesList = assignedClassesList,
                assignedSubjectsList = assignedSubjectsList,
                designation = designation,
                actorProfile = profile
            )
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("ব্যবহারকারীর অ্যাকাউন্ট ও অনুমতি সফলভাবে হালনাগাদ হয়েছে।", "User account & permissions updated successfully.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("হালনাগাদ ব্যর্থ হয়েছে।", "Update failed.")
                    )
                }
            }
        }
    }

    fun updateRegistrationStatus(targetUserId: String, newStatus: AccountStatus) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = userRepository.updateRegistrationStatus(targetUserId, newStatus)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("নিবন্ধন অনুরোধের অবস্থা হালনাগাদ হয়েছে।", "Registration status updated.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("হালনাগাদ ব্যর্থ হয়েছে।", "Failed to update registration status.")
                    )
                }
            }
        }
    }

    fun saveSchoolSettings(settings: SchoolSettingsRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.saveSchoolSettings(settings, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("বিদ্যালয়ের সেটিংস ও কনফিগারেশন সংরক্ষিত হয়েছে।", "School settings & configuration saved.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("সেটিংস সংরক্ষণ ব্যর্থ।", "Failed to save settings.")
                    )
                }
            }
        }
    }

    fun addBehaviourProgressRecord(record: BehaviourProgressRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val prepared = record.copy(
                schoolCode = profile.schoolCode,
                recordedByUid = profile.userId,
                recordedByName = profile.fullName,
                recordedByRole = profile.resolvedRole.name
            )
            val res = governanceRepository.addBehaviourProgressRecord(prepared, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("আচরণ ও অগ্রগতি তথ্য সংরক্ষিত হয়েছে।", "Behaviour & progress record saved.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("সংরক্ষণ ব্যর্থ হয়েছে।", "Failed to save record.")
                    )
                }
            }
        }
    }

    fun submitTeacherReport(report: TeacherSubmittedReport) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.submitTeacherReport(report, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("প্রতিবেদন প্রধান শিক্ষকের নিকট সফলভাবে জমা দেওয়া হয়েছে।", "Report submitted to Head Teacher.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("প্রতিবেদন জমা ব্যর্থ হয়েছে।", "Failed to submit report.")
                    )
                }
            }
        }
    }

    fun reviewTeacherReport(report: TeacherSubmittedReport, newStatus: String, remarks: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.reviewTeacherReport(report, newStatus, remarks, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("প্রতিবেদন পর্যালোচনা সম্পন্ন হয়েছে।", "Report reviewed.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("পর্যালোচনা ব্যর্থ হয়েছে।", "Review failed.")
                    )
                }
            }
        }
    }

    fun submitStudentLeaveRequest(request: StudentLeaveRequestRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.submitStudentLeaveRequest(request, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("শিক্ষার্থীর ছুটির আবেদন জমা হয়েছে।", "Student leave request submitted.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("আবেদন জমা ব্যর্থ হয়েছে।", "Failed to submit leave request.")
                    )
                }
            }
        }
    }

    fun forwardStudentLeaveRequest(request: StudentLeaveRequestRecord, note: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.forwardStudentLeaveRequest(request, note, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("আবেদন প্রধান শিক্ষকের অনুমোদনের জন্য ফরওয়ার্ড করা হয়েছে।", "Leave request forwarded to Head Teacher.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("ফরওয়ার্ড ব্যর্থ হয়েছে।", "Failed to forward request.")
                    )
                }
            }
        }
    }

    fun decideStudentLeaveRequest(request: StudentLeaveRequestRecord, approved: Boolean, remarks: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.decideStudentLeaveRequest(request, approved, remarks, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("শিক্ষার্থীর ছুটির সিদ্ধান্ত সংরক্ষিত হয়েছে।", "Student leave decision saved.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("সিদ্ধান্ত সংরক্ষণ ব্যর্থ।", "Failed to decide leave request.")
                    )
                }
            }
        }
    }

    fun decideStaffLeaveRequest(request: StaffLeaveRequest, approved: Boolean, remarks: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.decideStaffLeaveRequest(request, approved, remarks, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("স্টাফ ছুটির সিদ্ধান্ত সংরক্ষিত হয়েছে।", "Staff leave decision saved.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("সিদ্ধান্ত সংরক্ষণ ব্যর্থ।", "Failed to decide staff leave.")
                    )
                }
            }
        }
    }

    fun saveSmcReport(report: SmcReportRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.saveSmcReport(report, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("এসএমসি প্রতিবেদন প্রকাশিত হয়েছে।", "SMC report published.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("প্রকাশ ব্যর্থ হয়েছে।", "Failed to publish SMC report.")
                    )
                }
            }
        }
    }

    fun saveSmcMeeting(meeting: SmcMeetingRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.saveSmcMeeting(meeting, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("এসএমসি সভার তথ্য সংরক্ষিত হয়েছে।", "SMC meeting saved.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("সংরক্ষণ ব্যর্থ।", "Failed to save SMC meeting.")
                    )
                }
            }
        }
    }

    fun submitSmcSuggestion(suggestion: SmcSuggestionRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.submitSmcSuggestion(suggestion, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("এসএমসি পরামর্শ সফলভাবে জমা হয়েছে।", "SMC suggestion submitted.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("জমা ব্যর্থ হয়েছে।", "Failed to submit suggestion.")
                    )
                }
            }
        }
    }

    fun respondSmcSuggestion(suggestion: SmcSuggestionRecord, status: String, responseNote: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.respondSmcSuggestion(suggestion, status, responseNote, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("পরামর্শের উত্তর সংরক্ষিত হয়েছে।", "Suggestion response saved.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("উত্তর সংরক্ষণ ব্যর্থ।", "Failed to respond.")
                    )
                }
            }
        }
    }

    fun savePublicSchoolInfo(info: PublicSchoolInfoRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.savePublicSchoolInfo(info, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("বিদ্যালয়ের উন্মুক্ত তথ্য হালনাগাদ হয়েছে।", "Public school information updated.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("হালনাগাদ ব্যর্থ।", "Failed to update info.")
                    )
                }
            }
        }
    }

    fun addPublicAchievement(achievement: PublicAchievementRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.addPublicAchievement(achievement, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("বিদ্যালয়ের অর্জন প্রকাশিত হয়েছে।", "Public achievement published.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("প্রকাশ ব্যর্থ।", "Failed to publish achievement.")
                    )
                }
            }
        }
    }

    fun submitPublicFeedback(feedback: PublicFeedbackRecord) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, errorMessage = null) }
            val res = governanceRepository.submitPublicFeedback(feedback, profile)
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = trStatic("আপনার মতামত ও শুভেচ্ছা সফলভাবে জমা হয়েছে।", "Your feedback has been submitted.")
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage ?: trStatic("জমা ব্যর্থ হয়েছে।", "Failed to submit feedback.")
                    )
                }
            }
        }
    }

    class Factory(
        private val context: Context,
        private val profile: SchoolUserProfile
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appContext = context.applicationContext
            val hasFirebase = FirebaseApp.getApps(appContext).isNotEmpty()
            val govRepo: InstitutionalGovernanceRepository = if (hasFirebase) {
                FirebaseInstitutionalGovernanceRepository(appContext)
            } else {
                UnconfiguredInstitutionalGovernanceRepository()
            }
            val userRepo: SchoolUserRepository = if (hasFirebase) {
                FirebaseSchoolUserRepository(appContext)
            } else {
                throw IllegalStateException("Firebase not initialized")
            }
            val attRepo: AttendanceRepository? = if (hasFirebase) {
                FirebaseAttendanceRepository(appContext)
            } else {
                null
            }
            return InstitutionalGovernanceViewModel(govRepo, userRepo, attRepo, profile) as T
        }
    }
}

private class UnconfiguredInstitutionalGovernanceRepository : InstitutionalGovernanceRepository {
    override fun observeSchoolSettings(profile: SchoolUserProfile?) = kotlinx.coroutines.flow.flowOf<SchoolSettingsRecord?>(null)
    override suspend fun saveSchoolSettings(settings: SchoolSettingsRecord, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observeSystemAuditLogs(profile: SchoolUserProfile?) = kotlinx.coroutines.flow.flowOf(emptyList<SystemAuditLogRecord>())
    override fun observeBehaviourProgressRecords(profile: SchoolUserProfile?) = kotlinx.coroutines.flow.flowOf(emptyList<BehaviourProgressRecord>())
    override suspend fun addBehaviourProgressRecord(record: BehaviourProgressRecord, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observeTeacherReports(profile: SchoolUserProfile?, reportType: String?) = kotlinx.coroutines.flow.flowOf(emptyList<TeacherSubmittedReport>())
    override suspend fun submitTeacherReport(report: TeacherSubmittedReport, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun reviewTeacherReport(report: TeacherSubmittedReport, newStatus: String, remarks: String, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observeStudentLeaveRequests(profile: SchoolUserProfile?) = kotlinx.coroutines.flow.flowOf(emptyList<StudentLeaveRequestRecord>())
    override suspend fun submitStudentLeaveRequest(request: StudentLeaveRequestRecord, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun forwardStudentLeaveRequest(request: StudentLeaveRequestRecord, note: String, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun decideStudentLeaveRequest(request: StudentLeaveRequestRecord, approved: Boolean, remarks: String, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observeAllStaffLeaveRequests(profile: SchoolUserProfile?) = kotlinx.coroutines.flow.flowOf(emptyList<StaffLeaveRequest>())
    override suspend fun decideStaffLeaveRequest(request: StaffLeaveRequest, approved: Boolean, remarks: String, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observeSmcReports(profile: SchoolUserProfile?) = kotlinx.coroutines.flow.flowOf(emptyList<SmcReportRecord>())
    override suspend fun saveSmcReport(report: SmcReportRecord, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observeSmcMeetings(profile: SchoolUserProfile?) = kotlinx.coroutines.flow.flowOf(emptyList<SmcMeetingRecord>())
    override suspend fun saveSmcMeeting(meeting: SmcMeetingRecord, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observeSmcSuggestions(profile: SchoolUserProfile?) = kotlinx.coroutines.flow.flowOf(emptyList<SmcSuggestionRecord>())
    override suspend fun submitSmcSuggestion(suggestion: SmcSuggestionRecord, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun respondSmcSuggestion(suggestion: SmcSuggestionRecord, status: String, responseNote: String, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observePublicSchoolInfo() = kotlinx.coroutines.flow.flowOf<PublicSchoolInfoRecord?>(null)
    override suspend fun savePublicSchoolInfo(info: PublicSchoolInfoRecord, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observePublicAchievements() = kotlinx.coroutines.flow.flowOf(emptyList<PublicAchievementRecord>())
    override suspend fun addPublicAchievement(achievement: PublicAchievementRecord, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override fun observePublicFeedback(profile: SchoolUserProfile?) = kotlinx.coroutines.flow.flowOf(emptyList<PublicFeedbackRecord>())
    override suspend fun submitPublicFeedback(feedback: PublicFeedbackRecord, actorProfile: SchoolUserProfile) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
}
