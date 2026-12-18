package com.example.ui.staff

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
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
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
import com.example.model.StaffCategory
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
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic
import kotlinx.coroutines.launch

@Composable
fun StaffAdmissionScreen(
    viewModel: StaffManagementViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isBn = isBengali()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val defaultDesignation = if (isBn) "অফিস সহকারী" else "Office Assistant"
    val defaultDepartment = if (isBn) "প্রশাসন শাখা" else "Administration Dept."
    val defaultDuty = if (isBn) "দাপ্তরিক নথি ও চিঠি ব্যবস্থাপনা" else "Official Documents & Correspondence"

    var photoSource by remember { mutableStateOf<String?>(null) }
    var fullName by remember { mutableStateOf("") }
    var staffCategory by remember { mutableStateOf(StaffCategory.OFFICE_ASSISTANT.name) }
    var designation by remember { mutableStateOf(defaultDesignation) }
    var department by remember { mutableStateOf(defaultDepartment) }
    var mobileNumber by remember { mutableStateOf("") }
    var joiningDate by remember { mutableStateOf("07-12-2026") }
    var assignedDuty by remember { mutableStateOf(defaultDuty) }
    var salaryStr by remember { mutableStateOf("25000") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val categoryOptions = remember(isBn) {
        StaffCategory.entries.map { cat ->
            UdbhashDropdownOption(cat.name, if (isBn) cat.titleBn else cat.titleEn)
        }
    }

    val fullNameError = if (attemptedSubmit && fullName.isBlank()) {
        tr("স্টাফ সদস্যের পূর্ণ নাম আবশ্যক", "Staff member's full name is required")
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
            .testTag("staff_admission_screen"),
        containerColor = UdbhashCanvas,
        topBar = {
            UdbhashSubScreenTopBar(
                title = tr("নতুন স্টাফ সদস্য নিয়োগ ফরম", "New Staff Recruitment Form"),
                subtitle = tr(
                    "স্টাফ সদস্যের পদবী, বিভাগ, দায়িত্ব ও বেতন তথ্য পূরণ করুন",
                    "Fill in the staff member's category, department, duties, and salary"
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
                    fallbackIcon = Icons.Rounded.Group,
                    labelBn = "স্টাফের ছবি (ফোন গ্যালারি)",
                    labelEn = "Staff Photo (Phone Gallery)",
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
                    tagPrefix = "staff_admission_photo"
                )

                UdbhashFormSectionCard(
                    title = tr("স্টাফ পরিচিতি ও পদবী", "Staff Identity & Role"),
                    icon = Icons.Rounded.Person,
                    accentColor = UdbhashRoyalBlue
                ) {
                    UdbhashFormField(
                        label = tr("স্টাফ সদস্যের পূর্ণ নাম", "Staff Full Name"),
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            errorMsg = null
                        },
                        placeholder = tr("যেমন: মোস্তফা জামান", "e.g., Mostafa Zaman"),
                        required = true,
                        leadingIcon = Icons.Rounded.Badge,
                        errorText = fullNameError,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    val selectedCategoryLabel = categoryOptions.firstOrNull {
                        it.value == staffCategory
                    }?.label ?: staffCategory

                    UdbhashDropdownField(
                        label = tr("স্টাফ ক্যাটাগরি", "Staff Category"),
                        selectedLabel = selectedCategoryLabel,
                        options = categoryOptions,
                        onOptionSelected = { chosen ->
                            staffCategory = chosen
                            val catEnum = StaffCategory.fromRaw(chosen)
                            designation = if (isBn) catEnum.titleBn else catEnum.titleEn
                        },
                        required = true,
                        leadingIcon = Icons.Rounded.Category
                    )

                    UdbhashFormField(
                        label = tr("পদবী", "Designation"),
                        value = designation,
                        onValueChange = { designation = it },
                        placeholder = tr("যেমন: অফিস সহকারী", "e.g., Office Assistant"),
                        leadingIcon = Icons.Rounded.Badge,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    UdbhashFormField(
                        label = tr("বিভাগ", "Department"),
                        value = department,
                        onValueChange = { department = it },
                        placeholder = tr("যেমন: প্রশাসন শাখা", "e.g., Administration Dept."),
                        leadingIcon = Icons.Rounded.Apartment,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                }

                UdbhashFormSectionCard(
                    title = tr("যোগাযোগ, দায়িত্ব ও বেতন", "Contact, Duty & Salary"),
                    icon = Icons.Rounded.Payments,
                    accentColor = UdbhashSuccessGreen
                ) {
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
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    UdbhashFormField(
                        label = tr("নির্ধারিত দায়িত্ব", "Assigned Duty"),
                        value = assignedDuty,
                        onValueChange = { assignedDuty = it },
                        leadingIcon = Icons.Rounded.Assignment,
                        singleLine = false,
                        minLines = 2,
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    UdbhashFormField(
                        label = tr("মাসিক বেতন (টাকা)", "Monthly Salary (BDT)"),
                        value = salaryStr,
                        onValueChange = {
                            salaryStr = it
                            errorMsg = null
                        },
                        placeholder = "25000",
                        leadingIcon = Icons.Rounded.AttachMoney,
                        errorText = salaryError,
                        helperText = tr(
                            "সংখ্যা না দিলে ডিফল্ট ২৫,০০০ টাকা সংরক্ষিত হবে",
                            "Defaults to 25,000 BDT if left blank"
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
                            staffCategory = StaffCategory.OFFICE_ASSISTANT.name
                            designation = defaultDesignation
                            department = defaultDepartment
                            mobileNumber = ""
                            joiningDate = "07-12-2026"
                            assignedDuty = defaultDuty
                            salaryStr = "25000"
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
                            if (fullName.isBlank() || mobileNumber.isBlank()) {
                                errorMsg = trStatic(
                                    "দয়া করে স্টাফের নাম ও মোবাইল নম্বর পূরণ করুন।",
                                    "Please enter the staff member's name and mobile number."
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
                            val salary = salaryStr.toDoubleOrNull() ?: 25000.0
                            viewModel.addStaff(
                                fullName = fullName.trim(),
                                staffCategory = staffCategory,
                                designation = designation.trim(),
                                department = department.trim(),
                                mobileNumber = mobileNumber.trim(),
                                joiningDate = joiningDate.trim(),
                                assignedDuty = assignedDuty.trim(),
                                salaryAmount = salary,
                                photoUrl = photoSource,
                                onSuccess = onBack
                            )
                        },
                        modifier = Modifier
                            .weight(0.65f)
                            .height(52.dp)
                            .testTag("submit_staff_button"),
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
                            text = tr("স্টাফ নিয়োগ নিশ্চিত করুন", "Confirm Staff Recruitment"),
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
fun StaffField(label: String, value: String, placeholder: String = "", onValueChange: (String) -> Unit) {
    UdbhashFormField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder
    )
}
