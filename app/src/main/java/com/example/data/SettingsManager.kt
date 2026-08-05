package com.example.data

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "invoice_settings",
        Context.MODE_PRIVATE
    )

    var sellerName: String
        get() = prefs.getString("seller_name", "") ?: ""
        set(value) = prefs.edit().putString("seller_name", value).apply()

    var sellerPhone: String
        get() = prefs.getString("seller_phone", "") ?: ""
        set(value) = prefs.edit().putString("seller_phone", value).apply()

    var sellerAddress: String
        get() = prefs.getString("seller_address", "") ?: ""
        set(value) = prefs.edit().putString("seller_address", value).apply()

    var defaultTax: Float
        get() = prefs.getFloat("default_tax", 0f)
        set(value) = prefs.edit().putFloat("default_tax", value).apply()

    var bankCardNumber: String
        get() = prefs.getString("bank_card_number", "") ?: ""
        set(value) = prefs.edit().putString("bank_card_number", value).apply()

    var bankSheba: String
        get() = prefs.getString("bank_sheba", "") ?: ""
        set(value) = prefs.edit().putString("bank_sheba", value).apply()

    var bankOwnerName: String
        get() = prefs.getString("bank_owner_name", "") ?: ""
        set(value) = prefs.edit().putString("bank_owner_name", value).apply()

    var showDigitalStamp: Boolean
        get() = prefs.getBoolean("show_digital_stamp", true)
        set(value) = prefs.edit().putBoolean("show_digital_stamp", value).apply()
}
