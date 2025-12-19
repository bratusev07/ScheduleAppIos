package ru.bratusev.shedule.domain.model

import kotlinx.serialization.Serializable

data class ScheduleEntry(
    val id: String,
    val name: String,
    val type: String
)

@Serializable
data class Lesson(
    val id: String,
    val title: String,
    val courseName: String,
    val teacherName: String,
    val startIso: String,
    val endIso: String,
    val location: String?
)

@Serializable
data class DaySchedule(
    val dateKey: String,
    val lessons: List<Lesson>
)

@Serializable
data class WeekSchedule(
    val weekStartIso: String,
    val weekEndIso: String,
    val days: List<DaySchedule>
)

