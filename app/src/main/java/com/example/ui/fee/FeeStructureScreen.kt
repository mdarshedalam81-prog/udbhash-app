package com.example.ui.fee

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.model.FeeHeadStructure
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
import com.example.ui.theme.localizeClass
import com.example.ui.theme.tr
import java.util.Locale

@Composable
fun FeeStructureScreen(
    viewModel: FeeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.value
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedHeadForEdit by remember { mutableStateOf<FeeHeadStructure?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("fee_structure_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header & Add Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = tr("ফি কাঠামো ও ফি হেড তালিকা", "Fee Structure & Heads"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "শ্রেণিভিত্তিক মাসিক বেতন, সেশন চার্জ ও অন্যান্য ফি",
                            "Class-wise monthly tuition, session charges, and other fees"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
                Button(
                    onClick = {
                        selectedHeadForEdit = null
                        showAddDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_add_fee_structure")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = UdbhashOnPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tr("নতুন ফি হেড", "Add Fee Head"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, color = UdbhashOnPrimary, fontSize = 12.5.sp)
                }
            }
        }

        // Info Banner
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
                    Icon(Icons.Rounded.Category, contentDescription = null, tint = UdbhashAccentInk)
                    Text(
                        text = tr(
                            "এখানে নির্ধারিত ফি কাঠামোর ওপর ভিত্তি করে প্রতি মাসের নির্ধারিত তারিখে শিক্ষার্থীদের ইনভয়েস স্বয়ংক্রিয়ভাবে তৈরি হবে।",
                            "Student monthly invoices are automatically generated based on these configured fee structures."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashNavy
                    )
                }
            }
        }

        // List of Fee Structures
        items(uiState.structures, key = { it.id }) { head ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fee_head_${head.id}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = head.localizedHeadName(),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = "${tr(head.category.titleBn, head.category.titleEn)} (${tr(head.frequency.titleBn, head.frequency.titleEn)})",
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashAccentInk
                            )
                        }
                        Text(
                            text = "৳${String.format(Locale.US, "%,.0f", head.amount)}",
                            fontFamily = BrandDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = UdbhashNavy
                        )
                    }

                    HorizontalDivider(color = UdbhashCardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = tr(
                                    "প্রযোজ্য শ্রেণি: ${if (head.className == "ALL") "সকল শ্রেণি" else localizeClass(head.className)}",
                                    "Applicable Class: ${localizeClass(head.className)}"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                            Text(
                                text = tr(
                                    "জমার শেষ দিন: প্রতি মাসের ${head.dueDayOfMonth} তারিখ • বিলম্ব ফি: ৳${head.lateFineDaily}/দিন",
                                    "Due Day: ${head.dueDayOfMonth}th of month • Late Fine: ৳${head.lateFineDaily}/day"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }

                        Row {
                            IconButton(
                                onClick = {
                                    selectedHeadForEdit = head
                                    showAddDialog = true
                                },
                                modifier = Modifier.testTag("btn_edit_head_${head.id}")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = tr("সম্পাদনা", "Edit"), tint = UdbhashAccentInk, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { viewModel.deleteFeeStructure(head.id) },
                                modifier = Modifier.testTag("btn_delete_head_${head.id}")
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("মুছুন", "Delete"), tint = UdbhashDangerRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFeeHeadDialog(
            initialHead = selectedHeadForEdit,
            onDismiss = { showAddDialog = false },
            onSave = { cat, nameBn, nameEn, amt, cls, freq, due, fine ->
                showAddDialog = false
                viewModel.saveFeeStructure(
                    id = selectedHeadForEdit?.id ?: "",
                    category = cat,
                    headNameBn = nameBn,
                    headNameEn = nameEn,
                    amount = amt,
                    className = cls,
                    frequency = freq,
                    dueDay = due,
                    lateFine = fine
                )
            }
        )
    }
}
