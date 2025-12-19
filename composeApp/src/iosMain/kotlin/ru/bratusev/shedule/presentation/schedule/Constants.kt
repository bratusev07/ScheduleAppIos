package ru.bratusev.shedule.presentation.schedule

object Constants {
    val lessonSlots = mapOf(
        "08:00:00" to "08:35:00",
        "09:50:00" to "11:25:00",
        "11:55:00" to "13:30:00",
        "13:45:00" to "15:20:00",
        "15:50:00" to "17:25:00",
        "17:35:00" to "19:10:00",
        "19:15:00" to "20:50:00",
    )


    const val BASE_URL = "https://schedule.rdcenter.ru/"
    const val REMOTE_CONFIG_URL =
        "https://raw.githubusercontent.com/bratusev07/app-config/main/groups.json"
}