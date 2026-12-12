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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.ui.theme.tr

@Composable
fun TeaClassesScreen(modifier: Modifier = Modifier) {
    val classes = listOf(
        Triple(
            tr("দশম শ্রেণি — শাখা ক", "Class 10 — Section A"),
            tr("পদার্থবিজ্ঞান • মোট শিক্ষার্থী ৪২ জন", "Physics • Total Students: 42"),
            tr("রুম ৩০১ • ক্লাস টিচার", "Room 301 • Class Teacher")
        ),
        Triple(
            tr("নবম শ্রেণি — শাখা ক", "Class 9 — Section A"),
            tr("সাধারণ বিজ্ঞান • মোট শিক্ষার্থী ৩৮ জন", "General Science • Total Students: 38"),
            tr("রুম ২০৪", "Room 204")
        ),
        Triple(
            tr("একাদশ শ্রেণি — বিজ্ঞান", "Class 11 — Science"),
            tr("পদার্থবিজ্ঞান ১ম পত্র • মোট শিক্ষার্থী ৪৫ জন", "Physics 1st Paper • Total Students: 45"),
            tr("ল্যাব ০১", "Lab 01")
        )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_tea_classes"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("আমার ক্লাস ও বিষয়সমূহ", "My Classes & Subjects"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        }
        items(classes) { (name, sub, room) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Class, contentDescription = null, tint = UdbhashRoyalBlue)
                    Column {
                        Text(text = name, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UdbhashNavy)
                        Text(text = sub, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                        Text(text = room, fontFamily = BengaliFontFamily, fontSize = 11.sp, color = UdbhashCyan)
                    }
                }
            }
        }
    }
}

@Composable
fun TeaRoutineScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.TEACHER.name),
    routineViewModel: com.example.ui.routine.RoutineCalendarViewModel? = null,
    modifier: Modifier = Modifier
) {
    if (routineViewModel != null) {
        com.example.ui.routine.RoutineCalendarDashboardScreen(
            userRole = com.example.model.UserRole.TEACHER,
            profile = profile,
            viewModel = routineViewModel,
            modifier = modifier.testTag("nav_screen_tea_routine")
        )
    } else {
        com.example.ui.routine.RoutineCalendarDashboardScreen(
            userRole = com.example.model.UserRole.TEACHER,
            profile = profile,
            modifier = modifier.testTag("nav_screen_tea_routine")
        )
    }
}


@Composable
fun TeaAttendanceScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.TEACHER.name),
    attendanceViewModel: com.example.ui.attendance.AttendanceViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_tea_attendance")
    ) {
        com.example.ui.attendance.AttendanceDashboardScreen(
            userRole = com.example.model.UserRole.TEACHER,
            profile = profile,
            viewModel = attendanceViewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TeaHomeworkScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.TEACHER.name),
    homeworkViewModel: com.example.ui.homework.HomeworkViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_tea_homework")
    ) {
        com.example.ui.homework.HomeworkLearningDashboardScreen(
            userRole = com.example.model.UserRole.TEACHER,
            profile = profile,
            viewModel = homeworkViewModel,
            initialTab = 0,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TeaExamsMarksScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.TEACHER.name),
    examViewModel: com.example.ui.exam.ExamViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_tea_exams")
    ) {
        com.example.ui.exam.ExamResultDashboardScreen(
            userRole = com.example.model.UserRole.TEACHER,
            profile = profile,
            viewModel = examViewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TeaStudyMaterialsScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.TEACHER.name),
    homeworkViewModel: com.example.ui.homework.HomeworkViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_tea_materials")
    ) {
        com.example.ui.homework.HomeworkLearningDashboardScreen(
            userRole = com.example.model.UserRole.TEACHER,
            profile = profile,
            viewModel = homeworkViewModel,
            initialTab = 2,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TeaNoticesScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.TEACHER.name),
    communicationViewModel: com.example.ui.communication.CommunicationViewModel? = null,
    modifier: Modifier = Modifier
) {
    val resolvedViewModel = communicationViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_comm_tea_${profile.userId}",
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
            .testTag("nav_screen_tea_notices")
    ) {
        com.example.ui.communication.NoticeBoardScreen(viewModel = resolvedViewModel)
    }
}
