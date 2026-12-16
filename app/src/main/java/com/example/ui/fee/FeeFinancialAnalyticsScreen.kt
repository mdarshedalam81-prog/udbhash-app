package com.example.ui.fee

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.localizeClass
import com.example.ui.theme.tr
import java.util.Locale

@Composable
fun FeeFinancialAnalyticsScreen(
    viewModel: FeeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.value
    val analytics = uiState.analytics

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("fee_financial_analytics_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Title
        item {
            Column {
                Text(
                    text = tr("আর্থিক অডিট ও ফি আদায় বিশ্লেষণ", "Financial Audit & Fee Analytics"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = tr("দৈনিক, মাসিক ও হেড-ভিত্তিক আর্থিক প্রতিবেদন ও পরিসংখ্যান", "Daily, monthly and head-wise financial reports & insights"),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
            }
        }

        // Collection Rate Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = UdbhashBrandDark,
                border = BorderStroke(1.dp, UdbhashBrandDivider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = tr("সার্বিক আদায় হার", "Overall Collection Rate"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashCyanBright
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.1f", analytics.collectionPercentage)}%",
                                fontFamily = BrandDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = UdbhashWhiteText
                            )
                        }
                        Icon(
                            Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = UdbhashCyanBright,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (analytics.collectionPercentage / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = UdbhashCyanBright,
                        trackColor = UdbhashBrandDivider
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${tr("মোট ধার্য:", "Total Billed:")} ৳${String.format(Locale.US, "%,.0f", analytics.totalExpected)}",
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashWhiteText.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "${tr("মোট আদায়:", "Total Collected:")} ৳${String.format(Locale.US, "%,.0f", analytics.totalCollected)}",
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashCyanBright
                        )
                    }
                }
            }
        }

        // 4 Key Metric Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnalyticsMetricCard(
                        title = tr("বকেয়া ফি", "Outstanding Due"),
                        value = "৳${String.format(Locale.US, "%,.0f", analytics.totalOutstandingDue)}",
                        sub = tr("${analytics.overdueInvoicesCount} টি ইনভয়েস বকেয়া", "${analytics.overdueInvoicesCount} invoices overdue"),
                        accentColor = UdbhashDangerRed,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMetricCard(
                        title = tr("অনুমোদিত ছাড়", "Approved Waivers"),
                        value = "৳${String.format(Locale.US, "%,.0f", analytics.totalWaiversGranted)}",
                        sub = tr("বৃত্তি ও বিশেষ সুবিধা", "Scholarships & concessions"),
                        accentColor = UdbhashCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnalyticsMetricCard(
                        title = tr("পরিশোধিত ইনভয়েস", "Paid Invoices"),
                        value = tr("${analytics.paidInvoicesCount} টি", "${analytics.paidInvoicesCount}"),
                        sub = tr("মোট ${analytics.totalInvoicesCount} টির মধ্যে", "Out of ${analytics.totalInvoicesCount} total"),
                        accentColor = UdbhashSuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMetricCard(
                        title = tr("বিলম্ব ফি আদায়", "Late Fines Collected"),
                        value = "৳${String.format(Locale.US, "%,.0f", analytics.totalLateFinesCollected)}",
                        sub = tr("মেয়াদোত্তীর্ণ জরিমানা", "Overdue late charges"),
                        accentColor = UdbhashWarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Head-wise Collection Breakdown
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.PieChart, contentDescription = null, tint = UdbhashAccentInk)
                        Text(
                            text = tr("হেড-ভিত্তিক রাজস্ব বিভাজন", "Head-wise Revenue Breakdown"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                    }

                    HorizontalDivider(color = UdbhashCardBorder)

                    if (analytics.headWiseCollection.isEmpty()) {
                        Text(tr("কোনো হেড-ভিত্তিক তথ্য এখনও নেই।", "No head-wise data available yet."), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    } else {
                        analytics.headWiseCollection.forEach { (headName, amount) ->
                            val resolvedHeadName = uiState.invoices.flatMap { it.items }
                                .firstOrNull { it.headNameBn == headName || it.headNameEn == headName }
                                ?.localizedHeadName() ?: headName
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(resolvedHeadName, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashNavy)
                                    Text("৳${String.format(Locale.US, "%,.0f", amount)}", fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = UdbhashNavy)
                                }
                                val max = analytics.totalExpected.coerceAtLeast(1.0)
                                LinearProgressIndicator(
                                    progress = { (amount / max).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = UdbhashAccentInk,
                                    trackColor = UdbhashSoftSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Class-wise Collection Summary Table
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.BarChart, contentDescription = null, tint = UdbhashNavy)
                        Text(
                            text = tr("শ্রেণিভিত্তিক আদায় ও বকেয়া পর্যালোচনা", "Class-wise Collection & Due Summary"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                    }

                    HorizontalDivider(color = UdbhashCardBorder)

                    analytics.classWiseSummary.forEach { cls ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(localizeClass(cls.className), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = UdbhashNavy)
                                Text(
                                    tr(
                                        "আদায়: ৳${String.format(Locale.US, "%,.0f", cls.totalCollected)} / বকেয়া: ৳${String.format(Locale.US, "%,.0f", cls.totalDue)}",
                                        "Collected: ৳${String.format(Locale.US, "%,.0f", cls.totalCollected)} / Due: ৳${String.format(Locale.US, "%,.0f", cls.totalDue)}"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (cls.collectionRate >= 80) UdbhashSuccessBg else UdbhashDangerBg,
                                border = BorderStroke(1.dp, if (cls.collectionRate >= 80) UdbhashSuccessGreen else UdbhashDangerRed)
                            ) {
                                Text(
                                    text = "${String.format(Locale.US, "%.0f", cls.collectionRate)}% ${tr("আদায়", "Collected")}",
                                    fontFamily = BrandDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (cls.collectionRate >= 80) UdbhashSuccessGreen else UdbhashDangerRed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Digital Money Receipts
        item {
            Text(
                text = tr("সাম্প্রতিক মানি রিসিট ও ট্রানজেকশন হিস্ট্রি", "Recent Money Receipts & Transactions"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = UdbhashNavy
            )
        }

        items(uiState.transactions.take(5)) { tx ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_card_${tx.receiptNumber}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tx.receiptNumber, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = UdbhashNavy)
                        Text("${tx.studentName} (${localizeClass(tx.className)}) • ${tr(tx.paymentMethod.titleBn, tx.paymentMethod.titleEn)}", fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                        Text(tx.formattedDate, fontFamily = BrandDisplayFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("৳${String.format(Locale.US, "%,.0f", tx.amountPaid)}", fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = UdbhashSuccessGreen)
                        OutlinedButton(
                            onClick = { viewModel.selectReceiptForView(tx) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, UdbhashAccentInk),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_view_tx_${tx.receiptNumber}")
                        ) {
                            Text(tr("রিসিট", "Receipt"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = UdbhashAccentInk)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMetricCard(
    title: String,
    value: String,
    sub: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
            Text(text = value, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = accentColor)
            Text(text = sub, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
        }
    }
}
