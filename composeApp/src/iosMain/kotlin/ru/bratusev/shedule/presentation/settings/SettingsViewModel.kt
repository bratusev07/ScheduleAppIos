package ru.bratusev.shedule.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.bratusev.shedule.domain.model.ScheduleEntry
import ru.bratusev.shedule.domain.model.SettingsModel
import ru.bratusev.shedule.domain.usecase.GetScheduleEntryUseCase
import ru.bratusev.shedule.domain.usecase.GetSettingsUseCase
import ru.bratusev.shedule.domain.usecase.UpdateSettingsUseCase


class SettingsViewModel(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase,
    private val getScheduleEntryUseCase: GetScheduleEntryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private var scheduleEntryList: List<ScheduleEntry> = emptyList()

    init {
        loadEntries()
    }

    private fun loadEntries() {
        viewModelScope.launch(Dispatchers.IO) {
            scheduleEntryList = getScheduleEntryUseCase()
            loadSettings()
        }
    }

    private fun loadSettings() {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = getSettingsUseCase()
            _uiState.value = SettingsUiState(
                settings = loaded,
                initialSettings = loaded,
                hasChanges = false,
                components = buildComponents(loaded)
            )
        }
    }

    fun onSettingsChanged(newSettings: SettingsModel) {
        _uiState.update { old ->
            val hasChanges = newSettings != old.initialSettings
            old.copy(
                settings = newSettings,
                hasChanges = hasChanges,
                components = buildComponents(newSettings)
            )
        }
    }

    fun saveSettings() {
        val state = _uiState.value
        viewModelScope.launch {
            updateSettingsUseCase(state.settings)

            _uiState.update { old ->
                old.copy(
                    initialSettings = state.settings,
                    hasChanges = false
                )
            }
        }
    }

    fun selectFavouriteGroups(groups: List<ScheduleEntry>) {
        val newSettings = uiState.value.settings.copy(favoriteGroups = groups)
        onSettingsChanged(newSettings)
    }

    private fun buildComponents(settings: SettingsModel): List<SettingsUiComponent> {
        return listOf(
            SettingsUiComponent.ThemeBlock(
                ThemeBlockUi(
                    selectedTheme = settings.theme,
                    onThemeChange = {
                        onSettingsChanged(settings.copy(theme = it))
                    }
                )
            ),
            SettingsUiComponent.WidgetGroupBlock(
                WidgetGroupBlockUi(
                    selectedGroup = settings.widgetGroup,
                    allGroups = scheduleEntryList,
                    onSelectGroupClick = {
                        onSettingsChanged(settings.copy(widgetGroup = it))
                    }
                )
            ),
            SettingsUiComponent.ShowWindowsBlock(
                ShowWindowsBlockUi(
                    showWindows = settings.showWindows,
                    onToggle = { checked ->
                        onSettingsChanged(settings.copy(showWindows = checked))
                    }
                )
            ),
            SettingsUiComponent.ScheduleModeBlock(
                ScheduleModeBlockUi(
                    isWeeklyMode = settings.isWeeklyMode,
                    onChange = { weekly ->
                        onSettingsChanged(settings.copy(isWeeklyMode = weekly))
                    }
                )
            ),
            SettingsUiComponent.FavoriteGroupsBlock(
                FavoriteGroupsBlockUi(
                    selectedGroups = settings.favoriteGroups,
                    allGroups = scheduleEntryList,
                    onSelectGroupsClick = ::selectFavouriteGroups
                )
            )
        )
    }
}