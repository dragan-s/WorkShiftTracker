# WorkShiftTracker - Project Analysis Report

This document provides a comprehensive architectural and technical analysis of the **WorkShiftTracker** Android application.

## 1. Project Overview

**WorkShiftTracker** is a modern, offline-first Android application designed for tracking work shifts, managing monthly work statistics, observing public holidays according to Serbian legislation, and configuring tracking preferences (such as start date and theme).

- **Package Name**: `com.example.shifttracker`
- **Compile SDK**: 35
- **Min SDK**: 26 (Android 8.0 Oreo)
- **Target SDK**: 35

---

## 2. Architecture & Design Patterns

The project strictly follows **Clean Architecture** principles, separating concerns into three primary layers:

```
┌────────────────────────────────────────────────────────┐
│                      Presentation                      │
│        (Jetpack Compose, ViewModels, UI State)         │
└──────────────────────────┬─────────────────────────────┘
                           │ depends on
┌──────────────────────────▼─────────────────────────────┐
│                       Domain                           │
│     (Use Cases, Business Models, Holiday Providers)    │
└──────────────────────────┬─────────────────────────────┘
                           │ depends on
┌──────────────────────────▼─────────────────────────────┘
│                        Data                            │
│    (Room Database, DataStore Preferences, Repositories)│
└────────────────────────────────────────────────────────┘
```

- **Unidirectional Data Flow (UDF)**: ViewModels expose immutable `StateFlow<UiState>` collected reactively using `collectAsStateWithLifecycle()` in Compose.
- **Dependency Injection**: Powered by **Koin** (`koin-android`, `koin-androidx-compose`) with module-based configuration (`dataModule`, `domainModule`, `presentationModule`).

---

## 3. Tech Stack & Dependencies

| Category | Library / Technology |
| :--- | :--- |
| **UI Toolkit** | Jetpack Compose (BOM 2024.12.01), Material 3 |
| **Navigation** | Jetpack Navigation Compose with type-safe `@Serializable` routes |
| **Async / Concurrency** | Kotlin Coroutines, `StateFlow`, `SharedFlow` |
| **Local Database** | Room 2.6.1 with KSP symbol processor |
| **Preferences** | AndroidX DataStore Preferences |
| **DI Framework** | Koin 4.0.0 |
| **Date & Time** | Java Time API (`java.time.LocalDate`, `YearMonth`, `DateTimeFormatter`) |
| **Testing** | JUnit 4, KotlinX Coroutines Test |

---

## 4. Component Breakdown

### A. Data Layer (`com.example.shifttracker.data`)
- **Local Persistence (`Room`)**: `AppDatabase`, `WorkEntryEntity`, `WorkEntryDao`, and Type Converters for `LocalDate` and `WorkStatus`.
- **Preferences (`DataStore`)**: `SettingsDataStore` managing user settings such as tracking start date and theme mode (System, Light, Dark).
- **Repositories**: `WorkEntryRepositoryImpl` and `SettingsRepositoryImpl` bridging data sources to domain repository interfaces.

### B. Domain Layer (`com.example.shifttracker.domain`)
- **Models**: `WorkEntry`, `WorkStatus` (First, Second, Third shift, Sick leave, Day off, Annual leave), `Holiday`, `MonthlyStatistics`, `EditCheck`.
- **Holiday Engine**: `SerbianHolidayProvider` and `OrthodoxEaster` algorithm providing pure, offline computation of Serbian state, religious, and commemorative holidays, including rule-based substitute day transfers (e.g., when a holiday falls on Sunday).
- **Use Cases**: Encapsulate discrete business operations (`CalculateMonthlyStatistics`, `ObserveMonthCalendarUseCase`, `ValidateDateEditableUseCase`, `SaveWorkEntryUseCase`, `ObserveTrackingSettingsUseCase`, `UpdateThemeModeUseCase`, `UpdateTrackingStartDateUseCase`).

### C. Presentation Layer (`com.example.shifttracker.presentation`)
- **Navigation**: Type-safe navigation routes (`CalendarDestination`, `SettingsDestination`) in `AppNavHost.kt`.
- **Screens**:
  - `CalendarScreen`: Monthly calendar grid with shift cells, holiday badges, month navigation, and statistics summary card.
  - `SettingsScreen`: Tracking start date configuration and theme selection.
  - `StatusDialog`: Interactive dialog for assigning work status to specific dates.
- **Localization**: Fully localized for Serbian (Latin and Cyrillic/unscripted via `values-b+sr` and `values-b+sr+Latn`) and English (`values`).

---

## 5. Testing & Quality Assurance

- **Unit Tests (`HolidayAndEditTests.kt`)**:
  - Validates Orthodox Easter calculations across multiple years (2023–2026).
  - Tests holiday substitute transfer rules (e.g., New Year on Sunday shifting to January 3rd).
  - Verifies commemorative working day rules.
  - Validates date edit policies (preventing edits before tracking start date or in future months).
  - Tests monthly statistics calculations excluding untracked days and honoring tracking bounds.
- **Build Verification**: Gradle build (`app:assembleDebug`) and unit test suite (`app:testDebugUnitTest`) pass successfully with 0 errors.

---

## 6. Recent Improvements & Fixes
- **Robust Localization**: Added `values-b+sr` resource folder alongside `values-b+sr+Latn`, resolving issues where device locales set to generic Serbian (`sr` / `sr_RS`) fell back to English.
- **Consistent Date Formatting**: Updated calendar month and day formatter to respect Serbian Latin locale (`sr-Latn`), ensuring month names (`januar`, `februar`) and day names align with the Serbian UI strings.
