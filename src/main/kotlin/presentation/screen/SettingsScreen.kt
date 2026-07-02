package presentation.screen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import presentation.component.FormField
import presentation.viewmodel.SettingsViewModel
import kotlinx.coroutines.delay
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val isLoading = viewModel.isLoading.value
    val successMessage = viewModel.successMessage.value
    val sendGridApiKey = viewModel.sendGridApiKey.value
    val alertEmail = viewModel.alertEmail.value
    val alertCheckIntervalMinutes = viewModel.alertCheckIntervalMinutes.value
    val emailError = viewModel.emailError.value
    val apiKeyError = viewModel.apiKeyError.value
    val intervalError = viewModel.intervalError.value
    val isDarkTheme = viewModel.isDarkTheme.value
    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            delay(3000)
            viewModel.clearSuccessMessage()
        }
    }
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            item {
                Text(
                    text = "Configuracion",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 24.dp),
                )
            }

            // --- Apariencia ---
            item {
                Text(
                    text = "Apariencia",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tema oscuro",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = if (isDarkTheme) "Modo oscuro activado" else "Modo claro activado",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = { viewModel.updateDarkTheme(it) },
                    )
                }
            }
            item {
                HorizontalDivider(modifier = Modifier.padding(bottom = 24.dp))
            }

            // --- Notificaciones ---
            item {
                Text(
                    text = "Notificaciones por Email",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
            item {
                FormField(
                    label = "Email destinatario de alertas",
                    value = alertEmail,
                    onValueChange = { viewModel.updateAlertEmail(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    placeholder = "tu_email@example.com",
                    errorMessage = emailError,
                )
            }
            item {
                FormField(
                    label = "API Key de SendGrid",
                    value = sendGridApiKey,
                    onValueChange = { viewModel.updateSendGridApiKey(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    placeholder = "SG.xxxxxxxxxxxxx",
                    errorMessage = apiKeyError,
                )
                Text(
                    text = "La API key se guarda de forma segura.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 24.dp),
                )
            }
            item {
                Text(
                    text = "Chequeo de Stock",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
            item {
                FormField(
                    label = "Intervalo de chequeo (minutos)",
                    value = alertCheckIntervalMinutes,
                    onValueChange = { viewModel.updateAlertCheckIntervalMinutes(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    placeholder = "30",
                    errorMessage = intervalError,
                )
                Text(
                    text = "Cada cuantos minutos revisar el stock minimo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 24.dp),
                )
            }
            if (successMessage != null && successMessage.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .background(
                                MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .padding(12.dp),
                    ) {
                        Text(
                            text = successMessage,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 32.dp),
                ) {
                    Button(
                        onClick = { viewModel.saveSettings() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text("Guardar Configuracion")
                    }
                }
            }
        }
    }
}


