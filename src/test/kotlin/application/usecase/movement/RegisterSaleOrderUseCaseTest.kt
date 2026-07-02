package application.usecase.movement

import domain.model.Product
import domain.repository.ProductRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RegisterSaleOrderUseCaseTest {
    private val productRepository = mockk<ProductRepository>()
    private val registerExitUseCase = mockk<RegisterExitUseCase>()
    private val useCase = RegisterSaleOrderUseCase(productRepository, registerExitUseCase)

    @Test
    fun `sale order calculates total and registers grouped exits`() {
        val keyboard = Product(
            id = 1,
            name = "Keyboard",
            description = "",
            category = null,
            price = 100.0,
            currentStock = 30,
            minimumStock = 2,
            unit = "unit",
        )
        val mouse = Product(
            id = 2,
            name = "Mouse",
            description = "",
            category = null,
            price = 50.0,
            currentStock = 50,
            minimumStock = 3,
            unit = "unit",
        )

        every { productRepository.getById(1) } returns keyboard
        every { productRepository.getById(2) } returns mouse
        every { registerExitUseCase.execute(any(), any(), any(), any()) } returns mockk()

        val result = useCase.execute(
            items = listOf(
                MovementOrderItem(productId = 1, quantity = 2),
                MovementOrderItem(productId = 2, quantity = 1),
                MovementOrderItem(productId = 1, quantity = 3),
            ),
            customerName = "Juan Perez",
        )

        assertEquals(550.0, result.totalAmount)
        assertEquals(6, result.totalUnits)
        assertEquals(2, result.distinctProducts)

        val firstOrderRef = slot<String>()
        val secondOrderRef = slot<String>()

        verify { registerExitUseCase.execute(1, 5, "Cliente: Juan Perez", capture(firstOrderRef)) }
        verify { registerExitUseCase.execute(2, 1, "Cliente: Juan Perez", capture(secondOrderRef)) }
        assertEquals(firstOrderRef.captured, secondOrderRef.captured)
    }

    @Test
    fun `sale order fails when product is missing`() {
        every { productRepository.getById(99) } returns null

        assertFailsWith<IllegalArgumentException> {
            useCase.execute(
                items = listOf(MovementOrderItem(productId = 99, quantity = 1)),
                customerName = "Cliente X",
            )
        }
    }
}


