package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StudentRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSubScreenTopBar
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr

@Composable
fun StudentProfileScreen(
    student: StudentRecord,
    viewModel: StudentManagementViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isBn = isBengali()
    var showArchiveDialog by remember { mutableStateOf(false) }
    Scaffold(
        modifier = modifier.fillMaxSize().testTag("student_profile_screen"),
        containerColor = UdbhashCanvas,
        topBar = {
            UdbhashSubScreenTopBar(
                title = tr("শিক্ষার্থীর প্রোফাইল ও বিবরণী", "Student Profile & Details"),
                subtitle = "${localizeClass(student.className)} • ${localizeSection(student.section)}",
                onBack = onBack
            )
        }
    ) { padding ->
        val scrollState = rememberScrollState()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // Header Profile Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        color = UdbhashAccentInk.copy(alpha = 0.15f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = UdbhashAccentInk,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Text(
                        text = student.fullName,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = UdbhashNavy,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = tr(
                            "আইডি: ${student.studentId} • ভর্তি নম্বর: ${student.admissionNumber}",
                            "ID: ${student.studentId} • Admission No: ${student.admissionNumber}"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 14.sp,
                        color = UdbhashSlateText,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = UdbhashCyan.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = tr(
                                "${localizeClass(student.className)} • ${localizeSection(student.section)} • রোল: ${student.rollNumber}",
                                "${localizeClass(student.className)} • ${localizeSection(student.section)} • Roll: ${student.rollNumber}"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = UdbhashNavy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Info Sections
            ProfileSectionCard(tr("ব্যক্তিগত তথ্য", "Personal Information"), listOf(
                tr("জন্ম তারিখ", "Date of Birth") to student.dateOfBirth,
                tr("লিঙ্গ", "Gender") to student.localizedGender(isBn),
                tr("রক্তের গ্রুপ", "Blood Group") to (student.bloodGroup ?: tr("প্রযোজ্য নয়", "N/A")),
                tr("ঠিকানা", "Address") to student.address,
                tr("ভর্তির তারিখ", "Admission Date") to student.admissionDate,
                tr("শিক্ষাবর্ষ", "Academic Year") to student.academicYear
            ))

            ProfileSectionCard(tr("অভিভাবকের তথ্য", "Guardian Information"), listOf(
                tr("অভিভাবকের নাম", "Guardian Name") to student.guardianName,
                tr("মোবাইল নম্বর", "Mobile Number") to student.guardianMobile
            ))

            ProfileSectionCard(tr("অ্যাকাডেমিক ফলাফল ও উপস্থিতি", "Academic Performance & Attendance"), listOf(
                tr("উপস্থিতির হার", "Attendance Rate") to student.attendanceRate,
                tr("সর্বশেষ জিপিএ", "Latest GPA") to student.gpa,
                tr("পূর্ববর্তী বিদ্যালয়", "Previous School") to (student.previousSchool ?: tr("নেই", "None")),
                tr("অ্যাকাউন্ট স্ট্যাটাস", "Account Status") to student.localizedStatus(isBn)
            ))

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { showArchiveDialog = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashActionDanger,
                    contentColor = UdbhashWhiteText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Archive, contentDescription = null, tint = UdbhashWhiteText)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("শিক্ষার্থী আর্কাইভ করুন", "Archive Student"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashWhiteText
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    if (showArchiveDialog) {
        AlertDialog(
            onDismissRequest = { showArchiveDialog = false },
            containerColor = UdbhashPureWhite,
            title = { Text(tr("শিক্ষার্থী আর্কাইভ করবেন?", "Archive Student?"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, color = UdbhashNavy) },
            text = { Text(tr("আপনি কি নিশ্চিতভাবে ${student.fullName}-এর রেকর্ড আর্কাইভ করতে চান?", "Are you sure you want to archive ${student.fullName}'s record?"), fontFamily = BengaliFontFamily, color = UdbhashSlateText) },
            confirmButton = {
                Button(
                    onClick = {
                        showArchiveDialog = false
                        viewModel.archiveStudentRecord(student.id)
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashActionDanger, contentColor = UdbhashWhiteText)
                ) {
                    Text(tr("আর্কাইভ করুন", "Archive"), fontFamily = BengaliFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showArchiveDialog = false }) {
                    Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, color = UdbhashSlateText)
                }
            }
        )
    }
}

@Composable
fun ProfileSectionCard(title: String, items: List<Pair<String, String>>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.5.sp,
                color = UdbhashNavy
            )
            HorizontalDivider(thickness = 1.dp, color = UdbhashCardBorder.copy(alpha = 0.7f))
            items.forEachIndexed { idx, (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = label,
                        fontFamily = BengaliFontFamily,
                        fontSize = 14.sp,
                        color = UdbhashSlateText,
                        modifier = Modifier.weight(0.45f)
                    )
                    Text(
                        text = value,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = UdbhashNavy,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.55f)
                    )
                }
                if (idx < items.lastIndex) {
                    HorizontalDivider(thickness = 0.5.dp, color = UdbhashCardBorder.copy(alpha = 0.5f))
                }
            }
        }
    }
}
