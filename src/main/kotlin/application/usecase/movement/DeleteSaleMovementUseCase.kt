package application.usecase.movement

import domain.model.StockMovementType
import domain.repository.MovementRepository
import domain.repository.ProductRepository

class DeleteSaleMovementUseCase(
    private val productRepository: ProductRepository,
    private val movementRepository: MovementRepository,
) {
    fun execute(movementId: Long) {
        val movement = movementRepository.getById(movementId)
            ?: throw IllegalArgumentException("No se encontró el movimiento con id $movementId")

        if (movement.type != StockMovementType.EXIT) {
            throw IllegalArgumentException("Solo se pueden eliminar movimientos de venta")
        }

        val product = productRepository.getById(movement.productId)
            ?: throw IllegalArgumentException("No se encontró el producto con id ${movement.productId}")

        productRepository.update(product.entry(movement.quantity))
        movementRepository.deleteById(movementId)
    }
}
