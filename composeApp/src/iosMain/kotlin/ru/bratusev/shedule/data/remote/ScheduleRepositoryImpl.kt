package ru.bratusev.shedule.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import ru.bratusev.shedule.data.local.PrefsRepository
import ru.bratusev.shedule.data.utils.fetchCachedData
import ru.bratusev.shedule.data.utils.fetchRemoteData
import ru.bratusev.shedule.data.utils.parseEntryJson
import ru.bratusev.shedule.domain.model.ScheduleEntry
import ru.bratusev.shedule.domain.model.WeekSchedule
import ru.bratusev.shedule.presentation.schedule.Constants.REMOTE_CONFIG_URL
import kotlin.time.ExperimentalTime

interface ScheduleRepository {
    suspend fun getWeekSchedule(
        timeMinIso: String,
        timeMaxIso: String,
        personId: String
    ): WeekSchedule?

    suspend fun getScheduleEntry(
        forceRefreshIfOlderThanDays: Int = 7
    ): List<ScheduleEntry>
}

internal class ScheduleRepositoryImpl(
    private val api: ScheduleApi,
    private val preferenceRepository: PrefsRepository,
    private val httpClient: HttpClient
) : ScheduleRepository {

    override suspend fun getWeekSchedule(
        timeMinIso: String,
        timeMaxIso: String,
        personId: String
    ): WeekSchedule? {
        val cacheKey = personId + "_" + timeMinIso.take(10)

        return fetchRemoteData(timeMinIso, timeMaxIso, personId, cacheKey, api, preferenceRepository)
            ?: fetchCachedData(cacheKey, preferenceRepository)
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun getScheduleEntry(forceRefreshIfOlderThanDays: Int): List<ScheduleEntry> =
        withContext(Dispatchers.IO) {
            val (cachedJson, lastUpdate) = preferenceRepository.entryJson.first()
            val currentTime = kotlin.time.Clock.System.now().epochSeconds
            val expirationMillis = forceRefreshIfOlderThanDays * 24 * 60 * 60 * 1000L
            val isExpired = currentTime - lastUpdate > expirationMillis

            if (!isExpired && cachedJson.isNotEmpty()) {
                return@withContext parseEntryJson(cachedJson)
            }

            val remoteJson = downloadJsonFromUrl(REMOTE_CONFIG_URL)

            if (remoteJson.isNotBlank()) {
                preferenceRepository.setEntryJson(remoteJson, currentTime)
                return@withContext parseEntryJson(remoteJson)
            }

            if (cachedJson.isNotEmpty()) {
                return@withContext parseEntryJson(cachedJson)
            }

            emptyList()
        }

    suspend fun downloadJsonFromUrl(url: String): String = withContext(Dispatchers.IO) {
        try {
            httpClient.get(url).bodyAsText()
        }catch (_: Exception) {
            ""
        }
    }
}
