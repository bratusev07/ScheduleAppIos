package ru.bratusev.shedule.presentation.schedule

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import org.koin.compose.koinInject
import ru.bratusev.shedule.domain.model.ScheduleEntry
import ru.bratusev.shedule.presentation.schedule.components.DatePickerComponent
import ru.bratusev.shedule.presentation.schedule.components.PersonSearchField
import ru.bratusev.shedule.presentation.schedule.components.PersonSearchSuggestions
import ru.bratusev.shedule.presentation.schedule.components.ScheduleContent
import ru.bratusev.shedule.presentation.schedule.components.ScheduleTopAppBar
import ru.bratusev.shedule.presentation.schedule.components.WeekPicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    vm: ScheduleViewModel = koinInject<ScheduleViewModel>(),
    modifier: Modifier = Modifier.fillMaxSize(),
    onSettingsClicked: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val uiState = vm.uiState.collectAsState()

    Scaffold { padding ->
        Column(
            modifier = modifier
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 10.dp,
                    bottom = 20.dp
                ),
        ) {
            for (item in uiState.value.components) {
                when (item) {
                    is UiComponent.ScheduleContent -> ScheduleContentComponent(
                        scheduleContentUi = item.data,
                        selectedDay = uiState.value.selectedDay
                    )
                    is UiComponent.SearchField -> SearchFieldComponent(
                        searchFieldUi = item.data,
                        onQueryChanged = vm::updateSearchQuery,
                        onPersonSelected = { person ->
                            focusManager.clearFocus()
                            vm.selectPerson(person)
                        }
                    )

                    is UiComponent.WeekPicker -> WeekPickerComponent(weekPickerUi = item.data) { week ->
                        vm.selectWeek(week)
                    }

                    is UiComponent.Header -> HeaderComponent(
                        headerUi = item.data,
                        onSettingsClick = onSettingsClicked
                    ) { vm.selectPerson(it) }

                    is UiComponent.DayPicker -> DayPickerComponent(
                        dayPickerUi = item.data,
                        onWeekSelected = { vm.selectWeek(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun HeaderComponent(
    modifier: Modifier = Modifier,
    headerUi: HeaderUi,
    onSettingsClick: () -> Unit,
    onPersonSelected: (ScheduleEntry) -> Unit
) {
    ScheduleTopAppBar(
        currentPersonId = headerUi.currentPersonId,
        people = headerUi.people,
        favouritePeople = headerUi.favouriteGroups,
        onSettingsClick = onSettingsClick,
        onPersonSelected = onPersonSelected
    )
}

@Composable
fun SearchFieldComponent(
    modifier: Modifier = Modifier,
    searchFieldUi: SearchFieldUi,
    onPersonSelected: (ScheduleEntry) -> Unit,
    onQueryChanged: (String) -> Unit,
) {
    Column {
        PersonSearchField(
            query = searchFieldUi.query,
            onQueryChange = onQueryChanged,
            modifier = Modifier.fillMaxWidth()
        )

        if (searchFieldUi.query.isNotBlank()) {
            PersonSearchSuggestions(
                query = searchFieldUi.query,
                people = searchFieldUi.suggestions,
                onPersonSelected = onPersonSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp)
            )
        }
    }
}

@Composable
fun ScheduleContentComponent(
    modifier: Modifier = Modifier,
    scheduleContentUi: ScheduleContentUi?,
    selectedDay: LocalDate
) {
    Column {
        Spacer(Modifier.height(16.dp))
        if (scheduleContentUi == null) {
            Text(
                text = "Нет информации",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        } else {
            ScheduleContent(
                week = scheduleContentUi.weekSchedule,
                isLoading = scheduleContentUi.isLoading,
                isWeeklyMode = scheduleContentUi.isWeeklyMode,
                selectedDay = selectedDay
            )
        }
    }
}

@Composable
fun WeekPickerComponent(
    modifier: Modifier = Modifier,
    weekPickerUi: WeekPickerUi,
    onWeekSelected: (LocalDate) -> Unit
) {
    Column {
        Spacer(Modifier.height(16.dp))
        weekPickerUi.selectedWeekStart?.let {
            WeekPicker(
                selectedDate = it,
                onSelect = onWeekSelected
            )
        }
    }
}

@Composable
fun DayPickerComponent(
    modifier: Modifier = Modifier,
    dayPickerUi: DayPickerUi,
    onWeekSelected: (LocalDate) -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        Spacer(Modifier.height(8.dp))
        DatePickerComponent(
            dayPickerUi = dayPickerUi,
            onWeekSelected = onWeekSelected,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}