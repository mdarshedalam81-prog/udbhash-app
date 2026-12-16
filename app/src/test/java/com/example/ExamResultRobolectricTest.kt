package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.ExamRepository
import com.example.model.AcademicYearRecord
import com.example.model.ClassRecord
import com.example.model.ExamAuditLog
import com.example.model.ExamIdFactory
import com.example.model.ExamLifecycleStatus
import com.example.model.ExamNotificationRecord
import com.example.model.ExamNotificationType
import com.example.model.ExamResultCalculator
import com.example.model.ExamResultOutcome
import com.example.model.ExamSubjectSchedule
import com.example.model.ExamType
import com.example.model.ExaminationRecord
import com.example.model.GradeRuleBracket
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
import com.example.ui.exam.AndroidExamMarksheetPdfExporter
import com.example.ui.exam.ExamResultDashboardScreen
import com.example.ui.exam.ExamViewModel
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
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExamResultRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class FakeExamRepository(
        initialYears: List<AcademicYearRecord> = listOf(AcademicYearRecord(id = "y1", yearName = "2026", isActive = true)),
        initialClasses: List<ClassRecord> = emptyList(),
        initialSections: List<SectionRecord> = emptyList(),
        initialSubjects: List<SubjectRecord> = emptyList(),
        initialStudents: List<StudentRecord> = emptyList(),
        initialTeachers: List<TeacherRecord> = emptyList(),
        initialPolicies: List<GradingPolicyRecord> = listOf(GradingPolicyRecord.nctbFivePointTemplate()),
        initialExams: List<ExaminationRecord> = emptyList(),
        initialSchedules: List<ExamSubjectSchedule> = emptyList(),
        initialMarks: List<StudentExamMarkRecord> = emptyList(),
        initialResults: List<StudentExamResultRecord> = emptyList(),
        initialAuditLogs: List<ExamAuditLog> = emptyList(),
        initialNotifications: List<ExamNotificationRecord> = emptyList()
    ) : ExamRepository {

        val yearsFlow = MutableStateFlow(initialYears)
        val classesFlow = MutableStateFlow(initialClasses)
        val sectionsFlow = MutableStateFlow(initialSections)
        val subjectsFlow = MutableStateFlow(initialSubjects)
        val studentsFlow = MutableStateFlow(initialStudents)
        val teachersFlow = MutableStateFlow(initialTeachers)
        val policiesFlow = MutableStateFlow(initialPolicies)
        val examsFlow = MutableStateFlow(initialExams)
        val schedulesFlow = MutableStateFlow(initialSchedules)
        val marksFlow = MutableStateFlow(initialMarks)
        val resultsFlow = MutableStateFlow(initialResults)
        val auditLogsFlow = MutableStateFlow(initialAuditLogs)
        val notificationsFlow = MutableStateFlow(initialNotifications)

        override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> = yearsFlow
        override fun getClassesFlow(): Flow<List<ClassRecord>> = classesFlow
        override fun getSectionsFlow(): Flow<List<SectionRecord>> = sectionsFlow
        override fun getSubjectsFlow(): Flow<List<SubjectRecord>> = subjectsFlow
        override fun getStudentsFlow(): Flow<List<StudentRecord>> = studentsFlow
        override fun getTeachersFlow(): Flow<List<TeacherRecord>> = teachersFlow
        override fun observeGradingPolicies(): Flow<List<GradingPolicyRecord>> = policiesFlow

        override fun observeExaminations(role: UserRole): Flow<List<ExaminationRecord>> = examsFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list
                UserRole.EDUCATION_ENTHUSIAST, UserRole.GUARDIAN -> list.filter { it.routinePublished || it.resultsPublished }
                UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
            }
        }

        override fun observeExamSchedules(role: UserRole): Flow<List<ExamSubjectSchedule>> = schedulesFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list
                UserRole.EDUCATION_ENTHUSIAST, UserRole.GUARDIAN -> list.filter { it.routinePublished }
                UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
            }
        }

        override fun observeStudentMarks(
            role: UserRole,
            profile: SchoolUserProfile,
            assignedTeacherClasses: List<String>,
            teacherRecordId: String
        ): Flow<List<StudentExamMarkRecord>> = marksFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter { rec ->
                    assignedTeacherClasses.any { it.equals(rec.className, ignoreCase = true) } ||
                        (teacherRecordId.isNotBlank() && rec.assignedTeacherId == teacherRecordId)
                }
                UserRole.EDUCATION_ENTHUSIAST -> list.filter {
                    it.resolvedSubmissionStatus == MarksSubmissionStatus.PUBLISHED &&
                        it.studentId == profile.studentOrStaffId
                }
                UserRole.GUARDIAN -> list.filter {
                    it.resolvedSubmissionStatus == MarksSubmissionStatus.PUBLISHED &&
                        it.guardianMobile == profile.mobileNumber
                }
                UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
            }
        }

        override fun observeStudentResults(
            role: UserRole,
            profile: SchoolUserProfile,
            assignedTeacherClasses: List<String>
        ): Flow<List<StudentExamResultRecord>> = resultsFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter { res ->
                    assignedTeacherClasses.any { it.equals(res.className, ignoreCase = true) }
                }
                UserRole.EDUCATION_ENTHUSIAST -> list.filter {
                    it.resolvedApprovalStatus == ResultApprovalStatus.PUBLISHED &&
                        it.studentId == profile.studentOrStaffId
                }
                UserRole.GUARDIAN -> list.filter {
                    it.resolvedApprovalStatus == ResultApprovalStatus.PUBLISHED &&
                        it.guardianMobile == profile.mobileNumber
                }
                UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
            }
        }

        override fun observeExamAuditLogs(role: UserRole, assignedTeacherClasses: List<String>): Flow<List<ExamAuditLog>> =
            auditLogsFlow.map { list ->
                when (role) {
                    UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                    UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter { log ->
                        assignedTeacherClasses.any { it.equals(log.className, ignoreCase = true) }
                    }
                    UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.GUARDIAN, UserRole.EDUCATION_ENTHUSIAST -> emptyList()
                }
            }

        override fun observeExamNotifications(role: UserRole, profile: SchoolUserProfile): Flow<List<ExamNotificationRecord>> =
            notificationsFlow.map { list ->
                when (role) {
                    UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                    UserRole.EDUCATION_ENTHUSIAST -> list.filter {
                        ("STUDENT" in it.targetRoles || "EDUCATION_ENTHUSIAST" in it.targetRoles) &&
                            (it.notificationType == ExamNotificationType.EXAM_ROUTINE.name || it.targetStudentId == profile.studentOrStaffId)
                    }
                    UserRole.GUARDIAN -> list.filter {
                        "GUARDIAN" in it.targetRoles && (it.notificationType == ExamNotificationType.EXAM_ROUTINE.name || it.guardianMobile == profile.mobileNumber)
                    }
                    UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter {
                        "TEACHER" in it.targetRoles || "CLASS_TEACHER" in it.targetRoles || "SUBJECT_TEACHER" in it.targetRoles
                    }
                    UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
                }
            }

        override suspend fun saveGradingPolicy(policy: GradingPolicyRecord, actorUid: String): Result<String> {
            val id = policy.id.ifBlank { "policy_${policiesFlow.value.size + 1}" }
            val next = policy.copy(id = id, createdBy = actorUid)
            policiesFlow.value = if (next.isDefault) {
                policiesFlow.value.filterNot { it.id == id }.map { it.copy(isDefault = false) } + next
            } else {
                policiesFlow.value.filterNot { it.id == id } + next
            }
            return Result.success(id)
        }

        override suspend fun saveExamination(exam: ExaminationRecord, actorUid: String): Result<String> {
            val id = exam.id.ifBlank {
                ExamIdFactory.examId(exam.schoolCode, exam.academicYear, exam.className, exam.examName)
            }
            val saved = exam.copy(id = id, createdBy = exam.createdBy.ifBlank { actorUid }, modifiedBy = actorUid)
            examsFlow.value = examsFlow.value.filterNot { it.id == id } + saved
            return Result.success(id)
        }

        override suspend fun cancelExamination(examId: String, reason: String, actorUid: String): Result<Unit> {
            if (reason.isBlank()) return Result.failure(IllegalArgumentException("Reason required"))
            examsFlow.value = examsFlow.value.map {
                if (it.id == examId) it.copy(status = ExamLifecycleStatus.CANCELLED.name, cancelReason = reason, modifiedBy = actorUid) else it
            }
            return Result.success(Unit)
        }

        override suspend fun saveSubjectSchedule(schedule: ExamSubjectSchedule, actorUid: String): Result<String> {
            val id = schedule.id.ifBlank { ExamIdFactory.scheduleId(schedule.examId, schedule.subjectCode) }
            val saved = schedule.copy(id = id, createdBy = actorUid, modifiedBy = actorUid)
            schedulesFlow.value = schedulesFlow.value.filterNot { it.id == id } + saved
            return Result.success(id)
        }

        override suspend fun publishExamRoutine(exam: ExaminationRecord, schedules: List<ExamSubjectSchedule>, actorUid: String): Result<Unit> {
            examsFlow.value = examsFlow.value.map {
                if (it.id == exam.id) it.copy(routinePublished = true, status = ExamLifecycleStatus.ROUTINE_PUBLISHED.name) else it
            }
            schedulesFlow.value = schedulesFlow.value.map {
                if (it.examId == exam.id) it.copy(routinePublished = true) else it
            }
            val notifId = ExamIdFactory.notificationId(exam.id, "ALL", ExamNotificationType.EXAM_ROUTINE)
            if (notificationsFlow.value.none { it.id == notifId }) {
                notificationsFlow.value += ExamNotificationRecord(
                    id = notifId,
                    dedupeKey = notifId,
                    examId = exam.id,
                    examName = exam.examName,
                    notificationType = ExamNotificationType.EXAM_ROUTINE.name,
                    title = "রুটিন প্রকাশিত: ${exam.examName}",
                    message = "${exam.className} শ্রেণির পরীক্ষার রুটিন প্রকাশিত হয়েছে।",
                    targetRoles = listOf("STUDENT", "GUARDIAN", "TEACHER"),
                    className = exam.className,
                    academicYear = exam.academicYear,
                    createdBy = actorUid
                )
            }
            return Result.success(Unit)
        }

        override suspend fun saveBulkSubjectMarks(
            exam: ExaminationRecord,
            schedule: ExamSubjectSchedule,
            policy: GradingPolicyRecord,
            marks: List<StudentExamMarkRecord>,
            submitForApproval: Boolean,
            actorUid: String,
            actorName: String,
            actorRole: String,
            correctionReason: String
        ): Result<Int> {
            val status = if (submitForApproval) MarksSubmissionStatus.SUBMITTED else MarksSubmissionStatus.DRAFT
            val nextList = marksFlow.value.toMutableList()
            val newLogs = mutableListOf<ExamAuditLog>()
            for (m in marks) {
                val id = ExamIdFactory.studentMarkId(exam.id, m.studentId, schedule.subjectCode)
                val existing = nextList.firstOrNull { it.id == id }
                val eval = ExamResultCalculator.evaluateSubjectMark(m.writtenMarks, m.mcqMarks, m.practicalMarks, m.otherMarks, schedule, policy)
                val updated = m.copy(
                    id = id,
                    totalMarks = eval.totalMarks,
                    maxMarks = eval.maxMarks,
                    percentage = eval.percentage,
                    letterGrade = eval.letterGrade,
                    gradePoint = eval.gradePoint,
                    isPassed = eval.isPassed,
                    submissionStatus = status.name,
                    modifiedBy = actorUid
                )
                nextList.removeAll { it.id == id }
                nextList.add(updated)
                if (existing != null && existing.totalMarks != updated.totalMarks) {
                    newLogs += ExamAuditLog(
                        id = "audit_${auditLogsFlow.value.size + newLogs.size + 1}",
                        examId = exam.id,
                        examName = exam.examName,
                        studentId = m.studentId,
                        studentName = m.studentName,
                        className = m.className,
                        subjectCode = schedule.subjectCode,
                        previousMarks = existing.totalMarks,
                        newMarks = updated.totalMarks,
                        previousStatus = existing.submissionStatus,
                        newStatus = updated.submissionStatus,
                        reason = correctionReason.ifBlank { "নম্বর হালনাগাদ" },
                        changedByUid = actorUid,
                        changedByName = actorName,
                        changedByRole = actorRole
                    )
                }
            }
            marksFlow.value = nextList
            auditLogsFlow.value = newLogs + auditLogsFlow.value
            schedulesFlow.value = schedulesFlow.value.map {
                if (it.id == schedule.id) it.copy(marksStatus = status.name) else it
            }
            return Result.success(marks.size)
        }

        override suspend fun processAndSaveResults(
            exam: ExaminationRecord,
            allExamMarks: List<StudentExamMarkRecord>,
            policy: GradingPolicyRecord,
            approveResults: Boolean,
            actorUid: String
        ): Result<List<StudentExamResultRecord>> {
            val status = if (approveResults) ResultApprovalStatus.APPROVED else ResultApprovalStatus.PENDING_REVIEW
            val grouped = allExamMarks.filter { it.examId == exam.id }.groupBy { it.studentId }
            val raw = grouped.values.mapNotNull { ExamResultCalculator.computeStudentResult(exam, it, policy, status) }
            val ranked = ExamResultCalculator.assignMeritRanks(raw)
            resultsFlow.value = resultsFlow.value.filterNot { it.examId == exam.id } + ranked
            examsFlow.value = examsFlow.value.map {
                if (it.id == exam.id) it.copy(status = if (approveResults) ExamLifecycleStatus.APPROVED.name else ExamLifecycleStatus.UNDER_REVIEW.name) else it
            }
            return Result.success(ranked)
        }

        override suspend fun publishExamResults(
            exam: ExaminationRecord,
            processedResults: List<StudentExamResultRecord>,
            examMarks: List<StudentExamMarkRecord>,
            examSchedules: List<ExamSubjectSchedule>,
            actorUid: String
        ): Result<Int> {
            resultsFlow.value = resultsFlow.value.map {
                if (it.examId == exam.id) it.copy(approvalStatus = ResultApprovalStatus.PUBLISHED.name, publishedBy = actorUid) else it
            }
            marksFlow.value = marksFlow.value.map {
                if (it.examId == exam.id) it.copy(submissionStatus = MarksSubmissionStatus.PUBLISHED.name) else it
            }
            schedulesFlow.value = schedulesFlow.value.map {
                if (it.examId == exam.id) it.copy(marksStatus = MarksSubmissionStatus.PUBLISHED.name) else it
            }
            examsFlow.value = examsFlow.value.map {
                if (it.id == exam.id) it.copy(resultsPublished = true, status = ExamLifecycleStatus.PUBLISHED.name) else it
            }
            val newNotifs = processedResults.mapNotNull { res ->
                val nid = ExamIdFactory.notificationId(exam.id, res.studentId, ExamNotificationType.RESULT_PUBLISHED)
                if (notificationsFlow.value.any { it.id == nid }) null else {
                    ExamNotificationRecord(
                        id = nid,
                        dedupeKey = nid,
                        examId = exam.id,
                        examName = exam.examName,
                        notificationType = ExamNotificationType.RESULT_PUBLISHED.name,
                        title = "ফলাফল প্রকাশিত: ${res.studentName}",
                        message = "${exam.examName}-এ GPA ${res.gpa} (${res.finalGrade})",
                        targetRoles = listOf("STUDENT", "GUARDIAN"),
                        targetStudentId = res.studentId,
                        guardianMobile = res.guardianMobile,
                        className = res.className,
                        createdBy = actorUid
                    )
                }
            }
            notificationsFlow.value = newNotifs + notificationsFlow.value
            return Result.success(newNotifs.size)
        }

        override suspend fun correctPublishedMark(
            exam: ExaminationRecord,
            schedule: ExamSubjectSchedule,
            existingMark: StudentExamMarkRecord,
            newWritten: Double,
            newMcq: Double,
            newPractical: Double,
            newOther: Double,
            reason: String,
            policy: GradingPolicyRecord,
            allExamMarks: List<StudentExamMarkRecord>,
            actorUid: String,
            actorName: String,
            actorRole: String
        ): Result<Unit> {
            if (reason.isBlank()) return Result.failure(IllegalArgumentException("Reason is required"))
            val eval = ExamResultCalculator.evaluateSubjectMark(newWritten, newMcq, newPractical, newOther, schedule, policy)
            val corrected = existingMark.copy(
                writtenMarks = newWritten,
                mcqMarks = newMcq,
                practicalMarks = newPractical,
                otherMarks = newOther,
                totalMarks = eval.totalMarks,
                percentage = eval.percentage,
                letterGrade = eval.letterGrade,
                gradePoint = eval.gradePoint,
                isPassed = eval.isPassed,
                correctionReason = reason
            )
            marksFlow.value = marksFlow.value.map { if (it.id == existingMark.id) corrected else it }
            auditLogsFlow.value = listOf(
                ExamAuditLog(
                    id = "audit_${auditLogsFlow.value.size + 1}",
                    examId = exam.id,
                    examName = exam.examName,
                    studentId = existingMark.studentId,
                    studentName = existingMark.studentName,
                    className = existingMark.className,
                    subjectCode = existingMark.subjectCode,
                    previousMarks = existingMark.totalMarks,
                    newMarks = eval.totalMarks,
                    previousStatus = existingMark.submissionStatus,
                    newStatus = existingMark.submissionStatus,
                    reason = reason,
                    changedByUid = actorUid,
                    changedByName = actorName,
                    changedByRole = actorRole
                )
            ) + auditLogsFlow.value

            val updatedMarksForExam = marksFlow.value.filter { it.examId == exam.id }
            val raw = updatedMarksForExam.groupBy { it.studentId }.values.mapNotNull {
                val prevStatus = resultsFlow.value.firstOrNull { r -> r.studentId == it.first().studentId && r.examId == exam.id }?.resolvedApprovalStatus ?: ResultApprovalStatus.PUBLISHED
                ExamResultCalculator.computeStudentResult(exam, it, policy, prevStatus, reason)
            }
            val ranked = ExamResultCalculator.assignMeritRanks(raw)
            resultsFlow.value = resultsFlow.value.filterNot { it.examId == exam.id } + ranked
            return Result.success(Unit)
        }
    }

    @Test
    fun policyDrivenCalculator_supportsNctbUniversityAndCustomScalesWithoutHardcoding() {
        val schedule = ExamSubjectSchedule(
            examId = "ex1",
            subjectCode = "PHY-101",
            subjectNameBn = "পদার্থবিজ্ঞান",
            maxWritten = 70.0,
            maxMcq = 30.0,
            totalMaxMarks = 100.0,
            passMarks = 33.0
        )
        // Case 1: NCTB 5.0 scale (76% -> A / 4.0)
        val nctbEval = ExamResultCalculator.evaluateSubjectMark(52.0, 24.0, 0.0, 0.0, schedule, GradingPolicyRecord.nctbFivePointTemplate())
        assertEquals(76.0, nctbEval.totalMarks, 0.01)
        assertEquals("A", nctbEval.letterGrade)
        assertEquals(4.0, nctbEval.gradePoint, 0.01)
        assertTrue(nctbEval.isPassed)

        // Case 2: University 4.0 scale (76% -> A / 3.75)
        val univEval = ExamResultCalculator.evaluateSubjectMark(52.0, 24.0, 0.0, 0.0, schedule, GradingPolicyRecord.universityFourPointTemplate())
        assertEquals("A", univEval.letterGrade)
        assertEquals(3.75, univEval.gradePoint, 0.01)

        // Case 3: Custom institutional 10.0 scale with pass >= 50
        val customPolicy = GradingPolicyRecord(
            id = "custom_10",
            policyName = "কাস্টম ১০ স্কেল",
            scaleMaxGpa = 10.0,
            optionalSubjectEnabled = false,
            requireAllCompulsoryPass = true,
            requireComponentWisePass = false,
            gradeRules = listOf(
                GradeRuleBracket("E", 90.0, 100.0, 10.0, true, "Excellent"),
                GradeRuleBracket("S", 50.0, 89.99, 7.0, true, "Satisfactory"),
                GradeRuleBracket("U", 0.0, 49.99, 0.0, false, "Unsatisfactory")
            )
        )
        val customSchedule = schedule.copy(passMarks = 50.0)
        val customPass = ExamResultCalculator.evaluateSubjectMark(40.0, 15.0, 0.0, 0.0, customSchedule, customPolicy)
        assertEquals("S", customPass.letterGrade)
        assertEquals(7.0, customPass.gradePoint, 0.01)
        assertTrue(customPass.isPassed)

        val customFail = ExamResultCalculator.evaluateSubjectMark(30.0, 10.0, 0.0, 0.0, customSchedule, customPolicy)
        assertEquals("U", customFail.letterGrade)
        assertFalse(customFail.isPassed)
    }

    @Test
    fun calculator_appliesOptionalSubjectBonusAndPropagatesCompulsoryFail() {
        val policy = GradingPolicyRecord.nctbFivePointTemplate()
        val exam = ExaminationRecord(id = "ex_annual", examName = "বার্ষিক ২০২৬", className = "দশম শ্রেণি")

        val passedMarks = listOf(
            StudentExamMarkRecord(examId = "ex_annual", studentId = "S1", studentName = "রাফি", rollNumber = 1, subjectCode = "BAN", totalMarks = 75.0, maxMarks = 100.0, gradePoint = 4.0, letterGrade = "A", isPassed = true, isOptional = false),
            StudentExamMarkRecord(examId = "ex_annual", studentId = "S1", studentName = "রাফি", rollNumber = 1, subjectCode = "MAT", totalMarks = 85.0, maxMarks = 100.0, gradePoint = 5.0, letterGrade = "A+", isPassed = true, isOptional = false),
            StudentExamMarkRecord(examId = "ex_annual", studentId = "S1", studentName = "রাফি", rollNumber = 1, subjectCode = "BIO", totalMarks = 82.0, maxMarks = 100.0, gradePoint = 5.0, letterGrade = "A+", isPassed = true, isOptional = true)
        )
        val res1 = ExamResultCalculator.computeStudentResult(exam, passedMarks, policy)!!
        assertEquals(4.5, res1.gpaWithoutOptional, 0.01)
        // Optional GP 5.0 - threshold 2.0 = 3.0 / 2 compulsory = 1.5, capped at 5.0!
        assertEquals(5.0, res1.gpa, 0.01)
        assertEquals(ExamResultOutcome.PASSED, res1.resolvedOutcome)

        // Single compulsory fail makes GPA = 0.0 and FAILED regardless of optional
        val failedMarks = listOf(
            passedMarks[0].copy(studentId = "S2", totalMarks = 20.0, gradePoint = 0.0, letterGrade = "F", isPassed = false),
            passedMarks[1].copy(studentId = "S2"),
            passedMarks[2].copy(studentId = "S2")
        )
        val res2 = ExamResultCalculator.computeStudentResult(exam, failedMarks, policy)!!
        assertEquals(0.0, res2.gpa, 0.01)
        assertEquals(ExamResultOutcome.FAILED, res2.resolvedOutcome)
        assertEquals(1, res2.failedSubjectCount)

        val ranked = ExamResultCalculator.assignMeritRanks(listOf(res2, res1))
        assertEquals(1, ranked.first { it.studentId == "S1" }.meritRank)
        assertEquals(0, ranked.first { it.studentId == "S2" }.meritRank)
    }

    @Test
    fun validationAndDeterministicIds_preventDuplicatesAndOutOfRangeMarks() {
        val schedule = ExamSubjectSchedule(
            examId = "ex1",
            subjectCode = "CHE-101",
            maxWritten = 50.0,
            maxMcq = 25.0,
            maxPractical = 25.0,
            maxOther = 0.0,
            totalMaxMarks = 100.0,
            passMarks = 33.0
        )
        assertEquals(
            ExamIdFactory.studentMarkId("ex1", "STU-01", "che-101"),
            ExamIdFactory.studentMarkId("ex1", "STU-01", "CHE-101")
        )
        assertNotNull(ExamResultCalculator.validateMarkInput(-1.0, 20.0, 20.0, 0.0, schedule))
        assertNotNull(ExamResultCalculator.validateMarkInput(55.0, 20.0, 20.0, 0.0, schedule))
        assertNotNull(ExamResultCalculator.validateMarkInput(40.0, 30.0, 20.0, 0.0, schedule))
        assertNotNull(ExamResultCalculator.validateMarkInput(40.0, 20.0, 26.0, 0.0, schedule))
        assertNull(ExamResultCalculator.validateMarkInput(45.0, 22.0, 23.0, 0.0, schedule))
    }

    @Test
    fun adminDashboard_showsZeroMetricsWhenEmpty_noFakeData() {
        val repo = FakeExamRepository()
        val admin = SchoolUserProfile(userId = "adm1", fullName = "অ্যাডমিন", role = UserRole.ADMIN.name, accountStatus = "APPROVED")
        val vm = ExamViewModel(repo, UserRole.ADMIN, admin)

        composeTestRule.setContent {
            MyApplicationTheme {
                ExamResultDashboardScreen(userRole = UserRole.ADMIN, profile = admin, viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("admin_exam_management_tab")
            .performScrollToNode(hasText("কোনো পরীক্ষা তৈরি করা হয়নি", substring = true))
        composeTestRule.onNodeWithText("কোনো পরীক্ষা তৈরি করা হয়নি").assertIsDisplayed()
        assertEquals(0, vm.uiState.value.adminOverview.totalExams)
        assertEquals(0, vm.uiState.value.adminOverview.publishedExams)
    }

    @Test
    fun teacherPanel_showsOnlyAuthorizedSubjectsAndSavesMarks() {
        val exam = ExaminationRecord(id = "ex1", examName = "অর্ধবার্ষিক ২০২৬", academicYear = "2026", className = "দশম শ্রেণি")
        val authorizedSch = ExamSubjectSchedule(
            id = "sch_phy", examId = "ex1", academicYear = "2026", className = "দশম শ্রেণি",
            subjectCode = "PHY-101", subjectNameBn = "পদার্থবিজ্ঞান", maxWritten = 70.0, maxMcq = 30.0,
            totalMaxMarks = 100.0, passMarks = 33.0, assignedTeacherId = "TCH-01"
        )
        val unauthorizedSch = ExamSubjectSchedule(
            id = "sch_che", examId = "ex1", academicYear = "2026", className = "দশম শ্রেণি",
            subjectCode = "CHE-101", subjectNameBn = "রসায়ন", maxWritten = 70.0, maxMcq = 30.0,
            totalMaxMarks = 100.0, passMarks = 33.0, assignedTeacherId = "TCH-99"
        )
        val student = StudentRecord(
            id = "s1", studentId = "STU-101", fullName = "আরিয়ান আহমেদ", academicYear = "2026",
            className = "দশম শ্রেণি", section = "শাখা ক", rollNumber = 1, guardianMobile = "01711111111"
        )
        val repo = FakeExamRepository(
            initialStudents = listOf(student),
            initialExams = listOf(exam),
            initialSchedules = listOf(authorizedSch, unauthorizedSch)
        )
        val teacher = SchoolUserProfile(
            userId = "t1", fullName = "মোঃ মামুন", role = UserRole.SUBJECT_TEACHER.name,
            accountStatus = "APPROVED", studentOrStaffId = "TCH-01",
            assignedSubjects = "PHY-101", assignedSubjectsList = listOf("PHY-101")
        )
        val vm = ExamViewModel(repo, UserRole.SUBJECT_TEACHER, teacher)

        composeTestRule.setContent {
            MyApplicationTheme {
                ExamResultDashboardScreen(userRole = UserRole.SUBJECT_TEACHER, profile = teacher, viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("marks_subject_chip_PHY-101").assertIsDisplayed()
        composeTestRule.onNodeWithTag("marks_subject_chip_CHE-101").assertDoesNotExist()

        composeTestRule.onNodeWithTag("marks_entry_tab")
            .performScrollToNode(hasTestTag("marks_row_STU-101"))
        composeTestRule.onNodeWithTag("mark_written_STU-101").performTextReplacement("60")
        composeTestRule.onNodeWithTag("mark_mcq_STU-101").performTextReplacement("25")
        composeTestRule.onNodeWithTag("marks_entry_tab").performScrollToNode(hasTestTag("marks_submit_approval_button"))
        composeTestRule.onNodeWithTag("marks_submit_approval_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, repo.marksFlow.value.size)
        assertEquals(85.0, repo.marksFlow.value.first().totalMarks, 0.01)
        assertEquals(MarksSubmissionStatus.SUBMITTED, repo.marksFlow.value.first().resolvedSubmissionStatus)
    }

    @Test
    fun studentAndGuardian_enforcePublishedPrivacyGate_andGuardianChildSwitching() {
        val child1 = StudentRecord(
            id = "s1", studentId = "STU-101", fullName = "আরিয়ান", academicYear = "2026",
            className = "দশম শ্রেণি", section = "শাখা ক", rollNumber = 1, guardianMobile = "01711111111"
        )
        val child2 = StudentRecord(
            id = "s2", studentId = "STU-202", fullName = "আফরিন", academicYear = "2026",
            className = "ষষ্ঠ শ্রেণি", section = "শাখা খ", rollNumber = 4, guardianMobile = "01711111111"
        )
        val draftOnlyResult = StudentExamResultRecord(
            id = "res1", examId = "ex1", examName = "বার্ষিক ২০২৬", className = "দশম শ্রেণি",
            studentId = "STU-101", studentName = "আরিয়ান", guardianMobile = "01711111111",
            gpa = 5.0, finalGrade = "A+", resultStatus = ExamResultOutcome.PASSED.name,
            approvalStatus = ResultApprovalStatus.APPROVED.name // NOT PUBLISHED!
        )
        val repo = FakeExamRepository(
            initialStudents = listOf(child1, child2),
            initialResults = listOf(draftOnlyResult)
        )
        val guardian = SchoolUserProfile(
            userId = "g1", fullName = "আব্দুল করিম", role = UserRole.GUARDIAN.name,
            accountStatus = "APPROVED", mobileNumber = "01711111111"
        )
        val vm = ExamViewModel(repo, UserRole.GUARDIAN, guardian)

        composeTestRule.setContent {
            MyApplicationTheme {
                ExamResultDashboardScreen(userRole = UserRole.GUARDIAN, profile = guardian, viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()
        // Unpublished results MUST remain hidden behind privacy notice
        composeTestRule.onNodeWithTag("unpublished_results_privacy_notice").assertIsDisplayed()
        composeTestRule.onNodeWithTag("marksheet_card_STU-101_ex1").assertDoesNotExist()

        // Publish child1 and child2 results
        repo.resultsFlow.value = listOf(
            draftOnlyResult.copy(approvalStatus = ResultApprovalStatus.PUBLISHED.name),
            StudentExamResultRecord(
                id = "res2", examId = "ex2", examName = "বার্ষিক ২০২৬", className = "ষষ্ঠ শ্রেণি",
                studentId = "STU-202", studentName = "আফরিন", guardianMobile = "01711111111",
                gpa = 4.75, finalGrade = "A", resultStatus = ExamResultOutcome.PASSED.name,
                approvalStatus = ResultApprovalStatus.PUBLISHED.name
            )
        )
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("marksheet_card_STU-101_ex1").assertIsDisplayed()

        // Switch to child2
        composeTestRule.onNodeWithTag("guardian_child_chip_STU-202").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("marksheet_card_STU-202_ex2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("marksheet_card_STU-101_ex1").assertDoesNotExist()
    }

    @Test
    fun pdfExporter_generatesNonEmptyPdfHeaderInCache() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val result = StudentExamResultRecord(
            id = "res_pdf",
            examId = "ex1",
            examName = "অর্ধবার্ষিক পরীক্ষা ২০২৬",
            className = "দশম শ্রেণি",
            sectionName = "শাখা ক",
            studentId = "STU-101",
            studentName = "তাসনিয়া তাবাসসুম",
            rollNumber = 3,
            totalObtainedMarks = 88.0,
            totalMaxMarks = 100.0,
            overallPercentage = 88.0,
            gpa = 5.0,
            finalGrade = "A+",
            meritRank = 1,
            resultStatus = ExamResultOutcome.PASSED.name,
            approvalStatus = ResultApprovalStatus.PUBLISHED.name
        )
        val exported = AndroidExamMarksheetPdfExporter().exportMarksheetPdf(context, result)
        assertTrue("Export failed: ${exported.exceptionOrNull()?.stackTraceToString()}", exported.isSuccess)
        val pdfRes = exported.getOrThrow()
        assertTrue(pdfRes.fileName.endsWith(".pdf"))
        val dir = File(context.cacheDir, "marksheets")
        val target = File(dir, pdfRes.fileName)
        assertTrue(target.exists())
        val bytes = target.readBytes()
        assertTrue(bytes.size > 100)
        assertEquals("%PDF", String(bytes.take(4).toByteArray()))
    }
}
