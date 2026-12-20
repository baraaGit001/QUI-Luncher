# QUI Launcher — Release Checklist

## Release Channels
- **CI Debug (`main`):** Every push to `main` builds and uploads `qui-launcher-ci-debug-<run>` artifact via GitHub Actions. No GitHub Release is published.
- **Nightly (`nightly-*`):** Tag-based prerelease for continuous testing.
- **Beta (`beta-*`):** Tag-based prerelease candidate for broader soak testing.
- **Stable (`v*`):** Production tag-based release (e.g., `v0.1.0`).

## Pre-Release Verification
1. **CI Build:** Confirm `.github/workflows/build-apk.yml` is green on `main` (JDK 17, Gradle 8.10.2, `:app:assembleDebug`).
2. **Unit Tests:** Verify all tests in `:core` and `:data` pass (`SearchEnginesTest`, `UniversalSearchEngineTest`, `FreeFormAndThemeTest`, `CommunityCatalogTest`, `RuleEngineTest`).
3. **Version Bump:** Update `versionCode` and `versionName` in `app/build.gradle.kts` before tagging a stable or beta release.
4. **ProGuard / R8 Check:** Verify release shrink/minify rules in `app/proguard-rules.pro` keep kotlinx serialization, Protobuf Lite, Room, Plugin APIs, and domain/theme models.
5. **Backup & Migration:** Test `BackupManager` export/import round-trip including AES-256-GCM encrypted backups and `schemaVersion` v2 guard.

## QA Matrix
- **Persistence:** Settings, hidden apps, custom labels, folders, and layouts survive process death and device reboot.
- **Lifecycle & Crash Recovery:** `CrashRecoveryHandler` records local stack traces safely and detects rapid crash loops; default launcher switch and work-profile/package updates reconcile cleanly.
- **Performance (60/90/120 Hz):** Smooth Home/Drawer paging and spring animations; `IconCache` keys icons by resolution and trims under `onTrimMemory`. Zero main-thread DB/disk IO.
- **Accessibility & RTL:** `android:supportsRtl="true"`, TalkBack labels on icons/badges/long-press actions (`AppIconView`), minimum `48dp` touch targets, readable text contrast in Drawer and Home.
- **Compatibility:** Phones, tablets, foldables (orientation/density/layout changes handled without losing state).
- **Stress Test:** Hundreds of installed apps, multiple Home pages, folders, and rapid search input.

## Tagging a Release
    git tag v0.1.0
    git push origin v0.1.0

GitHub Actions automatically builds the APK, generates release notes, and publishes the release.