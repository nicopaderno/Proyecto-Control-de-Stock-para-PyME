package infrastructure.config
import java.io.File
import java.util.Properties
object AppConfig {
    private val properties = Properties()
    private const val CONFIG_FILE_NAME = "config.properties"
    init {
        val configFile = File(CONFIG_FILE_NAME)
        if (configFile.exists()) {
            configFile.inputStream().use { properties.load(it) }
        }
    }
    fun getSendGridApiKey(): String? = properties.getProperty("sendgrid.api.key")
    fun getAlertCheckIntervalMinutes(): Long =
        properties.getProperty("alert.check.interval.minutes", "30").toLong()
    fun getAlertEmail(): String? = properties.getProperty("alert.email.recipient")
    fun getWeeklyReportDayOfWeek(): String =
        properties.getProperty("weekly.report.day.of.week", "SUNDAY")
    fun getWeeklyReportHour(): Int =
        properties.getProperty("weekly.report.hour", "8").toInt()
    fun getWeeklyReportMinute(): Int =
        properties.getProperty("weekly.report.minute", "0").toInt()
    fun setSendGridApiKey(key: String) {
        properties.setProperty("sendgrid.api.key", key)
        save()
    }
    fun setAlertEmail(email: String) {
        properties.setProperty("alert.email.recipient", email)
        save()
    }
    fun setAlertCheckIntervalMinutes(minutes: Long) {
        properties.setProperty("alert.check.interval.minutes", minutes.toString())
        save()
    }
    fun getDarkTheme(): Boolean =
        properties.getProperty("app.dark.theme", "false").toBoolean()
    fun setDarkTheme(enabled: Boolean) {
        properties.setProperty("app.dark.theme", enabled.toString())
        save()
    }
    private fun save() {
        File(CONFIG_FILE_NAME).outputStream().use { properties.store(it, "Stock Control Configuration") }
    }
}
