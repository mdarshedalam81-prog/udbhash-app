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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Wc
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun StudentAdmissionScreen(
    viewModel: StudentManagementViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isBn = isBengali()
    var admissionNumber by remember { mutableStateOf("ADM-${(8000..9999).random()}") }
    var fullName by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("10-01-2011") }
    var gender by remember { mutableStateOf("ছাত্রী") }
    var bloodGroup by remember { mutableStateOf("A+") }
    var address by remember { mutableStateOf(if (isBn) "ঢাকা, বাংলাদেশ" else "Dhaka, Bangladesh") }
    var admissionDate by remember { mutableStateOf("07-12-2026") }
    var academicYear by remember { mutableStateOf("2026") }
    var className by remember { mutableStateOf("শ্রেণি ১০") }
    var section by remember { mutableStateOf("শাখা ক") }
    var rollNumberStr by remember { mutableStateOf("12") }
    var guardianName by remember { mutableStateOf("") }
    var guardianMobile by remember { mutableStateOf("") }
    var previousSchool by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val genderOptions = remember(isBn) {
        listOf(
            UdbhashDropdownOption("ছাত্র", if (isBn) "ছাত্র" else "Male Student"),
            UdbhashDropdownOption("ছাত্রী", if (isBn) "ছাত্রী" else "Female Student"),
            UdbhashDropdownOption("অন্যান্য", if (isBn) "অন্যান্য" else "Other")
        )
    }

    val bloodGroupOptions = remember(isBn) {
        listOf(
            UdbhashDropdownOption("A+", "A+"),
            UdbhashDropdownOption("A-", "A-"),
            UdbhashDropdownOption("B+", "B+"),
            UdbhashDropdownOption("B-", "B-"),
            UdbhashDropdownOption("O+", "O+"),
            UdbhashDropdownOption("O-", "O-"),
            UdbhashDropdownOption("AB+", "AB+"),
            UdbhashDropdownOption("AB-", "AB-"),
            UdbhashDropdownOption("", if (isBn) "প্রযোজ্য নয়" else "N/A")
        )
    }

    val classOptions = remember(isBn) {
        listOf(
            UdbhashDropdownOption("শ্রেণি ৬", if (isBn) "ষষ্ঠ শ্রেণি" else "Class 6"),
            UdbhashDropdownOption("শ্রেণি ৭", if (isBn) "সপ্তম শ্রেণি" else "Class 7"),
            UdbhashDropdownOption("শ্রেণি ৮", if (isBn) "অষ্টম শ্রেণি" else "Class 8"),
            UdbhashDropdownOption("শ্রেণি ৯", if (isBn) "নবম শ্রেণি" else "Class 9"),
            UdbhashDropdownOption("শ্রেণি ১০", if (isBn) "দশম শ্রেণি" else "Class 10")
        )
    }

    val sectionOptions = remember(isBn) {
        listOf(
            UdbhashDropdownOption("শাখা ক", if (isBn) "শাখা ক" else "Section A"),
            UdbhashDropdownOption("শাখা খ", if (isBn) "শাখা খ" else "Section B"),
            UdbhashDropdownOption("শাখা গ", if (isBn) "শাখা গ" else "Section C"),
            UdbhashDropdownOption("বিজ্ঞান", if (isBn) "বিজ্ঞান" else "Science"),
            UdbhashDropdownOption("মানবিক", if (isBn) "মানবিক" else "Humanities"),
            UdbhashDropdownOption("ব্যবসায় শিক্ষা", if (isBn) "ব্যবসায় শিক্ষা" else "Business Studies")
        )
    }

    val fullNameError = if (attemptedSubmit && fullName.isBlank()) {
        tr("শিক্ষার্থীর পূর্ণ নাম আবশ্যক", "Student full name is required")
    } else null
    val guardianNameError = if (attemptedSubmit && guardianName.isBlank()) {
        tr("অভিভাবকের নাম আবশ্যক", "Guardian name is required")
    } else null
    val guardianMobileError = if (attemptedSubmit && guardianMobile.isBlank()) {
        tr("অভিভাবকের মোবাইল নম্বর আবশ্যক", "Guardian mobile number is required")
    } else null

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_admission_screen"),
        containerColor = UdbhashCanvas,
        topBar = {
            UdbhashSubScreenTopBar(
                title = tr("নতুন শিক্ষার্থী ভর্তি ফরম", "New Student Admission Form"),
                subtitle = tr(
                    "শিক্ষার্থীর ব্যক্তিগত, অ্যাকাডেমিক ও অভিভাবকের তথ্য পূরণ করুন",
                    "Fill in student personal, academic, and guardian details"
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

                UdbhashFormSectionCard(
                    title = tr("ব্যক্তিগত তথ্য", "Personal Information"),
                    icon = Icons.Rounded.Person,
                    accentColor = UdbhashRoyalBlue
                ) {
                    UdbhashFormField(
                        label = tr("ভর্তি নম্বর", "Admission Number"),
                        value = admissionNumber,
                        onValueChange = { admissionNumber = it },
                        required = true,
                        leadingIcon = Icons.Rounded.ConfirmationNumber,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    UdbhashFormField(
                        label = tr("শিক্ষার্থীর পূর্ণ নাম", "Student Full Name"),
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            errorMsg = null
                        },
                        placeholder = tr("যেমন: তানভীর আহমেদ", "e.g., Tanvir Ahmed"),
                        required = true,
                        leadingIcon = Icons.Rounded.Badge,
                        errorText = fullNameError,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    UdbhashFormField(
                        label = tr("জন্ম তারিখ", "Date of Birth"),
                        value = dateOfBirth,
                        onValueChange = { dateOfBirth = it },
                        placeholder = "DD-MM-YYYY",
                        leadingIcon = Icons.Rounded.CalendarMonth,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    val selectedGenderLabel = genderOptions.firstOrNull { it.value == gender }?.label ?: gender
                    UdbhashDropdownField(
                        label = tr("লিঙ্গ", "Gender"),
                        selectedLabel = selectedGenderLabel,
                        options = genderOptions,
                        onOptionSelected = { gender = it },
                        required = true,
                        leadingIcon = Icons.Rounded.Wc
                    )

                    val selectedBloodLabel = bloodGroupOptions.firstOrNull { it.value == bloodGroup }?.label ?: bloodGroup
                    UdbhashDropdownField(
                        label = tr("রক্তের গ্রুপ", "Blood Group"),
                        selectedLabel = selectedBloodLabel,
                        options = bloodGroupOptions,
                        onOptionSelected = { bloodGroup = it },
                        leadingIcon = Icons.Rounded.Bloodtype
                    )

                    UdbhashFormField(
                        label = tr("বর্তমান ও স্থায়ী ঠিকানা", "Present & Permanent Address"),
                        value = address,
                        onValueChange = { address = it },
                        leadingIcon = Icons.Rounded.Home,
                        singleLine = false,
                        minLines = 2,
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                }

                UdbhashFormSectionCard(
                    title = tr("অ্যাকাডেমিক তথ্য", "Academic Enrollment"),
                    icon = Icons.Rounded.School,
                    accentColor = UdbhashTeal
                ) {
                    UdbhashFormField(
                        label = tr("ভর্তির তারিখ", "Admission Date"),
                        value = admissionDate,
                        onValueChange = { admissionDate = it },
                        placeholder = "DD-MM-YYYY",
                        leadingIcon = Icons.Rounded.CalendarMonth,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    UdbhashFormField(
                        label = tr("শিক্ষাবর্ষ", "Academic Year"),
                        value = academicYear,
                        onValueChange = { academicYear = it },
                        placeholder = "2026",
                        leadingIcon = Icons.Rounded.CalendarMonth,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        )
                    )

                    val selectedClassLabel = classOptions.firstOrNull { it.value == className }?.label ?: className
                    UdbhashDropdownField(
                        label = tr("শ্রেণি", "Class"),
                        selectedLabel = selectedClassLabel,
                        options = classOptions,
                        onOptionSelected = { className = it },
                        required = true,
                        leadingIcon = Icons.Rounded.Class
                    )

                    val selectedSectionLabel = sectionOptions.firstOrNull { it.value == section }?.label ?: section
                    UdbhashDropdownField(
                        label = tr("শাখা", "Section"),
                        selectedLabel = selectedSectionLabel,
                        options = sectionOptions,
                        onOptionSelected = { section = it },
                        required = true,
                        leadingIcon = Icons.Rounded.Class
                    )

                    UdbhashFormField(
                        label = tr("রোল নম্বর", "Roll Number"),
                        value = rollNumberStr,
                        onValueChange = { rollNumberStr = it },
                        placeholder = "12",
                        leadingIcon = Icons.Rounded.ConfirmationNumber,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        )
                    )

                    UdbhashFormField(
                        label = tr("পূর্ববর্তী বিদ্যালয়ের নাম (ঐচ্ছিক)", "Previous School Name (Optional)"),
                        value = previousSchool,
                        onValueChange = { previousSchool = it },
                        placeholder = tr("যদি থাকে", "If applicable"),
                        leadingIcon = Icons.Rounded.School,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                }

                UdbhashFormSectionCard(
                    title = tr("অভিভাবকের তথ্য", "Guardian Contact Information"),
                    icon = Icons.Rounded.FamilyRestroom,
                    accentColor = UdbhashSuccessGreen
                ) {
                    UdbhashFormField(
                        label = tr("অভিভাবকের নাম", "Guardian Name"),
                        value = guardianName,
                        onValueChange = {
                            guardianName = it
                            errorMsg = null
                        },
                        placeholder = tr("যেমন: জনাব কামাল হোসেন", "e.g., Mr. Kamal Hossain"),
                        required = true,
                        leadingIcon = Icons.Rounded.Person,
                        errorText = guardianNameError,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    UdbhashFormField(
                        label = tr("অভিভাবকের মোবাইল নম্বর", "Guardian Mobile Number"),
                        value = guardianMobile,
                        onValueChange = {
                            guardianMobile = it
                            errorMsg = null
                        },
                        placeholder = "017XXXXXXXX",
                        required = true,
                        leadingIcon = Icons.Rounded.Phone,
                        errorText = guardianMobileError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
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
                            fullName = ""
                            dateOfBirth = "10-01-2011"
                            gender = "ছাত্রী"
                            bloodGroup = "A+"
                            address = if (isBn) "ঢাকা, বাংলাদেশ" else "Dhaka, Bangladesh"
                            admissionDate = "07-12-2026"
                            academicYear = "2026"
                            className = "শ্রেণি ১০"
                            section = "শাখা ক"
                            rollNumberStr = "12"
                            guardianName = ""
                            guardianMobile = ""
                            previousSchool = ""
                            errorMsg = null
                            attemptedSubmit = false
                        },
                        modifier = Modifier
                            .weight(0.35f)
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
                            if (fullName.isBlank() || guardianName.isBlank() || guardianMobile.isBlank()) {
                                errorMsg = trStatic(
                                    "দয়া করে শিক্ষার্থীর নাম, অভিভাবকের নাম ও মোবাইল নম্বর পূরণ করুন।",
                                    "Please enter the student's name, guardian's name, and mobile number."
                                )
                                return@Button
                            }
                            val rollNum = rollNumberStr.toIntOrNull() ?: 1
                            viewModel.addStudent(
                                admissionNumber = admissionNumber.trim(),
                                fullName = fullName.trim(),
                                dateOfBirth = dateOfBirth.trim(),
                                gender = gender,
                                bloodGroup = bloodGroup.ifBlank { null },
                                address = address.trim(),
                                admissionDate = admissionDate.trim(),
                                academicYear = academicYear.trim(),
                                className = className,
                                section = section,
                                rollNumber = rollNum,
                                guardianName = guardianName.trim(),
                                guardianMobile = guardianMobile.trim(),
                                previousSchool = previousSchool.trim().ifBlank { null },
                                onSuccess = onBack
                            )
                        },
                        modifier = Modifier
                            .weight(0.65f)
                            .height(52.dp)
                            .testTag("submit_admission_button"),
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
                            text = tr("ভর্তি নিশ্চিত করুন", "Confirm Admission"),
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
fun AdmissionTextField(
    label: String,
    value: String,
    placeholder: String = "",
    onValueChange: (String) -> Unit
) {
    UdbhashFormField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder
    )
}
