package application.usecase.product

import domain.model.Product
import domain.repository.ProductRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CreateProductUseCaseTest {
    private val productRepository = mockk<ProductRepository>()
    private val useCase = CreateProductUseCase(productRepository)

    @Test
    fun `create product succeeds with unique name`() {
        val product = Product(
            name = "Keyboard",
            description = "Mechanical",
            category = null,
            price = 100.0,
            currentStock = 5,
            minimumStock = 2,
            unit = "unit",
        )

        val savedProduct = product.copy(id = 1)

        every { productRepository.getAll() } returns emptyList()
        every { productRepository.save(product) } returns savedProduct

        val result = useCase.execute(product)

        assertEquals(1, result.id)
        verify { productRepository.save(product) }
    }

    @Test
    fun `create product fails with duplicate name`() {
        val product = Product(
            name = "Keyboard",
            description = "Mechanical",
            category = null,
            price = 100.0,
            currentStock = 5,
            minimumStock = 2,
            unit = "unit",
        )

        val existing = product.copy(id = 1)

        every { productRepository.getAll() } returns listOf(existing)

        assertFailsWith<IllegalArgumentException> {
            useCase.execute(product)
        }
    }

    @Test
    fun `create product succeeds with unique barcode`() {
        val product = Product(
            name = "Cable HDMI",
            barcode = "7791234567890",
            description = "2 meters",
            category = null,
            price = 12.0,
            currentStock = 20,
            minimumStock = 5,
            unit = "unit",
        )

        every { productRepository.getAll() } returns emptyList()
        every { productRepository.getByBarcode("7791234567890") } returns null
        every { productRepository.save(product) } returns product.copy(id = 7)

        val result = useCase.execute(product)

        assertEquals(7, result.id)
        verify { productRepository.getByBarcode("7791234567890") }
        verify { productRepository.save(product) }
    }

    @Test
    fun `create product fails with duplicate barcode`() {
        val product = Product(
            name = "Cable HDMI",
            barcode = "7791234567890",
            description = "2 meters",
            category = null,
            price = 12.0,
            currentStock = 20,
            minimumStock = 5,
            unit = "unit",
        )

        every { productRepository.getAll() } returns emptyList()
        every { productRepository.getByBarcode("7791234567890") } returns product.copy(id = 9)

        assertFailsWith<IllegalArgumentException> {
            useCase.execute(product)
        }
    }
}

