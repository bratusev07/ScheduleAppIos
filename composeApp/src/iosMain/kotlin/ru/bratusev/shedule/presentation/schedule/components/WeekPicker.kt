package ru.bratusev.shedule.presentation.schedule.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import ru.bratusev.shedule.presentation.schedule.currentMonday

@Composable
internal fun WeekPicker(selectedDate: LocalDate, onSelect: (LocalDate) -> Unit) {
    val start = academicSemesterStartForDate(selectedDate)
    val weeks = (0 until 20).map { start.plus(DatePeriod(days = it*7)) }

    val listState = rememberLazyListState()

    val selectedIndex = weeks.indexOfFirst {
        it == selectedDate.currentMonday()
    }.coerceAtLeast(0)

    LaunchedEffect(Unit) {
        listState.scrollToItem(selectedIndex)
    }

    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(weeks) { idx, monday ->
            val isSelected = selectedDate.currentMonday() == monday
            val text = (idx + 1).toString()
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(monday) },
                label = { Text(text) },
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

private fun academicSemesterStartForDate(date: LocalDate): LocalDate {
    val year = date.year

    fun firstMondayOnOrAfter(base: LocalDate): LocalDate {
        val daysUntilMonday = (1 - base.dayOfWeek.isoDayNumber + 7) % 7
        return base.plus(DatePeriod(days = daysUntilMonday))
    }

    val fallStart = firstMondayOnOrAfter(LocalDate(year, 9, 1))
    val springStart = firstMondayOnOrAfter(LocalDate(year, 2, 7))

    return when {
        date >= fallStart -> fallStart
        date < springStart -> firstMondayOnOrAfter(LocalDate(year - 1, 9, 1))
        else -> springStart
    }
}
