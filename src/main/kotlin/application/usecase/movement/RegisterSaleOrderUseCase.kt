package application.usecase.movement

import domain.repository.ProductRepository
import java.util.UUID

class RegisterSaleOrderUseCase(
    private val productRepository: ProductRepository,
    private val registerExitUseCase: RegisterExitUseCase,
) {
    fun execute(items: List<MovementOrderItem>, customerName: String): MovementOrderResult {
        require(items.isNotEmpty()) { "El pedido debe contener al menos un producto" }
        require(customerName.isNotBlank()) { "El nombre del cliente no puede estar vacío" }

        val groupedItems = items
            .groupBy { it.productId }
            .map { (productId, grouped) ->
                MovementOrderItem(productId = productId, quantity = grouped.sumOf { it.quantity })
            }

        val totalAmount = groupedItems.sumOf { item ->
            val product = productRepository.getById(item.productId)
                ?: throw IllegalArgumentException("No se encontró el producto con id ${item.productId}")
            product.price * item.quantity
        }

        val orderReference = "SALE-${UUID.randomUUID()}"

        groupedItems.forEach { item ->
            registerExitUseCase.execute(
                productId = item.productId,
                quantity = item.quantity,
                reason = "Cliente: ${customerName.trim()}",
                orderReference = orderReference,
            )
        }

        return MovementOrderResult(
            totalAmount = totalAmount,
            totalUnits = groupedItems.sumOf { it.quantity },
            distinctProducts = groupedItems.size,
        )
    }
}
