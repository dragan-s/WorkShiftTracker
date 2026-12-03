package com.example.shifttracker

import android.app.Application
import com.example.shifttracker.di.appModules
import com.example.shifttracker.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ShiftTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ShiftTrackerApp)
            modules(appModules)
        }
        // Persist the default tracking start date (today) on first launch.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            get<SettingsRepository>().ensureInitialized()
        }
    }
}
