import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import di.appModule
import infrastructure.database.DatabaseFactory
import infrastructure.scheduler.WeeklyReportScheduler
import org.koin.core.context.startKoin
import org.koin.java.KoinJavaComponent.inject
import application.usecase.report.SendWeeklyReportUseCase
import org.slf4j.LoggerFactory
import presentation.screen.MainWindow

fun main() {
	DatabaseFactory.init()

	startKoin {
		modules(appModule)
	}

	val logger = LoggerFactory.getLogger("Main")
	logger.info("App started. Initializing alert scheduler...")

	val sendWeeklyReportUseCase: SendWeeklyReportUseCase by inject(SendWeeklyReportUseCase::class.java)
	WeeklyReportScheduler.start(sendWeeklyReportUseCase)

	application {
		Window(
			onCloseRequest = ::exitApplication,
			title = "Control de Stock",
		) {
			MainWindow()
		}
	}
}
