package domain.model

data class Product(
    val id: Long? = null,
    val name: String,
    val barcode: String? = null,
    val description: String = "",
    val category: Category? = null,
    val price: Double,
    val currentStock: Int,
    val minimumStock: Int,
    val unit: String,
) {
    init {
        val normalizedBarcode = barcode?.trim()
        require(name.isNotBlank()) { "El nombre del producto no puede estar vacío" }
        require(price >= 0) { "El precio del producto no puede ser negativo" }
        require(minimumStock >= 0) { "El stock mínimo no puede ser negativo" }
        require(unit.isNotBlank()) { "La unidad no puede estar vacía" }
        require(normalizedBarcode.isNullOrEmpty() || normalizedBarcode.length >= 4) {
            "El código de barras debe tener al menos 4 caracteres"
        }
    }

    fun entry(quantity: Int): Product {
        require(quantity > 0) { "La cantidad de entrada debe ser mayor a cero" }
        return copy(currentStock = currentStock + quantity)
    }

    fun exit(quantity: Int): Product {
        require(quantity > 0) { "La cantidad de salida debe ser mayor a cero" }
        return copy(currentStock = currentStock - quantity)
    }

    fun adjustStock(newStock: Int): Product {
        return copy(currentStock = newStock)
    }
}
