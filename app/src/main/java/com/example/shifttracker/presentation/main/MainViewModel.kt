package com.example.shifttracker.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shifttracker.domain.model.ThemeMode
import com.example.shifttracker.domain.model.TrackingSettings
import com.example.shifttracker.domain.usecase.MarkOnboardingSeenUseCase
import com.example.shifttracker.domain.usecase.ObserveTrackingSettingsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainViewModel(
    observeSettings: ObserveTrackingSettingsUseCase,
    private val markOnboardingSeenUseCase: MarkOnboardingSeenUseCase
) : ViewModel() {
    private val settingsFlow = observeSettings()
        .stateIn(viewModelScope, SharingStarted.Eagerly, TrackingSettings(LocalDate.now(), ThemeMode.SYSTEM, true))

    val themeMode: StateFlow<ThemeMode> = settingsFlow
        .map { it.themeMode }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    val showOnboarding: StateFlow<Boolean> = settingsFlow
        .map { !it.hasSeenOnboarding }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun markOnboardingSeen() {
        viewModelScope.launch {
            markOnboardingSeenUseCase()
        }
    }
}
