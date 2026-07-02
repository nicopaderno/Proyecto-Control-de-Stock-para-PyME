package application.usecase.movement

import domain.model.StockMovementType
import domain.repository.MovementRepository
import domain.repository.ProductRepository

class UpdateSaleMovementUseCase(
    private val productRepository: ProductRepository,
    private val movementRepository: MovementRepository,
) {
    fun execute(movementId: Long, newQuantity: Int, customerName: String) {
        require(newQuantity >= 0) { "La cantidad debe ser mayor o igual a cero" }
        require(customerName.isNotBlank()) { "El nombre del cliente no puede estar vacío" }

        val movement = movementRepository.getById(movementId)
            ?: throw IllegalArgumentException("No se encontró el movimiento con id $movementId")

        if (movement.type != StockMovementType.EXIT) {
            throw IllegalArgumentException("Solo se pueden editar movimientos de venta")
        }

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
                    orderReference = movement.orderReference,
                ),
            )
        }
    }
}
