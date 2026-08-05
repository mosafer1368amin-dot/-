package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "invoices")
@TypeConverters(Converters::class)
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val date: String,
    val customerName: String,
    val customerPhone: String = "",
    val customerAddress: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val sellerAddress: String = "",
    val items: List<InvoiceItem> = emptyList(),
    val discount: Double = 0.0,
    val taxPercent: Double = 0.0,
    val notes: String = "",
    val bankCardNumber: String = "",
    val bankSheba: String = "",
    val bankOwnerName: String = "",
    val showDigitalStamp: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
) {
    val subtotal: Double
        get() = items.sumOf { it.totalPrice }

    val taxAmount: Double
        get() {
            val base = subtotal - discount
            return if (base > 0) base * (taxPercent / 100.0) else 0.0
        }

    val grandTotal: Double
        get() = (subtotal - discount) + taxAmount
}
