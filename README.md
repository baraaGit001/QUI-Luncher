# Aether Launcher

A modular, open-source-ready Android launcher built with Kotlin, Jetpack Compose (Material 3), Hilt, Room, Proto DataStore, and WorkManager.

## Modules
- `:app` — Host `MainActivity`, `AetherApplication`, `NotificationBadgeService`, `BackupWorker`, ProGuard rules
- `:core` — Domain models, `FuzzyMatcher`, `CalculatorEngine`, `UnitConverter`, `AetherTheme`, icon shapes, adaptive grid helper
- `:data` — Room database, Proto DataStore settings, `AppsRepository`, `IconCache`, `IconPackLoader`, `LauncherWidgetHost`, `GestureActionExecutor`, `BiometricLockManager`, `BackupManager`, `AppSuggestionEngine`, `RuleEngine`, `FocusModeController`, `LayoutShareCodec`
- `:feature-home` — Infinite-scroll home grid, swipeable glass dock, page transitions, folders (Grid/Stack/Carousel), resizable widget stacks, multi-touch gesture overlay
- `:feature-drawer` — Vertical, horizontal, and categorized app drawer with fuzzy search and alphabet fast-scroller
- `:feature-settings` — Searchable settings with live preview editor and 3-step onboarding wizard
- `:plugins` — Third-party plugin SDK (`ThemePlugin`, `GesturePlugin`, `WidgetPlugin`, `PluginRegistry`)

## Build
Open the project in Android Studio Ladybug+ (JDK 17, Android SDK 35) and sync Gradle. Set **Aether Launcher** as your default Home app to test launcher integration and grant Notification Access only if you want unread badge dots/counts.