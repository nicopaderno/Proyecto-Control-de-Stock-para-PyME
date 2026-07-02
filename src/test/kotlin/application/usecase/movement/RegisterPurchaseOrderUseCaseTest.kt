package application.usecase.movement

import domain.model.Product
import domain.repository.ProductRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals

class RegisterPurchaseOrderUseCaseTest {
    private val productRepository = mockk<ProductRepository>()
    private val registerEntryUseCase = mockk<RegisterEntryUseCase>()
    private val useCase = RegisterPurchaseOrderUseCase(productRepository, registerEntryUseCase)

    @Test
    fun `purchase order calculates total and registers grouped entries`() {
        val monitor = Product(
            id = 7,
            name = "Monitor",
            description = "",
            category = null,
            price = 250.0,
            currentStock = 10,
            minimumStock = 1,
            unit = "unit",
        )

        every { productRepository.getById(7) } returns monitor
        every { registerEntryUseCase.execute(any(), any(), any()) } returns mockk()

        val result = useCase.execute(
            items = listOf(
                MovementOrderItem(productId = 7, quantity = 2),
                MovementOrderItem(productId = 7, quantity = 1),
            ),
            vendorName = "Distribuidora Norte",
        )

        assertEquals(750.0, result.totalAmount)
        assertEquals(3, result.totalUnits)
        assertEquals(1, result.distinctProducts)

        verify { registerEntryUseCase.execute(7, 3, "Vendedor: Distribuidora Norte") }
    }
}


