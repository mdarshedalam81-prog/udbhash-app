package com.example.ui.fee

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.model.FeeInvoice
import com.example.model.PaymentStatus
import com.example.model.PaymentTransaction
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashAccentInk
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
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import java.util.Locale

@Composable
fun FeeInvoiceManagementScreen(
    viewModel: FeeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.value
    var showGenerateDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }

    val classes = listOf("ALL", "নবম শ্রেণি", "দশম শ্রেণি", "অষ্টম শ্রেণি", "সপ্তম শ্রেণি", "ষষ্ঠ শ্রেণি")
    val statuses = listOf(null, PaymentStatus.PAID, PaymentStatus.PARTIAL, PaymentStatus.UNPAID, PaymentStatus.OVERDUE)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("fee_invoice_management_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Summary Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryMetricBox(
                    title = tr("মোট ধার্যকৃত", "Total Billed"),
                    value = "৳${String.format(Locale.US, "%,.0f", uiState.analytics.totalExpected)}",
                    accentColor = UdbhashNavy,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricBox(
                    title = tr("মোট আদায়", "Total Collected"),
                    value = "৳${String.format(Locale.US, "%,.0f", uiState.analytics.totalCollected)}",
                    accentColor = UdbhashSuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricBox(
                    title = tr("বকেয়া ফি", "Outstanding Due"),
                    value = "৳${String.format(Locale.US, "%,.0f", uiState.analytics.totalOutstandingDue)}",
                    accentColor = UdbhashDangerRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Action Toolbar (Generate Invoices & Send Overdue Reminder)
        if (viewModel.userRole == UserRole.ADMIN || viewModel.userRole == UserRole.HEAD_TEACHER) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showGenerateDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_generate_invoices")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = UdbhashOnPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("ইনভয়েস তৈরি", "Generate Invoices"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = UdbhashOnPrimary)
                    }

                    OutlinedButton(
                        onClick = { showReminderDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, UdbhashWarningAmber),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_send_reminder")
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = UdbhashWarningAmber, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("বকেয়া তাগিদ", "Due Reminder"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = UdbhashWarningAmber)
                    }
                }
            }
        }

        // Search Field
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                textStyle = udbhashInputTextStyle(),
                colors = udbhashInputColors(),
                label = { Text(tr("শিক্ষার্থী, রোল, ইনভয়েস আইডি খুঁজুন", "Search student, roll, invoice ID"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = UdbhashSlateText) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("input_fee_invoice_search"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        }

        // Class Filter Chips
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(classes) { c ->
                    val isSelected = uiState.selectedClass == c
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setClassFilter(c) },
                        label = {
                            Text(
                                text = localizeClass(c),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.15f),
                            selectedLabelColor = UdbhashAccentInk
                        ),
                        modifier = Modifier.testTag("filter_class_$c")
                    )
                }
            }
        }

        // Status Filter Chips
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(statuses) { st ->
                    val isSelected = uiState.selectedStatusFilter == st
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setStatusFilter(st) },
                        label = {
                            Text(
                                text = st?.let { tr(it.titleBn, it.titleEn) } ?: tr("সকল অবস্থা", "All Status"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = st?.bgColor ?: UdbhashSoftSurface,
                            selectedLabelColor = st?.primaryColor ?: UdbhashNavy
                        ),
                        modifier = Modifier.testTag("filter_status_${st?.name ?: "ALL"}")
                    )
                }
            }
        }

        // Invoices Count Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("ইনভয়েস ও রসিদ তালিকা (${uiState.filteredInvoices.size} টি)", "Invoices & Receipts (${uiState.filteredInvoices.size})"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = "${tr("মাস:", "Month:")} ${uiState.selectedMonthKey}",
                    fontFamily = BrandDisplayFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
            }
        }

        // Invoice Cards List
        if (uiState.filteredInvoices.isEmpty()) {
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
                        Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = UdbhashSlateText, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr("কোনো ইনভয়েস রেকর্ড পাওয়া যায়নি।", "No invoice records found."),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }
        } else {
            items(uiState.filteredInvoices, key = { it.invoiceId }) { invoice ->
                InvoiceCardItem(
                    invoice = invoice,
                    onCollectPaymentClick = { viewModel.selectInvoiceForPayment(invoice) },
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

    if (showGenerateDialog) {
        GenerateInvoicesDialog(
            onDismiss = { showGenerateDialog = false },
            onGenerate = { cls, sec, mKey, mName, due ->
                showGenerateDialog = false
                viewModel.generateInvoices(cls, sec, mKey, mName, due)
            }
        )
    }

    if (showReminderDialog) {
        SendFeeReminderDialog(
            onDismiss = { showReminderDialog = false },
            onSend = { cls, title, msg, due ->
                showReminderDialog = false
                viewModel.sendReminder(cls, title, msg, due)
            }
        )
    }
}

@Composable
private fun SummaryMetricBox(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
            Text(text = value, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = accentColor)
        }
    }
}

