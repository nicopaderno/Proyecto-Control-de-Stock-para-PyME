package application.usecase.report

class SendWeeklyReportUseCase(
    private val generateWeeklyReportUseCase: GenerateWeeklyReportUseCase,
    private val notificationService: WeeklyReportNotificationService,
) {
    fun execute() {
        val report = generateWeeklyReportUseCase.execute()
        notificationService.sendWeeklyReport(report)
    }
}
