package ru.bratusev.shedule.presentation.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import org.koin.compose.koinInject
import ru.bratusev.shedule.presentation.settings.components.FavoriteGroupsBlock
import ru.bratusev.shedule.presentation.settings.components.SaveSettingsButton
import ru.bratusev.shedule.presentation.settings.components.ScheduleModeBlock
import ru.bratusev.shedule.presentation.settings.components.ShowWindowsBlock
import ru.bratusev.shedule.presentation.settings.components.ThemeBlock
import ru.bratusev.shedule.presentation.settings.components.WidgetGroupBlock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    vm: SettingsViewModel = koinInject(),
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val state = vm.uiState.collectAsState()

    state.value.let { ui ->
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(ui.screenName)
                        SaveSettingsButton(
                            enabled = ui.hasChanges,
                            onClick = { vm.saveSettings() }
                        )
                    }
                )
            }
        ) { padding ->
            LazyColumn(modifier = modifier.padding(padding)) {
                items(ui.components) { component ->
                    SettingsComponent(component)
                }
            }
        }
    }
}

@Composable
fun SettingsComponent(component: SettingsUiComponent) {
    when (component) {
        is SettingsUiComponent.ThemeBlock -> ThemeBlock(component.data)
        is SettingsUiComponent.WidgetGroupBlock -> WidgetGroupBlock(component.data)
        is SettingsUiComponent.ShowWindowsBlock -> ShowWindowsBlock(component.data)
        is SettingsUiComponent.ScheduleModeBlock -> ScheduleModeBlock(component.data)
        is SettingsUiComponent.FavoriteGroupsBlock -> FavoriteGroupsBlock(component.data)
    }
}
