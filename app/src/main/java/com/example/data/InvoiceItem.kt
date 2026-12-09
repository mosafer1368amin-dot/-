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
    return match?.value?.toDoubleOrNull() ?: 1.0
}

fun String.toNormalizedDoubleOrNull(): Double? {
    val normalized = this.trim()
        .replace("۰", "0").replace("٠", "0")
        .replace("۱", "1").replace("١", "1")
        .replace("۲", "2").replace("٢", "2")
        .replace("۳", "3").replace("٣", "3")
        .replace("۴", "4").replace("٤", "4")
        .replace("۵", "5").replace("٥", "5")
        .replace("۶", "6").replace("٦", "6")
        .replace("۷", "7").replace("٧", "7")
        .replace("۸", "8").replace("٨", "8")
        .replace("۹", "9").replace("٩", "9")
        .replace("٫", ".")
        .replace(",", "")
        .replace("٬", "")
    return normalized.toDoubleOrNull()
}
