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
    fun getRandomPersianPoem_excludesPreviousItemWhenProvided() {
        val first = persianPoems.first()
        repeat(20) {
            val next = getRandomPersianPoem(exclude = first)
            assertNotEquals(first, next)
        }
    }

    @Test
    fun generateInvoiceHtml_includesRandomPoemOrSentence_toman_card_and_unmodifiedStamp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val invoice = Invoice(
            invoiceNumber = "1001",
            date = "1405/09/08",
            customerName = "مشتری نمونه",
            sellerName = SettingsManager.DEFAULT_SELLER_NAME,
            sellerPhone = SettingsManager.DEFAULT_SELLER_PHONE,
            bankCardNumber = SettingsManager.DEFAULT_BANK_CARD,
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

        val hasPoemOrSentence = persianPoems.any { poem ->
            html.contains(poem.firstLine) &&
                (poem.secondLine.isBlank() || html.contains(poem.secondLine))
        }
        assertTrue("Generated invoice HTML should contain a poem or sentence from persianPoems", hasPoemOrSentence)
        assertTrue("Generated invoice HTML should use Toman currency", html.contains("تومان"))
        assertFalse("Generated invoice HTML should not use Rial currency", html.contains("ریال"))
        assertTrue("Generated invoice HTML should include card number", html.contains("۶۱۰۴-۳۳۱۲-۱۴۳۸-۸۸۲۰"))
        assertTrue("Generated invoice HTML should include card owner", html.contains("محمدرضا شیراوند"))
        assertTrue("Generated invoice HTML should include phone", html.contains("۰۹۹۰۱۷۸۸۴۹۱"))
        assertTrue("Generated invoice HTML should embed exact stamp image", html.contains("<img src=\"stamp_mohammadreza.png\""))

        val cachedStamp = File(context.cacheDir, "stamp_mohammadreza.png")
        assertTrue("Cached stamp file must exist", cachedStamp.exists())
        val expectedBytes = context.resources.openRawResource(R.drawable.stamp_mohammadreza).use { it.readBytes() }
        assertArrayEquals("Cached stamp PNG must match original asset bytes without modification", expectedBytes, cachedStamp.readBytes())
    }
}
