package com.example.ui.homework

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.example.data.FirebaseHomeworkFileGateway
import com.example.data.FirebaseHomeworkRepository
import com.example.data.HomeworkFileGateway
import com.example.data.HomeworkRepository
import com.example.data.NoOpHomeworkFileGateway
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.tr
import com.google.firebase.FirebaseApp

@Composable
fun HomeworkLearningDashboardScreen(
    userRole: UserRole,
    profile: SchoolUserProfile,
    viewModel: HomeworkViewModel? = null,
    repository: HomeworkRepository? = null,
    fileGateway: HomeworkFileGateway? = null,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedRepo = remember(context, repository) {
        repository ?: if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
            FirebaseHomeworkRepository(context.applicationContext)
        } else {
            UnconfiguredHomeworkRepository()
        }
    }
    val resolvedGateway = remember(context, fileGateway) {
        fileGateway ?: if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
            FirebaseHomeworkFileGateway(context.applicationContext)
        } else {
            NoOpHomeworkFileGateway()
        }
    }

    val resolvedVm: HomeworkViewModel = viewModel ?: viewModel(
        key = "homework_vm_${profile.userId}_${userRole.name}",
        factory = HomeworkViewModel.Factory(
            repository = resolvedRepo,
            userRole = userRole,
            profile = profile,
            fileGateway = resolvedGateway,
            appContext = context.applicationContext
        )
    )

    val uiState by resolvedVm.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember(userRole, initialTab) { mutableIntStateOf(initialTab) }
    var evalTargetHomeworkId by remember { mutableStateOf("") }

    LaunchedEffect(uiState.lastOpenedFile) {
        val opened = uiState.lastOpenedFile ?: return@LaunchedEffect
        val (uri, mime) = opened
        val intent = if (mime == "text/html" && uri.scheme == "https") {
            resolvedGateway.createOpenHttpsIntent(uri.toString())
        } else {
            resolvedGateway.createOpenFileIntent(uri, mime)
        }
        runCatching { context.startActivity(intent) }
        resolvedVm.consumeOpenedFile()
    }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("homework_learning_dashboard_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            if (uiState.feedbackMessage != null || uiState.errorMessage != null || uiState.uploadProgressLabel != null) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    HomeworkFeedbackBanner(
                        feedbackMessage = uiState.feedbackMessage,
                        errorMessage = uiState.errorMessage,
                        uploadProgressLabel = uiState.uploadProgressLabel,
                        onDismiss = resolvedVm::clearMessages
                    )
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = UdbhashRoyalBlue)
                }
            } else {
                when (userRole) {
                    UserRole.TEACHER, UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> {
                        val tabs = listOf(
                            tr("হোমওয়ার্ক", "Homework"),
                            tr("মূল্যায়ন ও জমা", "Grading"),
                            tr("পাঠ উপকরণ", "Materials")
                        )
                        val safeIdx = selectedTab.coerceIn(0, tabs.lastIndex)
                        TabRow(
                            selectedTabIndex = safeIdx,
                            containerColor = UdbhashPureWhite,
                            contentColor = UdbhashRoyalBlue
                        ) {
                            tabs.forEachIndexed { idx, label ->
                                Tab(
                                    selected = safeIdx == idx,
                                    onClick = { selectedTab = idx },
                                    text = {
                                        Text(
                                            text = label,
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = if (safeIdx == idx) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp
                                        )
                                    },
                                    modifier = Modifier.testTag("hw_admin_tab_$idx")
                                )
                            }
                        }

                        when (safeIdx) {
                            0 -> TeacherHomeworkTab(
                                uiState = uiState,
                                viewModel = resolvedVm,
                                onOpenEvaluationForHomework = { hwId ->
                                    evalTargetHomeworkId = hwId
                                    selectedTab = 1
                                }
                            )
                            1 -> TeacherEvaluationTab(
                                uiState = uiState,
                                viewModel = resolvedVm,
                                initialSelectedHomeworkId = evalTargetHomeworkId
                            )
                            else -> DigitalLearningMaterialsTab(
                                uiState = uiState,
                                viewModel = resolvedVm
                            )
                        }
                    }

                    UserRole.STUDENT -> {
                        val tabs = listOf(
                            tr("আমার হোমওয়ার্ক", "My Homework"),
                            tr("পাঠ উপকরণ", "Learning Materials")
                        )
                        val safeIdx = selectedTab.coerceIn(0, tabs.lastIndex)
                        TabRow(
                            selectedTabIndex = safeIdx,
                            containerColor = UdbhashPureWhite,
                            contentColor = UdbhashRoyalBlue
                        ) {
                            tabs.forEachIndexed { idx, label ->
                                Tab(
                                    selected = safeIdx == idx,
                                    onClick = { selectedTab = idx },
                                    text = {
                                        Text(
                                            text = label,
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = if (safeIdx == idx) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                    },
                                    modifier = Modifier.testTag("hw_student_tab_$idx")
                                )
                            }
                        }

                        if (safeIdx == 0) {
                            StudentHomeworkTab(uiState = uiState, viewModel = resolvedVm)
                        } else {
                            DigitalLearningMaterialsTab(uiState = uiState, viewModel = resolvedVm)
                        }
                    }

                    UserRole.GUARDIAN -> {
                        val tabs = listOf(
                            tr("সন্তানের হোমওয়ার্ক", "Child's Homework"),
                            tr("পাঠ উপকরণ", "Learning Materials")
                        )
                        val safeIdx = selectedTab.coerceIn(0, tabs.lastIndex)
                        TabRow(
                            selectedTabIndex = safeIdx,
                            containerColor = UdbhashPureWhite,
                            contentColor = UdbhashRoyalBlue
                        ) {
                            tabs.forEachIndexed { idx, label ->
                                Tab(
                                    selected = safeIdx == idx,
                                    onClick = { selectedTab = idx },
                                    text = {
                                        Text(
                                            text = label,
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = if (safeIdx == idx) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                    },
                                    modifier = Modifier.testTag("hw_guardian_tab_$idx")
                                )
                            }
                        }

                        if (safeIdx == 0) {
                            GuardianHomeworkTab(
                                uiState = uiState,
                                viewModel = resolvedVm,
                                onOpenChildMaterialsClick = { selectedTab = 1 }
                            )
                        } else {
                            DigitalLearningMaterialsTab(uiState = uiState, viewModel = resolvedVm)
                        }
                    }

                    UserRole.STAFF -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tr(
                                    "হোমওয়ার্ক ও পাঠ উপকরণ শুধুমাত্র শিক্ষক, শিক্ষার্থী এবং অভিভাবকদের জন্য প্রযোজ্য।",
                                    "Homework & learning materials are available for teachers, students, and guardians only."
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 14.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                }
            }
        }
    }
}
