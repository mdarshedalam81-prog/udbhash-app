package com.example.ui.staff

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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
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
import com.example.model.StaffRecord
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
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun StaffDirectoryScreen(
    viewModel: StaffManagementViewModel,
    onNavigateToAdmission: () -> Unit,
    onNavigateToProfile: (StaffRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val staffList by viewModel.filteredStaff.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()

    var pendingPhotoStaffId by remember { mutableStateOf<String?>(null) }
    var deletePhotoTarget by remember { mutableStateOf<StaffRecord?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val targetId = pendingPhotoStaffId
        pendingPhotoStaffId = null
        if (uri != null && !targetId.isNullOrBlank()) {
            viewModel.uploadStaffPhoto(context, targetId, uri)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("staff_directory_screen"),
        containerColor = UdbhashCanvas,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdmission,
                containerColor = UdbhashRoyalBlue,
                contentColor = UdbhashOnPrimary,
                modifier = Modifier.testTag("fab_new_staff")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = tr("নতুন স্টাফ", "New Staff"))
                    Text(
                        tr("নতুন স্টাফ", "New Staff"),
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
                            text = tr("স্টাফ ও কর্মচারী ডিরেক্টরি", "Staff & Employee Directory"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = tr(
                                "সর্বমোট ${staffList.size} জন কর্মকর্তা ও স্টাফ কর্মরত আছেন",
                                "Total ${staffList.size} active staff members"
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
                        .testTag("staff_search_input"),
                    textStyle = udbhashInputTextStyle(),
                    placeholder = {
                        Text(
                            tr(
                                "নাম, স্টাফ আইডি বা বিভাগ দিয়ে খুঁজুন...",
                                "Search by name, staff ID, or department..."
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
                    items(staffList, key = { it.id.ifBlank { it.staffId } }) { staff ->
                        StaffCard(
                            staff = staff,
                            onClick = { onNavigateToProfile(staff) },
                            onAddOrEditPhoto = {
                                pendingPhotoStaffId = staff.id
                                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onDeletePhoto = { deletePhotoTarget = staff }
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
                viewModel.removeStaffPhoto(targetId)
            },
            onDismiss = { deletePhotoTarget = null }
        )
    }
}

@Composable
fun StaffCard(
    staff: StaffRecord,
    onClick: () -> Unit,
    onAddOrEditPhoto: () -> Unit = {},
    onDeletePhoto: () -> Unit = {}
) {
    val isBn = isBengali()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("staff_card_${staff.staffId}"),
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
                photoSource = staff.photoUrl,
                fallbackIcon = Icons.Rounded.Group,
                contentDescription = staff.fullName,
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
                        text = staff.fullName,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    MemberInlinePhotoActionRow(
                        hasPhoto = !staff.photoUrl.isNullOrBlank(),
                        onAddOrEditPhoto = onAddOrEditPhoto,
                        onDeletePhoto = onDeletePhoto,
                        tagPrefix = "staff_${staff.staffId}"
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${staff.localizedDesignation(isBn)} • ${staff.localizedDepartment(isBn)}",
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
                        text = tr("দায়িত্ব: ${staff.localizedDuty(true)}", "Duty: ${staff.localizedDuty(false)}"),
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
                            text = tr("উপস্থিতি ${staff.attendanceRate}", "Attendance ${staff.attendanceRate}"),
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

