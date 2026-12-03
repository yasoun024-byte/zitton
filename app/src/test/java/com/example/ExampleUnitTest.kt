package com.example

import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.repository.CatalogDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun all69WilayasArePresentAndUnique() {
        val wilayas = CatalogDataSource.wilayas
        assertEquals(69, wilayas.size)
        val codes = wilayas.map { it.code }.toSet()
        assertEquals(69, codes.size)
        for (i in 1..69) {
            val expected = i.toString().padStart(2, '0')
            assertTrue("Missing wilaya code $expected", codes.contains(expected))
        }
    }

    @Test
    fun catalogHasProductsArticlesAndElectronicPayments() {
        assertTrue(CatalogDataSource.products.size >= 8)
        assertTrue(CatalogDataSource.articles.size >= 5)
        assertTrue(PaymentMethod.entries.count { it.isElectronic } >= 3)
        assertEquals(6, OrderStatus.entries.size)
    }
}
