package com.example

import com.example.data.Invoice
import com.example.ui.generateInvoiceHtml
import com.example.ui.getRandomPersianPoem
import com.example.ui.persianPoems
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PersianPoemTest {

    @Test
    fun getRandomPersianPoem_excludesPreviousPoemWhenProvided() {
        val first = persianPoems.first()
        repeat(20) {
            val next = getRandomPersianPoem(exclude = first)
            assertNotEquals(first, next)
        }
    }

    @Test
    fun generateInvoiceHtml_includesRandomPoemAtEnd() {
        val invoice = Invoice(
            invoiceNumber = "1001",
            date = "1405/09/08",
            customerName = "مشتری نمونه"
        )
        val html = generateInvoiceHtml(invoice)
        val hasPoem = persianPoems.any { poem ->
            html.contains(poem.firstLine) &&
                html.contains(poem.secondLine) &&
                html.contains(poem.poet)
        }
        assertTrue("Generated invoice HTML should contain a poem from persianPoems", hasPoem)
    }
}
