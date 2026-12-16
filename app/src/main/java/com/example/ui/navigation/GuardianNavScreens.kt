package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.tr

@Composable
fun GuaChildrenScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.GUARDIAN.name),
    routineViewModel: com.example.ui.routine.RoutineCalendarViewModel? = null,
    initialSection: Int = 0,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember(initialSection) { androidx.compose.runtime.mutableIntStateOf(initialSection) }

    androidx.activity.compose.BackHandler(enabled = selectedSection != 0) {
        selectedSection = 0
    }

    Column(modifier = modifier.fillMaxSize().testTag("nav_screen_gua_children")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.FilterChip(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                label = { Text(tr("সন্তানের তথ্য", "Child Info"), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("gua_children_info_tab")
            )
            androidx.compose.material3.FilterChip(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                label = { Text(tr("ক্লাস রুটিন ও ক্যালেন্ডার", "Routine & Calendar"), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("gua_children_routine_tab")
            )
        }

        if (selectedSection == 1) {
            if (routineViewModel != null) {
                com.example.ui.routine.RoutineCalendarDashboardScreen(
                    userRole = com.example.model.UserRole.GUARDIAN,
                    profile = profile,
                    viewModel = routineViewModel,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                com.example.ui.routine.RoutineCalendarDashboardScreen(
                    userRole = com.example.model.UserRole.GUARDIAN,
                    profile = profile,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            val linkedClasses = profile.resolvedAssignedClasses
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = tr("অভিভাবকের সংযুক্ত শিক্ষার্থী ও শ্রেণি তথ্য", "Guardian Linked Student & Class Info"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = UdbhashNavy
                    )
                }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = UdbhashAccentInk)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = profile.fullName.ifBlank { tr("নিবন্ধিত অভিভাবক", "Registered Guardian") },
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = tr(
                                        "নিবন্ধিত মোবাইল: ${profile.mobileNumber.ifBlank { "প্রদত্ত নয়" }}",
                                        "Registered Mobile: ${profile.mobileNumber.ifBlank { "Not provided" }}"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                                Text(
                                    text = if (linkedClasses.isNotEmpty()) {
                                        tr(
                                            "সংযুক্ত শ্রেণি: ${linkedClasses.joinToString(", ")}",
                                            "Linked Classes: ${linkedClasses.joinToString(", ")}"
                                        )
                                    } else {
                                        tr(
                                            "সংযুক্ত শ্রেণি: বিদ্যালয় অফিস থেকে শিক্ষার্থী আইডি সংযুক্ত হলে এখানে প্রদর্শিত হবে।",
                                            "Linked Classes: Will appear here once student ID is linked by the school office."
                                        )
                                    },
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashCyan
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GuaAttendanceScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.GUARDIAN.name),
    attendanceViewModel: com.example.ui.attendance.AttendanceViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_gua_attendance")
    ) {
        com.example.ui.attendance.AttendanceDashboardScreen(
            userRole = com.example.model.UserRole.GUARDIAN,
            profile = profile,
            viewModel = attendanceViewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun GuaResultsScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.GUARDIAN.name),
    examViewModel: com.example.ui.exam.ExamViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_gua_results")
    ) {
        com.example.ui.exam.ExamResultDashboardScreen(
            userRole = com.example.model.UserRole.GUARDIAN,
            profile = profile,
            viewModel = examViewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun GuaHomeworkScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.GUARDIAN.name),
    homeworkViewModel: com.example.ui.homework.HomeworkViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_gua_homework")
    ) {
        com.example.ui.homework.HomeworkLearningDashboardScreen(
            userRole = com.example.model.UserRole.GUARDIAN,
            profile = profile,
            viewModel = homeworkViewModel,
            initialTab = 0,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun GuaFeesScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.GUARDIAN.name),
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_gua_fees")
    ) {
        com.example.ui.fee.FeeDashboardScreen(
            userRole = com.example.model.UserRole.GUARDIAN,
            profile = profile,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun GuaTeachersScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.GUARDIAN.name),
    communicationViewModel: com.example.ui.communication.CommunicationViewModel? = null,
    modifier: Modifier = Modifier
) {
    val resolvedViewModel = communicationViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_comm_gua_msg_${profile.userId}",
        factory = com.example.ui.communication.CommunicationViewModel.Factory(
            repository = com.example.data.UnconfiguredCommunicationRepository(),
            fileGateway = com.example.data.NoOpCommunicationFileGateway(),
            preferencesRepository = com.example.data.InMemoryNotificationPreferencesRepository(),
            userProfile = profile
        )
    )
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_gua_teachers")
    ) {
        com.example.ui.communication.MessagingHubScreen(viewModel = resolvedViewModel)
    }
}

@Composable
fun GuaNoticesScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.GUARDIAN.name),
    communicationViewModel: com.example.ui.communication.CommunicationViewModel? = null,
    modifier: Modifier = Modifier
) {
    val resolvedViewModel = communicationViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_comm_gua_notice_${profile.userId}",
        factory = com.example.ui.communication.CommunicationViewModel.Factory(
            repository = com.example.data.UnconfiguredCommunicationRepository(),
            fileGateway = com.example.data.NoOpCommunicationFileGateway(),
            preferencesRepository = com.example.data.InMemoryNotificationPreferencesRepository(),
            userProfile = profile
        )
    )
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_gua_notices")
    ) {
        com.example.ui.communication.NoticeBoardScreen(viewModel = resolvedViewModel)
    }
}
