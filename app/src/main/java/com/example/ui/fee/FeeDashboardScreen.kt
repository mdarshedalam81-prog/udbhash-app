package com.example.ui.fee

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.tr
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import kotlinx.coroutines.delay

@Composable
fun FeeDashboardScreen(
    userRole: UserRole,
    profile: SchoolUserProfile,
    viewModel: FeeViewModel? = null,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val resolvedViewModel = viewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fee_dashboard_${userRole.name}_${profile.userId}",
        factory = FeeViewModel.Factory.forContext(
            context = context,
            userRole = userRole,
            profile = profile
        )
    )

    val uiState by resolvedViewModel.uiState.collectAsState()

    LaunchedEffect(initialTab) {
        if (initialTab != 0) {
            resolvedViewModel.setTab(initialTab)
        }
    }

    // Auto-clear message banner after 4 seconds
    LaunchedEffect(uiState.userMessage) {
        if (uiState.userMessage != null) {
            delay(4000)
            resolvedViewModel.clearMessage()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .testTag("fee_dashboard_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Notification Message Banner
            AnimatedVisibility(
                visible = uiState.userMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                uiState.userMessage?.let { msg ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = if (uiState.isSuccessMessage) UdbhashSuccessBg else UdbhashDangerBg,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (uiState.isSuccessMessage) UdbhashSuccessGreen else UdbhashDangerRed
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (uiState.isSuccessMessage) UdbhashSuccessGreen else UdbhashDangerRed,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = msg,
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.5.sp,
                                color = if (uiState.isSuccessMessage) UdbhashSuccessGreen else UdbhashDangerRed,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { resolvedViewModel.clearMessage() }) {
                                Icon(Icons.Rounded.Close, contentDescription = tr("বন্ধ করুন", "Close"), tint = UdbhashSlateText)
                            }
                        }
                    }
                }
            }

            // Role-based Layout
            when (userRole) {
                UserRole.GUARDIAN -> {
                    GuardianStudentFeePortalScreen(
                        viewModel = resolvedViewModel,
                        modifier = Modifier.weight(1f)
                    )
                }

                UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.STAFF -> {
                    Column(modifier = Modifier.weight(1f)) {
                        val tabTitles = listOf(
                            Triple(tr("ইনভয়েস ও আদায়", "Invoices & Collection"), Icons.Rounded.ReceiptLong, 0),
                            Triple(tr("ফি কাঠামো", "Fee Structure"), Icons.Rounded.Category, 1),
                            Triple(tr("ছাড় ও বৃত্তি", "Waivers & Grants"), Icons.Rounded.CardGiftcard, 2),
                            Triple(tr("আর্থিক রিপোর্ট", "Financial Reports"), Icons.Rounded.BarChart, 3)
                        )

                        ScrollableTabRow(
                            selectedTabIndex = uiState.activeTab,
                            containerColor = UdbhashPureWhite,
                            contentColor = UdbhashAccentInk,
                            edgePadding = 16.dp,
                            indicator = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.activeTab]),
                                    color = UdbhashAccentInk
                                )
                            }
                        ) {
                            tabTitles.forEach { (title, icon, index) ->
                                val isSelected = uiState.activeTab == index
                                Tab(
                                    selected = isSelected,
                                    onClick = { resolvedViewModel.setTab(index) },
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (isSelected) UdbhashAccentInk else UdbhashSlateText,
                                                modifier = Modifier
                                                    .padding(end = 6.dp)
                                                    .size(18.dp)
                                            )
                                            Text(
                                                text = title,
                                                fontFamily = BengaliFontFamily,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.5.sp,
                                                color = if (isSelected) UdbhashAccentInk else UdbhashSlateText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("fee_tab_$index")
                                )
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (uiState.activeTab) {
                                0 -> FeeInvoiceManagementScreen(viewModel = resolvedViewModel)
                                1 -> FeeStructureScreen(viewModel = resolvedViewModel)
                                2 -> FeeWaiverScreen(viewModel = resolvedViewModel)
                                3 -> FeeFinancialAnalyticsScreen(viewModel = resolvedViewModel)
                                else -> FeeInvoiceManagementScreen(viewModel = resolvedViewModel)
                            }
                        }
                    }
                }

                UserRole.CLASS_TEACHER,
                UserRole.SUBJECT_TEACHER,
                UserRole.SMC_MEMBER,
                UserRole.EDUCATION_ENTHUSIAST -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp)
                            .testTag("fee_access_restricted"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr(
                                "আর্থিক ও ফি ব্যবস্থাপনা শুধুমাত্র অ্যাডমিন, প্রধান শিক্ষক, হিসাবরক্ষণ স্টাফ এবং অভিভাবকদের জন্য প্রযোজ্য।",
                                "Fee management is accessible to Admins, Head Teachers, Accounts Staff, and Guardians only."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 14.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }
        }

        // Host Dialogs
        uiState.selectedInvoiceForPayment?.let { inv ->
            PaymentCollectionDialog(
                invoice = inv,
                isGuardianMode = userRole == UserRole.GUARDIAN,
                onDismiss = { resolvedViewModel.selectInvoiceForPayment(null) },
                onConfirmPayment = { amt, method, trxId, senderPhone, bank, remarks ->
                    resolvedViewModel.processPayment(
                        invoice = inv,
                        amount = amt,
                        paymentMethod = method,
                        trxId = trxId,
                        senderNumber = senderPhone,
                        bankName = bank,
                        remarks = remarks
                    )
                }
            )
        }

        uiState.selectedReceiptForView?.let { receipt ->
            DigitalMoneyReceiptDialog(
                receipt = receipt,
                invoice = uiState.invoices.find { it.invoiceId == receipt.invoiceId },
                onDismiss = { resolvedViewModel.selectReceiptForView(null) }
            )
        }
    }
}
