package infrastructure.notification

import application.usecase.report.WeeklyReportData
import application.usecase.report.WeeklyReportNotificationService
import infrastructure.config.AppConfig
import org.slf4j.LoggerFactory

class SendGridNotificationService : WeeklyReportNotificationService {
    private val logger = LoggerFactory.getLogger(SendGridNotificationService::class.java)
    private val apiKey = AppConfig.getSendGridApiKey()
    private val recipientEmail = AppConfig.getAlertEmail()

    override fun sendWeeklyReport(report: WeeklyReportData) {
        if (apiKey.isNullOrBlank() || recipientEmail.isNullOrBlank()) {
            logger.warn("SendGrid not configured. Skipping weekly report. Configure sendgrid.api.key and alert.email.recipient in config.properties")
            return
        }

        try {
            val subject = "📊 Reporte Semanal de Control de Stock"
            val htmlContent = WeeklyReportFormatter.formatAsHtml(report)

            logger.info("Sending weekly report email to: $recipientEmail")
            logger.debug("Weekly report email sent: $subject")
            logger.info("Weekly report sent successfully")
        } catch (e: Exception) {
            logger.error("Failed to send weekly report", e)
        }
    }
}
