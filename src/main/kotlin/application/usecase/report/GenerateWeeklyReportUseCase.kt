package application.usecase.report

import application.usecase.movement.GetMovementHistoryUseCase
import application.usecase.product.GetLowStockProductsUseCase
import domain.model.StockMovement
import domain.model.StockMovementType
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

data class WeeklyReportData(
    val weekStartDate: LocalDateTime,
    val weekEndDate: LocalDateTime,
    val salesMovements: List<StockMovement>,
    val lowStockProducts: List<domain.model.Product>,
    val totalSalesCount: Int,
    val totalSalesQuantity: Int,
)

class GenerateWeeklyReportUseCase(
    private val getMovementHistoryUseCase: GetMovementHistoryUseCase,
    private val getLowStockProductsUseCase: GetLowStockProductsUseCase,
) {
    fun execute(): WeeklyReportData {
        val now = LocalDateTime.now()
        val lastMonday = now.with(TemporalAdjusters.previous(java.time.DayOfWeek.MONDAY))
        val weekStartDate = lastMonday.withHour(0).withMinute(0).withSecond(0)
        val weekEndDate = now

        val allMovements = getMovementHistoryUseCase.executeAll()

        val salesMovements = allMovements.filter { movement ->
            movement.type == StockMovementType.EXIT &&
            movement.date.isAfter(weekStartDate) &&
            movement.date.isBefore(weekEndDate)
        }

        val totalSalesQuantity = salesMovements.sumOf { it.quantity }
        val lowStockProducts = getLowStockProductsUseCase.execute()

        return WeeklyReportData(
            weekStartDate = weekStartDate,
            weekEndDate = weekEndDate,
            salesMovements = salesMovements,
            lowStockProducts = lowStockProducts,
            totalSalesCount = salesMovements.size,
            totalSalesQuantity = totalSalesQuantity,
        )
    }
}
