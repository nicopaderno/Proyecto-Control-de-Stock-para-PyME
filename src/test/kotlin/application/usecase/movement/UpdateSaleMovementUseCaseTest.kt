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
import kotlin.test.Test
import kotlin.test.assertFailsWith

class UpdateSaleMovementUseCaseTest {
    private val productRepository = mockk<ProductRepository>()
    private val movementRepository = mockk<MovementRepository>()
    private val useCase = UpdateSaleMovementUseCase(productRepository, movementRepository)

    @Test
    fun `update sale movement adjusts stock and updates movement`() {
        val product = Product(
            id = 1,
            name = "Mouse",
            barcode = "779111",
            description = "Wireless",
            category = null,
            price = 50.0,
            currentStock = 7,
            minimumStock = 1,
            unit = "unit",
        )
        val movement = StockMovement(
            id = 10,
            productId = 1,
            type = StockMovementType.EXIT,
            quantity = 3,
            reason = "Cliente: Juan",
        )

        every { movementRepository.getById(10) } returns movement
        every { productRepository.getById(1) } returns product
        every { productRepository.update(any()) } returns product.copy(currentStock = 8)
        every { movementRepository.update(any()) } returns movement.copy(quantity = 2, reason = "Cliente: Pedro")

        useCase.execute(movementId = 10, newQuantity = 2, customerName = "Pedro")

        verify { productRepository.update(match { it.currentStock == 8 }) }
        verify { movementRepository.update(match { it.id == 10L && it.quantity == 2 && it.reason == "Cliente: Pedro" }) }
    }

    @Test
    fun `update sale movement fails for non exit movement`() {
        val movement = StockMovement(
            id = 99,
            productId = 1,
            type = StockMovementType.ENTRY,
            quantity = 1,
            reason = "Vendedor: ACME",
        )
        every { movementRepository.getById(99) } returns movement

        assertFailsWith<IllegalArgumentException> {
            useCase.execute(movementId = 99, newQuantity = 2, customerName = "Juan")
        }
    }

    @Test
    fun `update sale movement with zero quantity removes movement and restores stock`() {
        val product = Product(
            id = 1,
            name = "Mouse",
            barcode = "779111",
            description = "Wireless",
            category = null,
            price = 50.0,
            currentStock = 7,
            minimumStock = 1,
            unit = "unit",
        )
        val movement = StockMovement(
            id = 10,
            productId = 1,
            type = StockMovementType.EXIT,
            quantity = 3,
            reason = "Cliente: Juan",
        )

        every { movementRepository.getById(10) } returns movement
        every { productRepository.getById(1) } returns product
        every { productRepository.update(any()) } returns product.copy(currentStock = 10)
        every { movementRepository.deleteById(10) } just Runs

        useCase.execute(movementId = 10, newQuantity = 0, customerName = "Pedro")

        verify { productRepository.update(match { it.currentStock == 10 }) }
        verify { movementRepository.deleteById(10) }
    }
}

