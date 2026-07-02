package application.usecase.product

import domain.model.Product
import domain.repository.ProductRepository

class UpdateProductUseCase(
    private val productRepository: ProductRepository,
) {
    fun execute(product: Product): Product {
        if (product.id == null) {
            throw IllegalArgumentException("El id del producto no puede ser nulo al actualizar")
        }

        val barcode = product.barcode?.trim().orEmpty()
        if (barcode.isNotBlank()) {
            val existingByBarcode = productRepository.getByBarcode(barcode)
            if (existingByBarcode != null && existingByBarcode.id != product.id) {
                throw IllegalArgumentException("Ya existe un producto con el código de barras '$barcode'")
            }
        }

        return productRepository.update(product)
    }
}
