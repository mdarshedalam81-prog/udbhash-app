package com.example.ui.student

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
fun StudentAdmissionScreen(
    viewModel: StudentManagementViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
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

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("student_admission_screen"),
        containerColor = UdbhashCanvas,
        topBar = {
            Surface(
                color = UdbhashPureWhite,
                shadowElevation = 2.dp
            ) {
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
                        text = tr("নতুন শিক্ষার্থী ভর্তি ফরম", "New Student Admission Form"),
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
                    "শিক্ষার্থীর ব্যক্তিগত ও অ্যাকাডেমিক তথ্য পূরণ করুন",
                    "Fill in the student's personal and academic details"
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

            AdmissionTextField(tr("ভর্তি নম্বর", "Admission Number"), admissionNumber) { admissionNumber = it }
            AdmissionTextField(
                tr("শিক্ষার্থীর পূর্ণ নাম", "Student Full Name"),
                fullName,
                tr("যেমন: তানভীর আহমেদ", "e.g., Tanvir Ahmed")
            ) { fullName = it }
            AdmissionTextField(tr("জন্ম তারিখ", "Date of Birth"), dateOfBirth) { dateOfBirth = it }
            AdmissionTextField(
                tr("লিঙ্গ (ছাত্র/ছাত্রী)", "Gender (Male/Female)"),
                gender
            ) { gender = it }
            AdmissionTextField(tr("রক্তের গ্রুপ", "Blood Group"), bloodGroup) { bloodGroup = it }
            AdmissionTextField(tr("বর্তমান ও স্থায়ী ঠিকানা", "Present & Permanent Address"), address) { address = it }
            AdmissionTextField(tr("ভর্তির তারিখ", "Admission Date"), admissionDate) { admissionDate = it }
            AdmissionTextField(tr("শিক্ষাবর্ষ", "Academic Year"), academicYear) { academicYear = it }
            AdmissionTextField(tr("শ্রেণি", "Class"), className) { className = it }
            AdmissionTextField(tr("শাখা", "Section"), section) { section = it }
            AdmissionTextField(tr("রোল নম্বর", "Roll Number"), rollNumberStr) { rollNumberStr = it }
            AdmissionTextField(tr("অভিভাবকের নাম", "Guardian Name"), guardianName) { guardianName = it }
            AdmissionTextField(tr("অভিভাবকের মোবাইল নম্বর", "Guardian Mobile Number"), guardianMobile) { guardianMobile = it }
            AdmissionTextField(tr("পূর্ববর্তী বিদ্যালয়ের নাম (ঐচ্ছিক)", "Previous School Name (Optional)"), previousSchool) { previousSchool = it }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (fullName.isBlank() || guardianName.isBlank() || guardianMobile.isBlank()) {
                        errorMsg = trStatic(
                            "দয়া করে শিক্ষার্থীর নাম, অভিভাবকের নাম ও মোবাইল নম্বর পূরণ করুন।",
                            "Please enter the student's name, guardian's name, and mobile number."
                        )
                        return@Button
                    }
                    val rollNum = rollNumberStr.toIntOrNull() ?: 1
                    viewModel.addStudent(
                        admissionNumber = admissionNumber,
                        fullName = fullName,
                        dateOfBirth = dateOfBirth,
                        gender = gender,
                        bloodGroup = bloodGroup.ifBlank { null },
                        address = address,
                        admissionDate = admissionDate,
                        academicYear = academicYear,
                        className = className,
                        section = section,
                        rollNumber = rollNum,
                        guardianName = guardianName,
                        guardianMobile = guardianMobile,
                        previousSchool = previousSchool.ifBlank { null },
                        onSuccess = onBack
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_admission_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashWhiteText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.HowToReg, contentDescription = null, tint = UdbhashWhiteText)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("ভর্তি নিশ্চিত করুন ও সাবমিট করুন", "Confirm & Submit Admission"),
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
fun AdmissionTextField(
    label: String,
    value: String,
    placeholder: String = "",
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = UdbhashNavy
        )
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
