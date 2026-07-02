package application.usecase.movement

import domain.model.StockMovement
import domain.model.StockMovementType
import domain.repository.MovementRepository
import domain.repository.ProductRepository

class RegisterEntryUseCase(
    private val productRepository: ProductRepository,
    private val movementRepository: MovementRepository,
) {
    fun execute(productId: Long, quantity: Int, reason: String): StockMovement {
        val product = productRepository.getById(productId)
            ?: throw IllegalArgumentException("No se encontró el producto con id $productId")

        val updatedProduct = product.entry(quantity)
        productRepository.update(updatedProduct)

        val movement = StockMovement(
            productId = productId,
            type = StockMovementType.ENTRY,
            quantity = quantity,
            reason = reason,
        )
        return movementRepository.save(movement)
    }
}
