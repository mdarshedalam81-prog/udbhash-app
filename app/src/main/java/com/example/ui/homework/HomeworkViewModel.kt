package com.example.ui.homework

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseHomeworkFileGateway
import com.example.data.HomeworkFileGateway
import com.example.data.HomeworkFileScope
import com.example.data.HomeworkRepository
import com.example.data.LocalPickedFile
import com.example.data.NoOpHomeworkFileGateway
import com.example.model.AcademicYearRecord
import com.example.model.ClassRecord
import com.example.model.DigitalLearningMaterialRecord
import com.example.model.HomeworkAssignmentRecord
import com.example.model.HomeworkAssignmentStatus
import com.example.model.HomeworkAttachment
import com.example.model.HomeworkDueState
import com.example.model.HomeworkIdFactory
import com.example.model.HomeworkNotificationRecord
import com.example.model.HomeworkSubmissionRecord
import com.example.model.HomeworkSubmissionStatus
import com.example.model.LearningMaterialType
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.StudentRecord
import com.example.model.SubjectRecord
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.ui.theme.isCurrentLocaleBengali
import com.example.ui.theme.trStatic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HomeworkDateFilter(val titleBn: String, val titleEn: String) {
    ALL("সব সময়", "All Dates"),
    UPCOMING("চলমান", "Upcoming"),
    DUE_SOON("শীঘ্রই শেষ (৪৮ ঘন্টা)", "Due Soon (48h)"),
    OVERDUE("মেয়াদোত্তীর্ণ", "Overdue");

    fun localizedTitle(isBn: Boolean = isCurrentLocaleBengali()): String = if (isBn) titleBn else titleEn
}

