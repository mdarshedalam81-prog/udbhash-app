package com.example.ui.homework

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HomeworkFileScope
import com.example.data.LocalPickedFile
import com.example.model.DigitalLearningMaterialRecord
import com.example.model.HomeworkAttachment
import com.example.model.LearningMaterialType
import com.example.model.SubjectRecord
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashMutedText
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.tr
import kotlinx.coroutines.launch

@Composable
fun DigitalLearningMaterialsTab(
    uiState: HomeworkUiState,
    viewModel: HomeworkViewModel,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    val canUpload = uiState.userRole == UserRole.TEACHER ||
        uiState.userRole == UserRole.SCHOOL_ADMIN ||
        uiState.userRole == UserRole.SUPER_ADMIN
    var showUploadDialog by remember { mutableStateOf(false) }

    val otherChaptersLabel = tr("অন্যান্য অধ্যায়", "Other Chapters")
    val groupedByChapter = remember(uiState.visibleLearningMaterials, otherChaptersLabel) {
        uiState.visibleLearningMaterials.groupBy { it.chapterName.ifBlank { otherChaptersLabel } }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("digital_learning_materials_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeworkHeroBanner(
                titleBn = tr("ডিজিটাল পাঠ উপকরণ ও রিসোর্স লাইব্রেরি", "Digital Learning Materials & Library"),
                subtitleBn = tr(
                    "শ্রেণি, বিষয় ও অধ্যায় অনুযায়ী PDF, লেকচার নোট, ডকুমেন্ট, ছবি ও ভিডিও রিসোর্স",
                    "Chapter-wise PDFs, lecture notes, documents, images, and video resources by class & subject"
                ),
                metrics = listOf(
                    tr("মোট উপকরণ", "Total Materials") to uiState.visibleLearningMaterials.size.toString(),
                    tr("অধ্যায় সংখ্যা", "Chapters") to groupedByChapter.size.toString()
                )
            )
        }

        item {
            OutlinedTextField(
                value = uiState.materialSearchQuery,
                onValueChange = viewModel::updateMaterialSearchQuery,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = UdbhashRoyalBlue) },
                placeholder = { Text(tr("অধ্যায়, টপিক বা বই খুঁজুন...", "Search chapter, topic, or title..."), fontFamily = BengaliFontFamily) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dlm_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (canUpload) {
                    val allowedClasses = if (uiState.userRole == UserRole.TEACHER && uiState.authorizedTeacherClasses.isNotEmpty()) {
                        uiState.authorizedTeacherClasses
                    } else {
                        uiState.classes.map { it.className }
                    }
                    val allClassesLabel = tr("সকল শ্রেণি", "All Classes")
                    HomeworkDropdownField(
                        label = tr("শ্রেণি", "Class"),
                        selectedText = if (uiState.selectedClass.isBlank()) allClassesLabel else localizeClass(uiState.selectedClass),
                        options = listOf("" to allClassesLabel) + allowedClasses.distinct().map { it to localizeClass(it) },
                        onSelected = viewModel::selectClass,
                        modifier = Modifier.weight(1f),
                        testTag = "dlm_class_filter"
                    )
                }

                val allowedSubjects = if (uiState.userRole == UserRole.TEACHER && uiState.authorizedTeacherSubjects.isNotEmpty()) {
                    uiState.subjects.filter { it.subjectCode in uiState.authorizedTeacherSubjects }
                } else {
                    uiState.subjects
                }
                val allSubjectsLabel = tr("সকল বিষয়", "All Subjects")
                val selectedSubjName = uiState.subjects.firstOrNull { it.subjectCode == uiState.selectedSubjectCode }?.let { subj ->
                    if (isBn) subj.subjectNameBn.ifBlank { subj.subjectNameEn } else subj.subjectNameEn.ifBlank { subj.subjectNameBn }
                } ?: allSubjectsLabel
                HomeworkDropdownField(
                    label = tr("বিষয়", "Subject"),
                    selectedText = selectedSubjName,
                    options = listOf("" to allSubjectsLabel) + allowedSubjects.distinctBy { it.subjectCode }.map { subj ->
                        val name = if (isBn) subj.subjectNameBn.ifBlank { subj.subjectNameEn } else subj.subjectNameEn.ifBlank { subj.subjectNameBn }
                        subj.subjectCode to name
                    },
                    onSelected = viewModel::selectSubject,
                    modifier = Modifier.weight(1f),
                    testTag = "dlm_subject_filter"
                )
            }
        }

        if (uiState.availableChaptersForMaterials.isNotEmpty()) {
            item {
                val allChaptersLabel = tr("সকল অধ্যায়", "All Chapters")
                HomeworkDropdownField(
                    label = tr("অধ্যায় অনুযায়ী বাছাই করুন", "Filter by Chapter"),
                    selectedText = uiState.selectedChapterFilter.ifBlank { allChaptersLabel },
                    options = listOf("" to allChaptersLabel) + uiState.availableChaptersForMaterials.map { it to it },
                    onSelected = viewModel::selectChapterFilter,
                    testTag = "dlm_chapter_filter"
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val typeOptions = listOf("ALL" to tr("সব ধরন", "All Types")) +
                    LearningMaterialType.entries.map { it.name to it.localizedTitle(isBn) }
                typeOptions.forEach { (key, label) ->
                    FilterChip(
                        selected = uiState.selectedMaterialType == key,
                        onClick = { viewModel.selectMaterialType(key) },
                        label = { Text(label, fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.14f),
                            selectedLabelColor = UdbhashRoyalBlue
                        ),
                        modifier = Modifier.testTag("dlm_type_chip_$key")
                    )
                }
            }
        }

        if (canUpload) {
            item {
                Button(
                    onClick = { showUploadDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("dlm_add_material_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        tr("নতুন ডিজিটাল পাঠ উপকরণ যুক্ত করুন", "Add New Learning Material"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (groupedByChapter.isEmpty()) {
            item {
                HomeworkEmptyStateCard(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = tr("কোনো পাঠ উপকরণ পাওয়া যায়নি", "No Learning Materials Found"),
                    subtitle = tr(
                        "শ্রেণি, বিষয় বা অনুসন্ধানের শব্দ পরিবর্তন করে পুনরায় চেষ্টা করুন।",
                        "Try adjusting your class, subject, or search query."
                    )
                )
            }
        } else {
            groupedByChapter.forEach { (chapterTitle, chapterMaterials) ->
                item(key = "chapter_header_$chapterTitle") {
                    Text(
                        text = chapterTitle,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(chapterMaterials, key = { it.id }) { mat ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dlm_material_card_${mat.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${mat.localizedSubjectName(isBn)} • ${localizeClass(mat.className)}",
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = UdbhashRoyalBlue,
                                    modifier = Modifier.weight(1f)
                                )
                                MaterialTypeBadge(mat.resolvedType)
                            }

                            Text(
                                text = mat.title,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )

                            if (mat.topicName.isNotBlank()) {
                                Text(
                                    text = tr("টপিক: ${mat.topicName}", "Topic: ${mat.topicName}"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashCyan
                                )
                            }

                            if (mat.description.isNotBlank()) {
                                Text(
                                    text = mat.description,
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 13.sp,
                                    color = UdbhashSlateText
                                )
                            }

                            mat.attachments.forEach { att ->
                                HomeworkAttachmentChip(
                                    attachment = att,
                                    onOpenClick = { viewModel.openAttachment(att, materialIdForCount = mat.id) }
                                )
                            }

                            if (mat.externalResourceUrl.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { viewModel.openMaterialExternalLink(mat) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("dlm_open_link_${mat.id}")
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("রিসোর্স / ভিডিও লিংক খুলুন", "Open Resource / Video Link"), fontFamily = BengaliFontFamily, fontSize = 12.sp)
                                }
                            }

                            HorizontalDivider(color = UdbhashCardBorder)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val fallbackSchool = tr("বিদ্যালয়", "School")
                                Text(
                                    text = tr(
                                        "শিক্ষক: ${mat.teacherName.ifBlank { fallbackSchool }} • ডাউনলোড: ${mat.downloadCount} বার",
                                        "Teacher: ${mat.teacherName.ifBlank { fallbackSchool }} • Downloads: ${mat.downloadCount}"
                                    ),
                                    fontFamily = BrandDisplayFontFamily,
                                    fontSize = 11.sp,
                                    color = UdbhashMutedText
                                )
                                if (canUpload && (uiState.userRole != UserRole.TEACHER || mat.teacherUid == uiState.profile.userId)) {
                                    IconButton(
                                        onClick = { viewModel.deleteLearningMaterial(mat.id) },
                                        modifier = Modifier.testTag("dlm_delete_${mat.id}")
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("মুছুন", "Delete"), tint = UdbhashDangerRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        LearningMaterialEditorDialog(
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { showUploadDialog = false }
        )
    }
}

@Composable
private fun LearningMaterialEditorDialog(
    uiState: HomeworkUiState,
    viewModel: HomeworkViewModel,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isBn = isBengali()
    val availableClasses = remember(uiState.classes, uiState.authorizedTeacherClasses, uiState.userRole) {
        if (uiState.userRole == UserRole.TEACHER && uiState.authorizedTeacherClasses.isNotEmpty()) {
            uiState.authorizedTeacherClasses.distinct()
        } else {
            uiState.classes.map { it.className }.distinct().ifEmpty { listOf("শ্রেণি ১০", "শ্রেণি ৯") }
        }
    }
    val availableSubjects = remember(uiState.subjects, uiState.authorizedTeacherSubjects, uiState.userRole) {
        val scoped = if (uiState.userRole == UserRole.TEACHER && uiState.authorizedTeacherSubjects.isNotEmpty()) {
            uiState.subjects.filter { it.subjectCode in uiState.authorizedTeacherSubjects }
        } else {
            uiState.subjects
        }
        scoped.ifEmpty {
            listOf(SubjectRecord(id = "PHY-101", subjectCode = "PHY-101", subjectNameBn = "পদার্থবিজ্ঞান", subjectNameEn = "Physics"))
        }
    }

    var selectedYear by remember { mutableStateOf(uiState.selectedYear.ifBlank { "2026" }) }
    var selectedClass by remember { mutableStateOf(availableClasses.firstOrNull().orEmpty()) }
    var selectedSubject by remember { mutableStateOf(availableSubjects.first()) }
    var chapterName by remember { mutableStateOf("") }
    var topicName by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(LearningMaterialType.PDF) }
    var externalUrl by remember { mutableStateOf("") }
    var isPublished by remember { mutableStateOf(true) }
    var pendingFiles by remember { mutableStateOf<List<LocalPickedFile>>(emptyList()) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = viewModel.inspectPickedUri(uri, HomeworkFileScope.LEARNING_MATERIAL)
                res.onSuccess { picked ->
                    pendingFiles = (pendingFiles + picked).distinctBy { it.uriString }
                }
            }
        }
    }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = viewModel.inspectPickedUri(uri, HomeworkFileScope.LEARNING_MATERIAL)
                res.onSuccess { picked ->
                    pendingFiles = (pendingFiles + picked).distinctBy { it.uriString }
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr("নতুন ডিজিটাল পাঠ উপকরণ", "New Learning Material"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val selectedSubjLabel = if (isBn) {
                    selectedSubject.subjectNameBn.ifBlank { selectedSubject.subjectNameEn }
                } else {
                    selectedSubject.subjectNameEn.ifBlank { selectedSubject.subjectNameBn }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeworkDropdownField(
                        label = tr("শ্রেণি", "Class"),
                        selectedText = localizeClass(selectedClass),
                        options = availableClasses.map { it to localizeClass(it) },
                        onSelected = { selectedClass = it },
                        modifier = Modifier.weight(1f)
                    )
                    HomeworkDropdownField(
                        label = tr("বিষয়", "Subject"),
                        selectedText = selectedSubjLabel,
                        options = availableSubjects.map { subj ->
                            val label = if (isBn) subj.subjectNameBn.ifBlank { subj.subjectNameEn } else subj.subjectNameEn.ifBlank { subj.subjectNameBn }
                            subj.subjectCode to label
                        },
                        onSelected = { code ->
                            availableSubjects.firstOrNull { it.subjectCode == code }?.let { selectedSubject = it }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                HomeworkDropdownField(
                    label = tr("উপকরণের ধরন", "Material Type"),
                    selectedText = selectedType.localizedTitle(isBn),
                    options = LearningMaterialType.entries.map { it.name to it.localizedTitle(isBn) },
                    onSelected = { selectedType = LearningMaterialType.fromRaw(it) },
                    testTag = "dlm_form_type"
                )

                OutlinedTextField(
                    value = chapterName,
                    onValueChange = { chapterName = it },
                    label = { Text(tr("অধ্যায়ের নাম", "Chapter Name"), fontFamily = BengaliFontFamily) },
                    modifier = Modifier.fillMaxWidth().testTag("dlm_form_chapter")
                )
                OutlinedTextField(
                    value = topicName,
                    onValueChange = { topicName = it },
                    label = { Text(tr("টপিক", "Topic"), fontFamily = BengaliFontFamily) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("উপকরণের শিরোনাম", "Material Title"), fontFamily = BengaliFontFamily) },
                    modifier = Modifier.fillMaxWidth().testTag("dlm_form_title")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(tr("বিবরণ", "Description"), fontFamily = BengaliFontFamily) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = externalUrl,
                    onValueChange = { externalUrl = it },
                    label = { Text(tr("বহিঃস্থ https:// লিংক (ঐচ্ছিক)", "External https:// Link (Optional)"), fontFamily = BengaliFontFamily) },
                    placeholder = { Text("https://...", fontFamily = BrandDisplayFontFamily) },
                    modifier = Modifier.fillMaxWidth().testTag("dlm_form_url")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            docPicker.launch(
                                arrayOf(
                                    "application/pdf",
                                    "application/msword",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "text/plain",
                                    "video/mp4",
                                    "video/webm",
                                    "image/*"
                                )
                            )
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("ফাইল / ভিডিও", "File / Video"), fontFamily = BengaliFontFamily, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("ছবি / ভিডিও", "Photo / Video"), fontFamily = BengaliFontFamily, fontSize = 11.sp)
                    }
                }

                pendingFiles.forEach { picked ->
                    LocalPickedFileChip(
                        picked = picked,
                        onRemoveClick = { pendingFiles = pendingFiles - picked }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        tr("শিক্ষার্থীদের জন্য প্রকাশ করুন", "Publish for students"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSuccessGreen
                    )
                    Switch(
                        checked = isPublished,
                        onCheckedChange = { isPublished = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = UdbhashWhiteText, checkedTrackColor = UdbhashRoyalBlue)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !uiState.isSubmitting,
                onClick = {
                    viewModel.saveLearningMaterial(
                        existingId = "",
                        academicYear = selectedYear,
                        className = selectedClass,
                        sectionName = "",
                        subject = selectedSubject,
                        chapterName = chapterName,
                        topicName = topicName,
                        title = title,
                        description = description,
                        materialType = selectedType,
                        externalResourceUrl = externalUrl,
                        isPublished = isPublished,
                        existingAttachments = emptyList(),
                        pendingFiles = pendingFiles,
                        onSuccess = onDismiss
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashWhiteText
                ),
                modifier = Modifier.testTag("dlm_save_material_button")
            ) {
                Text(tr("সংরক্ষণ করুন", "Save"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily)
            }
        }
    )
}
