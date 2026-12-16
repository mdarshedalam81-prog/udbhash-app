package com.example.ui.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AssignmentStatus
import com.example.model.ClassTeacherDisplayItem
import com.example.model.SchoolAcademicCatalog
import com.example.model.SchoolClassOption
import com.example.model.TeacherRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.IconBlue
import com.example.ui.theme.IconPurple
import com.example.ui.theme.IconTeal
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.UdbhashWarningBorder
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun ClassTeacherPanelScreen(
    viewModel: TeacherAssignmentViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isBn = isBengali()

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ClassTeacherDisplayItem?>(null) }
    var deleteCandidate by remember { mutableStateOf<ClassTeacherDisplayItem?>(null) }
    var duplicateWarningPrompt by remember { mutableStateOf<PendingClassTeacherSave?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .testTag("class_teacher_panel_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ClassTeacherHeaderCard(
                    totalCount = uiState.allClassTeachers.size,
                    activeCount = uiState.allClassTeachers.count {
                        it.assignment.resolvedStatus == AssignmentStatus.ACTIVE
                    },
                    canManage = uiState.canManageAssignments,
                    onAddClick = {
                        editingItem = null
                        showEditorDialog = true
                    }
                )
            }

            if (!uiState.feedbackMessage.isNullOrBlank()) {
                item {
                    AssignmentFeedbackBanner(
                        message = uiState.feedbackMessage!!,
                        onDismiss = { viewModel.clearFeedback() }
                    )
                }
            }

            item {
                ClassTeacherFilterCard(
                    searchQuery = uiState.classTeacherSearchQuery,
                    onSearchChange = { viewModel.setClassTeacherSearch(it) },
                    classOptions = uiState.classOptions,
                    selectedClassFilter = uiState.classTeacherClassFilter,
                    onClassFilterChange = { viewModel.setClassTeacherClassFilter(it) },
                    isBn = isBn
                )
            }

            when {
                uiState.isLoading -> {
                    item { AssignmentLoadingCard() }
                }

                !uiState.errorMessage.isNullOrBlank() -> {
                    item {
                        AssignmentErrorBanner(
                            errorMessage = uiState.errorMessage!!,
                            onRetry = { viewModel.retry() }
                        )
                    }
                }

                uiState.filteredClassTeachers.isEmpty() -> {
                    item {
                        AssignmentEmptyStateCard(
                            title = tr("কোনো শ্রেণি শিক্ষক পাওয়া যায়নি", "No Class Teachers Found"),
                            subtitle = if (uiState.canManageAssignments) {
                                tr(
                                    "নতুন শ্রেণি শিক্ষক নিযুক্ত করতে উপরের 'শ্রেণি শিক্ষক যুক্ত করুন' বাটনে ট্যাপ করুন।",
                                    "Tap 'Assign Class Teacher' above to assign a class teacher."
                                )
                            } else {
                                tr(
                                    "বর্তমান ফিল্টার অনুযায়ী কোনো শ্রেণি শিক্ষকের তথ্য নেই।",
                                    "No class teacher assignments match the current filter."
                                )
                            }
                        )
                    }
                }

                else -> {
                    items(
                        items = uiState.filteredClassTeachers,
                        key = { it.assignment.id.ifBlank { "${it.assignment.teacherId}_${it.assignment.classId}_${it.assignment.section}" } }
                    ) { item ->
                        ClassTeacherAssignmentCard(
                            item = item,
                            classOptions = uiState.classOptions,
                            canManage = uiState.canManageAssignments,
                            isBn = isBn,
                            onEdit = {
                                editingItem = item
                                showEditorDialog = true
                            },
                            onDelete = { deleteCandidate = item }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showEditorDialog) {
        ClassTeacherEditorDialog(
            editingItem = editingItem,
            teachers = uiState.teachers,
            classOptions = uiState.classOptions,
            isSaving = uiState.isSaving,
            onDismiss = { showEditorDialog = false },
            onSave = { teacher, classOption, section, status ->
                viewModel.saveClassTeacherAssignment(
                    existingId = editingItem?.assignment?.id.orEmpty(),
                    teacher = teacher,
                    classOption = classOption,
                    section = section,
                    status = status,
                    allowMultipleActive = false,
                    onSuccess = { showEditorDialog = false },
                    onDuplicateConflict = { conflictMessage ->
                        duplicateWarningPrompt = PendingClassTeacherSave(
                            existingId = editingItem?.assignment?.id.orEmpty(),
                            teacher = teacher,
                            classOption = classOption,
                            section = section,
                            status = status,
                            conflictMessage = conflictMessage
                        )
                    }
                )
            }
        )
    }

    duplicateWarningPrompt?.let { pending ->
        AlertDialog(
            onDismissRequest = { duplicateWarningPrompt = null },
            containerColor = UdbhashPureWhite,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = tr("একই শ্রেণি ও শাখায় সক্রিয় শ্রেণি শিক্ষক রয়েছে", "Active Class Teacher Already Exists"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
            },
            text = {
                Text(
                    text = tr(
                        "${pending.conflictMessage}\n\nআপনি কি অ্যাডমিন অনুমতিতে একই শ্রেণি ও শাখায় একাধিক সক্রিয় শ্রেণি শিক্ষক সংরক্ষণ করতে চান?",
                        "${pending.conflictMessage}\n\nDo you want to override and allow multiple active class teachers for this class & section?"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.sp,
                    color = UdbhashSlateText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = pending
                        duplicateWarningPrompt = null
                        viewModel.saveClassTeacherAssignment(
                            existingId = target.existingId,
                            teacher = target.teacher,
                            classOption = target.classOption,
                            section = target.section,
                            status = target.status,
                            allowMultipleActive = true,
                            onSuccess = { showEditorDialog = false }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("override_duplicate_class_teacher_button")
                ) {
                    Text(
                        text = tr("অনুমোদন ও সংরক্ষণ", "Override & Save"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { duplicateWarningPrompt = null }) {
                    Text(
                        text = tr("বাতিল", "Cancel"),
                        fontFamily = BengaliFontFamily,
                        color = UdbhashSlateText
                    )
                }
            }
        )
    }

    deleteCandidate?.let { candidate ->
        val classDisplay = SchoolAcademicCatalog.classDisplayName(
            candidate.assignment.classId.ifBlank { candidate.assignment.className },
            isBn = isBn,
            extraClasses = uiState.classOptions
        )
        val secDisplay = SchoolAcademicCatalog.localizeSectionLabel(candidate.assignment.section, isBn)
        DeleteAssignmentConfirmDialog(
            title = tr("শ্রেণি শিক্ষক পদায়ন মুছে ফেলুন", "Remove Class Teacher Assignment"),
            targetSummary = "${candidate.resolvedName} — $classDisplay ($secDisplay)",
            isBusy = uiState.isSaving,
            onConfirm = {
                viewModel.deleteClassTeacherAssignment(candidate.assignment.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

private data class PendingClassTeacherSave(
    val existingId: String,
    val teacher: TeacherRecord,
    val classOption: SchoolClassOption,
    val section: String,
    val status: AssignmentStatus,
    val conflictMessage: String
)

@Composable
private fun ClassTeacherHeaderCard(
    totalCount: Int,
    activeCount: Int,
    canManage: Boolean,
    onAddClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = IconPurple.copy(alpha = 0.12f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupervisorAccount,
                        contentDescription = null,
                        tint = IconPurple,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("শ্রেণি শিক্ষক প্যানেল", "Class Teacher Panel"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "মোট $totalCount টি পদায়ন • সক্রিয় $activeCount জন",
                            "Total $totalCount assignments • $activeCount active"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp,
                        color = UdbhashSlateText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (canManage) UdbhashWarningBg else UdbhashSoftSurface,
                    border = BorderStroke(1.dp, if (canManage) UdbhashWarningBorder else UdbhashCardBorder)
                ) {
                    Text(
                        text = if (canManage) {
                            tr("অ্যাডমিন নিয়ন্ত্রণ", "Admin Edit")
                        } else {
                            tr("দেখার অনুমতি", "Read Only")
                        },
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (canManage) {
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_class_teacher_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("শ্রেণি শিক্ষক যুক্ত করুন", "Assign Class Teacher"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassTeacherFilterCard(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    classOptions: List<SchoolClassOption>,
    selectedClassFilter: String,
    onClassFilterChange: (String) -> Unit,
    isBn: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                textStyle = udbhashInputTextStyle(),
                placeholder = {
                    Text(
                        text = tr(
                            "নাম, শিক্ষক আইডি, শ্রেণি বা শাখা দিয়ে খুঁজুন...",
                            "Search by name, teacher ID, class or section..."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 14.sp,
                        color = UdbhashSlateText
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = UdbhashSlateText)
                },
                shape = RoundedCornerShape(14.dp),
                colors = udbhashInputColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("class_teacher_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedClassFilter == "ALL",
                    onClick = { onClassFilterChange("ALL") },
                    label = {
                        Text(
                            text = tr("সকল শ্রেণি", "All Classes"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = UdbhashRoyalBlue,
                        selectedLabelColor = UdbhashOnPrimary,
                        containerColor = UdbhashSoftSurface,
                        labelColor = UdbhashNavy
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedClassFilter == "ALL",
                        borderColor = UdbhashCardBorder,
                        selectedBorderColor = UdbhashRoyalBlue
                    ),
                    modifier = Modifier.testTag("class_filter_ALL")
                )

                classOptions.forEach { cls ->
                    val selected = selectedClassFilter.equals(cls.classId, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onClassFilterChange(cls.classId) },
                        label = {
                            Text(
                                text = if (isBn) cls.nameBn else cls.nameEn,
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UdbhashRoyalBlue,
                            selectedLabelColor = UdbhashOnPrimary,
                            containerColor = UdbhashSoftSurface,
                            labelColor = UdbhashNavy
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = UdbhashCardBorder,
                            selectedBorderColor = UdbhashRoyalBlue
                        ),
                        modifier = Modifier.testTag("class_filter_${cls.classId}")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClassTeacherAssignmentCard(
    item: ClassTeacherDisplayItem,
    classOptions: List<SchoolClassOption>,
    canManage: Boolean,
    isBn: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val assignment = item.assignment
    val classDisplay = SchoolAcademicCatalog.classDisplayName(
        assignment.classId.ifBlank { assignment.className },
        isBn = isBn,
        extraClasses = classOptions
    )
    val sectionDisplay = SchoolAcademicCatalog.localizeSectionLabel(assignment.section, isBn)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("class_teacher_card_${assignment.id}"),
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TeacherCircleAvatar(
                    name = item.resolvedName,
                    photoUrl = item.resolvedPhotoUrl,
                    size = 54.dp,
                    accentColor = IconPurple
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.resolvedName,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = UdbhashNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.resolvedDesignation,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp,
                        color = UdbhashSlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = IconBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = tr("আইডি: ${assignment.teacherId}", "ID: ${assignment.teacherId}"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = UdbhashNavy
                        )
                    }
                }

                AssignmentStatusBadge(status = assignment.resolvedStatus)
            }

            HorizontalDivider(color = UdbhashCardBorder)

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IconPurple.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, IconPurple.copy(alpha = 0.22f))
                ) {
                    Text(
                        text = tr("শ্রেণি: $classDisplay", "Class: $classDisplay"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = IconPurple,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                if (sectionDisplay.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = IconTeal.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, IconTeal.copy(alpha = 0.22f))
                    ) {
                        Text(
                            text = tr("শাখা/বিভাগ: $sectionDisplay", "Section: $sectionDisplay"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = IconTeal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                if (!item.resolvedMobile.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = null,
                                tint = UdbhashSlateText,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = item.resolvedMobile,
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashNavy
                            )
                        }
                    }
                }
            }

            if (canManage) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("edit_class_teacher_${assignment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = tr("সম্পাদনা করুন", "Edit Assignment"),
                            tint = IconBlue
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_class_teacher_${assignment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = tr("মুছে ফেলুন", "Delete Assignment"),
                            tint = UdbhashActionDanger
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClassTeacherEditorDialog(
    editingItem: ClassTeacherDisplayItem?,
    teachers: List<TeacherRecord>,
    classOptions: List<SchoolClassOption>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (TeacherRecord, SchoolClassOption, String, AssignmentStatus) -> Unit
) {
    val isBn = isBengali()
    var selectedTeacher by remember(editingItem, teachers) {
        mutableStateOf(
            editingItem?.teacher ?: teachers.firstOrNull {
                editingItem != null && (it.teacherId == editingItem.assignment.teacherId || it.id == editingItem.assignment.teacherId)
            } ?: teachers.firstOrNull()
        )
    }

    var selectedClass by remember(editingItem, classOptions) {
        mutableStateOf(
            classOptions.firstOrNull { opt ->
                editingItem != null && (
                    opt.classId.equals(editingItem.assignment.classId, ignoreCase = true) ||
                        SchoolAcademicCatalog.canonicalClassId(opt.classId) == SchoolAcademicCatalog.canonicalClassId(editingItem.assignment.classId)
                    )
            } ?: classOptions.first()
        )
    }

    var selectedSection by remember(editingItem, selectedClass) {
        mutableStateOf(
            editingItem?.assignment?.section?.takeIf { it.isNotBlank() }
                ?: selectedClass.sections.firstOrNull().orEmpty()
        )
    }

    var customSectionText by remember { mutableStateOf("") }
    var useCustomSection by remember { mutableStateOf(false) }

    var selectedStatus by remember(editingItem) {
        mutableStateOf(editingItem?.assignment?.resolvedStatus ?: AssignmentStatus.ACTIVE)
    }

    val effectiveSection = if (useCustomSection) customSectionText.trim() else selectedSection.trim()
    val canSubmit = !isSaving && selectedTeacher != null && effectiveSection.isNotBlank()

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (editingItem == null) {
                    tr("শ্রেণি শিক্ষক নিযুক্ত করুন", "Assign Class Teacher")
                } else {
                    tr("শ্রেণি শিক্ষক তথ্য হালনাগাদ", "Edit Class Teacher")
                },
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr("শিক্ষক নির্বাচন করুন", "Select Teacher"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = UdbhashNavy
                )
                TeacherPickerDropdown(
                    teachers = teachers,
                    selectedTeacher = selectedTeacher,
                    onSelectTeacher = { selectedTeacher = it },
                    accentColor = IconPurple,
                    testTag = "class_teacher_picker_dropdown"
                )

                Text(
                    text = tr("শ্রেণি নির্বাচন করুন", "Select Class"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = UdbhashNavy
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    classOptions.forEach { cls ->
                        val isSelected = selectedClass.classId == cls.classId
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedClass = cls
                                if (!useCustomSection && cls.sections.none { it == selectedSection }) {
                                    selectedSection = cls.sections.firstOrNull().orEmpty()
                                }
                            },
                            label = {
                                Text(
                                    text = if (isBn) cls.nameBn else cls.nameEn,
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UdbhashRoyalBlue,
                                selectedLabelColor = UdbhashOnPrimary,
                                containerColor = UdbhashSoftSurface,
                                labelColor = UdbhashNavy
                            )
                        )
                    }
                }

                Text(
                    text = tr("শাখা / বিভাগ নির্বাচন করুন", "Select Section / Group"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = UdbhashNavy
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedClass.sections.forEach { sec ->
                        val isSelected = !useCustomSection && selectedSection == sec
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                useCustomSection = false
                                selectedSection = sec
                            },
                            label = {
                                Text(
                                    text = SchoolAcademicCatalog.localizeSectionLabel(sec, isBn),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UdbhashRoyalBlue,
                                selectedLabelColor = UdbhashOnPrimary,
                                containerColor = UdbhashSoftSurface,
                                labelColor = UdbhashNavy
                            )
                        )
                    }
                    FilterChip(
                        selected = useCustomSection,
                        onClick = { useCustomSection = true },
                        label = {
                            Text(
                                text = tr("অন্যান্য", "Custom"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UdbhashRoyalBlue,
                            selectedLabelColor = UdbhashOnPrimary,
                            containerColor = UdbhashSoftSurface,
                            labelColor = UdbhashNavy
                        )
                    )
                }

                if (useCustomSection) {
                    OutlinedTextField(
                        value = customSectionText,
                        onValueChange = { customSectionText = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        label = {
                            Text(
                                text = tr("শাখা বা বিভাগের নাম লিখুন", "Enter section or group"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 13.sp
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .imePadding()
                    )
                }

                Text(
                    text = tr("অবস্থা (Status)", "Status"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = UdbhashNavy
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssignmentStatus.entries.forEach { st ->
                        val isSelected = selectedStatus == st
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedStatus = st },
                            label = {
                                Text(
                                    text = tr(st.titleBn, st.titleEn),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UdbhashRoyalBlue,
                                selectedLabelColor = UdbhashOnPrimary,
                                containerColor = UdbhashSoftSurface,
                                labelColor = UdbhashNavy
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val teacher = selectedTeacher ?: return@Button
                    onSave(teacher, selectedClass, effectiveSection, selectedStatus)
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_class_teacher_button")
            ) {
                Text(
                    text = if (isSaving) tr("সংরক্ষণ হচ্ছে...", "Saving...") else tr("সংরক্ষণ করুন", "Save"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
                modifier = Modifier.testTag("cancel_class_teacher_dialog")
            ) {
                Text(
                    text = tr("বাতিল", "Cancel"),
                    fontFamily = BengaliFontFamily,
                    color = UdbhashSlateText
                )
            }
        }
    )
}
