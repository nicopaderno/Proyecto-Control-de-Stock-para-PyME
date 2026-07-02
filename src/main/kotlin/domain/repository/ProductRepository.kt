package domain.repository

import domain.model.Product

interface ProductRepository {
    fun getAll(): List<Product>

    fun getById(id: Long): Product?

    fun getByBarcode(barcode: String): Product?

    fun save(product: Product): Product

    fun update(product: Product): Product

    fun delete(id: Long): Boolean

    fun getLowStock(): List<Product>
}

