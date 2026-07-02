package application.usecase.movement

import domain.model.StockMovement
import domain.repository.MovementRepository

class GetMovementHistoryUseCase(
    private val movementRepository: MovementRepository,
) {
    fun executeAll(): List<StockMovement> = movementRepository.getAll()

    fun executeByProduct(productId: Long): List<StockMovement> = movementRepository.getByProduct(productId)
}

