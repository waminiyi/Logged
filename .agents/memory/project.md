# Project memory

Living facts about the Logged journaling app. Keep ≤ 150 lines; replace outdated facts rather than appending history.
Unresolved choices are marked "not decided"; do not infer them from examples or tooling.

## Identity
- App: Logged — native Android journaling app built with Kotlin and Jetpack Compose. V1 requirements: `docs/functionnal_specs.md`.
- V1: local-only data, French and English UI, no monetization; the app is not yet implemented beyond template code in `:app`.
- Screens: auto-saving Today, History, Search, Export/Backup, Settings, skippable Onboarding.
- Packages: `com.sotopatrick.logged` (`:app`), `com.sotopatrick.logged.ds` (`:design-system`), `com.sotopatrick.logged.detekt` (`:detekt-rules`).
- Min/compile/target SDK: 24 / 37 / 37 · Kotlin 2.2.10 · AGP 9.5.3 · Gradle 9.6.0 · JDK 17+.

## App technology
- UI: Jetpack Compose with `:design-system`; Material 3 is wrapped by `Ds*` components.
- Dependency injection, navigation, and local persistence technology: not decided.
- Async: Coroutines/Flow. Network access is not part of V1.
- Tests: JUnit4 in Android modules; JUnit5 in pure JVM modules; use fakes over mocks.
- Static analysis: detekt, ktlint, Compose rules, and Android Lint via `build-logic`.

## Product rules
- One entry per date; past dates can be created and edited. All entry fields are optional.
- Mood has five choices. Sleep stores quality, bedtime, and wake time; duration is calculated across midnight.
- Hydration is stored in ml, has no daily goal, cannot go below zero, and changes by 50, 100, or 250 ml (default 100).
- Health and journal sections are collapsible. Bullets in "What's on my mind", "Today", and "Tomorrow" can be added, edited, and deleted.
- Tomorrow carry-over copies bullets from the latest earlier entry only when Today is empty; it leaves the source unchanged, can be used again if Today is emptied, and is hidden when there is nothing to copy.
- Any entry or bullet change updates `updatedAt`.
- History has list/calendar views, mood indicators, and entry deletion. Search is full-text over bullets and opens the matching entry.
- Markdown export supports all dates, current month, last 30 days, or a custom range; users choose fields, and one file is shared through Android.
- JSON backup is complete and versioned. Import adds missing dates, replaces an existing date only when the imported `updatedAt` is newer, skips older/equal entries, and leaves data unchanged for invalid files. Deleted entries present in the backup are restored with an on-screen indication.
- Optional app lock uses biometrics or device credentials. The optional daily evening reminder has a configurable time. A Play Store privacy policy is required.
- Out of V1: custom sections, statistics, tags, voice input, cloud backup, and widgets.

## Module map
| Module | App role | Status |
|---|---|---|
| `:app` | Android application entry point | Exists; template only |
| `:design-system` | App theme, tokens, and shared UI components | Exists |
| `:core:model` / `:core:data` | Shared models and data access | Planned |
| `:feature:<name>` | A user-facing app feature and its screens/ViewModel | Planned |
| `:detekt-rules` | Static-analysis rules for app UI conventions | Exists |
| `build-logic` | Gradle build conventions | Exists |

## App conventions
- Organize feature code by feature, not by technical layer.
- Name ViewModels `<Screen>ViewModel`, state `<Screen>UiState`, and events `<Screen>Event`.
- Keep app-facing documentation and code in English; user-facing UI supports French and English.
- Keep persistence local in V1; any proposal to add remote data or out-of-scope features requires updating the product spec first.

## Glossary
| Term | Definition |
|---|---|
| Entry | A journal record keyed by date; at most one entry exists for each date. |
| Bullet | An ordered text item attached to an entry and one of its journal sections. |
