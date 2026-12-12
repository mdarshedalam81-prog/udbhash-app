package com.example.ui.fee

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.model.FeeInvoice
import com.example.model.PaymentTransaction
import com.example.ui.theme.isCurrentLocaleBengali
import com.example.ui.theme.localizeClassStatic
import com.example.ui.theme.localizeSectionStatic
import com.example.ui.theme.trStatic
import java.util.Locale

object FeeReceiptPrintHelper {

    fun generateReceiptHtml(receipt: PaymentTransaction, invoice: FeeInvoice? = null): String {
        val isBn = isCurrentLocaleBengali()
        val langTag = if (isBn) "bn" else "en"
        val schoolTitle = trStatic("উজানগ্রাম মাধ্যমিক বিদ্যালয়", "Ujangram Secondary School")
        val schoolSub1 = trStatic("উদ্ভাস স্মার্ট এডুকেশন প্ল্যাটফর্ম • EIIN: ১৩৪৫৬২", "Powered by UDBHASH Smart Education • EIIN: 134562")
        val schoolSub2 = trStatic("উজানগ্রাম, কুষ্টিয়া • ডিজিটাল ক্যাম্পাস পোর্টাল", "Ujangram, Kushtia • Digital Campus Portal")
        val badgeText = trStatic("ডিজিটাল মানি রিসিট", "DIGITAL MONEY RECEIPT")
        val lblReceiptNo = trStatic("রিসিট নম্বর", "Receipt No")
        val lblDateTime = trStatic("তারিখ ও সময়", "Date & Time")
        val lblStudent = trStatic("শিক্ষার্থীর নাম ও আইডি", "Student Name & ID")
        val lblClass = trStatic("শ্রেণি, শাখা ও রোল", "Class, Section & Roll")
        val lblRoll = trStatic("রোল:", "Roll:")
        val thDesc = trStatic("বিবরণ", "Description")
        val thChannel = trStatic("মাধ্যম", "Channel")
        val thTrx = trStatic("ট্রানজেকশন আইডি", "Transaction ID")
        val thAmount = trStatic("পরিশোধিত অর্থ", "Amount Paid")
        val defaultDesc = trStatic("শিক্ষার্থীদের টিউশন ও নির্ধারিত ফি আদায়", "Student tuition and scheduled fee collection")
        val methodLabel = if (isBn) receipt.paymentMethod.titleBn else receipt.paymentMethod.titleEn
        val lblTotalPaid = trStatic("মোট জমা গৃহীত:", "Total Amount Paid:")
        val lblCollector = trStatic("পেমেন্ট সংগ্রহকারী:", "Collected By:")
        val lblBalance = trStatic("অবশিষ্ট বকেয়া:", "Remaining Balance:")
        val sealVerified = trStatic("✓ যাচাইকৃত ও পরিশোধিত<br>উজানগ্রাম মাধ্যমিক বিদ্যালয় (উদ্ভাস)", "✓ VERIFIED & PAID<br>Ujangram Secondary School (UDBHASH)")
        val signText = trStatic("অনুমোদিত হিসাবরক্ষক স্বাক্ষর", "Authorized Signatory")
        val footerNote = trStatic(
            "* এটি একটি সিস্টেম জেনারেটেড ডিজিটাল মানি রিসিট। কোনো হস্তাক্ষরের প্রয়োজন নেই। সংরক্ষণ করুন।<br>উজানগ্রাম মাধ্যমিক বিদ্যালয় • উদ্ভাস স্মার্ট এডুকেশন প্ল্যাটফর্ম",
            "* This is a system-generated digital money receipt. No physical signature required.<br>Ujangram Secondary School • Powered by UDBHASH Smart Education Platform"
        )
        return """
            <!DOCTYPE html>
            <html lang="$langTag">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Money Receipt - ${receipt.receiptNumber}</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        margin: 0;
                        padding: 20px;
                        color: #0A192F;
                        background: #FFFFFF;
                    }
                    .receipt-card {
                        max-width: 650px;
                        margin: 0 auto;
                        border: 2px solid #1E88E5;
                        border-radius: 12px;
                        padding: 24px;
                        box-shadow: 0 4px 12px rgba(0,0,0,0.06);
                    }
                    .header {
                        text-align: center;
                        border-bottom: 2px dashed #CBD5E1;
                        padding-bottom: 16px;
                        margin-bottom: 20px;
                    }
                    .school-title {
                        font-size: 24px;
                        font-weight: 800;
                        color: #0A192F;
                        margin: 0;
                    }
                    .school-sub {
                        font-size: 13px;
                        color: #64748B;
                        margin-top: 4px;
                    }
                    .receipt-badge {
                        display: inline-block;
                        background: #1E88E5;
                        color: #FFFFFF;
                        font-weight: bold;
                        font-size: 13px;
                        padding: 6px 16px;
                        border-radius: 20px;
                        margin-top: 12px;
                        text-transform: uppercase;
                        letter-spacing: 0.5px;
                    }
                    .meta-grid {
                        display: grid;
                        grid-template-columns: 1fr 1fr;
                        gap: 12px;
                        margin-bottom: 20px;
                        font-size: 13px;
                    }
                    .meta-item {
                        background: #F5F9FF;
                        padding: 10px 14px;
                        border-radius: 8px;
                        border: 1px solid #E2EBF6;
                    }
                    .meta-item strong {
                        color: #1E88E5;
                        display: block;
                        font-size: 11px;
                        text-transform: uppercase;
                    }
                    table {
                        width: 100%;
                        border-collapse: collapse;
                        margin: 16px 0;
                        font-size: 13px;
                    }
                    th {
                        background: #0A192F;
                        color: #FFFFFF;
                        padding: 10px;
                        text-align: left;
                    }
                    td {
                        padding: 10px;
                        border-bottom: 1px solid #E2EBF6;
                    }
                    .amount-column {
                        text-align: right;
                        font-weight: bold;
                    }
                    .summary-box {
                        margin-top: 16px;
                        border-top: 2px solid #0A192F;
                        padding-top: 12px;
                    }
                    .summary-row {
                        display: flex;
                        justify-content: space-between;
                        padding: 4px 0;
                        font-size: 14px;
                    }
                    .grand-total {
                        font-size: 17px;
                        font-weight: 900;
                        color: #059669;
                        border-top: 1px solid #CBD5E1;
                        padding-top: 8px;
                        margin-top: 8px;
                    }
                    .seal-area {
                        margin-top: 32px;
                        display: flex;
                        justify-content: space-between;
                        align-items: flex-end;
                        padding-top: 20px;
                    }
                    .signature-box {
                        text-align: center;
                        font-size: 12px;
                        color: #475569;
                    }
                    .signature-line {
                        width: 160px;
                        border-top: 1px solid #0A192F;
                        margin-bottom: 4px;
                    }
                    .seal-stamp {
                        border: 2px solid #059669;
                        color: #059669;
                        padding: 8px 14px;
                        border-radius: 8px;
                        font-size: 12px;
                        font-weight: bold;
                        text-align: center;
                        transform: rotate(-5deg);
                    }
                    .footer-note {
                        text-align: center;
                        font-size: 11px;
                        color: #94A3B8;
                        margin-top: 24px;
                        border-top: 1px dashed #E2EBF6;
                        padding-top: 12px;
                    }
                </style>
            </head>
            <body>
                <div class="receipt-card">
                    <div class="header">
                        <h1 class="school-title">$schoolTitle</h1>
                        <div class="school-sub">$schoolSub1</div>
                        <div class="school-sub">$schoolSub2</div>
                        <div class="receipt-badge">$badgeText</div>
                    </div>

                    <div class="meta-grid">
                        <div class="meta-item">
                            <strong>$lblReceiptNo</strong>
                            ${receipt.receiptNumber}
                        </div>
                        <div class="meta-item">
                            <strong>$lblDateTime</strong>
                            ${receipt.formattedDate}
                        </div>
                        <div class="meta-item">
                            <strong>$lblStudent</strong>
                            ${receipt.studentName} (${receipt.studentId})
                        </div>
                        <div class="meta-item">
                            <strong>$lblClass</strong>
                            ${localizeClassStatic(receipt.className)} • ${localizeSectionStatic(receipt.sectionName)} • $lblRoll ${receipt.studentRoll}
                        </div>
                    </div>

                    <table>
                        <thead>
                            <tr>
                                <th>$thDesc</th>
                                <th>$thChannel</th>
                                <th>$thTrx</th>
                                <th class="amount-column">$thAmount</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>${receipt.remarks.ifBlank { defaultDesc }}</td>
                                <td>$methodLabel</td>
                                <td><code>${receipt.transactionId}</code></td>
                                <td class="amount-column">৳${String.format(Locale.US, "%,.2f", receipt.amountPaid)}</td>
                            </tr>
                        </tbody>
                    </table>

                    <div class="summary-box">
                        <div class="summary-row">
                            <span>$lblTotalPaid</span>
                            <strong>৳${String.format(Locale.US, "%,.2f", receipt.amountPaid)}</strong>
                        </div>
                        <div class="summary-row">
                            <span>$lblCollector</span>
                            <span>${receipt.collectedBy}</span>
                        </div>
                        <div class="summary-row grand-total">
                            <span>$lblBalance</span>
                            <span>৳${String.format(Locale.US, "%,.2f", receipt.remainingDueAfterPayment)}</span>
                        </div>
                    </div>

                    <div class="seal-area">
                        <div class="seal-stamp">
                            $sealVerified
                        </div>
                        <div class="signature-box">
                            <div class="signature-line"></div>
                            $signText
                        </div>
                    </div>

                    <div class="footer-note">
                        $footerNote
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    fun printReceipt(context: Context, receipt: PaymentTransaction, invoice: FeeInvoice? = null) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            shareReceiptText(context, receipt)
            return
        }

        val htmlContent = generateReceiptHtml(receipt, invoice)
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                val printAdapter = webView.createPrintDocumentAdapter("Receipt_${receipt.receiptNumber}")
                printManager.print(
                    "Money_Receipt_${receipt.receiptNumber}",
                    printAdapter,
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                        .build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }

    fun shareReceiptText(context: Context, receipt: PaymentTransaction) {
        val methodLabel = trStatic(receipt.paymentMethod.titleBn, receipt.paymentMethod.titleEn)
        val shareText = if (isCurrentLocaleBengali()) {
            """
            ══════════════════════════════════
            উজানগ্রাম মাধ্যমিক বিদ্যালয়
            ডিজিটাল মানি রিসিট
            ══════════════════════════════════
            রিসিট নম্বর: ${receipt.receiptNumber}
            তারিখ: ${receipt.formattedDate}
            শিক্ষার্থী: ${receipt.studentName} (${receipt.studentId})
            শ্রেণি: ${receipt.className} | রোল: ${receipt.studentRoll} | শাখা: ${receipt.sectionName}
            ──────────────────────────────────
            জমা গৃহীত: ৳${String.format(Locale.US, "%,.2f", receipt.amountPaid)}
            পেমেন্ট মাধ্যম: $methodLabel
            ট্রানজেকশন আইডি: ${receipt.transactionId}
            সংগ্রহকারী: ${receipt.collectedBy}
            অবশিষ্ট বকেয়া: ৳${String.format(Locale.US, "%,.2f", receipt.remainingDueAfterPayment)}
            বিবরণ: ${receipt.remarks}
            ══════════════════════════════════
            স্ট্যাটাস: পরিশোধিত ও যাচাইকৃত
            উদ্ভাস স্মার্ট স্কুল ম্যানেজমেন্ট সিস্টেম
            """.trimIndent()
        } else {
            """
            ══════════════════════════════════
            Ujangram Secondary School
            Digital Money Receipt
            ══════════════════════════════════
            Receipt No: ${receipt.receiptNumber}
            Date: ${receipt.formattedDate}
            Student: ${receipt.studentName} (${receipt.studentId})
            Class: ${localizeClassStatic(receipt.className)} | Roll: ${receipt.studentRoll} | Section: ${localizeSectionStatic(receipt.sectionName)}
            ──────────────────────────────────
            Amount Paid: ৳${String.format(Locale.US, "%,.2f", receipt.amountPaid)}
            Payment Method: $methodLabel
            Transaction ID: ${receipt.transactionId}
            Collected By: ${receipt.collectedBy}
            Remaining Due: ৳${String.format(Locale.US, "%,.2f", receipt.remainingDueAfterPayment)}
            Remarks: ${receipt.remarks}
            ══════════════════════════════════
            Status: VERIFIED & PAID
            Powered by UDBHASH Smart School Management System
            """.trimIndent()
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, trStatic("মানি রিসিট: ${receipt.receiptNumber}", "Money Receipt: ${receipt.receiptNumber}"))
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, trStatic("মানি রিসিট শেয়ার করুন", "Share Money Receipt")))
    }
}
