package com.example.ui.routine

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseRoutineCalendarRepository
import com.example.data.RoutineCalendarRepository
import com.example.model.AcademicYearRecord
import com.example.model.CalendarEventCategory
import com.example.model.CalendarEventRecord
import com.example.model.ClassRecord
import com.example.model.RoutineCalendarNotification
import com.example.model.RoutineConflictDetector
import com.example.model.RoutineConflictResult
import com.example.model.RoutineNotificationType
import com.example.model.RoutineSlotRecord
import com.example.model.RoutineStatus
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.StudentRecord
import com.example.model.SubjectRecord
import com.example.model.TeacherRecord
import com.example.model.UdbhashRoutineScheduleConstants
import com.example.model.UserRole
import com.example.ui.theme.localizeClassStatic
import com.example.ui.theme.localizeSectionStatic
import com.example.ui.theme.trStatic
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoutineCalendarUiState(
    val userRole: UserRole = UserRole.STUDENT,
    val profile: SchoolUserProfile = SchoolUserProfile(),
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val isExportingPdf: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null,
    val isErrorFeedback: Boolean = false,
    val lastExportedPdf: PdfExportResult? = null,

    // Raw streams
    val allRoutines: List<RoutineSlotRecord> = emptyList(),
    val allEvents: List<CalendarEventRecord> = emptyList(),
    val allNotifications: List<RoutineCalendarNotification> = emptyList(),
    val academicYears: List<AcademicYearRecord> = emptyList(),
    val classes: List<ClassRecord> = emptyList(),
    val sections: List<SectionRecord> = emptyList(),
    val subjects: List<SubjectRecord> = emptyList(),
    val teachers: List<TeacherRecord> = emptyList(),
    val students: List<StudentRecord> = emptyList(),

    // Admin filters
    val selectedAcademicYear: String = "2026",
    val selectedClassName: String = "শ্রেণি ১০",
    val selectedSectionName: String = "শাখা ক",
    val selectedWeekdayFilter: String = "ALL",
    val selectedCalendarCategory: CalendarEventCategory? = null,

    // Guardian multi-child selector
    val linkedChildren: List<StudentRecord> = emptyList(),
    val selectedChildIndex: Int = 0,

    // Student enrollment
    val enrolledStudent: StudentRecord? = null,

    // Computed role-scoped outputs
    val scopedRoutines: List<RoutineSlotRecord> = emptyList(),
    val todayClasses: List<RoutineSlotRecord> = emptyList(),
    val upcomingClasses: List<RoutineSlotRecord> = emptyList(),
    val currentWeekdayBn: String = "রবিবার",
    val isFridayHoliday: Boolean = false,
    val filteredEvents: List<CalendarEventRecord> = emptyList(),
    val upcomingImportantEvents: List<CalendarEventRecord> = emptyList(),
    val scopedNotifications: List<RoutineCalendarNotification> = emptyList(),

    // Editor state
    val editingSlot: RoutineSlotRecord? = null,
    val liveConflictCheck: RoutineConflictResult = RoutineConflictResult()
) {
    val isAdmin: Boolean
        get() = userRole == UserRole.SCHOOL_ADMIN || userRole == UserRole.SUPER_ADMIN

    val canManageRoutines: Boolean
        get() = isAdmin

    val canManageCalendar: Boolean
        get() = isAdmin

    val canViewRoutines: Boolean
        get() = userRole != UserRole.STAFF

    val selectedChild: StudentRecord?
        get() = linkedChildren.getOrNull(selectedChildIndex) ?: linkedChildren.firstOrNull()

    val draftSlotCountInScope: Int
        get() = scopedRoutines.count { it.resolvedStatus == RoutineStatus.DRAFT }
}

