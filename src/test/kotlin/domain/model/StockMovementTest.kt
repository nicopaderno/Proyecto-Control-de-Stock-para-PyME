package domain.model

import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StockMovementTest {
    @Test
    fun `movement stores its data`() {
        val date = LocalDateTime.of(2026, 6, 30, 12, 0)

        val movement = StockMovement(
            productId = 10,
            type = StockMovementType.ENTRY,
            quantity = 4,
            reason = "Initial load",
            date = date,
        )

        assertEquals(10, movement.productId)
        assertEquals(StockMovementType.ENTRY, movement.type)
        assertEquals(4, movement.quantity)
        assertEquals("Initial load", movement.reason)
        assertEquals(date, movement.date)
    }

    @Test
    fun `movement quantity must be positive`() {
        assertFailsWith<IllegalArgumentException> {
            StockMovement(
                productId = 10,
                type = StockMovementType.EXIT,
                quantity = 0,
                reason = "Invalid",
            )
        }
    }
}

