package com.example

import com.example.data.FeeRepository
import com.example.data.UnconfiguredFeeRepository
import com.example.model.FeeCategory
import com.example.model.FeeFrequency
import com.example.model.FeeHeadStructure
import com.example.model.FeeInvoice
import com.example.model.FeeReminder
import com.example.model.FeeWaiver
import com.example.model.InvoiceItem
import com.example.model.PaymentMethod
import com.example.model.PaymentStatus
import com.example.model.PaymentTransaction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeeUnitTest {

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
    fun testWaiversAndReminders() = runBlocking {
        val repo: FeeRepository = UnconfiguredFeeRepository()
        val initialWaivers = repo.observeWaivers("SCH-DHK-001").first()
        assertTrue(initialWaivers.isNotEmpty())

        val w = FeeWaiver(
            waiverId = "W-TEST-99",
            studentId = "STU-TEST",
            studentName = "রাকিব হাসান",
            className = "দশম শ্রেণি",
            titleBn = "মেধাবৃত্তি ৫০%",
            waiverType = "PERCENTAGE",
            waiverValue = 50.0
        )
        val res = repo.saveWaiver(w)
        assertTrue(res.isSuccess)

        val updated = repo.observeWaivers("SCH-DHK-001").first()
        assertTrue(updated.any { it.waiverId == "W-TEST-99" })

        // Reminders
        val rem = FeeReminder(
            id = "REM-TEST-1",
            title = "বকেয়া তাগিদ",
            message = "অনতিবিলম্বে পরিশোধ করুন"
        )
        val remRes = repo.sendFeeReminder(rem)
        assertTrue(remRes.isSuccess)
    }

    @Test
    fun testInvoiceGenerationForClass() = runBlocking {
        val repo: FeeRepository = UnconfiguredFeeRepository()
        val genResult = repo.generateInvoicesForClass(
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            className = "নবম শ্রেণি",
            sectionName = "ALL",
            monthKey = "2026-07",
            monthNameBn = "জুলাই ২০২৬",
            dueDate = "15-07-2026"
        )
        assertTrue(genResult.isSuccess)
        val count = genResult.getOrDefault(0)
        assertTrue(count >= 0)
    }
}
