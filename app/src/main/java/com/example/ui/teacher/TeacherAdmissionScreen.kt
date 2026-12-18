package com.example.ui.teacher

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProfilePhotoStorageHelper
import com.example.model.SchoolAcademicCatalog
import com.example.ui.components.MemberPhotoPickerFormCard
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerBorder
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashDropdownField
import com.example.ui.theme.UdbhashDropdownOption
import com.example.ui.theme.UdbhashFormField
import com.example.ui.theme.UdbhashFormSectionCard
import com.example.ui.theme.UdbhashInputBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSubScreenTopBar
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashTeal
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic
import kotlinx.coroutines.launch

@Composable
fun TeacherAdmissionScreen(
    viewModel: TeacherManagementViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isBn = isBengali()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val defaultDesignation = if (isBn) "সহকারী শিক্ষক" else "Assistant Teacher"
    val defaultSubject = if (isBn) "পদার্থবিজ্ঞান" else "Physics"
    val defaultClasses = if (isBn) "শ্রেণি ৯ ও ১০" else "Class 9 & 10"

    var photoSource by remember { mutableStateOf<String?>(null) }
    var fullName by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf(defaultDesignation) }
    var qualifications by remember { mutableStateOf("M.Sc, B.Ed") }
    var subjectSpecialization by remember { mutableStateOf(defaultSubject) }
    var mobileNumber by remember { mutableStateOf("") }
    var joiningDate by remember { mutableStateOf("07-12-2026") }
    var assignedClasses by remember { mutableStateOf(defaultClasses) }
    var salaryStr by remember { mutableStateOf("42000") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val designationOptions = remember(isBn) {
        listOf(
            UdbhashDropdownOption("সহকারী শিক্ষক", if (isBn) "সহকারী শিক্ষক" else "Assistant Teacher"),
            UdbhashDropdownOption("সিনিয়র শিক্ষক", if (isBn) "সিনিয়র শিক্ষক" else "Senior Teacher"),
            UdbhashDropdownOption("প্রভাষক", if (isBn) "প্রভাষক" else "Lecturer"),
            UdbhashDropdownOption("সহকারী প্রধান শিক্ষক", if (isBn) "সহকারী প্রধান শিক্ষক" else "Assistant Head Teacher"),
            UdbhashDropdownOption("প্রধান শিক্ষক", if (isBn) "প্রধান শিক্ষক" else "Head Teacher")
        )
    }

    val subjectOptions = remember(isBn) {
        buildList {
            add(UdbhashDropdownOption("গণিত ও বিজ্ঞান", if (isBn) "গণিত ও বিজ্ঞান" else "Mathematics & Science"))
            SchoolAcademicCatalog.defaultSubjects.forEach { subj ->
                add(UdbhashDropdownOption(subj.nameBn, if (isBn) subj.nameBn else subj.nameEn))
            }
        }
    }

    val fullNameError = if (attemptedSubmit && fullName.isBlank()) {
        tr("শিক্ষকের পূর্ণ নাম আবশ্যক", "Teacher full name is required")
    } else null

    val mobileError = if (attemptedSubmit && mobileNumber.isBlank()) {
        tr("মোবাইল নম্বর আবশ্যক", "Mobile number is required")
    } else null

    val salaryError = if (attemptedSubmit && salaryStr.isNotBlank() && salaryStr.toDoubleOrNull() == null) {
        tr("সঠিক সংখ্যায় বেতন লিখুন", "Enter a valid numeric salary")
    } else null

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("teacher_admission_screen"),
        containerColor = UdbhashCanvas,
        topBar = {
            UdbhashSubScreenTopBar(
                title = tr("নতুন শিক্ষক নিয়োগ ফরম", "New Teacher Recruitment Form"),
                subtitle = tr(
                    "শিক্ষকের ব্যক্তিগত, যোগ্যতা ও পদায়ন তথ্য পূরণ করুন",
                    "Complete teacher personal, qualification & assignment details"
                ),
                onBack = onBack
            )
        }
    ) { padding ->
        val scrollState = rememberScrollState()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (errorMsg != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = UdbhashDangerBg,
                        border = BorderStroke(1.dp, UdbhashDangerBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = UdbhashDangerRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = errorMsg!!,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                color = UdbhashDangerRed
                            )
                        }
                    }
                }

                MemberPhotoPickerFormCard(
                    photoSource = photoSource,
                    fallbackIcon = Icons.Rounded.Badge,
                    labelBn = "শিক্ষকের ছবি (ফোন গ্যালারি)",
                    labelEn = "Teacher Photo (Phone Gallery)",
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
                    tagPrefix = "teacher_admission_photo"
                )

                UdbhashFormSectionCard(
                    title = tr("ব্যক্তিগত ও যোগাযোগের তথ্য", "Personal & Contact Information"),
                    icon = Icons.Rounded.Person,
                    accentColor = UdbhashRoyalBlue
                ) {
                    UdbhashFormField(
                        label = tr("শিক্ষকের পূর্ণ নাম", "Teacher Full Name"),
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            errorMsg = null
                        },
                        placeholder = tr("যেমন: ড. রফিকুল ইসলাম", "e.g., Dr. Rafiqul Islam"),
                        required = true,
                        leadingIcon = Icons.Rounded.Badge,
                        errorText = fullNameError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )

                    UdbhashFormField(
                        label = tr("মোবাইল নম্বর", "Mobile Number"),
                        value = mobileNumber,
                        onValueChange = {
                            mobileNumber = it
                            errorMsg = null
                        },
                        placeholder = "017XXXXXXXX",
                        required = true,
                        leadingIcon = Icons.Rounded.Phone,
                        errorText = mobileError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        )
                    )

                    UdbhashFormField(
                        label = tr("যোগদানের তারিখ", "Joining Date"),
                        value = joiningDate,
                        onValueChange = { joiningDate = it },
                        placeholder = "DD-MM-YYYY",
                        leadingIcon = Icons.Rounded.CalendarMonth,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )
                }

                UdbhashFormSectionCard(
                    title = tr("পদবী ও অ্যাকাডেমিক যোগ্যতা", "Designation & Academic Profile"),
                    icon = Icons.Rounded.School,
                    accentColor = UdbhashTeal
                ) {
                    val currentDesignationLabel = designationOptions.firstOrNull {
                        it.value == designation || it.label == designation
                    }?.label ?: designation

                    UdbhashDropdownField(
                        label = tr("পদবী", "Designation"),
                        selectedLabel = currentDesignationLabel,
                        options = designationOptions,
                        onOptionSelected = { designation = it },
                        required = true,
                        leadingIcon = Icons.Rounded.Badge
                    )

                    UdbhashFormField(
                        label = tr("শিক্ষাগত যোগ্যতা", "Academic Qualifications"),
                        value = qualifications,
                        onValueChange = { qualifications = it },
                        placeholder = tr("যেমন: M.Sc, B.Ed", "e.g., M.Sc, B.Ed"),
                        leadingIcon = Icons.Rounded.WorkspacePremium,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )

                    val currentSubjectLabel = subjectOptions.firstOrNull {
                        it.value == subjectSpecialization || it.label == subjectSpecialization
                    }?.label ?: subjectSpecialization

                    UdbhashDropdownField(
                        label = tr("বিষয় বিশেষত্ব", "Subject Specialization"),
                        selectedLabel = currentSubjectLabel,
                        options = subjectOptions,
                        onOptionSelected = { subjectSpecialization = it },
                        required = true,
                        leadingIcon = Icons.Rounded.MenuBook
                    )
                }

                UdbhashFormSectionCard(
                    title = tr("শ্রেণি পদায়ন ও বেতন বিবরণী", "Class Assignment & Compensation"),
                    icon = Icons.Rounded.Payments,
                    accentColor = UdbhashSuccessGreen
                ) {
                    UdbhashFormField(
                        label = tr("নির্ধারিত শ্রেণি ও শাখা", "Assigned Classes & Sections"),
                        value = assignedClasses,
                        onValueChange = { assignedClasses = it },
                        placeholder = tr("যেমন: শ্রেণি ৯ ও ১০", "e.g., Class 9 & 10"),
                        leadingIcon = Icons.Rounded.Class,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )

                    UdbhashFormField(
                        label = tr("মাসিক বেতন (টাকা)", "Monthly Salary (BDT)"),
                        value = salaryStr,
                        onValueChange = {
                            salaryStr = it
                            errorMsg = null
                        },
                        placeholder = "42000",
                        leadingIcon = Icons.Rounded.AttachMoney,
                        errorText = salaryError,
                        helperText = tr(
                            "সংখ্যা না দিলে ডিফল্ট ৪০,০০০ টাকা সংরক্ষিত হবে",
                            "Defaults to 40,000 BDT if left blank"
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoSource = null
                            fullName = ""
                            designation = defaultDesignation
                            qualifications = "M.Sc, B.Ed"
                            subjectSpecialization = defaultSubject
                            mobileNumber = ""
                            joiningDate = "07-12-2026"
                            assignedClasses = defaultClasses
                            salaryStr = "42000"
                            errorMsg = null
                            attemptedSubmit = false
                        },
                        modifier = Modifier
                            .weight(0.38f)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, UdbhashInputBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = UdbhashPureWhite,
                            contentColor = UdbhashNavy
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr("রিসেট", "Reset"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                    }

                    Button(
                        onClick = {
                            attemptedSubmit = true
                            if (fullName.isBlank() || mobileNumber.isBlank()) {
                                errorMsg = trStatic(
                                    "দয়া করে শিক্ষকের নাম ও মোবাইল নম্বর পূরণ করুন।",
                                    "Please enter the teacher's name and mobile number."
                                )
                                return@Button
                            }
                            if (salaryStr.isNotBlank() && salaryStr.toDoubleOrNull() == null) {
                                errorMsg = trStatic(
                                    "অনুগ্রহ করে সঠিক সংখ্যায় মাসিক বেতন লিখুন।",
                                    "Please enter a valid numeric monthly salary."
                                )
                                return@Button
                            }
                            val salary = salaryStr.toDoubleOrNull() ?: 40000.0
                            viewModel.addTeacher(
                                fullName = fullName.trim(),
                                designation = designation,
                                qualifications = qualifications.trim(),
                                subjectSpecialization = subjectSpecialization,
                                mobileNumber = mobileNumber.trim(),
                                joiningDate = joiningDate.trim(),
                                assignedClasses = assignedClasses.trim(),
                                salaryAmount = salary,
                                photoUrl = photoSource,
                                onSuccess = onBack
                            )
                        },
                        modifier = Modifier
                            .weight(0.62f)
                            .height(52.dp)
                            .testTag("submit_teacher_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Icon(Icons.Rounded.HowToReg, contentDescription = null, tint = UdbhashOnPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr("নিয়োগ নিশ্চিত করুন", "Confirm Recruitment"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashOnPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun TeacherField(label: String, value: String, placeholder: String = "", onValueChange: (String) -> Unit) {
    UdbhashFormField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder
    )
}
