package application.usecase.product

import domain.model.Product
import domain.repository.MovementRepository
import domain.repository.ProductRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertFailsWith

class DeleteProductUseCaseTest {
    private val productRepository = mockk<ProductRepository>()
    private val movementRepository = mockk<MovementRepository>()
    private val useCase = DeleteProductUseCase(productRepository, movementRepository)

    @Test
    fun `delete succeeds if no movements exist`() {
        every { movementRepository.getByProduct(1) } returns emptyList()
        every { productRepository.delete(1) } returns true

        useCase.execute(1)

        verify { productRepository.delete(1) }
    }

    @Test
    fun `delete fails if movements exist`() {
        every { movementRepository.getByProduct(1) } returns listOf(mockk(), mockk())

        assertFailsWith<IllegalArgumentException> {
            useCase.execute(1)
        }
    }
}

