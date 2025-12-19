package ru.bratusev.shedule.data.utils

import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import ru.bratusev.shedule.data.local.PrefsRepository
import ru.bratusev.shedule.data.remote.*
import ru.bratusev.shedule.domain.model.DaySchedule
import ru.bratusev.shedule.domain.model.Lesson
import ru.bratusev.shedule.domain.model.WeekSchedule
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
internal suspend fun fetchCachedData(
    cacheKey: String,
    prefs: PrefsRepository
): WeekSchedule? {
    val cachedJson = prefs.getScheduleCache(cacheKey).first()
    val cachedTs = prefs.getScheduleTimestamp(cacheKey).first()
    val now = kotlin.time.Clock.System.now().epochSeconds

    return if (cachedJson.isNotEmpty() && now - cachedTs < 2 * 24 * 60 * 60 * 1000L) { // 2 days
        runCatching { Json.decodeFromString<WeekSchedule>(cachedJson) }.getOrNull()
    } else null
}

internal suspend fun fetchRemoteData(
    timeMinIso: String,
    timeMaxIso: String,
    personId: String,
    cacheKey: String,
    api: ScheduleApi,
    prefs: PrefsRepository
): WeekSchedule? {
    val response = try {
        val request = ScheduleRequest(
            timeMin = timeMinIso,
            timeMax = timeMaxIso,
            attendeePersonId = listOf(personId),
            size = 1000,
        )

        api.getGroupSchedule(request).let {
            if (it.embedded?.events.isNullOrEmpty()) {
                api.getRoomSchedule(
                    request.copy(
                        attendeePersonId = null,
                        roomId = listOf(personId)
                    )
                )
            } else it
        }
    } catch (_: Exception) {
        val cachedJson = prefs.getScheduleCache(cacheKey).first()
        return runCatching { Json.decodeFromString<WeekSchedule>(cachedJson) }.getOrNull()
    }

    return parseWeekJson(response, timeMinIso, timeMaxIso, cacheKey, prefs)
}

@OptIn(ExperimentalTime::class)
private suspend fun parseWeekJson(
    response: ScheduleResponse,
    timeMinIso: String,
    timeMaxIso: String,
    cacheKey: String,
    prefs: PrefsRepository
): WeekSchedule? {
    val now = kotlin.time.Clock.System.now().epochSeconds
    val embedded = response.embedded ?: return null

    val events = embedded.events
    val locations = embedded.eventLocations
    val rooms = embedded.rooms
    val eventRooms = embedded.eventRooms
    val courseUnits = embedded.courseUnitRealizations
    val persons = embedded.persons
    val eventAttendees = embedded.eventAttendees

    val roomHrefToName = buildRoomHrefToNameMap(rooms)
    val eventIdToRoom = buildEventIdToRoomMap(locations, eventRooms, roomHrefToName, events)
    val courseIdToName = buildCourseIdToNameMap(courseUnits)
    val eventIdToCourseId = buildEventIdToCourseIdMap(events)
    val personIdToName = buildPersonIdToNameMap(persons)
    val eventIdToTeacherId = buildEventIdToTeacherIdMap(eventAttendees)

    val lessons = events.mapNotNull { event ->
        event.start?.let { start ->
            event.end?.let { end ->
                val courseId = eventIdToCourseId[event.id] ?: ""
                val courseName = courseIdToName[courseId] ?: ""
                val teacherId = eventIdToTeacherId[event.id] ?: ""
                val teacherName = personIdToName[teacherId] ?: ""

                Lesson(
                    id = event.id,
                    title = event.name ?: "",
                    courseName = courseName,
                    teacherName = teacherName,
                    startIso = start,
                    endIso = end,
                    location = eventIdToRoom[event.id]
                )
            }
        }
    }

    val days = lessons
        .groupBy { it.startIso.substring(0, 10) }
        .map { (date, dayLessons) ->
            DaySchedule(
                dateKey = date,
                lessons = dayLessons.sortedBy { it.startIso }
            )
        }

    val week = WeekSchedule(
        weekStartIso = timeMinIso,
        weekEndIso = timeMaxIso,
        days = days
    )

    runCatching {
        val json = Json.encodeToString(week)
        prefs.setScheduleCache(cacheKey, json, now)
    }

    return week
}


private fun buildRoomHrefToNameMap(rooms: List<RoomDto>): Map<String, String?> =
    rooms.associate { room ->
        (room.links?.self?.href ?: "") to (room.nameShort ?: room.name)
    }

private fun buildEventIdToRoomMap(
    locations: List<EventLocationDto>,
    eventRooms: List<EventRoomDto>,
    roomHrefToName: Map<String, String?>,
    events: List<EventDto>
): Map<String, String?> {
    val eventHrefToId = events.associate { "/${it.id}" to it.id }

    val eventIdToRoomViaLink = eventRooms.mapNotNull { er ->
        val eventHref = er.links.event?.href ?: return@mapNotNull null
        val roomHref = er.links.room?.href ?: return@mapNotNull null
        val eventId = eventHrefToId[eventHref] ?: return@mapNotNull null
        val roomName = roomHrefToName[roomHref]
        eventId to roomName
    }.toMap()

    return locations.associate { loc ->
        val fallbackRoom = eventIdToRoomViaLink[loc.eventId]
        loc.eventId to (loc.customLocation ?: fallbackRoom)
    }
}

private fun buildCourseIdToNameMap(courseUnits: List<CourseUnitRealizationDto>): Map<String, String> =
    courseUnits.associate { it.id to (it.name ?: it.nameShort ?: "") }

private fun buildEventIdToCourseIdMap(events: List<EventDto>): Map<String, String> =
    events.associate { event ->
        val courseId = event.links?.courseUnitRealization?.href?.substringAfterLast("/") ?: ""
        event.id to courseId
    }

private fun buildPersonIdToNameMap(persons: List<PersonDto>): Map<String, String> =
    persons.associate { person ->
        person.id to (person.fullName ?: "${person.lastName} ${person.firstName}")
    }

private fun buildEventIdToTeacherIdMap(eventAttendees: List<EventAttendeeDto>): Map<String, String> =
    eventAttendees
        .filter { it.roleId == "TEACH" }
        .groupBy { it.links?.event?.href?.substringAfterLast("/") ?: "" }
        .mapValues { (_, attendees) ->
            attendees.firstOrNull()
                ?.links?.person?.href
                ?.substringAfterLast("/") ?: ""
        }