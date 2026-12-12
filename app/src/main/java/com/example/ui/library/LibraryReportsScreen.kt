package com.example.ui.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookIssueStatus
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.tr

@Composable
fun LibraryReportsScreen(
    viewModel: LibraryViewModel,
    modifier: Modifier = Modifier
) {
    val issues by viewModel.issues.collectAsState()
    val overdueCount = issues.count { it.status == BookIssueStatus.OVERDUE }
    val totalIssuedCount = issues.count { it.status == BookIssueStatus.ISSUED }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = tr("লাইব্রেরি রিপোর্ট ও পরিসংখ্যান", "Library Reports & Statistics"),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = UdbhashNavy,
            modifier = Modifier.testTag("lib_reports_title")
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("report_summary_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
            border = BorderStroke(1.dp, UdbhashCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = tr("মাসিক সারসংক্ষেপ রিপোর্ট", "Monthly Summary Report"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = tr(
                        "চলমান ইস্যুকৃত বই: ${totalIssuedCount}টি",
                        "Active issued books: $totalIssuedCount"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.sp,
                    color = UdbhashRoyalBlue
                )
                Text(
                    text = tr(
                        "মেয়াদোত্তীর্ণ ও জরিমানা সাপেক্ষে বই: ${overdueCount}টি",
                        "Overdue & fine-applicable books: $overdueCount"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
            }
        }
    }
}
