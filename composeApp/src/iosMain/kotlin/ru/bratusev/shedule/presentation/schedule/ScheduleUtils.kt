package ru.bratusev.shedule.presentation.schedule

import ru.bratusev.shedule.domain.model.DaySchedule
import ru.bratusev.shedule.domain.model.Lesson
import ru.bratusev.shedule.domain.model.WeekSchedule

fun WeekSchedule.mapToWindowed() = copy(
    days = days.map { it.mapToWindowed() }
)

fun DaySchedule.mapToWindowed(): DaySchedule {

    val windowedLessons = Constants.lessonSlots.map { (slotStart, slotEnd) ->
        val overlappingLesson = lessons.find { lesson ->
            val lessonStart = lesson.startIso.substringAfter("T").substringBefore("+")
            val lessonEnd = lesson.endIso.substringAfter("T").substringBefore("+")
            lessonStart < slotEnd && lessonEnd > slotStart
        }

        overlappingLesson ?: createWindowLesson(slotStart, slotEnd, dateKey)
    }
    val filtered = windowedLessons.removeDuplicated()
    return copy(lessons = filtered)
}

private fun List<Lesson>.removeDuplicated() = buildList<Lesson> {
        val lessons = this@removeDuplicated

        val sorted = lessons.sortedBy { it.startIso }

        var lastEnd = sorted[0].endIso
        add(sorted[0])

        for (i in 1 until sorted.size) {
            val current = sorted[i]
            val currentStart = current.startIso
            if (currentStart < lastEnd) { continue }

            add(current)
            lastEnd = current.endIso
        }
    }

private fun createWindowLesson(
    start: String,
    end: String,
    dateKey: String
) = Lesson(
    id = "window-$dateKey-$start",
    title = "Окно",
    courseName = "",
    teacherName = "",
    startIso = "${dateKey}T$start+00:00",
    endIso = "${dateKey}T$end+00:00",
    location = null
)