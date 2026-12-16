package com.example.ui.exam

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ExamRepository
import com.example.data.FirebaseExamRepository
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.tr
import com.google.firebase.FirebaseApp

@Composable
fun ExamResultDashboardScreen(
    userRole: UserRole,
    profile: SchoolUserProfile,
    viewModel: ExamViewModel? = null,
    repository: ExamRepository? = null,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedRepo = remember(context, repository) {
        repository ?: if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
            FirebaseExamRepository(context.applicationContext)
        } else {
            UnconfiguredExamRepository()
        }
    }

    val resolvedVm: ExamViewModel = viewModel ?: viewModel(
        key = "exam_vm_${profile.userId}_${userRole.name}",
        factory = ExamViewModel.Factory(
            repository = resolvedRepo,
            userRole = userRole,
            profile = profile
        )
    )

    val uiState by resolvedVm.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember(userRole, initialTab) { mutableIntStateOf(initialTab) }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("exam_result_dashboard_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    ExamFeedbackBanner(
                        feedbackMessage = uiState.feedbackMessage,
                        errorMessage = uiState.errorMessage,
                        exportedPdf = uiState.lastExportedPdf,
                        onOpenPdfClick = { pdf ->
                            pdf.contentUri?.let { uri ->
                                runCatching {
                                    context.startActivity(AndroidExamMarksheetPdfExporter.openPdfIntent(context, uri))
                                }
                            }
                        },
                        onDismissMessages = resolvedVm::clearMessages
                    )
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = UdbhashAccentInk)
                }
            } else {
                when (userRole) {
                    UserRole.ADMIN, UserRole.HEAD_TEACHER -> {
                        val tabs = listOf(
                            tr("পরীক্ষা ও রুটিন", "Exams & Routine"),
                            tr("নম্বর এন্ট্রি", "Marks Entry"),
                            tr("ফলাফল ও প্রকাশ", "Results & Publish")
                        )
                        TabRow(
                            selectedTabIndex = selectedTab.coerceIn(0, tabs.lastIndex),
                            containerColor = UdbhashPureWhite,
                            contentColor = UdbhashAccentInk
                        ) {
                            tabs.forEachIndexed { idx, label ->
                                Tab(
                                    selected = selectedTab == idx,
                                    onClick = { selectedTab = idx },
                                    text = {
                                        Text(
                                            text = label,
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.5.sp,
                                            color = if (selectedTab == idx) UdbhashAccentInk else UdbhashSlateText,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("admin_exam_tab_$idx")
                                )
                            }
                        }

                        when (selectedTab.coerceIn(0, tabs.lastIndex)) {
                            0 -> AdminExamManagementTab(
                                uiState = uiState,
                                onSelectExam = resolvedVm::selectExam,
                                onSavePolicy = resolvedVm::saveGradingPolicy,
                                onSaveExam = resolvedVm::saveExamination,
                                onCancelExam = resolvedVm::cancelExamination,
                                onSaveSchedule = resolvedVm::saveSubjectSchedule,
                                onPublishRoutine = resolvedVm::publishExamRoutine
                            )
                            1 -> MarksEntryTab(
                                uiState = uiState,
                                getDraftForStudent = resolvedVm::getDraftForStudent,
                                onSelectExam = resolvedVm::selectExam,
                                onSelectSchedule = resolvedVm::selectSchedule,
                                onUpdateDraft = resolvedVm::updateMarkDraft,
                                onSaveDraft = { resolvedVm.saveOrSubmitSubjectMarks(submitForApproval = false) },
                                onSubmitMarks = { resolvedVm.saveOrSubmitSubjectMarks(submitForApproval = true) }
                            )
                            2 -> ResultProcessingApprovalTab(
                                uiState = uiState,
                                onSelectExam = resolvedVm::selectExam,
                                onProcessResults = resolvedVm::processAndApproveResults,
                                onPublishResults = resolvedVm::publishExamResults,
                                onCorrectPublishedMark = resolvedVm::correctPublishedMark,
                                onExportPdf = { result -> resolvedVm.exportMarksheetPdf(context, result) }
                            )
                        }
                    }

                    UserRole.SUBJECT_TEACHER -> {
                        val tabs = listOf(
                            tr("নম্বর এন্ট্রি", "Marks Entry"),
                            tr("শ্রেণি ফলাফল", "Class Results")
                        )
                        TabRow(
                            selectedTabIndex = selectedTab.coerceIn(0, tabs.lastIndex),
                            containerColor = UdbhashPureWhite,
                            contentColor = UdbhashAccentInk
                        ) {
                            tabs.forEachIndexed { idx, label ->
                                Tab(
                                    selected = selectedTab == idx,
                                    onClick = { selectedTab = idx },
                                    text = {
                                        Text(
                                            text = label,
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.5.sp,
                                            color = if (selectedTab == idx) UdbhashAccentInk else UdbhashSlateText,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("teacher_exam_tab_$idx")
                                )
                            }
                        }

                        when (selectedTab.coerceIn(0, tabs.lastIndex)) {
                            0 -> MarksEntryTab(
                                uiState = uiState,
                                getDraftForStudent = resolvedVm::getDraftForStudent,
                                onSelectExam = resolvedVm::selectExam,
                                onSelectSchedule = resolvedVm::selectSchedule,
                                onUpdateDraft = resolvedVm::updateMarkDraft,
                                onSaveDraft = { resolvedVm.saveOrSubmitSubjectMarks(submitForApproval = false) },
                                onSubmitMarks = { resolvedVm.saveOrSubmitSubjectMarks(submitForApproval = true) }
                            )
                            1 -> ResultProcessingApprovalTab(
                                uiState = uiState,
                                onSelectExam = resolvedVm::selectExam,
                                onProcessResults = {},
                                onPublishResults = {},
                                onCorrectPublishedMark = { _, _, _, _, _, _ -> },
                                onExportPdf = { result -> resolvedVm.exportMarksheetPdf(context, result) }
                            )
                        }
                    }

                    UserRole.CLASS_TEACHER -> {
                        ResultProcessingApprovalTab(
                            uiState = uiState,
                            onSelectExam = resolvedVm::selectExam,
                            onProcessResults = {},
                            onPublishResults = {},
                            onCorrectPublishedMark = { _, _, _, _, _, _ -> },
                            onExportPdf = { result -> resolvedVm.exportMarksheetPdf(context, result) }
                        )
                    }

                    UserRole.GUARDIAN -> {
                        StudentGuardianResultViewer(
                            uiState = uiState,
                            onSelectChild = resolvedVm::selectGuardianChild,
                            onExportPdf = { result -> resolvedVm.exportMarksheetPdf(context, result) }
                        )
                    }

                    UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ExamEmptyStateCard(
                                title = tr("অনুমোদিত নয়", "Not Authorized"),
                                description = tr(
                                    "পরীক্ষা ও নম্বর এন্ট্রি মডিউল এই ভূমিকার জন্য প্রযোজ্য নয়।",
                                    "Exams & Marks module is not applicable for this role."
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
