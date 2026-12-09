package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.Invoice
import com.example.data.InvoiceItem
import com.example.data.SettingsManager
import com.example.ui.generateInvoiceHtml
import com.example.ui.getRandomPersianPoem
import com.example.ui.persianPoems
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PersianPoemTest {

    @Test
    fun getRandomPersianPoem_excludesPreviousPoemWhenProvided() {
        val first = persianPoems.first()
        repeat(20) {
            val next = getRandomPersianPoem(exclude = first)
            assertNotEquals(first, next)
        }
    }

    @Test
    fun generateInvoiceHtml_includesRandomPoem_toman_andUnmodifiedAminStamp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val invoice = Invoice(
            invoiceNumber = "1001",
            date = "1405/09/08",
            customerName = "مشتری نمونه",
            sellerName = SettingsManager.DEFAULT_SELLER_NAME,
            sellerPhone = SettingsManager.DEFAULT_SELLER_PHONE,
            bankCardNumber = SettingsManager.DEFAULT_BANK_CARD,
            bankSheba = SettingsManager.DEFAULT_BANK_SHEBA,
            bankOwnerName = SettingsManager.DEFAULT_BANK_OWNER,
            showDigitalStamp = true,
            items = listOf(
                InvoiceItem(
                    id = "row-1",
                    name = "نصب کلید و پریز",
                    quantity = "2",
                    unitPrice = 35000.0,
                    unit = "عدد"
                )
            )
        )

        val html = generateInvoiceHtml(context, invoice)

        val hasPoem = persianPoems.any { poem ->
            html.contains(poem.firstLine) &&
                html.contains(poem.secondLine) &&
                html.contains(poem.poet)
        }
        assertTrue("Generated invoice HTML should contain a poem from persianPoems", hasPoem)
        assertTrue("Generated invoice HTML should use Toman currency", html.contains("تومان"))
        assertFalse("Generated invoice HTML should not use Rial currency", html.contains("ریال"))
        assertTrue("Generated invoice HTML should include card number", html.contains("۶۱۰۴-۳۳۸۶-۰۱۵۷-۷۳۱۱"))
        assertTrue("Generated invoice HTML should embed exact Amin Shiravand stamp image", html.contains("<img src=\"stamp_amin.png\""))

        val cachedStamp = File(context.cacheDir, "stamp_amin.png")
        assertTrue("Cached stamp file must exist", cachedStamp.exists())
        val expectedBytes = context.resources.openRawResource(R.drawable.stamp_amin).use { it.readBytes() }
        assertArrayEquals("Cached stamp PNG must match uploaded asset bytes without modification", expectedBytes, cachedStamp.readBytes())
    }
}
