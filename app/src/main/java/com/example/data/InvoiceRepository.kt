package com.example.data

import kotlinx.coroutines.flow.Flow

class InvoiceRepository(
    private val invoiceDao: InvoiceDao,
    private val customerDao: CustomerDao
) {
    val allInvoices: Flow<List<Invoice>> = invoiceDao.getAllInvoices()
    val allCustomers: Flow<List<Customer>> = customerDao.getAllCustomers()

    fun getInvoiceById(id: Int): Flow<Invoice?> {
        return invoiceDao.getInvoiceById(id)
    }

    suspend fun insertInvoice(invoice: Invoice): Long {
        return invoiceDao.insertInvoice(invoice)
    }

    suspend fun updateInvoice(invoice: Invoice) {
        invoiceDao.updateInvoice(invoice)
    }

    suspend fun deleteInvoice(invoice: Invoice) {
        invoiceDao.deleteInvoice(invoice)
    }

    suspend fun deleteInvoiceById(id: Int) {
        invoiceDao.deleteInvoiceById(id)
    }

    // Customer operations
    fun getCustomerById(id: Int): Flow<Customer?> {
        return customerDao.getCustomerById(id)
    }

    suspend fun insertCustomer(customer: Customer): Long {
        return customerDao.insertCustomer(customer)
    }

    suspend fun updateCustomer(customer: Customer) {
        customerDao.updateCustomer(customer)
    }

    suspend fun deleteCustomer(customer: Customer) {
        customerDao.deleteCustomer(customer)
    }

    suspend fun deleteCustomerById(id: Int) {
        customerDao.deleteCustomerById(id)
    }
}
