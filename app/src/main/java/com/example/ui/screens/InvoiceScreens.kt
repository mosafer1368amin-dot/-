package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import java.util.Locale
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Invoice
import com.example.data.InvoiceItem
import com.example.data.extractDouble
import com.example.data.toNormalizedDoubleOrNull
import com.example.ui.InvoiceViewModel
import com.example.ui.Screen
import com.example.ui.formatAmount
import com.example.ui.formatAmountNoCurrency
import com.example.ui.formatQuantity
import com.example.ui.printInvoice
import com.example.ui.shareInvoicePdf
import com.example.ui.toPersianDigits
import com.example.ui.convertToPersianWords
import com.example.ui.PersianPoem
import com.example.ui.getRandomPersianPoem

@Composable
fun InvoiceAppMain(viewModel: InvoiceViewModel) {
    // Force Right-to-Left layout direction for Persian support
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val screen = currentScreen) {
                is Screen.List -> ListScreen(viewModel)
                is Screen.Settings -> SettingsScreen(viewModel)
                is Screen.AddEdit -> AddEditScreen(viewModel, screen.invoiceId)
                is Screen.Detail -> DetailScreen(viewModel, screen.invoiceId)
            }
        }
    }
}

// ----------------------------------------------------------------------------------
// 1. LIST SCREEN (صفحه لیست فاکتورها)
// ----------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(viewModel: InvoiceViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val invoices by viewModel.filteredInvoices.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDeleteConfirmDialog by remember { mutableStateOf<Invoice?>(null) }

    Scaffold(
        modifier = Modifier.testTag("invoice_list_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "خدمات برق محمدرضا شیراوند",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(
                        onClick = { viewModel.navigateTo(Screen.Settings) },
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "تنظیمات",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.navigateTo(Screen.AddEdit(null)) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.testTag("add_invoice_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "فاکتور جدید")
                    Text("فاکتور جدید", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                placeholder = { Text("جستجو بر اساس نام خریدار یا شماره فاکتور...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "جستجو") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "پاک کردن")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_bar"),
                shape = RoundedCornerShape(12.dp)
            )

            if (invoices.isEmpty()) {
                // Empty State
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = "بدون فاکتور",
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                        Text(
                            "هیچ فاکتوری ثبت نشده است",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        Text(
                            "برای شروع، دکمه «فاکتور جدید» را لمس کنید.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Invoices List
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(invoices, key = { it.id }) { invoice ->
                        InvoiceListItemCard(
                            invoice = invoice,
                            onClick = { viewModel.navigateTo(Screen.Detail(invoice.id)) },
                            onDelete = { showDeleteConfirmDialog = invoice },
                            onPrint = { printInvoice(context, invoice) },
                            onShare = { shareInvoicePdf(context, invoice) }
                        )
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirmDialog != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog?.let { viewModel.deleteInvoice(it) }
                        showDeleteConfirmDialog = null
                    }
                ) {
                    Text("بله، حذف شود", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = null }) {
                    Text("انصراف")
                }
            },
            title = { Text("حذف فاکتور", fontWeight = FontWeight.Bold) },
            text = { Text("آیا از حذف فاکتور شماره ${showDeleteConfirmDialog?.invoiceNumber?.toPersianDigits()} به نام ${showDeleteConfirmDialog?.customerName} اطمینان دارید؟ این عملیات غیرقابل بازگشت است.") }
        )
    }
}

@Composable
fun InvoiceListItemCard(
    invoice: Invoice,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onPrint: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("invoice_item_card_${invoice.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    invoice.customerName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    invoice.grandTotal.formatAmount(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("شماره:", fontSize = 12.sp, color = Color.Gray)
                        Text(invoice.invoiceNumber.toPersianDigits(), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("تاریخ:", fontSize = 12.sp, color = Color.Gray)
                        Text(invoice.date.toPersianDigits(), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // Action shortcuts
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onShare,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "اشتراک PDF",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onPrint,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = "چاپ",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "حذف",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------------
// 2. ADD / EDIT SCREEN (صفحه ثبت و ویرایش فاکتور)
// ----------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(viewModel: InvoiceViewModel, invoiceId: Int?) {
    BackHandler { viewModel.navigateTo(Screen.List) }
    val context = LocalContext.current

    // Observe form states
    val formId by viewModel.formId.collectAsStateWithLifecycle()
    val invoiceNumber by viewModel.formInvoiceNumber.collectAsStateWithLifecycle()
    val date by viewModel.formDate.collectAsStateWithLifecycle()
    val customerName by viewModel.formCustomerName.collectAsStateWithLifecycle()
    val customerPhone by viewModel.formCustomerPhone.collectAsStateWithLifecycle()
    val customerAddress by viewModel.formCustomerAddress.collectAsStateWithLifecycle()
    val sellerName by viewModel.formSellerName.collectAsStateWithLifecycle()
    val sellerPhone by viewModel.formSellerPhone.collectAsStateWithLifecycle()
    val sellerAddress by viewModel.formSellerAddress.collectAsStateWithLifecycle()
    val items by viewModel.formItems.collectAsStateWithLifecycle()
    val discount by viewModel.formDiscount.collectAsStateWithLifecycle()
    val taxPercent by viewModel.formTaxPercent.collectAsStateWithLifecycle()
    val notes by viewModel.formNotes.collectAsStateWithLifecycle()
    val bankCardNumber by viewModel.formBankCardNumber.collectAsStateWithLifecycle()
    val bankSheba by viewModel.formBankSheba.collectAsStateWithLifecycle()
    val bankOwnerName by viewModel.formBankOwnerName.collectAsStateWithLifecycle()
    val showDigitalStamp by viewModel.formShowDigitalStamp.collectAsStateWithLifecycle()

    var showAddItemDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<InvoiceItem?>(null) }
    var showShamsiDatePicker by remember { mutableStateOf(false) }

    if (showShamsiDatePicker) {
        ShamsiDatePickerDialog(
            initialDateStr = date,
            onDateSelected = { selectedDate ->
                viewModel.formDate.value = selectedDate
            },
            onDismissRequest = { showShamsiDatePicker = false }
        )
    }

    // Computations
    val subtotal = items.sumOf { it.totalPrice }
    val discountVal = discount.toNormalizedDoubleOrNull() ?: 0.0
    val taxPercentVal = taxPercent.toNormalizedDoubleOrNull() ?: 0.0
    val taxAmount = (subtotal - discountVal).coerceAtLeast(0.0) * (taxPercentVal / 100.0)
    val grandTotal = (subtotal - discountVal).coerceAtLeast(0.0) + taxAmount

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (invoiceId == null) "صدور فاکتور جدید" else "ویرایش فاکتور", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.List) }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (customerName.trim().isEmpty()) {
                                Toast.makeText(context, "لطفاً نام خریدار را وارد کنید", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.saveInvoice()
                            }
                        },
                        modifier = Modifier.testTag("save_invoice_button")
                    ) {
                        Text("ذخیره", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Info Block
            SectionHeader(title = "اطلاعات عمومی فاکتور")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = invoiceNumber,
                            onValueChange = { viewModel.formInvoiceNumber.value = it },
                            label = { Text("شماره فاکتور") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = date.toPersianDigits(),
                                onValueChange = { },
                                label = { Text("تاریخ") },
                                singleLine = true,
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { showShamsiDatePicker = true }) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = "انتخاب تاریخ"
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showShamsiDatePicker = true }
                            )
                        }
                    }
                }
            }

            // Buyer Info Block
            SectionHeader(title = "مشخصات خریدار")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Suggestions from Room database of frequent clients
                    val customers by viewModel.allCustomers.collectAsStateWithLifecycle()
                    if (customers.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Text(
                                text = "مشتریان سابق (جهت تکمیل خودکار ضربه بزنید):",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(customers) { client ->
                                    Row(
                                        modifier = Modifier
                                            .background(
                                                color = if (customerName == client.name) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (customerName == client.name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable {
                                                viewModel.formCustomerName.value = client.name
                                                viewModel.formCustomerPhone.value = client.phone
                                                viewModel.formCustomerAddress.value = client.address
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = if (customerName == client.name) MaterialTheme.colorScheme.primary else Color.Gray
                                        )
                                        Text(
                                            text = client.name,
                                            fontSize = 11.sp,
                                            fontWeight = if (customerName == client.name) FontWeight.Bold else FontWeight.Normal,
                                            color = if (customerName == client.name) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "حذف مشتری",
                                            tint = Color.Gray,
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clickable { viewModel.deleteCustomer(client) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { viewModel.formCustomerName.value = it },
                        label = { Text("نام خریدار *") },
                        singleLine = true,
                        isError = customerName.isEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { viewModel.formCustomerPhone.value = it },
                        label = { Text("شماره تماس") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = customerAddress,
                        onValueChange = { viewModel.formCustomerAddress.value = it },
                        label = { Text("نشانی خریدار") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                }
            }

            // Seller Info Block
            SectionHeader(title = "مشخصات فروشنده")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = sellerName,
                        onValueChange = { viewModel.formSellerName.value = it },
                        label = { Text("نام فروشگاه/فروشنده") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sellerPhone,
                        onValueChange = { viewModel.formSellerPhone.value = it },
                        label = { Text("شماره تماس فروشنده") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sellerAddress,
                        onValueChange = { viewModel.formSellerAddress.value = it },
                        label = { Text("نشانی فروشنده") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                }
            }

            // Bank Info and Stamp Block
            SectionHeader(title = "اطلاعات حساب بانکی و مهر فاکتور")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = bankCardNumber,
                        onValueChange = { viewModel.formBankCardNumber.value = it },
                        label = { Text("شماره کارت بانکی") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bankSheba,
                        onValueChange = { viewModel.formBankSheba.value = it },
                        label = { Text("شماره شبا (IR)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bankOwnerName,
                        onValueChange = { viewModel.formBankOwnerName.value = it },
                        label = { Text("نام صاحب حساب / کارت") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("درج مهر در فاکتور", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                "مهر خدمات برق محمدرضا شیراوند بدون تغییر در پایین پیش‌نمایش و فایل PDF فاکتور درج گردد.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                        Switch(
                            checked = showDigitalStamp,
                            onCheckedChange = { viewModel.formShowDigitalStamp.value = it }
                        )
                    }
                }
            }

            // Items Block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(title = "اقلام کالا و خدمات")
                Button(
                    onClick = { showAddItemDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.testTag("add_item_dialog_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "افزودن کالا")
                        Text("افزودن ردیف", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    if (items.isEmpty()) {
                        Text(
                            "هیچ کالا یا خدماتی به این فاکتور اضافه نشده است. لطفاً دکمه «افزودن ردیف» را بزنید.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        )
                    } else {
                        items.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { editingItem = item }
                                    .padding(vertical = 8.dp)
                                    .testTag("invoice_form_item_row_$idx"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${(idx + 1).toString().toPersianDigits()}- ${item.name}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (item.quantity.trim().isEmpty()) {
                                            "قیمت واحد: ${item.unitPrice.formatAmount()}"
                                        } else {
                                            "تعداد/مقدار: ${item.quantity.formatQuantity()} ${item.unit} × ${item.unitPrice.formatAmount()}"
                                        },
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        item.totalPrice.formatAmount(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    IconButton(
                                        onClick = { editingItem = item },
                                        modifier = Modifier.testTag("edit_item_button_$idx")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "ویرایش ردیف",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.removeItemFromForm(item.id) },
                                        modifier = Modifier.testTag("delete_item_button_$idx")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "حذف آیتم",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            if (idx < items.size - 1) {
                                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }

            // Calculations and Summary Block
            SectionHeader(title = "مبالغ و خلاصه مالی")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Subtotal Display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("جمع کل اقلام:", fontWeight = FontWeight.Medium)
                        Text(subtotal.formatAmount(), fontWeight = FontWeight.Bold)
                    }

                    Divider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Discount Input
                    OutlinedTextField(
                        value = discount,
                        onValueChange = { viewModel.formDiscount.value = it },
                        label = { Text("مبلغ تخفیف (تومان)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (discountVal > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("جمع پس از تخفیف:", fontSize = 13.sp, color = Color.Gray)
                            Text((subtotal - discountVal).coerceAtLeast(0.0).formatAmount(), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                        }
                    }

                    // Tax Input
                    OutlinedTextField(
                        value = taxPercent,
                        onValueChange = { viewModel.formTaxPercent.value = it },
                        label = { Text("درصد مالیات ارزش افزوده (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (taxPercentVal > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("مبلغ مالیات ارزش افزوده (${taxPercentVal.toString().toPersianDigits()}%):", fontSize = 13.sp, color = Color.Gray)
                            Text(taxAmount.formatAmount(), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Grand Total Display
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "مبلغ نهایی قابل پرداخت:",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            grandTotal.formatAmount(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Notes Block
            SectionHeader(title = "توضیحات و یادداشت")
            OutlinedTextField(
                value = notes,
                onValueChange = { viewModel.formNotes.value = it },
                label = { Text("یادداشت پایین فاکتور (مثال: شرایط مرجوعی، شماره کارت و...)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                maxLines = 4
            )

            // Random poem footer notice
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "در انتهای هر فاکتور، یک جمله یا بیت شعر به‌صورت خودکار و تصادفی درج می‌شود.",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }

            // Bottom Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.navigateTo(Screen.List) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("انصراف")
                }
                Button(
                    onClick = {
                        if (customerName.trim().isEmpty()) {
                            Toast.makeText(context, "لطفاً نام خریدار را وارد کنید", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.saveInvoice()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("ثبت و ذخیره", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Add Item Dialog
    if (showAddItemDialog) {
        AddItemDialog(
            onDismiss = { showAddItemDialog = false },
            onConfirm = { name, qty, price, unit ->
                viewModel.addItemToForm(name, qty, price, unit)
                showAddItemDialog = false
            }
        )
    }

    // Edit Single Item Dialog
    editingItem?.let { itemToEdit ->
        AddItemDialog(
            initialItem = itemToEdit,
            onDismiss = { editingItem = null },
            onConfirm = { name, qty, price, unit ->
                viewModel.updateItemInForm(itemToEdit.id, name, qty, price, unit)
                editingItem = null
            }
        )
    }
}

@Composable
fun AddItemDialog(
    initialItem: InvoiceItem? = null,
    onDismiss: () -> Unit,
    onConfirm: (name: String, qty: String, price: Double, unit: String) -> Unit
) {
    val isEditMode = initialItem != null
    val initialPriceStr = remember(initialItem?.id) {
        if (initialItem != null) {
            if (initialItem.unitPrice % 1.0 == 0.0) {
                initialItem.unitPrice.toLong().toString()
            } else {
                initialItem.unitPrice.toString()
            }
        } else {
            ""
        }
    }
    var itemName by remember(initialItem?.id) { mutableStateOf(initialItem?.name ?: "") }
    var itemQty by remember(initialItem?.id) { mutableStateOf(initialItem?.quantity ?: "1") }
    var itemUnit by remember(initialItem?.id) { mutableStateOf(initialItem?.unit ?: "عدد") }
    var itemPrice by remember(initialItem?.id) { mutableStateOf(initialPriceStr) }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (isEditMode) "ویرایش ردیف کالا یا خدمت" else "افزودن ردیف کالا یا خدمت",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("شرح کالا یا خدمات") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("item_name_input")
                )

                Text(
                    "دستمزدهای پیشنهادی برق‌کشی (جهت انتخاب لمس کنید):",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val suggestions = listOf(
                        Triple("سیم‌کشی کامل واحد مسکونی", "45000", "مترمربع"),
                        Triple("نصب کلید و پریز", "35000", "عدد"),
                        Triple("نصب هالوژن و نور مخفی", "50000", "عدد"),
                        Triple("نصب جعبه فیوز و مینیاتوری", "450000", "عدد"),
                        Triple("نصب لوستر و چراغ سقفی", "150000", "عدد"),
                        Triple("سیم‌کشی تلفن، آیفون و آنتن", "120000", "واحد"),
                        Triple("داکت‌کشی کابل‌های برق", "30000", "متر"),
                        Triple("رفع اتصالی و عیب‌یابی برق ساختمان", "350000", "واحد")
                    )
                    suggestions.forEach { (name, price, unit) ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.clickable {
                                itemName = name
                                itemPrice = price
                                itemUnit = unit
                            }
                        ) {
                            Text(
                                text = "$name ($unit)",
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = itemQty,
                        onValueChange = { itemQty = it },
                        label = { Text("تعداد / مقدار") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("item_qty_input")
                    )
                    OutlinedTextField(
                        value = itemUnit,
                        onValueChange = { itemUnit = it },
                        label = { Text("واحد (مثلاً: متر، عدد)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("item_unit_input")
                    )
                }

                // Quick Unit selection chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("واحدهای پرکاربرد:", fontSize = 11.sp, color = Color.Gray)
                    val quickUnits = listOf("عدد", "متر", "مترمربع", "واحد", "شاخه", "کیلوگرم", "جعبه")
                    quickUnits.forEach { unit ->
                        val isSelected = itemUnit == unit
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.clickable {
                                itemUnit = unit
                            }
                        ) {
                            Text(
                                text = unit,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = itemPrice,
                    onValueChange = { itemPrice = it },
                    label = { Text("قیمت واحد (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("item_price_input")
                )

                // Auto-calculation of item total price inside the dialog
                val qtyVal = itemQty.extractDouble()
                val priceVal = itemPrice.toNormalizedDoubleOrNull() ?: 0.0
                val rowTotal = qtyVal * priceVal
                if (rowTotal > 0.0) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "محاسبه قیمت کل ردیف:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = rowTotal.formatAmount(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_item_button")
                    ) {
                        Text("انصراف")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val qty = itemQty.trim()
                            val rawPrice = itemPrice.trim()
                            val parsedPrice = if (rawPrice.isEmpty()) 0.0 else rawPrice.toNormalizedDoubleOrNull()
                            val unitStr = if (qty.isEmpty()) itemUnit.trim() else itemUnit.trim().ifEmpty { "عدد" }
                            if (itemName.trim().isEmpty()) {
                                Toast.makeText(context, "لطفاً شرح کالا یا خدمات را وارد کنید", Toast.LENGTH_SHORT).show()
                            } else if (parsedPrice == null || parsedPrice < 0.0) {
                                Toast.makeText(context, "لطفاً قیمت واحد معتبری وارد کنید", Toast.LENGTH_SHORT).show()
                            } else {
                                onConfirm(itemName.trim(), qty, parsedPrice, unitStr)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("confirm_item_button")
                    ) {
                        Text(if (isEditMode) "ذخیره تغییرات" else "افزودن")
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------------
// 3. DETAIL / PREVIEW SCREEN (صفحه جزئیات و پیش‌نمایش فاکتور)
// ----------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(viewModel: InvoiceViewModel, invoiceId: Int) {
    BackHandler { viewModel.navigateTo(Screen.List) }
    val context = LocalContext.current
    val allInvoices by viewModel.allInvoices.collectAsStateWithLifecycle()
    val invoice = allInvoices.find { it.id == invoiceId }

    var footerPoem by remember(invoiceId) { mutableStateOf(getRandomPersianPoem()) }
    var editingDetailItem by remember { mutableStateOf<InvoiceItem?>(null) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isSpeakingState by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val speechListener = TextToSpeech.OnInitListener { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.let { textToSpeech ->
                    val result = textToSpeech.setLanguage(Locale("fa", "IR"))
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        textToSpeech.setLanguage(Locale("fa"))
                    }
                    
                    textToSpeech.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            isSpeakingState = true
                        }
                        override fun onDone(utteranceId: String?) {
                            isSpeakingState = false
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            isSpeakingState = false
                        }
                        override fun onError(utteranceId: String?, errorCode: Int) {
                            isSpeakingState = false
                        }
                    })
                }
            }
        }
        val textToSpeechInstance = TextToSpeech(context, speechListener)
        tts = textToSpeechInstance

        onDispose {
            textToSpeechInstance.stop()
            textToSpeechInstance.shutdown()
        }
    }

    val speakInvoice: (Invoice) -> Unit = { inv ->
        tts?.let { speechEngine ->
            val stringBuilder = StringBuilder()
            stringBuilder.append("پیش‌نمایش صوتی فاکتور. ")
            val invoiceNumWords = inv.invoiceNumber.toLongOrNull()?.let { convertToPersianWords(it) } ?: inv.invoiceNumber.toPersianDigits()
            stringBuilder.append("فاکتور شماره $invoiceNumWords. ")
            stringBuilder.append("خریدار: ${inv.customerName}. ")
            if (inv.customerPhone.isNotEmpty()) {
                stringBuilder.append("تلفن خریدار: ${inv.customerPhone.toPersianDigits()}. ")
            }
            stringBuilder.append("تاریخ صدور فاکتور: ${inv.date.toPersianDigits()}. ")
            
            stringBuilder.append("اقلام فاکتور به شرح زیر است. ")
            inv.items.forEachIndexed { index, item ->
                val itemNumText = convertToPersianWords((index + 1).toLong())
                stringBuilder.append("مورد $itemNumText: ${item.name}. ")
                if (item.quantity.trim().isNotEmpty()) {
                    val qtyDouble = item.quantity.toDoubleOrNull()
                    val qtyWords = if (qtyDouble != null) convertToPersianWords(qtyDouble.toLong()) else item.quantity.toPersianDigits()
                    stringBuilder.append("تعداد: $qtyWords ${item.unit}. ")
                }
                val unitPriceWords = convertToPersianWords(item.unitPrice.toLong())
                stringBuilder.append("قیمت واحد: $unitPriceWords تومان. ")
                val totalPriceWords = convertToPersianWords(item.totalPrice.toLong())
                stringBuilder.append("قیمت کل: $totalPriceWords تومان. ")
            }
            
            val subtotalWords = convertToPersianWords(inv.subtotal.toLong())
            stringBuilder.append("جمع کل اقلام فاکتور: $subtotalWords تومان. ")
            if (inv.discount > 0) {
                val discountWords = convertToPersianWords(inv.discount.toLong())
                stringBuilder.append("مبلغ تخفیف: $discountWords تومان. ")
            }
            if (inv.taxAmount > 0) {
                val taxWords = convertToPersianWords(inv.taxAmount.toLong())
                stringBuilder.append("مالیات: $taxWords تومان. ")
            }
            val grandTotalWords = convertToPersianWords(inv.grandTotal.toLong())
            stringBuilder.append("مبلغ نهایی قابل پرداخت: $grandTotalWords تومان. ")
            
            if (inv.sellerName.isNotEmpty()) {
                stringBuilder.append("صادر کننده: ${inv.sellerName}. ")
            }
            stringBuilder.append("با تشکر از خرید شما. ")
            if (footerPoem.secondLine.isBlank()) {
                stringBuilder.append("${footerPoem.firstLine}.")
            } else {
                stringBuilder.append("${footerPoem.firstLine}، ${footerPoem.secondLine}.")
            }
            
            val textToSpeak = stringBuilder.toString()
            speechEngine.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "InvoiceTTS")
            isSpeakingState = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("پیش‌نمایش فاکتور", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.List) }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = {
                    invoice?.let { inv ->
                        IconButton(onClick = {
                            if (isSpeakingState) {
                                tts?.stop()
                                isSpeakingState = false
                            } else {
                                speakInvoice(inv)
                            }
                        }) {
                            Icon(
                                imageVector = if (isSpeakingState) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = "شنیدن صوتی فاکتور",
                                tint = if (isSpeakingState) Color.Red else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = { viewModel.navigateTo(Screen.AddEdit(invoiceId)) }) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "ویرایش")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (invoice == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("فاکتور مورد نظر یافت نشد.", color = Color.Red)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Scrollable Invoice Body (Paper Visual)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxSize(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, Color(0xFFE0E0E0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Invoice Title Block
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        "شماره فاکتور: ${invoice.invoiceNumber.toPersianDigits()}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Text(
                                        "تاریخ صدور: ${invoice.date.toPersianDigits()}",
                                        fontSize = 12.sp,
                                        color = Color.Black
                                    )
                                }
                                Text(
                                    "فاکتور فروش",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                                        .padding(vertical = 4.dp, horizontal = 16.dp)
                                )
                                Text(
                                    "خدمات برق ساختمان محمدرضا شیراوند",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                )
                            }

                            Divider(color = Color.Black, thickness = 1.5.dp)

                            // Seller info
                            SellerBuyerMetaRow(
                                title = "مشخصات فروشنده",
                                nameLabel = "نام فروشگاه/فروشنده: ",
                                nameVal = invoice.sellerName,
                                phoneLabel = "تلفن تماس: ",
                                phoneVal = invoice.sellerPhone,
                                addressLabel = "نشانی فروشنده: ",
                                addressVal = invoice.sellerAddress
                            )

                            // Buyer info
                            SellerBuyerMetaRow(
                                title = "مشخصات خریدار",
                                nameLabel = "نام خریدار: ",
                                nameVal = invoice.customerName,
                                phoneLabel = "تلفن تماس: ",
                                phoneVal = invoice.customerPhone,
                                addressLabel = "نشانی خریدار: ",
                                addressVal = invoice.customerAddress
                            )

                            // Table Header & Rows (Unified continuous grid style)
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "مشخصات کالا یا خدمات معامله",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "برای ویرایش هر سطر لمس کنید",
                                        fontSize = 9.5.sp,
                                        color = Color.Gray
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                                ) {
                                    // Header Row
                                    Row(
                                        modifier = Modifier
                                            .background(Color(0xFFF2F5F9))
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("ردیف", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(0.5f).padding(vertical = 8.dp, horizontal = 2.dp), textAlign = TextAlign.Center)
                                        Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Gray))
                                        Text("شرح کالا یا خدمات", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(2f).padding(vertical = 8.dp, horizontal = 4.dp))
                                        Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Gray))
                                        Text("تعداد", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(0.6f).padding(vertical = 8.dp, horizontal = 2.dp), textAlign = TextAlign.Center)
                                        Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Gray))
                                        Text("قیمت واحد", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1.1f).padding(vertical = 8.dp, horizontal = 2.dp), textAlign = TextAlign.Center)
                                        Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.Gray))
                                        Text("قیمت کل", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1.3f).padding(vertical = 8.dp, horizontal = 2.dp), textAlign = TextAlign.Center)
                                    }

                                    // Table Rows
                                    invoice.items.forEachIndexed { index, item ->
                                        Divider(color = Color.Gray, thickness = 1.dp)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(IntrinsicSize.Min)
                                                .clickable { editingDetailItem = item }
                                                .testTag("detail_item_row_$index"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                (index + 1).toString().toPersianDigits(),
                                                fontSize = 11.sp,
                                                color = Color.Black,
                                                modifier = Modifier.weight(0.5f).padding(vertical = 8.dp, horizontal = 2.dp),
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.LightGray))
                                            Text(
                                                item.name,
                                                fontSize = 11.sp,
                                                color = Color.Black,
                                                modifier = Modifier.weight(2f).padding(vertical = 8.dp, horizontal = 4.dp)
                                            )
                                            Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.LightGray))
                                            Text(
                                                if (item.quantity.trim().isEmpty()) "" else "${item.quantity.formatQuantity()} ${item.unit}",
                                                fontSize = 11.sp,
                                                color = Color.Black,
                                                modifier = Modifier.weight(0.6f).padding(vertical = 8.dp, horizontal = 2.dp),
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.LightGray))
                                            Text(
                                                item.unitPrice.formatAmountNoCurrency(),
                                                fontSize = 11.sp,
                                                color = Color.Black,
                                                modifier = Modifier.weight(1.1f).padding(vertical = 8.dp, horizontal = 2.dp),
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color.LightGray))
                                            Text(
                                                item.totalPrice.formatAmountNoCurrency(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black,
                                                modifier = Modifier.weight(1.3f).padding(vertical = 8.dp, horizontal = 2.dp),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            // Summary Box (Aligned Right in RTL)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(260.dp)
                                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp)),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    InvoiceSummaryTextRow("جمع کل اقلام:", invoice.subtotal.formatAmountNoCurrency())
                                    InvoiceSummaryTextRow("تخفیف:", invoice.discount.formatAmountNoCurrency())
                                    InvoiceSummaryTextRow("مالیات (${invoice.taxPercent.toString().toPersianDigits()}%):", invoice.taxAmount.formatAmountNoCurrency())
                                    Row(
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                            .padding(8.dp)
                                            .fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("مبلغ قابل پرداخت:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                        Text(invoice.grandTotal.formatAmountNoCurrency() + " تومان", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }

                            // Bank Details Display
                            if (invoice.bankCardNumber.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF0F4F8), RoundedCornerShape(4.dp))
                                        .border(0.5.dp, Color(0xFFADC4DC), RoundedCornerShape(4.dp))
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("اطلاعات حساب بانکی جهت تسویه:", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF1B4965))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TextButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    val clip = ClipData.newPlainText("Card Number", invoice.bankCardNumber)
                                                    clipboard.setPrimaryClip(clip)
                                                    Toast.makeText(context, "شماره کارت کپی شد!", Toast.LENGTH_SHORT).show()
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(24.dp)
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "کپی کارت", modifier = Modifier.size(12.dp), tint = Color(0xFF1B4965))
                                                Spacer(Modifier.width(2.dp))
                                                Text("کپی کارت", fontSize = 9.sp, color = Color(0xFF1B4965))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Column {
                                            Text("شماره کارت:", fontSize = 8.sp, color = Color.Gray)
                                            Text(invoice.bankCardNumber.chunked(4).joinToString("-").toPersianDigits(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                        if (invoice.bankOwnerName.isNotEmpty()) {
                                            Column {
                                                Text("صاحب حساب:", fontSize = 8.sp, color = Color.Gray)
                                                Text(invoice.bankOwnerName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                    }
                                    if (invoice.bankSheba.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Column {
                                            Text("شماره شبا (IR):", fontSize = 8.sp, color = Color.Gray)
                                            Text(invoice.bankSheba.toPersianDigits(), fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                                        }
                                    }
                                }
                            }

                            // Notes display
                            if (invoice.notes.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF9F9F9), RoundedCornerShape(4.dp))
                                        .border(0.5.dp, Color.LightGray)
                                        .padding(10.dp)
                                ) {
                                    Text("توضیحات فاکتور:", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.DarkGray)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(invoice.notes, fontSize = 10.sp, color = Color.Black)
                                }
                            }

                            // Signatures
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp, bottom = 16.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (invoice.showDigitalStamp) {
                                        DigitalStamp()
                                        Spacer(modifier = Modifier.height(8.dp))
                                    } else {
                                        Spacer(modifier = Modifier.height(40.dp))
                                    }
                                    Text("مهر و امضای فروشنده", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(modifier = Modifier.height(if (invoice.showDigitalStamp) 112.dp else 40.dp))
                                    Text("مهر و امضای خریدار", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                                }
                            }

                            // Random Persian Poem Footer
                            InvoicePoemFooter(
                                poem = footerPoem,
                                onRefreshPoem = {
                                    footerPoem = getRandomPersianPoem(exclude = footerPoem)
                                }
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Play/Stop Audio Button
                        Button(
                            onClick = {
                                if (isSpeakingState) {
                                    tts?.stop()
                                    isSpeakingState = false
                                } else {
                                    speakInvoice(invoice)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSpeakingState) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (isSpeakingState) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSpeakingState) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                    contentDescription = "شنیدن صوتی فاکتور"
                                )
                                Text(
                                    text = if (isSpeakingState) "توقف خوانش صوتی فاکتور" else "شنیدن صوتی مشخصات فاکتور 🔊",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val poemShareBlock = buildString {
                                        append("« ")
                                        append(footerPoem.firstLine)
                                        if (footerPoem.secondLine.isNotBlank()) {
                                            append("\n")
                                            append(footerPoem.secondLine)
                                        }
                                        append(" »")
                                        if (footerPoem.poet.isNotBlank()) {
                                            append("\n— ")
                                            append(footerPoem.poet)
                                        }
                                    }
                                    val shareText = """
                                        📌 فاکتور فروش شماره ${invoice.invoiceNumber.toPersianDigits()}
                                        👤 خریدار: ${invoice.customerName}
                                        📅 تاریخ: ${invoice.date.toPersianDigits()}
                                        -------------------------
                                        ${invoice.items.mapIndexed { i, item ->
                                            val qtyPart = if (item.quantity.trim().isEmpty()) "" else " (${item.quantity.formatQuantity()} ${item.unit})"
                                            "${(i+1).toString().toPersianDigits()}- ${item.name}$qtyPart : ${item.totalPrice.formatAmount()}"
                                        }.joinToString("\n")}
                                        -------------------------
                                        💵 جمع کل اقلام: ${invoice.subtotal.formatAmount()}
                                        🎁 تخفیف: ${invoice.discount.formatAmount()}
                                        📊 مالیات: ${invoice.taxAmount.formatAmount()}
                                        💰 مبلغ نهایی قابل پرداخت: ${invoice.grandTotal.formatAmount()}
                                        
                                        🙏 با تشکر از اعتماد شما!

                                        $poemShareBlock
                                    """.trimIndent()

                                    val sendIntent: Intent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "ارسال فاکتور")
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier.weight(0.9f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Share, contentDescription = "ارسال متن", modifier = Modifier.size(14.dp))
                                    Text("ارسال متن", fontSize = 11.sp)
                                }
                            }

                            OutlinedButton(
                                onClick = { shareInvoicePdf(context, invoice, footerPoem) },
                                modifier = Modifier.weight(1.1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Share, contentDescription = "اشتراک PDF", modifier = Modifier.size(14.dp))
                                    Text("اشتراک PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = { printInvoice(context, invoice, footerPoem) },
                                modifier = Modifier.weight(1.2f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Print, contentDescription = "چاپ PDF", modifier = Modifier.size(14.dp))
                                    Text("چاپ / خروجی PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val currentInvoice = invoice
    val itemToEdit = editingDetailItem
    if (currentInvoice != null && itemToEdit != null) {
        AddItemDialog(
            initialItem = itemToEdit,
            onDismiss = { editingDetailItem = null },
            onConfirm = { name, qty, price, unit ->
                viewModel.updateInvoiceItemDirect(
                    invoice = currentInvoice,
                    itemId = itemToEdit.id,
                    name = name,
                    quantity = qty,
                    unitPrice = price,
                    unit = unit
                )
                editingDetailItem = null
                Toast.makeText(context, "ردیف با موفقیت ویرایش شد", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun SellerBuyerMetaRow(
    title: String,
    nameLabel: String,
    nameVal: String,
    phoneLabel: String,
    phoneVal: String,
    addressLabel: String,
    addressVal: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF9F9F9), RoundedCornerShape(4.dp))
            .border(0.5.dp, Color.LightGray)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row {
                Text(nameLabel, fontSize = 10.sp, color = Color.Gray)
                Text(nameVal.ifEmpty { "---" }, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
            Row {
                Text(phoneLabel, fontSize = 10.sp, color = Color.Gray)
                Text(phoneVal.toPersianDigits().ifEmpty { "---" }, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
        Row {
            Text(addressLabel, fontSize = 10.sp, color = Color.Gray)
            Text(addressVal.ifEmpty { "---" }, fontSize = 10.sp, color = Color.Black)
        }
    }
}

@Composable
fun InvoiceSummaryTextRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 11.sp, color = Color.DarkGray)
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Black)
    }
}

// ----------------------------------------------------------------------------------
// 4. SETTINGS SCREEN (صفحه تنظیمات فروشگاه)
// ----------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: InvoiceViewModel) {
    BackHandler { viewModel.navigateTo(Screen.List) }
    val context = LocalContext.current
    var sellerName by remember { mutableStateOf(viewModel.settingsManager.sellerName) }
    var sellerPhone by remember { mutableStateOf(viewModel.settingsManager.sellerPhone) }
    var sellerAddress by remember { mutableStateOf(viewModel.settingsManager.sellerAddress) }
    var defaultTax by remember { mutableStateOf(viewModel.settingsManager.defaultTax.toInt().toString()) }
    var bankCardNumber by remember { mutableStateOf(viewModel.settingsManager.bankCardNumber) }
    var bankSheba by remember { mutableStateOf(viewModel.settingsManager.bankSheba) }
    var bankOwnerName by remember { mutableStateOf(viewModel.settingsManager.bankOwnerName) }
    var showDigitalStamp by remember { mutableStateOf(viewModel.settingsManager.showDigitalStamp) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تنظیمات پیش‌فرض فروشگاه", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.List) }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "مشخصاتی که در این بخش وارد می‌کنید به صورت خودکار روی تمامی فاکتورهای جدید اعمال خواهند شد تا نیازی به تایپ مجدد نداشته باشید.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                lineHeight = 20.sp
            )

            SectionHeader("اطلاعات فروشنده")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = sellerName,
                        onValueChange = { sellerName = it },
                        label = { Text("نام فروشگاه / فروشنده پیش‌فرض") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sellerPhone,
                        onValueChange = { sellerPhone = it },
                        label = { Text("شماره تماس پیش‌فرض") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sellerAddress,
                        onValueChange = { sellerAddress = it },
                        label = { Text("نشانی فروشگاه پیش‌فرض") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    OutlinedTextField(
                        value = defaultTax,
                        onValueChange = { defaultTax = it },
                        label = { Text("درصد مالیات ارزش افزوده پیش‌فرض (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SectionHeader("اطلاعات حساب بانکی و تسویه")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = bankCardNumber,
                        onValueChange = { bankCardNumber = it },
                        label = { Text("شماره کارت بانکی پیش‌فرض") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bankSheba,
                        onValueChange = { bankSheba = it },
                        label = { Text("شماره شبا (مثال: IR۰۱۲۰۰...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bankOwnerName,
                        onValueChange = { bankOwnerName = it },
                        label = { Text("نام صاحب حساب / کارت") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SectionHeader("مهر و امضای دیجیتال")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("درج مهر در فاکتور چاپی", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "مهر خدمات برق محمدرضا شیراوند بدون تغییر به طور خودکار در پایین پیش‌نمایش و فایل PDF فاکتور درج گردد.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                    Switch(
                        checked = showDigitalStamp,
                        onCheckedChange = { showDigitalStamp = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.settingsManager.sellerName = sellerName
                    viewModel.settingsManager.sellerPhone = sellerPhone
                    viewModel.settingsManager.sellerAddress = sellerAddress
                    viewModel.settingsManager.defaultTax = defaultTax.toFloatOrNull() ?: 0f
                    viewModel.settingsManager.bankCardNumber = bankCardNumber
                    viewModel.settingsManager.bankSheba = bankSheba
                    viewModel.settingsManager.bankOwnerName = bankOwnerName
                    viewModel.settingsManager.showDigitalStamp = showDigitalStamp
                    Toast.makeText(context, "تنظیمات با موفقیت ذخیره شد", Toast.LENGTH_SHORT).show()
                    viewModel.navigateTo(Screen.List)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_settings_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("ذخیره تنظیمات پیش‌فرض", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

// Helper components
@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
fun DigitalStamp() {
    Image(
        painter = painterResource(id = R.drawable.stamp_mohammadreza),
        contentDescription = "مهر خدمات برق محمدرضا شیراوند",
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .width(156.dp)
            .aspectRatio(1.5f)
            .testTag("digital_stamp_image")
    )
}

@Composable
fun InvoicePoemFooter(
    poem: PersianPoem,
    onRefreshPoem: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0F4FA), RoundedCornerShape(8.dp))
            .border(1.5.dp, Color(0xFF1B365D).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("invoice_poem_footer"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = if (poem.secondLine.isBlank()) {
                "« ${poem.firstLine} »"
            } else {
                "« ${poem.firstLine}\n${poem.secondLine} »"
            },
            fontSize = 12.5.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B365D),
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (poem.poet.isNotBlank()) {
                Text(
                    text = "— ${poem.poet}",
                    fontSize = 11.sp,
                    color = Color(0xFF334E68),
                    fontWeight = FontWeight.Medium
                )
            }
            IconButton(
                onClick = onRefreshPoem,
                modifier = Modifier.testTag("refresh_poem_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "تغییر تصادفی شعر یا جمله",
                    tint = Color(0xFF1B365D),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
