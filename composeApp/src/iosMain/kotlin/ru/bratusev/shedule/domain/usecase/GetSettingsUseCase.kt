package ru.bratusev.shedule.domain.usecase

import ru.bratusev.shedule.data.local.SettingsRepository
import ru.bratusev.shedule.domain.model.SettingsModel

class GetSettingsUseCase(private val repository: SettingsRepository) {

    operator fun invoke(): SettingsModel {
        return repository.fetchSettings()
    }
}

