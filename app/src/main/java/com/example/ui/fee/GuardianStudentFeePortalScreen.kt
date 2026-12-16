package com.example.ui.fee

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.FeeInvoice
import com.example.model.PaymentStatus
import com.example.model.PaymentTransaction
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.DarkDangerRed
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeMonthYear
import com.example.ui.theme.tr
import java.util.Locale

@Composable
fun GuardianStudentFeePortalScreen(
    viewModel: FeeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isGuardian = viewModel.userRole == UserRole.GUARDIAN

    // Multi-child switcher for guardians
    val childrenInvoices = uiState.invoices
    val studentNames = childrenInvoices.map { it.studentName }.distinct()
    var selectedStudentName by remember(studentNames) {
        mutableStateOf(studentNames.firstOrNull() ?: "")
    }

    val displayedInvoices = if (isGuardian && selectedStudentName.isNotEmpty()) {
        childrenInvoices.filter { it.studentName == selectedStudentName }
    } else {
        childrenInvoices
    }

    val totalOutstanding = displayedInvoices.sumOf { it.dueAmount }
    val totalPaid = displayedInvoices.sumOf { it.paidAmount }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("guardian_student_fee_portal_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Child Selector Chips for Guardians
        if (isGuardian && studentNames.size > 1) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr("সন্তান নির্বাচন করুন:", "Select Child:"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(studentNames) { name ->
                            val isSel = selectedStudentName == name
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { selectedStudentName = name }
                                    .testTag("chip_child_$name"),
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSel) UdbhashRoyalBlue else UdbhashSoftSurface,
                                border = BorderStroke(1.dp, if (isSel) UdbhashRoyalBlue else UdbhashCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.FamilyRestroom,
                                        contentDescription = null,
                                        tint = if (isSel) UdbhashOnPrimary else UdbhashNavy,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = name,
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.5.sp,
                                        color = if (isSel) UdbhashOnPrimary else UdbhashNavy
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Account Balance Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = UdbhashBrandDark,
                border = BorderStroke(1.dp, UdbhashBrandDivider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (totalOutstanding > 0) tr("মোট প্রদেয় বকেয়া ফি", "Total Payable Due") else tr("সকল ফি পরিশোধিত", "All Fees Paid"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashCyanBright
                            )
                            Text(
                                text = "৳${String.format(Locale.US, "%,.0f", totalOutstanding)}",
                                fontFamily = BrandDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = if (totalOutstanding > 0) DarkDangerRed else UdbhashWhiteText
                            )
                        }
                        Icon(
                            imageVector = if (totalOutstanding > 0) Icons.Rounded.AccountBalanceWallet else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = UdbhashCyanBright,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    HorizontalDivider(color = UdbhashBrandDivider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${tr("মোট পরিশোধিত:", "Total Paid:")} ৳${String.format(Locale.US, "%,.0f", totalPaid)}",
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashWhiteText.copy(alpha = 0.9f)
                        )
                        Text(
                            text = tr("শিক্ষাবর্ষ: ২০২৬", "Academic Year: 2026"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = UdbhashWhiteText.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // Overdue Alert Banner if applicable
        val overdueInvoice = displayedInvoices.find { it.isOverdue }
        if (overdueInvoice != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashDangerBg,
                    border = BorderStroke(1.dp, UdbhashDangerRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = UdbhashDangerRed)
                        Column {
                            Text(
                                text = tr("জরুরি বকেয়া সতর্কবার্তা!", "Urgent Overdue Notice!"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = UdbhashDangerRed
                            )
                            Text(
                                text = tr(
                                    "${overdueInvoice.monthYear} মাসের ফি জমা দেওয়ার মেয়াদ পার হয়েছে। অবিলম্বে ফি পরিশোধ করার জন্য অনুরোধ করা হচ্ছে।",
                                    "The due date for ${localizeMonthYear(overdueInvoice.monthYear)} fee has passed. Please clear your dues immediately."
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = UdbhashDangerRed
                            )
                        }
                    }
                }
            }
        }

        // Section Title: Monthly Invoices
        item {
            Text(
                text = tr("মাসিক ইনভয়েস ও ফি স্টেটমেন্ট", "Monthly Invoices & Fee Statements"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = UdbhashNavy
            )
        }

        if (displayedInvoices.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tr("কোনো ইনভয়েস পাওয়া যায়নি।", "No invoices found."),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }
        } else {
            items(displayedInvoices, key = { it.invoiceId }) { invoice ->
                GuardianInvoiceItemCard(
                    invoice = invoice,
                    isGuardian = isGuardian,
                    onPayNowClick = { viewModel.selectInvoiceForPayment(invoice) },
                    onViewReceiptClick = { receiptId ->
                        val tx = uiState.transactions.find { it.receiptNumber == receiptId }
                            ?: PaymentTransaction(
                                receiptNumber = receiptId,
                                invoiceId = invoice.invoiceId,
                                studentId = invoice.studentId,
                                studentName = invoice.studentName,
                                studentRoll = invoice.studentRoll,
                                className = invoice.className,
                                sectionName = invoice.sectionName,
                                guardianMobile = invoice.guardianMobile,
                                amountPaid = invoice.paidAmount,
                                formattedDate = invoice.lastPaymentDate.orEmpty(),
                                remainingDueAfterPayment = invoice.dueAmount
                            )
                        viewModel.selectReceiptForView(tx)
                    }
                )
            }
        }
    }
}

@Composable
private fun GuardianInvoiceItemCard(
    invoice: FeeInvoice,
    isGuardian: Boolean,
    onPayNowClick: () -> Unit,
    onViewReceiptClick: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guardian_invoice_${invoice.invoiceId}"),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, if (invoice.isOverdue) UdbhashDangerRed.copy(alpha = 0.4f) else UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Month Header + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = localizeMonthYear(invoice.monthYear),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = "${invoice.studentName} • ${localizeClass(invoice.className)}",
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
                PaymentStatusChip(status = invoice.status)
            }

            HorizontalDivider(color = UdbhashCardBorder)

            // Items breakdown
            invoice.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.localizedHeadName(), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text("৳${item.netPayable.toInt()}", fontFamily = BrandDisplayFontFamily, fontSize = 12.sp, color = UdbhashNavy)
                }
            }

            if (invoice.totalWaiverDiscount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(tr("বৃত্তি / সহোদর ছাড়:", "Scholarship / Sibling Waiver:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashCyan)
                    Text("-৳${invoice.totalWaiverDiscount.toInt()}", fontFamily = BrandDisplayFontFamily, fontSize = 12.sp, color = UdbhashCyan)
                }
            }

            if (invoice.totalLateFine > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(tr("বিলম্ব ফি:", "Late Fine:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashDangerRed)
                    Text("+৳${invoice.totalLateFine.toInt()}", fontFamily = BrandDisplayFontFamily, fontSize = 12.sp, color = UdbhashDangerRed)
                }
            }

            HorizontalDivider(color = UdbhashCardBorder)

            // Total Due & Pay Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(tr("মোট প্রদেয় বকেয়া:", "Total Payable Due:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text(
                        text = "৳${String.format(Locale.US, "%,.0f", invoice.dueAmount)}",
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (invoice.dueAmount > 0) UdbhashDangerRed else UdbhashSuccessGreen
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (invoice.receiptIds.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onViewReceiptClick(invoice.receiptIds.first()) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, UdbhashSuccessGreen),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_guardian_receipt_${invoice.invoiceId}")
                        ) {
                            Icon(Icons.Rounded.Receipt, contentDescription = null, tint = UdbhashSuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("রিসিট", "Receipt"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = UdbhashSuccessGreen)
                        }
                    }

                    if (invoice.dueAmount > 0) {
                        Button(
                            onClick = onPayNowClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UdbhashRoyalBlue,
                                contentColor = UdbhashOnPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_guardian_pay_now_${invoice.invoiceId}")
                        ) {
                            Icon(Icons.Rounded.Payment, contentDescription = null, tint = UdbhashOnPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("অনলাইনে পে করুন", "Pay Online"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = UdbhashOnPrimary)
                        }
                    }
                }
            }
        }
    }
}
