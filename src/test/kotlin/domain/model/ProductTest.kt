package domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ProductTest {
    @Test
    fun `product can have negative stock`() {
        val product = Product(
            name = "Keyboard",
            description = "Mechanical keyboard",
            category = null,
            price = 100.0,
            currentStock = -1,
            minimumStock = 1,
            unit = "unit",
        )

        assertEquals(-1, product.currentStock)
    }

    @Test
    fun `product cannot have negative minimum stock`() {
        assertFailsWith<IllegalArgumentException> {
            Product(
                name = "Mouse",
                description = "Wireless mouse",
                category = null,
                price = 50.0,
                currentStock = 10,
                minimumStock = -1,
                unit = "unit",
            )
        }
    }

    @Test
    fun `entry increases stock`() {
        val product = sampleProduct(currentStock = 5)

        val updated = product.entry(3)

        assertEquals(8, updated.currentStock)
    }

    @Test
    fun `exit decreases stock`() {
        val product = sampleProduct(currentStock = 5)

        val updated = product.exit(2)

        assertEquals(3, updated.currentStock)
    }

    @Test
    fun `exit can drive stock below zero`() {
        val product = sampleProduct(currentStock = 2)

        val updated = product.exit(5)

        assertEquals(-3, updated.currentStock)
    }

    @Test
    fun `adjust stock sets absolute value`() {
        val product = sampleProduct(currentStock = 5)

        val updated = product.adjustStock(-7)

        assertEquals(-7, updated.currentStock)
    }

    @Test
    fun `product accepts barcode when has valid length`() {
        val product = sampleProduct(currentStock = 5).copy(barcode = "7791234567890")

        assertEquals("7791234567890", product.barcode)
    }

    @Test
    fun `product rejects too short barcode`() {
        assertFailsWith<IllegalArgumentException> {
            sampleProduct(currentStock = 5).copy(barcode = "123")
        }
    }

    private fun sampleProduct(currentStock: Int) = Product(
        name = "Product",
        description = "Description",
        category = Category(name = "Category"),
        price = 10.0,
        currentStock = currentStock,
        minimumStock = 2,
        unit = "unit",
    )
}



