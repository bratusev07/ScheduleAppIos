package ru.bratusev.shedule.domain.usecase

import kotlinx.datetime.*
import ru.bratusev.shedule.data.remote.ScheduleRepository
import ru.bratusev.shedule.domain.model.WeekSchedule
import kotlin.time.ExperimentalTime

class GetWeekScheduleUseCase(
    private val repository: ScheduleRepository
) {

    @OptIn(ExperimentalTime::class)
    fun weekBoundsIsoUtc(date: LocalDate): Pair<String, String> {
        val monday = date.minus(
            date.dayOfWeek.ordinal,
            DateTimeUnit.DAY
        )

        val sunday = monday.plus(
            6,
            DateTimeUnit.DAY
        )

        val startInstant = monday
            .atStartOfDayIn(TimeZone.UTC)

        val endInstant = sunday
            .atTime(23, 59, 59, 999_000_000)
            .toInstant(TimeZone.UTC)

        return startInstant.toString() to endInstant.toString()
    }

    suspend operator fun invoke(
        date: LocalDate,
        personId: String
    ): WeekSchedule? {
        val (minIso, maxIso) = weekBoundsIsoUtc(date)
        return repository.getWeekSchedule(minIso, maxIso, personId)
    }
}


