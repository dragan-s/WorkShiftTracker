package com.example.shifttracker.presentation.navigation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.shifttracker.R
import com.example.shifttracker.presentation.calendar.CalendarRoute
import com.example.shifttracker.presentation.settings.SettingsRoute
import kotlinx.serialization.Serializable

@Serializable data object CalendarDestination
@Serializable data object SettingsDestination

@Composable
fun AppNavHost(showOnboarding: Boolean = false, onDismissOnboarding: () -> Unit = {}) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = CalendarDestination) {
        composable<CalendarDestination> {
            CalendarRoute(onOpenSettings = { nav.navigate(SettingsDestination) })
        }
        composable<SettingsDestination> {
            SettingsRoute(onBack = { nav.popBackStack() })
        }
    }
    if (showOnboarding) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.onboarding_title)) },
            text = { Text(stringResource(R.string.onboarding_desc)) },
            confirmButton = {
                TextButton(onClick = onDismissOnboarding) {
                    Text(stringResource(R.string.onboarding_button))
                }
            }
        )
    }
}
