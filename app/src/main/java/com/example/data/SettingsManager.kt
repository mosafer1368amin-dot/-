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
}
