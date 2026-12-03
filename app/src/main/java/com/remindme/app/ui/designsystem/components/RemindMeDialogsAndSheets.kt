package com.remindme.app.ui.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.remindme.app.R
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

data class PickerOption(
    val key: String,
    val label: String,
    val supportingText: String? = null
)

@Composable
fun RemindMeConfirmDialog(
    title: String,
    message: String,
    confirmText: String = stringResource(R.string.action_confirm),
    cancelText: String = stringResource(R.string.action_cancel),
    isDestructive: Boolean = false,
    @DrawableRes iconRes: Int? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = ShapeTokens.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = iconRes?.let {
            {
                RemindMeIcon(
                    iconRes = it,
                    contentDescription = null,
                    tint = if (isDestructive) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary,
                    size = SizeTokens.iconLg
                )
            }
        },
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            RemindMeTextButton(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.textButtonColors()
                }
            ) {
                Text(text = confirmText)
            }
        },
        dismissButton = {
            RemindMeTextButton(onClick = onDismiss) {
                Text(text = cancelText)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindMeModalSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = ShapeTokens.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        contentWindowInsets = { WindowInsets(0) },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = SpacingTokens.xxl)
                .padding(bottom = SpacingTokens.xxl)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                RemindMeIconButton(
                    onClick = onDismiss,
                    iconRes = AppIcons.Close,
                    contentDescription = stringResource(R.string.action_close)
                )
            }
            Spacer(modifier = Modifier.height(SpacingTokens.md))
            content()
        }
    }
}

@Composable
fun <T> PickerBottomSheet(
    title: String,
    items: List<T>,
    selectedItem: T?,
    itemLabel: (T) -> String,
    itemKey: (T) -> Any = { it.hashCode() },
    searchable: Boolean = false,
    searchPlaceholder: String = stringResource(R.string.nav_search),
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredItems = remember(items, query) {
        if (!searchable || query.isBlank()) items
        else items.filter { itemLabel(it).contains(query, ignoreCase = true) }
    }

    RemindMeModalSheet(
        title = title,
        onDismiss = onDismiss
    ) {
        if (searchable) {
            RemindMeTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = searchPlaceholder,
                leadingIcon = {
                    RemindMeIcon(
                        iconRes = AppIcons.Search,
                        contentDescription = null,
                        size = SizeTokens.iconSm
                    )
                },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        RemindMeIconButton(
                            onClick = { query = "" },
                            iconRes = AppIcons.Close,
                            contentDescription = stringResource(R.string.action_close)
                        )
                    }
                } else null
            )
            Spacer(modifier = Modifier.height(SpacingTokens.md))
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = SizeTokens.sheetMaxListHeight),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
            contentPadding = PaddingValues(bottom = SpacingTokens.sm)
        ) {
            items(items = filteredItems, key = itemKey) { item ->
                val isSelected = item == selectedItem
                Surface(
                    onClick = {
                        onSelect(item)
                        onDismiss()
                    },
                    shape = ShapeTokens.medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = SizeTokens.minTouchTarget)
                        .semantics {
                            selected = isSelected
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SpacingTokens.lg, vertical = SpacingTokens.md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = itemLabel(item),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(SpacingTokens.md))
                            RemindMeIcon(
                                iconRes = AppIcons.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                size = SizeTokens.iconSm
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindMeDateTimePickerDialog(
    initialDate: LocalDateTime?,
    onDismissRequest: () -> Unit,
    onDateTimeSelected: (LocalDateTime) -> Unit,
    dateOnly: Boolean = false
) {
    var showTimePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate?.toLocalDate()?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
            ?: System.currentTimeMillis()
    )
    val timePickerState = rememberTimePickerState(
        initialHour = initialDate?.hour ?: 9,
        initialMinute = initialDate?.minute ?: 0
    )

    if (!showTimePicker) {
        DatePickerDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = {
                RemindMeTextButton(onClick = {
                    val selectedMillis = datePickerState.selectedDateMillis ?: return@RemindMeTextButton
                    if (dateOnly) {
                        val date = Instant.ofEpochMilli(selectedMillis).atZone(ZoneOffset.UTC).toLocalDate()
                        onDateTimeSelected(date.atTime(12, 0))
                    } else {
                        showTimePicker = true
                    }
                }) {
                    Text(
                        text = if (dateOnly) stringResource(R.string.action_confirm)
                        else stringResource(R.string.action_next)
                    )
                }
            },
            dismissButton = {
                RemindMeTextButton(onClick = onDismissRequest) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            shape = ShapeTokens.extraLarge,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text(text = stringResource(R.string.picker_select_time)) },
            text = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                RemindMeTextButton(onClick = {
                    val selectedMillis = datePickerState.selectedDateMillis ?: return@RemindMeTextButton
                    val date = Instant.ofEpochMilli(selectedMillis).atZone(ZoneOffset.UTC).toLocalDate()
                    onDateTimeSelected(date.atTime(timePickerState.hour, timePickerState.minute))
                }) {
                    Text(text = stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                RemindMeTextButton(onClick = { showTimePicker = false }) {
                    Text(text = stringResource(R.string.action_back))
                }
            }
        )
    }
}
