package application.usecase.product

import domain.model.Product
import domain.repository.ProductRepository

class CreateProductUseCase(
    private val productRepository: ProductRepository,
) {
    fun execute(product: Product): Product {
        val existing = productRepository.getAll().find { it.name.equals(product.name, ignoreCase = true) }
        if (existing != null) {
            throw IllegalArgumentException("Ya existe un producto con el nombre '${product.name}'")
        }

        val barcode = product.barcode?.trim().orEmpty()
        if (barcode.isNotBlank()) {
            val existingByBarcode = productRepository.getByBarcode(barcode)
            if (existingByBarcode != null) {
                throw IllegalArgumentException("Ya existe un producto con el código de barras '$barcode'")
            }
        }

        return productRepository.save(product)
    }
}
