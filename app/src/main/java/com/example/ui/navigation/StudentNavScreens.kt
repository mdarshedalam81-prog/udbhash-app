package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface

@Composable
fun StuRoutineScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.STUDENT.name),
    routineViewModel: com.example.ui.routine.RoutineCalendarViewModel? = null,
    modifier: Modifier = Modifier
) {
    if (routineViewModel != null) {
        com.example.ui.routine.RoutineCalendarDashboardScreen(
            userRole = com.example.model.UserRole.STUDENT,
            profile = profile,
            initialTab = 0,
            viewModel = routineViewModel,
            modifier = modifier.testTag("nav_screen_stu_routine")
        )
    } else {
        com.example.ui.routine.RoutineCalendarDashboardScreen(
            userRole = com.example.model.UserRole.STUDENT,
            profile = profile,
            initialTab = 0,
            modifier = modifier.testTag("nav_screen_stu_routine")
        )
    }
}


@Composable
fun StuAttendanceScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.STUDENT.name),
    attendanceViewModel: com.example.ui.attendance.AttendanceViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_stu_attendance")
    ) {
        com.example.ui.attendance.AttendanceDashboardScreen(
            userRole = com.example.model.UserRole.STUDENT,
            profile = profile,
            viewModel = attendanceViewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun StuResultsScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.STUDENT.name),
    examViewModel: com.example.ui.exam.ExamViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_stu_results")
    ) {
        com.example.ui.exam.ExamResultDashboardScreen(
            userRole = com.example.model.UserRole.STUDENT,
            profile = profile,
            viewModel = examViewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun StuHomeworkScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.STUDENT.name),
    homeworkViewModel: com.example.ui.homework.HomeworkViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_stu_homework")
    ) {
        com.example.ui.homework.HomeworkLearningDashboardScreen(
            userRole = com.example.model.UserRole.STUDENT,
            profile = profile,
            viewModel = homeworkViewModel,
            initialTab = 0,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun StuMaterialsScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.STUDENT.name),
    homeworkViewModel: com.example.ui.homework.HomeworkViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_stu_materials")
    ) {
        com.example.ui.homework.HomeworkLearningDashboardScreen(
            userRole = com.example.model.UserRole.STUDENT,
            profile = profile,
            viewModel = homeworkViewModel,
            initialTab = 1,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun StuNoticesScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.STUDENT.name),
    communicationViewModel: com.example.ui.communication.CommunicationViewModel? = null,
    modifier: Modifier = Modifier
) {
    val resolvedViewModel = communicationViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_comm_stu_${profile.userId}",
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
            .testTag("nav_screen_stu_notices")
    ) {
        com.example.ui.communication.NoticeBoardScreen(viewModel = resolvedViewModel)
    }
}

@Composable
fun StuCalendarScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.STUDENT.name),
    routineViewModel: com.example.ui.routine.RoutineCalendarViewModel? = null,
    modifier: Modifier = Modifier
) {
    if (routineViewModel != null) {
        com.example.ui.routine.RoutineCalendarDashboardScreen(
            userRole = com.example.model.UserRole.STUDENT,
            profile = profile,
            initialTab = 1,
            viewModel = routineViewModel,
            modifier = modifier.testTag("nav_screen_stu_calendar")
        )
    } else {
        com.example.ui.routine.RoutineCalendarDashboardScreen(
            userRole = com.example.model.UserRole.STUDENT,
            profile = profile,
            initialTab = 1,
            modifier = modifier.testTag("nav_screen_stu_calendar")
        )
    }
}

@Composable
fun StuFeesScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.STUDENT.name),
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_stu_fees")
    ) {
        com.example.ui.fee.FeeDashboardScreen(
            userRole = com.example.model.UserRole.STUDENT,
            profile = profile,
            modifier = Modifier.fillMaxSize()
        )
    }
}
