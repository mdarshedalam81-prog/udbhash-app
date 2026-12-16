package com.example.ui.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookIssueRecord
import com.example.model.BookIssueStatus
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashActionSuccess
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.tr

@Composable
fun BookIssueReturnScreen(
    viewModel: LibraryViewModel,
    modifier: Modifier = Modifier
) {
    val issues by viewModel.issues.collectAsState()
    var showIssueDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = tr("বই ইস্যু ও রিটার্ন ব্যবস্থাপনা", "Book Issue & Return"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.testTag("issue_return_title")
                    )
                    Text(
                        text = tr("বই ইস্যু, রিটার্ন ও জরিমানা ব্যবস্থাপনা", "Book Issue, Return & Fine Processing"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                }
                Button(
                    onClick = { showIssueDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_issue_new_book")
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null, tint = UdbhashOnPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("নতুন ইস্যু", "New Issue"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = UdbhashOnPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (issues.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = tr("কোনো ইস্যু রেকর্ড পাওয়া যায়নি।", "No issue records found."),
                        fontFamily = BengaliFontFamily,
                        fontSize = 14.5.sp,
                        color = UdbhashSlateText
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(issues) { record ->
                        IssueRecordCardItem(
                            record = record,
                            onReturnClick = {
                                viewModel.returnBook(
                                    issueId = record.id,
                                    returnDate = "2026-12-08",
                                    finePaid = true
                                )
                            }
                        )
                    }
                }
            }
        }

        if (showIssueDialog) {
            IssueBookDialog(
                viewModel = viewModel,
                onDismiss = { showIssueDialog = false }
            )
        }
    }
}

@Composable
fun IssueRecordCardItem(
    record: BookIssueRecord,
    onReturnClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("issue_record_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = record.bookTitle,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = record.status.bgColor
                ) {
                    Text(
                        text = tr(record.status.titleBn, record.status.titleEn),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = record.status.primaryColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            val roleLabel = when (record.memberRole.uppercase()) {
                "STUDENT" -> tr("শিক্ষার্থী", "Student")
                "TEACHER" -> tr("শিক্ষক", "Teacher")
                "STAFF" -> tr("স্টাফ", "Staff")
                else -> record.memberRole
            }
            Text(
                text = tr(
                    "সদস্য: ${record.memberName} (${record.memberId}) [$roleLabel]",
                    "Member: ${record.memberName} (${record.memberId}) [$roleLabel]"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.5.sp,
                color = UdbhashSlateText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = tr(
                            "ইস্যু তারিখ: ${record.issueDate} | মেয়াদ: ${record.dueDate}",
                            "Issued: ${record.issueDate} | Due: ${record.dueDate}"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashNavy
                    )
                    if (record.fineAmount > 0.0) {
                        val fineStatus = if (record.finePaid) tr("পরিশোধিত", "Paid") else tr("বকেয়া", "Due")
                        Text(
                            text = tr(
                                "জরিমানা: ৳${record.fineAmount} ($fineStatus)",
                                "Fine: ৳${record.fineAmount} ($fineStatus)"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = UdbhashDangerRed
                        )
                    }
                }

                if (record.status == BookIssueStatus.ISSUED || record.status == BookIssueStatus.OVERDUE) {
                    Button(
                        onClick = onReturnClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashActionSuccess,
                            contentColor = UdbhashWhiteText
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_return_book")
                    ) {
                        Text(
                            text = tr("বই ফেরত নিন", "Return Book"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = UdbhashWhiteText
                        )
                    }
                }
            }
        }
    }
}
