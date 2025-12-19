package ru.bratusev.shedule

import androidx.compose.ui.window.ComposeUIViewController
import ru.bratusev.shedule.data.local.KeyValueStorage
import ru.bratusev.shedule.di.initKoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import platform.Foundation.NSUserDefaults

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    }
) { App() }



class IosKeyValueStorage : KeyValueStorage {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String, default: String): Flow<String> =
        MutableStateFlow(defaults.stringForKey(key) ?: default)

    override fun getBoolean(key: String, default: Boolean): Flow<Boolean> =
        MutableStateFlow(defaults.boolForKey(key))

    override suspend fun putString(key: String, value: String) {
        defaults.setObject(value, key)
    }

    override suspend fun putBoolean(key: String, value: Boolean) {
        defaults.setBool(value, key)
    }

    override suspend fun clear() {
        defaults.dictionaryRepresentation().keys.forEach {
            defaults.removeObjectForKey(it as String)
        }
    }
}
