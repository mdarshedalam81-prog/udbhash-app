package com.example.ui.smc

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ProfilePhotoStorageHelper
import com.example.model.SchoolUserProfile
import com.example.model.SmcMemberRecord
import com.example.model.UserRole
import com.example.ui.components.MemberAvatarImage
import com.example.ui.components.MemberInlinePhotoActionRow
import com.example.ui.components.MemberPhotoPickerFormCard
import com.example.ui.components.RemoveMemberPhotoConfirmDialog
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashDropdownField
import com.example.ui.theme.UdbhashDropdownOption
import com.example.ui.theme.UdbhashFormField
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import kotlinx.coroutines.launch

@Composable
fun AdmSmcMembersScreen(
    profile: SchoolUserProfile,
    modifier: Modifier = Modifier,
    viewModel: SmcMemberViewModel = viewModel(
        factory = SmcMemberViewModel.Factory.forContext(LocalContext.current)
    )
) {
    val context = LocalContext.current
    val canManage = profile.resolvedRole in setOf(UserRole.ADMIN, UserRole.HEAD_TEACHER)
    val members by viewModel.filteredMembers.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()

    var pendingPhotoMemberId by remember { mutableStateOf<String?>(null) }
    var deletePhotoTarget by remember { mutableStateOf<SmcMemberRecord?>(null) }
    var deleteMemberTarget by remember { mutableStateOf<SmcMemberRecord?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<SmcMemberRecord?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val targetId = pendingPhotoMemberId
        pendingPhotoMemberId = null
        if (uri != null && !targetId.isNullOrBlank()) {
            viewModel.uploadSmcPhoto(context, targetId, uri)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("smc_member_directory_screen"),
        containerColor = UdbhashCanvas,
        floatingActionButton = {
            if (canManage) {
                FloatingActionButton(
                    onClick = {
                        editingMember = null
                        showFormDialog = true
                    },
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary,
                    modifier = Modifier.testTag("fab_new_smc_member")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = tr("নতুন সদস্য", "New Member"))
                        Text(
                            text = tr("নতুন সদস্য", "Add Member"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
                Column {
                    Text(
                        text = tr("বিদ্যালয় পরিচালনা কমিটি (এসএমসি)", "School Managing Committee (SMC)"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "সর্বমোট ${members.size} জন এসএমসি সদস্য • নামের পাশে ছবি যুক্ত, পরিবর্তন ও মুছতে পারবেন",
                            "Total ${members.size} SMC members • Add, edit, or delete photos beside each name"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::setSearchQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("smc_search_input"),
                    textStyle = udbhashInputTextStyle(),
                    placeholder = {
                        Text(
                            text = tr(
                                "সদস্যের নাম, পদবী বা কোড দিয়ে খুঁজুন...",
                                "Search by member name, designation, or code..."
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

                if (members.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupervisorAccount,
                                contentDescription = null,
                                tint = UdbhashAccentInk,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = tr("কোনো এসএমসি সদস্য পাওয়া যায়নি", "No SMC members found"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = UdbhashNavy
                            )
                            if (canManage) {
                                Text(
                                    text = tr(
                                        "নিচের \"নতুন সদস্য\" বাটনে ট্যাপ করে গ্যালারি থেকে ছবিসহ এসএমসি সদস্য যোগ করুন।",
                                        "Tap \"Add Member\" below to add an SMC member with a gallery photo."
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 13.sp,
                                    color = UdbhashSlateText
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(members, key = { it.id.ifBlank { it.memberCode } }) { member ->
                            SmcMemberCard(
                                member = member,
                                canManage = canManage,
                                onAddOrEditPhoto = {
                                    pendingPhotoMemberId = member.id
                                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                onDeletePhoto = { deletePhotoTarget = member },
                                onEditMember = {
                                    editingMember = member
                                    showFormDialog = true
                                },
                                onDeleteMember = { deleteMemberTarget = member }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog && canManage) {
        SmcMemberEditorDialog(
            existing = editingMember,
            onDismiss = { showFormDialog = false },
            onSave = { fullName, designation, category, mobile, termPeriod, details, photoUrl ->
                val target = editingMember
                if (target == null) {
                    viewModel.addSmcMember(
                        fullName = fullName,
                        designation = designation,
                        committeeCategory = category,
                        mobileNumber = mobile,
                        termPeriod = termPeriod,
                        occupationOrDetails = details,
                        photoUrl = photoUrl,
                        onSuccess = { showFormDialog = false }
                    )
                } else {
                    viewModel.updateSmcMember(
                        existing = target,
                        fullName = fullName,
                        designation = designation,
                        committeeCategory = category,
                        mobileNumber = mobile,
                        termPeriod = termPeriod,
                        occupationOrDetails = details,
                        photoUrl = photoUrl,
                        onSuccess = { showFormDialog = false }
                    )
                }
            }
        )
    }

    deletePhotoTarget?.let { target ->
        RemoveMemberPhotoConfirmDialog(
            memberName = target.fullName,
            onConfirm = {
                val targetId = target.id
                deletePhotoTarget = null
                viewModel.removeSmcPhoto(targetId)
            },
            onDismiss = { deletePhotoTarget = null }
        )
    }

    deleteMemberTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteMemberTarget = null },
            containerColor = UdbhashPureWhite,
            title = {
                Text(
                    text = tr("এসএমসি সদস্য মুছবেন?", "Remove SMC Member?"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashNavy
                )
            },
            text = {
                Text(
                    text = tr(
                        "আপনি কি নিশ্চিতভাবে ${target.fullName}-কে এসএমসি তালিকা থেকে মুছে ফেলতে চান?",
                        "Are you sure you want to remove ${target.fullName} from the SMC directory?"
                    ),
                    fontFamily = BengaliFontFamily,
                    color = UdbhashSlateText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = target.id
                        deleteMemberTarget = null
                        viewModel.deleteSmcMember(id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashActionDanger,
                        contentColor = UdbhashWhiteText
                    )
                ) {
                    Text(tr("মুছে ফেলুন", "Remove"), fontFamily = BengaliFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteMemberTarget = null }) {
                    Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, color = UdbhashSlateText)
                }
            }
        )
    }
}

@Composable
fun SmcMemberCard(
    member: SmcMemberRecord,
    canManage: Boolean,
    onAddOrEditPhoto: () -> Unit,
    onDeletePhoto: () -> Unit,
    onEditMember: () -> Unit,
    onDeleteMember: () -> Unit
) {
    val isBn = isBengali()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("smc_card_${member.memberCode}"),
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
                photoSource = member.photoUrl,
                fallbackIcon = Icons.Rounded.SupervisorAccount,
                contentDescription = member.fullName,
                size = 56.dp,
                onClick = if (canManage) onAddOrEditPhoto else null
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = member.fullName,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (canManage) {
                        MemberInlinePhotoActionRow(
                            hasPhoto = !member.photoUrl.isNullOrBlank(),
                            onAddOrEditPhoto = onAddOrEditPhoto,
                            onDeletePhoto = onDeletePhoto,
                            tagPrefix = "smc_${member.memberCode}"
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${member.localizedDesignation(isBn)} • ${member.localizedCategory(isBn)}",
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    color = UdbhashAccentInk,
                    fontWeight = FontWeight.SemiBold
                )
                if (member.mobileNumber.isNotBlank() || member.termPeriod.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = listOfNotNull(
                            member.mobileNumber.takeIf { it.isNotBlank() },
                            member.termPeriod.takeIf { it.isNotBlank() }?.let { tr("মেয়াদ: $it", "Term: $it") }
                        ).joinToString(" • "),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
                if (member.occupationOrDetails.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = member.occupationOrDetails,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (canManage) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onEditMember,
                            modifier = Modifier.testTag("smc_edit_member_${member.memberCode}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = tr("তথ্য সম্পাদনা", "Edit Member"),
                                tint = UdbhashRoyalBlue,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onDeleteMember,
                            modifier = Modifier.testTag("smc_delete_member_${member.memberCode}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = tr("সদস্য মুছুন", "Delete Member"),
                                tint = UdbhashActionDanger,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmcMemberEditorDialog(
    existing: SmcMemberRecord?,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        designation: String,
        committeeCategory: String,
        mobileNumber: String,
        termPeriod: String,
        occupationOrDetails: String,
        photoUrl: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isBn = isBengali()

    var photoSource by remember(existing) { mutableStateOf(existing?.photoUrl) }
    var fullName by remember(existing) { mutableStateOf(existing?.fullName.orEmpty()) }
    var designation by remember(existing) {
        mutableStateOf(existing?.designation?.ifBlank { "এসএমসি সদস্য" } ?: "সভাপতি")
    }
    var category by remember(existing) {
        mutableStateOf(existing?.committeeCategory?.ifBlank { "EXECUTIVE" } ?: "EXECUTIVE")
    }
    var mobileNumber by remember(existing) { mutableStateOf(existing?.mobileNumber.orEmpty()) }
    var termPeriod by remember(existing) {
        mutableStateOf(existing?.termPeriod?.ifBlank { "২০২৫ - ২০২৭" } ?: "২০২৫ - ২০২৭")
    }
    var details by remember(existing) { mutableStateOf(existing?.occupationOrDetails.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val designationOptions = remember(isBn) {
        listOf(
            UdbhashDropdownOption("সভাপতি", if (isBn) "সভাপতি" else "President (Chairman)"),
            UdbhashDropdownOption("সহ-সভাপতি", if (isBn) "সহ-সভাপতি" else "Vice President"),
            UdbhashDropdownOption("সদস্য সচিব (প্রধান শিক্ষক)", if (isBn) "সদস্য সচিব (প্রধান শিক্ষক)" else "Member Secretary (Head Teacher)"),
            UdbhashDropdownOption("অভিভাবক প্রতিনিধি", if (isBn) "অভিভাবক প্রতিনিধি" else "Guardian Representative"),
            UdbhashDropdownOption("শিক্ষক প্রতিনিধি", if (isBn) "শিক্ষক প্রতিনিধি" else "Teacher Representative"),
            UdbhashDropdownOption("দাতা সদস্য", if (isBn) "দাতা সদস্য" else "Donor Member"),
            UdbhashDropdownOption("বিদ্যোৎসাহী সদস্য", if (isBn) "বিদ্যোৎসাহী সদস্য" else "Education Enthusiast Member"),
            UdbhashDropdownOption("এসএমসি সদস্য", if (isBn) "এসএমসি সদস্য" else "SMC Member")
        )
    }

    val categoryOptions = remember(isBn) {
        listOf(
            UdbhashDropdownOption("EXECUTIVE", if (isBn) "নির্বাহী পর্ষদ" else "Executive Board"),
            UdbhashDropdownOption("GUARDIAN_REP", if (isBn) "অভিভাবক প্রতিনিধি" else "Guardian Rep."),
            UdbhashDropdownOption("TEACHER_REP", if (isBn) "শিক্ষক প্রতিনিধি" else "Teacher Rep."),
            UdbhashDropdownOption("DONOR", if (isBn) "দাতা সদস্য" else "Donor Member"),
            UdbhashDropdownOption("ENTHUSIAST", if (isBn) "বিদ্যোৎসাহী" else "Education Enthusiast")
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        title = {
            Text(
                text = if (existing == null) {
                    tr("নতুন এসএমসি সদস্য যুক্ত করুন", "Add SMC Member")
                } else {
                    tr("এসএমসি সদস্যের তথ্য সম্পাদনা", "Edit SMC Member")
                },
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MemberPhotoPickerFormCard(
                    photoSource = photoSource,
                    fallbackIcon = Icons.Rounded.SupervisorAccount,
                    labelBn = "সদস্যের ছবি (ফোন গ্যালারি)",
                    labelEn = "Member Photo (Phone Gallery)",
                    onGalleryPhotoPicked = { uri ->
                        coroutineScope.launch {
                            val res = ProfilePhotoStorageHelper(context).compressAvatarFromGallery(uri)
                            if (res.isSuccess) {
                                photoSource = res.getOrNull()
                                errorMsg = null
                            } else {
                                errorMsg = res.exceptionOrNull()?.message
                            }
                        }
                    },
                    onClearPhoto = { photoSource = null },
                    tagPrefix = "smc_dialog_photo"
                )

                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg!!,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp,
                        color = UdbhashDangerRed
                    )
                }

                UdbhashFormField(
                    label = tr("পূর্ণ নাম", "Full Name"),
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        errorMsg = null
                    },
                    placeholder = tr("যেমন: আলহাজ্ব আবুল কালাম আজাদ", "e.g., Md. Abul Kalam Azad"),
                    required = true,
                    leadingIcon = Icons.Rounded.Person,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                val currentDesigLabel = designationOptions.firstOrNull {
                    it.value == designation || it.label == designation
                }?.label ?: designation

                UdbhashDropdownField(
                    label = tr("পদবী", "Designation"),
                    selectedLabel = currentDesigLabel,
                    options = designationOptions,
                    onOptionSelected = { designation = it },
                    required = true,
                    leadingIcon = Icons.Rounded.Badge
                )

                val currentCatLabel = categoryOptions.firstOrNull {
                    it.value == category
                }?.label ?: category

                UdbhashDropdownField(
                    label = tr("কমিটি বিভাগ", "Committee Category"),
                    selectedLabel = currentCatLabel,
                    options = categoryOptions,
                    onOptionSelected = { category = it },
                    required = true,
                    leadingIcon = Icons.Rounded.Category
                )

                UdbhashFormField(
                    label = tr("মোবাইল নম্বর", "Mobile Number"),
                    value = mobileNumber,
                    onValueChange = { mobileNumber = it },
                    placeholder = "017XXXXXXXX",
                    leadingIcon = Icons.Rounded.Phone,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    )
                )

                UdbhashFormField(
                    label = tr("কমিটির মেয়াদ", "Term Period"),
                    value = termPeriod,
                    onValueChange = { termPeriod = it },
                    placeholder = "২০২৫ - ২০২৭",
                    leadingIcon = Icons.Rounded.CalendarMonth,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                UdbhashFormField(
                    label = tr("পেশা বা পরিচয়", "Occupation / Details"),
                    value = details,
                    onValueChange = { details = it },
                    placeholder = tr("যেমন: সমাজসেবক ও শিক্ষানুরাগী", "e.g., Social Worker & Patron"),
                    leadingIcon = Icons.Rounded.WorkOutline,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.trim().length < 2) {
                        errorMsg = trStatic(
                            "সদস্যের পূর্ণ নাম কমপক্ষে ২ অক্ষরের হতে হবে।",
                            "Member full name must be at least 2 characters."
                        )
                        return@Button
                    }
                    onSave(
                        fullName.trim(),
                        designation.trim(),
                        category,
                        mobileNumber.trim(),
                        termPeriod.trim(),
                        details.trim(),
                        photoSource
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("smc_dialog_save_button")
            ) {
                Text(tr("সংরক্ষণ করুন", "Save"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, color = UdbhashSlateText)
            }
        }
    )
}
