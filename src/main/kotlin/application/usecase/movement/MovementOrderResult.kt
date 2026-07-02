package application.usecase.movement

data class MovementOrderResult(
    val totalAmount: Double,
    val totalUnits: Int,
    val distinctProducts: Int,
)

