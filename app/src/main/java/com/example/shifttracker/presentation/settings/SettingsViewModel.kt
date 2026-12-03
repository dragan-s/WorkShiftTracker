package com.example.shifttracker.presentation.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shifttracker.domain.model.ThemeMode
import com.example.shifttracker.domain.time.DateProvider
import com.example.shifttracker.domain.usecase.ObserveTrackingSettingsUseCase
import com.example.shifttracker.domain.usecase.UpdateThemeModeUseCase
import com.example.shifttracker.domain.usecase.UpdateTrackingStartDateUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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
    private val savedStateHandle: SavedStateHandle,
    observeSettings: ObserveTrackingSettingsUseCase,
    private val updateStartDate: UpdateTrackingStartDateUseCase,
    private val updateTheme: UpdateThemeModeUseCase,
    private val dateProvider: DateProvider
) : ViewModel() {

    private companion object {
        const val KEY_SHOW_PICKER = "key_show_picker"
        const val KEY_PENDING_DATE = "key_pending_date"
    }

    private val showPickerFlow = savedStateHandle.getStateFlow(KEY_SHOW_PICKER, false)
    private val pendingEpochDayFlow = savedStateHandle.getStateFlow<Long?>(KEY_PENDING_DATE, null)

    val uiState: StateFlow<SettingsUiState> =
        combine(observeSettings(), showPickerFlow, pendingEpochDayFlow) { s, showPicker, pendingEpochDay ->
            SettingsUiState(
                trackingStartDate = s.trackingStartDate,
                themeMode = s.themeMode,
                maxDate = dateProvider.today(),
                showDatePicker = showPicker,
                pendingStartDate = pendingEpochDay?.let { LocalDate.ofEpochDay(it) }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onThemeSelected(mode: ThemeMode) { viewModelScope.launch { updateTheme(mode) } }

    fun onChangeDateClick() {
        savedStateHandle[KEY_SHOW_PICKER] = true
    }

    fun onPickerDismiss() {
        savedStateHandle[KEY_SHOW_PICKER] = false
        savedStateHandle.remove<Long>(KEY_PENDING_DATE)
    }

    fun onDatePicked(date: LocalDate) {
        savedStateHandle[KEY_SHOW_PICKER] = false
        savedStateHandle[KEY_PENDING_DATE] = date.toEpochDay()
    }

    fun onConfirmDate() {
        val epochDay = savedStateHandle.get<Long?>(KEY_PENDING_DATE) ?: return
        val date = LocalDate.ofEpochDay(epochDay)
        savedStateHandle[KEY_SHOW_PICKER] = false
        savedStateHandle.remove<Long>(KEY_PENDING_DATE)
        viewModelScope.launch { updateStartDate(date) }
    }

    fun onCancelDate() {
        savedStateHandle[KEY_SHOW_PICKER] = false
        savedStateHandle.remove<Long>(KEY_PENDING_DATE)
    }
}
