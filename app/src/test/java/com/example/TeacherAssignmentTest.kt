package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.example.data.AcademicRepository
import com.example.data.DuplicateClassTeacherException
import com.example.data.TeacherAssignmentRepository
import com.example.data.TeacherRepository
import com.example.model.AcademicYearRecord
import com.example.model.AccountStatus
import com.example.model.AssignmentStatus
import com.example.model.ClassRecord
import com.example.model.ClassTeacherAssignment
import com.example.model.SchoolAcademicCatalog
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.SubjectRecord
import com.example.model.SubjectTeacherAssignment
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.security.AppPermission
import com.example.security.UdbhashPermissionEvaluator
import com.example.ui.navigation.UdbhashNavigationRegistry
import com.example.ui.teacher.ClassTeacherPanelScreen
import com.example.ui.teacher.SubjectTeacherPanelScreen
import com.example.ui.teacher.TeacherAssignmentViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TeacherAssignmentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun makeProfile(
        uid: String,
        role: UserRole,
        status: AccountStatus = AccountStatus.APPROVED
    ) = SchoolUserProfile(
        userId = uid,
        fullName = "Test ${role.name}",
        schoolCode = "UD-101",
        mobileNumber = "01710000001",
        role = role.name,
        accountStatus = status.name
    )

    private val sampleTeachers = listOf(
        TeacherRecord(
            id = "doc_t1",
            teacherId = "TCH-01",
            fullName = "মোঃ কামরুল ইসলাম",
            photoUrl = "https://example.com/kamrul.jpg",
            designation = "সিনিয়র শিক্ষক",
            mobileNumber = "01711223344",
            employmentStatus = "ACTIVE"
        ),
        TeacherRecord(
            id = "doc_t2",
            teacherId = "TCH-02",
            fullName = "নাজমুন নাহার",
            photoUrl = null,
            designation = "সহকারী শিক্ষক",
            mobileNumber = "01811223355",
            employmentStatus = "ACTIVE"
        )
    )

    @Test
    fun rbacEvaluatorGrantsManageOnlyToAdminAndProtectsContactInfo() {
        val admin = makeProfile("u_admin", UserRole.ADMIN)
        assertTrue(UdbhashPermissionEvaluator.hasPermission(admin, AppPermission.MANAGE_TEACHER_ASSIGNMENTS))
        assertTrue(UdbhashPermissionEvaluator.hasPermission(admin, AppPermission.VIEW_TEACHER_ASSIGNMENTS))
        assertTrue(UdbhashPermissionEvaluator.hasPermission(admin, AppPermission.VIEW_TEACHER_CONTACT_INFO))

        listOf(UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER).forEach { role ->
            val p = makeProfile("u_${role.name}", role)
            assertTrue("View allowed for $role", UdbhashPermissionEvaluator.canViewTeacherAssignments(p))
            assertFalse("Manage denied for $role", UdbhashPermissionEvaluator.canManageTeacherAssignments(p))
            assertTrue("Contact visible for $role", UdbhashPermissionEvaluator.canViewTeacherContactInfo(p))
        }

        listOf(UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.GUARDIAN, UserRole.EDUCATION_ENTHUSIAST).forEach { role ->
            val p = makeProfile("u_${role.name}", role)
            assertTrue("View allowed for $role", UdbhashPermissionEvaluator.canViewTeacherAssignments(p))
            assertFalse("Manage denied for $role", UdbhashPermissionEvaluator.canManageTeacherAssignments(p))
            assertFalse("Contact hidden for $role", UdbhashPermissionEvaluator.canViewTeacherContactInfo(p))
        }

        val pending = makeProfile("u_pending", UserRole.ADMIN, AccountStatus.PENDING)
        assertFalse(UdbhashPermissionEvaluator.canViewTeacherAssignments(pending))
        assertFalse(UdbhashPermissionEvaluator.canManageTeacherAssignments(pending))
    }

    @Test
    fun academicCatalogMapsClasses6To8SectionsAnd9To10Streams() {
        val class6 = SchoolAcademicCatalog.defaultClasses.first { it.classId == "CLASS_6" }
        val class9 = SchoolAcademicCatalog.defaultClasses.first { it.classId == "CLASS_9" }
        assertEquals(listOf("শাখা ক", "শাখা খ", "শাখা গ"), class6.sections)
        assertEquals(listOf("বিজ্ঞান", "মানবিক", "ব্যবসায় শিক্ষা"), class9.sections)
        assertEquals("CLASS_10", SchoolAcademicCatalog.canonicalClassId("দশম শ্রেণি"))
    }

    @Test
    fun navigationRegistryIncludesBothTeacherPanelsAcrossAllRoles() {
        UserRole.entries.forEach { role ->
            val routes = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(role).map { it.route }
            assertTrue("Class Teacher Panel missing for $role", "adm_class_teachers" in routes)
            assertTrue("Subject Teacher Panel missing for $role", "adm_subject_teachers" in routes)
        }
    }

    @Test
    fun adminCrudEnforcesSingleActiveClassTeacherUnlessOverriddenAndPreservesTeacherRecord() = runTest {
        val fakeRepo = FakeTeacherAssignmentRepository()
        val fakeTeachers = FakeTeacherRepository(sampleTeachers)
        val fakeAcademic = FakeAcademicRepository()
        val vm = TeacherAssignmentViewModel(
            assignmentRepository = fakeRepo,
            teacherRepository = fakeTeachers,
            academicRepository = fakeAcademic,
            profile = makeProfile("u_admin", UserRole.ADMIN)
        )
        advanceUntilIdle()

        val class6 = SchoolAcademicCatalog.defaultClasses.first { it.classId == "CLASS_6" }
        val class9 = SchoolAcademicCatalog.defaultClasses.first { it.classId == "CLASS_9" }

        // 1. Assign TCH-01 to Class 6 শাখা ক
        var firstSaved = false
        vm.saveClassTeacherAssignment(
            teacher = sampleTeachers[0],
            classOption = class6,
            section = "শাখা ক",
            status = AssignmentStatus.ACTIVE,
            onSuccess = { firstSaved = true }
        )
        advanceUntilIdle()
        assertTrue(firstSaved)
        assertEquals(1, vm.uiState.value.allClassTeachers.size)
        val item1 = vm.uiState.value.allClassTeachers.first()
        assertEquals("https://example.com/kamrul.jpg", item1.resolvedPhotoUrl)
        assertEquals("01711223344", item1.resolvedMobile)

        // 2. Duplicate active teacher for same Class 6 শাখা ক fails with conflict callback
        var conflictMessage = ""
        vm.saveClassTeacherAssignment(
            teacher = sampleTeachers[1],
            classOption = class6,
            section = "শাখা ক",
            status = AssignmentStatus.ACTIVE,
            allowMultipleActive = false,
            onDuplicateConflict = { conflictMessage = it }
        )
        advanceUntilIdle()
        assertTrue(conflictMessage.isNotBlank())
        assertEquals(1, vm.uiState.value.allClassTeachers.size)

        // 3. Admin override saves second active class teacher
        var overrideSaved = false
        vm.saveClassTeacherAssignment(
            teacher = sampleTeachers[1],
            classOption = class6,
            section = "শাখা ক",
            status = AssignmentStatus.ACTIVE,
            allowMultipleActive = true,
            onSuccess = { overrideSaved = true }
        )
        advanceUntilIdle()
        assertTrue(overrideSaved)
        assertEquals(2, vm.uiState.value.allClassTeachers.size)

        // 4. Multi-class Subject Teacher assignment + filtering
        val mathSub = SchoolAcademicCatalog.defaultSubjects.first { it.subjectId == "SUB_MTH" }
        vm.saveSubjectTeacherAssignment(
            teacher = sampleTeachers[0],
            subject = mathSub,
            selectedClassIds = listOf(class9.classId, "CLASS_10"),
            section = "বিজ্ঞান",
            status = AssignmentStatus.ACTIVE
        )
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.allSubjectTeachers.size)
        assertEquals(listOf("CLASS_9", "CLASS_10"), vm.uiState.value.allSubjectTeachers.first().assignment.classIds)

        vm.setSubjectClassFilter("CLASS_10")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.filteredSubjectTeachers.size)
        vm.setSubjectClassFilter("CLASS_6")
        advanceUntilIdle()
        assertEquals(0, vm.uiState.value.filteredSubjectTeachers.size)

        // 5. Deleting assignment removes ONLY assignment doc, NOT TeacherRecord
        val idToDelete = vm.uiState.value.allClassTeachers.first().assignment.id
        vm.deleteClassTeacherAssignment(idToDelete)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.allClassTeachers.size)
        assertEquals(2, vm.uiState.value.teachers.size)
    }

    @Test
    fun guardianViewHidesCrudButtonsAndTeacherMobileNumber() = runTest {
        val fakeRepo = FakeTeacherAssignmentRepository(
            initialClassAssignments = listOf(
                ClassTeacherAssignment(
                    id = "ct_1",
                    teacherId = "TCH-01",
                    teacherName = "মোঃ কামরুল ইসলাম",
                    classId = "CLASS_9",
                    className = "নবম শ্রেণি",
                    section = "বিজ্ঞান",
                    status = "ACTIVE"
                )
            ),
            initialSubjectAssignments = listOf(
                SubjectTeacherAssignment(
                    id = "st_1",
                    teacherId = "TCH-02",
                    teacherName = "নাজমুন নাহার",
                    subjectId = "SUB_BNG",
                    subjectName = "বাংলা",
                    classIds = listOf("CLASS_6", "CLASS_7"),
                    section = "শাখা ক",
                    status = "ACTIVE"
                )
            )
        )
        val vm = TeacherAssignmentViewModel(
            assignmentRepository = fakeRepo,
            teacherRepository = FakeTeacherRepository(sampleTeachers),
            academicRepository = FakeAcademicRepository(),
            profile = makeProfile("u_guardian", UserRole.GUARDIAN)
        )
        advanceUntilIdle()

        assertFalse(vm.uiState.value.canManageAssignments)
        assertFalse(vm.uiState.value.canViewTeacherContact)
        assertNull(vm.uiState.value.allClassTeachers.first().resolvedMobile)

        // Attempted write by non-admin is blocked by ViewModel guard
        vm.deleteClassTeacherAssignment("ct_1")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.allClassTeachers.size)

        composeRule.setContent {
            MyApplicationTheme {
                ClassTeacherPanelScreen(viewModel = vm)
            }
        }
        composeRule.onNodeWithTag("class_teacher_panel_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("class_teacher_card_ct_1").assertIsDisplayed()
        composeRule.onNodeWithTag("add_class_teacher_button").assertDoesNotExist()
        composeRule.onNodeWithTag("edit_class_teacher_ct_1").assertDoesNotExist()
        composeRule.onNodeWithTag("delete_class_teacher_ct_1").assertDoesNotExist()
    }

    @Test
    fun adminSeesCrudControlsInSubjectTeacherPanel() = runTest {
        val fakeRepo = FakeTeacherAssignmentRepository(
            initialSubjectAssignments = listOf(
                SubjectTeacherAssignment(
                    id = "st_1",
                    teacherId = "TCH-02",
                    teacherName = "নাজমুন নাহার",
                    subjectId = "SUB_BNG",
                    subjectName = "বাংলা",
                    classIds = listOf("CLASS_6", "CLASS_7"),
                    section = "শাখা ক",
                    status = "ACTIVE"
                )
            )
        )
        val vm = TeacherAssignmentViewModel(
            assignmentRepository = fakeRepo,
            teacherRepository = FakeTeacherRepository(sampleTeachers),
            academicRepository = FakeAcademicRepository(),
            profile = makeProfile("u_admin", UserRole.ADMIN)
        )
        advanceUntilIdle()

        composeRule.setContent {
            MyApplicationTheme {
                SubjectTeacherPanelScreen(viewModel = vm)
            }
        }
        composeRule.onNodeWithTag("subject_teacher_panel_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("add_subject_teacher_button").assertIsDisplayed()
        composeRule.onNodeWithTag("subject_teacher_card_st_1").assertIsDisplayed()
        composeRule.onNodeWithText("নাজমুন নাহার").assertIsDisplayed()
        composeRule.onNodeWithTag("edit_subject_teacher_st_1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("delete_subject_teacher_st_1").performScrollTo().assertIsDisplayed()
    }

    private class FakeTeacherAssignmentRepository(
        initialClassAssignments: List<ClassTeacherAssignment> = emptyList(),
        initialSubjectAssignments: List<SubjectTeacherAssignment> = emptyList()
    ) : TeacherAssignmentRepository {
        private val classFlow = MutableStateFlow(initialClassAssignments)
        private val subjectFlow = MutableStateFlow(initialSubjectAssignments)
        private var seq = 1

        override fun observeClassTeacherAssignments(): Flow<List<ClassTeacherAssignment>> = classFlow.asStateFlow()
        override fun observeSubjectTeacherAssignments(): Flow<List<SubjectTeacherAssignment>> = subjectFlow.asStateFlow()

        override suspend fun saveClassTeacherAssignment(
            assignment: ClassTeacherAssignment,
            allowMultipleActive: Boolean
        ): Result<Unit> {
            val status = assignment.resolvedStatus
            if (!allowMultipleActive && status == AssignmentStatus.ACTIVE) {
                val dup = classFlow.value.firstOrNull {
                    it.id != assignment.id &&
                        it.resolvedStatus == AssignmentStatus.ACTIVE &&
                        SchoolAcademicCatalog.canonicalClassId(it.classId) == SchoolAcademicCatalog.canonicalClassId(assignment.classId) &&
                        it.section.trim().equals(assignment.section.trim(), ignoreCase = true)
                }
                if (dup != null) {
                    return Result.failure(DuplicateClassTeacherException("Already assigned to ${dup.teacherName}"))
                }
            }
            val id = assignment.id.ifBlank { "ct_${seq++}" }
            val saved = assignment.copy(id = id)
            classFlow.value = classFlow.value.filterNot { it.id == id } + saved
            return Result.success(Unit)
        }

        override suspend fun deleteClassTeacherAssignment(assignmentId: String): Result<Unit> {
            classFlow.value = classFlow.value.filterNot { it.id == assignmentId }
            return Result.success(Unit)
        }

        override suspend fun saveSubjectTeacherAssignment(assignment: SubjectTeacherAssignment): Result<Unit> {
            val id = assignment.id.ifBlank { "st_${seq++}" }
            val saved = assignment.copy(id = id)
            subjectFlow.value = subjectFlow.value.filterNot { it.id == id } + saved
            return Result.success(Unit)
        }

        override suspend fun deleteSubjectTeacherAssignment(assignmentId: String): Result<Unit> {
            subjectFlow.value = subjectFlow.value.filterNot { it.id == assignmentId }
            return Result.success(Unit)
        }
    }

    private class FakeTeacherRepository(
        initialTeachers: List<TeacherRecord>
    ) : TeacherRepository {
        private val flow = MutableStateFlow(initialTeachers)
        override fun getTeachersFlow(): Flow<List<TeacherRecord>> = flow.asStateFlow()
        override suspend fun addTeacher(teacher: TeacherRecord): Result<Unit> = Result.success(Unit)
        override suspend fun updateTeacher(teacher: TeacherRecord): Result<Unit> = Result.success(Unit)
        override suspend fun deactivateTeacher(teacherId: String): Result<Unit> = Result.success(Unit)
        override suspend fun updateTeacherPhoto(teacherId: String, photoUrl: String?): Result<Unit> = Result.success(Unit)
    }

    private class FakeAcademicRepository : AcademicRepository {
        override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> = flowOf(emptyList())
        override fun getClassesFlow(): Flow<List<ClassRecord>> = flowOf(emptyList())
        override fun getSectionsFlow(): Flow<List<SectionRecord>> = flowOf(emptyList())
        override fun getSubjectsFlow(): Flow<List<SubjectRecord>> = flowOf(emptyList())
        override suspend fun addAcademicYear(year: AcademicYearRecord): Result<Unit> = Result.success(Unit)
        override suspend fun addClass(cls: ClassRecord): Result<Unit> = Result.success(Unit)
        override suspend fun archiveClass(classId: String): Result<Unit> = Result.success(Unit)
        override suspend fun addSection(sec: SectionRecord): Result<Unit> = Result.success(Unit)
        override suspend fun addSubject(subj: SubjectRecord): Result<Unit> = Result.success(Unit)
    }
}
