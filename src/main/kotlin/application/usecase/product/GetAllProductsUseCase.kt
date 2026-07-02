package application.usecase.product

import domain.model.Product
import domain.repository.ProductRepository

class GetAllProductsUseCase(
    private val productRepository: ProductRepository,
) {
    fun execute(): List<Product> = productRepository.getAll()
}

