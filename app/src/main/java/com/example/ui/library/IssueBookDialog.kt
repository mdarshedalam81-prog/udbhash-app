package com.example.ui.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.BookIssueRecord
import com.example.model.BookIssueStatus
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun IssueBookDialog(
    viewModel: LibraryViewModel,
    onDismiss: () -> Unit
) {
    val books by viewModel.books.collectAsState()
    val members by viewModel.members.collectAsState()

    var selectedBookId by remember { mutableStateOf(books.firstOrNull()?.id ?: "") }
    var selectedMemberId by remember { mutableStateOf(members.firstOrNull()?.memberId ?: "") }
    var issueDate by remember { mutableStateOf("2026-12-08") }
    var dueDate by remember { mutableStateOf("2026-12-22") }

    val isBn = isBengali()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = UdbhashPureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("issue_book_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr("নতুন বই ইস্যু করুন", "Issue New Book"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = UdbhashNavy
                )

                Text(
                    text = tr("বই নির্বাচন করুন (${books.size}টি উপলব্ধ)", "Select book (${books.size} available)"),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.5.sp,
                    color = UdbhashSlateText
                )

                OutlinedTextField(
                    value = selectedBookId,
                    onValueChange = { selectedBookId = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(text = tr("বই আইডি", "Book ID"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("input_issue_book_id")
                )

                OutlinedTextField(
                    value = selectedMemberId,
                    onValueChange = { selectedMemberId = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(text = tr("সদস্য আইডি (যেমন: STU-...)", "Member ID (e.g. STU-...)"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("input_issue_member_id")
                )

                OutlinedTextField(
                    value = issueDate,
                    onValueChange = { issueDate = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(text = tr("ইস্যু তারিখ", "Issue Date"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(text = tr("ফেরতের শেষ তারিখ", "Due Date"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, UdbhashCardBorder),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = tr("বাতিল", "Cancel"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = UdbhashNavy
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val book = books.find { it.id == selectedBookId } ?: books.firstOrNull()
                            val member = members.find { it.memberId == selectedMemberId } ?: members.firstOrNull()
                            if (book != null && member != null) {
                                val record = BookIssueRecord(
                                    bookId = book.id,
                                    bookTitle = if (isBn) book.titleBn else book.titleEn.ifBlank { book.titleBn },
                                    memberId = member.memberId,
                                    memberName = if (isBn) member.nameBn else member.nameEn.ifBlank { member.nameBn },
                                    memberRole = member.role,
                                    issueDate = issueDate,
                                    dueDate = dueDate,
                                    status = BookIssueStatus.ISSUED,
                                    issuedBy = if (isBn) "লাইব্রেরিয়ান অ্যাডমিন" else "Librarian Admin"
                                )
                                viewModel.issueBook(record) { success ->
                                    if (success) onDismiss()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_confirm_issue")
                    ) {
                        Text(
                            text = tr("ইস্যু নিশ্চিত করুন", "Confirm Issue"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = UdbhashOnPrimary
                        )
                    }
                }
            }
        }
    }
}
