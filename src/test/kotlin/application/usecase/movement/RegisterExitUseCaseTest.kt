package application.usecase.movement

import domain.model.Product
import domain.repository.MovementRepository
import domain.repository.ProductRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RegisterExitUseCaseTest {
    private val productRepository = mockk<ProductRepository>()
    private val movementRepository = mockk<MovementRepository>()
    private val useCase = RegisterExitUseCase(productRepository, movementRepository)

    @Test
    fun `exit succeeds and updates stock`() {
        val product = Product(
            id = 1,
            name = "Mouse",
            description = "Wireless",
            category = null,
            price = 50.0,
            currentStock = 10,
            minimumStock = 1,
            unit = "unit",
        )

        every { productRepository.getById(1) } returns product
        every { productRepository.update(any()) } returns product.copy(currentStock = 7)
        every { movementRepository.save(any()) } returns mockk()

        useCase.execute(1, 3, "Sale")

        verify { productRepository.update(any()) }
    }

    @Test
    fun `exit with stock negative allowed`() {
        val product = Product(
            id = 1,
            name = "Mouse",
            description = "Wireless",
            category = null,
            price = 50.0,
            currentStock = 2,
            minimumStock = 1,
            unit = "unit",
        )

        every { productRepository.getById(1) } returns product
        every { productRepository.update(any()) } returns product.copy(currentStock = -3)
        every { movementRepository.save(any()) } returns mockk()

        useCase.execute(1, 5, "Overage sale")

        verify { productRepository.update(any()) }
    }

    @Test
    fun `exit fails if product not found`() {
        every { productRepository.getById(999) } returns null

        assertFailsWith<IllegalArgumentException> {
            useCase.execute(999, 1, "Sale")
        }
    }
}

