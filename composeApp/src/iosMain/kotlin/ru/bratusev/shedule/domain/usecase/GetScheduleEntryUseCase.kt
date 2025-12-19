package ru.bratusev.shedule.domain.usecase

import ru.bratusev.shedule.data.remote.ScheduleRepository
import ru.bratusev.shedule.domain.model.ScheduleEntry

class GetScheduleEntryUseCase(private val repository: ScheduleRepository) {

    suspend operator fun invoke(): List<ScheduleEntry> {
        return repository.getScheduleEntry()
    }
}

