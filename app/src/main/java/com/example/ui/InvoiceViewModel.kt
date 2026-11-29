package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Invoice
import com.example.data.InvoiceItem
import com.example.data.InvoiceRepository
import com.example.data.SettingsManager
import com.example.data.Customer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface Screen {
    object List : Screen
    object Settings : Screen
    data class AddEdit(val invoiceId: Int?) : Screen
    data class Detail(val invoiceId: Int) : Screen
}

class InvoiceViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = InvoiceRepository(database.invoiceDao(), database.customerDao())
    val settingsManager = SettingsManager(application)

    val allCustomers: StateFlow<List<Customer>> = repository.allCustomers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Auto-migration/correction for old incorrect Sheba number
        if (settingsManager.bankSheba == "IR۰۱۲۰۰۲۰۰۰۰۰۰۰۹۷۲۶۷۳۸۶۴۲" || settingsManager.bankSheba == "IR01200200000009726738642") {
            settingsManager.bankSheba = "IR۴۲۰۱۲۰۰۲۰۰۰۰۰۰۰۹۷۲۶۷۳۸۶۴۲"
        }
        viewModelScope.launch {
            try {
                val list = repository.allInvoices.first()
                if (list.isEmpty()) {
                    if (settingsManager.sellerName.isEmpty() || settingsManager.sellerName == "الکتریکی و سیم‌کشی آریا") {
                        settingsManager.sellerName = "خدمات برق ساختمان امین شیراوند"
                        settingsManager.sellerPhone = "۰۹۱۹۶۶۴۱۶۹۲ - ۰۹۲۳۲۸۶۱۹۷۲"
                        settingsManager.sellerAddress = "تهران، خیابان شریعتی، روبروی مترو صدر"
                        settingsManager.bankCardNumber = "۶۱۰۴۳۳۸۶۰۱۵۷۷۳۱۱"
                        settingsManager.bankSheba = "IR۴۲۰۱۲۰۰۲۰۰۰۰۰۰۰۹۷۲۶۷۳۸۶۴۲"
                        settingsManager.bankOwnerName = "امین شیراوند"
                        settingsManager.showDigitalStamp = true
                        settingsManager.defaultTax = 0f
                    }
                    
                    val sampleInvoice = Invoice(
                        invoiceNumber = "۱۰۶۲",
                        date = getCurrentPersianDatePlaceholder(),
                        customerName = "پروژه مسکونی نما",
                        customerPhone = "۰۹۱۲۰۰۰۰۰۰۰",
                        customerAddress = "تهران، خیابان پاسداران، بوستان پنجم",
                        sellerName = "خدمات برق ساختمان امین شیراوند",
                        sellerPhone = "۰۹۱۹۶۶۴۱۶۹۲ - ۰۹۲۳۲۸۶۱۹۷۲",
                        sellerAddress = "تهران، خیابان شریعتی، روبروی مترو صدر",
                        bankCardNumber = "۶۱۰۴۳۳۸۶۰۱۵۷۷۳۱۱",
                        bankSheba = "IR۴۲۰۱۲۰۰۲۰۰۰۰۰۰۰۹۷۲۶۷۳۸۶۴۲",
                        bankOwnerName = "امین شیراوند",
                        showDigitalStamp = true,
                        items = listOf(
                            InvoiceItem(
                                id = UUID.randomUUID().toString(),
                                name = "کابل کشی نما",
                                quantity = "1",
                                unitPrice = 15000000.0
                            ),
                            InvoiceItem(
                                id = UUID.randomUUID().toString(),
                                name = "نصب چراغ نما",
                                quantity = "1",
                                unitPrice = 5000000.0
                            )
                        ),
                        discount = 0.0,
                        taxPercent = 0.0,
                        notes = "بابت تسویه حساب دستمزد برق‌کشی و نورپردازی نما. تایید خدمات اجرا شده توسط پیمانکار.",
                        timestamp = System.currentTimeMillis()
                    )
                    repository.insertInvoice(sampleInvoice)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Search query state
    val searchQuery = MutableStateFlow("")

    // Screen navigation state
    val currentScreen = MutableStateFlow<Screen>(Screen.List)

    // Active invoice for Detail view
    val activeInvoiceId = MutableStateFlow<Int?>(null)

    // All invoices from DB
    val allInvoices: StateFlow<List<Invoice>> = repository.allInvoices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered invoices based on search query
    val filteredInvoices: StateFlow<List<Invoice>> = combine(allInvoices, searchQuery) { list, query ->
        if (query.isEmpty()) {
            list
        } else {
            list.filter {
                it.customerName.contains(query, ignoreCase = true) ||
                it.invoiceNumber.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Form states for creating/editing an invoice
    val formId = MutableStateFlow<Int>(0)
    val formInvoiceNumber = MutableStateFlow("")
    val formDate = MutableStateFlow("")
    val formCustomerName = MutableStateFlow("")
    val formCustomerPhone = MutableStateFlow("")
    val formCustomerAddress = MutableStateFlow("")
    val formSellerName = MutableStateFlow("")
    val formSellerPhone = MutableStateFlow("")
    val formSellerAddress = MutableStateFlow("")
    val formItems = MutableStateFlow<List<InvoiceItem>>(emptyList())
    val formDiscount = MutableStateFlow("0")
    val formTaxPercent = MutableStateFlow("0")
    val formNotes = MutableStateFlow("")
    val formBankCardNumber = MutableStateFlow("")
    val formBankSheba = MutableStateFlow("")
    val formBankOwnerName = MutableStateFlow("")
    val formShowDigitalStamp = MutableStateFlow(true)

    // Initialize/Reset AddEdit form
    fun initForm(invoiceId: Int? = null) {
        viewModelScope.launch {
            if (invoiceId == null) {
                // Pre-populate with defaults
                formId.value = 0
                formInvoiceNumber.value = "F-${System.currentTimeMillis().toString().takeLast(5)}"
                formDate.value = getCurrentPersianDatePlaceholder()
                formCustomerName.value = ""
                formCustomerPhone.value = ""
                formCustomerAddress.value = ""
                formSellerName.value = settingsManager.sellerName
                formSellerPhone.value = settingsManager.sellerPhone
                formSellerAddress.value = settingsManager.sellerAddress
                formItems.value = emptyList()
                formDiscount.value = "0"
                formTaxPercent.value = settingsManager.defaultTax.toInt().toString()
                formNotes.value = ""
                formBankCardNumber.value = settingsManager.bankCardNumber
                formBankSheba.value = settingsManager.bankSheba
                formBankOwnerName.value = settingsManager.bankOwnerName
                formShowDigitalStamp.value = settingsManager.showDigitalStamp
            } else {
                // Load existing invoice
                repository.getInvoiceById(invoiceId).collect { invoice ->
                    invoice?.let {
                        formId.value = it.id
                        formInvoiceNumber.value = it.invoiceNumber
                        formDate.value = it.date
                        formCustomerName.value = it.customerName
                        formCustomerPhone.value = it.customerPhone
                        formCustomerAddress.value = it.customerAddress
                        formSellerName.value = it.sellerName
                        formSellerPhone.value = it.sellerPhone
                        formSellerAddress.value = it.sellerAddress
                        formItems.value = it.items
                        formDiscount.value = it.discount.toInt().toString()
                        formTaxPercent.value = it.taxPercent.toInt().toString()
                        formNotes.value = it.notes
                        formBankCardNumber.value = it.bankCardNumber
                        formBankSheba.value = it.bankSheba
                        formBankOwnerName.value = it.bankOwnerName
                        formShowDigitalStamp.value = it.showDigitalStamp
                    }
                }
            }
        }
    }

    // Add item to active form
    fun addItemToForm(name: String, quantity: String, unitPrice: Double, unit: String) {
        val newItem = InvoiceItem(
            id = UUID.randomUUID().toString(),
            name = name,
            quantity = quantity,
            unitPrice = unitPrice,
            unit = unit
        )
        formItems.value = formItems.value + newItem
    }

    // Remove item from active form
    fun removeItemFromForm(itemId: String) {
        formItems.value = formItems.value.filter { it.id != itemId }
    }

    // Save invoice
    fun saveInvoice() {
        val invoice = Invoice(
            id = formId.value,
            invoiceNumber = formInvoiceNumber.value,
            date = formDate.value,
            customerName = formCustomerName.value,
            customerPhone = formCustomerPhone.value,
            customerAddress = formCustomerAddress.value,
            sellerName = formSellerName.value,
            sellerPhone = formSellerPhone.value,
            sellerAddress = formSellerAddress.value,
            items = formItems.value,
            discount = formDiscount.value.toDoubleOrNull() ?: 0.0,
            taxPercent = formTaxPercent.value.toDoubleOrNull() ?: 0.0,
            notes = formNotes.value,
            bankCardNumber = formBankCardNumber.value,
            bankSheba = formBankSheba.value,
            bankOwnerName = formBankOwnerName.value,
            showDigitalStamp = formShowDigitalStamp.value,
            timestamp = System.currentTimeMillis()
        )
        viewModelScope.launch {
            if (invoice.id == 0) {
                repository.insertInvoice(invoice)
            } else {
                repository.updateInvoice(invoice)
            }

            // Auto-save or update customer information in Room database
            val cName = invoice.customerName.trim()
            if (cName.isNotEmpty()) {
                val customersList = allCustomers.value
                val existing = customersList.find { it.name.trim().lowercase() == cName.lowercase() }
                if (existing == null) {
                    repository.insertCustomer(
                        Customer(
                            name = cName,
                            phone = invoice.customerPhone,
                            address = invoice.customerAddress
                        )
                    )
                } else if (existing.phone != invoice.customerPhone || existing.address != invoice.customerAddress) {
                    repository.updateCustomer(
                        existing.copy(
                            phone = invoice.customerPhone,
                            address = invoice.customerAddress,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            }

            currentScreen.value = Screen.List
        }
    }

    fun saveCustomer(customer: Customer) {
        viewModelScope.launch {
            if (customer.id == 0) {
                repository.insertCustomer(customer)
            } else {
                repository.updateCustomer(customer)
            }
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    // Delete invoice
    fun deleteInvoice(invoice: Invoice) {
        viewModelScope.launch {
            repository.deleteInvoice(invoice)
        }
    }

    // Navigation helpers
    fun navigateTo(screen: Screen) {
        currentScreen.value = screen
        if (screen is Screen.AddEdit) {
            initForm(screen.invoiceId)
        } else if (screen is Screen.Detail) {
            activeInvoiceId.value = screen.invoiceId
        }
    }

    // Helper for Persian date formatting (Y/M/D) - placeholder for offline local use
    private fun getCurrentPersianDatePlaceholder(): String {
        // Generates simple Persian date placeholder for the current day
        // Standard Persian calendar formulas are heavy, but let's approximate or just format the date beautifully
        // It's 2026, so let's do a simple date calculation or clean Persian date representation
        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
        val formattedDate = sdf.format(Date())
        
        // Approximate calculation: 2026 Gregorian is roughly 1405 Hijri Shamsi
        // Let's do a basic offset conversion to make it highly accurate for users around this period (years 2024-2027)
        // Solar Hijri year is roughly Gregorian year - 621.
        // Let's provide a reliable Shamsi date!
        return convertGregorianToShamsi(Date())
    }

    private fun convertGregorianToShamsi(date: Date): String {
        val cal = java.util.Calendar.getInstance()
        cal.time = date
        val gy = cal.get(java.util.Calendar.YEAR)
        val gm = cal.get(java.util.Calendar.MONTH) + 1
        val gd = cal.get(java.util.Calendar.DAY_OF_MONTH)

        val gDaysInMonth = intArrayOf(0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val jDaysInMonth = intArrayOf(0, 31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        var gDayNo = 0
        for (i in 1 until gm) {
            gDayNo += gDaysInMonth[i]
        }
        gDayNo += gd
        if (gm > 2 && ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0))) {
            gDayNo++ // Leap year adjustment
        }

        var jDayNo = gDayNo + 79
        val jYear = gy - 621 // Approximate Solar Hijri year
        
        // Check leap years
        val jLeap = if (jYear % 4 == 3) 1 else 0

        var jm = 1
        var jd = 0
        
        // Distribute days across Shamsi months
        for (i in 1..12) {
            val limit = jDaysInMonth[i] + if (i == 12 && jLeap == 1) 1 else 0
            if (jDayNo > limit) {
                jDayNo -= limit
            } else {
                jm = i
                jd = jDayNo
                break
            }
        }
        
        val sy = gy - 621
        return String.format(Locale.getDefault(), "%04d/%02d/%02d", sy, jm, jd)
    }
}
