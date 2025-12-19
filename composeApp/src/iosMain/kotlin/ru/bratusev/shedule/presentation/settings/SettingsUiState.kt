package ru.bratusev.shedule.presentation.settings

import ru.bratusev.shedule.domain.model.ScheduleEntry
import ru.bratusev.shedule.domain.model.SettingsModel

data class SettingsUiState(
    val screenName: String = "Настройки",
    val settings: SettingsModel = SettingsModel(),
    val initialSettings: SettingsModel = SettingsModel(),
    val hasChanges: Boolean = false,
    val components: List<SettingsUiComponent> = emptyList()
)


sealed interface SettingsUiComponent {

    data class ThemeBlock(val data: ThemeBlockUi) : SettingsUiComponent

    data class WidgetGroupBlock(val data: WidgetGroupBlockUi) : SettingsUiComponent

    data class ShowWindowsBlock(val data: ShowWindowsBlockUi) : SettingsUiComponent

    data class ScheduleModeBlock(val data: ScheduleModeBlockUi) : SettingsUiComponent

    data class FavoriteGroupsBlock(val data: FavoriteGroupsBlockUi) : SettingsUiComponent
}

data class ThemeBlockUi(
    val selectedTheme: AppTheme,
    val onThemeChange: (AppTheme) -> Unit
)

enum class AppTheme(val localName: String) { LIGHT("Светлая"), DARK("Тёмная"), SYSTEM("Системная") }

data class WidgetGroupBlockUi(
    val selectedGroup: ScheduleEntry?,
    val allGroups: List<ScheduleEntry>,
    val onSelectGroupClick: (ScheduleEntry) -> Unit
)

data class ShowWindowsBlockUi(
    val showWindows: Boolean,
    val onToggle: (Boolean) -> Unit
)

data class ScheduleModeBlockUi(
    val isWeeklyMode: Boolean,
    val onChange: (Boolean) -> Unit
)

data class FavoriteGroupsBlockUi(
    val selectedGroups: List<ScheduleEntry>,
    val allGroups: List<ScheduleEntry>,
    val onSelectGroupsClick: (List<ScheduleEntry>) -> Unit
)
