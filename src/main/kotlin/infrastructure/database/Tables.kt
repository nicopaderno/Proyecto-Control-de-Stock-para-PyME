package infrastructure.database

import org.jetbrains.exposed.dao.id.LongIdTable

object CategoriesTable : LongIdTable("categories") {
    val name = varchar("name", 255)
}

object ProductsTable : LongIdTable("products") {
    val name = varchar("name", 255)
    val barcode = varchar("barcode", 64).nullable()
    val description = text("description").default("")
    val categoryId = long("category_id").nullable()
    val price = double("price")
    val currentStock = integer("current_stock")
    val minimumStock = integer("minimum_stock")
    val unit = varchar("unit", 100)
}

object StockMovementsTable : LongIdTable("stock_movements") {
    val productId = long("product_id")
    val type = varchar("type", 50)
    val quantity = integer("quantity")
    val reason = text("reason")
    val orderReference = varchar("order_reference", 64).nullable()
    val createdAt = long("created_at")
}
