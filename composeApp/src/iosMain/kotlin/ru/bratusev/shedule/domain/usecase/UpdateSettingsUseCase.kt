package ru.bratusev.shedule.domain.usecase

import ru.bratusev.shedule.data.local.SettingsRepository
import ru.bratusev.shedule.domain.model.SettingsModel

class UpdateSettingsUseCase(private val repository: SettingsRepository) {

    suspend operator fun invoke(newSettings: SettingsModel?): SettingsModel {
        return if(newSettings == null) {
            repository.dropSettingsToDefault()
        } else {
            repository.updateSettings(newSettings)
        }
    }
}

