package application.usecase.movement

import domain.model.StockMovementType
import domain.repository.MovementRepository
import domain.repository.ProductRepository

class DeleteSaleOrderUseCase(
    private val productRepository: ProductRepository,
    private val movementRepository: MovementRepository,
) {
    fun execute(orderReference: String) {
        require(orderReference.isNotBlank()) { "La referencia del pedido no puede estar vacía" }

        val saleMovements = movementRepository.getByOrderReference(orderReference)
            .filter { it.type == StockMovementType.EXIT }

        if (saleMovements.isEmpty()) {
            throw IllegalArgumentException("No se encontró la orden de venta con referencia $orderReference")
        }

        saleMovements.forEach { movement ->
            val product = productRepository.getById(movement.productId)
                ?: throw IllegalArgumentException("No se encontró el producto con id ${movement.productId}")
            productRepository.update(product.entry(movement.quantity))
            movement.id?.let { movementRepository.deleteById(it) }
        }
    }
}
