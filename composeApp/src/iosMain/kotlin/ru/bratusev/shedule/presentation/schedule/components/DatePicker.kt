package ru.bratusev.shedule.presentation.schedule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.bratusev.shedule.presentation.schedule.DayPickerUi
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private val dayOfWeekShortNames = mapOf(
    DayOfWeek.MONDAY to "ПН",
    DayOfWeek.TUESDAY to "ВТ",
    DayOfWeek.WEDNESDAY to "СР",
    DayOfWeek.THURSDAY to "ЧТ",
    DayOfWeek.FRIDAY to "ПТ",
    DayOfWeek.SATURDAY to "СБ",
    DayOfWeek.SUNDAY to "ВС"
)

@Composable
fun DatePickerComponent(
    modifier: Modifier = Modifier,
    dayPickerUi: DayPickerUi,
    onWeekSelected: (LocalDate) -> Unit
) {
    val weekStart = dayPickerUi.currentWeekStart ?: return

    Column(modifier = modifier) {
        WeekSelectorRow(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            weekStart = weekStart,
            onPrevWeek = { onWeekSelected(weekStart.plus(DatePeriod(days = -7))) },
            onNextWeek = { onWeekSelected(weekStart.plus(DatePeriod(days = 7))) }
        )

        LazyRow(
            modifier = Modifier
                .wrapContentWidth()
                .align(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            items(7) { index ->
                DayOfWeekItem(dayPickerUi = dayPickerUi, index = index)
            }
        }
    }
}

@Composable
fun WeekSelectorRow(
    modifier: Modifier = Modifier,
    weekStart: LocalDate,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit
) {
    val weekEnd = weekStart.plus(DatePeriod(days = 6))

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onPrevWeek,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = "Предыдущая неделя",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        Text(
            text = "${weekStart.dayOfMonth.toString().padStart(2, '0')}.${weekStart.monthNumber.toString().padStart(2, '0')} – " +
                    "${weekEnd.dayOfMonth.toString().padStart(2, '0')}.${weekEnd.monthNumber.toString().padStart(2, '0')}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        IconButton(
            onClick = onNextWeek,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Следующая неделя",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DayOfWeekItem(
    dayPickerUi: DayPickerUi,
    index: Int
) {
    val weekStart = dayPickerUi.currentWeekStart ?: return
    val day = weekStart.plus(DatePeriod(days = index))

    val isSelected = dayPickerUi.selectedDate?.let { selected ->
        selected.year == day.year &&
                selected.monthNumber == day.monthNumber &&
                selected.dayOfMonth == day.dayOfMonth
    } ?: false

    val dayLabel = dayOfWeekShortNames[day.dayOfWeek] ?: "??"

    FilterChip(
        selected = isSelected,
        onClick = { dayPickerUi.onDaySelected(day) },
        label = {
            Text(
                text = dayLabel,
                style = MaterialTheme.typography.bodySmall
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            labelColor = if (isSelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    )
}