data class HomeworkUiState(
    val userRole: UserRole = UserRole.GUARDIAN,
    val profile: SchoolUserProfile = SchoolUserProfile(),
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val isUploadingFile: Boolean = false,
    val uploadProgressLabel: String? = null,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null,
    val lastOpenedFile: Pair<Uri, String>? = null,

    // Master structure lists
    val academicYears: List<AcademicYearRecord> = emptyList(),
    val classes: List<ClassRecord> = emptyList(),
    val sections: List<SectionRecord> = emptyList(),
    val subjects: List<SubjectRecord> = emptyList(),
    val students: List<StudentRecord> = emptyList(),
    val teachers: List<TeacherRecord> = emptyList(),

    // Role context
    val teacherRecord: TeacherRecord? = null,
    val authorizedTeacherClasses: List<String> = emptyList(),
    val authorizedTeacherSubjects: List<String> = emptyList(),
    val matchedStudent: StudentRecord? = null,
    val guardianChildren: List<StudentRecord> = emptyList(),
    val selectedChildId: String = "",

    // Core module collections
    val allAssignments: List<HomeworkAssignmentRecord> = emptyList(),
    val visibleAssignments: List<HomeworkAssignmentRecord> = emptyList(),
    val allSubmissions: List<HomeworkSubmissionRecord> = emptyList(),
    val visibleSubmissions: List<HomeworkSubmissionRecord> = emptyList(),
    val allLearningMaterials: List<DigitalLearningMaterialRecord> = emptyList(),
    val visibleLearningMaterials: List<DigitalLearningMaterialRecord> = emptyList(),
    val homeworkNotifications: List<HomeworkNotificationRecord> = emptyList(),

    // Filters
    val selectedYear: String = "",
    val selectedClass: String = "",
    val selectedSection: String = "",
    val selectedSubjectCode: String = "",
    val selectedDateFilter: HomeworkDateFilter = HomeworkDateFilter.ALL,
    val selectedSubmissionFilter: String = "ALL",
    val materialSearchQuery: String = "",
    val selectedMaterialType: String = "ALL",
    val selectedChapterFilter: String = ""
) {
    val selectedGuardianChild: StudentRecord?
        get() = guardianChildren.firstOrNull { it.studentId == selectedChildId }
            ?: guardianChildren.firstOrNull()

    val availableSectionsForSelectedClass: List<SectionRecord>
        get() = if (selectedClass.isBlank()) {
            sections
        } else {
            val matchingClassId = classes.firstOrNull { it.className == selectedClass }?.id
            sections.filter { sec ->
                (matchingClassId == null || sec.classId == matchingClassId) &&
                    (selectedYear.isBlank() || sec.academicYear == selectedYear)
            }
        }

    val availableChaptersForMaterials: List<String>
        get() = visibleLearningMaterials
            .map { it.chapterName.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
}

private data class HomeworkFilterParams(
    val selectedYear: String = "",
    val selectedClass: String = "",
    val selectedSection: String = "",
    val selectedSubjectCode: String = "",
    val selectedDateFilter: HomeworkDateFilter = HomeworkDateFilter.ALL,
    val selectedSubmissionFilter: String = "ALL",
    val materialSearchQuery: String = "",
    val selectedMaterialType: String = "ALL",
    val selectedChapterFilter: String = "",
    val selectedChildId: String = ""
)

private data class HomeworkTransientMeta(
    val isSubmitting: Boolean = false,
    val isUploadingFile: Boolean = false,
    val uploadProgressLabel: String? = null,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null,
    val lastOpenedFile: Pair<Uri, String>? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeworkViewModel(
    private val repository: HomeworkRepository,
    private val fileGateway: HomeworkFileGateway = NoOpHomeworkFileGateway(),
    private val userRole: UserRole,
    private val profile: SchoolUserProfile
) : ViewModel() {

    private val filters = MutableStateFlow(HomeworkFilterParams())
    private val meta = MutableStateFlow(HomeworkTransientMeta())
    private val _uiState = MutableStateFlow(
        HomeworkUiState(userRole = userRole, profile = profile, isLoading = true)
    )
    val uiState: StateFlow<HomeworkUiState> = _uiState.asStateFlow()

    init {
        observeAllStreams()
    }

    private fun observeAllStreams() {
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

        val baseFlow = combine(
            if (canReadAcademicCatalog) repository.getAcademicYearsFlow() else flowOf(emptyList()),
            if (canReadAcademicCatalog) repository.getClassesFlow() else flowOf(emptyList()),
            if (canReadAcademicCatalog) repository.getSectionsFlow() else flowOf(emptyList()),
            if (canReadAcademicCatalog) repository.getSubjectsFlow() else flowOf(emptyList()),
            studentsFlow,
            teachersFlow
        ) { raw ->
            @Suppress("UNCHECKED_CAST")
            val years = raw[0] as List<AcademicYearRecord>
            @Suppress("UNCHECKED_CAST")
            val classes = raw[1] as List<ClassRecord>
            @Suppress("UNCHECKED_CAST")
            val sections = raw[2] as List<SectionRecord>
            @Suppress("UNCHECKED_CAST")
            val subjects = raw[3] as List<SubjectRecord>
            @Suppress("UNCHECKED_CAST")
            val students = raw[4] as List<StudentRecord>
            @Suppress("UNCHECKED_CAST")
            val teachers = raw[5] as List<TeacherRecord>
            BaseStructureTuple(years, classes, sections, subjects, students, teachers)
        }

        val roleScopeFlow = baseFlow.flatMapLatest { base ->
            val matchedTeacher = base.teachers.firstOrNull { t ->
                (!profile.studentOrStaffId.isNullOrBlank() && t.teacherId == profile.studentOrStaffId) ||
                    (profile.mobileNumber.isNotBlank() && t.mobileNumber == profile.mobileNumber)
            }
            val parsedTeacherClasses = matchedTeacher?.assignedClasses
                ?.split(",", ";", "|")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                .orEmpty()
            val authClasses = (profile.resolvedAssignedClasses + parsedTeacherClasses).distinct()

            val teacherName = matchedTeacher?.fullName ?: profile.fullName
            val matchedSubjectsByTeacher = base.subjects
                .filter { sub ->
                    teacherName.isNotBlank() && sub.assignedTeacherName.equals(teacherName, ignoreCase = true)
                }
                .map { it.subjectCode.trim() }
            val authSubjects = (profile.resolvedAssignedSubjects + matchedSubjectsByTeacher).distinct()
            val tid = matchedTeacher?.teacherId ?: profile.studentOrStaffId.orEmpty()

            combine(
                flowOf(base),
                flowOf(matchedTeacher),
                flowOf(authClasses),
                flowOf(authSubjects),
                repository.observeHomeworkAssignments(userRole, profile, authClasses, authSubjects, tid),
                repository.observeHomeworkSubmissions(userRole, profile, authClasses, authSubjects, tid),
                repository.observeLearningMaterials(userRole, profile, authClasses, authSubjects, tid),
                repository.observeHomeworkNotifications(userRole, profile)
            ) { arr ->
                @Suppress("UNCHECKED_CAST")
                RoleScopedTuple(
                    base = arr[0] as BaseStructureTuple,
                    matchedTeacher = arr[1] as TeacherRecord?,
                    authClasses = arr[2] as List<String>,
                    authSubjects = arr[3] as List<String>,
                    assignments = arr[4] as List<HomeworkAssignmentRecord>,
                    submissions = arr[5] as List<HomeworkSubmissionRecord>,
                    materials = arr[6] as List<DigitalLearningMaterialRecord>,
                    notifications = arr[7] as List<HomeworkNotificationRecord>
                )
            }
        }

        viewModelScope.launch {
            combine(roleScopeFlow, filters, meta) { scoped, f, m ->
                val base = scoped.base
                val years = base.years.ifEmpty {
                    listOf(AcademicYearRecord(id = "2026", yearName = "2026", isActive = true))
                }
                val activeYear = f.selectedYear.ifBlank {
                    years.firstOrNull { it.isActive }?.yearName ?: years.first().yearName
                }

                val matchedStu = base.students.firstOrNull { stu ->
                    !profile.studentOrStaffId.isNullOrBlank() && stu.studentId == profile.studentOrStaffId
                }

                val guardianKids = if (userRole == UserRole.GUARDIAN && profile.mobileNumber.isNotBlank()) {
                    base.students.filter { it.guardianMobile == profile.mobileNumber }
                } else {
                    emptyList()
                }
                val selectedChildId = f.selectedChildId.ifBlank {
                    guardianKids.firstOrNull()?.studentId.orEmpty()
                }
                val activeChild = guardianKids.firstOrNull { it.studentId == selectedChildId }
                    ?: guardianKids.firstOrNull()

                val targetClass = when (userRole) {
                    UserRole.GUARDIAN -> activeChild?.className.orEmpty()
                    else -> f.selectedClass
                }
                val targetSection = when (userRole) {
                    UserRole.GUARDIAN -> activeChild?.section.orEmpty()
                    else -> f.selectedSection
                }

                val isTeacherRole = userRole == UserRole.CLASS_TEACHER || userRole == UserRole.SUBJECT_TEACHER
                val isAuthorizedHomeworkRole = userRole in listOf(
                    UserRole.ADMIN,
                    UserRole.HEAD_TEACHER,
                    UserRole.CLASS_TEACHER,
                    UserRole.SUBJECT_TEACHER,
                    UserRole.GUARDIAN
                )

                val visibleAssignments = if (!isAuthorizedHomeworkRole) {
                    emptyList()
                } else {
                    scoped.assignments.filter { hw ->
                        val yearMatch = activeYear.isBlank() || hw.academicYear == activeYear
                        val classMatch = targetClass.isBlank() || hw.className == targetClass
                        val sectionMatch = targetSection.isBlank() || hw.sectionName.isBlank() || hw.sectionName == targetSection
                        val subjectMatch = f.selectedSubjectCode.isBlank() || hw.subjectCode.equals(f.selectedSubjectCode, ignoreCase = true)

                        val roleVisibility = when {
                            userRole == UserRole.GUARDIAN -> hw.isVisibleToStudents && hw.resolvedStatus != HomeworkAssignmentStatus.CANCELLED
                            isTeacherRole -> {
                                (scoped.authClasses.isEmpty() && scoped.authSubjects.isEmpty()) ||
                                    hw.className in scoped.authClasses ||
                                    hw.subjectCode in scoped.authSubjects ||
                                    hw.teacherId == (scoped.matchedTeacher?.teacherId ?: profile.studentOrStaffId.orEmpty())
                            }
                            userRole == UserRole.ADMIN || userRole == UserRole.HEAD_TEACHER -> true
                            else -> false
                        }

                        val dueState = hw.dueState()
                        val dateMatch = when (f.selectedDateFilter) {
                            HomeworkDateFilter.ALL -> true
                            HomeworkDateFilter.UPCOMING -> dueState == HomeworkDueState.UPCOMING
                            HomeworkDateFilter.DUE_SOON -> dueState == HomeworkDueState.DUE_SOON
                            HomeworkDateFilter.OVERDUE -> dueState == HomeworkDueState.OVERDUE
                        }

                        val stuSub = if (userRole == UserRole.GUARDIAN) {
                            activeChild?.studentId?.let { cid ->
                                scoped.submissions.firstOrNull { it.homeworkId == hw.id && it.studentId == cid }
                            }
                        } else null
                        val statusMatch = when (f.selectedSubmissionFilter) {
                            "ALL" -> true
                            "PENDING" -> stuSub == null || stuSub.resolvedStatus == HomeworkSubmissionStatus.DRAFT
                            "SUBMITTED" -> stuSub?.resolvedStatus == HomeworkSubmissionStatus.SUBMITTED
                            "EVALUATED" -> stuSub?.resolvedStatus == HomeworkSubmissionStatus.COMPLETED || stuSub?.resolvedStatus == HomeworkSubmissionStatus.REVIEWED
                            "NEEDS_IMPROVEMENT" -> stuSub?.resolvedStatus == HomeworkSubmissionStatus.NEEDS_IMPROVEMENT
                            else -> hw.status.equals(f.selectedSubmissionFilter, ignoreCase = true)
                        }

                        yearMatch && classMatch && sectionMatch && subjectMatch && roleVisibility && dateMatch && statusMatch
                    }
                }

                val visibleSubmissions = when (userRole) {
                    UserRole.GUARDIAN -> activeChild?.studentId?.let { cid ->
                        scoped.submissions.filter { it.studentId == cid }
                    } ?: scoped.submissions
                    UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> scoped.submissions
                    else -> emptyList()
                }

                val q = f.materialSearchQuery.trim()
                val visibleMaterials = if (!isAuthorizedHomeworkRole) {
                    emptyList()
                } else {
                    scoped.materials.filter { mat ->
                        val yearMatch = activeYear.isBlank() || mat.academicYear == activeYear
                        val classMatch = when (userRole) {
                            UserRole.GUARDIAN -> activeChild?.className.isNullOrBlank() || mat.className == activeChild?.className
                            else -> f.selectedClass.isBlank() || mat.className == f.selectedClass
                        }
                        val subjectMatch = f.selectedSubjectCode.isBlank() || mat.subjectCode.equals(f.selectedSubjectCode, ignoreCase = true)
                        val chapterMatch = f.selectedChapterFilter.isBlank() || mat.chapterName == f.selectedChapterFilter
                        val typeMatch = f.selectedMaterialType == "ALL" || mat.materialType.equals(f.selectedMaterialType, ignoreCase = true)
                        val queryMatch = q.isEmpty() ||
                            mat.title.contains(q, ignoreCase = true) ||
                            mat.chapterName.contains(q, ignoreCase = true) ||
                            mat.topicName.contains(q, ignoreCase = true) ||
                            mat.subjectNameBn.contains(q, ignoreCase = true) ||
                            mat.subjectNameEn.contains(q, ignoreCase = true)
                        val publishMatch = when (userRole) {
                            UserRole.GUARDIAN -> mat.isPublished
                            UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> true
                            else -> false
                        }
                        yearMatch && classMatch && subjectMatch && chapterMatch && typeMatch && queryMatch && publishMatch
                    }
                }

                HomeworkUiState(
                    userRole = userRole,
                    profile = profile,
                    isLoading = false,
                    isSubmitting = m.isSubmitting,
                    isUploadingFile = m.isUploadingFile,
                    uploadProgressLabel = m.uploadProgressLabel,
                    feedbackMessage = m.feedbackMessage,
                    errorMessage = m.errorMessage,
                    lastOpenedFile = m.lastOpenedFile,
                    academicYears = years,
                    classes = base.classes,
                    sections = base.sections,
                    subjects = base.subjects,
                    students = base.students,
                    teachers = base.teachers,
                    teacherRecord = scoped.matchedTeacher,
                    authorizedTeacherClasses = scoped.authClasses,
                    authorizedTeacherSubjects = scoped.authSubjects,
                    matchedStudent = matchedStu,
                    guardianChildren = guardianKids,
                    selectedChildId = selectedChildId,
                    allAssignments = scoped.assignments,
                    visibleAssignments = visibleAssignments,
                    allSubmissions = scoped.submissions,
                    visibleSubmissions = visibleSubmissions,
                    allLearningMaterials = scoped.materials,
                    visibleLearningMaterials = visibleMaterials,
                    homeworkNotifications = scoped.notifications,
                    selectedYear = activeYear,
                    selectedClass = f.selectedClass,
                    selectedSection = f.selectedSection,
                    selectedSubjectCode = f.selectedSubjectCode,
                    selectedDateFilter = f.selectedDateFilter,
                    selectedSubmissionFilter = f.selectedSubmissionFilter,
                    materialSearchQuery = f.materialSearchQuery,
                    selectedMaterialType = f.selectedMaterialType,
                    selectedChapterFilter = f.selectedChapterFilter
                )
            }.catch { e ->
                val root = generateSequence(e) { it.cause }
                    .firstOrNull { it !is CancellationException }
                if (e is CancellationException && root == null) throw e
                val message = trStatic("হোমওয়ার্ক তথ্য লোড করতে সমস্যা হয়েছে", "Failed to load homework data")
                meta.update { it.copy(errorMessage = message) }
                _uiState.update { it.copy(isLoading = false, errorMessage = message) }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun selectYear(year: String) {
        filters.update { it.copy(selectedYear = year, selectedSection = "") }
    }

    fun selectClass(className: String) {
        filters.update { it.copy(selectedClass = className, selectedSection = "", selectedChapterFilter = "") }
    }

    fun selectSection(sectionName: String) {
        filters.update { it.copy(selectedSection = sectionName) }
    }

    fun selectSubject(subjectCode: String) {
        filters.update { it.copy(selectedSubjectCode = subjectCode, selectedChapterFilter = "") }
    }

    fun selectDateFilter(filter: HomeworkDateFilter) {
        filters.update { it.copy(selectedDateFilter = filter) }
    }

    fun selectSubmissionFilter(statusFilter: String) {
        filters.update { it.copy(selectedSubmissionFilter = statusFilter) }
    }

    fun updateMaterialSearchQuery(query: String) {
        filters.update { it.copy(materialSearchQuery = query) }
    }

    fun selectMaterialType(type: String) {
        filters.update { it.copy(selectedMaterialType = type) }
    }

    fun selectChapterFilter(chapter: String) {
        filters.update { it.copy(selectedChapterFilter = chapter) }
    }

    fun selectGuardianChild(studentId: String) {
        filters.update { it.copy(selectedChildId = studentId, selectedSubjectCode = "", selectedChapterFilter = "") }
    }

    fun clearMessages() {
        meta.update { it.copy(feedbackMessage = null, errorMessage = null, uploadProgressLabel = null) }
    }

    fun consumeOpenedFile() {
        meta.update { it.copy(lastOpenedFile = null) }
    }

    suspend fun inspectPickedUri(uri: Uri, scope: HomeworkFileScope): Result<LocalPickedFile> {
        val result = fileGateway.inspectPickedUri(uri, scope)
        result.onFailure { err ->
            meta.update {
                it.copy(errorMessage = err.message ?: trStatic("ফাইল নির্বাচন করা যায়নি।", "Could not select file."))
            }
        }
        return result
    }

    fun saveHomeworkAssignment(
        existingId: String,
        academicYear: String,
        className: String,
        sectionName: String,
        subject: SubjectRecord,
        chapterName: String,
        topicName: String,
        title: String,
        instructions: String,
        learningObjectives: String,
        evaluationCriteria: String,
        assignedDate: String,
        dueDate: String,
        dueTime: String,
        maxMarks: Double,
        allowResubmission: Boolean,
        notifyGuardians: Boolean,
        publishImmediately: Boolean,
        existingAttachments: List<HomeworkAttachment>,
        pendingFiles: List<LocalPickedFile>,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val state = _uiState.value
            val actorUid = profile.userId.ifBlank { state.teacherRecord?.teacherId.orEmpty() }
            val isTeacherRole = state.userRole == UserRole.CLASS_TEACHER || state.userRole == UserRole.SUBJECT_TEACHER
            if (isTeacherRole &&
                state.authorizedTeacherClasses.isNotEmpty() &&
                className !in state.authorizedTeacherClasses &&
                state.authorizedTeacherSubjects.isNotEmpty() &&
                subject.subjectCode !in state.authorizedTeacherSubjects
            ) {
                meta.update {
                    it.copy(
                        errorMessage = trStatic(
                            "আপনি কেবল নিজের নির্ধারিত শ্রেণি ও বিষয়েই হোমওয়ার্ক তৈরি করতে পারবেন।",
                            "You can only create homework for your assigned classes and subjects."
                        )
                    )
                }
                return@launch
            }

            val homeworkId = existingId.ifBlank {
                HomeworkIdFactory.assignmentId(
                    schoolCode = profile.schoolCode.ifBlank { "UD-101" },
                    academicYear = academicYear,
                    className = className,
                    sectionName = sectionName,
                    subjectCode = subject.subjectCode,
                    title = title,
                    dueDate = dueDate
                )
            }

            meta.update { it.copy(isSubmitting = true, isUploadingFile = pendingFiles.isNotEmpty(), errorMessage = null, feedbackMessage = null) }

            val uploaded = mutableListOf<HomeworkAttachment>()
            for ((index, picked) in pendingFiles.withIndex()) {
                meta.update {
                    it.copy(
                        uploadProgressLabel = trStatic(
                            "ফাইল আপলোড হচ্ছে (${index + 1}/${pendingFiles.size}): ${picked.fileName}",
                            "Uploading file (${index + 1}/${pendingFiles.size}): ${picked.fileName}"
                        )
                    )
                }
                val upRes = fileGateway.uploadAttachment(
                    localFile = picked,
                    scope = HomeworkFileScope.TEACHER_HOMEWORK,
                    schoolCode = profile.schoolCode.ifBlank { "UD-101" },
                    contextKey = className,
                    itemId = homeworkId,
                    uploadedByUid = actorUid
                )
                if (upRes.isFailure) {
                    meta.update {
                        it.copy(
                            isSubmitting = false,
                            isUploadingFile = false,
                            uploadProgressLabel = null,
                            errorMessage = upRes.exceptionOrNull()?.message
                                ?: trStatic("সংযুক্তি আপলোড ব্যর্থ হয়েছে।", "Attachment upload failed.")
                        )
                    }
                    return@launch
                }
                uploaded += upRes.getOrThrow()
            }

            val teacherId = state.teacherRecord?.teacherId ?: profile.studentOrStaffId.orEmpty()
            val teacherName = state.teacherRecord?.fullName ?: profile.fullName
            val assignment = HomeworkAssignmentRecord(
                id = existingId,
                schoolCode = profile.schoolCode.ifBlank { "UD-101" },
                academicYear = academicYear,
                className = className,
                sectionName = sectionName,
                subjectCode = subject.subjectCode,
                subjectNameBn = subject.subjectNameBn,
                subjectNameEn = subject.subjectNameEn,
                chapterName = chapterName,
                topicName = topicName,
                title = title,
                instructions = instructions,
                learningObjectives = learningObjectives,
                evaluationCriteria = evaluationCriteria,
                assignedDate = assignedDate,
                dueDate = dueDate,
                dueTime = dueTime,
                maxMarks = maxMarks,
                allowResubmission = allowResubmission,
                notifyGuardians = notifyGuardians,
                isVisibleToStudents = publishImmediately,
                status = if (publishImmediately) HomeworkAssignmentStatus.PUBLISHED.name else HomeworkAssignmentStatus.DRAFT.name,
                attachments = existingAttachments + uploaded,
                teacherId = teacherId,
                teacherUid = actorUid,
                teacherName = teacherName
            )

            val res = repository.saveHomeworkAssignment(assignment, actorUid)
            meta.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        isUploadingFile = false,
                        uploadProgressLabel = null,
                        feedbackMessage = if (publishImmediately) {
                            trStatic("হোমওয়ার্ক প্রকাশিত হয়েছে এবং বিজ্ঞপ্তি পাঠানো হয়েছে।", "Homework published and notifications sent.")
                        } else {
                            trStatic("হোমওয়ার্ক খসড়া হিসেবে সংরক্ষিত হয়েছে।", "Homework saved as draft.")
                        }
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        isUploadingFile = false,
                        uploadProgressLabel = null,
                        errorMessage = res.exceptionOrNull()?.message
                            ?: trStatic("হোমওয়ার্ক সংরক্ষণ করা যায়নি।", "Could not save homework.")
                    )
                }
            }
            if (res.isSuccess) onSuccess()
        }
    }

    fun cancelHomeworkAssignment(homeworkId: String, reason: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            meta.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.cancelHomeworkAssignment(homeworkId, reason, profile.userId)
            meta.update {
                if (res.isSuccess) {
                    it.copy(isSubmitting = false, feedbackMessage = trStatic("অ্যাসাইনমেন্ট বাতিল করা হয়েছে।", "Assignment cancelled."))
                } else {
                    it.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message ?: trStatic("বাতিল করা যায়নি।", "Could not cancel assignment."))
                }
            }
            if (res.isSuccess) onSuccess()
        }
    }

    fun saveOrSubmitStudentHomework(
        assignment: HomeworkAssignmentRecord,
        existingSubmission: HomeworkSubmissionRecord?,
        answerText: String,
        existingAttachments: List<HomeworkAttachment>,
        pendingFiles: List<LocalPickedFile>,
        submitNow: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val state = _uiState.value
            val stu = state.matchedStudent
            val studentId = stu?.studentId ?: profile.studentOrStaffId.orEmpty().ifBlank { profile.userId }
            val studentName = stu?.fullName ?: profile.fullName
            val actorUid = profile.userId.ifBlank { studentId }
            val submissionId = existingSubmission?.id?.ifBlank {
                HomeworkIdFactory.submissionId(assignment.id, studentId)
            } ?: HomeworkIdFactory.submissionId(assignment.id, studentId)

            meta.update { it.copy(isSubmitting = true, isUploadingFile = pendingFiles.isNotEmpty(), errorMessage = null, feedbackMessage = null) }

            val uploaded = mutableListOf<HomeworkAttachment>()
            for ((index, picked) in pendingFiles.withIndex()) {
                meta.update {
                    it.copy(
                        uploadProgressLabel = trStatic(
                            "উত্তরপত্র ফাইল আপলোড (${index + 1}/${pendingFiles.size}): ${picked.fileName}",
                            "Uploading submission file (${index + 1}/${pendingFiles.size}): ${picked.fileName}"
                        )
                    )
                }
                val upRes = fileGateway.uploadAttachment(
                    localFile = picked,
                    scope = HomeworkFileScope.STUDENT_SUBMISSION,
                    schoolCode = assignment.schoolCode.ifBlank { profile.schoolCode.ifBlank { "UD-101" } },
                    contextKey = assignment.id,
                    itemId = submissionId,
                    studentId = studentId,
                    teacherUid = assignment.teacherUid,
                    uploadedByUid = actorUid
                )
                if (upRes.isFailure) {
                    meta.update {
                        it.copy(
                            isSubmitting = false,
                            isUploadingFile = false,
                            uploadProgressLabel = null,
                            errorMessage = upRes.exceptionOrNull()?.message
                                ?: trStatic("ফাইল আপলোড ব্যর্থ হয়েছে (খসড়া অক্ষত আছে)।", "File upload failed (draft preserved).")
                        )
                    }
                    return@launch
                }
                uploaded += upRes.getOrThrow()
            }

            val draftRecord = (existingSubmission ?: HomeworkSubmissionRecord(
                id = submissionId,
                homeworkId = assignment.id,
                schoolCode = assignment.schoolCode.ifBlank { profile.schoolCode.ifBlank { "UD-101" } },
                academicYear = assignment.academicYear,
                className = assignment.className,
                sectionName = assignment.sectionName,
                subjectCode = assignment.subjectCode,
                subjectNameBn = assignment.subjectNameBn,
                homeworkTitle = assignment.title,
                teacherId = assignment.teacherId,
                teacherUid = assignment.teacherUid,
                studentId = studentId,
                studentUid = actorUid,
                studentName = studentName,
                rollNumber = stu?.rollNumber ?: 1,
                guardianName = stu?.guardianName.orEmpty(),
                guardianMobile = stu?.guardianMobile.orEmpty(),
                allowStudentResubmit = assignment.allowResubmission,
                maxMarks = assignment.maxMarks
            )).copy(
                answerText = answerText,
                attachments = existingAttachments + uploaded,
                maxMarks = assignment.maxMarks
            )

            val res = repository.saveOrSubmitStudentHomework(
                submission = draftRecord,
                submitNow = submitNow,
                assignmentAllowResubmission = assignment.allowResubmission,
                actorUid = actorUid
            )
            meta.update {
                if (res.isSuccess) {
                    val saved = res.getOrThrow()
                    it.copy(
                        isSubmitting = false,
                        isUploadingFile = false,
                        uploadProgressLabel = null,
                        feedbackMessage = if (submitNow) {
                            trStatic(
                                "সফলভাবে জমা হয়েছে (${saved.submittedAtText})।",
                                "Submitted successfully (${saved.submittedAtText})."
                            )
                        } else {
                            trStatic("খসড়া সংরক্ষিত হয়েছে।", "Draft saved.")
                        }
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        isUploadingFile = false,
                        uploadProgressLabel = null,
                        errorMessage = res.exceptionOrNull()?.message
                            ?: trStatic("উত্তরপত্র জমা দেওয়া যায়নি।", "Could not submit homework.")
                    )
                }
            }
            if (res.isSuccess) onSuccess()
        }
    }

    fun evaluateSubmission(
        submission: HomeworkSubmissionRecord,
        status: HomeworkSubmissionStatus,
        marksObtained: Double?,
        feedback: String,
        requestResubmission: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            meta.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.evaluateStudentSubmission(
                submission = submission,
                newStatus = status,
                marksObtained = marksObtained,
                feedback = feedback,
                requestResubmission = requestResubmission,
                actorUid = profile.userId,
                evaluatorName = profile.fullName
            )
            meta.update {
                if (res.isSuccess) {
                    it.copy(isSubmitting = false, feedbackMessage = trStatic("মূল্যায়ন ও মন্তব্য সফলভাবে সংরক্ষিত হয়েছে।", "Evaluation and feedback saved."))
                } else {
                    it.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message ?: trStatic("মূল্যায়ন সংরক্ষণ করা যায়নি।", "Could not save evaluation."))
                }
            }
            if (res.isSuccess) onSuccess()
        }
    }

    fun sendDeadlineAndGuardianReminders(assignment: HomeworkAssignmentRecord) {
        viewModelScope.launch {
            val state = _uiState.value
            meta.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            val res = repository.sendDeadlineAndPendingReminders(
                assignment = assignment,
                enrolledStudents = state.students,
                existingSubmissions = state.allSubmissions,
                actorUid = profile.userId
            )
            meta.update {
                if (res.isSuccess) {
                    val count = res.getOrDefault(0)
                    it.copy(
                        isSubmitting = false,
                        feedbackMessage = if (count > 0) {
                            trStatic(
                                "$count টি নতুন স্মারক ও অভিভাবক সতর্কতা পাঠানো হয়েছে।",
                                "$count reminder(s) and guardian alerts sent."
                            )
                        } else {
                            trStatic(
                                "সমস্ত প্রাসঙ্গিক স্মারক ইতিমধ্যে পাঠানো রয়েছে।",
                                "All relevant reminders have already been sent."
                            )
                        }
                    )
                } else {
                    it.copy(isSubmitting = false, errorMessage = res.exceptionOrNull()?.message ?: trStatic("স্মারক পাঠানো যায়নি।", "Could not send reminders."))
                }
            }
        }
    }

    fun saveLearningMaterial(
        existingId: String,
        academicYear: String,
        className: String,
        sectionName: String,
        subject: SubjectRecord,
        chapterName: String,
        topicName: String,
        title: String,
        description: String,
        materialType: LearningMaterialType,
        externalResourceUrl: String,
        isPublished: Boolean,
        existingAttachments: List<HomeworkAttachment>,
        pendingFiles: List<LocalPickedFile>,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val state = _uiState.value
            val actorUid = profile.userId.ifBlank { state.teacherRecord?.teacherId.orEmpty() }
            val materialId = existingId.ifBlank {
                HomeworkIdFactory.materialId(
                    schoolCode = profile.schoolCode.ifBlank { "UD-101" },
                    academicYear = academicYear,
                    className = className,
                    subjectCode = subject.subjectCode,
                    chapterName = chapterName,
                    title = title
                )
            }

            meta.update { it.copy(isSubmitting = true, isUploadingFile = pendingFiles.isNotEmpty(), errorMessage = null, feedbackMessage = null) }
            val uploaded = mutableListOf<HomeworkAttachment>()
            for ((index, picked) in pendingFiles.withIndex()) {
                meta.update {
                    it.copy(
                        uploadProgressLabel = trStatic(
                            "পাঠ উপকরণ আপলোড (${index + 1}/${pendingFiles.size}): ${picked.fileName}",
                            "Uploading material (${index + 1}/${pendingFiles.size}): ${picked.fileName}"
                        )
                    )
                }
                val upRes = fileGateway.uploadAttachment(
                    localFile = picked,
                    scope = HomeworkFileScope.LEARNING_MATERIAL,
                    schoolCode = profile.schoolCode.ifBlank { "UD-101" },
                    contextKey = className,
                    itemId = materialId,
                    uploadedByUid = actorUid
                )
                if (upRes.isFailure) {
                    meta.update {
                        it.copy(
                            isSubmitting = false,
                            isUploadingFile = false,
                            uploadProgressLabel = null,
                            errorMessage = upRes.exceptionOrNull()?.message
                                ?: trStatic("পাঠ উপকরণ আপলোড ব্যর্থ হয়েছে।", "Learning material upload failed.")
                        )
                    }
                    return@launch
                }
                uploaded += upRes.getOrThrow()
            }

            val teacherId = state.teacherRecord?.teacherId ?: profile.studentOrStaffId.orEmpty()
            val teacherName = state.teacherRecord?.fullName ?: profile.fullName
            val material = DigitalLearningMaterialRecord(
                id = existingId,
                schoolCode = profile.schoolCode.ifBlank { "UD-101" },
                academicYear = academicYear,
                className = className,
                sectionName = sectionName,
                subjectCode = subject.subjectCode,
                subjectNameBn = subject.subjectNameBn,
                subjectNameEn = subject.subjectNameEn,
                chapterName = chapterName,
                topicName = topicName,
                title = title,
                description = description,
                materialType = materialType.name,
                externalResourceUrl = externalResourceUrl,
                attachments = existingAttachments + uploaded,
                isPublished = isPublished,
                teacherId = teacherId,
                teacherUid = actorUid,
                teacherName = teacherName
            )

            val res = repository.saveLearningMaterial(material, actorUid)
            meta.update {
                if (res.isSuccess) {
                    it.copy(
                        isSubmitting = false,
                        isUploadingFile = false,
                        uploadProgressLabel = null,
                        feedbackMessage = trStatic(
                            "ডিজিটাল পাঠ উপকরণ সফলভাবে সংরক্ষিত হয়েছে।",
                            "Digital learning material saved successfully."
                        )
                    )
                } else {
                    it.copy(
                        isSubmitting = false,
                        isUploadingFile = false,
                        uploadProgressLabel = null,
                        errorMessage = res.exceptionOrNull()?.message
                            ?: trStatic("পাঠ উপকরণ সংরক্ষণ করা যায়নি।", "Could not save learning material.")
                    )
                }
            }
            if (res.isSuccess) onSuccess()
        }
    }

    fun deleteLearningMaterial(materialId: String) {
        viewModelScope.launch {
            val res = repository.deleteLearningMaterial(materialId, profile.userId)
            meta.update {
                if (res.isSuccess) {
                    it.copy(feedbackMessage = trStatic("পাঠ উপকরণ মুছে ফেলা হয়েছে।", "Learning material deleted."))
                } else {
                    it.copy(errorMessage = res.exceptionOrNull()?.message ?: trStatic("মুছে ফেলা যায়নি।", "Could not delete learning material."))
                }
            }
        }
    }

    fun openAttachment(attachment: HomeworkAttachment, materialIdForCount: String? = null) {
        viewModelScope.launch {
            meta.update {
                it.copy(
                    uploadProgressLabel = trStatic("ফাইল খোলা হচ্ছে: ${attachment.fileName}", "Opening file: ${attachment.fileName}"),
                    errorMessage = null
                )
            }
            val res = fileGateway.downloadOrOpenAttachment(attachment)
            if (res.isSuccess) {
                if (!materialIdForCount.isNullOrBlank()) {
                    repository.incrementMaterialDownload(materialIdForCount)
                }
                meta.update {
                    it.copy(
                        uploadProgressLabel = null,
                        lastOpenedFile = res.getOrThrow() to attachment.mimeType
                    )
                }
            } else {
                meta.update {
                    it.copy(
                        uploadProgressLabel = null,
                        errorMessage = res.exceptionOrNull()?.message ?: trStatic("ফাইল খোলা যায়নি।", "Could not open file.")
                    )
                }
            }
        }
    }

    fun openMaterialExternalLink(material: DigitalLearningMaterialRecord) {
        val urlErr = com.example.model.HomeworkAttachmentValidator.validateHttpsResourceUrl(material.externalResourceUrl)
        if (urlErr != null || material.externalResourceUrl.isBlank()) {
            meta.update { it.copy(errorMessage = urlErr ?: trStatic("লিংক পাওয়া যায়নি।", "Link not found.")) }
            return
        }
        viewModelScope.launch {
            repository.incrementMaterialDownload(material.id)
            meta.update {
                it.copy(lastOpenedFile = Uri.parse(material.externalResourceUrl.trim()) to "text/html")
            }
        }
    }

    class Factory(
        private val repository: HomeworkRepository,
        private val userRole: UserRole,
        private val profile: SchoolUserProfile,
        private val fileGateway: HomeworkFileGateway? = null,
        private val appContext: android.content.Context? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val gateway = fileGateway ?: if (appContext != null) {
                FirebaseHomeworkFileGateway(appContext.applicationContext)
            } else {
                NoOpHomeworkFileGateway()
            }
            return HomeworkViewModel(
                repository = repository,
                fileGateway = gateway,
                userRole = userRole,
                profile = profile
            ) as T
        }
    }
}

