package com.example.shifttracker.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.shifttracker.presentation.calendar.CalendarRoute
import com.example.shifttracker.presentation.settings.SettingsRoute
import kotlinx.serialization.Serializable

@Serializable data object CalendarDestination
@Serializable data object SettingsDestination

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = CalendarDestination) {
        composable<CalendarDestination> {
            CalendarRoute(onOpenSettings = { nav.navigate(SettingsDestination) })
        }
        composable<SettingsDestination> {
            SettingsRoute(onBack = { nav.popBackStack() })
        }
    }
}