class RoutineCalendarViewModel(
    private val repository: RoutineCalendarRepository,
    private val userRole: UserRole,
    private val profile: SchoolUserProfile,
    private val pdfExporter: RoutinePdfExporter = AndroidRoutinePdfExporter(),
    private val currentWeekdayProvider: () -> String = { UdbhashRoutineScheduleConstants.currentWeekdayBn() },
    private val currentTimeMinutesProvider: () -> Int = {
        val cal = Calendar.getInstance()
        cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    },
    private val currentTimeMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val isAdminViewer = userRole == UserRole.SCHOOL_ADMIN || userRole == UserRole.SUPER_ADMIN

    private val _selectedAcademicYear = MutableStateFlow("2026")
    private val _selectedClassName = MutableStateFlow("শ্রেণি ১০")
    private val _selectedSectionName = MutableStateFlow("শাখা ক")
    private val _selectedWeekdayFilter = MutableStateFlow("ALL")
    private val _selectedCalendarCategory = MutableStateFlow<CalendarEventCategory?>(null)
    private val _selectedChildIndex = MutableStateFlow(0)

    private val _transientState = MutableStateFlow(
        RoutineCalendarUiState(
            userRole = userRole,
            profile = profile,
            isLoading = true
        )
    )

    private val _uiState = MutableStateFlow(
        RoutineCalendarUiState(
            userRole = userRole,
            profile = profile,
            isLoading = true
        )
    )
    val uiState: StateFlow<RoutineCalendarUiState> = _uiState.asStateFlow()

    init {
        observeAllStreams()
    }

    private data class CoreStreams(
        val routines: List<RoutineSlotRecord>,
        val events: List<CalendarEventRecord>,
        val notifications: List<RoutineCalendarNotification>,
        val years: List<AcademicYearRecord>,
        val classes: List<ClassRecord>
    )

    private data class SecondaryStreams(
        val sections: List<SectionRecord>,
        val subjects: List<SubjectRecord>,
        val teachers: List<TeacherRecord>,
        val students: List<StudentRecord>
    )

    private data class FilterSelections(
        val academicYear: String,
        val className: String,
        val sectionName: String,
        val weekdayFilter: String,
        val calendarCategory: CalendarEventCategory?,
        val childIndex: Int
    )

    private fun observeAllStreams() {
        viewModelScope.launch {
            val coreFlow = combine(
                repository.getRoutinesFlow(includeDrafts = isAdminViewer),
                repository.getCalendarEventsFlow(),
                repository.getNotificationsFlow(userRole.name, isAdminViewer),
                repository.getAcademicYearsFlow(),
                repository.getClassesFlow()
            ) { routines, events, notifications, years, classes ->
                CoreStreams(routines, events, notifications, years, classes)
            }.catch { error ->
                _transientState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: trStatic(
                            "রুটিন ও ক্যালেন্ডার তথ্য লোড করা যায়নি।",
                            "Failed to load routine and calendar data."
                        )
                    )
                }
            }

            val secondaryFlow = combine(
                repository.getSectionsFlow(),
                repository.getSubjectsFlow(),
                repository.getTeachersFlow(),
                repository.getStudentsFlow()
            ) { sections, subjects, teachers, students ->
                SecondaryStreams(sections, subjects, teachers, students)
            }

            val filterFlow = combine(
                _selectedAcademicYear,
                _selectedClassName,
                _selectedSectionName,
                _selectedWeekdayFilter,
                _selectedCalendarCategory
            ) { year, cls, sec, day, cat ->
                FilterSelections(year, cls, sec, day, cat, _selectedChildIndex.value)
            }

            combine(
                coreFlow,
                secondaryFlow,
                filterFlow,
                _selectedChildIndex,
                _transientState
            ) { core, sec, filters, childIdx, transient ->
                buildUiState(
                    core = core,
                    sec = sec,
                    filters = filters.copy(childIndex = childIdx),
                    transient = transient
                )
            }.collect { computed ->
                _uiState.value = computed
            }
        }
    }

    private fun buildUiState(
        core: CoreStreams,
        sec: SecondaryStreams,
        filters: FilterSelections,
        transient: RoutineCalendarUiState
    ): RoutineCalendarUiState {
        val activeYearFromDb = core.years.firstOrNull { it.isActive }?.yearName
        val effectiveYear = if (filters.academicYear == "2026" && !activeYearFromDb.isNullOrBlank()) {
            activeYearFromDb
        } else {
            filters.academicYear
        }

        // Resolve Student enrollment & Guardian linked children
        val enrolledStudent = if (userRole == UserRole.STUDENT) {
            sec.students.firstOrNull { st ->
                (profile.studentOrStaffId?.isNotBlank() == true &&
                    st.studentId.equals(profile.studentOrStaffId, ignoreCase = true)) ||
                    (profile.fullName.isNotBlank() &&
                        st.fullName.equals(profile.fullName, ignoreCase = true))
            }
        } else null

        val linkedChildren = if (userRole == UserRole.GUARDIAN) {
            sec.students.filter { st ->
                (profile.mobileNumber.isNotBlank() &&
                    st.guardianMobile.equals(profile.mobileNumber, ignoreCase = true)) ||
                    (profile.fullName.isNotBlank() &&
                        st.guardianName.equals(profile.fullName, ignoreCase = true))
            }
        } else emptyList()

        val safeChildIndex = filters.childIndex.coerceIn(0, (linkedChildren.size - 1).coerceAtLeast(0))
        val selectedChild = linkedChildren.getOrNull(safeChildIndex)

        // Role-based routine scoping
        val roleBaseRoutines: List<RoutineSlotRecord> = when (userRole) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> {
                core.routines.filter { rt ->
                    rt.academicYear.equals(effectiveYear, ignoreCase = true) &&
                        (filters.className == "ALL" || rt.className.equals(filters.className, ignoreCase = true)) &&
                        (filters.sectionName == "ALL" || rt.sectionName.equals(filters.sectionName, ignoreCase = true))
                }
            }

            UserRole.TEACHER -> {
                core.routines.filter { rt ->
                    rt.resolvedStatus == RoutineStatus.PUBLISHED &&
                        !rt.isBreakPeriod &&
                        (
                            (profile.studentOrStaffId?.isNotBlank() == true &&
                                rt.teacherId.equals(profile.studentOrStaffId, ignoreCase = true)) ||
                                (profile.userId.isNotBlank() &&
                                    rt.teacherId.equals(profile.userId, ignoreCase = true)) ||
                                (profile.fullName.isNotBlank() &&
                                    rt.teacherName.equals(profile.fullName, ignoreCase = true))
                            )
                }
            }

            UserRole.STUDENT -> {
                if (enrolledStudent == null) {
                    emptyList()
                } else {
                    core.routines.filter { rt ->
                        rt.resolvedStatus == RoutineStatus.PUBLISHED &&
                            rt.className.equals(enrolledStudent.className, ignoreCase = true) &&
                            rt.sectionName.equals(enrolledStudent.section, ignoreCase = true) &&
                            (enrolledStudent.academicYear.isBlank() ||
                                rt.academicYear.equals(enrolledStudent.academicYear, ignoreCase = true))
                    }
                }
            }

            UserRole.GUARDIAN -> {
                if (selectedChild == null) {
                    emptyList()
                } else {
                    core.routines.filter { rt ->
                        rt.resolvedStatus == RoutineStatus.PUBLISHED &&
                            rt.className.equals(selectedChild.className, ignoreCase = true) &&
                            rt.sectionName.equals(selectedChild.section, ignoreCase = true) &&
                            (selectedChild.academicYear.isBlank() ||
                                rt.academicYear.equals(selectedChild.academicYear, ignoreCase = true))
                    }
                }
            }

            UserRole.STAFF -> emptyList()
        }

        val sortedScopedRoutines = roleBaseRoutines.sortedWith(
            compareBy<RoutineSlotRecord> { UdbhashRoutineScheduleConstants.weekdayOrder(it.weekday) }
                .thenBy { it.startMinutes }
                .thenBy { it.periodOrder }
        )

        val todayBn = currentWeekdayProvider()
        val nowMinutes = currentTimeMinutesProvider()
        val publishedScoped = sortedScopedRoutines.filter { it.resolvedStatus == RoutineStatus.PUBLISHED }

        val todayList = publishedScoped.filter { it.weekday.equals(todayBn, ignoreCase = true) }
        val upcomingList = todayList.filter { it.endMinutes > nowMinutes }.ifEmpty {
            // Show next school day's classes if today is completed or Friday
            val currentIdx = UdbhashRoutineScheduleConstants.weekdayOrder(todayBn)
            val nextDay = publishedScoped
                .firstOrNull { UdbhashRoutineScheduleConstants.weekdayOrder(it.weekday) > currentIdx }
                ?.weekday
                ?: publishedScoped.firstOrNull()?.weekday
            if (nextDay != null) {
                publishedScoped.filter { it.weekday.equals(nextDay, ignoreCase = true) }
            } else {
                emptyList()
            }
        }

        // Academic calendar filtering & upcoming important events
        val filteredEvents = core.events.filter { ev ->
            (filters.calendarCategory == null || ev.resolvedCategory == filters.calendarCategory) &&
                (ev.academicYear.isBlank() || ev.academicYear.equals(effectiveYear, ignoreCase = true) ||
                    ev.resolvedCategory == CalendarEventCategory.ACADEMIC_YEAR)
        }

        val nowMillis = currentTimeMillisProvider()
        val fourteenDaysMillis = nowMillis + 14L * 24L * 60L * 60L * 1000L
        val dayStartMillis = nowMillis - 24L * 60L * 60L * 1000L

        val upcomingImportant = core.events.filter { ev ->
            val evMillis = ev.eventDateMillis
            val inWindow = evMillis != null && evMillis in dayStartMillis..fourteenDaysMillis
            val importantType = ev.isImportant ||
                ev.resolvedCategory == CalendarEventCategory.EXAM ||
                ev.resolvedCategory == CalendarEventCategory.HOLIDAY ||
                ev.resolvedCategory == CalendarEventCategory.PTM
            inWindow && importantType
        }

        // Role-scoped notifications
        val scopedNotifications = core.notifications.filter { notif ->
            val roleMatch = isAdminViewer || notif.targetRoles.any { it.equals(userRole.name, ignoreCase = true) }
            val staffCalendarOnly = userRole != UserRole.STAFF ||
                notif.resolvedType == RoutineNotificationType.CALENDAR_EVENT

            val classSectionMatch = when (userRole) {
                UserRole.STUDENT -> {
                    notif.targetClassName.isBlank() || (
                        enrolledStudent != null &&
                            notif.targetClassName.equals(enrolledStudent.className, ignoreCase = true) &&
                            (notif.targetSectionName.isBlank() ||
                                notif.targetSectionName.equals(enrolledStudent.section, ignoreCase = true))
                        )
                }
                UserRole.GUARDIAN -> {
                    notif.targetClassName.isBlank() || linkedChildren.any { child ->
                        notif.targetClassName.equals(child.className, ignoreCase = true) &&
                            (notif.targetSectionName.isBlank() ||
                                notif.targetSectionName.equals(child.section, ignoreCase = true))
                    }
                }
                else -> true
            }
            roleMatch && staffCalendarOnly && classSectionMatch
        }

        return transient.copy(
            userRole = userRole,
            profile = profile,
            isLoading = false,
            allRoutines = core.routines,
            allEvents = core.events,
            allNotifications = core.notifications,
            academicYears = core.years,
            classes = core.classes,
            sections = sec.sections,
            subjects = sec.subjects,
            teachers = sec.teachers,
            students = sec.students,
            selectedAcademicYear = effectiveYear,
            selectedClassName = filters.className,
            selectedSectionName = filters.sectionName,
            selectedWeekdayFilter = filters.weekdayFilter,
            selectedCalendarCategory = filters.calendarCategory,
            linkedChildren = linkedChildren,
            selectedChildIndex = safeChildIndex,
            enrolledStudent = enrolledStudent,
            scopedRoutines = sortedScopedRoutines,
            todayClasses = todayList,
            upcomingClasses = upcomingList,
            currentWeekdayBn = todayBn,
            isFridayHoliday = UdbhashRoutineScheduleConstants.isWeeklyOffDay(),
            filteredEvents = filteredEvents,
            upcomingImportantEvents = upcomingImportant,
            scopedNotifications = scopedNotifications
        )
    }

    fun selectAcademicYear(year: String) {
        _selectedAcademicYear.value = year
    }

    fun selectClassName(className: String) {
        _selectedClassName.value = className
    }

    fun selectSectionName(sectionName: String) {
        _selectedSectionName.value = sectionName
    }

    fun selectWeekdayFilter(weekday: String) {
        _selectedWeekdayFilter.value = weekday
    }

    fun selectCalendarCategory(category: CalendarEventCategory?) {
        _selectedCalendarCategory.value = category
    }

    fun selectGuardianChild(index: Int) {
        _selectedChildIndex.value = index
    }

    fun clearFeedback() {
        _transientState.update { it.copy(feedbackMessage = null, isErrorFeedback = false, errorMessage = null) }
    }

    fun startEditingSlot(slot: RoutineSlotRecord?) {
        _transientState.update { it.copy(editingSlot = slot, liveConflictCheck = RoutineConflictResult()) }
    }

    fun checkCandidateConflicts(candidate: RoutineSlotRecord): RoutineConflictResult {
        val result = RoutineConflictDetector.detectConflicts(candidate, _uiState.value.allRoutines)
        _transientState.update { it.copy(liveConflictCheck = result) }
        return result
    }

    fun saveRoutineSlot(
        slot: RoutineSlotRecord,
        onSuccess: () -> Unit = {}
    ) {
        if (!_uiState.value.canManageRoutines) {
            setFeedback(
                trStatic(
                    "অনুমতি নেই: শুধুমাত্র স্কুল অ্যাডমিন রুটিন সম্পাদনা করতে পারবেন।",
                    "Permission denied: Only school admins can edit routines."
                ),
                isError = true
            )
            return
        }

        if (slot.className.isBlank() || slot.sectionName.isBlank() || slot.weekday.isBlank()) {
            setFeedback(
                trStatic(
                    "অনুগ্রহ করে শ্রেণি, শাখা এবং বার নির্বাচন করুন।",
                    "Please select a class, section, and weekday."
                ),
                isError = true
            )
            return
        }
        if (!slot.isBreakPeriod && (slot.subjectName.isBlank() || slot.teacherName.isBlank())) {
            setFeedback(
                trStatic(
                    "বিষয় এবং শিক্ষকের নাম আবশ্যক (বিরতি স্লট না হলে)।",
                    "Subject and teacher name are required (unless this is a break period)."
                ),
                isError = true
            )
            return
        }

        val conflictResult = RoutineConflictDetector.detectConflicts(slot, _uiState.value.allRoutines)
        if (conflictResult.hasConflict) {
            _transientState.update { it.copy(liveConflictCheck = conflictResult) }
            setFeedback(conflictResult.allMessages.joinToString("\n"), isError = true)
            return
        }

        viewModelScope.launch {
            _transientState.update { it.copy(isSubmitting = true, liveConflictCheck = RoutineConflictResult()) }
            val isEditing = slot.id.isNotBlank()
            val normalizedSlot = slot.copy(
                schoolCode = profile.schoolCode.ifBlank { slot.schoolCode },
                updatedBy = profile.userId
            )

            val result = if (isEditing) {
                repository.updateRoutineSlot(normalizedSlot)
            } else {
                repository.addRoutineSlot(normalizedSlot).map { Unit }
            }

            result.fold(
                onSuccess = {
                    if (normalizedSlot.resolvedStatus == RoutineStatus.PUBLISHED) {
                        val actionLabelBn = if (isEditing) "হালনাগাদ" else "প্রকাশ"
                        val actionLabelEn = if (isEditing) "updated" else "published"
                        val fingerprint = buildRoutineFingerprint(listOf(normalizedSlot))
                        val clsBn = normalizedSlot.className
                        val clsEn = localizeClassStatic(normalizedSlot.className)
                        val secBn = normalizedSlot.sectionName
                        val secEn = localizeSectionStatic(normalizedSlot.sectionName)
                        val dayEn = UdbhashRoutineScheduleConstants.localizeWeekday(normalizedSlot.weekday, false)
                        val perEn = UdbhashRoutineScheduleConstants.localizePeriod(normalizedSlot.periodName, false)
                        notifyRoutineChangeInternal(
                            academicYear = normalizedSlot.academicYear,
                            className = normalizedSlot.className,
                            sectionName = normalizedSlot.sectionName,
                            summary = trStatic(
                                "$clsBn ($secBn)-এর ${normalizedSlot.weekday} ${normalizedSlot.periodName} (${normalizedSlot.subjectName}) রুটিন $actionLabelBn করা হয়েছে।",
                                "Routine for $clsEn ($secEn) on $dayEn, $perEn (${normalizedSlot.subjectName}) has been $actionLabelEn."
                            ),
                            fingerprint = "${if (isEditing) "UPD" else "NEW"}_$fingerprint"
                        )
                    }
                    _transientState.update {
                        it.copy(
                            isSubmitting = false,
                            editingSlot = null,
                            feedbackMessage = if (isEditing) {
                                trStatic("ক্লাস রুটিন সফলভাবে হালনাগাদ হয়েছে।", "Class routine updated successfully.")
                            } else if (normalizedSlot.resolvedStatus == RoutineStatus.DRAFT) {
                                trStatic("খসড়া রুটিন স্লট সংরক্ষিত হয়েছে।", "Draft routine slot saved.")
                            } else {
                                trStatic("ক্লাস রুটিন সফলভাবে প্রকাশিত হয়েছে!", "Class routine published successfully!")
                            },
                            isErrorFeedback = false
                        )
                    }
                    onSuccess()
                },
                onFailure = { error ->
                    _transientState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = error.localizedMessage ?: trStatic(
                                "রুটিন সংরক্ষণ করা যায়নি।",
                                "Failed to save routine."
                            ),
                            isErrorFeedback = true
                        )
                    }
                }
            )
        }
    }

    fun deleteRoutineSlot(routineId: String) {
        if (!_uiState.value.canManageRoutines) {
            setFeedback(
                trStatic(
                    "অনুমতি নেই: শুধুমাত্র স্কুল অ্যাডমিন রুটিন মুছতে পারবেন।",
                    "Permission denied: Only school admins can delete routine slots."
                ),
                isError = true
            )
            return
        }
        viewModelScope.launch {
            _transientState.update { it.copy(isSubmitting = true) }
            repository.deleteRoutineSlot(routineId).fold(
                onSuccess = {
                    setFeedback(
                        trStatic("রুটিন স্লট মুছে ফেলা হয়েছে।", "Routine slot deleted."),
                        isError = false
                    )
                },
                onFailure = { err ->
                    setFeedback(
                        err.localizedMessage ?: trStatic("রুটিন মুছে ফেলা যায়নি।", "Failed to delete routine slot."),
                        isError = true
                    )
                }
            )
            _transientState.update { it.copy(isSubmitting = false) }
        }
    }

    fun publishFilteredRoutineAndNotify() {
        if (!_uiState.value.canManageRoutines) {
            setFeedback(
                trStatic(
                    "অনুমতি নেই: শুধুমাত্র স্কুল অ্যাডমিন রুটিন প্রকাশ করতে পারবেন।",
                    "Permission denied: Only school admins can publish routines."
                ),
                isError = true
            )
            return
        }
        val state = _uiState.value
        val draftIds = state.scopedRoutines
            .filter { it.resolvedStatus == RoutineStatus.DRAFT && it.id.isNotBlank() }
            .map { it.id }

        if (state.scopedRoutines.isEmpty()) {
            setFeedback(
                trStatic(
                    "প্রকাশ করার জন্য কোনো রুটিন স্লট পাওয়া যায়নি।",
                    "No routine slots found to publish."
                ),
                isError = true
            )
            return
        }

        viewModelScope.launch {
            _transientState.update { it.copy(isSubmitting = true) }
            val pubResult = if (draftIds.isNotEmpty()) {
                repository.publishRoutineSlots(draftIds)
            } else {
                Result.success(Unit)
            }

            pubResult.fold(
                onSuccess = {
                    val fingerprint = buildRoutineFingerprint(state.scopedRoutines)
                    val classLabelBn = if (state.selectedClassName == "ALL") "সকল শ্রেণি" else state.selectedClassName
                    val secLabelBn = if (state.selectedSectionName == "ALL") "সকল শাখা" else state.selectedSectionName
                    val classLabelEn = localizeClassStatic(state.selectedClassName)
                    val secLabelEn = localizeSectionStatic(state.selectedSectionName)
                    val notifResult = notifyRoutineChangeInternal(
                        academicYear = state.selectedAcademicYear,
                        className = if (state.selectedClassName == "ALL") "" else state.selectedClassName,
                        sectionName = if (state.selectedSectionName == "ALL") "" else state.selectedSectionName,
                        summary = trStatic(
                            "$classLabelBn ($secLabelBn) — শিক্ষাবর্ষ ${state.selectedAcademicYear}-এর চূড়ান্ত ক্লাস রুটিন প্রকাশিত হয়েছে।",
                            "$classLabelEn ($secLabelEn) — Final class routine for session ${state.selectedAcademicYear} has been published."
                        ),
                        fingerprint = "PUB_$fingerprint"
                    )
                    val created = notifResult.getOrDefault(false)
                    setFeedback(
                        if (created) {
                            trStatic(
                                "রুটিন প্রকাশিত হয়েছে এবং সংশ্লিষ্ট শিক্ষক, শিক্ষার্থী ও অভিভাবকদের নোটিফিকেশন পাঠানো হয়েছে।",
                                "Routine published and notifications sent to relevant teachers, students, and guardians."
                            )
                        } else {
                            trStatic(
                                "রুটিন ইতোমধ্যেই সর্বশেষ সংস্করণে প্রকাশিত ও নোটিফাই করা রয়েছে।",
                                "Routine is already published and notified for the latest version."
                            )
                        },
                        isError = false
                    )
                },
                onFailure = { err ->
                    setFeedback(
                        err.localizedMessage ?: trStatic("রুটিন প্রকাশ ব্যর্থ হয়েছে।", "Failed to publish routine."),
                        isError = true
                    )
                }
            )
            _transientState.update { it.copy(isSubmitting = false) }
        }
    }

    fun saveCalendarEvent(
        event: CalendarEventRecord,
        onSuccess: () -> Unit = {}
    ) {
        if (!_uiState.value.canManageCalendar) {
            setFeedback(
                trStatic(
                    "অনুমতি নেই: শুধুমাত্র স্কুল অ্যাডমিন ক্যালেন্ডার ইভেন্ট পরিচালনা করতে পারবেন।",
                    "Permission denied: Only school admins can manage calendar events."
                ),
                isError = true
            )
            return
        }
        if (event.title.isBlank() || event.eventDate.isBlank()) {
            setFeedback(
                trStatic(
                    "ইভেন্টের শিরোনাম এবং তারিখ অবশ্যই প্রদান করতে হবে।",
                    "Event title and date are required."
                ),
                isError = true
            )
            return
        }
        if (UdbhashRoutineScheduleConstants.parseEventDateEpochMillis(event.eventDate) == null) {
            setFeedback(
                trStatic(
                    "তারিখের ফরম্যাট সঠিক নয় (যেমন: 25-12-2026 বা 2026-12-25 ব্যবহার করুন)।",
                    "Invalid date format (e.g., use 25-12-2026 or 2026-12-25)."
                ),
                isError = true
            )
            return
        }

        viewModelScope.launch {
            _transientState.update { it.copy(isSubmitting = true) }
            val isEditing = event.id.isNotBlank()
            val normalizedEvent = event.copy(
                schoolCode = profile.schoolCode.ifBlank { event.schoolCode },
                academicYear = event.academicYear.ifBlank { _uiState.value.selectedAcademicYear },
                createdBy = profile.userId
            )

            val result = if (isEditing) {
                repository.updateCalendarEvent(normalizedEvent).map { normalizedEvent.id }
            } else {
                repository.addCalendarEvent(normalizedEvent)
            }

            result.fold(
                onSuccess = { savedId ->
                    if (normalizedEvent.isImportant ||
                        normalizedEvent.resolvedCategory == CalendarEventCategory.EXAM ||
                        normalizedEvent.resolvedCategory == CalendarEventCategory.HOLIDAY ||
                        normalizedEvent.resolvedCategory == CalendarEventCategory.PTM
                    ) {
                        val dedupeKey = "CAL_EVT_${UdbhashRoutineScheduleConstants.sanitizeFirestoreId(savedId)}_${normalizedEvent.eventDate}"
                        repository.createNotificationIfAbsent(
                            RoutineCalendarNotification(
                                dedupeKey = dedupeKey,
                                title = trStatic(
                                    "একাডেমিক ক্যালেন্ডার: ${normalizedEvent.title}",
                                    "Academic Calendar: ${normalizedEvent.title}"
                                ),
                                message = trStatic(
                                    "${normalizedEvent.resolvedCategory.titleBn} • তারিখ: ${normalizedEvent.eventDate}। ${normalizedEvent.description}",
                                    "${normalizedEvent.resolvedCategory.titleEn} • Date: ${normalizedEvent.eventDate}. ${normalizedEvent.description}"
                                ).trim(),
                                notificationType = RoutineNotificationType.CALENDAR_EVENT.name,
                                targetRoles = listOf("TEACHER", "STUDENT", "GUARDIAN", "STAFF"),
                                relatedEventDate = normalizedEvent.eventDate
                            )
                        )
                    }
                    setFeedback(
                        if (isEditing) {
                            trStatic("ক্যালেন্ডার ইভেন্ট হালনাগাদ হয়েছে।", "Calendar event updated.")
                        } else {
                            trStatic("একাডেমিক ক্যালেন্ডারে নতুন ইভেন্ট যুক্ত হয়েছে।", "New event added to academic calendar.")
                        },
                        isError = false
                    )
                    onSuccess()
                },
                onFailure = { err ->
                    setFeedback(
                        err.localizedMessage ?: trStatic("ইভেন্ট সংরক্ষণ করা যায়নি।", "Failed to save event."),
                        isError = true
                    )
                }
            )
            _transientState.update { it.copy(isSubmitting = false) }
        }
    }

    fun deleteCalendarEvent(eventId: String) {
        if (!_uiState.value.canManageCalendar) {
            setFeedback(
                trStatic(
                    "অনুমতি নেই: শুধুমাত্র স্কুল অ্যাডমিন ইভেন্ট মুছতে পারবেন।",
                    "Permission denied: Only school admins can delete events."
                ),
                isError = true
            )
            return
        }
        viewModelScope.launch {
            _transientState.update { it.copy(isSubmitting = true) }
            repository.deleteCalendarEvent(eventId).fold(
                onSuccess = {
                    setFeedback(
                        trStatic("ক্যালেন্ডার ইভেন্ট মুছে ফেলা হয়েছে।", "Calendar event deleted."),
                        isError = false
                    )
                },
                onFailure = { err ->
                    setFeedback(
                        err.localizedMessage ?: trStatic("ইভেন্ট মুছা যায়নি।", "Failed to delete event."),
                        isError = true
                    )
                }
            )
            _transientState.update { it.copy(isSubmitting = false) }
        }
    }

    fun syncUpcomingEventReminders() {
        if (!_uiState.value.canManageCalendar) return
        val upcoming = _uiState.value.upcomingImportantEvents
        if (upcoming.isEmpty()) {
            setFeedback(
                trStatic(
                    "আগামী ১৪ দিনের মধ্যে কোনো আসন্ন গুরুত্বপূর্ণ ইভেন্ট পাওয়া যায়নি।",
                    "No upcoming important events found in the next 14 days."
                ),
                isError = false
            )
            return
        }
        viewModelScope.launch {
            var createdCount = 0
            for (ev in upcoming) {
                val key = "CAL_REMINDER_${UdbhashRoutineScheduleConstants.sanitizeFirestoreId(ev.id.ifBlank { ev.title })}_${ev.eventDate}"
                val res = repository.createNotificationIfAbsent(
                    RoutineCalendarNotification(
                        dedupeKey = key,
                        title = trStatic(
                            "আসন্ন ইভেন্ট রিমাইন্ডার: ${ev.title}",
                            "Upcoming Event Reminder: ${ev.title}"
                        ),
                        message = trStatic(
                            "তারিখ: ${ev.eventDate} (${ev.resolvedCategory.titleBn})। ${ev.description}",
                            "Date: ${ev.eventDate} (${ev.resolvedCategory.titleEn}). ${ev.description}"
                        ).trim(),
                        notificationType = RoutineNotificationType.CALENDAR_EVENT.name,
                        targetRoles = listOf("TEACHER", "STUDENT", "GUARDIAN", "STAFF"),
                        relatedEventDate = ev.eventDate
                    )
                )
                if (res.getOrNull() == true) createdCount++
            }
            setFeedback(
                if (createdCount > 0) {
                    trStatic(
                        "$createdCount টি নতুন ইভেন্ট রিমাইন্ডার পাঠানো হয়েছে।",
                        "$createdCount new event reminder(s) sent."
                    )
                } else {
                    trStatic(
                        "সকল আসন্ন ইভেন্ট রিমাইন্ডার ইতোমধ্যে পাঠানো হয়েছে।",
                        "All upcoming event reminders have already been sent."
                    )
                },
                isError = false
            )
        }
    }

    fun exportCurrentRoutinePdf(context: Context) {
        val state = _uiState.value
        if (!state.canViewRoutines) {
            setFeedback(
                trStatic(
                    "স্টাফ রোলের জন্য ক্লাস রুটিন PDF অনুমোদিত নয়।",
                    "Class routine PDF export is not available for staff."
                ),
                isError = true
            )
            return
        }
        val slotsToExport = state.scopedRoutines.let { list ->
            if (state.isAdmin) list else list.filter { it.resolvedStatus == RoutineStatus.PUBLISHED }
        }
        if (slotsToExport.isEmpty()) {
            setFeedback(
                trStatic(
                    "PDF তৈরির জন্য কোনো রুটিন স্লট পাওয়া যায়নি।",
                    "No routine slots found to export to PDF."
                ),
                isError = true
            )
            return
        }

        val title = when (userRole) {
            UserRole.TEACHER -> trStatic("শিক্ষক রুটিন — ${profile.fullName}", "Teacher Routine — ${profile.fullName}")
            UserRole.STUDENT -> {
                val cls = localizeClassStatic(state.enrolledStudent?.className ?: "")
                val sec = localizeSectionStatic(state.enrolledStudent?.section ?: "")
                trStatic("ক্লাস রুটিন — $cls $sec", "Class Routine — $cls $sec").trim()
            }
            UserRole.GUARDIAN -> trStatic("সন্তানের রুটিন — ${state.selectedChild?.fullName ?: ""}", "Child's Routine — ${state.selectedChild?.fullName ?: ""}")
            else -> "${localizeClassStatic(state.selectedClassName)} (${localizeSectionStatic(state.selectedSectionName)}) • ${state.selectedAcademicYear}"
        }
        val schoolCodeVal = profile.schoolCode.ifBlank { "UD-101" }
        val subtitle = trStatic(
            "স্কুল কোড: $schoolCodeVal • মোট পিরিয়ড: ${slotsToExport.size}",
            "School Code: $schoolCodeVal • Total Periods: ${slotsToExport.size}"
        )

        viewModelScope.launch {
            _transientState.update { it.copy(isExportingPdf = true) }
            pdfExporter.exportRoutinePdf(context, title, subtitle, slotsToExport).fold(
                onSuccess = { exportResult ->
                    _transientState.update {
                        it.copy(
                            isExportingPdf = false,
                            lastExportedPdf = exportResult,
                            feedbackMessage = trStatic(
                                "PDF ডাউনলোড সম্পন্ন: ${exportResult.fileName} (${exportResult.displayPath})",
                                "PDF downloaded: ${exportResult.fileName} (${exportResult.displayPath})"
                            ),
                            isErrorFeedback = false
                        )
                    }
                },
                onFailure = { error ->
                    _transientState.update {
                        it.copy(
                            isExportingPdf = false,
                            feedbackMessage = error.localizedMessage ?: trStatic(
                                "PDF তৈরি করতে সমস্যা হয়েছে।",
                                "Failed to generate PDF."
                            ),
                            isErrorFeedback = true
                        )
                    }
                }
            )
        }
    }

    private suspend fun notifyRoutineChangeInternal(
        academicYear: String,
        className: String,
        sectionName: String,
        summary: String,
        fingerprint: String
    ): Result<Boolean> {
        val dedupeKey = UdbhashRoutineScheduleConstants.sanitizeFirestoreId(
            "RT_${academicYear}_${className}_${sectionName}_$fingerprint"
        )
        return repository.createNotificationIfAbsent(
            RoutineCalendarNotification(
                dedupeKey = dedupeKey,
                title = trStatic("ক্লাস রুটিন আপডেট", "Class Routine Update"),
                message = summary,
                notificationType = RoutineNotificationType.ROUTINE_UPDATE.name,
                targetRoles = listOf("TEACHER", "STUDENT", "GUARDIAN"),
                targetClassName = className,
                targetSectionName = sectionName
            )
        )
    }

    private fun buildRoutineFingerprint(slots: List<RoutineSlotRecord>): String {
        val normalized = slots
            .sortedWith(
                compareBy<RoutineSlotRecord> { it.weekday }
                    .thenBy { it.periodOrder }
                    .thenBy { it.startTime }
            )
            .joinToString("|") {
                "${it.weekday}:${it.periodName}:${it.subjectName}:${it.teacherName}:${it.startTime}-${it.endTime}:${it.roomNumber}:${it.isBreakPeriod}"
            }
        return Integer.toHexString(normalized.hashCode())
    }

    private fun setFeedback(message: String, isError: Boolean) {
        _transientState.update {
            it.copy(
                feedbackMessage = message,
                isErrorFeedback = isError
            )
        }
    }

    class Factory(
        private val context: Context,
        private val userRole: UserRole,
        private val profile: SchoolUserProfile
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repo = FirebaseRoutineCalendarRepository(context.applicationContext)
            return RoutineCalendarViewModel(
                repository = repo,
                userRole = userRole,
                profile = profile
            ) as T
        }
    }
}
