package ru.bratusev.shedule.presentation.schedule

import androidx.compose.runtime.Stable
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import ru.bratusev.shedule.domain.model.ScheduleEntry
import ru.bratusev.shedule.domain.model.SettingsModel
import ru.bratusev.shedule.domain.model.WeekSchedule
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

sealed interface UiComponent {
    data class Header(val data: HeaderUi) : UiComponent
    data class SearchField(val data: SearchFieldUi) : UiComponent
    data class WeekPicker(val data: WeekPickerUi) : UiComponent
    data class ScheduleContent(val data: ScheduleContentUi) : UiComponent
    data class DayPicker(val data: DayPickerUi) : UiComponent
}

@OptIn(ExperimentalTime::class)
fun LocalDate.currentMonday(): LocalDate {
    return this.minus(DatePeriod(this.dayOfWeek.isoDayNumber - 1))
}

@OptIn(ExperimentalTime::class)
fun currentDate(): LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

data class ScheduleUiState @OptIn(ExperimentalTime::class) constructor(
    val components: List<UiComponent> = listOf(
        UiComponent.Header(HeaderUi()),
        UiComponent.SearchField(SearchFieldUi()),
        UiComponent.WeekPicker(WeekPickerUi()),
        UiComponent.ScheduleContent(ScheduleContentUi()),
    ),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentEntryId: String = "",
    val currentQuery: String = "",
    val currentWeekStart: LocalDate = currentDate().currentMonday(),
    val peopleList: List<ScheduleEntry> = emptyList(),
    val currentWeekSchedule: WeekSchedule? = null,
    val settings: SettingsModel = SettingsModel(),
    val selectedDay: LocalDate = currentDate()
)

@Stable
data class HeaderUi(
    val title: String = "Расписание",
    val currentPersonName: String = "",
    val currentPersonId: String = "",
    val favouriteGroups: List<ScheduleEntry> = emptyList(),
    val people: List<ScheduleEntry> = emptyList()
)

@Stable
data class SearchFieldUi(
    val query: String = "",
    val suggestions: List<ScheduleEntry> = emptyList(),
    val onQueryChange: (String) -> Unit = {},
    val onPersonSelected: (ScheduleEntry) -> Unit = {}
)

@Stable
data class WeekPickerUi(
    val selectedWeekStart: LocalDate? = null,
    val weeks: List<LocalDate> = emptyList(),
    val onWeekSelected: (LocalDate) -> Unit = {}
)

@Stable
data class ScheduleContentUi(
    val weekSchedule: WeekSchedule? = null,
    val isWeeklyMode: Boolean = false,
    val isLoading: Boolean = false
)

@Stable
data class DayPickerUi(
    val selectedDate: LocalDate? = currentDate().currentMonday(),
    val currentWeekStart: LocalDate? = null,
    val onDaySelected: (LocalDate) -> Unit = {}
)