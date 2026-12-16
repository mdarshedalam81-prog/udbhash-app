package com.example

import android.content.Context
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.data.RoutineCalendarRepository
import com.example.model.AcademicYearRecord
import com.example.model.CalendarEventCategory
import com.example.model.CalendarEventRecord
import com.example.model.ClassRecord
import com.example.model.RoutineCalendarNotification
import com.example.model.RoutineConflictDetector
import com.example.model.RoutineNotificationType
import com.example.model.RoutineSlotRecord
import com.example.model.RoutineStatus
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.StudentRecord
import com.example.model.SubjectRecord
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.ui.routine.PdfExportResult
import com.example.ui.routine.RoutineCalendarDashboardScreen
import com.example.ui.routine.RoutineCalendarViewModel
import com.example.ui.routine.RoutinePdfExporter
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoutineCalendarRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class FakeRoutineCalendarRepository(
        initialRoutines: List<RoutineSlotRecord> = emptyList(),
        initialEvents: List<CalendarEventRecord> = emptyList(),
        initialNotifications: List<RoutineCalendarNotification> = emptyList(),
        initialTeachers: List<TeacherRecord> = emptyList(),
        initialStudents: List<StudentRecord> = emptyList()
    ) : RoutineCalendarRepository {

        val routinesFlow = MutableStateFlow(initialRoutines)
        val eventsFlow = MutableStateFlow(initialEvents)
        val notificationsFlow = MutableStateFlow(initialNotifications)
        val yearsFlow = MutableStateFlow(listOf(AcademicYearRecord(id = "y1", yearName = "2026", isActive = true)))
        val classesFlow = MutableStateFlow(
            listOf(
                ClassRecord(id = "c1", className = "শ্রেণি ১০", academicYear = "2026"),
                ClassRecord(id = "c2", className = "শ্রেণি ৯", academicYear = "2026")
            )
        )
        val sectionsFlow = MutableStateFlow(
            listOf(
                SectionRecord(id = "s1", classId = "c1", sectionName = "শাখা ক", academicYear = "2026"),
                SectionRecord(id = "s2", classId = "c2", sectionName = "শাখা খ", academicYear = "2026")
            )
        )
        val subjectsFlow = MutableStateFlow(
            listOf(
                SubjectRecord(id = "sub1", subjectNameBn = "পদার্থবিজ্ঞান", className = "শ্রেণি ১০"),
                SubjectRecord(id = "sub2", subjectNameBn = "গণিত", className = "শ্রেণি ৯")
            )
        )
        val teachersFlow = MutableStateFlow(initialTeachers)
        val studentsFlow = MutableStateFlow(initialStudents)

        override fun getRoutinesFlow(includeDrafts: Boolean): Flow<List<RoutineSlotRecord>> =
            routinesFlow.map { list ->
                if (includeDrafts) list else list.filter { it.resolvedStatus == RoutineStatus.PUBLISHED }
            }

        override fun getCalendarEventsFlow(): Flow<List<CalendarEventRecord>> = eventsFlow

        override fun getNotificationsFlow(
            viewerRoleName: String,
            isAdminViewer: Boolean
        ): Flow<List<RoutineCalendarNotification>> =
            notificationsFlow.map { list ->
                if (isAdminViewer) {
                    list
                } else {
                    list.filter { it.targetRoles.any { r -> r.equals(viewerRoleName, ignoreCase = true) } }
                }
            }

        override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> = yearsFlow
        override fun getClassesFlow(): Flow<List<ClassRecord>> = classesFlow
        override fun getSectionsFlow(): Flow<List<SectionRecord>> = sectionsFlow
        override fun getSubjectsFlow(): Flow<List<SubjectRecord>> = subjectsFlow
        override fun getTeachersFlow(): Flow<List<TeacherRecord>> = teachersFlow
        override fun getStudentsFlow(): Flow<List<StudentRecord>> = studentsFlow

        override suspend fun addRoutineSlot(slot: RoutineSlotRecord): Result<String> {
            val newId = slot.id.ifBlank { "rt_${routinesFlow.value.size + 1}" }
            routinesFlow.value = routinesFlow.value + slot.copy(id = newId)
            return Result.success(newId)
        }

        override suspend fun updateRoutineSlot(slot: RoutineSlotRecord): Result<Unit> {
            routinesFlow.value = routinesFlow.value.map { if (it.id == slot.id) slot else it }
            return Result.success(Unit)
        }

        override suspend fun deleteRoutineSlot(routineId: String): Result<Unit> {
            routinesFlow.value = routinesFlow.value.filterNot { it.id == routineId }
            return Result.success(Unit)
        }

        override suspend fun publishRoutineSlots(slotIds: List<String>): Result<Unit> {
            routinesFlow.value = routinesFlow.value.map {
                if (it.id in slotIds) it.copy(status = RoutineStatus.PUBLISHED.name) else it
            }
            return Result.success(Unit)
        }

        override suspend fun addCalendarEvent(event: CalendarEventRecord): Result<String> {
            val newId = event.id.ifBlank { "evt_${eventsFlow.value.size + 1}" }
            eventsFlow.value = eventsFlow.value + event.copy(id = newId)
            return Result.success(newId)
        }

        override suspend fun updateCalendarEvent(event: CalendarEventRecord): Result<Unit> {
            eventsFlow.value = eventsFlow.value.map { if (it.id == event.id) event else it }
            return Result.success(Unit)
        }

        override suspend fun deleteCalendarEvent(eventId: String): Result<Unit> {
            eventsFlow.value = eventsFlow.value.filterNot { it.id == eventId }
            return Result.success(Unit)
        }

        override suspend fun createNotificationIfAbsent(notification: RoutineCalendarNotification): Result<Boolean> {
            if (notificationsFlow.value.any { it.dedupeKey == notification.dedupeKey }) {
                return Result.success(false)
            }
            notificationsFlow.value = notificationsFlow.value + notification.copy(id = notification.dedupeKey)
            return Result.success(true)
        }
    }

    private class FakePdfExporter : RoutinePdfExporter {
        var exportCalls = 0
        override suspend fun exportRoutinePdf(
            context: Context,
            title: String,
            subtitle: String,
            slots: List<RoutineSlotRecord>
        ): Result<PdfExportResult> {
            exportCalls++
            return Result.success(
                PdfExportResult(
                    fileName = "Udbhash_Routine_Test.pdf",
                    displayPath = "Downloads/Udbhash/Udbhash_Routine_Test.pdf",
                    contentUri = Uri.parse("content://com.example.fileprovider/routines/Udbhash_Routine_Test.pdf")
                )
            )
        }
    }

    private fun sampleRoutines(): List<RoutineSlotRecord> = listOf(
        RoutineSlotRecord(
            id = "rt_1",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            sectionName = "শাখা ক",
            weekday = "রবিবার",
            periodOrder = 1,
            periodName = "১ম পিরিয়ড",
            subjectName = "পদার্থবিজ্ঞান",
            teacherId = "TEA-01",
            teacherName = "আব্দুল্লাহ আল মামুন",
            startTime = "09:00 AM",
            endTime = "09:45 AM",
            roomNumber = "Room 301",
            isBreakPeriod = false,
            status = RoutineStatus.PUBLISHED.name
        ),
        RoutineSlotRecord(
            id = "rt_2",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            sectionName = "শাখা ক",
            weekday = "রবিবার",
            periodOrder = 2,
            periodName = "টিফিন বিরতি",
            subjectName = "টিফিন বিরতি",
            teacherId = "",
            teacherName = "",
            startTime = "09:45 AM",
            endTime = "10:15 AM",
            roomNumber = "",
            isBreakPeriod = true,
            status = RoutineStatus.PUBLISHED.name
        ),
        RoutineSlotRecord(
            id = "rt_3",
            academicYear = "2026",
            className = "শ্রেণি ৯",
            sectionName = "শাখা খ",
            weekday = "রবিবার",
            periodOrder = 1,
            periodName = "১ম পিরিয়ড",
            subjectName = "গণিত",
            teacherId = "TEA-02",
            teacherName = "রফিকুল ইসলাম",
            startTime = "10:30 AM",
            endTime = "11:15 AM",
            roomNumber = "Room 202",
            isBreakPeriod = false,
            status = RoutineStatus.PUBLISHED.name
        ),
        RoutineSlotRecord(
            id = "rt_draft",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            sectionName = "শাখা ক",
            weekday = "সোমবার",
            periodOrder = 2,
            periodName = "২য় পিরিয়ড",
            subjectName = "রসায়ন",
            teacherId = "TEA-01",
            teacherName = "আব্দুল্লাহ আল মামুন",
            startTime = "10:15 AM",
            endTime = "11:00 AM",
            roomNumber = "Room 301",
            isBreakPeriod = false,
            status = RoutineStatus.DRAFT.name
        )
    )

    private fun sampleEvents(
        upcomingDateStr: String,
        examDateStr: String = "28-12-2026"
    ): List<CalendarEventRecord> = listOf(
        CalendarEventRecord(
            id = "ev_holiday",
            academicYear = "2026",
            title = "শহীদ বুদ্ধিজীবী ও বিজয় দিবস",
            eventDate = upcomingDateStr,
            category = CalendarEventCategory.HOLIDAY.name,
            isImportant = true,
            description = "বিদ্যালয়ের সকল একাডেমিক কার্যক্রম বন্ধ থাকবে।"
        ),
        CalendarEventRecord(
            id = "ev_exam",
            academicYear = "2026",
            title = "বার্ষিক পরীক্ষা শুরু",
            eventDate = examDateStr,
            category = CalendarEventCategory.EXAM.name,
            isImportant = true,
            description = "সকাল ১০টায় পরীক্ষা আরম্ভ।"
        )
    )

    @Test
    fun `conflict detector rejects invalid times, catches teacher room class overlaps, and exempts breaks and self edit`() {
        val existing = sampleRoutines()

        // 1. Invalid time ordering
        val reversed = existing.first().copy(id = "", startTime = "11:00 AM", endTime = "10:00 AM")
        val reversedRes = RoutineConflictDetector.detectConflicts(reversed, existing)
        assertTrue(reversedRes.hasConflict)
        assertNotNull(reversedRes.timeValidationError)

        // 2. Same teacher & same room conflict on another class/section
        val teacherAndRoomConflict = RoutineSlotRecord(
            id = "",
            academicYear = "2026",
            className = "শ্রেণি ৯",
            sectionName = "শাখা ক",
            weekday = "রবিবার",
            periodOrder = 1,
            periodName = "১ম পিরিয়ড",
            subjectName = "উচ্চতর গণিত",
            teacherId = "TEA-01",
            teacherName = "আব্দুল্লাহ আল মামুন",
            startTime = "09:15 AM",
            endTime = "09:45 AM",
            roomNumber = "Room 301",
            isBreakPeriod = false
        )
        val overlapRes = RoutineConflictDetector.detectConflicts(teacherAndRoomConflict, existing)
        assertTrue(overlapRes.hasConflict)
        assertNotNull(overlapRes.teacherConflictMessage)
        assertNotNull(overlapRes.roomConflictMessage)

        // 3. Same class & section conflict
        val classConflict = teacherAndRoomConflict.copy(
            className = "শ্রেণি ১০",
            sectionName = "শাখা ক",
            teacherId = "TEA-09",
            teacherName = "অন্য শিক্ষক",
            roomNumber = "Room 404"
        )
        val classRes = RoutineConflictDetector.detectConflicts(classConflict, existing)
        assertTrue(classRes.hasConflict)
        assertNotNull(classRes.classSectionConflictMessage)

        // 4. Editing existing slot ignores self ID
        val selfEdit = existing.first().copy(subjectName = "পদার্থবিজ্ঞান (আপডেট)")
        val selfRes = RoutineConflictDetector.detectConflicts(selfEdit, existing)
        assertFalse(selfRes.hasConflict)

        // 5. Break period does not trigger teacher/room conflict on another class
        val breakSlot = RoutineSlotRecord(
            id = "",
            academicYear = "2026",
            className = "শ্রেণি ৮",
            sectionName = "শাখা ক",
            weekday = "রবিবার",
            periodOrder = 2,
            periodName = "টিফিন বিরতি",
            subjectName = "বিরতি",
            teacherId = "",
            teacherName = "",
            startTime = "09:00 AM",
            endTime = "09:45 AM",
            roomNumber = "Room 301",
            isBreakPeriod = true
        )
        val breakRes = RoutineConflictDetector.detectConflicts(breakSlot, existing)
        assertFalse(breakRes.hasConflict)
    }

    @Test
    fun `role isolation strictly enforces Teacher, Student, Guardian, Staff, and Admin scopes`() {
        val nowMillis = System.currentTimeMillis()
        val upcomingStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date(nowMillis + 3L * 24L * 3600L * 1000L))
        val students = listOf(
            StudentRecord(
                id = "st_1",
                studentId = "STU-101",
                fullName = "সাদিয়া জাহান",
                academicYear = "2026",
                className = "শ্রেণি ১০",
                section = "শাখা ক",
                rollNumber = 1,
                guardianName = "মোঃ জহিরুল ইসলাম",
                guardianMobile = "01711002233"
            ),
            StudentRecord(
                id = "st_2",
                studentId = "STU-202",
                fullName = "রাফি ইসলাম",
                academicYear = "2026",
                className = "শ্রেণি ৯",
                section = "শাখা খ",
                rollNumber = 5,
                guardianName = "মোঃ জহিরুল ইসলাম",
                guardianMobile = "01711002233"
            )
        )
        val notifications = listOf(
            RoutineCalendarNotification(
                id = "n_rt",
                dedupeKey = "n_rt",
                title = "রুটিন আপডেট",
                message = "দশম শ্রেণির রুটিন প্রকাশিত",
                notificationType = RoutineNotificationType.ROUTINE_UPDATE.name,
                targetRoles = listOf("CLASS_TEACHER", "SUBJECT_TEACHER", "GUARDIAN", "EDUCATION_ENTHUSIAST"),
                targetClassName = "শ্রেণি ১০",
                targetSectionName = "শাখা ক"
            ),
            RoutineCalendarNotification(
                id = "n_cal",
                dedupeKey = "n_cal",
                title = "বিজয় দিবস ছুটি",
                message = "সকল বিভাগ বন্ধ",
                notificationType = RoutineNotificationType.CALENDAR_EVENT.name,
                targetRoles = listOf("CLASS_TEACHER", "SUBJECT_TEACHER", "GUARDIAN", "STAFF", "EDUCATION_ENTHUSIAST")
            )
        )
        val repo = FakeRoutineCalendarRepository(
            initialRoutines = sampleRoutines(),
            initialEvents = sampleEvents(upcomingStr),
            initialNotifications = notifications,
            initialStudents = students
        )

        // 1. CLASS_TEACHER sees ONLY own published slots (not rt_3, not rt_draft)
        val teacherVm = RoutineCalendarViewModel(
            repository = repo,
            userRole = UserRole.CLASS_TEACHER,
            profile = SchoolUserProfile(
                userId = "u_tea",
                fullName = "আব্দুল্লাহ আল মামুন",
                studentOrStaffId = "TEA-01",
                role = "CLASS_TEACHER"
            ),
            currentWeekdayProvider = { "রবিবার" },
            currentTimeMinutesProvider = { 8 * 60 }
        )
        composeTestRule.waitForIdle()
        assertEquals(listOf("rt_1"), teacherVm.uiState.value.scopedRoutines.map { it.id })
        assertFalse(teacherVm.uiState.value.canManageRoutines)

        // 2. EDUCATION_ENTHUSIAST sees ZERO routines, read-only calendar, and only CALENDAR_EVENT notifications
        val enthusiastVm = RoutineCalendarViewModel(
            repository = repo,
            userRole = UserRole.EDUCATION_ENTHUSIAST,
            profile = SchoolUserProfile(
                userId = "u_stu",
                fullName = "সাদিয়া জাহান",
                studentOrStaffId = "STU-101",
                role = "EDUCATION_ENTHUSIAST"
            ),
            currentWeekdayProvider = { "রবিবার" },
            currentTimeMinutesProvider = { 8 * 60 }
        )
        composeTestRule.waitForIdle()
        assertTrue(enthusiastVm.uiState.value.scopedRoutines.isEmpty())
        assertFalse(enthusiastVm.uiState.value.canViewRoutines)
        assertEquals(listOf("n_cal"), enthusiastVm.uiState.value.scopedNotifications.map { it.id })

        // 3. GUARDIAN switches between 2 linked children
        val guardianVm = RoutineCalendarViewModel(
            repository = repo,
            userRole = UserRole.GUARDIAN,
            profile = SchoolUserProfile(
                userId = "u_gua",
                fullName = "মোঃ জহিরুল ইসলাম",
                mobileNumber = "01711002233",
                role = "GUARDIAN"
            ),
            currentWeekdayProvider = { "রবিবার" },
            currentTimeMinutesProvider = { 8 * 60 }
        )
        composeTestRule.waitForIdle()
        assertEquals(2, guardianVm.uiState.value.linkedChildren.size)
        assertEquals(listOf("rt_1", "rt_2"), guardianVm.uiState.value.scopedRoutines.map { it.id })
        guardianVm.selectGuardianChild(1)
        composeTestRule.waitForIdle()
        assertEquals(listOf("rt_3"), guardianVm.uiState.value.scopedRoutines.map { it.id })

        // 4. STAFF sees ZERO routines, read-only calendar, and only CALENDAR_EVENT notifications
        val staffVm = RoutineCalendarViewModel(
            repository = repo,
            userRole = UserRole.STAFF,
            profile = SchoolUserProfile(
                userId = "u_stf",
                fullName = "আনিসুর রহমান",
                role = "STAFF"
            )
        )
        composeTestRule.waitForIdle()
        assertTrue(staffVm.uiState.value.scopedRoutines.isEmpty())
        assertFalse(staffVm.uiState.value.canViewRoutines)
        assertFalse(staffVm.uiState.value.canManageCalendar)
        assertEquals(2, staffVm.uiState.value.filteredEvents.size)
        assertEquals(listOf("n_cal"), staffVm.uiState.value.scopedNotifications.map { it.id })
    }

    @Test
    fun `admin publish workflow batch-publishes drafts and deduplicates notifications`() {
        val nowMillis = System.currentTimeMillis()
        val upcomingStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date(nowMillis + 2L * 24L * 3600L * 1000L))
        val farFutureExamStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date(nowMillis + 30L * 24L * 3600L * 1000L))
        val repo = FakeRoutineCalendarRepository(
            initialRoutines = sampleRoutines(),
            initialEvents = sampleEvents(upcomingDateStr = upcomingStr, examDateStr = farFutureExamStr)
        )
        val adminVm = RoutineCalendarViewModel(
            repository = repo,
            userRole = UserRole.SCHOOL_ADMIN,
            profile = SchoolUserProfile(userId = "adm_1", fullName = "অ্যাডমিন", role = "SCHOOL_ADMIN")
        )
        composeTestRule.waitForIdle()

        assertEquals(1, adminVm.uiState.value.draftSlotCountInScope)

        // Publish draft & notify once
        adminVm.publishFilteredRoutineAndNotify()
        composeTestRule.waitForIdle()
        assertEquals(0, adminVm.uiState.value.draftSlotCountInScope)
        assertEquals(1, repo.notificationsFlow.value.size)

        // Second publish of identical state must NOT create duplicate notification
        adminVm.publishFilteredRoutineAndNotify()
        composeTestRule.waitForIdle()
        assertEquals(1, repo.notificationsFlow.value.size)

        // Upcoming calendar event reminder sync creates once, then deduplicates
        adminVm.syncUpcomingEventReminders()
        composeTestRule.waitForIdle()
        assertEquals(2, repo.notificationsFlow.value.size)

        adminVm.syncUpcomingEventReminders()
        composeTestRule.waitForIdle()
        assertEquals(2, repo.notificationsFlow.value.size)
    }

    @Test
    fun `admin dashboard UI surfaces conflict warning in slot editor and exports routine PDF`() {
        val repo = FakeRoutineCalendarRepository(
            initialRoutines = sampleRoutines(),
            initialTeachers = listOf(TeacherRecord(id = "t1", teacherId = "TEA-01", fullName = "আব্দুল্লাহ আল মামুন"))
        )
        val fakePdf = FakePdfExporter()
        val adminProfile = SchoolUserProfile(
            userId = "adm_ui",
            fullName = "প্রধান অ্যাডমিন",
            schoolCode = "UD-101",
            role = "SCHOOL_ADMIN"
        )
        val vm = RoutineCalendarViewModel(
            repository = repo,
            userRole = UserRole.SCHOOL_ADMIN,
            profile = adminProfile,
            pdfExporter = fakePdf
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                RoutineCalendarDashboardScreen(
                    userRole = UserRole.SCHOOL_ADMIN,
                    profile = adminProfile,
                    viewModel = vm
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("admin_routine_management_content").assertIsDisplayed()

        // Trigger PDF export
        composeTestRule.onNodeWithTag("export_routine_pdf_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, fakePdf.exportCalls)
        composeTestRule.onNodeWithTag("exported_pdf_banner").assertIsDisplayed()

        // Open new slot dialog -> default class 10 Sec A Sunday 09:00 AM conflicts with rt_1 -> alert displayed, Save disabled
        composeTestRule.onNodeWithTag("admin_routine_management_content")
            .performScrollToNode(hasTestTag("admin_add_routine_slot_button"))
        composeTestRule.onNodeWithTag("admin_add_routine_slot_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("routine_slot_editor_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("routine_conflict_alert").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_save_routine_button").assertIsNotEnabled()

        // Change time to non-overlapping 12:00 PM - 12:45 PM, subject & teacher -> conflict clears, Save enabled
        composeTestRule.onNodeWithTag("editor_subject_input").performScrollTo().performTextReplacement("জীববিজ্ঞান")
        composeTestRule.onNodeWithTag("editor_teacher_input").performScrollTo().performTextReplacement("নতুন শিক্ষক")
        composeTestRule.onNodeWithTag("editor_start_time_input").performScrollTo().performTextReplacement("12:00 PM")
        composeTestRule.onNodeWithTag("editor_end_time_input").performScrollTo().performTextReplacement("12:45 PM")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("editor_save_routine_button").assertIsEnabled()
        composeTestRule.onNodeWithTag("editor_save_routine_button").performClick()
        composeTestRule.waitForIdle()

        assertTrue(repo.routinesFlow.value.any { it.subjectName == "জীববিজ্ঞান" })
    }

    @Test
    fun `staff dashboard UI hides PDF and admin actions and displays read-only calendar with category filters`() {
        val repo = FakeRoutineCalendarRepository(
            initialRoutines = sampleRoutines(),
            initialEvents = sampleEvents("16-12-2026")
        )
        val staffProfile = SchoolUserProfile(
            userId = "stf_ui",
            fullName = "আনিসুর রহমান",
            role = "STAFF"
        )
        val staffVm = RoutineCalendarViewModel(
            repository = repo,
            userRole = UserRole.STAFF,
            profile = staffProfile
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                RoutineCalendarDashboardScreen(
                    userRole = UserRole.STAFF,
                    profile = staffProfile,
                    viewModel = staffVm
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("staff_calendar_only_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("export_routine_pdf_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("calendar_add_event_button").assertDoesNotExist()

        // Filter to EXAM events only -> holiday card hidden, exam card shown
        composeTestRule.onNodeWithTag("calendar_filter_EXAM").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("academic_calendar_panel")
            .performScrollToNode(hasTestTag("calendar_event_card_ev_exam"))
        composeTestRule.onNodeWithTag("calendar_event_card_ev_exam").assertIsDisplayed()
        composeTestRule.onNodeWithTag("calendar_event_card_ev_holiday").assertDoesNotExist()
    }

    @Test
    fun `guardian UI renders multi-child chips and updates routine table when switching child`() {
        val repo = FakeRoutineCalendarRepository(
            initialRoutines = sampleRoutines(),
            initialStudents = listOf(
                StudentRecord(
                    id = "c1",
                    studentId = "STU-101",
                    fullName = "সাদিয়া জাহান",
                    academicYear = "2026",
                    className = "শ্রেণি ১০",
                    section = "শাখা ক",
                    guardianName = "মোঃ করিম",
                    guardianMobile = "01811223344"
                ),
                StudentRecord(
                    id = "c2",
                    studentId = "STU-202",
                    fullName = "রাফি ইসলাম",
                    academicYear = "2026",
                    className = "শ্রেণি ৯",
                    section = "শাখা খ",
                    guardianName = "মোঃ করিম",
                    guardianMobile = "01811223344"
                )
            )
        )
        val guardianProfile = SchoolUserProfile(
            userId = "gua_ui",
            fullName = "মোঃ করিম",
            mobileNumber = "01811223344",
            role = "GUARDIAN"
        )
        val vm = RoutineCalendarViewModel(
            repository = repo,
            userRole = UserRole.GUARDIAN,
            profile = guardianProfile,
            currentWeekdayProvider = { "রবিবার" },
            currentTimeMinutesProvider = { 8 * 60 }
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                RoutineCalendarDashboardScreen(
                    userRole = UserRole.GUARDIAN,
                    profile = guardianProfile,
                    viewModel = vm
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("guardian_routine_context_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guardian_child_chip_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guardian_child_chip_1").assertIsDisplayed()
        composeTestRule.onNodeWithText("পদার্থবিজ্ঞান", substring = true).assertIsDisplayed()

        composeTestRule.onNodeWithTag("guardian_child_chip_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("গণিত", substring = true).assertIsDisplayed()
    }
}
