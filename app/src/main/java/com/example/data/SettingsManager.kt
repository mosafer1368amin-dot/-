package com.example.data

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "invoice_settings",
        Context.MODE_PRIVATE
    )

    companion object {
        const val DEFAULT_SELLER_NAME = "خدمات برق ساختمان امین شیراوند"
        const val DEFAULT_SELLER_PHONE = "۰۹۱۹۶۶۴۱۶۹۲ - ۰۹۲۳۲۸۶۱۹۷۲"
        const val DEFAULT_SELLER_ADDRESS = "تهران، خیابان شریعتی، روبروی مترو صدر"
        const val DEFAULT_BANK_CARD = "۶۱۰۴۳۳۸۶۰۱۵۷۷۳۱۱"
        const val DEFAULT_BANK_SHEBA = "IR۴۲۰۱۲۰۰۲۰۰۰۰۰۰۰۹۷۲۶۷۳۸۶۴۲"
        const val DEFAULT_BANK_OWNER = "امین شیراوند"
    }

    var sellerName: String
        get() = prefs.getString("seller_name", DEFAULT_SELLER_NAME) ?: DEFAULT_SELLER_NAME
        set(value) = prefs.edit().putString("seller_name", value).apply()

    var sellerPhone: String
        get() = prefs.getString("seller_phone", DEFAULT_SELLER_PHONE) ?: DEFAULT_SELLER_PHONE
        set(value) = prefs.edit().putString("seller_phone", value).apply()

    var sellerAddress: String
        get() = prefs.getString("seller_address", DEFAULT_SELLER_ADDRESS) ?: DEFAULT_SELLER_ADDRESS
        set(value) = prefs.edit().putString("seller_address", value).apply()

    var defaultTax: Float
        get() = prefs.getFloat("default_tax", 0f)
        set(value) = prefs.edit().putFloat("default_tax", value).apply()

    var bankCardNumber: String
        get() = prefs.getString("bank_card_number", DEFAULT_BANK_CARD) ?: DEFAULT_BANK_CARD
        set(value) = prefs.edit().putString("bank_card_number", value).apply()

    var bankSheba: String
        get() = prefs.getString("bank_sheba", DEFAULT_BANK_SHEBA) ?: DEFAULT_BANK_SHEBA
        set(value) = prefs.edit().putString("bank_sheba", value).apply()

    var bankOwnerName: String
        get() = prefs.getString("bank_owner_name", DEFAULT_BANK_OWNER) ?: DEFAULT_BANK_OWNER
        set(value) = prefs.edit().putString("bank_owner_name", value).apply()

    var showDigitalStamp: Boolean
        get() = prefs.getBoolean("show_digital_stamp", true)
        set(value) = prefs.edit().putBoolean("show_digital_stamp", value).apply()
}
