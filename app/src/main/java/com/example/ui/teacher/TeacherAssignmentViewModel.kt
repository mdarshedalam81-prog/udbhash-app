package com.example.ui.teacher

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicRepository
import com.example.data.DuplicateClassTeacherException
import com.example.data.FirebaseAcademicRepository
import com.example.data.FirebaseTeacherAssignmentRepository
import com.example.data.FirebaseTeacherRepository
import com.example.data.TeacherAssignmentRepository
import com.example.data.TeacherRepository
import com.example.data.UnconfiguredAcademicRepository
import com.example.data.UnconfiguredTeacherAssignmentRepository
import com.example.data.UnconfiguredTeacherRepository
import com.example.model.AssignmentStatus
import com.example.model.ClassRecord
import com.example.model.ClassTeacherAssignment
import com.example.model.ClassTeacherDisplayItem
import com.example.model.SchoolAcademicCatalog
import com.example.model.SchoolClassOption
import com.example.model.SchoolSubjectOption
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.SubjectRecord
import com.example.model.SubjectTeacherAssignment
import com.example.model.SubjectTeacherDisplayItem
import com.example.model.TeacherRecord
import com.example.security.UdbhashPermissionEvaluator
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeacherAssignmentUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null,
    val canManageAssignments: Boolean = false,
    val canViewTeacherContact: Boolean = false,
    val teachers: List<TeacherRecord> = emptyList(),
    val classOptions: List<SchoolClassOption> = SchoolAcademicCatalog.defaultClasses,
    val subjectOptions: List<SchoolSubjectOption> = SchoolAcademicCatalog.defaultSubjects,
    val allClassTeachers: List<ClassTeacherDisplayItem> = emptyList(),
    val filteredClassTeachers: List<ClassTeacherDisplayItem> = emptyList(),
    val allSubjectTeachers: List<SubjectTeacherDisplayItem> = emptyList(),
    val filteredSubjectTeachers: List<SubjectTeacherDisplayItem> = emptyList(),
    val classTeacherSearchQuery: String = "",
    val classTeacherClassFilter: String = "ALL",
    val subjectTeacherSearchQuery: String = "",
    val subjectTeacherClassFilter: String = "ALL",
    val subjectTeacherSubjectFilter: String = "ALL"
)