private data class BaseStructureTuple(
    val years: List<AcademicYearRecord>,
    val classes: List<ClassRecord>,
    val sections: List<SectionRecord>,
    val subjects: List<SubjectRecord>,
    val students: List<StudentRecord>,
    val teachers: List<TeacherRecord>
)

private data class RoleScopedTuple(
    val base: BaseStructureTuple,
    val matchedTeacher: TeacherRecord?,
    val authClasses: List<String>,
    val authSubjects: List<String>,
    val assignments: List<HomeworkAssignmentRecord>,
    val submissions: List<HomeworkSubmissionRecord>,
    val materials: List<DigitalLearningMaterialRecord>,
    val notifications: List<HomeworkNotificationRecord>
)

class UnconfiguredHomeworkRepository : HomeworkRepository {
    override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> = flowOf(emptyList())
    override fun getClassesFlow(): Flow<List<ClassRecord>> = flowOf(emptyList())
    override fun getSectionsFlow(): Flow<List<SectionRecord>> = flowOf(emptyList())
    override fun getSubjectsFlow(): Flow<List<SubjectRecord>> = flowOf(emptyList())
    override fun getStudentsFlow(): Flow<List<StudentRecord>> = flowOf(emptyList())
    override fun getTeachersFlow(): Flow<List<TeacherRecord>> = flowOf(emptyList())
    override fun observeHomeworkAssignments(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherRecordId: String
    ): Flow<List<HomeworkAssignmentRecord>> = flowOf(emptyList())

