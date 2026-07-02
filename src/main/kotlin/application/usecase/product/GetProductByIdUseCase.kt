package application.usecase.product

import domain.model.Product
import domain.repository.ProductRepository

class GetProductByIdUseCase(
    private val productRepository: ProductRepository,
) {
    fun execute(id: Long): Product? = productRepository.getById(id)
}

