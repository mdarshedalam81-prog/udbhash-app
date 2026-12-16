package com.example.ui.staff

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.model.StaffRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashInputBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSubScreenTopBar
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr

@Composable
fun StaffProfileScreen(
    staff: StaffRecord,
    viewModel: StaffManagementViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isBn = isBengali()
    val context = androidx.compose.ui.platform.LocalContext.current
    val staffRecords by viewModel.staffList.collectAsStateWithLifecycle()
    val liveStaff = staffRecords.firstOrNull { it.id == staff.id } ?: staff
    var tempCameraUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var showRemovePhotoDialog by remember { mutableStateOf(false) }
    var showDeactivateDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            viewModel.uploadStaffPhoto(context, liveStaff.id, uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && tempCameraUri != null) {
            viewModel.uploadStaffPhoto(context, liveStaff.id, tempCameraUri!!)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("staff_profile_screen"),
        containerColor = UdbhashCanvas,
        topBar = {
            UdbhashSubScreenTopBar(
                title = tr("স্টাফ প্রোফাইল ও বিবরণী", "Staff Profile & Details"),
                subtitle = liveStaff.localizedDesignation(isBn),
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
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        color = UdbhashAccentInk.copy(alpha = 0.15f),
                        border = BorderStroke(2.dp, UdbhashAccentInk)
                    ) {
                        if (!liveStaff.photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = liveStaff.photoUrl,
                                contentDescription = liveStaff.fullName,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Group,
                                    contentDescription = null,
                                    tint = UdbhashAccentInk,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                galleryLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UdbhashRoyalBlue,
                                contentColor = UdbhashOnPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = tr("গ্যালারি", "Gallery"), fontSize = 13.5.sp, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                val photoFile = java.io.File(context.cacheDir, "staff_${liveStaff.id}_${System.currentTimeMillis()}.jpg")
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                                tempCameraUri = uri
                                cameraLauncher.launch(uri)
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = UdbhashPureWhite,
                                contentColor = UdbhashNavy
                            ),
                            border = BorderStroke(1.dp, UdbhashInputBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = UdbhashNavy, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = tr("ক্যামেরা", "Camera"), fontSize = 13.5.sp, color = UdbhashNavy, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
                        }

                        if (!liveStaff.photoUrl.isNullOrBlank()) {
                            Button(
                                onClick = { showRemovePhotoDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = UdbhashActionDanger,
                                    contentColor = UdbhashWhiteText
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = tr("ছবি মুছুন", "Remove Photo"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = liveStaff.fullName,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = UdbhashNavy,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = tr(
                            "স্টাফ আইডি: ${liveStaff.staffId} • ${liveStaff.localizedDesignation(true)}",
                            "Staff ID: ${liveStaff.staffId} • ${liveStaff.localizedDesignation(false)}"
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
                                "বিভাগ: ${liveStaff.localizedDepartment(true)}",
                                "Department: ${liveStaff.localizedDepartment(false)}"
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

            StaffProfileSectionCard(tr("দাপ্তরিক ও কর্মসংস্থান তথ্য", "Official & Employment Details"), listOf(
                tr("ক্যাটাগরি", "Category") to liveStaff.localizedCategory(isBn),
                tr("মোবাইল নম্বর", "Mobile Number") to liveStaff.mobileNumber,
                tr("যোগদানের তারিখ", "Joining Date") to liveStaff.joiningDate,
                tr("নির্ধারিত দায়িত্ব", "Assigned Duty") to liveStaff.localizedDuty(isBn),
                tr("উপস্থিতির হার", "Attendance Rate") to liveStaff.attendanceRate,
                tr("মাসিক বেতন", "Monthly Salary") to "৳ ${liveStaff.salaryAmount}",
                tr("কর্মসংস্থান স্ট্যাটাস", "Employment Status") to liveStaff.localizedStatus(isBn)
            ))

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { showDeactivateDialog = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashActionDanger,
                    contentColor = UdbhashWhiteText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.PersonOff, contentDescription = null, tint = UdbhashWhiteText)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("স্টাফ অ্যাকাউন্ট ডিঅ্যাক্টিভেট করুন", "Deactivate Staff Account"),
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

    if (showRemovePhotoDialog) {
        AlertDialog(
            onDismissRequest = { showRemovePhotoDialog = false },
            containerColor = UdbhashPureWhite,
            title = { Text(tr("প্রোফাইল ছবি মুছবেন?", "Remove Profile Photo?"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, color = UdbhashNavy) },
            text = { Text(tr("আপনি কি নিশ্চিতভাবে স্টাফের প্রোফাইল ছবিটি মুছে ফেলতে চান?", "Are you sure you want to remove this staff member's profile photo?"), fontFamily = BengaliFontFamily, color = UdbhashSlateText) },
            confirmButton = {
                Button(
                    onClick = {
                        showRemovePhotoDialog = false
                        viewModel.removeStaffPhoto(liveStaff.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashActionDanger, contentColor = UdbhashWhiteText)
                ) {
                    Text(tr("মুছে ফেলুন", "Remove"), fontFamily = BengaliFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemovePhotoDialog = false }) {
                    Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, color = UdbhashSlateText)
                }
            }
        )
    }

    if (showDeactivateDialog) {
        AlertDialog(
            onDismissRequest = { showDeactivateDialog = false },
            containerColor = UdbhashPureWhite,
            title = { Text(tr("স্টাফ ডিঅ্যাক্টিভেট করবেন?", "Deactivate Staff?"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, color = UdbhashNavy) },
            text = { Text(tr("আপনি কি নিশ্চিতভাবে ${liveStaff.fullName}-এর অ্যাকাউন্ট ডিঅ্যাক্টিভেট করতে চান?", "Are you sure you want to deactivate ${liveStaff.fullName}'s account?"), fontFamily = BengaliFontFamily, color = UdbhashSlateText) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeactivateDialog = false
                        viewModel.deactivateStaff(liveStaff.id)
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashActionDanger, contentColor = UdbhashWhiteText)
                ) {
                    Text(tr("ডিঅ্যাক্টিভেট", "Deactivate"), fontFamily = BengaliFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeactivateDialog = false }) {
                    Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, color = UdbhashSlateText)
                }
            }
        )
    }
}

@Composable
fun StaffProfileSectionCard(title: String, items: List<Pair<String, String>>) {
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
