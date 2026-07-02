package infrastructure.scheduler

import application.usecase.report.SendWeeklyReportUseCase
import infrastructure.config.AppConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

object WeeklyReportScheduler {
    private val logger = LoggerFactory.getLogger(WeeklyReportScheduler::class.java)

    fun start(useCase: SendWeeklyReportUseCase) {
        val dayOfWeek = DayOfWeek.valueOf(AppConfig.getWeeklyReportDayOfWeek())
        val hour = AppConfig.getWeeklyReportHour()
        val minute = AppConfig.getWeeklyReportMinute()

        logger.info("Starting WeeklyReportScheduler: every $dayOfWeek at $hour:${"0".padStart(2, '0')}$minute")

        CoroutineScope(Dispatchers.IO).launch {
            while (isActive) {
                try {
                    val now = LocalDateTime.now()
                    val nextExecution = calculateNextExecution(now, dayOfWeek, hour, minute)

                    val delayMillis = ChronoUnit.MILLIS.between(now, nextExecution)
                    if (delayMillis > 0) {
                        logger.debug("Next weekly report at: $nextExecution (in ${delayMillis / 1000 / 60} minutes)")
                        delay(delayMillis)
                    }

                    logger.info("Running weekly report generation...")
                    useCase.execute()
                } catch (e: Exception) {
                    logger.error("Error during weekly report generation", e)
                }
            }
        }
    }

    private fun calculateNextExecution(
        now: LocalDateTime,
        targetDayOfWeek: DayOfWeek,
        targetHour: Int,
        targetMinute: Int,
    ): LocalDateTime {
        var next = now.withHour(targetHour).withMinute(targetMinute).withSecond(0)

        val daysUntilTarget = (targetDayOfWeek.value - now.dayOfWeek.value + 7) % 7
        next = when {
            daysUntilTarget > 0 -> next.plusDays(daysUntilTarget.toLong())
            next.isBefore(now) -> next.plusDays(7)
            else -> next
        }

        return next
    }
}
