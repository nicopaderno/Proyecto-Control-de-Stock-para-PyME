package application.usecase.movement

import domain.model.StockMovement
import domain.model.StockMovementType
import domain.repository.MovementRepository
import domain.repository.ProductRepository

class RegisterAdjustmentUseCase(
    private val productRepository: ProductRepository,
    private val movementRepository: MovementRepository,
) {
    fun execute(productId: Long, newStock: Int, reason: String): StockMovement {
        val product = productRepository.getById(productId)
            ?: throw IllegalArgumentException("No se encontró el producto con id $productId")

        val oldStock = product.currentStock
        val adjustment = newStock - oldStock

        val updatedProduct = product.adjustStock(newStock)
        productRepository.update(updatedProduct)

        val movement = StockMovement(
            productId = productId,
            type = StockMovementType.ADJUSTMENT,
            quantity = kotlin.math.abs(adjustment),
            reason = reason,
        )
        return movementRepository.save(movement)
    }
}
