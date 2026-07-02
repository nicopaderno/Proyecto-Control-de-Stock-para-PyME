package application.usecase.movement

data class MovementOrderItem(
    val productId: Long,
    val quantity: Int,
) {
    init {
        require(productId > 0) { "El id del producto debe ser mayor a cero" }
        require(quantity > 0) { "La cantidad debe ser mayor a cero" }
    }
}
