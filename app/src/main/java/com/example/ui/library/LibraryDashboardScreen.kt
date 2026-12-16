package com.example.ui.library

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.tr

@Composable
fun LibraryDashboardScreen(
    viewModel: LibraryViewModel,
    modifier: Modifier = Modifier
) {
    val summary by viewModel.dashboardSummary.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = tr("ডিজিটাল লাইব্রেরি ড্যাশবোর্ড", "Digital Library Dashboard"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                color = UdbhashNavy,
                modifier = Modifier.testTag("lib_dashboard_title")
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tr("উদ্ভাস স্মার্ট লাইব্রেরি ও রিসোর্স সেন্টার", "Udbhash Smart Library & Resource Center"),
                fontFamily = BengaliFontFamily,
                fontSize = 13.5.sp,
                color = UdbhashSlateText
            )
        }

        // Metrics Grid
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = tr("মোট বই", "Total Books"),
                        value = "${summary.totalBooks}",
                        subtitle = tr("স্টকে আছে: ${summary.availableBooks}", "In stock: ${summary.availableBooks}"),
                        icon = Icons.Rounded.LibraryBooks,
                        color = UdbhashAccentInk,
                        modifier = Modifier.weight(1f).testTag("card_total_books")
                    )
                    MetricCard(
                        title = tr("ইস্যুকৃত বই", "Issued Books"),
                        value = "${summary.issuedBooks}",
                        subtitle = tr("ফেরত বাকি: ${summary.pendingReturns}", "Pending return: ${summary.pendingReturns}"),
                        icon = Icons.Rounded.Book,
                        color = UdbhashNavy,
                        modifier = Modifier.weight(1f).testTag("card_issued_books")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = tr("মেয়াদোত্তীর্ণ", "Overdue"),
                        value = "${summary.overdueBooks}",
                        subtitle = tr("জরিমানা প্রযোজ্য", "Fine applicable"),
                        icon = Icons.Rounded.ErrorOutline,
                        color = UdbhashDangerRed,
                        modifier = Modifier.weight(1f).testTag("card_overdue_books")
                    )
                    MetricCard(
                        title = tr("সদস্যবৃন্দ", "Members"),
                        value = "${summary.totalMembers}",
                        subtitle = tr("শিক্ষার্থী ও শিক্ষক", "Students & Teachers"),
                        icon = Icons.Rounded.Groups,
                        color = UdbhashSuccessGreen,
                        modifier = Modifier.weight(1f).testTag("card_members")
                    )
                }
            }
        }

        item {
            Text(
                text = tr("সাম্প্রতিক লাইব্রেরি কার্যক্রম", "Recent Library Activities"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (summary.recentActivities.isEmpty()) {
            item {
                Text(
                    text = tr("কোনো সাম্প্রতিক কার্যক্রম নেই।", "No recent activities found."),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.5.sp,
                    color = UdbhashSlateText,
                    modifier = Modifier.padding(8.dp)
                )
            }
        } else {
            items(summary.recentActivities) { activity ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("activity_item_card"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = UdbhashCyan.copy(alpha = 0.2f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdded,
                                    contentDescription = null,
                                    tint = UdbhashNavy,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = activity,
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            color = UdbhashNavy,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = UdbhashSlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                )
                Surface(
                    shape = CircleShape,
                    color = color.copy(alpha = 0.15f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = UdbhashNavy
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = UdbhashAccentInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