class TeacherAssignmentViewModel(
    private val assignmentRepository: TeacherAssignmentRepository,
    private val teacherRepository: TeacherRepository,
    private val academicRepository: AcademicRepository,
    private val profile: SchoolUserProfile?
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TeacherAssignmentUiState(
            canManageAssignments = UdbhashPermissionEvaluator.canManageTeacherAssignments(profile),
            canViewTeacherContact = UdbhashPermissionEvaluator.canViewTeacherContactInfo(profile)
        )
    )
    val uiState: StateFlow<TeacherAssignmentUiState> = _uiState.asStateFlow()

    private val classSearchFlow = MutableStateFlow("")
    private val classFilterFlow = MutableStateFlow("ALL")
    private val subjectSearchFlow = MutableStateFlow("")
    private val subjectClassFilterFlow = MutableStateFlow("ALL")
    private val subjectNameFilterFlow = MutableStateFlow("ALL")

    private var observerJob: Job? = null

    init {
        startObserving()
    }

    fun retry() {
        startObserving()
    }

    private fun startObserving() {
        observerJob?.cancel()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val teachersSafeFlow = teacherRepository.getTeachersFlow()
            .catch { emit(emptyList()) }
        val classesSafeFlow = academicRepository.getClassesFlow()
            .catch { emit(emptyList()) }
        val sectionsSafeFlow = academicRepository.getSectionsFlow()
            .catch { emit(emptyList()) }
        val subjectsSafeFlow = academicRepository.getSubjectsFlow()
            .catch { emit(emptyList()) }

        val academicBundleFlow = combine(classesSafeFlow, sectionsSafeFlow, subjectsSafeFlow) { cls, sec, sub ->
            Triple(cls, sec, sub)
        }
        val filterBundleFlow = combine(
            classSearchFlow,
            classFilterFlow,
            subjectSearchFlow,
            subjectClassFilterFlow,
            subjectNameFilterFlow
        ) { cSearch, cClass, sSearch, sClass, sSubject ->
            FilterParams(cSearch, cClass, sSearch, sClass, sSubject)
        }

        observerJob = viewModelScope.launch {
            combine(
                assignmentRepository.observeClassTeacherAssignments(),
                assignmentRepository.observeSubjectTeacherAssignments(),
                teachersSafeFlow,
                academicBundleFlow,
                filterBundleFlow
            ) { classAssignments, subjectAssignments, teachers, academicTriple, filters ->
                val teacherByKey = buildTeacherLookup(teachers)
                val classOptions = mergeClassOptions(academicTriple.first, academicTriple.second)
                val subjectOptions = mergeSubjectOptions(academicTriple.third)
                val showContact = UdbhashPermissionEvaluator.canViewTeacherContactInfo(profile)

                val allClassItems = classAssignments.map { assignment ->
                    val matchedTeacher = resolveTeacher(teacherByKey, assignment.teacherId, assignment.teacherName)
                    ClassTeacherDisplayItem(
                        assignment = assignment,
                        teacher = matchedTeacher,
                        resolvedName = matchedTeacher?.fullName?.takeIf { it.isNotBlank() } ?: assignment.teacherName,
                        resolvedPhotoUrl = matchedTeacher?.photoUrl?.takeIf { it.isNotBlank() },
                        resolvedDesignation = matchedTeacher?.designation?.takeIf { it.isNotBlank() }
                            ?: trStatic("শ্রেণি শিক্ষক", "Class Teacher"),
                        resolvedMobile = if (showContact) matchedTeacher?.mobileNumber?.takeIf { it.isNotBlank() } else null
                    )
                }

                val filteredClassItems = allClassItems.filter { item ->
                    val q = filters.classSearch.trim()
                    val matchesSearch = q.isBlank() ||
                        item.resolvedName.contains(q, ignoreCase = true) ||
                        item.assignment.teacherId.contains(q, ignoreCase = true) ||
                        item.assignment.className.contains(q, ignoreCase = true) ||
                        item.assignment.section.contains(q, ignoreCase = true)

                    val fClass = filters.classFilter
                    val matchesClass = fClass == "ALL" ||
                        item.assignment.classId.equals(fClass, ignoreCase = true) ||
                        SchoolAcademicCatalog.canonicalClassId(item.assignment.classId) == SchoolAcademicCatalog.canonicalClassId(fClass) ||
                        item.assignment.className.equals(fClass, ignoreCase = true)

                    matchesSearch && matchesClass
                }

                val allSubjectItems = subjectAssignments.map { assignment ->
                    val matchedTeacher = resolveTeacher(teacherByKey, assignment.teacherId, assignment.teacherName)
                    SubjectTeacherDisplayItem(
                        assignment = assignment,
                        teacher = matchedTeacher,
                        resolvedName = matchedTeacher?.fullName?.takeIf { it.isNotBlank() } ?: assignment.teacherName,
                        resolvedPhotoUrl = matchedTeacher?.photoUrl?.takeIf { it.isNotBlank() },
                        resolvedDesignation = matchedTeacher?.designation?.takeIf { it.isNotBlank() }
                            ?: trStatic("বিষয় শিক্ষক", "Subject Teacher"),
                        resolvedMobile = if (showContact) matchedTeacher?.mobileNumber?.takeIf { it.isNotBlank() } else null
                    )
                }

                val filteredSubjectItems = allSubjectItems.filter { item ->
                    val q = filters.subjectSearch.trim()
                    val matchesSearch = q.isBlank() ||
                        item.resolvedName.contains(q, ignoreCase = true) ||
                        item.assignment.teacherId.contains(q, ignoreCase = true) ||
                        item.assignment.subjectName.contains(q, ignoreCase = true) ||
                        item.assignment.section.contains(q, ignoreCase = true)

                    val fClass = filters.subjectClassFilter
                    val matchesClass = fClass == "ALL" ||
                        item.assignment.classIds.any { cid ->
                            cid.equals(fClass, ignoreCase = true) ||
                                SchoolAcademicCatalog.canonicalClassId(cid) == SchoolAcademicCatalog.canonicalClassId(fClass)
                        }

                    val fSub = filters.subjectNameFilter
                    val matchesSubject = fSub == "ALL" ||
                        item.assignment.subjectId.equals(fSub, ignoreCase = true) ||
                        item.assignment.subjectName.equals(fSub, ignoreCase = true)

                    matchesSearch && matchesClass && matchesSubject
                }

                _uiState.value.copy(
                    isLoading = false,
                    errorMessage = null,
                    teachers = teachers.filter { !it.employmentStatus.equals("DEACTIVATED", ignoreCase = true) },
                    classOptions = classOptions,
                    subjectOptions = subjectOptions,
                    allClassTeachers = allClassItems,
                    filteredClassTeachers = filteredClassItems,
                    allSubjectTeachers = allSubjectItems,
                    filteredSubjectTeachers = filteredSubjectItems,
                    classTeacherSearchQuery = filters.classSearch,
                    classTeacherClassFilter = filters.classFilter,
                    subjectTeacherSearchQuery = filters.subjectSearch,
                    subjectTeacherClassFilter = filters.subjectClassFilter,
                    subjectTeacherSubjectFilter = filters.subjectNameFilter
                )
            }
                .catch { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.localizedMessage ?: trStatic(
                                "তথ্য লোড করতে সমস্যা হয়েছে।",
                                "Failed to load teacher assignment records."
                            )
                        )
                    }
                }
                .collect { updated ->
                    _uiState.value = updated
                }
        }
    }

    fun setClassTeacherSearch(query: String) {
        classSearchFlow.value = query
    }

    fun setClassTeacherClassFilter(classId: String) {
        classFilterFlow.value = classId
    }

    fun setSubjectTeacherSearch(query: String) {
        subjectSearchFlow.value = query
    }

    fun setSubjectClassFilter(classId: String) {
        subjectClassFilterFlow.value = classId
    }

    fun setSubjectNameFilter(subjectIdOrName: String) {
        subjectNameFilterFlow.value = subjectIdOrName
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun saveClassTeacherAssignment(
        existingId: String = "",
        teacher: TeacherRecord,
        classOption: SchoolClassOption,
        section: String,
        status: AssignmentStatus,
        allowMultipleActive: Boolean = false,
        onSuccess: () -> Unit = {},
        onDuplicateConflict: (String) -> Unit = {}
    ) {
        if (!UdbhashPermissionEvaluator.canManageTeacherAssignments(profile)) {
            _uiState.update {
                it.copy(
                    feedbackMessage = trStatic(
                        "শুধুমাত্র অ্যাডমিন শ্রেণি শিক্ষক নির্ধারণ বা পরিবর্তন করতে পারবেন।",
                        "Only Admin can create or update class teacher assignments."
                    )
                )
            }
            return
        }

        val effectiveTeacherId = teacher.teacherId.ifBlank { teacher.id }
        val assignment = ClassTeacherAssignment(
            id = existingId,
            teacherId = effectiveTeacherId,
            teacherName = teacher.fullName,
            classId = classOption.classId,
            className = classOption.nameBn,
            section = section.trim(),
            status = status.name
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, feedbackMessage = null) }
            val result = assignmentRepository.saveClassTeacherAssignment(
                assignment = assignment,
                allowMultipleActive = allowMultipleActive
            )
            _uiState.update { it.copy(isSaving = false) }
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        feedbackMessage = if (existingId.isBlank()) {
                            trStatic("শ্রেণি শিক্ষক সফলভাবে নিযুক্ত করা হয়েছে।", "Class teacher assigned successfully.")
                        } else {
                            trStatic("শ্রেণি শিক্ষকের তথ্য হালনাগাদ হয়েছে।", "Class teacher assignment updated.")
                        }
                    )
                }
                onSuccess()
            } else {
                val err = result.exceptionOrNull()
                if (err is DuplicateClassTeacherException) {
                    onDuplicateConflict(err.message ?: "")
                } else {
                    _uiState.update {
                        it.copy(
                            feedbackMessage = trStatic(
                                "সংরক্ষণ ব্যর্থ হয়েছে: ${err?.message ?: ""}",
                                "Failed to save assignment: ${err?.message ?: ""}"
                            )
                        )
                    }
                }
            }
        }
    }

    fun deleteClassTeacherAssignment(assignmentId: String) {
        if (!UdbhashPermissionEvaluator.canManageTeacherAssignments(profile)) {
            _uiState.update {
                it.copy(
                    feedbackMessage = trStatic(
                        "শুধুমাত্র অ্যাডমিন শ্রেণি শিক্ষক পদায়ন মুছে ফেলতে পারবেন।",
                        "Only Admin can delete class teacher assignments."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = assignmentRepository.deleteClassTeacherAssignment(assignmentId)
            _uiState.update {
                it.copy(
                    isSaving = false,
                    feedbackMessage = if (result.isSuccess) {
                        trStatic("শ্রেণি শিক্ষক পদায়ন মুছে ফেলা হয়েছে।", "Class teacher assignment removed.")
                    } else {
                        trStatic(
                            "মুছে ফেলতে ব্যর্থ: ${result.exceptionOrNull()?.message ?: ""}",
                            "Delete failed: ${result.exceptionOrNull()?.message ?: ""}"
                        )
                    }
                )
            }
        }
    }

    fun saveSubjectTeacherAssignment(
        existingId: String = "",
        teacher: TeacherRecord,
        subject: SchoolSubjectOption,
        selectedClassIds: List<String>,
        section: String,
        status: AssignmentStatus,
        onSuccess: () -> Unit = {}
    ) {
        if (!UdbhashPermissionEvaluator.canManageTeacherAssignments(profile)) {
            _uiState.update {
                it.copy(
                    feedbackMessage = trStatic(
                        "শুধুমাত্র অ্যাডমিন বিষয় শিক্ষক নির্ধারণ বা পরিবর্তন করতে পারবেন।",
                        "Only Admin can create or update subject teacher assignments."
                    )
                )
            }
            return
        }

        val effectiveTeacherId = teacher.teacherId.ifBlank { teacher.id }
        val assignment = SubjectTeacherAssignment(
            id = existingId,
            teacherId = effectiveTeacherId,
            teacherName = teacher.fullName,
            subjectId = subject.subjectId,
            subjectName = subject.nameBn,
            classIds = selectedClassIds.distinct(),
            section = section.trim(),
            status = status.name
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, feedbackMessage = null) }
            val result = assignmentRepository.saveSubjectTeacherAssignment(assignment)
            _uiState.update { it.copy(isSaving = false) }
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        feedbackMessage = if (existingId.isBlank()) {
                            trStatic("বিষয় শিক্ষক সফলভাবে নিযুক্ত করা হয়েছে।", "Subject teacher assigned successfully.")
                        } else {
                            trStatic("বিষয় শিক্ষকের তথ্য হালনাগাদ হয়েছে।", "Subject teacher assignment updated.")
                        }
                    )
                }
                onSuccess()
            } else {
                _uiState.update {
                    it.copy(
                        feedbackMessage = trStatic(
                            "সংরক্ষণ ব্যর্থ হয়েছে: ${result.exceptionOrNull()?.message ?: ""}",
                            "Failed to save assignment: ${result.exceptionOrNull()?.message ?: ""}"
                        )
                    )
                }
            }
        }
    }

    fun deleteSubjectTeacherAssignment(assignmentId: String) {
        if (!UdbhashPermissionEvaluator.canManageTeacherAssignments(profile)) {
            _uiState.update {
                it.copy(
                    feedbackMessage = trStatic(
                        "শুধুমাত্র অ্যাডমিন বিষয় শিক্ষক পদায়ন মুছে ফেলতে পারবেন।",
                        "Only Admin can delete subject teacher assignments."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = assignmentRepository.deleteSubjectTeacherAssignment(assignmentId)
            _uiState.update {
                it.copy(
                    isSaving = false,
                    feedbackMessage = if (result.isSuccess) {
                        trStatic("বিষয় শিক্ষক পদায়ন মুছে ফেলা হয়েছে।", "Subject teacher assignment removed.")
                    } else {
                        trStatic(
                            "মুছে ফেলতে ব্যর্থ: ${result.exceptionOrNull()?.message ?: ""}",
                            "Delete failed: ${result.exceptionOrNull()?.message ?: ""}"
                        )
                    }
                )
            }
        }
    }

    private fun buildTeacherLookup(teachers: List<TeacherRecord>): Map<String, TeacherRecord> {
        val map = mutableMapOf<String, TeacherRecord>()
        teachers.forEach { t ->
            if (t.teacherId.isNotBlank()) map[t.teacherId.trim().lowercase()] = t
            if (t.id.isNotBlank()) map[t.id.trim().lowercase()] = t
        }
        return map
    }

    private fun resolveTeacher(
        lookup: Map<String, TeacherRecord>,
        teacherId: String,
        teacherName: String
    ): TeacherRecord? {
        val byId = lookup[teacherId.trim().lowercase()]
        if (byId != null) return byId
        val cleanName = teacherName.trim()
        if (cleanName.isBlank()) return null
        return lookup.values.firstOrNull { it.fullName.trim().equals(cleanName, ignoreCase = true) }
    }

    private fun mergeClassOptions(
        dynamicClasses: List<ClassRecord>,
        dynamicSections: List<SectionRecord>
    ): List<SchoolClassOption> {
        val merged = linkedMapOf<String, SchoolClassOption>()
        SchoolAcademicCatalog.defaultClasses.forEach { option ->
            merged[option.classId] = option
        }
        dynamicClasses.filter { !it.status.equals("ARCHIVED", ignoreCase = true) }.forEach { cls ->
            val canonicalId = SchoolAcademicCatalog.canonicalClassId(cls.id.ifBlank { cls.className })
            val existing = merged[canonicalId]
            val matchingSections = dynamicSections
                .filter {
                    it.classId.equals(cls.id, ignoreCase = true) ||
                        SchoolAcademicCatalog.canonicalClassId(it.classId) == canonicalId
                }
                .map { it.sectionName.trim() }
                .filter { it.isNotBlank() }

            if (existing != null) {
                merged[canonicalId] = existing.copy(
                    sections = (existing.sections + matchingSections).distinct()
                )
            } else {
                merged[canonicalId] = SchoolClassOption(
                    classId = cls.id.ifBlank { canonicalId },
                    nameBn = cls.className,
                    nameEn = cls.className,
                    sections = (matchingSections + listOf("শাখা ক", "শাখা খ", "শাখা গ")).distinct()
                )
            }
        }
        return merged.values.toList()
    }

    private fun mergeSubjectOptions(dynamicSubjects: List<SubjectRecord>): List<SchoolSubjectOption> {
        val merged = linkedMapOf<String, SchoolSubjectOption>()
        SchoolAcademicCatalog.defaultSubjects.forEach { option ->
            merged[option.nameBn.trim()] = option
        }
        dynamicSubjects.forEach { sub ->
            val bn = sub.subjectNameBn.ifBlank { sub.subjectNameEn }.trim()
            val en = sub.subjectNameEn.ifBlank { sub.subjectNameBn }.trim()
            if (bn.isNotBlank() && !merged.containsKey(bn)) {
                merged[bn] = SchoolSubjectOption(
                    subjectId = sub.subjectCode.ifBlank { sub.id }.ifBlank { bn },
                    nameBn = bn,
                    nameEn = en
                )
            }
        }
        return merged.values.toList()
    }

    private data class FilterParams(
        val classSearch: String,
        val classFilter: String,
        val subjectSearch: String,
        val subjectClassFilter: String,
        val subjectNameFilter: String
    )

    class Factory(
        private val assignmentRepository: TeacherAssignmentRepository,
        private val teacherRepository: TeacherRepository,
        private val academicRepository: AcademicRepository,
        private val profile: SchoolUserProfile?
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherAssignmentViewModel(
                assignmentRepository = assignmentRepository,
                teacherRepository = teacherRepository,
                academicRepository = academicRepository,
                profile = profile
            ) as T
        }

        companion object {
            fun forContext(context: Context, profile: SchoolUserProfile?): Factory {
                val appContext = context.applicationContext
                val hasFirebase = FirebaseApp.getApps(appContext).isNotEmpty()
                return if (hasFirebase) {
                    Factory(
                        assignmentRepository = FirebaseTeacherAssignmentRepository(appContext),
                        teacherRepository = FirebaseTeacherRepository(appContext),
                        academicRepository = FirebaseAcademicRepository(appContext),
                        profile = profile
                    )
                } else {
                    Factory(
                        assignmentRepository = UnconfiguredTeacherAssignmentRepository(),
                        teacherRepository = UnconfiguredTeacherRepository(),
                        academicRepository = UnconfiguredAcademicRepository(),
                        profile = profile
                    )
                }
            }
        }
    }
}
