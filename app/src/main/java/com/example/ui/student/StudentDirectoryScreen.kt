package com.example.ui.student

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StudentRecord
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
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun StudentDirectoryScreen(
    viewModel: StudentManagementViewModel,
    onNavigateToAdmission: () -> Unit,
    onNavigateToProfile: (StudentRecord) -> Unit,
    onNavigateToPromotion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val students by viewModel.filteredStudents.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedClass by viewModel.selectedClassFilter.collectAsState()
    val selectedSection by viewModel.selectedSectionFilter.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()

    val classes = listOf("সব শ্রেণি", "শ্রেণি ৯", "শ্রেণি ১০", "শ্রেণি ১১", "শ্রেণি ১২")
    val sections = listOf("সব শাখা", "শাখা ক", "শাখা খ", "শাখা গ")

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("student_directory_screen"),
        containerColor = UdbhashCanvas,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdmission,
                containerColor = UdbhashRoyalBlue,
                contentColor = UdbhashOnPrimary,
                modifier = androidx.compose.ui.Modifier.testTag("fab_new_admission")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = tr("নতুন ভর্তি", "New Admission"))
                    Text(
                        tr("নতুন ভর্তি", "New Admission"),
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
                // Header Title & Promotion Action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = tr("শিক্ষার্থী ডিরেক্টরি ও ব্যবস্থাপনা", "Student Directory & Management"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = tr(
                                "সর্বমোট ${students.size} জন সক্রিয় শিক্ষার্থী তালিকাভুক্ত",
                                "Total ${students.size} active students enrolled"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.5.sp,
                            color = UdbhashSlateText
                        )
                    }
                    Button(
                        onClick = onNavigateToPromotion,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            tr("প্রমোশন", "Promote"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = UdbhashOnPrimary
                        )
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::setSearchQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("student_search_input"),
                    textStyle = udbhashInputTextStyle(),
                    placeholder = {
                        Text(
                            tr(
                                "নাম, স্টুডেন্ট আইডি বা ভর্তি নম্বর দিয়ে খুঁজুন...",
                                "Search by name, student ID, or admission no..."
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

                // Class Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(classes) { cls ->
                        val isSelected = selectedClass == cls
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { viewModel.setClassFilter(cls) },
                            shape = RoundedCornerShape(22.dp),
                            color = if (isSelected) UdbhashRoyalBlue else UdbhashPureWhite,
                            border = BorderStroke(1.dp, if (isSelected) UdbhashRoyalBlue else UdbhashCardBorder)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = localizeClass(cls),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = if (isSelected) UdbhashOnPrimary else UdbhashNavy
                                )
                            }
                        }
                    }
                }

                // Feedback Banner if any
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

                // Student Cards List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(students) { student ->
                        StudentCard(
                            student = student,
                            onClick = { onNavigateToProfile(student) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentCard(student: StudentRecord, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("student_card_${student.studentId}"),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Avatar Placeholder
            Surface(
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                color = UdbhashAccentInk.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = UdbhashAccentInk,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Info
            Column(modifier = Modifier.weight(1.8f)) {
                Text(
                    text = student.fullName,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tr(
                        "আইডি: ${student.studentId} • ভর্তি নং: ${student.admissionNumber}",
                        "ID: ${student.studentId} • Adm No: ${student.admissionNumber}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    color = UdbhashSlateText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tr(
                        "${localizeClass(student.className)} • ${localizeSection(student.section)} • রোল: ${student.rollNumber}",
                        "${localizeClass(student.className)} • ${localizeSection(student.section)} • Roll: ${student.rollNumber}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = UdbhashAccentInk
                )
            }

            // Status & Attendance
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UdbhashCyan.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = tr("উপস্থিতি ${student.attendanceRate}", "Attendance ${student.attendanceRate}"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = tr("জিপিএ: ${student.gpa}", "GPA: ${student.gpa}"),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
            }
        }
    }
}
