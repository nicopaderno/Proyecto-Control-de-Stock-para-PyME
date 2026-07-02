package infrastructure.notification

import application.usecase.report.WeeklyReportData
import java.time.format.DateTimeFormatter

object WeeklyReportFormatter {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    fun formatAsHtml(report: WeeklyReportData): String {
        val salesSection = formatSalesSection(report)
        val lowStockSection = formatLowStockSection(report)

        return """
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; }
                    h2 { color: #333; }
                    table { border-collapse: collapse; width: 100%; margin: 20px 0; }
                    th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
                    th { background-color: #4CAF50; color: white; }
                    .alert { background-color: #fff3cd; padding: 10px; margin: 10px 0; border-radius: 4px; }
                    .summary { background-color: #f0f0f0; padding: 10px; margin: 10px 0; border-radius: 4px; }
                </style>
            </head>
            <body>
                <h1>📊 Reporte Semanal de Control de Stock</h1>
                
                <div class="summary">
                    <p><strong>Período:</strong> ${report.weekStartDate.format(dateFormatter)} a ${report.weekEndDate.format(dateFormatter)}</p>
                    <p><strong>Reporte generado:</strong> ${java.time.LocalDateTime.now().format(dateFormatter)}</p>
                </div>

                $salesSection

                $lowStockSection

                <hr>
                <p style="font-size: 12px; color: #999;">
                    Este es un reporte automático. No responda a este email.
                </p>
            </body>
            </html>
        """.trimIndent()
    }

    private fun formatSalesSection(report: WeeklyReportData): String {
        if (report.salesMovements.isEmpty()) {
            return """
                <h2>📦 Ventas de la Semana</h2>
                <p style="color: #999;">No hay registros de ventas en este período.</p>
            """
        }

        val salesTable = report.salesMovements.groupBy { it.productId }
            .entries
            .joinToString("\n") { (productId, movements) ->
                val totalQty = movements.sumOf { it.quantity }
                """
                    <tr>
                        <td>Producto #$productId</td>
                        <td style="text-align: center;">$totalQty</td>
                        <td>${movements.size}</td>
                    </tr>
                """
            }

        return """
            <h2>📦 Ventas de la Semana</h2>
            <div class="summary">
                <strong>Total de ventas:</strong> ${report.totalSalesCount} movimientos | ${report.totalSalesQuantity} unidades
            </div>
            <table>
                <tr>
                    <th>Producto</th>
                    <th style="text-align: center;">Cantidad Total</th>
                    <th>Movimientos</th>
                </tr>
                $salesTable
            </table>
        """
    }

    private fun formatLowStockSection(report: WeeklyReportData): String {
        if (report.lowStockProducts.isEmpty()) {
            return """
                <h2>✅ Stock por Debajo del Umbral</h2>
                <p style="color: #22a83e;">¡Todo el stock está dentro de los parámetros normales!</p>
            """
        }

        val productsTable = report.lowStockProducts.joinToString("\n") { product ->
            """
                <tr>
                    <td><strong>${product.name}</strong></td>
                    <td style="text-align: center; color: #d9534f;">${product.currentStock}</td>
                    <td style="text-align: center;">${product.minimumStock}</td>
                    <td>${product.unit}</td>
                </tr>
            """
        }

        return """
            <h2>⚠️ Stock por Debajo del Umbral</h2>
            <div class="alert">
                <strong>Atención:</strong> ${report.lowStockProducts.size} producto(s) requieren reabastecimiento inmediato.
            </div>
            <table>
                <tr>
                    <th>Producto</th>
                    <th style="text-align: center;">Stock Actual</th>
                    <th style="text-align: center;">Stock Mínimo</th>
                    <th>Unidad</th>
                </tr>
                $productsTable
            </table>
        """
    }
}

