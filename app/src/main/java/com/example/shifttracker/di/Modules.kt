package com.example.shifttracker.di

import androidx.room.Room
import com.example.shifttracker.data.datastore.settingsDataStore
import com.example.shifttracker.data.local.AppDatabase
import com.example.shifttracker.data.repository.SettingsRepositoryImpl
import com.example.shifttracker.data.repository.WorkEntryRepositoryImpl
import com.example.shifttracker.domain.holiday.HolidayProvider
import com.example.shifttracker.domain.holiday.SerbianHolidayProvider
import com.example.shifttracker.domain.repository.SettingsRepository
import com.example.shifttracker.domain.repository.WorkEntryRepository
import com.example.shifttracker.domain.time.DateProvider
import com.example.shifttracker.domain.time.SystemDateProvider
import com.example.shifttracker.domain.usecase.*
import com.example.shifttracker.presentation.calendar.CalendarViewModel
import com.example.shifttracker.presentation.main.MainViewModel
import com.example.shifttracker.presentation.settings.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule = module {
    single { Room.databaseBuilder(androidContext(), AppDatabase::class.java, "shift_tracker.db").addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3).build() }
    single { get<AppDatabase>().workEntryDao() }
    single { androidContext().settingsDataStore }
    singleOf(::WorkEntryRepositoryImpl) bind WorkEntryRepository::class
    singleOf(::SettingsRepositoryImpl) bind SettingsRepository::class
}

val domainModule = module {
    single<DateProvider> { SystemDateProvider() }
    single<HolidayProvider> { SerbianHolidayProvider() }
    factoryOf(::CalculateMonthlyStatistics)
    factoryOf(::ObserveMonthCalendarUseCase)
    factoryOf(::ValidateDateEditableUseCase)
    factoryOf(::SaveWorkEntryUseCase)
    factoryOf(::ObserveTrackingSettingsUseCase)
    factoryOf(::UpdateThemeModeUseCase)
    factoryOf(::MarkOnboardingSeenUseCase)
    factoryOf(::UpdateTrackingStartDateUseCase)
}

val presentationModule = module {
    viewModelOf(::CalendarViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::MainViewModel)
}

val appModules = listOf(dataModule, domainModule, presentationModule)
