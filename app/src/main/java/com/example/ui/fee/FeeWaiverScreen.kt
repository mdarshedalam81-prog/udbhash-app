package com.example.ui.fee

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FeeCategory
import com.example.model.FeeWaiver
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
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun FeeWaiverScreen(
    viewModel: FeeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.value
    var showAddWaiverDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("fee_waiver_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = tr("অনুমোদিত ফি ছাড় ও বৃত্তি", "Approved Fee Waivers & Scholarships"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr("মেধাবৃত্তি, সহোদর ছাড় ও বিশেষ আর্থিক সুবিধা", "Merit scholarships, sibling discounts & financial aid"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
                Button(
                    onClick = { showAddWaiverDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_add_waiver")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = UdbhashOnPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tr("ছাড় অনুমোদন", "Grant Waiver"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashOnPrimary, fontSize = 12.5.sp)
                }
            }
        }

        // Info Card
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = UdbhashSoftSurface,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = UdbhashCyan)
                    Text(
                        text = tr(
                            "অনুমোদিত ছাড়ের পরিমাণ ইনভয়েস তৈরির সময় স্বয়ংক্রিয়ভাবে প্রদেয় ফি থেকে বাদ দেওয়া হবে।",
                            "Approved waivers are automatically deducted from applicable fees during invoice generation."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashNavy
                    )
                }
            }
        }

        // Waivers List
        items(uiState.waivers, key = { it.waiverId }) { waiver ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("waiver_card_${waiver.waiverId}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = waiver.studentName,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = "${localizeClass(waiver.className)} • ${localizeSection(waiver.sectionName)} (${tr("আইডি", "ID")}: ${waiver.studentId})",
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = UdbhashCyan.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, UdbhashCyan)
                        ) {
                            Text(
                                text = if (waiver.waiverType == "PERCENTAGE") {
                                    tr("${waiver.waiverValue.toInt()}% ছাড়", "${waiver.waiverValue.toInt()}% Off")
                                } else {
                                    tr("৳${waiver.waiverValue.toInt()} ছাড়", "৳${waiver.waiverValue.toInt()} Off")
                                },
                                fontFamily = BrandDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = UdbhashCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = UdbhashCardBorder)

                    Text(
                        text = "${tr("বৃত্তির নাম:", "Scholarship:")} ${waiver.localizedTitle()}",
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = "${tr("অনুমোদনের কারণ:", "Reason:")} ${waiver.reason}",
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${tr("অনুমোদনকারী:", "Approved By:")} ${waiver.approvedBy}",
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashAccentInk,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.deleteWaiver(waiver.waiverId) },
                            modifier = Modifier.testTag("btn_delete_waiver_${waiver.waiverId}")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("মুছুন", "Delete"), tint = UdbhashDangerRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddWaiverDialog) {
        AddWaiverDialog(
            onDismiss = { showAddWaiverDialog = false },
            onSave = { sId, sName, cls, sec, title, type, valNum, cat, rsn ->
                showAddWaiverDialog = false
                viewModel.addWaiver(sId, sName, cls, sec, title, type, valNum, cat, rsn)
            }
        )
    }
}

@Composable
fun AddWaiverDialog(
    onDismiss: () -> Unit,
    onSave: (studentId: String, studentName: String, className: String, sectionName: String, titleBn: String, waiverType: String, value: Double, category: FeeCategory?, reason: String) -> Unit
) {
    var studentName by remember { mutableStateOf(trStatic("আরিয়ান আহমেদ", "Aryan Ahmed")) }
    var studentId by remember { mutableStateOf("STU-2026-0042") }
    var className by remember { mutableStateOf("নবম শ্রেণি") }
    var sectionName by remember { mutableStateOf("শাখা ক") }
    var titleBn by remember { mutableStateOf(trStatic("মেধাভিত্তিক বৃত্তি", "Merit Scholarship")) }
    var waiverType by remember { mutableStateOf("PERCENTAGE") } // PERCENTAGE or FIXED_AMOUNT
    var valueStr by remember { mutableStateOf("50") }
    var reason by remember { mutableStateOf(trStatic("শ্রেণি পরীক্ষায় সেরা ফলাফল করায় একাডেমিক কাউন্সিলের অনুমোদন।", "Approved by Academic Council for top class exam performance.")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        confirmButton = {
            Button(
                onClick = {
                    val num = valueStr.toDoubleOrNull() ?: 0.0
                    onSave(studentId, studentName, className, sectionName, titleBn, waiverType, num, FeeCategory.TUITION, reason)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_confirm_add_waiver")
            ) {
                Text(tr("অনুমোদন করুন", "Approve"), fontFamily = BengaliFontFamily, color = UdbhashOnPrimary, fontWeight = FontWeight.Bold)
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
                text = tr("ফি ছাড় / বৃত্তি অনুমোদন", "Approve Fee Waiver / Scholarship"),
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
                    value = studentName,
                    onValueChange = { studentName = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("শিক্ষার্থীর নাম", "Student Name"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = studentId,
                    onValueChange = { studentId = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("শিক্ষার্থী আইডি", "Student ID"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = titleBn,
                    onValueChange = { titleBn = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("ছাড়ের নাম / বৃত্তির ধরণ", "Waiver / Scholarship Name"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = valueStr,
                    onValueChange = { valueStr = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = {
                        Text(
                            if (waiverType == "PERCENTAGE") tr("ছাড়ের হার (%)", "Waiver Rate (%)") else tr("ছাড়ের অর্থ (৳)", "Waiver Amount (৳)"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    label = { Text(tr("অনুমোদনের কারণ / রেফারেন্স", "Approval Reason / Reference"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2
                )
            }
        }
    )
}
