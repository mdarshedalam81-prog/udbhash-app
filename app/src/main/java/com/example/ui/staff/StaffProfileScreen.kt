package com.example.ui.staff

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StaffRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr

@Composable
fun StaffProfileScreen(
    staff: StaffRecord,
    viewModel: StaffManagementViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    Scaffold(
        modifier = modifier.fillMaxSize().testTag("staff_profile_screen"),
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
                        text = tr("স্টাফ প্রোফাইল ও বিবরণী", "Staff Profile & Details"),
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
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        color = UdbhashRoyalBlue.copy(alpha = 0.15f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = null,
                                tint = UdbhashRoyalBlue,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Text(
                        text = staff.fullName,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "স্টাফ আইডি: ${staff.staffId} • ${staff.localizedDesignation(true)}",
                            "Staff ID: ${staff.staffId} • ${staff.localizedDesignation(false)}"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = UdbhashCyan.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = tr(
                                "বিভাগ: ${staff.localizedDepartment(true)}",
                                "Department: ${staff.localizedDepartment(false)}"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = UdbhashNavy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            StaffProfileSectionCard(tr("দাপ্তরিক ও কর্মসংস্থান তথ্য", "Official & Employment Details"), listOf(
                tr("ক্যাটাগরি", "Category") to staff.localizedCategory(isBn),
                tr("মোবাইল নম্বর", "Mobile Number") to staff.mobileNumber,
                tr("যোগদানের তারিখ", "Joining Date") to staff.joiningDate,
                tr("নির্ধারিত দায়িত্ব", "Assigned Duty") to staff.localizedDuty(isBn),
                tr("উপস্থিতির হার", "Attendance Rate") to staff.attendanceRate,
                tr("মাসিক বেতন", "Monthly Salary") to "৳ ${staff.salaryAmount}",
                tr("কর্মসংস্থান স্ট্যাটাস", "Employment Status") to staff.localizedStatus(isBn)
            ))

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    viewModel.deactivateStaff(staff.id)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashActionDanger,
                    contentColor = UdbhashWhiteText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.PersonOff, contentDescription = null, tint = UdbhashWhiteText)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("স্টাফ অ্যাকাউন্ট ডিঅ্যাক্টিভেট করুন", "Deactivate Staff Account"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = UdbhashWhiteText
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun StaffProfileSectionCard(title: String, items: List<Pair<String, String>>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = UdbhashNavy
            )
            Spacer(modifier = Modifier.height(2.dp))
            items.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = label, fontFamily = BengaliFontFamily, fontSize = 13.sp, color = UdbhashSlateText)
                    Text(text = value, fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = UdbhashNavy)
                }
            }
        }
    }
}
