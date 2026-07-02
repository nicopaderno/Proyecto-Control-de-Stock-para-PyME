package infrastructure.database

import domain.model.Category
import domain.model.Product
import domain.repository.ProductRepository
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

class ExposedProductRepository : ProductRepository {
    override fun getAll(): List<Product> = transaction {
        ProductsTable.selectAll().map { it.toProduct() }
    }

    override fun getById(id: Long): Product? = transaction {
        ProductsTable.selectAll().where { ProductsTable.id eq id }
            .map { it.toProduct() }
            .firstOrNull()
    }

    override fun getByBarcode(barcode: String): Product? = transaction {
        val normalized = barcode.trim()
        if (normalized.isBlank()) {
            return@transaction null
        }

        ProductsTable.selectAll()
            .map { it.toProduct() }
            .firstOrNull { it.barcode?.equals(normalized, ignoreCase = true) == true }
    }

    override fun save(product: Product): Product = transaction {
        val id = ProductsTable.insert {
            it[name] = product.name
            it[barcode] = product.barcode?.trim()?.ifBlank { null }
            it[description] = product.description
            it[categoryId] = product.category?.id
            it[price] = product.price
            it[currentStock] = product.currentStock
            it[minimumStock] = product.minimumStock
            it[unit] = product.unit
        } get ProductsTable.id

        product.copy(id = id.value)
    }

    override fun update(product: Product): Product = transaction {
        product.id?.let {
            ProductsTable.update({ ProductsTable.id eq it }) { row ->
                row[name] = product.name
                row[barcode] = product.barcode?.trim()?.ifBlank { null }
                row[description] = product.description
                row[categoryId] = product.category?.id
                row[price] = product.price
                row[currentStock] = product.currentStock
                row[minimumStock] = product.minimumStock
                row[unit] = product.unit
            }
        }
        product
    }

    override fun delete(id: Long): Boolean = transaction {
        val deleted = ProductsTable.deleteWhere { ProductsTable.id eq id }
        deleted > 0
    }

    override fun getLowStock(): List<Product> = transaction {
        ProductsTable.selectAll()
            .map { it.toProduct() }
            .filter { it.currentStock < it.minimumStock }
    }

    private fun ResultRow.toProduct() = Product(
        id = this[ProductsTable.id].value,
        name = this[ProductsTable.name],
        barcode = this[ProductsTable.barcode],
        description = this[ProductsTable.description],
        category = null,
        price = this[ProductsTable.price],
        currentStock = this[ProductsTable.currentStock],
        minimumStock = this[ProductsTable.minimumStock],
        unit = this[ProductsTable.unit],
    )
}
