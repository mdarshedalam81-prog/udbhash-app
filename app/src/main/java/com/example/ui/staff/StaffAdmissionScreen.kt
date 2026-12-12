package com.example.ui.staff

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic

@Composable
fun StaffAdmissionScreen(
    viewModel: StaffManagementViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    var fullName by remember { mutableStateOf("") }
    var staffCategory by remember { mutableStateOf("OFFICE_ASSISTANT") }
    var designation by remember { mutableStateOf(if (isBn) "অফিস সহকারী" else "Office Assistant") }
    var department by remember { mutableStateOf(if (isBn) "প্রশাসন শাখা" else "Administration Dept.") }
    var mobileNumber by remember { mutableStateOf("") }
    var joiningDate by remember { mutableStateOf("07-12-2026") }
    var assignedDuty by remember {
        mutableStateOf(
            if (isBn) "দাপ্তরিক নথি ও চিঠি ব্যবস্থাপনা" else "Official Documents & Correspondence"
        )
    }
    var salaryStr by remember { mutableStateOf("25000") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("staff_admission_screen"),
        containerColor = UdbhashCanvas,
        topBar = {
            Surface(color = UdbhashPureWhite, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = tr("ফিরে যান", "Back"),
                            tint = UdbhashNavy
                        )
                    }
                    Text(
                        text = tr("নতুন স্টাফ সদস্য নিয়োগ ফরম", "New Staff Recruitment Form"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = UdbhashNavy
                    )
                }
            }
        }
    ) { padding ->
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = tr(
                    "স্টাফ সদস্যের পদবী, বিভাগ ও দায়িত্ব পূরণ করুন",
                    "Fill in the staff member's designation, department, and duties"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )

            if (errorMsg != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Red.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, Color.Red)
                ) {
                    Text(
                        text = errorMsg!!,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = Color.Red,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            StaffField(
                tr("স্টাফ সদস্যের পূর্ণ নাম", "Staff Full Name"),
                fullName,
                tr("যেমন: মোস্তফা জামান", "e.g., Mostafa Zaman")
            ) { fullName = it }
            StaffField(
                tr(
                    "স্টাফ ক্যাটাগরি (যেমন: OFFICE_ASSISTANT, ACCOUNTANT, LIBRARIAN)",
                    "Staff Category (e.g., OFFICE_ASSISTANT, ACCOUNTANT, LIBRARIAN)"
                ),
                staffCategory
            ) { staffCategory = it }
            StaffField(tr("পদবী", "Designation"), designation) { designation = it }
            StaffField(tr("বিভাগ", "Department"), department) { department = it }
            StaffField(tr("মোবাইল নম্বর", "Mobile Number"), mobileNumber) { mobileNumber = it }
            StaffField(tr("যোগদানের তারিখ", "Joining Date"), joiningDate) { joiningDate = it }
            StaffField(tr("নির্ধারিত দায়িত্ব", "Assigned Duty"), assignedDuty) { assignedDuty = it }
            StaffField(tr("মাসিক বেতন (টাকা)", "Monthly Salary (BDT)"), salaryStr) { salaryStr = it }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (fullName.isBlank() || mobileNumber.isBlank()) {
                        errorMsg = trStatic(
                            "দয়া করে স্টাফের নাম ও মোবাইল নম্বর পূরণ করুন।",
                            "Please enter the staff member's name and mobile number."
                        )
                        return@Button
                    }
                    val salary = salaryStr.toDoubleOrNull() ?: 25000.0
                    viewModel.addStaff(
                        fullName = fullName,
                        staffCategory = staffCategory,
                        designation = designation,
                        department = department,
                        mobileNumber = mobileNumber,
                        joiningDate = joiningDate,
                        assignedDuty = assignedDuty,
                        salaryAmount = salary,
                        onSuccess = onBack
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_staff_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashWhiteText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.HowToReg, contentDescription = null, tint = UdbhashWhiteText)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("স্টাফ নিয়োগ নিশ্চিত করুন", "Confirm Staff Recruitment"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashWhiteText
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun StaffField(label: String, value: String, placeholder: String = "", onValueChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = UdbhashNavy)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, fontFamily = BengaliFontFamily, color = UdbhashSlateText.copy(alpha = 0.6f)) },
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = UdbhashRoyalBlue,
                unfocusedBorderColor = UdbhashCardBorder,
                focusedContainerColor = UdbhashPureWhite,
                unfocusedContainerColor = UdbhashPureWhite,
                focusedTextColor = UdbhashNavy,
                unfocusedTextColor = UdbhashNavy
            ),
            singleLine = true
        )
    }
}
