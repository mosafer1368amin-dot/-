package com.example.data

data class InvoiceItem(
    val id: String,
    val name: String,
    val quantity: String,
    val unitPrice: Double,
    val unit: String = "عدد"
) {
    val totalPrice: Double get() = quantity.extractDouble() * unitPrice
}

fun String.extractDouble(): Double {
    val englishDigits = this.map { char ->
        when (char) {
            '۰', '0', '٠' -> '0'
            '۱', '1', '١' -> '1'
            '۲', '2', '٢' -> '2'
            '۳', '3', '٣' -> '3'
            '۴', '4', '٤' -> '4'
            '۵', '5', '٥' -> '5'
            '۶', '6', '٦' -> '6'
            '۷', '7', '٧' -> '7'
            '۸', '8', '٨' -> '8'
            '۹', '9', '٩' -> '9'
            '٫', '/' -> '.'
            else -> char
        }
    }.joinToString("")

    val regex = Regex("""\d+(\.\d+)?""")
    val match = regex.find(englishDigits)
    return match?.value?.toDoubleOrNull() ?: 0.0
}
