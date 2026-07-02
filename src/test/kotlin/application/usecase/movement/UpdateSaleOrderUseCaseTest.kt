package application.usecase.movement

import domain.model.Product
import domain.model.StockMovement
import domain.model.StockMovementType
import domain.repository.MovementRepository
import domain.repository.ProductRepository
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import io.mockk.verify
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertFailsWith

class UpdateSaleOrderUseCaseTest {
    private val productRepository = mockk<ProductRepository>()
    private val movementRepository = mockk<MovementRepository>()
    private val useCase = UpdateSaleOrderUseCase(productRepository, movementRepository)

    @Test
    fun `update sale order adjusts stock and updates all lines`() {
        val createdAt = LocalDateTime.now()
        val movementA = StockMovement(
            id = 10,
            productId = 1,
            type = StockMovementType.EXIT,
            quantity = 3,
            reason = "Cliente: Ana",
            orderReference = "SALE-1",
            date = createdAt,
        )
        val movementB = StockMovement(
            id = 11,
            productId = 2,
            type = StockMovementType.EXIT,
            quantity = 1,
            reason = "Cliente: Ana",
            orderReference = "SALE-1",
            date = createdAt,
        )

        val productA = Product(
            id = 1,
            name = "Keyboard",
            barcode = "7791",
            description = "",
            category = null,
            price = 100.0,
            currentStock = 7,
            minimumStock = 1,
            unit = "unit",
        )
        val productB = Product(
            id = 2,
            name = "Mouse",
            barcode = "7792",
            description = "",
            category = null,
            price = 50.0,
            currentStock = 9,
            minimumStock = 1,
            unit = "unit",
        )

        every { movementRepository.getByOrderReference("SALE-1") } returns listOf(movementA, movementB)
        every { productRepository.getById(1) } returns productA
        every { productRepository.getById(2) } returns productB
        every { productRepository.update(any()) } returns productA
        every { movementRepository.update(any()) } returns movementA

        useCase.execute(
            orderReference = "SALE-1",
            customerName = "Laura",
            quantitiesByProductId = mapOf(1L to 2, 2L to 4),
        )

        verify { productRepository.update(match { it.id == 1L && it.currentStock == 8 }) }
        verify { productRepository.update(match { it.id == 2L && it.currentStock == 6 }) }
        verify { movementRepository.update(match { it.id == 10L && it.quantity == 2 && it.reason == "Cliente: Laura" }) }
        verify { movementRepository.update(match { it.id == 11L && it.quantity == 4 && it.reason == "Cliente: Laura" }) }
    }

    @Test
    fun `update sale order fails when order reference does not exist`() {
        every { movementRepository.getByOrderReference("SALE-X") } returns emptyList()

        assertFailsWith<IllegalArgumentException> {
            useCase.execute(
                orderReference = "SALE-X",
                customerName = "Laura",
                quantitiesByProductId = mapOf(1L to 2),
            )
        }
    }

    @Test
    fun `update sale order allows zero quantity to remove mistaken product line`() {
        val createdAt = LocalDateTime.now()
        val movementA = StockMovement(
            id = 10,
            productId = 1,
            type = StockMovementType.EXIT,
            quantity = 3,
            reason = "Cliente: Ana",
            orderReference = "SALE-2",
            date = createdAt,
        )
        val movementB = StockMovement(
            id = 11,
            productId = 2,
            type = StockMovementType.EXIT,
            quantity = 1,
            reason = "Cliente: Ana",
            orderReference = "SALE-2",
            date = createdAt,
        )

        val productA = Product(
            id = 1,
            name = "Keyboard",
            barcode = "7791",
            description = "",
            category = null,
            price = 100.0,
            currentStock = 7,
            minimumStock = 1,
            unit = "unit",
        )
        val productB = Product(
            id = 2,
            name = "Mouse",
            barcode = "7792",
            description = "",
            category = null,
            price = 50.0,
            currentStock = 9,
            minimumStock = 1,
            unit = "unit",
        )

        every { movementRepository.getByOrderReference("SALE-2") } returns listOf(movementA, movementB)
        every { productRepository.getById(1) } returns productA
        every { productRepository.getById(2) } returns productB
        every { productRepository.update(any()) } returns productA
        every { movementRepository.update(any()) } returns movementA
        every { movementRepository.deleteById(10) } just Runs

        useCase.execute(
            orderReference = "SALE-2",
            customerName = "Laura",
            quantitiesByProductId = mapOf(1L to 0, 2L to 4),
        )

        verify { productRepository.update(match { it.id == 1L && it.currentStock == 10 }) }
        verify { productRepository.update(match { it.id == 2L && it.currentStock == 6 }) }
        verify { movementRepository.deleteById(10) }
        verify { movementRepository.update(match { it.id == 11L && it.quantity == 4 && it.reason == "Cliente: Laura" }) }
    }
}

