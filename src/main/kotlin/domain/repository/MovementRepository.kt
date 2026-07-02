package domain.repository

import domain.model.StockMovement

interface MovementRepository {
    fun getAll(): List<StockMovement>

    fun getById(id: Long): StockMovement?

    fun getByOrderReference(orderReference: String): List<StockMovement>

    fun getByProduct(productId: Long): List<StockMovement>

    fun save(movement: StockMovement): StockMovement

    fun update(movement: StockMovement): StockMovement

    fun deleteById(id: Long)
}