    override fun observeHomeworkSubmissions(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherRecordId: String
    ): Flow<List<HomeworkSubmissionRecord>> = flowOf(emptyList())

    override fun observeLearningMaterials(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherRecordId: String
    ): Flow<List<DigitalLearningMaterialRecord>> = flowOf(emptyList())

    override fun observeHomeworkNotifications(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<HomeworkNotificationRecord>> = flowOf(emptyList())

    override suspend fun saveHomeworkAssignment(assignment: HomeworkAssignmentRecord, actorUid: String): Result<String> =
        Result.failure(IllegalStateException(trStatic("Firebase সংযুক্ত নয়।", "Firebase is not connected.")))

    override suspend fun cancelHomeworkAssignment(homeworkId: String, reason: String, actorUid: String): Result<Unit> =
        Result.failure(IllegalStateException(trStatic("Firebase সংযুক্ত নয়।", "Firebase is not connected.")))

    override suspend fun saveOrSubmitStudentHomework(
        submission: HomeworkSubmissionRecord,
        submitNow: Boolean,
        assignmentAllowResubmission: Boolean,
        actorUid: String
    ): Result<HomeworkSubmissionRecord> = Result.failure(
        IllegalStateException(trStatic("Firebase সংযুক্ত নয়।", "Firebase is not connected."))
    )

    override suspend fun evaluateStudentSubmission(
        submission: HomeworkSubmissionRecord,
        newStatus: HomeworkSubmissionStatus,
        marksObtained: Double?,
        feedback: String,
        requestResubmission: Boolean,
        actorUid: String,
        evaluatorName: String
    ): Result<Unit> = Result.failure(
        IllegalStateException(trStatic("Firebase সংযুক্ত নয়।", "Firebase is not connected."))
    )

    override suspend fun sendDeadlineAndPendingReminders(
        assignment: HomeworkAssignmentRecord,
        enrolledStudents: List<StudentRecord>,
        existingSubmissions: List<HomeworkSubmissionRecord>,
        actorUid: String
    ): Result<Int> = Result.failure(
        IllegalStateException(trStatic("Firebase সংযুক্ত নয়।", "Firebase is not connected."))
    )

    override suspend fun saveLearningMaterial(material: DigitalLearningMaterialRecord, actorUid: String): Result<String> =
        Result.failure(IllegalStateException(trStatic("Firebase সংযুক্ত নয়।", "Firebase is not connected.")))

    override suspend fun deleteLearningMaterial(materialId: String, actorUid: String): Result<Unit> =
        Result.failure(IllegalStateException(trStatic("Firebase সংযুক্ত নয়।", "Firebase is not connected.")))

    override suspend fun incrementMaterialDownload(materialId: String): Result<Unit> = Result.success(Unit)
}
