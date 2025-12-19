package ru.bratusev.shedule.presentation.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.bratusev.shedule.presentation.settings.FavoriteGroupsBlockUi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun FavoriteGroupsBlock(
    ui: FavoriteGroupsBlockUi,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val scope = rememberCoroutineScope()
    var isSheetOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    var selectedGroupsInDialog by remember(ui.selectedGroups) {
        mutableStateOf(ui.selectedGroups.toMutableList())
    }

    val selectedIds = selectedGroupsInDialog.map { it.id }.toSet()

    val filteredGroups = remember(ui.allGroups, query, selectedIds) {
        val baseList = if (query.isBlank()) {
            ui.allGroups
        } else {
            ui.allGroups.filter { it.name.contains(query, ignoreCase = true) }
        }

        val (selected, unselected) = baseList.partition { it.id in selectedIds }
        selected + unselected
    }

    if (isSheetOpen) {
        BackHandler(onBack = {
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) {
                    isSheetOpen = false
                    query = ""
                }
            }
        })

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
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedGroupsInDialog.size}/3",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedButton(
                        onClick = {
                            ui.onSelectGroupsClick(selectedGroupsInDialog)
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                if (!sheetState.isVisible) {
                                    isSheetOpen = false
                                    query = ""
                                }
                            }
                        },
                        enabled = selectedGroupsInDialog.isNotEmpty(),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Сохранить")
                    }
                }

                TextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Поиск группы...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    colors = TextFieldDefaults.colors(),
                    singleLine = true
                )

                val itemHeightDp = 56.dp
                val maxListHeight = itemHeightDp * 10

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxListHeight)
                        .padding(horizontal = 8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(filteredGroups, key = { it.id }) { group ->
                        val isSelected = selectedIds.contains(group.id)
                        val canSelectMore = selectedGroupsInDialog.size < 3 || isSelected

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = canSelectMore) {
                                    if (isSelected) {
                                        selectedGroupsInDialog = selectedGroupsInDialog.toMutableList().apply {
                                            removeAll { it.id == group.id }
                                        }
                                    } else if (selectedGroupsInDialog.size < 3) {
                                        selectedGroupsInDialog = selectedGroupsInDialog.toMutableList().apply {
                                            add(group)
                                        }
                                    }
                                }
                                .padding(vertical = 4.dp)
                                .height(itemHeightDp)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surface,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = null,
                                enabled = canSelectMore
                            )
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (filteredGroups.isEmpty()) {
                        item {
                            Text(
                                text = "Ничего не найдено",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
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
        Text("Избранные группы", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        if (ui.selectedGroups.isEmpty()) {
            Text(
                text = "Не выбрано",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                isSheetOpen = true
                selectedGroupsInDialog = ui.selectedGroups.toMutableList()
                scope.launch { sheetState.show() }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Выбрать группы")
        }
    }
}
