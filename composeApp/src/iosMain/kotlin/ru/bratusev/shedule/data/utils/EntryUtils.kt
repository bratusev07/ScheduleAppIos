package ru.bratusev.shedule.data.utils

import ru.bratusev.shedule.domain.model.ScheduleEntry

import kotlinx.serialization.json.*

internal fun parseEntryJson(json: String): List<ScheduleEntry> {
    if (json.isBlank()) return emptyList()

    val element = try {
        Json.parseToJsonElement(json)
    } catch (_: Exception) {
        return emptyList()
    }

    val array = element as? JsonArray ?: return emptyList()

    return array.mapNotNull { item ->
        val obj = item as? JsonObject ?: return@mapNotNull null

        val id =
            obj["id"]?.jsonPrimitive?.contentOrNull
                ?: obj["roomId"]?.jsonPrimitive?.contentOrNull
                ?: obj["personId"]?.jsonPrimitive?.contentOrNull
                ?: obj["person_id"]?.jsonPrimitive?.contentOrNull
                ?: return@mapNotNull null

        val name =
            obj["name"]?.jsonPrimitive?.contentOrNull
                ?: obj["fullName"]?.jsonPrimitive?.contentOrNull
                ?: obj["title"]?.jsonPrimitive?.contentOrNull
                ?: ""

        val type =
            obj["type"]?.jsonPrimitive?.contentOrNull
                ?: obj["kind"]?.jsonPrimitive?.contentOrNull
                ?: ""

        ScheduleEntry(
            id = id,
            name = name,
            type = type
        )
    }
}