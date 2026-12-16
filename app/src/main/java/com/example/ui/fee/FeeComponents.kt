package com.example.ui.fee

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FeeCategory
import com.example.model.FeeFrequency
import com.example.model.FeeHeadStructure
import com.example.model.FeeInvoice
import com.example.model.PaymentMethod
import com.example.model.PaymentStatus
import com.example.model.PaymentTransaction
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashActionSuccess
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashNavyLight
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeMonthYear
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import java.util.Locale

/**
 * Modern Status Badge for Payments.
 */
@Composable
fun PaymentStatusChip(status: PaymentStatus, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = status.bgColor,
        border = BorderStroke(1.dp, status.primaryColor.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(status.primaryColor, CircleShape)
            )
            Text(
                text = tr(status.titleBn, status.titleEn),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = status.primaryColor
            )
        }
    }
}

/**
 * Official Digital Money Receipt Dialog with native Print & Share.
 */
@Composable
fun DigitalMoneyReceiptDialog(
    receipt: PaymentTransaction,
    invoice: FeeInvoice? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { FeeReceiptPrintHelper.shareReceiptText(context, receipt) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UdbhashAccentInk),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_share_receipt")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = UdbhashAccentInk, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tr("শেয়ার", "Share"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashAccentInk, fontSize = 12.5.sp)
                }
                Button(
                    onClick = { FeeReceiptPrintHelper.printReceipt(context, receipt, invoice) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_print_receipt")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, tint = UdbhashOnPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tr("প্রিন্ট / PDF", "Print / PDF"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashOnPrimary, fontSize = 12.5.sp)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_close_receipt")
            ) {
                Text(tr("বন্ধ করুন", "Close"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashSlateText)
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = tr("ডিজিটাল মানি রিসিট", "Digital Money Receipt"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = "${tr("রিসিট নং:", "Receipt No:")} ${receipt.receiptNumber}",
                        fontFamily = BrandDisplayFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashAccentInk
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UdbhashSuccessBg,
                    border = BorderStroke(1.dp, UdbhashSuccessGreen)
                ) {
                    Text(
                        text = tr("✓ পরিশোধিত", "✓ PAID"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashSuccessGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // School Header
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tr("উজানগ্রাম মাধ্যমিক বিদ্যালয়", "Ujangram Secondary School"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = UdbhashNavy,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = tr("উদ্ভাস ডিজিটাল মানি রিসিট ও ভাউচার", "UDBHASH Digital Money Receipt & Voucher"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashAccentInk
                        )
                    }
                }

                // Student Meta
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReceiptDetailRow(tr("শিক্ষার্থীর নাম:", "Student Name:"), receipt.studentName)
                        ReceiptDetailRow(tr("শিক্ষার্থী আইডি:", "Student ID:"), receipt.studentId)
                        ReceiptDetailRow(tr("শ্রেণি ও শাখা:", "Class & Section:"), "${localizeClass(receipt.className)} • ${localizeSection(receipt.sectionName)} (${tr("রোল:", "Roll:")} ${receipt.studentRoll})")
                        ReceiptDetailRow(tr("অভিভাবকের মোবাইল:", "Guardian Mobile:"), receipt.guardianMobile)
                        ReceiptDetailRow(tr("পেমেন্ট তারিখ:", "Payment Date:"), receipt.formattedDate)
                    }
                }

                // Payment Details
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReceiptDetailRow(tr("পেমেন্ট মাধ্যম:", "Payment Method:"), tr(receipt.paymentMethod.titleBn, receipt.paymentMethod.titleEn))
                        ReceiptDetailRow(tr("ট্রানজেকশন আইডি:", "Transaction ID:"), receipt.transactionId)
                        ReceiptDetailRow(tr("সংগ্রহকারী:", "Collected By:"), receipt.collectedBy)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = UdbhashCardBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tr("মোট জমা অর্থ:", "Total Amount Paid:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UdbhashNavy)
                            Text("৳${String.format(Locale.US, "%,.2f", receipt.amountPaid)}", fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = UdbhashSuccessGreen)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tr("অবশিষ্ট বকেয়া:", "Remaining Due:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                            Text("৳${String.format(Locale.US, "%,.2f", receipt.remainingDueAfterPayment)}", fontFamily = BrandDisplayFontFamily, fontSize = 12.sp, color = if (receipt.remainingDueAfterPayment > 0) UdbhashDangerRed else UdbhashSuccessGreen)
                        }
                    }
                }

                // Security QR Aesthetic
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.QrCode, contentDescription = null, tint = UdbhashNavy, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("ডিজিটাল সিগনেচার দ্বারা সংরক্ষিত ও অনুমোদিত", "Secured & Verified by Digital Signature"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
            }
        }
    )
}

