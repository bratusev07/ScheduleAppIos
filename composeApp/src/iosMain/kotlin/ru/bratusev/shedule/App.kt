package ru.bratusev.shedule

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.koin.compose.koinInject
import ru.bratusev.shedule.data.local.SettingsRepository
import ru.bratusev.shedule.domain.model.SettingsModel
import ru.bratusev.shedule.presentation.schedule.ScheduleScreen
import ru.bratusev.shedule.presentation.settings.AppTheme
import ru.bratusev.shedule.presentation.settings.SettingsScreen
import ru.bratusev.shedule.presentation.ui.theme.SheduleTheme

@Composable
fun App() {
    val settingsRepository = koinInject<SettingsRepository>()
    val systemDark = isSystemInDarkTheme()
    val settingsState by settingsRepository.subscribeSettings().collectAsState(initial = SettingsModel())

    val darkTheme = when (settingsState.theme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> systemDark
    }

    SheduleTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = "login"
        ) {
            composable("login") {
                ScheduleScreen {
                    navController.navigate("settings")
                }
            }
            composable("settings") {
                SettingsScreen()
            }
        }
    }
}