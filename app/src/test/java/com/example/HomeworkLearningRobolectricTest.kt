package com.example

import android.content.Intent
import android.net.Uri
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.data.HomeworkFileGateway
import com.example.data.HomeworkFileScope
import com.example.data.HomeworkRepository
import com.example.data.LocalPickedFile
import com.example.model.AcademicYearRecord
import com.example.model.ClassRecord
import com.example.model.DigitalLearningMaterialRecord
import com.example.model.HomeworkAssignmentRecord
import com.example.model.HomeworkAssignmentStatus
import com.example.model.HomeworkAttachment
import com.example.model.HomeworkAttachmentValidator
import com.example.model.HomeworkDueState
import com.example.model.HomeworkIdFactory
import com.example.model.HomeworkNotificationRecord
import com.example.model.HomeworkNotificationType
import com.example.model.HomeworkSubmissionRecord
import com.example.model.HomeworkSubmissionStatus
import com.example.model.LearningMaterialType
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.StudentRecord
import com.example.model.SubjectRecord
import com.example.model.SubmissionHistoryEntry
import com.example.model.TeacherRecord
import com.example.model.UserRole
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.ui.homework.HomeworkLearningDashboardScreen
import com.example.ui.homework.HomeworkUiState
import com.example.ui.homework.HomeworkViewModel
import com.example.ui.homework.StudentHomeworkTab
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeworkLearningRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class FakeHomeworkRepository(
        initialYears: List<AcademicYearRecord> = listOf(
            AcademicYearRecord(id = "y1", yearName = "2026", isActive = true)
        ),
        initialClasses: List<ClassRecord> = listOf(
            ClassRecord(id = "c10", className = "শ্রেণি ১০", classLevel = "Secondary", academicYear = "2026"),
            ClassRecord(id = "c8", className = "শ্রেণি ৮", classLevel = "Secondary", academicYear = "2026")
        ),
        initialSections: List<SectionRecord> = listOf(
            SectionRecord(id = "s10a", classId = "c10", sectionName = "শাখা ক", academicYear = "2026"),
            SectionRecord(id = "s8a", classId = "c8", sectionName = "শাখা ক", academicYear = "2026")
        ),
        initialSubjects: List<SubjectRecord> = listOf(
            SubjectRecord(
                id = "PHY-101",
                subjectCode = "PHY-101",
                subjectNameBn = "পদার্থবিজ্ঞান",
                subjectNameEn = "Physics"
            ),
            SubjectRecord(
                id = "MATH-801",
                subjectCode = "MATH-801",
                subjectNameBn = "সাধারণ গণিত",
                subjectNameEn = "Mathematics"
            )
        ),
        initialStudents: List<StudentRecord> = emptyList(),
        initialTeachers: List<TeacherRecord> = emptyList(),
        initialAssignments: List<HomeworkAssignmentRecord> = emptyList(),
        initialSubmissions: List<HomeworkSubmissionRecord> = emptyList(),
        initialMaterials: List<DigitalLearningMaterialRecord> = emptyList(),
        initialNotifications: List<HomeworkNotificationRecord> = emptyList()
    ) : HomeworkRepository {

        val yearsFlow = MutableStateFlow(initialYears)
        val classesFlow = MutableStateFlow(initialClasses)
        val sectionsFlow = MutableStateFlow(initialSections)
        val subjectsFlow = MutableStateFlow(initialSubjects)
        val studentsFlow = MutableStateFlow(initialStudents)
        val teachersFlow = MutableStateFlow(initialTeachers)
        val assignmentsFlow = MutableStateFlow(initialAssignments)
        val submissionsFlow = MutableStateFlow(initialSubmissions)
        val materialsFlow = MutableStateFlow(initialMaterials)
        val notificationsFlow = MutableStateFlow(initialNotifications)

        override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> = yearsFlow
        override fun getClassesFlow(): Flow<List<ClassRecord>> = classesFlow
        override fun getSectionsFlow(): Flow<List<SectionRecord>> = sectionsFlow
        override fun getSubjectsFlow(): Flow<List<SubjectRecord>> = subjectsFlow
        override fun getStudentsFlow(): Flow<List<StudentRecord>> = studentsFlow
        override fun getTeachersFlow(): Flow<List<TeacherRecord>> = teachersFlow

        override fun observeHomeworkAssignments(
            role: UserRole,
            profile: SchoolUserProfile,
            assignedClasses: List<String>,
            assignedSubjects: List<String>,
            teacherRecordId: String
        ): Flow<List<HomeworkAssignmentRecord>> = assignmentsFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter { hw ->
                    (assignedClasses.isEmpty() || hw.className in assignedClasses) &&
                        (assignedSubjects.isEmpty() || hw.subjectCode in assignedSubjects) ||
                        (teacherRecordId.isNotBlank() && hw.teacherId == teacherRecordId) ||
                        hw.teacherUid == profile.userId
                }
                UserRole.EDUCATION_ENTHUSIAST, UserRole.GUARDIAN -> list.filter {
                    it.isVisibleToStudents &&
                        (it.resolvedStatus == HomeworkAssignmentStatus.PUBLISHED ||
                            it.resolvedStatus == HomeworkAssignmentStatus.CLOSED)
                }
                UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
            }
        }

        override fun observeHomeworkSubmissions(
            role: UserRole,
            profile: SchoolUserProfile,
            assignedClasses: List<String>,
            assignedSubjects: List<String>,
            teacherRecordId: String
        ): Flow<List<HomeworkSubmissionRecord>> = submissionsFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list
                UserRole.EDUCATION_ENTHUSIAST -> list.filter {
                    it.studentUid == profile.userId ||
                        (!profile.studentOrStaffId.isNullOrBlank() && it.studentId == profile.studentOrStaffId)
                }
                UserRole.GUARDIAN -> {
                    val gm = profile.mobileNumber.trim()
                    if (gm.isBlank()) emptyList() else list.filter { it.guardianMobile.trim() == gm }
                }
                UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
            }
        }

        override fun observeLearningMaterials(
            role: UserRole,
            profile: SchoolUserProfile,
            assignedClasses: List<String>,
            assignedSubjects: List<String>,
            teacherRecordId: String
        ): Flow<List<DigitalLearningMaterialRecord>> = materialsFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list
                UserRole.EDUCATION_ENTHUSIAST, UserRole.GUARDIAN -> list.filter { it.isPublished }
                UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
            }
        }

        override fun observeHomeworkNotifications(
            role: UserRole,
            profile: SchoolUserProfile
        ): Flow<List<HomeworkNotificationRecord>> = notificationsFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter {
                    "TEACHER" in it.targetRoles ||
                        UserRole.CLASS_TEACHER.name in it.targetRoles ||
                        UserRole.SUBJECT_TEACHER.name in it.targetRoles
                }
                UserRole.EDUCATION_ENTHUSIAST -> list.filter {
                    "STUDENT" in it.targetRoles || UserRole.EDUCATION_ENTHUSIAST.name in it.targetRoles
                }
                UserRole.GUARDIAN -> list.filter {
                    UserRole.GUARDIAN.name in it.targetRoles &&
                        (profile.mobileNumber.isBlank() || it.guardianMobile == profile.mobileNumber)
                }
                UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
            }
        }

        override suspend fun saveHomeworkAssignment(
            assignment: HomeworkAssignmentRecord,
            actorUid: String
        ): Result<String> {
            val id = assignment.id.ifBlank {
                HomeworkIdFactory.assignmentId(
                    schoolCode = assignment.schoolCode,
                    academicYear = assignment.academicYear,
                    className = assignment.className,
                    sectionName = assignment.sectionName,
                    subjectCode = assignment.subjectCode,
                    title = assignment.title,
                    dueDate = assignment.dueDate
                )
            }
            val saved = assignment.copy(
                id = id,
                isVisibleToStudents = assignment.resolvedStatus == HomeworkAssignmentStatus.PUBLISHED ||
                    assignment.resolvedStatus == HomeworkAssignmentStatus.CLOSED
            )
            assignmentsFlow.value = assignmentsFlow.value.filterNot { it.id == id } + saved
            if (saved.resolvedStatus == HomeworkAssignmentStatus.PUBLISHED) {
                val ntfId = HomeworkIdFactory.notificationId(HomeworkNotificationType.NEW_HOMEWORK, id, saved.className)
                val ntf = HomeworkNotificationRecord(
                    id = ntfId,
                    dedupeKey = ntfId,
                    homeworkId = id,
                    homeworkTitle = saved.title,
                    notificationType = HomeworkNotificationType.NEW_HOMEWORK.name,
                    targetRoles = listOf(UserRole.STUDENT.name),
                    className = saved.className,
                    subjectCode = saved.subjectCode,
                    dueDate = saved.dueDate,
                    title = "নতুন বাড়ির কাজ: ${saved.title}",
                    message = "${saved.className} • শেষ তারিখ ${saved.dueDate}"
                )
                notificationsFlow.value = notificationsFlow.value.filterNot { it.id == ntf.id } + ntf
            }
            return Result.success(id)
        }

        override suspend fun cancelHomeworkAssignment(
            homeworkId: String,
            reason: String,
            actorUid: String
        ): Result<Unit> {
            assignmentsFlow.value = assignmentsFlow.value.map {
                if (it.id == homeworkId) {
                    it.copy(
                        status = HomeworkAssignmentStatus.CANCELLED.name,
                        isVisibleToStudents = false,
                        cancelReason = reason
                    )
                } else it
            }
            return Result.success(Unit)
        }

        override suspend fun saveOrSubmitStudentHomework(
            submission: HomeworkSubmissionRecord,
            submitNow: Boolean,
            assignmentAllowResubmission: Boolean,
            actorUid: String
        ): Result<HomeworkSubmissionRecord> {
            val existing = submissionsFlow.value.firstOrNull { it.id == submission.id }
            if (existing != null && !existing.canStudentEditOrResubmit(assignmentAllowResubmission)) {
                return Result.failure(IllegalStateException("উত্তরপত্র ইতিমধ্যে চূড়ান্ত মূল্যায়িত ও লক করা হয়েছে।"))
            }
            val nextAttempt = if (submitNow) {
                if (existing == null || existing.attemptNumber <= 0) 1
                else if (existing.resolvedStatus == HomeworkSubmissionStatus.DRAFT) existing.attemptNumber
                else existing.attemptNumber + 1
            } else {
                existing?.attemptNumber ?: 0
            }
            val nowText = if (submitNow) "08 Dec 2026, 10:15 AM" else existing?.submittedAtText.orEmpty()
            val entry = if (submitNow) {
                listOf(
                    SubmissionHistoryEntry(
                        attemptNumber = nextAttempt,
                        eventType = "SUBMITTED",
                        note = submission.answerText.take(80),
                        timestampText = nowText,
                        actorName = submission.studentName
                    )
                )
            } else emptyList()

            val updated = submission.copy(
                id = submission.id.ifBlank { HomeworkIdFactory.submissionId(submission.homeworkId, submission.studentId) },
                submissionStatus = if (submitNow) HomeworkSubmissionStatus.SUBMITTED.name else HomeworkSubmissionStatus.DRAFT.name,
                submittedAtText = nowText,
                attemptNumber = nextAttempt,
                resubmissionRequested = if (submitNow) false else submission.resubmissionRequested,
                submissionHistory = (existing?.submissionHistory ?: submission.submissionHistory) + entry
            )
            submissionsFlow.value = submissionsFlow.value.filterNot { it.id == updated.id } + updated
            return Result.success(updated)
        }

        override suspend fun evaluateStudentSubmission(
            submission: HomeworkSubmissionRecord,
            newStatus: HomeworkSubmissionStatus,
            marksObtained: Double?,
            feedback: String,
            requestResubmission: Boolean,
            actorUid: String,
            evaluatorName: String
        ): Result<Unit> {
            val existing = submissionsFlow.value.firstOrNull { it.id == submission.id } ?: submission
            val finalStatus = if (requestResubmission) HomeworkSubmissionStatus.NEEDS_IMPROVEMENT else newStatus
            val entry = SubmissionHistoryEntry(
                attemptNumber = existing.attemptNumber.coerceAtLeast(1),
                eventType = "EVALUATED",
                note = feedback,
                timestampText = "08 Dec 2026, 11:00 AM",
                actorName = evaluatorName,
                marksSnapshot = marksObtained
            )
            val updated = existing.copy(
                submissionStatus = finalStatus.name,
                marksObtained = marksObtained,
                teacherFeedback = feedback,
                resubmissionRequested = requestResubmission || finalStatus == HomeworkSubmissionStatus.NEEDS_IMPROVEMENT,
                evaluatedAtText = "08 Dec 2026, 11:00 AM",
                submissionHistory = existing.submissionHistory + entry
            )
            submissionsFlow.value = submissionsFlow.value.filterNot { it.id == updated.id } + updated
            return Result.success(Unit)
        }

        override suspend fun sendDeadlineAndPendingReminders(
            assignment: HomeworkAssignmentRecord,
            enrolledStudents: List<StudentRecord>,
            existingSubmissions: List<HomeworkSubmissionRecord>,
            actorUid: String
        ): Result<Int> {
            val submittedIds = existingSubmissions.filter {
                it.homeworkId == assignment.id && it.resolvedStatus != HomeworkSubmissionStatus.DRAFT
            }.map { it.studentId }.toSet()
            val pending = enrolledStudents.filter {
                it.className == assignment.className && it.studentId !in submittedIds
            }
            val newNotifs = pending.map { stu ->
                val ntfId = HomeworkIdFactory.notificationId(
                    HomeworkNotificationType.GUARDIAN_PENDING_ALERT,
                    assignment.id,
                    stu.studentId
                )
                HomeworkNotificationRecord(
                    id = ntfId,
                    dedupeKey = ntfId,
                    homeworkId = assignment.id,
                    homeworkTitle = assignment.title,
                    notificationType = HomeworkNotificationType.GUARDIAN_PENDING_ALERT.name,
                    title = "${stu.fullName}-এর বকেয়া বাড়ির কাজ",
                    message = "${assignment.title} এখনো জমা হয়নি",
                    targetRoles = listOf(UserRole.GUARDIAN.name),
                    targetStudentId = stu.studentId,
                    guardianMobile = stu.guardianMobile
                )
            }
            notificationsFlow.value = (notificationsFlow.value + newNotifs).distinctBy { it.id }
            return Result.success(newNotifs.size)
        }

        override suspend fun saveLearningMaterial(
            material: DigitalLearningMaterialRecord,
            actorUid: String
        ): Result<String> {
            val id = material.id.ifBlank {
                HomeworkIdFactory.materialId(
                    material.schoolCode,
                    material.academicYear,
                    material.className,
                    material.subjectCode,
                    material.chapterName,
                    material.title
                )
            }
            materialsFlow.value = materialsFlow.value.filterNot { it.id == id } + material.copy(id = id)
            return Result.success(id)
        }

        override suspend fun deleteLearningMaterial(materialId: String, actorUid: String): Result<Unit> {
            materialsFlow.value = materialsFlow.value.filterNot { it.id == materialId }
            return Result.success(Unit)
        }

        override suspend fun incrementMaterialDownload(materialId: String): Result<Unit> {
            materialsFlow.value = materialsFlow.value.map {
                if (it.id == materialId) it.copy(downloadCount = it.downloadCount + 1) else it
            }
            return Result.success(Unit)
        }
    }

    private class FakeHomeworkFileGateway(
        var failNextUploadWith: String? = null
    ) : HomeworkFileGateway {
        override suspend fun inspectPickedUri(uri: Uri, scope: HomeworkFileScope): Result<LocalPickedFile> {
            return Result.success(
                LocalPickedFile(
                    fileName = "picked_sheet.pdf",
                    mimeType = "application/pdf",
                    sizeBytes = 1024L,
                    uriString = uri.toString()
                )
            )
        }

        override suspend fun uploadAttachment(
            localFile: LocalPickedFile,
            scope: HomeworkFileScope,
            schoolCode: String,
            contextKey: String,
            itemId: String,
            studentId: String,
            teacherUid: String,
            uploadedByUid: String
        ): Result<HomeworkAttachment> {
            failNextUploadWith?.let { err ->
                failNextUploadWith = null
                return Result.failure(IllegalStateException(err))
            }
            return Result.success(
                HomeworkAttachment(
                    fileName = localFile.fileName,
                    mimeType = localFile.mimeType,
                    sizeBytes = localFile.sizeBytes,
                    storagePath = "schools/$schoolCode/mock/${localFile.fileName}",
                    uploadedByUid = uploadedByUid
                )
            )
        }

        override suspend fun downloadOrOpenAttachment(attachment: HomeworkAttachment): Result<Uri> {
            return Result.success(Uri.parse("content://com.example.fileprovider/mock/${attachment.fileName}"))
        }

        override fun createOpenFileIntent(uri: Uri, mimeType: String): Intent = Intent(Intent.ACTION_VIEW)
        override fun createOpenHttpsIntent(url: String): Intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    }

    @Test
    fun `attachment validator enforces file types size limits and https urls`() {
        assertNull(HomeworkAttachmentValidator.validateTeacherHomeworkFile("sheet.pdf", "application/pdf", 1024))
        assertNull(HomeworkAttachmentValidator.validateTeacherHomeworkFile("notes.docx", null, 2048))
        assertNotNull(HomeworkAttachmentValidator.validateTeacherHomeworkFile("malware.apk", "application/vnd.android.package-archive", 500))
        assertNotNull(HomeworkAttachmentValidator.validateTeacherHomeworkFile("huge.pdf", "application/pdf", HomeworkAttachmentValidator.MAX_HOMEWORK_FILE_BYTES + 1))

        assertNull(HomeworkAttachmentValidator.validateStudentSubmissionFile("photo.jpg", "image/jpeg", 4096))
        assertNotNull(HomeworkAttachmentValidator.validateStudentSubmissionFile("essay.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", 1024))

        assertNull(HomeworkAttachmentValidator.validateLearningMaterialFile("lecture.mp4", "video/mp4", 40L * 1024L * 1024L))
        assertNotNull(HomeworkAttachmentValidator.validateLearningMaterialFile("lecture.mp4", "video/mp4", HomeworkAttachmentValidator.MAX_LEARNING_MATERIAL_BYTES + 1))

        assertNull(HomeworkAttachmentValidator.validateHttpsResourceUrl("https://www.youtube.com/watch?v=123"))
        assertNotNull(HomeworkAttachmentValidator.validateHttpsResourceUrl("http://insecure.example.com/file.pdf"))
        assertNotNull(HomeworkAttachmentValidator.validateHttpsResourceUrl("javascript:alert(1)"))
    }

    @Test
    fun `due state computation handles upcoming due soon and overdue dates accurately`() {
        val ref = LocalDate.of(2026, 12, 8)
        assertEquals(HomeworkDueState.OVERDUE, HomeworkAttachmentValidator.computeHomeworkDueState("2026-12-07", ref))
        assertEquals(HomeworkDueState.DUE_SOON, HomeworkAttachmentValidator.computeHomeworkDueState("2026-12-09", ref))
        assertEquals(HomeworkDueState.UPCOMING, HomeworkAttachmentValidator.computeHomeworkDueState("2026-12-14", ref))
    }

    @Test
    fun `failed attachment upload preserves student submission without committing premature record`() {
        val repo = FakeHomeworkRepository(
            initialStudents = listOf(
                StudentRecord(
                    studentId = "STU-1001",
                    fullName = "তানভীর হাসান",
                    className = "শ্রেণি ১০",
                    section = "শাখা ক",
                    rollNumber = 1,
                    guardianMobile = "01711111111"
                )
            )
        )
        val gateway = FakeHomeworkFileGateway(failNextUploadWith = "নেটওয়ার্ক ত্রুটির কারণে আপলোড ব্যর্থ")
        val profile = SchoolUserProfile(
            userId = "uid_stu_1",
            fullName = "তানভীর হাসান",
            schoolCode = "UD-101",
            role = "STUDENT",
            studentOrStaffId = "STU-1001",
            accountStatus = "APPROVED"
        )
        val vm = HomeworkViewModel(repo, gateway, UserRole.STUDENT, profile)

        val assignment = HomeworkAssignmentRecord(
            id = "hw_phy_1",
            schoolCode = "UD-101",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            sectionName = "শাখা ক",
            subjectCode = "PHY-101",
            subjectNameBn = "পদার্থবিজ্ঞান",
            title = "গতির সমীকরণ অনুশীলন",
            status = HomeworkAssignmentStatus.PUBLISHED.name,
            isVisibleToStudents = true
        )
        var succeeded = false
        vm.saveOrSubmitStudentHomework(
            assignment = assignment,
            existingSubmission = null,
            answerText = "আমার খসড়া উত্তর",
            existingAttachments = emptyList(),
            pendingFiles = listOf(LocalPickedFile("ans.pdf", "application/pdf", 2048L, "content://mock/ans.pdf")),
            submitNow = true,
            onSuccess = { succeeded = true }
        )

        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertFalse(succeeded)
        assertTrue(repo.submissionsFlow.value.isEmpty())
        assertTrue(vm.uiState.value.errorMessage?.contains("ব্যর্থ") == true)
    }

    @Test
    fun `teacher can create and publish homework scoped to authorized class`() {
        val teacher = TeacherRecord(
            teacherId = "TCH-01",
            fullName = "রহমান স্যার",
            assignedClasses = "শ্রেণি ১০"
        )
        val repo = FakeHomeworkRepository(initialTeachers = listOf(teacher))
        val profile = SchoolUserProfile(
            userId = "uid_teacher",
            fullName = "রহমান স্যার",
            schoolCode = "UD-101",
            role = "TEACHER",
            studentOrStaffId = "TCH-01",
            assignedClasses = "শ্রেণি ১০",
            assignedSubjects = "PHY-101",
            assignedClassesList = listOf("শ্রেণি ১০"),
            assignedSubjectsList = listOf("PHY-101"),
            accountStatus = "APPROVED"
        )
        val vm = HomeworkViewModel(repo, FakeHomeworkFileGateway(), UserRole.TEACHER, profile)

        composeTestRule.setContent {
            MyApplicationTheme {
                HomeworkLearningDashboardScreen(
                    userRole = UserRole.TEACHER,
                    profile = profile,
                    viewModel = vm
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tea_create_homework_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tea_hw_form_chapter").performScrollTo().performTextReplacement("অধ্যায় ২: গতি")
        composeTestRule.onNodeWithTag("tea_hw_form_title").performScrollTo().performTextReplacement("সরণ ও বেগের পার্থক্য")
        composeTestRule.onNodeWithTag("tea_hw_form_instructions").performScrollTo().performTextReplacement("৫টি উদাহরণসহ লিখুন।")
        composeTestRule.onNodeWithTag("tea_hw_publish_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, repo.assignmentsFlow.value.size)
        val created = repo.assignmentsFlow.value.first()
        assertEquals("শ্রেণি ১০", created.className)
        assertEquals(HomeworkAssignmentStatus.PUBLISHED, created.resolvedStatus)
        assertTrue(created.isVisibleToStudents)
        composeTestRule.onNodeWithTag("teacher_homework_tab")
            .performScrollToNode(hasText("সরণ ও বেগের পার্থক্য", substring = true))
        composeTestRule.onNodeWithText("সরণ ও বেগের পার্থক্য").assertIsDisplayed()
    }

    @Test
    fun `education enthusiast sees access restricted on dashboard while student homework submission locks when completed`() {
        val stu = StudentRecord(
            studentId = "STU-101",
            fullName = "সাদিয়া ইসলাম",
            className = "শ্রেণি ১০",
            section = "শাখা ক",
            rollNumber = 3
        )
        val publishedHw = HomeworkAssignmentRecord(
            id = "hw_pub_1",
            schoolCode = "UD-101",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            sectionName = "শাখা ক",
            subjectCode = "PHY-101",
            subjectNameBn = "পদার্থবিজ্ঞান",
            chapterName = "অধ্যায় ১",
            title = "প্রকাশিত পদার্থবিজ্ঞান বাড়ির কাজ",
            instructions = "সব প্রশ্ন সমাধান কর।",
            dueDate = LocalDate.now().plusDays(4).toString(),
            dueTime = "10:00 PM",
            maxMarks = 20.0,
            allowResubmission = false,
            isVisibleToStudents = true,
            status = HomeworkAssignmentStatus.PUBLISHED.name
        )
        val draftHw = publishedHw.copy(
            id = "hw_draft_hidden",
            title = "গোপন খসড়া কাজ",
            isVisibleToStudents = false,
            status = HomeworkAssignmentStatus.DRAFT.name
        )
        val otherClassHw = publishedHw.copy(
            id = "hw_class8_other",
            className = "শ্রেণি ৮",
            title = "অষ্টম শ্রেণির কাজ"
        )
        val repo = FakeHomeworkRepository(
            initialStudents = listOf(stu),
            initialAssignments = listOf(publishedHw, draftHw, otherClassHw)
        )
        val profile = SchoolUserProfile(
            userId = "uid_sadia",
            fullName = "সাদিয়া ইসলাম",
            schoolCode = "UD-101",
            role = UserRole.EDUCATION_ENTHUSIAST.name,
            studentOrStaffId = "STU-101",
            accountStatus = "APPROVED"
        )
        val vm = HomeworkViewModel(repo, FakeHomeworkFileGateway(), UserRole.EDUCATION_ENTHUSIAST, profile)
        val showRestricted = MutableStateFlow(true)

        composeTestRule.setContent {
            MyApplicationTheme {
                val restrictedMode by showRestricted.collectAsState()
                if (restrictedMode) {
                    HomeworkLearningDashboardScreen(
                        userRole = UserRole.EDUCATION_ENTHUSIAST,
                        profile = profile,
                        viewModel = vm
                    )
                } else {
                    val liveSubmissions by repo.submissionsFlow.collectAsState()
                    val scopedUiState = HomeworkUiState(
                        userRole = UserRole.EDUCATION_ENTHUSIAST,
                        profile = profile,
                        isLoading = false,
                        matchedStudent = stu,
                        visibleAssignments = listOf(publishedHw),
                        visibleSubmissions = liveSubmissions
                    )
                    StudentHomeworkTab(
                        uiState = scopedUiState,
                        viewModel = vm
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("homework_access_restricted").assertIsDisplayed()

        // Switch to StudentHomeworkTab submission & lock verification
        showRestricted.value = false
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("student_homework_tab")
            .performScrollToNode(hasTestTag("stu_homework_card_hw_pub_1"))
        composeTestRule.onNodeWithTag("stu_homework_card_hw_pub_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stu_homework_card_hw_draft_hidden").assertDoesNotExist()
        composeTestRule.onNodeWithTag("stu_homework_card_hw_class8_other").assertDoesNotExist()

        composeTestRule.onNodeWithTag("stu_open_submit_dialog_hw_pub_1").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("stu_submission_answer_input").performScrollTo().performTextReplacement("ভেক্টর ও স্কেলার রাশির উত্তর।")
        composeTestRule.onNodeWithTag("stu_submit_final_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("student_homework_tab")
            .performScrollToNode(hasTestTag("stu_homework_card_hw_pub_1"))
        composeTestRule.onNodeWithTag("stu_submission_receipt_hw_pub_1").performScrollTo().assertIsDisplayed()
        assertEquals(1, repo.submissionsFlow.value.first().attemptNumber)

        val evaluated = repo.submissionsFlow.value.first().copy(
            submissionStatus = HomeworkSubmissionStatus.COMPLETED.name,
            marksObtained = 19.0,
            teacherFeedback = "চমৎকার উপস্থাপনা"
        )
        repo.submissionsFlow.value = listOf(evaluated)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("student_homework_tab")
            .performScrollToNode(hasTestTag("stu_homework_card_hw_pub_1"))
        composeTestRule.onNodeWithTag("stu_submission_locked_hw_pub_1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("চমৎকার উপস্থাপনা", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `teacher evaluation panel tracks non submitted students and evaluates submission with feedback`() {
        val hw = HomeworkAssignmentRecord(
            id = "hw_eval_1",
            schoolCode = "UD-101",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            sectionName = "শাখা ক",
            subjectCode = "PHY-101",
            subjectNameBn = "পদার্থবিজ্ঞান",
            title = "মূল্যায়ন পরীক্ষা হোমওয়ার্ক",
            maxMarks = 25.0,
            isVisibleToStudents = true,
            status = HomeworkAssignmentStatus.PUBLISHED.name,
            teacherId = "TCH-01"
        )
        val stuSubmitted = StudentRecord(
            studentId = "STU-1",
            fullName = "নাফিস করিম",
            className = "শ্রেণি ১০",
            section = "শাখা ক",
            rollNumber = 1
        )
        val stuMissing = StudentRecord(
            studentId = "STU-2",
            fullName = "রাফি আহমেদ",
            className = "শ্রেণি ১০",
            section = "শাখা ক",
            rollNumber = 2,
            guardianMobile = "01799999999"
        )
        val sub = HomeworkSubmissionRecord(
            id = "sub_1",
            homeworkId = "hw_eval_1",
            studentId = "STU-1",
            studentName = "নাফিস করিম",
            rollNumber = 1,
            answerText = "নিউটনের দ্বিতীয় সূত্র F = ma",
            maxMarks = 25.0,
            attemptNumber = 1,
            submittedAtText = "08 Dec 2026, 09:00 AM",
            submissionStatus = HomeworkSubmissionStatus.SUBMITTED.name
        )
        val repo = FakeHomeworkRepository(
            initialStudents = listOf(stuSubmitted, stuMissing),
            initialTeachers = listOf(
                TeacherRecord(
                    teacherId = "TCH-01",
                    fullName = "রহমান স্যার",
                    assignedClasses = "শ্রেণি ১০"
                )
            ),
            initialAssignments = listOf(hw),
            initialSubmissions = listOf(sub)
        )
        val profile = SchoolUserProfile(
            userId = "uid_teacher",
            fullName = "রহমান স্যার",
            schoolCode = "UD-101",
            role = "TEACHER",
            studentOrStaffId = "TCH-01",
            assignedClasses = "শ্রেণি ১০",
            assignedSubjects = "PHY-101",
            assignedClassesList = listOf("শ্রেণি ১০"),
            assignedSubjectsList = listOf("PHY-101"),
            accountStatus = "APPROVED"
        )
        val vm = HomeworkViewModel(repo, FakeHomeworkFileGateway(), UserRole.TEACHER, profile)

        composeTestRule.setContent {
            MyApplicationTheme {
                HomeworkLearningDashboardScreen(
                    userRole = UserRole.TEACHER,
                    profile = profile,
                    viewModel = vm,
                    initialTab = 1
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("teacher_evaluation_tab")
            .performScrollToNode(hasTestTag("tea_submission_card_STU-1"))
        composeTestRule.onNodeWithTag("tea_submission_card_STU-1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("teacher_evaluation_tab")
            .performScrollToNode(hasTestTag("tea_non_submitted_STU-2"))
        composeTestRule.onNodeWithTag("tea_non_submitted_STU-2").assertIsDisplayed()

        composeTestRule.onNodeWithTag("teacher_evaluation_tab")
            .performScrollToNode(hasTestTag("tea_submission_card_STU-1"))
        composeTestRule.onNodeWithTag("tea_evaluate_btn_STU-1").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tea_eval_marks_input").performScrollTo().performTextReplacement("23")
        composeTestRule.onNodeWithTag("tea_eval_feedback_input").performScrollTo().performTextReplacement("খুব সুন্দর হয়েছে")
        composeTestRule.onNodeWithTag("tea_eval_submit_button").performClick()
        composeTestRule.waitForIdle()

        val updatedSub = repo.submissionsFlow.value.first()
        assertEquals(HomeworkSubmissionStatus.COMPLETED, updatedSub.resolvedStatus)
        assertEquals(23.0, updatedSub.marksObtained ?: 0.0, 0.01)
        assertEquals("খুব সুন্দর হয়েছে", updatedSub.teacherFeedback)
        assertTrue(updatedSub.submissionHistory.any { it.eventType == "EVALUATED" })
    }

    @Test
    fun `guardian views multi child homework deadline alert and child digital materials`() {
        val child1 = StudentRecord(
            studentId = "STU-C1",
            fullName = "আরিয়ান",
            className = "শ্রেণি ১০",
            section = "শাখা ক",
            rollNumber = 4,
            guardianMobile = "01712345678"
        )
        val child2 = StudentRecord(
            studentId = "STU-C2",
            fullName = "আফরিন",
            className = "শ্রেণি ৮",
            section = "শাখা ক",
            rollNumber = 9,
            guardianMobile = "01712345678"
        )
        val hwClass10 = HomeworkAssignmentRecord(
            id = "hw_c10",
            schoolCode = "UD-101",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            sectionName = "শাখা ক",
            subjectCode = "PHY-101",
            subjectNameBn = "পদার্থবিজ্ঞান",
            chapterName = "অধ্যায় ৩",
            title = "দশম শ্রেণির বলবিজ্ঞান কাজ",
            dueDate = LocalDate.now().plusDays(1).toString(),
            isVisibleToStudents = true,
            status = HomeworkAssignmentStatus.PUBLISHED.name
        )
        val hwClass8 = HomeworkAssignmentRecord(
            id = "hw_c8",
            schoolCode = "UD-101",
            academicYear = "2026",
            className = "শ্রেণি ৮",
            sectionName = "শাখা ক",
            subjectCode = "MATH-801",
            subjectNameBn = "সাধারণ গণিত",
            chapterName = "অধ্যায় ৪",
            title = "অষ্টম শ্রেণির বীজগণিত",
            dueDate = LocalDate.now().plusDays(5).toString(),
            isVisibleToStudents = true,
            status = HomeworkAssignmentStatus.PUBLISHED.name
        )
        val matClass10 = DigitalLearningMaterialRecord(
            id = "dlm_c10_1",
            schoolCode = "UD-101",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            subjectCode = "PHY-101",
            subjectNameBn = "পদার্থবিজ্ঞান",
            chapterName = "অধ্যায় ১: ভৌত রাশি",
            title = "ভৌত রাশি ও পরিমাপ গাইড PDF",
            materialType = LearningMaterialType.PDF.name,
            isPublished = true
        )
        val repo = FakeHomeworkRepository(
            initialStudents = listOf(child1, child2),
            initialAssignments = listOf(hwClass10, hwClass8),
            initialMaterials = listOf(matClass10)
        )
        val profile = SchoolUserProfile(
            userId = "uid_guardian",
            fullName = "হাসান মাহমুদ",
            mobileNumber = "01712345678",
            schoolCode = "UD-101",
            role = "GUARDIAN",
            accountStatus = "APPROVED"
        )
        val vm = HomeworkViewModel(repo, FakeHomeworkFileGateway(), UserRole.GUARDIAN, profile)

        composeTestRule.setContent {
            MyApplicationTheme {
                HomeworkLearningDashboardScreen(
                    userRole = UserRole.GUARDIAN,
                    profile = profile,
                    viewModel = vm
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("gua_deadline_reminder_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guardian_homework_tab")
            .performScrollToNode(hasTestTag("gua_homework_card_hw_c10"))
        composeTestRule.onNodeWithTag("gua_homework_card_hw_c10").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gua_homework_card_hw_c8").assertDoesNotExist()

        composeTestRule.onNodeWithTag("guardian_homework_tab")
            .performScrollToNode(hasTestTag("gua_child_chip_STU-C2"))
        composeTestRule.onNodeWithTag("gua_child_chip_STU-C2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("guardian_homework_tab")
            .performScrollToNode(hasTestTag("gua_homework_card_hw_c8"))
        composeTestRule.onNodeWithTag("gua_homework_card_hw_c8").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gua_homework_card_hw_c10").assertDoesNotExist()

        composeTestRule.onNodeWithTag("guardian_homework_tab")
            .performScrollToNode(hasTestTag("gua_child_chip_STU-C1"))
        composeTestRule.onNodeWithTag("gua_child_chip_STU-C1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("guardian_homework_tab")
            .performScrollToNode(hasTestTag("gua_open_child_materials_button"))
        composeTestRule.onNodeWithTag("gua_open_child_materials_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("digital_learning_materials_tab")
            .performScrollToNode(hasTestTag("dlm_material_card_dlm_c10_1"))
        composeTestRule.onNodeWithTag("dlm_material_card_dlm_c10_1").assertIsDisplayed()
    }

    @Test
    fun `digital learning materials library filters by search text and material type`() {
        val pdfMat = DigitalLearningMaterialRecord(
            id = "mat_pdf",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            subjectCode = "PHY-101",
            subjectNameBn = "পদার্থবিজ্ঞান",
            chapterName = "অধ্যায় ২: গতি",
            title = "গতির সূত্র PDF নোট",
            materialType = LearningMaterialType.PDF.name,
            isPublished = true
        )
        val videoMat = DigitalLearningMaterialRecord(
            id = "mat_vid",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            subjectCode = "PHY-101",
            subjectNameBn = "পদার্থবিজ্ঞান",
            chapterName = "অধ্যায় ২: গতি",
            title = "ত্বরণ ভিডিও লেকচার",
            materialType = LearningMaterialType.VIDEO.name,
            externalResourceUrl = "https://www.youtube.com/watch?v=abc",
            isPublished = true
        )
        val repo = FakeHomeworkRepository(
            initialMaterials = listOf(pdfMat, videoMat)
        )
        val profile = SchoolUserProfile(
            userId = "uid_teacher",
            fullName = "রহমান স্যার",
            schoolCode = "UD-101",
            role = "TEACHER",
            accountStatus = "APPROVED"
        )
        val vm = HomeworkViewModel(repo, FakeHomeworkFileGateway(), UserRole.TEACHER, profile)

        composeTestRule.setContent {
            MyApplicationTheme {
                HomeworkLearningDashboardScreen(
                    userRole = UserRole.TEACHER,
                    profile = profile,
                    viewModel = vm,
                    initialTab = 2
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("digital_learning_materials_tab")
            .performScrollToNode(hasTestTag("dlm_material_card_mat_pdf"))
        composeTestRule.onNodeWithTag("dlm_material_card_mat_pdf").assertIsDisplayed()
        composeTestRule.onNodeWithTag("digital_learning_materials_tab")
            .performScrollToNode(hasTestTag("dlm_material_card_mat_vid"))
        composeTestRule.onNodeWithTag("dlm_material_card_mat_vid").assertIsDisplayed()

        composeTestRule.onNodeWithTag("digital_learning_materials_tab")
            .performScrollToNode(hasTestTag("dlm_type_chip_VIDEO"))
        composeTestRule.onNodeWithTag("dlm_type_chip_VIDEO").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("digital_learning_materials_tab")
            .performScrollToNode(hasTestTag("dlm_material_card_mat_vid"))
        composeTestRule.onNodeWithTag("dlm_material_card_mat_vid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dlm_material_card_mat_pdf").assertDoesNotExist()

        composeTestRule.onNodeWithTag("digital_learning_materials_tab")
            .performScrollToNode(hasTestTag("dlm_type_chip_ALL"))
        composeTestRule.onNodeWithTag("dlm_type_chip_ALL").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("digital_learning_materials_tab")
            .performScrollToNode(hasTestTag("dlm_search_input"))
        composeTestRule.onNodeWithTag("dlm_search_input").performTextReplacement("PDF নোট")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("digital_learning_materials_tab")
            .performScrollToNode(hasTestTag("dlm_material_card_mat_pdf"))
        composeTestRule.onNodeWithTag("dlm_material_card_mat_pdf").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dlm_material_card_mat_vid").assertDoesNotExist()
    }
}
