package ru.bratusev.shedule.data.models

import kotlinx.serialization.*
import kotlinx.serialization.json.*
import ru.bratusev.shedule.domain.model.ScheduleEntry
import kotlin.collections.map

@Serializable
data class ScheduleEntryDto(
    val id: String,
    val name: String,
    val type: String
)

fun ScheduleEntry.toDto() = ScheduleEntryDto(id, name, type)
fun ScheduleEntryDto.toDomain() = ScheduleEntry(id, name, type)

fun ScheduleEntry?.toJson(): String =
    this?.let { Json.encodeToString(it.toDto()) } ?: ""

fun String.toScheduleEntryOrNull(): ScheduleEntry? =
    if (this.isBlank()) null else Json.decodeFromString<ScheduleEntryDto>(this).toDomain()

fun List<ScheduleEntry>.toJson(): String =
    Json.encodeToString(this.map { it.toDto() })

fun String.toScheduleEntryList(): List<ScheduleEntry> =
    if (this.isBlank()) emptyList()
    else Json.decodeFromString<List<ScheduleEntryDto>>(this).map { it.toDomain() }
