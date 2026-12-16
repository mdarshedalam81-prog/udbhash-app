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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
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
import com.example.model.SchoolAcademicCatalog
import com.example.model.SchoolClassOption
import com.example.model.SchoolSubjectOption
import com.example.model.SubjectTeacherDisplayItem
import com.example.model.TeacherRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.IconBlue
import com.example.ui.theme.IconOrange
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
fun SubjectTeacherPanelScreen(
    viewModel: TeacherAssignmentViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isBn = isBengali()

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<SubjectTeacherDisplayItem?>(null) }
    var deleteCandidate by remember { mutableStateOf<SubjectTeacherDisplayItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .testTag("subject_teacher_panel_screen"),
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
                SubjectTeacherHeaderCard(
                    totalCount = uiState.allSubjectTeachers.size,
                    activeCount = uiState.allSubjectTeachers.count {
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
                SubjectTeacherFilterCard(
                    searchQuery = uiState.subjectTeacherSearchQuery,
                    onSearchChange = { viewModel.setSubjectTeacherSearch(it) },
                    classOptions = uiState.classOptions,
                    selectedClassFilter = uiState.subjectTeacherClassFilter,
                    onClassFilterChange = { viewModel.setSubjectClassFilter(it) },
                    subjectOptions = uiState.subjectOptions,
                    selectedSubjectFilter = uiState.subjectTeacherSubjectFilter,
                    onSubjectFilterChange = { viewModel.setSubjectNameFilter(it) },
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

                uiState.filteredSubjectTeachers.isEmpty() -> {
                    item {
                        AssignmentEmptyStateCard(
                            title = tr("কোনো বিষয় শিক্ষক পাওয়া যায়নি", "No Subject Teachers Found"),
                            subtitle = if (uiState.canManageAssignments) {
                                tr(
                                    "নতুন বিষয় শিক্ষক নিযুক্ত করতে উপরের 'বিষয় শিক্ষক যুক্ত করুন' বাটনে ট্যাপ করুন।",
                                    "Tap 'Assign Subject Teacher' above to add a subject teacher."
                                )
                            } else {
                                tr(
                                    "বর্তমান ফিল্টার অনুযায়ী কোনো বিষয় শিক্ষকের তথ্য নেই।",
                                    "No subject teacher assignments match the current filter."
                                )
                            }
                        )
                    }
                }

                else -> {
                    items(
                        items = uiState.filteredSubjectTeachers,
                        key = { it.assignment.id.ifBlank { "${it.assignment.teacherId}_${it.assignment.subjectId}_${it.assignment.classIds.joinToString("_")}" } }
                    ) { item ->
                        SubjectTeacherAssignmentCard(
                            item = item,
                            classOptions = uiState.classOptions,
                            subjectOptions = uiState.subjectOptions,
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
        SubjectTeacherEditorDialog(
            editingItem = editingItem,
            teachers = uiState.teachers,
            classOptions = uiState.classOptions,
            subjectOptions = uiState.subjectOptions,
            isSaving = uiState.isSaving,
            onDismiss = { showEditorDialog = false },
            onSave = { teacher, subject, classIds, section, status ->
                viewModel.saveSubjectTeacherAssignment(
                    existingId = editingItem?.assignment?.id.orEmpty(),
                    teacher = teacher,
                    subject = subject,
                    selectedClassIds = classIds,
                    section = section,
                    status = status,
                    onSuccess = { showEditorDialog = false }
                )
            }
        )
    }

    deleteCandidate?.let { candidate ->
        DeleteAssignmentConfirmDialog(
            title = tr("বিষয় শিক্ষক পদায়ন মুছে ফেলুন", "Remove Subject Teacher Assignment"),
            targetSummary = "${candidate.resolvedName} — ${candidate.assignment.subjectName}",
            isBusy = uiState.isSaving,
            onConfirm = {
                viewModel.deleteSubjectTeacherAssignment(candidate.assignment.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@Composable
private fun SubjectTeacherHeaderCard(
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
                    color = IconTeal.copy(alpha = 0.12f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = IconTeal,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("বিষয় শিক্ষক প্যানেল", "Subject Teacher Panel"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "মোট $totalCount টি পদায়ন • সক্রিয় $activeCount টি",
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
                        .testTag("add_subject_teacher_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("বিষয় শিক্ষক যুক্ত করুন", "Assign Subject Teacher"),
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
private fun SubjectTeacherFilterCard(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    classOptions: List<SchoolClassOption>,
    selectedClassFilter: String,
    onClassFilterChange: (String) -> Unit,
    subjectOptions: List<SchoolSubjectOption>,
    selectedSubjectFilter: String,
    onSubjectFilterChange: (String) -> Unit,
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
                            "নাম, শিক্ষক আইডি বা বিষয় দিয়ে খুঁজুন...",
                            "Search by name, teacher ID or subject..."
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
                    .testTag("subject_teacher_search_input")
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
                    )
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
                        )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSubjectFilter == "ALL",
                    onClick = { onSubjectFilterChange("ALL") },
                    label = {
                        Text(
                            text = tr("সকল বিষয়", "All Subjects"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IconTeal,
                        selectedLabelColor = UdbhashPureWhite,
                        containerColor = UdbhashSoftSurface,
                        labelColor = UdbhashNavy
                    )
                )

                subjectOptions.forEach { sub ->
                    val selected = selectedSubjectFilter.equals(sub.subjectId, ignoreCase = true) ||
                        selectedSubjectFilter.equals(sub.nameBn, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onSubjectFilterChange(sub.subjectId) },
                        label = {
                            Text(
                                text = if (isBn) sub.nameBn else sub.nameEn,
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IconTeal,
                            selectedLabelColor = UdbhashPureWhite,
                            containerColor = UdbhashSoftSurface,
                            labelColor = UdbhashNavy
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectTeacherAssignmentCard(
    item: SubjectTeacherDisplayItem,
    classOptions: List<SchoolClassOption>,
    subjectOptions: List<SchoolSubjectOption>,
    canManage: Boolean,
    isBn: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val assignment = item.assignment
    val matchedSubject = subjectOptions.firstOrNull {
        it.subjectId.equals(assignment.subjectId, ignoreCase = true) ||
            it.nameBn.equals(assignment.subjectName, ignoreCase = true)
    }
    val subjectLabel = if (matchedSubject != null) {
        if (isBn) matchedSubject.nameBn else matchedSubject.nameEn
    } else {
        assignment.subjectName
    }
    val sectionLabel = if (assignment.section.isNotBlank()) {
        SchoolAcademicCatalog.localizeSectionLabel(assignment.section, isBn)
    } else {
        ""
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_teacher_card_${assignment.id}"),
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
                    accentColor = IconTeal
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
                    color = IconTeal.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, IconTeal.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = tr("বিষয়: $subjectLabel", "Subject: $subjectLabel"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = IconTeal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                assignment.classIds.forEach { cid ->
                    val clsDisplay = SchoolAcademicCatalog.classDisplayName(
                        classIdOrName = cid,
                        isBn = isBn,
                        extraClasses = classOptions
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = IconBlue.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, IconBlue.copy(alpha = 0.24f))
                    ) {
                        Text(
                            text = clsDisplay,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = IconBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                if (sectionLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = IconOrange.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, IconOrange.copy(alpha = 0.24f))
                    ) {
                        Text(
                            text = tr("শাখা/বিভাগ: $sectionLabel", "Section: $sectionLabel"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = IconOrange,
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
                            .testTag("edit_subject_teacher_${assignment.id}")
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
                            .testTag("delete_subject_teacher_${assignment.id}")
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
private fun SubjectTeacherEditorDialog(
    editingItem: SubjectTeacherDisplayItem?,
    teachers: List<TeacherRecord>,
    classOptions: List<SchoolClassOption>,
    subjectOptions: List<SchoolSubjectOption>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (TeacherRecord, SchoolSubjectOption, List<String>, String, AssignmentStatus) -> Unit
) {
    val isBn = isBengali()
    var selectedTeacher by remember(editingItem, teachers) {
        mutableStateOf(
            editingItem?.teacher ?: teachers.firstOrNull {
                editingItem != null && (it.teacherId == editingItem.assignment.teacherId || it.id == editingItem.assignment.teacherId)
            } ?: teachers.firstOrNull()
        )
    }

    var selectedSubject by remember(editingItem, subjectOptions) {
        mutableStateOf(
            subjectOptions.firstOrNull { opt ->
                editingItem != null && (
                    opt.subjectId.equals(editingItem.assignment.subjectId, ignoreCase = true) ||
                        opt.nameBn.equals(editingItem.assignment.subjectName, ignoreCase = true)
                    )
            } ?: subjectOptions.first()
        )
    }

    var useCustomSubject by remember(editingItem) {
        mutableStateOf(
            editingItem != null && subjectOptions.none { opt ->
                opt.subjectId.equals(editingItem.assignment.subjectId, ignoreCase = true) ||
                    opt.nameBn.equals(editingItem.assignment.subjectName, ignoreCase = true)
            }
        )
    }
    var customSubjectName by remember(editingItem) {
        mutableStateOf(
            if (useCustomSubject) editingItem?.assignment?.subjectName.orEmpty() else ""
        )
    }

    var selectedClassIds by remember(editingItem) {
        mutableStateOf(
            editingItem?.assignment?.classIds
                ?.map { SchoolAcademicCatalog.canonicalClassId(it) }
                ?.distinct()
                ?: listOf(classOptions.first().classId)
        )
    }

    val sectionChoices = remember(isBn) {
        listOf(
            "" to if (isBn) "সকল শাখা (ঐচ্ছিক)" else "All Sections (Optional)",
            "শাখা ক" to if (isBn) "শাখা ক" else "Section A",
            "শাখা খ" to if (isBn) "শাখা খ" else "Section B",
            "শাখা গ" to if (isBn) "শাখা গ" else "Section C",
            "বিজ্ঞান" to if (isBn) "বিজ্ঞান" else "Science",
            "মানবিক" to if (isBn) "মানবিক" else "Humanities",
            "ব্যবসায় শিক্ষা" to if (isBn) "ব্যবসায় শিক্ষা" else "Business Studies"
        )
    }
    var selectedSection by remember(editingItem) {
        mutableStateOf(editingItem?.assignment?.section.orEmpty())
    }
    var selectedStatus by remember(editingItem) {
        mutableStateOf(editingItem?.assignment?.resolvedStatus ?: AssignmentStatus.ACTIVE)
    }

    val effectiveSubject = if (useCustomSubject) {
        val clean = customSubjectName.trim()
        SchoolSubjectOption(
            subjectId = "SUB_${clean.uppercase().replace(" ", "_").take(12)}",
            nameBn = clean,
            nameEn = clean
        )
    } else {
        selectedSubject
    }

    val canSubmit = !isSaving &&
        selectedTeacher != null &&
        effectiveSubject.nameBn.isNotBlank() &&
        selectedClassIds.isNotEmpty()

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (editingItem == null) {
                    tr("বিষয় শিক্ষক নিযুক্ত করুন", "Assign Subject Teacher")
                } else {
                    tr("বিষয় শিক্ষক তথ্য হালনাগাদ", "Edit Subject Teacher")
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
                    accentColor = IconTeal,
                    testTag = "subject_teacher_picker_dropdown"
                )

                Text(
                    text = tr("বিষয় নির্বাচন করুন", "Select Subject"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = UdbhashNavy
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjectOptions.forEach { sub ->
                        val isSelected = !useCustomSubject && selectedSubject.subjectId == sub.subjectId
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                useCustomSubject = false
                                selectedSubject = sub
                            },
                            label = {
                                Text(
                                    text = if (isBn) sub.nameBn else sub.nameEn,
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IconTeal,
                                selectedLabelColor = UdbhashPureWhite,
                                containerColor = UdbhashSoftSurface,
                                labelColor = UdbhashNavy
                            )
                        )
                    }
                    FilterChip(
                        selected = useCustomSubject,
                        onClick = { useCustomSubject = true },
                        label = {
                            Text(
                                text = tr("অন্যান্য বিষয়", "Custom Subject"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IconTeal,
                            selectedLabelColor = UdbhashPureWhite,
                            containerColor = UdbhashSoftSurface,
                            labelColor = UdbhashNavy
                        )
                    )
                }

                if (useCustomSubject) {
                    OutlinedTextField(
                        value = customSubjectName,
                        onValueChange = { customSubjectName = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        label = {
                            Text(
                                text = tr("বিষয়ের নাম লিখুন", "Enter subject name"),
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
                    text = tr("শ্রেণিসমূহ নির্বাচন করুন (এক বা একাধিক)", "Select Classes (One or Multiple)"),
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
                        val isSelected = selectedClassIds.any {
                            it.equals(cls.classId, ignoreCase = true) ||
                                SchoolAcademicCatalog.canonicalClassId(it) == SchoolAcademicCatalog.canonicalClassId(cls.classId)
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedClassIds = if (isSelected) {
                                    selectedClassIds.filterNot {
                                        it.equals(cls.classId, ignoreCase = true) ||
                                            SchoolAcademicCatalog.canonicalClassId(it) == SchoolAcademicCatalog.canonicalClassId(cls.classId)
                                    }
                                } else {
                                    (selectedClassIds + cls.classId).distinct()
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
                    text = tr("শাখা / বিভাগ (ঐচ্ছিক)", "Section / Group (Optional)"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = UdbhashNavy
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sectionChoices.forEach { (rawValue, label) ->
                        val isSelected = selectedSection == rawValue
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedSection = rawValue },
                            label = {
                                Text(
                                    text = label,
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
                    onSave(
                        teacher,
                        effectiveSubject,
                        selectedClassIds,
                        selectedSection,
                        selectedStatus
                    )
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_subject_teacher_button")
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
                modifier = Modifier.testTag("cancel_subject_teacher_dialog")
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
