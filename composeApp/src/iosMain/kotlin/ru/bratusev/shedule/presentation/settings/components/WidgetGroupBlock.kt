package ru.bratusev.shedule.presentation.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.bratusev.shedule.presentation.settings.WidgetGroupBlockUi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun WidgetGroupBlock(
    ui: WidgetGroupBlockUi,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints {
        val maxSheetHeight = maxHeight * 0.5f

        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        val scope = rememberCoroutineScope()
        var isSheetOpen by remember { mutableStateOf(false) }
        var query by remember { mutableStateOf("") }

        val filteredGroups = remember(ui.allGroups, query) {
            if (query.isBlank()) {
                ui.allGroups
            } else {
                ui.allGroups.filter {
                    it.name.contains(query, ignoreCase = true)
                }
            }
        }

        if (isSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            isSheetOpen = false
                            query = ""
                        }
                    }
                },
                sheetState = sheetState,
                dragHandle = { SheetHandle() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxSheetHeight)
                ) {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Поиск группы...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = MaterialTheme.shapes.extraSmall,
                        singleLine = true
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        items(filteredGroups, key = { it.id }) { group ->
                            ListItem(
                                headlineContent = { Text(group.name) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        ui.onSelectGroupClick(group)
                                        scope.launch { sheetState.hide() }
                                            .invokeOnCompletion {
                                                isSheetOpen = false
                                                query = ""
                                            }
                                    }
                                    .padding(vertical = 4.dp)
                            )
                        }

                        if (filteredGroups.isEmpty()) {
                            item {
                                Text(
                                    text = "Ничего не найдено",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                "Группа для виджета",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    isSheetOpen = true
                    scope.launch { sheetState.show() }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(ui.selectedGroup?.name ?: "Не выбрано")
            }
        }
    }
}


@Composable
fun Float.pxToDp(density: Density): Dp = with(density) { this@pxToDp.toDp() }

@Composable
fun SheetHandle() {
    Spacer(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .width(32.dp)
            .height(4.dp)
            .background(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                shape = RoundedCornerShape(50)
            )
    )
}