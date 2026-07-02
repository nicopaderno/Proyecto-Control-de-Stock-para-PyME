package application.usecase.report

interface WeeklyReportNotificationService {
    fun sendWeeklyReport(report: WeeklyReportData)
}

