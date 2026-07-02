package presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import presentation.component.InfoCard
import presentation.component.StatusBadge
import presentation.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    val allProducts = viewModel.allProducts.value
    val lowStockProducts = viewModel.lowStockProducts.value
    val totalInventoryValue = viewModel.totalInventoryValue.value
    val isLoading = viewModel.isLoading.value

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = "📊 Dashboard",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                InfoCard(
                    title = "Total de Productos",
                    value = allProducts.size.toString(),
                    modifier = Modifier.weight(1f),
                )

                InfoCard(
                    title = "Valor Total",
                    value = String.format("$%.2f", totalInventoryValue),
                    modifier = Modifier.weight(1f),
                )
            }

            InfoCard(
                title = "Stock Bajo",
                value = lowStockProducts.size.toString(),
                subtitle = "productos",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            )

            if (lowStockProducts.isNotEmpty()) {
                Text(
                    text = "⚠️ Productos con Stock Bajo",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                )

                lowStockProducts.take(5).forEach { product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = "Stock: ${product.currentStock}/${product.minimumStock}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        StatusBadge(
                            status = "Bajo",
                            isAlert = true,
                        )
                    }
                }
            }
        }
    }
}

