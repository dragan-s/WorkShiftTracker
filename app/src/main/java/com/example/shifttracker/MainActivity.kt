package com.example.shifttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shifttracker.presentation.main.MainViewModel
import com.example.shifttracker.presentation.navigation.AppNavHost
import com.example.shifttracker.presentation.theme.ShiftTrackerTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = koinViewModel()
            val theme by vm.themeMode.collectAsStateWithLifecycle()
            val showOnboarding by vm.showOnboarding.collectAsStateWithLifecycle()
            ShiftTrackerTheme(theme) {
                AppNavHost(showOnboarding = showOnboarding, onDismissOnboarding = vm::markOnboardingSeen)
            }
        }
    }
}
