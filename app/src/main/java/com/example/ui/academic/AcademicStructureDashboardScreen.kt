package com.example.ui.academic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.model.AcademicYearRecord

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClassRecord
import com.example.model.SectionRecord
import com.example.model.SubjectRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun AcademicStructureDashboardScreen(
    viewModel: AcademicManagementViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = AcademicManagementViewModel.Factory.forContext(androidx.compose.ui.platform.LocalContext.current)
    ),
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val classes by viewModel.classes.collectAsState()
    val sections by viewModel.sections.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val academicYears by viewModel.academicYears.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("academic_structure_screen"),
        containerColor = UdbhashSoftSurface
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
                Text(
                    text = tr(
                        "একাডেমিক কাঠামো ব্যবস্থাপনা",
                        "Academic Structure Management"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = UdbhashNavy
                )

                // Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = UdbhashPureWhite,
                    contentColor = UdbhashAccentInk
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(tr("শ্রেণি", "Classes"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(tr("শাখা", "Sections"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text(tr("বিষয়", "Subjects"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text(tr("শিক্ষাবর্ষ", "Years"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                }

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

                when (selectedTab) {
                    0 -> ClassTabContent(classes, viewModel)
                    1 -> SectionTabContent(sections, classes, viewModel)
                    2 -> SubjectTabContent(subjects, viewModel)
                    3 -> YearTabContent(academicYears, viewModel)
                }
            }
        }
    }
}

@Composable
fun ClassTabContent(classes: List<ClassRecord>, viewModel: AcademicManagementViewModel) {
    var newClassName by remember { mutableStateOf("") }
    var classTeacher by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = UdbhashPureWhite,
            border = BorderStroke(1.dp, UdbhashCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr("নতুন শ্রেণি তৈরি করুন", "Create New Class"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
                OutlinedTextField(
                    value = newClassName,
                    onValueChange = { newClassName = it },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp),
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    placeholder = { Text(tr("শ্রেণির নাম (যেমন: শ্রেণি ১০)", "Class Name (e.g., Class 10)"), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = classTeacher,
                    onValueChange = { classTeacher = it },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp),
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    placeholder = { Text(tr("শ্রেণি শিক্ষক", "Class Teacher"), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = {
                        if (newClassName.isNotBlank()) {
                            viewModel.addClass(newClassName, "Secondary", classTeacher, "2026") {
                                newClassName = ""
                                classTeacher = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("শ্রেণি যুক্ত করুন", "Add Class"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 60.dp)) {
            items(classes) { cls ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizeClass(cls.className),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )
                            val teacherLabel = cls.classTeacherName.ifBlank { tr("নির্ধারিত হয়নি", "Unassigned") }
                            Text(
                                text = tr(
                                    "শ্রেণি শিক্ষক: $teacherLabel • শিক্ষার্থী: ${cls.enrolledCount} জন",
                                    "Class Teacher: $teacherLabel • Students: ${cls.enrolledCount}"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                        Button(
                            onClick = { viewModel.archiveClass(cls.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = UdbhashSoftSurface),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(tr("আর্কাইভ", "Archive"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = UdbhashNavy)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTabContent(sections: List<SectionRecord>, classes: List<ClassRecord>, viewModel: AcademicManagementViewModel) {
    var secName by remember { mutableStateOf("") }
    var secTeacher by remember { mutableStateOf("") }
    var selectedClassId by remember { mutableStateOf(classes.firstOrNull()?.id ?: "") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = UdbhashPureWhite,
            border = BorderStroke(1.dp, UdbhashCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr("নতুন শাখা তৈরি করুন", "Create New Section"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
                OutlinedTextField(
                    value = secName,
                    onValueChange = { secName = it },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp),
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    placeholder = { Text(tr("শাখার নাম (যেমন: শাখা ক)", "Section Name (e.g., Section A)"), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = secTeacher,
                    onValueChange = { secTeacher = it },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp),
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    placeholder = { Text(tr("শাখা শিক্ষক", "Section Teacher"), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = {
                        if (secName.isNotBlank() && selectedClassId.isNotBlank()) {
                            viewModel.addSection(selectedClassId, secName, secTeacher, "2026") {
                                secName = ""
                                secTeacher = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("শাখা যুক্ত করুন", "Add Section"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 60.dp)) {
            items(sections) { sec ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = localizeSection(sec.sectionName),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )
                            val secTeacherLabel = sec.sectionTeacherName.ifBlank { tr("নেই", "None") }
                            Text(
                                text = tr(
                                    "শিক্ষক: $secTeacherLabel • শিক্ষাবর্ষ: ${sec.academicYear}",
                                    "Teacher: $secTeacherLabel • Session: ${sec.academicYear}"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectTabContent(subjects: List<SubjectRecord>, viewModel: AcademicManagementViewModel) {
    var subBn by remember { mutableStateOf("") }
    var subEn by remember { mutableStateOf("") }
    var subCode by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("") }
    val isBn = isBengali()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = UdbhashPureWhite,
            border = BorderStroke(1.dp, UdbhashCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr("নতুন বিষয় যুক্ত করুন", "Add New Subject"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
                OutlinedTextField(value = subBn, onValueChange = { subBn = it }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp), textStyle = udbhashInputTextStyle(), colors = udbhashInputColors(), placeholder = { Text(tr("বিষয়ের বাংলা নাম", "Subject Name (Bengali)"), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = subEn, onValueChange = { subEn = it }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp), textStyle = udbhashInputTextStyle(), colors = udbhashInputColors(), placeholder = { Text(tr("বিষয়ের ইংরেজি নাম", "Subject Name (English)"), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = subCode, onValueChange = { subCode = it }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp), textStyle = udbhashInputTextStyle(), colors = udbhashInputColors(), placeholder = { Text(tr("সাবজেক্ট কোড (যেমন: PHY-101)", "Subject Code (e.g., PHY-101)"), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = teacher, onValueChange = { teacher = it }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp), textStyle = udbhashInputTextStyle(), colors = udbhashInputColors(), placeholder = { Text(tr("শিক্ষকের নাম", "Teacher Name"), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) }, singleLine = true, shape = RoundedCornerShape(12.dp))
                Button(
                    onClick = {
                        if ((subBn.isNotBlank() || subEn.isNotBlank()) && subCode.isNotBlank()) {
                            viewModel.addSubject(subBn.ifBlank { subEn }, subEn.ifBlank { subBn }, subCode, true, "শ্রেণি ১০", teacher) {
                                subBn = ""
                                subEn = ""
                                subCode = ""
                                teacher = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("বিষয় যুক্ত করুন", "Add Subject"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 60.dp)) {
            items(subjects) { sub ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = sub.localizedSubjectName(isBn),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )
                            val subTeacher = sub.assignedTeacherName.ifBlank { tr("নির্ধারিত হয়নি", "Unassigned") }
                            Text(
                                text = tr(
                                    "কোড: ${sub.subjectCode} • শিক্ষক: $subTeacher",
                                    "Code: ${sub.subjectCode} • Teacher: $subTeacher"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YearTabContent(years: List<AcademicYearRecord>, viewModel: AcademicManagementViewModel) {
    var yearName by remember { mutableStateOf("2027") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = UdbhashPureWhite,
            border = BorderStroke(1.dp, UdbhashCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr("নতুন শিক্ষাবর্ষ তৈরি করুন", "Create New Academic Year"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
                OutlinedTextField(
                    value = yearName,
                    onValueChange = { yearName = it },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp),
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    placeholder = { Text(tr("শিক্ষাবর্ষ (যেমন: 2027)", "Academic Year (e.g., 2027)"), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = {
                        if (yearName.isNotBlank()) {
                            viewModel.addAcademicYear(yearName, "01-01-$yearName", "31-12-$yearName", false) {
                                yearName = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("শিক্ষাবর্ষ যুক্ত করুন", "Add Academic Year"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 60.dp)) {
            items(years) { yr ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = tr("শিক্ষাবর্ষ: ${yr.yearName}", "Academic Year: ${yr.yearName}"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr(
                                    "সময়কাল: ${yr.startDate} থেকে ${yr.endDate}",
                                    "Duration: ${yr.startDate} to ${yr.endDate}"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                        if (yr.isActive) {
                            Surface(shape = RoundedCornerShape(8.dp), color = UdbhashCyan.copy(alpha = 0.2f)) {
                                Text(
                                    tr("সক্রিয়", "Active"),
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
            }
        }
    }
}
