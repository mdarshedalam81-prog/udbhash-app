package com.example.ui.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.TeacherRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun TeacherDirectoryScreen(
    viewModel: TeacherManagementViewModel,
    onNavigateToAdmission: () -> Unit,
    onNavigateToProfile: (TeacherRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val teachers by viewModel.filteredTeachers.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("teacher_directory_screen"),
        containerColor = UdbhashCanvas,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdmission,
                containerColor = UdbhashRoyalBlue,
                contentColor = UdbhashOnPrimary,
                modifier = Modifier.testTag("fab_new_teacher")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = tr("নতুন শিক্ষক", "New Teacher"))
                    Text(
                        tr("নতুন শিক্ষক", "New Teacher"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = tr("শিক্ষকমণ্ডলী ডিরেক্টরি ও পদায়ন", "Faculty Directory & Assignments"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = tr(
                                "সর্বমোট ${teachers.size} জন শিক্ষক সক্রিয় আছেন",
                                "Total ${teachers.size} active teachers"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.5.sp,
                            color = UdbhashSlateText
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::setSearchQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("teacher_search_input"),
                    textStyle = udbhashInputTextStyle(),
                    placeholder = {
                        Text(
                            tr(
                                "শিক্ষকের নাম, আইডি বা বিষয় দিয়ে খুঁজুন...",
                                "Search by teacher name, ID, or subject..."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 14.sp,
                            color = UdbhashSlateText
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = UdbhashAccentInk) },
                    shape = RoundedCornerShape(14.dp),
                    colors = udbhashInputColors(),
                    singleLine = true
                )

                if (!feedback.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashCyan.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, UdbhashCyan)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = feedback!!,
                                fontFamily = BengaliFontFamily,
                                fontSize = 13.5.sp,
                                color = UdbhashNavy,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.clearFeedback() }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = tr("বন্ধ করুন", "Dismiss"),
                                    tint = UdbhashNavy
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(teachers) { teacher ->
                        TeacherCard(teacher = teacher, onClick = { onNavigateToProfile(teacher) })
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherCard(teacher: TeacherRecord, onClick: () -> Unit) {
    val isBn = isBengali()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("teacher_card_${teacher.teacherId}"),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                color = UdbhashAccentInk.copy(alpha = 0.15f)
            ) {
                if (!teacher.photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = teacher.photoUrl,
                        contentDescription = teacher.fullName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = UdbhashAccentInk,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = teacher.fullName,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tr(
                        "${teacher.localizedDesignation(true)} • আইডি: ${teacher.teacherId}",
                        "${teacher.localizedDesignation(false)} • ID: ${teacher.teacherId}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    color = UdbhashSlateText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tr(
                        "বিশেষত্ব: ${teacher.localizedSubject(true)}",
                        "Specialization: ${teacher.localizedSubject(false)}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = UdbhashAccentInk
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = UdbhashCyan.copy(alpha = 0.2f)
            ) {
                Text(
                    text = tr("উপস্থিতি ${teacher.attendanceRate}", "Attendance ${teacher.attendanceRate}"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = UdbhashNavy,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