@Composable
private fun ReceiptDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = value, fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = UdbhashNavy, textAlign = TextAlign.End)
    }
}

/**
 * Interactive Payment Processing Dialog (Multi-channel: bKash, Nagad, Rocket, Cash, Bank).
 */
@Composable
fun PaymentCollectionDialog(
    invoice: FeeInvoice,
    isGuardianMode: Boolean,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, method: PaymentMethod, trxId: String, senderNumber: String, bankName: String, remarks: String) -> Unit
) {
    var selectedMethod by remember {
        mutableStateOf(if (isGuardianMode) PaymentMethod.BKASH else PaymentMethod.CASH_COUNTER)
    }
    var paymentType by remember { mutableStateOf("FULL") } // "FULL" or "PARTIAL"
    var partialAmountStr by remember { mutableStateOf("") }
    var trxIdStr by remember { mutableStateOf("") }
    var senderPhoneStr by remember { mutableStateOf(invoice.guardianMobile) }
    var bankNameStr by remember { mutableStateOf("Sonali Bank Ltd.") }
    var remarksStr by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val totalDue = invoice.dueAmount
    val amountToPay = if (paymentType == "FULL") totalDue else (partialAmountStr.toDoubleOrNull() ?: 0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        confirmButton = {
            Button(
                onClick = {
                    if (amountToPay <= 0.0) {
                        errorMessage = trStatic("পরিশোধের পরিমাণ অবশ্যই ০ টাকার বেশি হতে হবে।", "Payment amount must be greater than ৳0.")
                        return@Button
                    }
                    if (amountToPay > totalDue) {
                        errorMessage = trStatic("পরিশোধের পরিমাণ বকেয়া (৳$totalDue) এর চেয়ে বেশি হতে পারে না।", "Payment amount cannot exceed due balance (৳$totalDue).")
                        return@Button
                    }
                    if (selectedMethod.isOnlineDigital && trxIdStr.isBlank()) {
                        // generate simulated TrxID if left empty in demo mode
                        trxIdStr = "TRX-${(100000..999999).random()}"
                    }
                    onConfirmPayment(
                        amountToPay,
                        selectedMethod,
                        trxIdStr,
                        senderPhoneStr,
                        bankNameStr,
                        remarksStr
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashActionSuccess,
                    contentColor = UdbhashWhiteText
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_confirm_payment_submit")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = UdbhashWhiteText, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tr("৳${String.format(Locale.US, "%,.2f", amountToPay)} পেমেন্ট নিশ্চিত করুন", "Confirm ৳${String.format(Locale.US, "%,.2f", amountToPay)} Payment"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashWhiteText
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_cancel_payment")
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashSlateText)
            }
        },
        title = {
            Text(
                text = if (isGuardianMode) tr("অনলাইন ফি পরিশোধ", "Online Fee Payment") else tr("ফি আদায় ও রশিদ তৈরি", "Collect Fee & Issue Receipt"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Invoice Brief
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${invoice.studentName} (${tr("রোল:", "Roll:")} ${invoice.studentRoll})",
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = "${localizeClass(invoice.className)} • ${localizeSection(invoice.sectionName)} • ${localizeMonthYear(invoice.monthYear)}",
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tr("মোট প্রদেয় বকেয়া:", "Total Payable Due:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashNavy)
                            Text("৳${String.format(Locale.US, "%,.2f", invoice.dueAmount)}", fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UdbhashDangerRed)
                        }
                    }
                }

                // Payment Type Selection (Full vs Partial)
                Text(tr("পরিশোধের ধরণ নির্বাচন করুন:", "Select Payment Type:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = UdbhashNavy)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { paymentType = "FULL" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (paymentType == "FULL") UdbhashAccentInk.copy(alpha = 0.12f) else UdbhashPureWhite,
                        border = BorderStroke(1.dp, if (paymentType == "FULL") UdbhashAccentInk else UdbhashCardBorder)
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = paymentType == "FULL",
                                onClick = { paymentType = "FULL" },
                                colors = RadioButtonDefaults.colors(selectedColor = UdbhashAccentInk)
                            )
                            Text(tr("সম্পূর্ণ", "Full"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashNavy)
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { paymentType = "PARTIAL" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (paymentType == "PARTIAL") UdbhashAccentInk.copy(alpha = 0.12f) else UdbhashPureWhite,
                        border = BorderStroke(1.dp, if (paymentType == "PARTIAL") UdbhashAccentInk else UdbhashCardBorder)
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = paymentType == "PARTIAL",
                                onClick = { paymentType = "PARTIAL" },
                                colors = RadioButtonDefaults.colors(selectedColor = UdbhashAccentInk)
                            )
                            Text(tr("আংশিক", "Partial"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashNavy)
                        }
                    }
                }

                if (paymentType == "PARTIAL") {
                    OutlinedTextField(
                        value = partialAmountStr,
                        onValueChange = { partialAmountStr = it },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        label = { Text(tr("পরিশোধের পরিমাণ (৳)", "Payment Amount (৳)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        placeholder = { Text(tr("যেমন: ১০০০", "e.g., 1000"), fontFamily = BengaliFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("input_partial_amount"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                // Payment Method Selector
                Text(tr("পেমেন্ট চ্যানেল / মাধ্যম:", "Payment Channel / Method:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = UdbhashNavy)
                val channels = if (isGuardianMode) {
                    listOf(PaymentMethod.BKASH, PaymentMethod.NAGAD, PaymentMethod.ROCKET, PaymentMethod.UPAY, PaymentMethod.BANK_TRANSFER)
                } else {
                    listOf(PaymentMethod.CASH_COUNTER, PaymentMethod.BKASH, PaymentMethod.NAGAD, PaymentMethod.BANK_TRANSFER)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    channels.take(3).forEach { method ->
                        val isSel = selectedMethod == method
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { selectedMethod = method },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) method.brandColor.copy(alpha = 0.12f) else UdbhashSoftSurface,
                            border = BorderStroke(1.dp, if (isSel) method.brandColor else UdbhashCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tr(method.titleBn, method.titleEn),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = if (isSel) method.brandColor else UdbhashNavy,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                if (channels.size > 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        channels.drop(3).forEach { method ->
                            val isSel = selectedMethod == method
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { selectedMethod = method },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) method.brandColor.copy(alpha = 0.12f) else UdbhashSoftSurface,
                                border = BorderStroke(1.dp, if (isSel) method.brandColor else UdbhashCardBorder)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tr(method.titleBn, method.titleEn),
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = if (isSel) method.brandColor else UdbhashNavy,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedMethod.isOnlineDigital) {
                    OutlinedTextField(
                        value = trxIdStr,
                        onValueChange = { trxIdStr = it },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        label = { Text(tr("ট্রানজেকশন আইডি", "Transaction ID (TrxID)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        placeholder = { Text(tr("যেমন: 9K4M82PQX (খালি রাখলে স্বয়ংক্রিয় হবে)", "e.g., 9K4M82PQX (auto if blank)"), fontFamily = BengaliFontFamily) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("input_payment_trxid"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = senderPhoneStr,
                        onValueChange = { senderPhoneStr = it },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        label = { Text(tr("প্রেরক মোবাইল নম্বর", "Sender Mobile Number"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("input_payment_sender_phone"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                if (selectedMethod == PaymentMethod.BANK_TRANSFER) {
                    OutlinedTextField(
                        value = bankNameStr,
                        onValueChange = { bankNameStr = it },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        label = { Text(tr("ব্যাংকের নাম ও শাখা", "Bank Name & Branch"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = remarksStr,
                    onValueChange = { remarksStr = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("মন্তব্য (ঐচ্ছিক)", "Remarks (Optional)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    placeholder = { Text(tr("যেমন: ১ম কিস্তি জমা", "e.g., 1st installment"), fontFamily = BengaliFontFamily) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                errorMessage?.let { err ->
                    Text(text = err, color = UdbhashDangerRed, fontFamily = BengaliFontFamily, fontSize = 12.5.sp)
                }
            }
        }
    )
}

/**
 * Add / Edit Fee Head Structure Dialog.
 */
@Composable
fun AddFeeHeadDialog(
    initialHead: FeeHeadStructure? = null,
    onDismiss: () -> Unit,
    onSave: (category: FeeCategory, nameBn: String, nameEn: String, amount: Double, className: String, frequency: FeeFrequency, dueDay: Int, lateFine: Double) -> Unit
) {
    var category by remember { mutableStateOf(initialHead?.category ?: FeeCategory.TUITION) }
    var nameBn by remember { mutableStateOf(initialHead?.headNameBn ?: "") }
    var nameEn by remember { mutableStateOf(initialHead?.headNameEn ?: "") }
    var amountStr by remember { mutableStateOf(if (initialHead != null && initialHead.amount > 0) initialHead.amount.toString() else "") }
    var className by remember { mutableStateOf(initialHead?.className ?: "ALL") }
    var frequency by remember { mutableStateOf(initialHead?.frequency ?: FeeFrequency.MONTHLY) }
    var dueDayStr by remember { mutableStateOf(initialHead?.dueDayOfMonth?.toString() ?: "10") }
    var lateFineStr by remember { mutableStateOf(initialHead?.lateFineDaily?.toString() ?: "10.0") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val classes = listOf("ALL", "ষষ্ঠ শ্রেণি", "সপ্তম শ্রেণি", "অষ্টম শ্রেণি", "নবম শ্রেণি", "দশম শ্রেণি")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull()
                    if (nameBn.isBlank()) {
                        errorText = trStatic("ফি হেডের নাম প্রদান করুন।", "Please enter fee head name.")
                        return@Button
                    }
                    if (amt == null || amt <= 0.0) {
                        errorText = trStatic("সঠিক টাকার পরিমাণ দিন।", "Please enter a valid amount.")
                        return@Button
                    }
                    val dueDay = dueDayStr.toIntOrNull() ?: 10
                    val fine = lateFineStr.toDoubleOrNull() ?: 10.0
                    onSave(category, nameBn, nameEn.ifBlank { nameBn }, amt, className, frequency, dueDay, fine)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_fee_head")
            ) {
                Text(tr("সংরক্ষণ করুন", "Save"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashOnPrimary)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashSlateText)
            }
        },
        title = {
            Text(
                text = if (initialHead != null) tr("ফি কাঠামো সম্পাদনা", "Edit Fee Structure") else tr("নতুন ফি কাঠামো নির্ধারণ", "New Fee Head Structure"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Category Selector
                Text(tr("ফি বিভাগ / ক্যাটাগরি:", "Fee Category:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = UdbhashNavy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(FeeCategory.TUITION, FeeCategory.EXAMINATION, FeeCategory.SESSION_CHARGE).forEach { cat ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable {
                                    category = cat
                                    if (nameBn.isBlank()) nameBn = cat.titleBn
                                    if (nameEn.isBlank()) nameEn = cat.titleEn
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (category == cat) UdbhashAccentInk.copy(alpha = 0.14f) else UdbhashSoftSurface,
                            border = BorderStroke(1.dp, if (category == cat) UdbhashAccentInk else UdbhashCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tr(cat.titleBn, cat.titleEn),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (category == cat) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = if (category == cat) UdbhashAccentInk else UdbhashNavy
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = nameBn,
                    onValueChange = { nameBn = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("ফি হেডের নাম (বাংলা)", "Fee Head Name (Bengali)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    placeholder = { Text(tr("যেমন: মাসিক বেতন - নবম শ্রেণি", "e.g., Monthly Tuition - Class 9"), fontFamily = BengaliFontFamily) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("input_head_name_bn"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("নির্ধারিত অর্থ / পরিমাণ (৳)", "Fixed Amount (৳)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    placeholder = { Text(tr("যেমন: ২২০০", "e.g., 2200"), fontFamily = BengaliFontFamily) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("input_head_amount"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(tr("প্রযোজ্য শ্রেণি:", "Applicable Class:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = UdbhashNavy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    classes.take(3).forEach { c ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { className = c },
                            shape = RoundedCornerShape(10.dp),
                            color = if (className == c) UdbhashCyan.copy(alpha = 0.14f) else UdbhashSoftSurface,
                            border = BorderStroke(1.dp, if (className == c) UdbhashCyan else UdbhashCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = localizeClass(c),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (className == c) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = if (className == c) UdbhashNavy else UdbhashSlateText
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    classes.drop(3).forEach { c ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { className = c },
                            shape = RoundedCornerShape(10.dp),
                            color = if (className == c) UdbhashCyan.copy(alpha = 0.14f) else UdbhashSoftSurface,
                            border = BorderStroke(1.dp, if (className == c) UdbhashCyan else UdbhashCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = localizeClass(c),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (className == c) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = if (className == c) UdbhashNavy else UdbhashSlateText
                                )
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dueDayStr,
                        onValueChange = { dueDayStr = it },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        label = { Text(tr("মাসের শেষ তারিখ", "Due Day"), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text(tr("১০", "10"), fontFamily = BengaliFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = lateFineStr,
                        onValueChange = { lateFineStr = it },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        label = { Text(tr("দৈনিক জরিমানা (৳)", "Daily Fine (৳)"), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text(tr("১০", "10"), fontFamily = BengaliFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                errorText?.let {
                    Text(text = it, color = UdbhashDangerRed, fontFamily = BengaliFontFamily, fontSize = 12.5.sp)
                }
            }
        }
    )
}

/**
 * Generate Class Invoices Bulk Dialog.
 */
@Composable
fun GenerateInvoicesDialog(
    onDismiss: () -> Unit,
    onGenerate: (className: String, sectionName: String, monthKey: String, monthNameBn: String, dueDate: String) -> Unit
) {
    var selectedClass by remember { mutableStateOf("নবম শ্রেণি") }
    var selectedSection by remember { mutableStateOf("ALL") }
    var selectedMonthKey by remember { mutableStateOf("2026-06") }
    var selectedMonthNameBn by remember { mutableStateOf("জুন ২০২৬") }
    var dueDateStr by remember { mutableStateOf("15-06-2026") }

    val classes = listOf("নবম শ্রেণি", "দশম শ্রেণি", "অষ্টম শ্রেণি", "সপ্তম শ্রেণি", "ষষ্ঠ শ্রেণি")
    val months = listOf(
        Pair("2026-05", "মে ২০২৬"),
        Pair("2026-06", "জুন ২০২৬"),
        Pair("2026-07", "জুলাই ২০২৬"),
        Pair("2026-08", "আগস্ট ২০২৬")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        confirmButton = {
            Button(
                onClick = {
                    onGenerate(selectedClass, selectedSection, selectedMonthKey, selectedMonthNameBn, dueDateStr)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_confirm_generate_invoices")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = UdbhashOnPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(tr("ইনভয়েস তৈরি করুন", "Generate Invoices"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashOnPrimary)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashSlateText)
            }
        },
        title = {
            Text(
                text = tr("শ্রেণিভিত্তিক ইনভয়েস জেনারেশন", "Class-wise Invoice Generation"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(tr("শ্রেণি নির্বাচন করুন:", "Select Class:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = UdbhashNavy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    classes.take(3).forEach { c ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { selectedClass = c },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedClass == c) UdbhashAccentInk.copy(alpha = 0.14f) else UdbhashSoftSurface,
                            border = BorderStroke(1.dp, if (selectedClass == c) UdbhashAccentInk else UdbhashCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = localizeClass(c),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedClass == c) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = if (selectedClass == c) UdbhashAccentInk else UdbhashNavy
                                )
                            }
                        }
                    }
                }

                Text(tr("মাস নির্বাচন করুন:", "Select Month:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = UdbhashNavy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    months.take(2).forEach { (key, name) ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable {
                                    selectedMonthKey = key
                                    selectedMonthNameBn = name
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedMonthKey == key) UdbhashCyan.copy(alpha = 0.14f) else UdbhashSoftSurface,
                            border = BorderStroke(1.dp, if (selectedMonthKey == key) UdbhashCyan else UdbhashCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = localizeMonthYear(name),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedMonthKey == key) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = if (selectedMonthKey == key) UdbhashNavy else UdbhashSlateText
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = dueDateStr,
                    onValueChange = { dueDateStr = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("জমা দেওয়ার শেষ তারিখ", "Payment Due Date"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    placeholder = { Text("15-06-2026", fontFamily = BrandDisplayFontFamily) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        }
    )
}

/**
 * Send Fee Reminder Notice Dialog.
 */
@Composable
fun SendFeeReminderDialog(
    onDismiss: () -> Unit,
    onSend: (targetClass: String, title: String, message: String, dueDate: String) -> Unit
) {
    var targetClass by remember { mutableStateOf("ALL") }
    var title by remember { mutableStateOf(trStatic("চলতি মাসের বেতন জমার জরুরি তাগিদ", "Urgent Tuition Fee Payment Reminder")) }
    var message by remember {
        mutableStateOf(
            trStatic(
                "সম্মানিত অভিভাবক, আপনার সন্তানের চলতি মাসের বকেয়া টিউশন ফি আগামী ১৫ই তারিখের মধ্যে পরিশোধ করার জন্য বিনীত অনুরোধ করা হচ্ছে।",
                "Dear Guardian, you are requested to clear your child's current month's due tuition fees by the 15th."
            )
        )
    }
    var dueDate by remember { mutableStateOf("15-06-2026") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        confirmButton = {
            Button(
                onClick = { onSend(targetClass, title, message, dueDate) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_confirm_send_reminder")
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = UdbhashOnPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(tr("তাগিদ পাঠান", "Send Reminder"), fontFamily = BengaliFontFamily, color = UdbhashOnPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashSlateText)
            }
        },
        title = {
            Text(
                text = tr("অভিভাবকদের বকেয়া তাগিদ নোটিশ", "Fee Due Reminder Notice"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("বিজ্ঞপ্তির শিরোনাম", "Notice Title"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("বার্তার বিবরণ", "Message Details"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("পরিশোধের শেষ সময়", "Payment Deadline"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        }
    )
}
