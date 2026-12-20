# QUI Launcher — Architecture & Engineering Plan

Package: `dev.aether.launcher` | License: MIT

## Feature Dependency Graph

```text
LauncherSettings
       |
       v
DataStore + Repository
       |
       v
Launcher State
       |
       +------ AetherTheme
       +------ HomeScreen
       +------ AppDrawer
       +------ Search
       +------ Settings
       +------ Widgets
       +------ Profiles
```

No feature may invent its own parallel configuration store.

## Data Layer Separation

- **Persistent:** `LauncherSettings`, pages & positions, folders, icon overrides, theme config, user profiles (stable IDs, schema versioning, migrations, atomic restore).
- **Runtime:** current page, open popup, search query, drag state, active animation.
- **External:** community themes, remote assets, theme metadata (cached locally, manifest-validated, zero arbitrary code execution).

## Architectural Mandates

1. **Multi-device & adaptive:** phones, tablets, foldables, portrait/landscape, fold/unfold transitions, external displays, one-handed reachability, responsive grid sizing.
2. **Advanced Home / Free-Form engine:** drag-and-drop X/Y, snap-to-grid + alignment guides, Z-order, multi-select/group move, undo/redo, copy/paste, per-item lock, per-page wallpaper/layout; separate visual layout from underlying item data.
3. **Theme packages, catalog & Studio:** portable versioned format, offline cache, manifest/asset validation, zero code execution, online search/categories/previews/creators/subscriptions/updates/reporting/moderation.
4. **App lifecycle reconciliation:** multi-activity, duplicate, iconless, disabled, and work-profile apps; live package updates; orphaned folder cleanup; process-death recreation; unexpected default-launcher changes.
5. **Security & privacy:** BiometricPrompt, encrypted backups, hidden-app visibility rules, zero unnecessary data collection. Launcher-level app lock cannot prevent another launcher or system UI from opening an app.
6. **QA matrix:** persistence, UI, lifecycle, performance (60/90/120 Hz, LRU icon cache, zero main-thread DB/disk IO), compatibility, migration, stress (hundreds of apps/many pages), accessibility (TalkBack, RTL, touch targets).
7. **Release governance:** separate CI debug artifacts (every push to `main`) from **Stable / Beta / Nightly** releases (tag-based), signed reproducible builds, changelogs, feature flags, dependency audits.
8. **Long-term identity:** Contextual Home, Desktop Mode, Productivity Workspace, Quick Control Center.

## Phases

- **Phase 0 — Repository Audit** (Done)
- **Phase 1 — Foundation** (Done — green build)
- **Phase 2 — Core Launcher** (Done): Home, pages, dock, real icons, folders, App Drawer, full Settings controls.
- **Phase 3 — Interaction** (Done): anchored long-press menus, gestures + conflict detection, Edit Mode, shortcuts, widgets & stacks.
- **Phase 4 — Customization** (Done): presets, themes, typography, icon packs, adaptive shapes, free-form editor, animations.
- **Phase 5 — Intelligence** (Done): universal search, fuzzy matching, calculator, unit converter, categorization.
- **Phase 6 — Ecosystem** (Done): community themes, Theme Studio, profiles, automation, encrypted backup & atomic restore.
- **Phase 7 — Optimization & Release** (Done): crash recovery, `IconCache` resolution-keyed caching & `onTrimMemory`, TalkBack & 48dp touch targets, ProGuard rules, `RELEASE_CHECKLIST.md`, tag-based release channels.

## Definition of Done

Every feature must use the existing architecture, persist properly when applicable, update UI immediately, survive restarts, handle errors/edge cases, include appropriate tests, pass GitHub Actions cleanly, and cause zero regressions.
