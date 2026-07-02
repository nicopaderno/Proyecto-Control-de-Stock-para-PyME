package infrastructure.database

import domain.model.StockMovement
import domain.model.StockMovementType
import domain.repository.MovementRepository
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class ExposedMovementRepository : MovementRepository {
    override fun getAll(): List<StockMovement> = transaction {
        StockMovementsTable.selectAll().map { it.toStockMovement() }
    }

    override fun getById(id: Long): StockMovement? = transaction {
        StockMovementsTable.selectAll()
            .where { StockMovementsTable.id eq id }
            .map { it.toStockMovement() }
            .firstOrNull()
    }

    override fun getByOrderReference(orderReference: String): List<StockMovement> = transaction {
        StockMovementsTable.selectAll()
            .where { StockMovementsTable.orderReference eq orderReference }
            .map { it.toStockMovement() }
    }

    override fun getByProduct(productId: Long): List<StockMovement> = transaction {
        StockMovementsTable.selectAll()
            .where { StockMovementsTable.productId eq productId }
            .map { it.toStockMovement() }
    }

    override fun save(movement: StockMovement): StockMovement = transaction {
        val id = StockMovementsTable.insert {
            it[productId] = movement.productId
            it[type] = movement.type.name
            it[quantity] = movement.quantity
            it[reason] = movement.reason
            it[orderReference] = movement.orderReference
            it[createdAt] = movement.date.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } get StockMovementsTable.id

        movement.copy(id = id.value)
    }

    override fun update(movement: StockMovement): StockMovement = transaction {
        val id = movement.id ?: throw IllegalArgumentException("El id del movimiento no puede ser nulo al actualizar")

        StockMovementsTable.update({ StockMovementsTable.id eq id }) {
            it[productId] = movement.productId
            it[type] = movement.type.name
            it[quantity] = movement.quantity
            it[reason] = movement.reason
            it[orderReference] = movement.orderReference
            it[createdAt] = movement.date.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }

        movement
    }

    override fun deleteById(id: Long) {
        transaction {
            StockMovementsTable.deleteWhere { StockMovementsTable.id eq id }
        }
    }

    private fun ResultRow.toStockMovement() = StockMovement(
        id = this[StockMovementsTable.id].value,
        productId = this[StockMovementsTable.productId],
        type = StockMovementType.valueOf(this[StockMovementsTable.type]),
        quantity = this[StockMovementsTable.quantity],
        reason = this[StockMovementsTable.reason],
        orderReference = this[StockMovementsTable.orderReference],
        date = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(this[StockMovementsTable.createdAt]),
            ZoneId.systemDefault(),
        ),
    )
}


