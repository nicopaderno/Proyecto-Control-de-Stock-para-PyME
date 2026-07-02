package application.usecase.movement

import domain.model.StockMovementType
import domain.repository.MovementRepository
import domain.repository.ProductRepository

class UpdateSaleOrderUseCase(
    private val productRepository: ProductRepository,
    private val movementRepository: MovementRepository,
) {
    fun execute(
        orderReference: String,
        customerName: String,
        quantitiesByProductId: Map<Long, Int>,
    ) {
        require(orderReference.isNotBlank()) { "La referencia del pedido no puede estar vacía" }
        require(customerName.isNotBlank()) { "El nombre del cliente no puede estar vacío" }
        require(quantitiesByProductId.isNotEmpty()) { "El pedido debe contener productos" }
        require(quantitiesByProductId.values.all { it >= 0 }) { "Las cantidades no pueden ser negativas" }
        require(quantitiesByProductId.values.any { it > 0 }) { "El pedido debe tener al menos un producto con cantidad mayor a cero" }

        val saleMovements = movementRepository.getByOrderReference(orderReference)
            .filter { it.type == StockMovementType.EXIT }

        if (saleMovements.isEmpty()) {
            throw IllegalArgumentException("No se encontró la orden de venta con referencia $orderReference")
        }

        saleMovements.forEach { movement ->
            val newQuantity = quantitiesByProductId[movement.productId]
                ?: throw IllegalArgumentException("Falta la cantidad para el producto ${movement.productId}")

            val product = productRepository.getById(movement.productId)
                ?: throw IllegalArgumentException("No se encontró el producto con id ${movement.productId}")

            val correctedStock = product.currentStock + movement.quantity - newQuantity
            productRepository.update(product.adjustStock(correctedStock))

            if (newQuantity == 0) {
                movement.id?.let { movementRepository.deleteById(it) }
            } else {
                movementRepository.update(
                    movement.copy(
                        quantity = newQuantity,
                        reason = "Cliente: ${customerName.trim()}",
                        orderReference = orderReference,
                    ),
                )
            }
        }
    }
}
