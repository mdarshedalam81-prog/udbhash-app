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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.theme.localizeClassStatic
import com.example.ui.theme.localizeSectionStatic
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic

@Composable
fun StudentPromotionScreen(
    viewModel: StudentManagementViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val students by viewModel.students.collectAsState()
    var targetClass by remember { mutableStateOf("শ্রেণি ১১") }
    var targetSection by remember { mutableStateOf("শাখা ক") }
    var promotedMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("student_promotion_screen"),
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
                        text = tr("শিক্ষার্থী প্রমোশন ও ব্যাচ স্থানান্তর", "Student Promotion & Batch Transfer"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = UdbhashNavy
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = tr(
                    "সকল বা নির্বাচিত শিক্ষার্থীদের পরবর্তী শিক্ষাবর্ষ বা শ্রেণিতে প্রমোশন দিন।",
                    "Promote all or selected students to the next academic year or class."
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )

            if (promotedMessage != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UdbhashRoyalBlue.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, UdbhashRoyalBlue)
                ) {
                    Text(
                        text = promotedMessage!!,
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = tr("টার্গেট শ্রেণি ও শাখা নির্ধারণ করুন", "Set Target Class & Section"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr("নতুন শ্রেণি", "Target Class"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                        OutlinedTextField(
                            value = targetClass,
                            onValueChange = { targetClass = it },
                            modifier = Modifier.fillMaxWidth(),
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

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr("নতুন শাখা", "Target Section"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                        OutlinedTextField(
                            value = targetSection,
                            onValueChange = { targetSection = it },
                            modifier = Modifier.fillMaxWidth(),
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
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val ids = students.map { it.id }
                    viewModel.promoteStudentGroup(ids, targetClass, targetSection)
                    promotedMessage = trStatic(
                        "মোট ${students.size} জন শিক্ষার্থীকে সফলভাবে ${localizeClassStatic(targetClass)} - ${localizeSectionStatic(targetSection)} এ প্রমোট করা হয়েছে!",
                        "Successfully promoted ${students.size} students to ${localizeClassStatic(targetClass)} - ${localizeSectionStatic(targetSection)}!"
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashWhiteText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = UdbhashWhiteText)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("সকল শিক্ষার্থীর প্রমোশন নিশ্চিত করুন", "Confirm Promotion for All Students"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashWhiteText
                )
            }
        }
    }
}
