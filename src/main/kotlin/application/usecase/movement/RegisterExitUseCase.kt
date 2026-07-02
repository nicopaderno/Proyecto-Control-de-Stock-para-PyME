package application.usecase.movement

import domain.model.StockMovement
import domain.model.StockMovementType
import domain.repository.MovementRepository
import domain.repository.ProductRepository

class RegisterExitUseCase(
    private val productRepository: ProductRepository,
    private val movementRepository: MovementRepository,
) {
    fun execute(
        productId: Long,
        quantity: Int,
        reason: String,
        orderReference: String? = null,
    ): StockMovement {
        val product = productRepository.getById(productId)
            ?: throw IllegalArgumentException("No se encontró el producto con id $productId")

        val updatedProduct = product.exit(quantity)
        productRepository.update(updatedProduct)

        val movement = StockMovement(
            productId = productId,
            type = StockMovementType.EXIT,
            quantity = quantity,
            reason = reason,
            orderReference = orderReference,
        )
        return movementRepository.save(movement)
    }
}
