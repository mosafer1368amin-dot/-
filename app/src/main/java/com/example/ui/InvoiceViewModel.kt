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
import com.example.data.toNormalizedDoubleOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
        // Migrate old default store/bank details to Mohammadreza Shiravand electrical services
        if (settingsManager.sellerName.isEmpty() ||
            settingsManager.sellerName == "الکتریکی و سیم‌کشی آریا" ||
            settingsManager.sellerName == "خدمات برق ساختمان امین شیراوند"
        ) {
            settingsManager.sellerName = SettingsManager.DEFAULT_SELLER_NAME
        }
        if (settingsManager.sellerPhone.isEmpty() ||
            settingsManager.sellerPhone == "۰۹۱۹۶۶۴۱۶۹۲ - ۰۹۲۳۲۸۶۱۹۷۲"
        ) {
            settingsManager.sellerPhone = SettingsManager.DEFAULT_SELLER_PHONE
        }
        if (settingsManager.sellerAddress.isEmpty() ||
            settingsManager.sellerAddress == "تهران، خیابان شریعتی، روبروی مترو صدر"
        ) {
            settingsManager.sellerAddress = SettingsManager.DEFAULT_SELLER_ADDRESS
        }
        if (settingsManager.bankCardNumber.isEmpty() ||
            settingsManager.bankCardNumber == "۶۱۰۴۳۳۸۶۰۱۵۷۷۳۱۱" ||
            settingsManager.bankCardNumber == "6104338601577311"
        ) {
            settingsManager.bankCardNumber = SettingsManager.DEFAULT_BANK_CARD
        }
        if (settingsManager.bankOwnerName.isEmpty() ||
            settingsManager.bankOwnerName == "امین شیراوند"
        ) {
            settingsManager.bankOwnerName = SettingsManager.DEFAULT_BANK_OWNER
        }
        if (settingsManager.bankSheba == "IR۰۱۲۰۰۲۰۰۰۰۰۰۰۹۷۲۶۷۳۸۶۴۲" ||
            settingsManager.bankSheba == "IR01200200000009726738642" ||
            settingsManager.bankSheba == "IR۴۲۰۱۲۰۰۲۰۰۰۰۰۰۰۹۷۲۶۷۳۸۶۴۲"
        ) {
            settingsManager.bankSheba = ""
        }

        viewModelScope.launch {
            try {
                val list = repository.allInvoices.first()
                if (list.isEmpty()) {
                    val sampleInvoice = Invoice(
                        invoiceNumber = "۱۰۶۲",
                        date = getCurrentTodayDate(),
                        customerName = "پروژه مسکونی نما",
                        customerPhone = "۰۹۱۲۰۰۰۰۰۰۰",
                        customerAddress = "تهران، خیابان پاسداران، بوستان پنجم",
                        sellerName = SettingsManager.DEFAULT_SELLER_NAME,
                        sellerPhone = SettingsManager.DEFAULT_SELLER_PHONE,
                        sellerAddress = SettingsManager.DEFAULT_SELLER_ADDRESS,
                        bankCardNumber = SettingsManager.DEFAULT_BANK_CARD,
                        bankSheba = "",
                        bankOwnerName = SettingsManager.DEFAULT_BANK_OWNER,
                        showDigitalStamp = true,
                        items = listOf(
                            InvoiceItem(
                                id = UUID.randomUUID().toString(),
                                name = "سیم‌کشی و کابل‌کشی کامل ساختمان",
                                quantity = "1",
                                unitPrice = 15000000.0
                            ),
                            InvoiceItem(
                                id = UUID.randomUUID().toString(),
                                name = "نصب کلید، پریز و چراغ‌ها",
                                quantity = "10",
                                unitPrice = 500000.0,
                                unit = "عدد"
                            )
                        ),
                        discount = 0.0,
                        taxPercent = 0.0,
                        notes = "بابت تسویه حساب دستمزد طراحی، اجرا و نصب برق ساختمان.",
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
    val formDate = MutableStateFlow(getCurrentTodayDate())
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
                formDate.value = getCurrentTodayDate()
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
                repository.getInvoiceById(invoiceId).first()?.let {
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

    // Update a single item in active form
    fun updateItemInForm(itemId: String, name: String, quantity: String, unitPrice: Double, unit: String) {
        formItems.value = formItems.value.map { item ->
            if (item.id == itemId) {
                item.copy(
                    name = name,
                    quantity = quantity,
                    unitPrice = unitPrice,
                    unit = unit
                )
            } else {
                item
            }
        }
    }

    // Update a single item directly inside a saved invoice
    fun updateInvoiceItemDirect(
        invoice: Invoice,
        itemId: String,
        name: String,
        quantity: String,
        unitPrice: Double,
        unit: String
    ) {
        val updatedItems = invoice.items.map { item ->
            if (item.id == itemId) {
                item.copy(
                    name = name,
                    quantity = quantity,
                    unitPrice = unitPrice,
                    unit = unit
                )
            } else {
                item
            }
        }
        val updatedInvoice = invoice.copy(items = updatedItems)
        viewModelScope.launch {
            repository.updateInvoice(updatedInvoice)
        }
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
            date = formDate.value.ifBlank { getCurrentTodayDate() },
            customerName = formCustomerName.value,
            customerPhone = formCustomerPhone.value,
            customerAddress = formCustomerAddress.value,
            sellerName = formSellerName.value,
            sellerPhone = formSellerPhone.value,
            sellerAddress = formSellerAddress.value,
            items = formItems.value,
            discount = formDiscount.value.toNormalizedDoubleOrNull() ?: 0.0,
            taxPercent = formTaxPercent.value.toNormalizedDoubleOrNull() ?: 0.0,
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

    private fun getCurrentTodayDate(): String {
        return ShamsiCalendar.format(ShamsiCalendar.today())
    }
}
