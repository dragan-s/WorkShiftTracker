package com.example.shifttracker.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shifttracker.R
import com.example.shifttracker.domain.model.ThemeMode
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun SettingsRoute(onBack: () -> Unit, vm: SettingsViewModel = koinViewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        state, onBack, vm::onThemeSelected, vm::onChangeDateClick,
        vm::onPickerDismiss, vm::onDatePicked, vm::onConfirmDate, vm::onCancelDate
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onChangeDateClick: () -> Unit,
    onPickerDismiss: () -> Unit,
    onDatePicked: (LocalDate) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val fmt = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.settings)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                }
            }
        )
    }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.tracking_start_date), style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(state.trackingStartDate?.format(fmt).orEmpty(), Modifier.weight(1f))
                OutlinedButton(onClick = onChangeDateClick) { Text(stringResource(R.string.change)) }
            }
            HorizontalDivider()
            Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleMedium)
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        Modifier.fillMaxWidth()
                            .selectable(state.themeMode == mode, onClick = { onThemeSelected(mode) }, role = Role.RadioButton)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = state.themeMode == mode, onClick = null)
                        Text(
                            stringResource(
                                when (mode) {
                                    ThemeMode.SYSTEM -> R.string.theme_system
                                    ThemeMode.LIGHT -> R.string.theme_light
                                    ThemeMode.DARK -> R.string.theme_dark
                                }
                            ),
                            Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }
        }
    }

    if (state.showDatePicker) {
        val today = state.maxDate
        val firstDayOfMonth = today.withDayOfMonth(1)
        val minMillis = firstDayOfMonth.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val maxMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val startCandidate = state.trackingStartDate ?: today
        val clampedStart = if (startCandidate < firstDayOfMonth) firstDayOfMonth else if (startCandidate > today) today else startCandidate
        val initial = clampedStart.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val picker = rememberDatePickerState(
            initialSelectedDateMillis = initial,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis in minMillis..maxMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = onPickerDismiss,
            confirmButton = {
                TextButton(
                    enabled = picker.selectedDateMillis != null,
                    onClick = {
                        picker.selectedDateMillis?.let {
                            onDatePicked(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                    }
                ) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = onPickerDismiss) { Text(stringResource(R.string.cancel)) } }
        ) { DatePicker(picker) }
    }

    state.pendingStartDate?.let { pending ->
        AlertDialog(
            onDismissRequest = onCancel,
            title = { Text(stringResource(R.string.confirm_title)) },
            text = { Text(stringResource(R.string.confirm_message, pending.format(fmt))) },
            confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.confirm)) } },
            dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) } }
        )
    }
}
