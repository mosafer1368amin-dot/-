package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.data.InvoiceItem
import com.example.data.toNormalizedDoubleOrNull
import com.example.ui.InvoiceViewModel
import com.example.ui.Screen
import com.example.ui.formatAmount
import com.example.ui.screens.AddItemDialog
import com.example.ui.screens.InvoiceAppMain
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.ui.test.onAllNodesWithTag
import com.example.data.AppDatabase
import com.example.data.Invoice
import com.example.data.SettingsManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class InvoiceAppRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun viewModel_supportsManualRows_individualRowEditing_andTomanCalculation() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = InvoiceViewModel(app)

        assertEquals("6104331214388820", viewModel.settingsManager.bankCardNumber)
        assertEquals("محمدرضا شیراوند", viewModel.settingsManager.bankOwnerName)
        assertEquals("09901788491", viewModel.settingsManager.sellerPhone)

        viewModel.addItemToForm(
            name = "سیم‌کشی سالن",
            quantity = "۱۲",
            unitPrice = 50000.0,
            unit = "متر"
        )
        assertEquals(1, viewModel.formItems.value.size)
        val added = viewModel.formItems.value.first()
        assertEquals(600000.0, added.totalPrice, 0.01)

        viewModel.updateItemInForm(
            itemId = added.id,
            name = "سیم‌کشی و داکت‌کشی سالن",
            quantity = "15",
            unitPrice = 60000.0,
            unit = "متر"
        )
        val updated = viewModel.formItems.value.first()
        assertEquals("سیم‌کشی و داکت‌کشی سالن", updated.name)
        assertEquals(900000.0, updated.totalPrice, 0.01)
        assertTrue(updated.totalPrice.formatAmount().contains("تومان"))
        assertEquals(125000.0, "۱۲۵٬۰۰۰".toNormalizedDoubleOrNull() ?: 0.0, 0.01)

        viewModel.removeItemFromForm(updated.id)
        assertTrue(viewModel.formItems.value.isEmpty())
    }

    @Test
    fun addItemDialog_allowsFreeFormManualRowWithZeroOrEmptyPrice() {
        var confirmedItem: InvoiceItem? = null
        composeTestRule.setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AddItemDialog(
                        onDismiss = {},
                        onConfirm = { name, qty, price, unit ->
                            confirmedItem = InvoiceItem(
                                id = "manual-1",
                                name = name,
                                quantity = qty,
                                unitPrice = price,
                                unit = unit
                            )
                        }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("item_name_input").performScrollTo().performTextInput("توضیحات دلخواه برقکار")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_item_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("توضیحات دلخواه برقکار", confirmedItem?.name)
        assertEquals(0.0, confirmedItem?.unitPrice ?: -1.0, 0.01)
    }

    @Test
    fun appMain_displaysBranding_detailStamp_andPoemRefresh() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val insertedId = runBlocking {
            AppDatabase.getDatabase(app).invoiceDao().insertInvoice(
                Invoice(
                    invoiceNumber = "2025",
                    date = "1405/09/08",
                    customerName = "مشتری تست سلامت",
                    sellerName = SettingsManager.DEFAULT_SELLER_NAME,
                    sellerPhone = SettingsManager.DEFAULT_SELLER_PHONE,
                    sellerAddress = SettingsManager.DEFAULT_SELLER_ADDRESS,
                    bankCardNumber = SettingsManager.DEFAULT_BANK_CARD,
                    bankOwnerName = SettingsManager.DEFAULT_BANK_OWNER,
                    showDigitalStamp = true,
                    items = listOf(
                        InvoiceItem(
                            id = "item-1",
                            name = "نصب جعبه فیوز",
                            quantity = "1",
                            unitPrice = 450000.0,
                            unit = "عدد"
                        )
                    )
                )
            ).toInt()
        }
        val viewModel = InvoiceViewModel(app)

        composeTestRule.setContent {
            MyApplicationTheme {
                InvoiceAppMain(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("خدمات برق محمدرضا شیراوند").assertIsDisplayed()

        composeTestRule.runOnUiThread {
            viewModel.navigateTo(Screen.Detail(insertedId))
        }
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithTag("digital_stamp_image").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("digital_stamp_image").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("invoice_poem_footer").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("refresh_poem_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("invoice_poem_footer").assertIsDisplayed()
    }
}
