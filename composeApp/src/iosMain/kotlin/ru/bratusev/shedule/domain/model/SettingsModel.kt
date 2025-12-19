package ru.bratusev.shedule.domain.model

import ru.bratusev.shedule.presentation.settings.AppTheme

data class SettingsModel(
    val theme: AppTheme = AppTheme.SYSTEM,
    val widgetGroup: ScheduleEntry? = null,
    val showWindows: Boolean = true,
    val isWeeklyMode: Boolean = true,
    val favoriteGroups: List<ScheduleEntry> = emptyList()
)
