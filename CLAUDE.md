# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Clean build
./gradlew clean

# Run all unit tests
./gradlew test

# Run unit tests for a specific module
./gradlew :feature:home:test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Check for lint issues
./gradlew lint

# Build and check everything
./gradlew build
```

## Architecture Overview

This project follows **Feature-First Clean Architecture** with a multi-module structure:

```
app/                        # Main application module (DI, Navigation, MainActivity)
├── core/
│   ├── common/             # Shared utilities, Result type, base classes, dispatchers
│   ├── designsystem/       # Design System (Theme, Colors, Typography, Components)
│   ├── ui/                 # Shared UI components and utilities
│   ├── network/            # Retrofit setup, interceptors, API response models
│   ├── database/           # Room database, DAOs, entities
│   ├── domain/             # Shared UseCase base classes
│   └── data/               # Shared data module (empty, for future shared repos)
└── feature/
    ├── home/               # Home feature
    │   ├── data/           # datasource, repository impl, mapper, di
    │   ├── domain/         # models, repository interface, use cases
    │   └── presentation/   # screens, viewmodels, navigation
    └── auth/               # Authentication feature
        ├── data/           # datasource, repository impl, mapper, di
        ├── domain/         # models, repository interface, use cases
        └── presentation/   # login, register screens, navigation
```

### Feature Module Structure

Each feature follows Clean Architecture layers internally:

```
feature/example/
├── data/
│   ├── datasource/         # Remote and local data sources
│   ├── di/                 # Hilt module for binding repository
│   ├── mapper/             # Entity <-> Domain mappers
│   ├── model/              # DTOs, request/response models
│   └── repository/         # Repository implementation
├── domain/
│   ├── model/              # Domain models
│   ├── repository/         # Repository interface
│   └── usecase/            # Use cases
└── presentation/
    ├── screen/             # UI screens and ViewModels
    └── navigation/         # Navigation setup
```

## Key Technologies

- **UI**: Jetpack Compose with Material 3
- **DI**: Hilt
- **Network**: Retrofit + OkHttp + Moshi
- **Database**: Room
- **Navigation**: Compose Navigation
- **Async**: Kotlin Coroutines + Flow

## Convention Plugins

Custom Gradle convention plugins in `build-logic/convention/`:

- `myapp.android.application` - Android application configuration
- `myapp.android.application.compose` - Application with Compose
- `myapp.android.library` - Android library configuration
- `myapp.android.library.compose` - Library with Compose
- `myapp.android.feature` - Feature module (includes Compose, Hilt, common dependencies)
- `myapp.android.hilt` - Hilt DI setup
- `myapp.jvm.library` - Pure Kotlin/JVM library

## Design System

Located in `core/designsystem/`:

- **Theme**: `AppTheme` composable with light/dark support
- **Colors**: Design tokens in `theme/Color.kt`
- **Typography**: Material 3 type scale in `theme/Type.kt`
- **Spacing**: Custom spacing tokens via `AppTheme.spacing`
- **Components**: Reusable composables (Button, TextField, Card, Dialog, TopAppBar, etc.)
- **Icons**: Centralized icon definitions in `icon/AppIcons.kt`

## Result Type Pattern

Use `Result<T>` from `core/common/result/` for handling success/error states:

```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: AppException) : Result<Nothing>()
    data object Loading : Result<Nothing>()
}
```

## ViewModel Pattern

Extend `BaseViewModel<State, Event>` from `core/common/base/`:

```kotlin
@HiltViewModel
class MyViewModel @Inject constructor() : BaseViewModel<MyUiState, MyEvent>() {
    override fun initialState(): MyUiState = MyUiState()

    fun onAction(action: MyAction) { ... }
}
```

## Adding a New Feature

1. Create module: `feature/newfeature/`
2. Apply plugin: `id("myapp.android.feature")`
3. Create feature structure:
   ```
   feature/newfeature/
   ├── data/
   │   ├── datasource/NewFeatureRemoteDataSource.kt
   │   ├── di/NewFeatureDataModule.kt
   │   ├── mapper/NewFeatureMapper.kt
   │   └── repository/NewFeatureRepositoryImpl.kt
   ├── domain/
   │   ├── model/NewFeatureModels.kt
   │   ├── repository/NewFeatureRepository.kt
   │   └── usecase/GetNewFeatureUseCase.kt
   └── presentation/
       ├── screen/NewFeatureScreen.kt
       ├── screen/NewFeatureViewModel.kt
       └── navigation/NewFeatureNavigation.kt
   ```
4. Register navigation in `app/navigation/AppNavHost.kt`
5. Add module to `settings.gradle.kts`

## SDK Versions

- `minSdk`: 26
- `targetSdk`: 35
- `compileSdk`: 35
- `JVM Target`: 17
