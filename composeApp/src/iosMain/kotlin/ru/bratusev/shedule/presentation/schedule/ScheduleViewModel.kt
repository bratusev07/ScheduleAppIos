package ru.bratusev.shedule.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import ru.bratusev.shedule.data.local.PrefsRepository
import ru.bratusev.shedule.data.local.SettingsRepository
import ru.bratusev.shedule.domain.model.ScheduleEntry
import ru.bratusev.shedule.domain.model.SettingsModel
import ru.bratusev.shedule.domain.model.WeekSchedule
import ru.bratusev.shedule.domain.usecase.GetScheduleEntryUseCase
import ru.bratusev.shedule.domain.usecase.GetWeekScheduleUseCase

class ScheduleViewModel(
    private val getScheduleEntryUseCase: GetScheduleEntryUseCase,
    private val getWeekScheduleUseCase: GetWeekScheduleUseCase,
    private val preferenceRepository: PrefsRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState(currentWeekStart = currentDate().currentMonday()))
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        loadPeople()
        loadCurrentEntryId()
        settingsRepository.subscribeSettings().onEach {
            updateUiState(settings = it)
        }.launchIn(viewModelScope)
    }

    private fun loadCurrentEntryId() {
        viewModelScope.launch(Dispatchers.IO) {
            val entryId = preferenceRepository.getEntryId()
            val weekStart = _uiState.value.currentWeekStart
            updateUiState(
                currentEntryId = entryId,
                currentWeekStart = weekStart,
                isLoading = true
            )
            loadWeek(weekStart, entryId)
        }
    }

    fun updateSearchQuery(query: String) {
        updateUiState(currentQuery = query)
    }

    fun selectPerson(entry: ScheduleEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            preferenceRepository.setEntryId(entry.id)
        }
        updateUiState(
            currentEntryId = entry.id,
            currentQuery = "",
            isLoading = true
        )
        loadWeek(_uiState.value.currentWeekStart, entry.id)
    }

    fun selectWeek(date: LocalDate) {
        val weekStart = date.currentMonday()
        updateUiState(
            currentWeekStart = weekStart,
            isLoading = true
        )
        loadWeek(weekStart, _uiState.value.currentEntryId)
    }

    private fun selectDay(date: LocalDate) {
        updateUiState(selectedDay = date)
    }

    private fun loadPeople() {
        viewModelScope.launch {
            try {
                val people = getScheduleEntryUseCase()
                updateUiState(peopleList = people, error = null)
            } catch (e: Exception) {
                updateUiState(error = e.message)
            }
        }
    }

    private fun loadWeek(date: LocalDate, entryId: String) {
        if (entryId.isBlank()) {
            updateUiState(currentWeekSchedule = null, isLoading = false, error = null)
            return
        }

        viewModelScope.launch {
            try {
                val schedule = getWeekScheduleUseCase(date, entryId)
                updateUiState(currentWeekSchedule = schedule, error = null)
            } catch (e: Exception) {
                updateUiState(error = e.message)
            } finally {
                updateUiState(isLoading = false)
            }
        }
    }

    private fun updateUiState(
        peopleList: List<ScheduleEntry>? = null,
        currentEntryId: String? = null,
        currentQuery: String? = null,
        currentWeekStart: LocalDate? = null,
        currentWeekSchedule: WeekSchedule? = null,
        isLoading: Boolean? = null,
        error: String? = null,
        settings: SettingsModel? = null,
        selectedDay: LocalDate? = null
    ) {
        _uiState.update { currentState ->
            val settings = settings ?: currentState.settings
            val newPeopleList = peopleList ?: currentState.peopleList
            val newEntryId = currentEntryId ?: currentState.currentEntryId
            val newQuery = currentQuery ?: currentState.currentQuery
            val newWeekStart = currentWeekStart ?: currentState.currentWeekStart
            val newSchedule = (currentWeekSchedule ?: currentState.currentWeekSchedule)?.let {
                if(newWeekStart > LocalDate.parse(it.weekStartIso.split("T")[0])) null
                else {
                    if(settings.showWindows) it.mapToWindowed()
                    else it
                }
            }
            val newIsLoading = isLoading ?: currentState.isLoading
            val newError = error ?: currentState.error
            val newDay = selectedDay ?: currentDate()

            val components = buildComponents(
                peopleList = newPeopleList,
                currentEntryId = newEntryId,
                currentQuery = newQuery,
                currentWeekStart = newWeekStart,
                currentWeekSchedule = newSchedule,
                isLoading = newIsLoading,
                isWeeklyMode = settings.isWeeklyMode,
                selectedDay = newDay,
                favouriteGroups = settings.favoriteGroups
            )

            currentState.copy(
                peopleList = newPeopleList,
                currentEntryId = newEntryId,
                currentQuery = newQuery,
                currentWeekStart = newWeekStart,
                currentWeekSchedule = newSchedule,
                isLoading = newIsLoading,
                error = newError,
                components = components,
                settings = settings,
                selectedDay = newDay
            )
        }
    }

    private fun buildComponents(
        peopleList: List<ScheduleEntry>,
        currentEntryId: String,
        currentQuery: String,
        currentWeekStart: LocalDate,
        currentWeekSchedule: WeekSchedule?,
        isLoading: Boolean,
        isWeeklyMode: Boolean,
        selectedDay: LocalDate,
        favouriteGroups: List<ScheduleEntry>
    ): List<UiComponent> {
        val weeks = (-4..4).map {
            currentWeekStart.plus(DatePeriod(days = it*7))
        }
        val currentPerson = peopleList.find { it.id == currentEntryId }

        val headerUi = HeaderUi(
            title = "Расписание",
            currentPersonName = currentPerson?.name.orEmpty(),
            currentPersonId = currentEntryId,
            favouriteGroups = favouriteGroups,
            people = peopleList
        )

        val searchSuggestions = if (currentQuery.isNotBlank()) {
            peopleList.filter {
                it.name.contains(currentQuery, ignoreCase = true)
            }
        } else {
            emptyList()
        }

        return buildList {
            add(UiComponent.Header(headerUi))
            add(UiComponent.SearchField(SearchFieldUi(
                    query = currentQuery,
                    suggestions = searchSuggestions,
                    onQueryChange = ::updateSearchQuery,
                    onPersonSelected = ::selectPerson
            )))

            if(isWeeklyMode){
                add(UiComponent.WeekPicker(WeekPickerUi(
                    selectedWeekStart = currentWeekStart,
                    weeks = weeks,
                    onWeekSelected = ::selectWeek
                )))
            } else {
                add(UiComponent.DayPicker(DayPickerUi(
                    currentWeekStart = currentWeekStart,
                    selectedDate = selectedDay,
                    onDaySelected = ::selectDay
                )))
            }

            add(UiComponent.ScheduleContent(ScheduleContentUi(
                    weekSchedule = currentWeekSchedule,
                    isLoading = isLoading,
                    isWeeklyMode = isWeeklyMode
            )))
        }
    }
}