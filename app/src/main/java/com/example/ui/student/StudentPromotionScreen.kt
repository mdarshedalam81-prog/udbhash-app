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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.ui.theme.UdbhashDropdownField
import com.example.ui.theme.UdbhashDropdownOption
import com.example.ui.theme.UdbhashFormSectionCard
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSubScreenTopBar
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessBorder
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.isBengali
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
    BackHandler(onBack = onBack)
    val isBn = isBengali()
    val students by viewModel.students.collectAsState()
    var targetClass by remember { mutableStateOf("শ্রেণি ১১") }
    var targetSection by remember { mutableStateOf("শাখা ক") }
    var promotedMessage by remember { mutableStateOf<String?>(null) }

    val classOptions = remember(isBn) {
        listOf(
            UdbhashDropdownOption("শ্রেণি ৬", if (isBn) "ষষ্ঠ শ্রেণি" else "Class 6"),
            UdbhashDropdownOption("শ্রেণি ৭", if (isBn) "সপ্তম শ্রেণি" else "Class 7"),
            UdbhashDropdownOption("শ্রেণি ৮", if (isBn) "অষ্টম শ্রেণি" else "Class 8"),
            UdbhashDropdownOption("শ্রেণি ৯", if (isBn) "নবম শ্রেণি" else "Class 9"),
            UdbhashDropdownOption("শ্রেণি ১০", if (isBn) "দশম শ্রেণি" else "Class 10"),
            UdbhashDropdownOption("শ্রেণি ১১", if (isBn) "একাদশ শ্রেণি (প্রাক্তন/ব্যাচ)" else "Class 11 (Graduated Batch)")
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

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_promotion_screen"),
        containerColor = UdbhashCanvas,
        topBar = {
            UdbhashSubScreenTopBar(
                title = tr("শিক্ষার্থী প্রমোশন ও ব্যাচ স্থানান্তর", "Student Promotion & Batch Transfer"),
                subtitle = tr(
                    "সকল সক্রিয় শিক্ষার্থীকে পরবর্তী শ্রেণি বা ব্যাচে উন্নীত করুন",
                    "Promote all active students to the next academic class or batch"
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashRoyalBlue.copy(alpha = 0.12f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = UdbhashRoyalBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("প্রমোশনের জন্য প্রস্তুত শিক্ষার্থী", "Students Ready for Promotion"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr(
                                    "মোট ${students.size} জন শিক্ষার্থী নির্বাচন করা হয়েছে",
                                    "Total ${students.size} students currently selected in roster"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 13.5.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                }

                if (promotedMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = UdbhashSuccessBg,
                        border = BorderStroke(1.dp, UdbhashSuccessBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = UdbhashSuccessGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = promotedMessage!!,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                color = UdbhashSuccessGreen
                            )
                        }
                    }
                }

                UdbhashFormSectionCard(
                    title = tr("টার্গেট শ্রেণি ও শাখা নির্ধারণ করুন", "Set Target Class & Section"),
                    icon = Icons.Rounded.SwapHoriz,
                    accentColor = UdbhashRoyalBlue
                ) {
                    val selectedClassLabel = classOptions.firstOrNull { it.value == targetClass }?.label ?: targetClass
                    UdbhashDropdownField(
                        label = tr("নতুন শ্রেণি", "Target Class"),
                        selectedLabel = selectedClassLabel,
                        options = classOptions,
                        onOptionSelected = { targetClass = it },
                        required = true,
                        leadingIcon = Icons.Rounded.Class
                    )

                    val selectedSectionLabel = sectionOptions.firstOrNull { it.value == targetSection }?.label ?: targetSection
                    UdbhashDropdownField(
                        label = tr("নতুন শাখা", "Target Section"),
                        selectedLabel = selectedSectionLabel,
                        options = sectionOptions,
                        onOptionSelected = { targetSection = it },
                        required = true,
                        leadingIcon = Icons.Rounded.Class
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val ids = students.map { it.id }
                        viewModel.promoteStudentGroup(ids, targetClass, targetSection)
                        promotedMessage = trStatic(
                            "মোট ${students.size} জন শিক্ষার্থীকে সফলভাবে ${localizeClassStatic(targetClass)} - ${localizeSectionStatic(targetSection)} এ প্রমোট করা হয়েছে!",
                            "Successfully promoted ${students.size} students to ${localizeClassStatic(targetClass)} - ${localizeSectionStatic(targetSection)}!"
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = UdbhashOnPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("সকল শিক্ষার্থীর প্রমোশন নিশ্চিত করুন", "Confirm Promotion for All Students"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashOnPrimary
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
