package com.example.ui.teacher

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TeacherRecord
import com.example.ui.components.MemberAvatarImage
import com.example.ui.components.MemberInlinePhotoActionRow
import com.example.ui.components.RemoveMemberPhotoConfirmDialog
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
    val context = LocalContext.current
    val teachers by viewModel.filteredTeachers.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()

    var pendingPhotoTeacherId by remember { mutableStateOf<String?>(null) }
    var deletePhotoTarget by remember { mutableStateOf<TeacherRecord?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val targetId = pendingPhotoTeacherId
        pendingPhotoTeacherId = null
        if (uri != null && !targetId.isNullOrBlank()) {
            viewModel.uploadTeacherPhoto(context, targetId, uri)
        }
    }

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
                    items(teachers, key = { it.id.ifBlank { it.teacherId } }) { teacher ->
                        TeacherCard(
                            teacher = teacher,
                            onClick = { onNavigateToProfile(teacher) },
                            onAddOrEditPhoto = {
                                pendingPhotoTeacherId = teacher.id
                                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onDeletePhoto = { deletePhotoTarget = teacher }
                        )
                    }
                }
            }
        }
    }

    deletePhotoTarget?.let { target ->
        RemoveMemberPhotoConfirmDialog(
            memberName = target.fullName,
            onConfirm = {
                val targetId = target.id
                deletePhotoTarget = null
                viewModel.removeTeacherPhoto(targetId)
            },
            onDismiss = { deletePhotoTarget = null }
        )
    }
}

@Composable
fun TeacherCard(
    teacher: TeacherRecord,
    onClick: () -> Unit,
    onAddOrEditPhoto: () -> Unit = {},
    onDeletePhoto: () -> Unit = {}
) {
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
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MemberAvatarImage(
                photoSource = teacher.photoUrl,
                fallbackIcon = Icons.Rounded.Badge,
                contentDescription = teacher.fullName,
                size = 54.dp,
                onClick = onAddOrEditPhoto
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = teacher.fullName,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    MemberInlinePhotoActionRow(
                        hasPhoto = !teacher.photoUrl.isNullOrBlank(),
                        onAddOrEditPhoto = onAddOrEditPhoto,
                        onDeletePhoto = onDeletePhoto,
                        tagPrefix = "teacher_${teacher.teacherId}"
                    )
                }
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
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(
                            "বিশেষত্ব: ${teacher.localizedSubject(true)}",
                            "Specialization: ${teacher.localizedSubject(false)}"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = UdbhashAccentInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = UdbhashCyan.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = tr("উপস্থিতি ${teacher.attendanceRate}", "Attendance ${teacher.attendanceRate}"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = UdbhashNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

