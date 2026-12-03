package com.example.shifttracker.presentation.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shifttracker.domain.model.ThemeMode
import com.example.shifttracker.domain.time.DateProvider
import com.example.shifttracker.domain.usecase.ObserveTrackingSettingsUseCase
import com.example.shifttracker.domain.usecase.UpdateThemeModeUseCase
import com.example.shifttracker.domain.usecase.UpdateTrackingStartDateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

@Immutable
data class SettingsUiState(
    val trackingStartDate: LocalDate? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val maxDate: LocalDate = LocalDate.now(),
    val showDatePicker: Boolean = false,
    val pendingStartDate: LocalDate? = null     // non-null -> confirmation dialog
)

class SettingsViewModel(
    observeSettings: ObserveTrackingSettingsUseCase,
    private val updateStartDate: UpdateTrackingStartDateUseCase,
    private val updateTheme: UpdateThemeModeUseCase,
    private val dateProvider: DateProvider
) : ViewModel() {

    private data class Local(val showPicker: Boolean = false, val pending: LocalDate? = null)
    private val local = MutableStateFlow(Local())

    val uiState: StateFlow<SettingsUiState> =
        combine(observeSettings(), local) { s, l ->
            SettingsUiState(
                trackingStartDate = s.trackingStartDate,
                themeMode = s.themeMode,
                maxDate = dateProvider.today(),
                showDatePicker = l.showPicker,
                pendingStartDate = l.pending
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onThemeSelected(mode: ThemeMode) { viewModelScope.launch { updateTheme(mode) } }
    fun onChangeDateClick() = local.update { it.copy(showPicker = true) }
    fun onPickerDismiss() = local.update { it.copy(showPicker = false) }
    fun onDatePicked(date: LocalDate) = local.update { Local(showPicker = false, pending = date) }
    fun onConfirmDate() {
        val date = local.value.pending ?: return
        local.value = Local()
        viewModelScope.launch { updateStartDate(date) }
    }
    fun onCancelDate() { local.value = Local() }
}
