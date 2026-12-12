package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.FeeRepository
import com.example.data.UnconfiguredFeeRepository
import com.example.model.FeeCategory
import com.example.model.FeeFrequency
import com.example.model.FeeHeadStructure
import com.example.model.FeeInvoice
import com.example.model.InvoiceItem
import com.example.model.PaymentMethod
import com.example.model.PaymentStatus
import com.example.model.PaymentTransaction
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.fee.DigitalMoneyReceiptDialog
import com.example.ui.fee.FeeDashboardScreen
import com.example.ui.fee.FeeViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FeeRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testFeeInvoiceCalculationAndDues() {
        val items = listOf(
            InvoiceItem("H1", "মাসিক বেতন", "Tuition", FeeCategory.TUITION, 2000.0, 400.0, 0.0, 1600.0),
            InvoiceItem("H2", "ল্যাব ফি", "Lab Fee", FeeCategory.LABORATORY, 300.0, 0.0, 0.0, 300.0)
        )
        val subTotal = items.sumOf { it.amount }
        val totalDiscount = items.sumOf { it.waiverDiscount }
        val netPayable = items.sumOf { it.netPayable }

        assertEquals(2300.0, subTotal, 0.01)
        assertEquals(400.0, totalDiscount, 0.01)
        assertEquals(1900.0, netPayable, 0.01)

        val invoice = FeeInvoice(
            invoiceId = "INV-TEST-001",
            totalPayable = netPayable,
            paidAmount = 1000.0,
            dueAmount = 900.0,
            status = PaymentStatus.PARTIAL
        )

        assertEquals(900.0, invoice.dueAmount, 0.01)
        assertEquals(PaymentStatus.PARTIAL, invoice.status)
        assertTrue(invoice.isOverdue)
    }

    @Test
    fun testRecordPaymentFullAndPartial() = runBlocking {
        val repo: FeeRepository = UnconfiguredFeeRepository()

        // 1. Partial Payment
        val txPartial = PaymentTransaction(
            receiptNumber = "UDB-REC-TEST-01",
            invoiceId = "INV-2026-06-0042",
            studentId = "STU-2026-0042",
            studentName = "আরিয়ান আহমেদ",
            amountPaid = 1000.0,
            paymentMethod = PaymentMethod.BKASH,
            transactionId = "TRX998811",
            formattedDate = "08-06-2026, 10:00 AM"
        )
        val result1 = repo.recordPayment(txPartial)
        assertTrue(result1.isSuccess)
        val saved1 = result1.getOrNull()
        assertNotNull(saved1)
        assertEquals("UDB-REC-TEST-01", saved1?.receiptNumber)

        // 2. Full Payment
        val txFull = PaymentTransaction(
            receiptNumber = "UDB-REC-TEST-02",
            invoiceId = "INV-2026-06-0042",
            studentId = "STU-2026-0042",
            studentName = "আরিয়ান আহমেদ",
            amountPaid = 1210.0,
            paymentMethod = PaymentMethod.NAGAD,
            transactionId = "TRX998822",
            formattedDate = "08-06-2026, 11:00 AM"
        )
        val result2 = repo.recordPayment(txFull)
        assertTrue(result2.isSuccess)
        val saved2 = result2.getOrNull()
        assertNotNull(saved2)
        assertEquals(0.0, saved2?.remainingDueAfterPayment ?: -1.0, 0.01)
    }

    @Test
    fun testSchoolAdminFeeDashboardRendersAndSwitchesTabs() {
        val profile = SchoolUserProfile(
            userId = "admin_uid_001",
            fullName = "ড. আহমেদ কামাল",
            schoolCode = "SCH-DHK-001",
            role = UserRole.SCHOOL_ADMIN.name
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                FeeDashboardScreen(
                    userRole = UserRole.SCHOOL_ADMIN,
                    profile = profile
                )
            }
        }

        // Check tabs are rendered
        composeTestRule.onNodeWithTag("fee_tab_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("fee_tab_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("fee_tab_2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("fee_tab_3").assertIsDisplayed()

        // Switch to Fee Structure tab (Tab 1)
        composeTestRule.onNodeWithTag("fee_tab_1").performClick()
        composeTestRule.onNodeWithTag("fee_structure_screen").assertIsDisplayed()

        // Switch to Waivers tab (Tab 2)
        composeTestRule.onNodeWithTag("fee_tab_2").performClick()
        composeTestRule.onNodeWithTag("fee_waiver_screen").assertIsDisplayed()

        // Switch to Financial Reports tab (Tab 3)
        composeTestRule.onNodeWithTag("fee_tab_3").performClick()
        composeTestRule.onNodeWithTag("fee_financial_analytics_screen").assertIsDisplayed()
    }

    @Test
    fun testGuardianFeePortalRendersChildBills() {
        val profile = SchoolUserProfile(
            userId = "guardian_uid_001",
            fullName = "মোঃ রফিকুল আহমেদ",
            mobileNumber = "01712345678",
            schoolCode = "SCH-DHK-001",
            role = UserRole.GUARDIAN.name
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                FeeDashboardScreen(
                    userRole = UserRole.GUARDIAN,
                    profile = profile
                )
            }
        }

        // Guardian Portal should be displayed directly without Admin tabs
        composeTestRule.onNodeWithTag("guardian_student_fee_portal_screen").assertIsDisplayed()
    }

    @Test
    fun testDigitalMoneyReceiptDialogDisplaysCorrectData() {
        val sampleTx = PaymentTransaction(
            receiptNumber = "UDB-REC-2026-9812",
            invoiceId = "INV-2026-06-0042",
            studentId = "STU-2026-0042",
            studentName = "আরিয়ান আহমেদ",
            studentRoll = 4,
            className = "নবম শ্রেণি",
            sectionName = "শাখা ক",
            guardianMobile = "01712345678",
            amountPaid = 2210.0,
            paymentMethod = PaymentMethod.BKASH,
            transactionId = "9K4M82PQX",
            collectedBy = "bKash Online Gateway",
            formattedDate = "08-06-2026, 11:24 AM",
            remainingDueAfterPayment = 0.0
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                DigitalMoneyReceiptDialog(
                    receipt = sampleTx,
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithText("ডিজিটাল মানি রিসিট").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_share_receipt").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_print_receipt").assertIsDisplayed()
    }
}
