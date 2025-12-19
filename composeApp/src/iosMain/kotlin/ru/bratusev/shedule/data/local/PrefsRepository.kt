package ru.bratusev.shedule.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PrefsRepository(private val dataStore: DataStore<Preferences>) {

    private val KEY_ENTRY_ID = stringPreferencesKey("person_id")
    private val KEY_ENTRY_JSON = stringPreferencesKey("people_json")
    private val KEY_ENTRY_TS = longPreferencesKey("people_ts")

    private fun scheduleKey(id: String) = stringPreferencesKey("schedule_$id")
    private fun scheduleTsKey(id: String) = longPreferencesKey("schedule_ts_$id")

    suspend fun setEntryId(id: String) {
        dataStore.edit { prefs ->
            prefs[KEY_ENTRY_ID] = id
        }
    }

    suspend fun getEntryId(): String = dataStore.data.map { it[KEY_ENTRY_ID].orEmpty() }.first()

    suspend fun setEntryJson(json: String, timestampMillis: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_ENTRY_JSON] = json
            prefs[KEY_ENTRY_TS] = timestampMillis
        }
    }

    val entryJson: Flow<Pair<String, Long>> = dataStore.data.map { prefs ->
        (prefs[KEY_ENTRY_JSON].orEmpty() to (prefs[KEY_ENTRY_TS] ?: 0L))
    }

    suspend fun setScheduleCache(key: String, json: String, timestampMillis: Long) {
        dataStore.edit { prefs ->
            prefs[scheduleKey(key)] = json
            prefs[scheduleTsKey(key)] = timestampMillis
        }
    }

    fun getScheduleCache(key: String): Flow<String> =
        dataStore.data.map { it[scheduleKey(key)].orEmpty() }

    fun getScheduleTimestamp(key: String): Flow<Long> =
        dataStore.data.map { it[scheduleTsKey(key)] ?: 0L }
}