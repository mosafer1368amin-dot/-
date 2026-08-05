package com.example.data

data class InvoiceItem(
    val id: String,
    val name: String,
    val quantity: Double,
    val unitPrice: Double
) {
    val totalPrice: Double get() = quantity * unitPrice
}
