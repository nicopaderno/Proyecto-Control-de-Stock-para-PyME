package application.usecase.product

import domain.repository.MovementRepository
import domain.repository.ProductRepository

class DeleteProductUseCase(
    private val productRepository: ProductRepository,
    private val movementRepository: MovementRepository,
) {
    fun execute(id: Long): Boolean {
        val movements = movementRepository.getByProduct(id)
        if (movements.isNotEmpty()) {
            throw IllegalArgumentException("No se puede eliminar un producto que tiene movimientos asociados")
        }
        return productRepository.delete(id)
    }
}
