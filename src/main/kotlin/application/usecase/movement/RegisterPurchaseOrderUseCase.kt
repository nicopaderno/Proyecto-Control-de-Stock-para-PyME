package application.usecase.movement

import domain.repository.ProductRepository

class RegisterPurchaseOrderUseCase(
    private val productRepository: ProductRepository,
    private val registerEntryUseCase: RegisterEntryUseCase,
) {
    fun execute(items: List<MovementOrderItem>, vendorName: String): MovementOrderResult {
        require(items.isNotEmpty()) { "El pedido debe contener al menos un producto" }
        require(vendorName.isNotBlank()) { "El nombre del vendedor no puede estar vacío" }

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

        groupedItems.forEach { item ->
            registerEntryUseCase.execute(item.productId, item.quantity, "Vendedor: ${vendorName.trim()}")
        }

        return MovementOrderResult(
            totalAmount = totalAmount,
            totalUnits = groupedItems.sumOf { it.quantity },
            distinctProducts = groupedItems.size,
        )
    }
}
