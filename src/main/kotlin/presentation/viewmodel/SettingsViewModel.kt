package presentation.viewmodel
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import infrastructure.config.AppConfig
class SettingsViewModel {
    private val _sendGridApiKey = mutableStateOf(AppConfig.getSendGridApiKey() ?: "")
    val sendGridApiKey: State<String> = _sendGridApiKey
    private val _alertEmail = mutableStateOf(AppConfig.getAlertEmail() ?: "")
    val alertEmail: State<String> = _alertEmail
    private val _alertCheckIntervalMinutes = mutableStateOf(AppConfig.getAlertCheckIntervalMinutes().toString())
    val alertCheckIntervalMinutes: State<String> = _alertCheckIntervalMinutes
    private val _isDarkTheme = mutableStateOf(AppConfig.getDarkTheme())
    val isDarkTheme: State<Boolean> = _isDarkTheme
    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading
    private val _emailError = mutableStateOf<String?>(null)
    val emailError: State<String?> = _emailError
    private val _apiKeyError = mutableStateOf<String?>(null)
    val apiKeyError: State<String?> = _apiKeyError
    private val _intervalError = mutableStateOf<String?>(null)
    val intervalError: State<String?> = _intervalError
    private val _successMessage = mutableStateOf<String?>(null)
    val successMessage: State<String?> = _successMessage
    fun updateSendGridApiKey(key: String) {
        _sendGridApiKey.value = key
    }
    fun updateAlertEmail(email: String) {
        _alertEmail.value = email
    }
    fun updateAlertCheckIntervalMinutes(minutes: String) {
        _alertCheckIntervalMinutes.value = minutes
    }
    fun updateDarkTheme(enabled: Boolean) {
        _isDarkTheme.value = enabled
        AppConfig.setDarkTheme(enabled)
    }
    fun saveSettings() {
        _isLoading.value = true
        _emailError.value = null
        _apiKeyError.value = null
        _intervalError.value = null
        try {
            val sendGridKey = _sendGridApiKey.value.trim()
            val alertEmail = _alertEmail.value.trim()
            val intervalMinutes = _alertCheckIntervalMinutes.value.trim().toLongOrNull()
            var hasErrors = false
            if (alertEmail.isNotEmpty() && !alertEmail.contains("@")) {
                _emailError.value = "El email no es valido"
                hasErrors = true
            }
            if (intervalMinutes != null && intervalMinutes <= 0) {
                _intervalError.value = "El intervalo debe ser mayor a 0"
                hasErrors = true
            }
            if (hasErrors) {
                _isLoading.value = false
                return
            }
            if (sendGridKey.isNotEmpty()) {
                AppConfig.setSendGridApiKey(sendGridKey)
            }
            if (alertEmail.isNotEmpty()) {
                AppConfig.setAlertEmail(alertEmail)
            }
            if (intervalMinutes != null) {
                AppConfig.setAlertCheckIntervalMinutes(intervalMinutes)
            }
            _successMessage.value = "Configuracion guardada correctamente"
        } catch (e: Exception) {
            _apiKeyError.value = e.message ?: "Error al guardar la configuracion"
        } finally {
            _isLoading.value = false
        }
    }
    fun clearSuccessMessage() {
        _successMessage.value = null
    }
}
