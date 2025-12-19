package ru.bratusev.shedule.presentation.schedule.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import ru.bratusev.shedule.domain.model.DaySchedule
import ru.bratusev.shedule.domain.model.WeekSchedule

@Composable
internal fun ScheduleContent(
    week: WeekSchedule?,
    isLoading: Boolean,
    isWeeklyMode: Boolean,
    selectedDay: LocalDate,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && week == null -> {
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        else -> {
            if(week?.days != null && week.days.isNotEmpty()) {
                if(isWeeklyMode) {
                    LazyColumn(modifier.fillMaxSize()) {
                        items(week.days) { day ->
                            DayCard(day)
                        }
                    }
                } else {
                    LazyColumn(modifier.fillMaxSize()) {
                        week.days.find { it.dateKey == selectedDay.toString() }?.let {
                            item {
                                DayCard(it)
                            }
                        }
                    }
                }
            } else {
                Text(text = "Пусто", Modifier.fillMaxSize(), textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
internal fun DayCard(day: DaySchedule) {
    Card(Modifier
        .fillMaxWidth()
        .padding(vertical = 6.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(formatDayHeader(day.dateKey), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            day.lessons.forEach { l ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text("${l.startIso.substring(11,16)}-${l.endIso.substring(11,16)}", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(l.courseName, style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 20.sp))
                        HorizontalDivider(thickness = 3.dp, modifier = Modifier.padding(vertical = 3.dp))
                        Text(l.title, style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 14.sp, fontSize = 13.sp, fontStyle = FontStyle.Italic))
                        Spacer(Modifier.height(4.dp))
                        Row {
                            if (l.teacherName.isNotBlank()) {
                                Text(l.teacherName.mapTeacherToUi(), color = Color.Gray, fontSize = 15.sp)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (!l.location.isNullOrBlank()) {
                                Text(l.location, color = Color.Gray, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun String.mapTeacherToUi(): String {
    val teacherData = this.trim().split(" ")
    return when {
        teacherData.isEmpty() -> ""
        teacherData.size == 1 -> teacherData[0]
        teacherData.size == 2 -> "${teacherData[0]} ${teacherData[1].first()}."
        else -> "${teacherData[0]} ${teacherData[1].first()}. ${teacherData[2].first()}."
    }
}


private fun formatDayHeader(dateKey: String): String {
    val d = LocalDate.parse(dateKey)
    val day = d.dayOfMonth
    val month = d.month.name
    val dow = d.dayOfWeek.name
    return "$day $month, $dow"
}