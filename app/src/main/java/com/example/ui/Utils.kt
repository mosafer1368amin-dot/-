package com.example.ui

import android.content.Context
import android.content.Intent
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAdapterHelper
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.Invoice
import java.io.File
import java.text.DecimalFormat
import java.util.Locale

fun String.toPersianDigits(): String {
    var result = this
    val persianDigits = arrayOf("۰", "۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹")
    for (i in 0..9) {
        result = result.replace(i.toString(), persianDigits[i])
    }
    return result
}

fun String.formatQuantity(): String {
    val stripped = if (this.endsWith(".0")) this.substring(0, this.length - 2) else this
    return stripped.toPersianDigits()
}

fun Double.formatAmount(): String {
    val formatter = DecimalFormat("#,###")
    return formatter.format(this).toPersianDigits() + " تومان"
}

fun Double.formatAmountNoCurrency(): String {
    val formatter = DecimalFormat("#,###")
    return formatter.format(this).toPersianDigits()
}

fun convertToPersianWords(number: Long): String {
    if (number == 0L) return "صفر"
    
    val units = arrayOf("", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه")
    val teens = arrayOf("ده", "یازده", "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده")
    val tens = arrayOf("", "ده", "بیست", "سی", "چهل", "پنجاه", "شصت", "هفتاد", "هشتاد", "نود")
    val hundreds = arrayOf("", "صد", "دویست", "سیصد", "چهارصد", "پانصد", "ششصد", "هفتصد", "هشتصد", "نهصد")
    val steps = arrayOf("", "هزار", "میلیون", "میلیارد", "تریلیون")

    fun convertThreeDigits(n: Int): String {
        if (n == 0) return ""
        val res = ArrayList<String>()
        val h = n / 100
        val t = (n % 100) / 10
        val u = n % 10

        if (h > 0) res.add(hundreds[h])

        if (t == 1) {
            res.add(teens[u])
        } else {
            if (t > 1) res.add(tens[t])
            if (u > 0) res.add(units[u])
        }
        return res.joinToString(" و ")
    }

    var temp = number
    val groups = ArrayList<String>()
    var stepIdx = 0

    while (temp > 0) {
        val group = (temp % 1000).toInt()
        if (group > 0) {
            val groupText = convertThreeDigits(group)
            val stepText = steps[stepIdx]
            val combined = if (stepText.isNotEmpty()) "$groupText $stepText" else groupText
            groups.add(0, combined)
        }
        temp /= 1000
        stepIdx++
    }

    return groups.filter { it.isNotEmpty() }.joinToString(" و ")
}

private fun ensureStampFileInCache(context: Context): File? {
    return try {
        val stampFile = File(context.cacheDir, "stamp_mohammadreza.png")
        if (!stampFile.exists() || stampFile.length() == 0L) {
            context.resources.openRawResource(R.drawable.stamp_mohammadreza).use { input ->
                stampFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        stampFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun printInvoice(context: Context, invoice: Invoice, poem: PersianPoem = getRandomPersianPoem()) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
    val jobName = "Invoice_${invoice.invoiceNumber}"
    val stampFile = ensureStampFileInCache(context)
    val baseUrl = if (stampFile != null) "file://${context.cacheDir.absolutePath}/" else null

    // Create a WebView to load the HTML content
    val webView = WebView(context)
    webView.settings.allowFileAccess = true
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            // Print the document when loading is finished
            val printAdapter = webView.createPrintDocumentAdapter(jobName)
            printManager.print(
                jobName,
                printAdapter,
                PrintAttributes.Builder().build()
            )
        }
    }

    // Load the custom styled RTL HTML
    webView.loadDataWithBaseURL(
        baseUrl,
        generateInvoiceHtml(invoice, poem, stampImageSrc = stampFile?.name),
        "text/html",
        "UTF-8",
        null
    )
}

fun generateInvoiceHtml(
    context: Context,
    invoice: Invoice,
    poem: PersianPoem = getRandomPersianPoem()
): String {
    val stampFile = ensureStampFileInCache(context)
    return generateInvoiceHtml(invoice, poem, stampImageSrc = stampFile?.name)
}

fun generateInvoiceHtml(
    invoice: Invoice,
    poem: PersianPoem = getRandomPersianPoem(),
    stampImageSrc: String? = null
): String {
    val itemsRows = StringBuilder()
    invoice.items.forEachIndexed { index, item ->
        itemsRows.append("""
            <tr>
                <td>${(index + 1).toString().toPersianDigits()}</td>
                <td class="text-right">${item.name}</td>
                <td>${if (item.quantity.trim().isEmpty()) "" else "${item.quantity.formatQuantity()} ${item.unit}"}</td>
                <td>${item.unitPrice.formatAmountNoCurrency()}</td>
                <td>${item.totalPrice.formatAmountNoCurrency()}</td>
            </tr>
        """.trimIndent())
    }

    return """
        <!DOCTYPE html>
        <html dir="rtl" lang="fa">
        <head>
            <meta charset="utf-8">
            <title>فاکتور فروش</title>
            <style>
                body {
                    font-family: 'Tahoma', 'Segoe UI', Arial, sans-serif;
                    font-size: 13.5px;
                    color: #000000;
                    margin: 0;
                    padding: 20px;
                    background-color: #ffffff;
                }
                body, td, th, strong, span, div, p {
                    font-weight: bold !important;
                }
                .invoice-box {
                    max-width: 800px;
                    margin: auto;
                    border: 3px solid #1B365D;
                    padding: 20px;
                    border-radius: 4px;
                }
                .header-table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-bottom: 20px;
                }
                .header-title {
                    font-size: 22px;
                    font-weight: bold !important;
                    color: #1B365D;
                    text-align: center;
                    border: 4px solid #1B365D;
                    padding: 10px;
                    border-radius: 4px;
                }
                .meta-table {
                    width: 100%;
                    margin-bottom: 15px;
                    border-collapse: collapse;
                }
                .meta-table td {
                    padding: 8px 12px;
                    border: 2px solid #333333;
                    font-size: 13.5px;
                    color: #000000;
                }
                .section-title {
                    background-color: #1B365D;
                    color: white;
                    font-weight: bold !important;
                    padding: 8px 12px;
                    margin-top: 15px;
                    margin-bottom: 8px;
                    border-radius: 3px;
                    font-size: 14.5px;
                }
                .items-table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-top: 10px;
                    margin-bottom: 20px;
                }
                .items-table th {
                    background-color: #e6e6e6;
                    color: #1B365D;
                    border: 3px solid #1B365D;
                    padding: 10px;
                    font-size: 13.5px;
                    text-align: center;
                }
                .items-table td {
                    border: 2px solid #333333;
                    padding: 10px;
                    font-size: 13.5px;
                    color: #000000;
                    text-align: center;
                }
                .text-right {
                    text-align: right !important;
                }
                .summary-table {
                    width: 40%;
                    margin-right: auto;
                    border-collapse: collapse;
                    margin-top: 10px;
                }
                .summary-table td {
                    padding: 8px 10px;
                    border: 2px solid #1B365D;
                    font-size: 13.5px;
                    color: #000000;
                }
                .summary-table .bold {
                    background-color: #e6e6e6;
                    color: #1B365D;
                }
                .notes-box {
                    border: 2.5px dashed #1B365D;
                    padding: 12px;
                    margin-top: 20px;
                    border-radius: 4px;
                    font-size: 13.5px;
                    color: #000000;
                    background-color: #fcfcfc;
                }
                .poem-box {
                    margin-top: 16px;
                    padding: 12px 16px;
                    border: 2px dashed #1B365D;
                    background-color: #f4f7fb;
                    text-align: center;
                    border-radius: 6px;
                    page-break-inside: avoid;
                }
                .poem-lines {
                    font-size: 13px;
                    color: #1B365D;
                    line-height: 1.9;
                }
                .poem-poet {
                    font-size: 11px;
                    color: #444444;
                    margin-top: 4px;
                }
                .footer {
                    margin-top: 16px;
                    text-align: center;
                    font-size: 11px;
                    color: #555;
                    border-top: 2px solid #ccc;
                    padding-top: 10px;
                }
                .signature-section {
                    display: flex;
                    justify-content: space-between;
                    margin-top: 30px;
                    padding: 0 40px;
                    align-items: flex-end;
                }
                .signature-box {
                    text-align: center;
                    width: 160px;
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                }
                .signature-line {
                    border-top: 2px solid #000000;
                    width: 100%;
                    margin-top: 10px;
                    padding-top: 5px;
                }
                .digital-stamp {
                    display: inline-block;
                    border: 2.5px solid #023e8a;
                    border-radius: 10px;
                    padding: 6px;
                    width: 135px;
                    text-align: center;
                    color: #023e8a;
                    font-size: 9.5px;
                    transform: rotate(-6deg);
                    background-color: transparent;
                    margin-bottom: 10px;
                }
                .digital-stamp-line {
                    border-top: 1.5px solid rgba(2, 62, 138, 0.4);
                    margin: 3px 0;
                }
                .digital-stamp-name {
                    font-size: 11.5px;
                }
                .digital-stamp-approved {
                    font-size: 10.5px;
                    letter-spacing: 1px;
                    margin: 2px 0;
                }
            </style>
        </head>
        <body>
            <div class="invoice-box">
                <table class="header-table">
                    <tr>
                        <td width="30%">
                            <strong>تاریخ:</strong> ${invoice.date.toPersianDigits()}<br>
                            <strong>شماره فاکتور:</strong> ${invoice.invoiceNumber.toPersianDigits()}
                        </td>
                        <td width="40%" class="header-title">فاکتور فروش کالا و خدمات</td>
                        <td width="30%" style="text-align: left;">
                            <strong>خدمات برق ساختمان محمدرضا شیراوند</strong>
                        </td>
                    </tr>
                </table>

                <div class="section-title">مشخصات فروشنده</div>
                <table class="meta-table">
                    <tr>
                        <td width="50%"><strong>نام فروشگاه/فروشنده:</strong> ${invoice.sellerName.ifEmpty { "---" }}</td>
                        <td width="50%"><strong>شماره تماس:</strong> <span style="direction: ltr; display: inline-block;">${invoice.sellerPhone.toPersianDigits().ifEmpty { "---" }}</span></td>
                    </tr>
                    <tr>
                        <td colspan="2"><strong>نشانی فروشنده:</strong> ${invoice.sellerAddress.ifEmpty { "---" }}</td>
                    </tr>
                </table>

                <div class="section-title">مشخصات خریدار</div>
                <table class="meta-table">
                    <tr>
                        <td width="50%"><strong>نام خریدار:</strong> ${invoice.customerName.ifEmpty { "---" }}</td>
                        <td width="50%"><strong>شماره تماس:</strong> <span style="direction: ltr; display: inline-block;">${invoice.customerPhone.toPersianDigits().ifEmpty { "---" }}</span></td>
                    </tr>
                    <tr>
                        <td colspan="2"><strong>نشانی خریدار:</strong> ${invoice.customerAddress.ifEmpty { "---" }}</td>
                    </tr>
                </table>

                <div class="section-title">مشخصات کالا یا خدمات مورد معامله</div>
                <table class="items-table">
                    <thead>
                        <tr>
                            <th width="8%">ردیف</th>
                            <th width="47%">شرح کالا یا خدمات</th>
                            <th width="10%">تعداد</th>
                            <th width="15%">قیمت واحد (تومان)</th>
                            <th width="20%">قیمت کل (تومان)</th>
                        </tr>
                    </thead>
                    <tbody>
                        $itemsRows
                    </tbody>
                </table>

                <table class="summary-table">
                    <tr>
                        <td class="bold">جمع کل اقلام:</td>
                        <td>${invoice.subtotal.formatAmountNoCurrency()}</td>
                    </tr>
                    <tr>
                        <td class="bold">تخفیف:</td>
                        <td>${invoice.discount.formatAmountNoCurrency()}</td>
                    </tr>
                    <tr>
                        <td class="bold">مالیات (${invoice.taxPercent.toString().toPersianDigits()}%):</td>
                        <td>${invoice.taxAmount.formatAmountNoCurrency()}</td>
                    </tr>
                    <tr style="font-size: 12px; font-weight: bold; background-color: #eaf2ff;">
                        <td class="bold">مبلغ قابل پرداخت:</td>
                        <td><strong>${invoice.grandTotal.formatAmountNoCurrency()} تومان</strong></td>
                    </tr>
                </table>

                ${if (invoice.bankCardNumber.isNotEmpty()) """
                <div class="section-title">اطلاعات حساب بانکی جهت تسویه</div>
                <table class="meta-table">
                    <tr>
                        <td width="50%"><strong>شماره کارت:</strong> <span style="direction: ltr; display: inline-block;">${invoice.bankCardNumber.chunked(4).joinToString("-").toPersianDigits()}</span></td>
                        <td width="50%"><strong>نام صاحب حساب:</strong> ${invoice.bankOwnerName.ifEmpty { "---" }}</td>
                    </tr>
                    ${if (invoice.bankSheba.isNotEmpty()) """
                    <tr>
                        <td colspan="2"><strong>شماره شبا (IR):</strong> <span style="direction: ltr; display: inline-block;">${invoice.bankSheba.toPersianDigits()}</span></td>
                    </tr>
                    """ else ""}
                </table>
                """ else ""}

                ${if (invoice.notes.isNotEmpty()) """
                <div class="notes-box">
                    <strong>توضیحات فاکتور:</strong> ${invoice.notes}
                </div>
                """ else ""}

                <div class="signature-section">
                    <div class="signature-box">
                        ${if (invoice.showDigitalStamp) {
                            if (!stampImageSrc.isNullOrBlank()) {
                                """<img src="$stampImageSrc" alt="مهر خدمات برق محمدرضا شیراوند" style="width: 175px; height: auto; display: block; margin: 0 auto 8px auto;" />"""
                            } else {
                                """
                                <div class="digital-stamp">
                                    <div>خدمات برق ساختمان</div>
                                    <div class="digital-stamp-line"></div>
                                    <div class="digital-stamp-name">محمدرضا شیراوند</div>
                                    <div class="digital-stamp-approved">طراحی • اجرا • نصب • تعمیرات</div>
                                    <div class="digital-stamp-line"></div>
                                    <div>تلفن: <span style="direction: ltr; display: inline-block;">۰۹۹۰۱۷۸۸۴۹۱</span></div>
                                </div>
                                """
                            }
                        } else ""}
                        <div class="signature-line">مهر و امضای فروشنده</div>
                    </div>
                    <div class="signature-box">
                        <div style="height: ${if (invoice.showDigitalStamp) "120px" else "40px"};"></div>
                        <div class="signature-line">مهر و امضای خریدار</div>
                    </div>
                </div>

                <div class="poem-box">
                    <div class="poem-lines">
                        « ${if (poem.secondLine.isBlank()) poem.firstLine else "${poem.firstLine}<br>${poem.secondLine}"} »
                    </div>
                    ${if (poem.poet.isNotBlank()) """<div class="poem-poet">— ${poem.poet}</div>""" else ""}
                </div>

                <div class="footer">
                    خدمات برق ساختمان محمدرضا شیراوند - با تشکر از اعتماد و انتخاب شما
                </div>
            </div>
        </body>
        </html>
    """.trimIndent()
}

fun shareInvoicePdf(context: Context, invoice: Invoice, poem: PersianPoem = getRandomPersianPoem()) {
    val jobName = "Invoice_${invoice.invoiceNumber}"
    val stampFile = ensureStampFileInCache(context)
    val baseUrl = if (stampFile != null) "file://${context.cacheDir.absolutePath}/" else null
    val webView = WebView(context)
    webView.settings.allowFileAccess = true
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            try {
                val cacheDir = context.cacheDir
                val pdfFile = File(cacheDir, "Invoice_${invoice.invoiceNumber}.pdf")
                if (pdfFile.exists()) {
                    pdfFile.delete()
                }

                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                val printAttributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .setResolution(PrintAttributes.Resolution("pdf", "pdf", 600, 600))
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()

                val descriptor = ParcelFileDescriptor.open(
                    pdfFile,
                    ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE
                )

                printAdapter.onStart()
                PrintAdapterHelper.layout(
                    adapter = printAdapter,
                    oldAttributes = null,
                    newAttributes = printAttributes,
                    cancellationSignal = null,
                    onFinished = { info, changed ->
                        PrintAdapterHelper.write(
                            adapter = printAdapter,
                            pages = arrayOf(PageRange.ALL_PAGES),
                            destination = descriptor,
                            cancellationSignal = null,
                            onFinished = { pages ->
                                try {
                                    printAdapter.onFinish()
                                    descriptor.close()

                                    // Share the generated file
                                    val authority = "${context.packageName}.fileprovider"
                                    val uri = FileProvider.getUriForFile(context, authority, pdfFile)

                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        putExtra(Intent.EXTRA_SUBJECT, "فاکتور شماره ${invoice.invoiceNumber}")
                                        putExtra(Intent.EXTRA_TEXT, "فاکتور صادر شده برای ${invoice.customerName}")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }

                                    val chooser = Intent.createChooser(intent, "اشتراک‌گذاری فاکتور").apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(chooser)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    Toast.makeText(context, "خطا در اشتراک‌گذاری: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            },
                            onFailed = { error ->
                                printAdapter.onFinish()
                                try {
                                    descriptor.close()
                                } catch (e: Exception) {}
                                Toast.makeText(context, "خطا در نوشتن فایل فاکتور: $error", Toast.LENGTH_LONG).show()
                            },
                            onCancelled = {
                                printAdapter.onFinish()
                                try {
                                    descriptor.close()
                                } catch (e: Exception) {}
                            }
                        )
                    },
                    onFailed = { error ->
                        printAdapter.onFinish()
                        try {
                            descriptor.close()
                        } catch (e: Exception) {}
                        Toast.makeText(context, "خطا در ایجاد ساختار فاکتور: $error", Toast.LENGTH_LONG).show()
                    },
                    onCancelled = {
                        printAdapter.onFinish()
                        try {
                            descriptor.close()
                        } catch (e: Exception) {}
                    }
                )
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "خطا در آماده‌سازی فاکتور: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    webView.loadDataWithBaseURL(
        baseUrl,
        generateInvoiceHtml(invoice, poem, stampImageSrc = stampFile?.name),
        "text/html",
        "UTF-8",
        null
    )
}

