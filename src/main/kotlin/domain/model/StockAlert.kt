package domain.model

import java.time.LocalDateTime

data class StockAlert(
    val id: Long? = null,
    val productId: Long,
    val currentStock: Int,
    val minimumStock: Int,
    val sentAt: LocalDateTime,
) {
    init {
        require(productId > 0) { "El id del producto debe ser mayor a cero" }
        require(currentStock >= 0) { "El stock actual no puede ser negativo" }
        require(minimumStock >= 0) { "El stock mínimo no puede ser negativo" }
    }
}
