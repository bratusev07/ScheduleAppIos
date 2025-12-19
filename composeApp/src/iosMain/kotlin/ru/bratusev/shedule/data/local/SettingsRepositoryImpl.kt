package ru.bratusev.shedule.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import ru.bratusev.shedule.data.models.toJson
import ru.bratusev.shedule.data.models.toScheduleEntryList
import ru.bratusev.shedule.data.models.toScheduleEntryOrNull
import ru.bratusev.shedule.domain.model.SettingsModel
import ru.bratusev.shedule.presentation.settings.AppTheme
import kotlinx.coroutines.flow.combine

interface KeyValueStorage {
    fun getString(key: String, default: String = ""): Flow<String>
    fun getBoolean(key: String, default: Boolean = false): Flow<Boolean>
    suspend fun putString(key: String, value: String)
    suspend fun putBoolean(key: String, value: Boolean)
    suspend fun clear()
}

interface SettingsRepository {
    suspend fun dropSettingsToDefault(): SettingsModel
    fun fetchSettings(): SettingsModel
    fun subscribeSettings(): Flow<SettingsModel>
    suspend fun updateSettings(settingsModel: SettingsModel): SettingsModel
}

object SettingsKeys {
    const val THEME = "theme"
    const val SHOW_WINDOWS = "show_windows"
    const val IS_WEEKLY_MODE = "is_weekly_mode"
    const val WIDGET_GROUP = "widget_group_json"
    const val FAVORITE_GROUPS = "favorite_groups_json"
}

class SettingsRepositoryImpl(
    private val storage: KeyValueStorage
) : SettingsRepository {

    override suspend fun dropSettingsToDefault(): SettingsModel {
        val def = DefaultSettingsData.default
        storage.putString(SettingsKeys.THEME, def.theme.name)
        storage.putBoolean(SettingsKeys.SHOW_WINDOWS, def.showWindows)
        storage.putBoolean(SettingsKeys.IS_WEEKLY_MODE, def.isWeeklyMode)
        storage.putString(SettingsKeys.WIDGET_GROUP, "")
        storage.putString(SettingsKeys.FAVORITE_GROUPS, "")
        return def
    }

    override fun subscribeSettings(): Flow<SettingsModel> =
        combine(
            storage.getString(SettingsKeys.THEME, DefaultSettingsData.default.theme.name),
            storage.getBoolean(SettingsKeys.SHOW_WINDOWS, DefaultSettingsData.default.showWindows),
            storage.getBoolean(SettingsKeys.IS_WEEKLY_MODE, DefaultSettingsData.default.isWeeklyMode),
            storage.getString(SettingsKeys.WIDGET_GROUP, ""),
            storage.getString(SettingsKeys.FAVORITE_GROUPS, "")
        ) { theme, showWindows, isWeekly, widgetGroup, favorites ->

            SettingsModel(
                theme = AppTheme.valueOf(theme),
                showWindows = showWindows,
                isWeeklyMode = isWeekly,
                widgetGroup = widgetGroup.toScheduleEntryOrNull(),
                favoriteGroups = favorites.toScheduleEntryList()
            )
        }

    override fun fetchSettings(): SettingsModel =
        runBlocking {
            subscribeSettings().first()
        }

    override suspend fun updateSettings(settingsModel: SettingsModel): SettingsModel {
        storage.putString(SettingsKeys.THEME, settingsModel.theme.name)
        storage.putBoolean(SettingsKeys.SHOW_WINDOWS, settingsModel.showWindows)
        storage.putBoolean(SettingsKeys.IS_WEEKLY_MODE, settingsModel.isWeeklyMode)
        storage.putString(SettingsKeys.WIDGET_GROUP, settingsModel.widgetGroup.toJson())
        storage.putString(SettingsKeys.FAVORITE_GROUPS, settingsModel.favoriteGroups.toJson())

        return settingsModel
    }
}


object DefaultSettingsData {
    val default = SettingsModel(
        theme = AppTheme.SYSTEM,
        widgetGroup = null,
        showWindows = true,
        isWeeklyMode = true,
        favoriteGroups = emptyList()
    )
}