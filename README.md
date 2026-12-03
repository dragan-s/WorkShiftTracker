# WorkShiftTracker (Evidencija smena)

An offline-first Android application designed to effortlessly track work shifts, monitor monthly work statistics, and observe public holidays according to Serbian legislation. Built with modern Android development best practices and Clean Architecture.

---

##  Features

- **Shift Management**: Easily record and update daily work statuses (First shift, Second shift, Third shift, Sick leave, Day off, Annual leave).
- **Monthly Statistics**: Automatic calculation of working days, non-working days, unrecorded days, and shift distributions.
- **Serbian Holiday Calendar**: Offline computation of Serbian state, religious, and commemorative holidays, including rule-based substitute day transfers (e.g., when a state holiday falls on Sunday).
- **Customizable Tracking Start Date**: Set your tracking start date and view historical statistics without losing data.
- **Theme Support**: System, Light, and Dark theme modes.
- **Full Localization**: Fully localized in English and Serbian (Latin script).
- **Robust State Restoration**: ViewModel state preservation across system process death via `SavedStateHandle`.
- **Enhanced Material 3 UI**: Color-coded shift selection dialogs and detailed statistics cards with status indicator dots.

---

##  Architecture & Clean Code

The app strictly adheres to **Clean Architecture** principles, dividing the codebase into three decoupled layers:

1. **Data Layer**: Room database for offline-first work entry persistence, DataStore Preferences for user settings, and repository implementations.
2. **Domain Layer**: Business logic, use cases, domain models, and pure offline holiday calculation (`SerbianHolidayProvider` & `OrthodoxEaster`).
3. **Presentation Layer**: Jetpack Compose UI, ViewModels managing UI state via `StateFlow`, and type-safe Navigation 3 routes.

---

##  Tech Stack

- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3, Compose BOM 2024.12.01)
- **Navigation**: Jetpack Navigation Compose (`@Serializable` routes)
- **Dependency Injection**: [Koin](https://insert-koin.io/) (4.0.0)
- **Local Persistence**: [Room](https://developer.android.com/training/data-storage/room) (2.6.1) with KSP
- **Preferences**: AndroidX DataStore Preferences
- **Concurrency**: Kotlin Coroutines & Flow
- **Time & Dates**: Java Time API (`java.time`)
- **Testing**: JUnit 4, Coroutines Test

---

##  Project Structure

```
app/src/main/java/com/example/shifttracker/
├── data/
│   ├── datastore/      # Settings DataStore preferences
│   ├── local/          # Room database, DAOs, entities, type converters
│   └── repository/     # Repository implementations
├── di/                 # Koin dependency injection modules
├── domain/
│   ├── holiday/        # Orthodox Easter & Serbian holiday computation
│   ├── model/          # Core domain models & enums
│   ├── repository/     # Repository interfaces
│   ├── time/           # Date providers
│   └── usecase/        # Business logic use cases
└── presentation/
    ├── calendar/       # Calendar screen, ViewModel, and UI state
    ├── components/     # Reusable UI components (DayCell, StatisticsCard, Dialogs)
    ├── main/           # Main ViewModel
    ├── navigation/     # App NavHost and type-safe routes
    ├── settings/       # Settings screen and ViewModel
    └── theme/          # Material 3 theme & color schemes
```

---

##  Testing

The project includes unit tests verifying core domain logic, holiday algorithms, holiday transfer rules, edit policies, and statistics calculations.

To run unit tests:
```bash
./gradlew testDebugUnitTest
```

---

##  Building and Running

1. Clone the repository.
2. Open the project in [Android Studio](https://developer.android.com/studio) (Koala or newer recommended).
3. Sync Gradle and run the `:app:assembleDebug` task or deploy directly to a connected device/emulator.

---

##  License

This project is open-source and available under the MIT License.