@Composable
fun InvoiceCardItem(
    invoice: FeeInvoice,
    onCollectPaymentClick: () -> Unit,
    onViewReceiptClick: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("invoice_card_${invoice.invoiceId}"),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, if (invoice.isOverdue) UdbhashDangerRed.copy(alpha = 0.4f) else UdbhashCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Header: Student Name + Roll + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = invoice.studentName,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = "${localizeClass(invoice.className)} • ${localizeSection(invoice.sectionName)} • ${tr("রোল:", "Roll:")} ${invoice.studentRoll}",
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
                PaymentStatusChip(status = invoice.status)
            }

            // Meta Info: Month, Invoice ID, Due Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${tr("আইডি:", "ID:")} ${invoice.invoiceId}",
                    fontFamily = BrandDisplayFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashAccentInk
                )
                Text(
                    text = "${tr("মেয়াদ:", "Due Date:")} ${invoice.dueDate}",
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = if (invoice.isOverdue) UdbhashDangerRed else UdbhashSlateText
                )
            }

            HorizontalDivider(color = UdbhashCardBorder)

            // Financial Figures
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(tr("মোট ধার্য:", "Total Billed:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text("৳${String.format(Locale.US, "%,.0f", invoice.totalPayable)}", fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = UdbhashNavy)
                }
                Column {
                    Text(tr("পরিশোধিত:", "Paid:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text("৳${String.format(Locale.US, "%,.0f", invoice.paidAmount)}", fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = UdbhashSuccessGreen)
                }
                Column {
                    Text(tr("বকেয়া:", "Due:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text("৳${String.format(Locale.US, "%,.0f", invoice.dueAmount)}", fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = if (invoice.dueAmount > 0) UdbhashDangerRed else UdbhashSlateText)
                }
            }

            // Expandable breakdown
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(UdbhashSoftSurface, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(tr("ফি বিভাজন:", "Itemized Fee Breakdown:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = UdbhashNavy)
                    invoice.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.localizedHeadName(), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                            Text("৳${item.netPayable}", fontFamily = BrandDisplayFontFamily, fontSize = 12.sp, color = UdbhashNavy)
                        }
                    }
                    if (invoice.totalWaiverDiscount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tr("অনুমোদিত ছাড়:", "Approved Waiver:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashCyan)
                            Text("-৳${invoice.totalWaiverDiscount}", fontFamily = BrandDisplayFontFamily, fontSize = 12.sp, color = UdbhashCyan)
                        }
                    }
                    if (invoice.totalLateFine > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tr("বিলম্ব ফি:", "Late Fine:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashDangerRed)
                            Text("+৳${invoice.totalLateFine}", fontFamily = BrandDisplayFontFamily, fontSize = 12.sp, color = UdbhashDangerRed)
                        }
                    }
                }
            }

            // Action Buttons Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_invoice_details_${invoice.invoiceId}")
                ) {
                    Text(
                        text = if (expanded) tr("সংক্ষেপ করুন", "Show Less") else tr("বিস্তারিত দেখুন", "View Details"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = UdbhashAccentInk
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = UdbhashAccentInk,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (invoice.receiptIds.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onViewReceiptClick(invoice.receiptIds.first()) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, UdbhashSuccessGreen),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_view_receipt_${invoice.invoiceId}")
                        ) {
                            Icon(Icons.Rounded.Receipt, contentDescription = null, tint = UdbhashSuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("রিসিট", "Receipt"), fontFamily = BengaliFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = UdbhashSuccessGreen)
                        }
                    }

                    if (invoice.dueAmount > 0) {
                        Button(
                            onClick = onCollectPaymentClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UdbhashRoyalBlue,
                                contentColor = UdbhashOnPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_collect_fee_${invoice.invoiceId}")
                        ) {
                            Icon(Icons.Rounded.Payment, contentDescription = null, tint = UdbhashOnPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("আদায় করুন", "Collect Fee"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = UdbhashOnPrimary)
                        }
                    }
                }
            }
        }
    }
}
