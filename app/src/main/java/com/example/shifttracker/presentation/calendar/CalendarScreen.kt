package com.example.shifttracker.presentation.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shifttracker.R
import com.example.shifttracker.presentation.components.DayCell
import com.example.shifttracker.presentation.components.StatisticsCard
import com.example.shifttracker.presentation.components.StatusDialog
import com.example.shifttracker.presentation.components.nameRes
import org.koin.androidx.compose.koinViewModel
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarRoute(onOpenSettings: () -> Unit, vm: CalendarViewModel = koinViewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) vm.onScreenResumed() }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    CalendarScreen(
        state = state,
        onPrevious = vm::onPreviousMonth,
        onNext = vm::onNextMonth,
        onDayClick = vm::onDayClick,
        onStatusSelected = vm::onStatusSelected,
        onDialogDismiss = vm::onDialogDismiss,
        onOpenSettings = onOpenSettings
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    state: CalendarUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onDayClick: (java.time.LocalDate) -> Unit,
    onStatusSelected: (com.example.shifttracker.domain.model.WorkStatus) -> Unit,
    onDialogDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val defaultLocale = Locale.getDefault()
    val calendarLocale = if (defaultLocale.language == "sr") {
        if (defaultLocale.toLanguageTag().contains("Latn", ignoreCase = true) || defaultLocale.toString().contains("Latn", ignoreCase = true)) {
            Locale.forLanguageTag("sr-Latn")
        } else {
            Locale.forLanguageTag("sr-Cyrl")
        }
    } else {
        defaultLocale
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.padding(padding).padding(horizontal = 8.dp)
        ) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(7) }) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onPrevious) {
                        Text("‹", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    }
                    Text(
                        state.month.format(DateTimeFormatter.ofPattern("LLLL yyyy", calendarLocale)),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    TextButton(onClick = onNext) {
                        Text("›", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    }
                }
            }
            items(DayOfWeek.entries) {
                Text(
                    it.getDisplayName(TextStyle.SHORT, calendarLocale),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            items(state.leadingBlanks) { Spacer(Modifier.fillMaxWidth()) }
            items(state.days, key = { it.date.toEpochDay() }) { day ->
                DayCell(day, onClick = { onDayClick(day.date) })
            }
            val holidays = state.days.filter { it.holiday != null }
            if (holidays.isNotEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(7) }) {
                    Column(Modifier.padding(top = 12.dp)) {
                        holidays.forEach { d ->
                            Text(
                                "${d.date.dayOfMonth}. ${stringResource(d.holiday!!.id.nameRes())}" +
                                    if (d.holiday.isNonWorking) "" else " (${stringResource(R.string.working_day)})",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            state.statistics?.let { stats ->
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(7) }) {
                    StatisticsCard(stats, Modifier.padding(vertical = 16.dp))
                }
            }
        }
        state.dialog?.let { StatusDialog(it, onStatusSelected, onDialogDismiss) }
    }
}
