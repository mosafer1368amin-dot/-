package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.SettingsManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun readStringFromContext_andDefaultSettingsMatch() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Invoice Generator", appName)

        val settings = SettingsManager(context)
        assertEquals("۶۱۰۴۳۳۸۶۰۱۵۷۷۳۱۱", settings.bankCardNumber)
        assertEquals("امین شیراوند", settings.bankOwnerName)
        assertEquals("۰۹۱۹۶۶۴۱۶۹۲ - ۰۹۲۳۲۸۶۱۹۷۲", settings.sellerPhone)
        assertEquals("خدمات برق ساختمان امین شیراوند", settings.sellerName)
        assertEquals("IR۴۲۰۱۲۰۰۲۰۰۰۰۰۰۰۹۷۲۶۷۳۸۶۴۲", settings.bankSheba)
        assertTrue(settings.showDigitalStamp)
    }
}
