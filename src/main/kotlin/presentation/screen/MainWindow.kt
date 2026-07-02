package presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import presentation.theme.AppTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import presentation.navigation.Screen
import presentation.viewmodel.DashboardViewModel
import presentation.viewmodel.ProductViewModel
import presentation.viewmodel.MovementViewModel
import presentation.viewmodel.SettingsViewModel
import org.koin.java.KoinJavaComponent.inject

@Composable
fun MainWindow() {
    val currentScreen = remember { mutableStateOf(Screen.DASHBOARD) }
    val dashboardViewModel: DashboardViewModel by inject(DashboardViewModel::class.java)
    val productViewModel: ProductViewModel by inject(ProductViewModel::class.java)
    val movementViewModel: MovementViewModel by inject(MovementViewModel::class.java)
    val settingsViewModel: SettingsViewModel by inject(SettingsViewModel::class.java)

    AppTheme(darkTheme = settingsViewModel.isDarkTheme.value) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
            ) {
                // Sidebar
                Surface(
                    modifier = Modifier
                        .width(200.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "📦 Control Stock",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(bottom = 24.dp),
                        )

                        HorizontalDivider()

                        SidebarItem(
                            label = "🏠 Dashboard",
                            isSelected = currentScreen.value == Screen.DASHBOARD,
                            onClick = { currentScreen.value = Screen.DASHBOARD },
                        )

                        SidebarItem(
                            label = "📋 Productos",
                            isSelected = currentScreen.value == Screen.PRODUCTS,
                            onClick = { currentScreen.value = Screen.PRODUCTS },
                        )

                        SidebarItem(
                            label = "📦 Movimientos",
                            isSelected = currentScreen.value == Screen.MOVEMENTS,
                            onClick = { currentScreen.value = Screen.MOVEMENTS },
                        )

                        SidebarItem(
                            label = "⚙️ Configuración",
                            isSelected = currentScreen.value == Screen.SETTINGS,
                            onClick = { currentScreen.value = Screen.SETTINGS },
                        )
                    }
                }

                // Content Area
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    when (currentScreen.value) {
                        Screen.DASHBOARD -> DashboardScreen(dashboardViewModel)
                        Screen.PRODUCTS -> ProductListScreen(productViewModel)
                        Screen.MOVEMENTS -> MovementScreen(movementViewModel)
                        Screen.SETTINGS -> SettingsScreen(settingsViewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
            )
            .padding(12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

