package domain.model

import java.time.LocalDateTime

enum class StockMovementType {
    ENTRY,
    EXIT,
    ADJUSTMENT,
}

data class StockMovement(
    val id: Long? = null,
    val productId: Long,
    val type: StockMovementType,
    val quantity: Int,
    val reason: String,
    val orderReference: String? = null,
    val date: LocalDateTime = LocalDateTime.now(),
) {
    init {
        require(productId > 0) { "El id del producto debe ser mayor a cero" }
        require(quantity > 0) { "La cantidad del movimiento debe ser mayor a cero" }
        require(reason.isNotBlank()) { "El motivo del movimiento no puede estar vacío" }
    }
}
