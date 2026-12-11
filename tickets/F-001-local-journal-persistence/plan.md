---
status: draft   # draft | approved  (a human sets approved when tickets.require_plan_approval is on)
---
# F-001 — Plan: Local journal persistence

## Approach
Create `:core:model` for immutable Entry/Bullet values and repository result types; keep it pure Kotlin.
Create `:core:data` for the journal repository contract and Room adapter. Use Entry date as the unique key and store Bullets by id with entry date, section, and position.
Expose ordered Entry-with-Bullets reads and save/delete operations through `JournalRepository`; use transactions so Bullet mutations also update the parent Entry's `updatedAt`.
Use an injected clock for timestamps and typed storage failures at the repository boundary; do not log journal contents.
Enable Room schema export and core-library desugaring for date/time types on the app's minimum supported Android version.
F-001 does not add feature screens. F-002 will consume the repository and own navigation/error presentation; F-003 owns localized strings.

## Constitution compliance
| Article | OK / deviation | Note |
|---|---|---|
| C-1 Architecture | OK | Pure Kotlin models in `:core:model`; repository contract and Room adapter in `:core:data`; no feature-to-feature dependencies. |
| C-2 UI | OK | No UI changes in F-001. |
| C-3 Data & privacy | OK | Journal data stays local; no content logging or network path. |
| C-4 Product scope | OK | Implements only V1 Entry/Bullet persistence and date/timestamp rules. |
| C-5 Errors & clarity | OK | Repository returns explicit failures; shared public declarations receive KDoc. |
| C-6 Tests & quality | OK | Room integration tests cover persistence, ordering, timestamps, and errors; use project checks. |
| C-7 Dependencies & decisions | Conditional | Room/modules and navigation are recorded in ADRs; ADR-0001 must be accepted before implementation. |

## Module impact & files
| Module | File (new/modified) | Role |
|---|---|---|
| Root | `settings.gradle.kts` (modified) | Include `:core:model` and `:core:data`. |
| Root | `gradle/libs.versions.toml` (modified) | Catalog Room, KSP, and core-library desugaring versions/aliases. |
| `:app` | `app/build.gradle.kts` (modified) | Depend on core modules and enable core-library desugaring for min SDK 24. |
| `:core:model` | `core/model/build.gradle.kts` (new) | Pure Kotlin module; receives the root-applied quality convention plugin (detekt/ktlint). |
| `:core:model` | `core/model/src/main/kotlin/com/sotopatrick/logged/core/model/*.kt` (new) | Pure Kotlin journal values and result types. |
| `:core:data` | `core/data/build.gradle.kts` (new) | Android library; receives the root-applied quality convention plugin and configures Room + KSP and core-library desugaring. |
| `:core:data` | `core/data/src/main/kotlin/com/sotopatrick/logged/core/data/JournalRepository.kt` (new) | Storage API contract over shared journal models. |
| `:core:data` | `core/data/build.gradle.kts`; `core/data/src/main/kotlin/com/sotopatrick/logged/core/data/JournalEntities.kt` (new) | Room Entry and Bullet entities and indices. |
| `:core:data` | `core/data/src/main/kotlin/com/sotopatrick/logged/core/data/JournalDao.kt` (new) | Date lookup, ordered Bullet queries, and transactional writes. |
| `:core:data` | `core/data/src/main/kotlin/com/sotopatrick/logged/core/data/JournalDatabase.kt` (new) | Room database and type converters. |
| `:core:data` | `core/data/src/main/kotlin/com/sotopatrick/logged/core/data/RoomJournalRepository.kt` (new) | Map models, maintain timestamps, and return explicit storage failures. |
| `:core:data` | `core/data/src/androidTest/java/com/sotopatrick/logged/core/data/RoomJournalRepositoryTest.kt` (new) | In-memory Room integration tests. |
| ADR | `.agents/memory/decisions/ADR-0001-use-room-for-local-journal-persistence.md` (modified) | Record Room and core-module decision; accept before implementation. |

## Models & contracts
- `data class Entry(date: LocalDate, mood: Mood?, sleepQuality: Int?, bedtime: LocalTime?, wakeTime: LocalTime?, waterMl: Int, sport: Boolean?, updatedAt: Instant)`
- `data class Bullet(id: String, entryDate: LocalDate, section: JournalSection, position: Int, text: String)`
- `data class EntryWithBullets(entry: Entry, bullets: List<Bullet>)`
- `enum class JournalSection`; `enum class Mood` (five V1 values).
- `sealed interface JournalResult<out T>` with `Success<T>` and `Failure(JournalError)`; `JournalError` exposes typed read/write failures without journal content.
- `JournalRepository` in `:core:data` exposes entry and bullet storage operations using the `:core:model` types.

## Design system
- Components used (checked via `ds_search` / `ds_component`): None; F-001 is data-only.
- Missing components to create in `:design-system`: None for F-001. F-002 tracks the adaptive navigation component.

## Test strategy
- Unit: Pure model behavior only where invariants exist; no use cases or ViewModels are introduced.
- Device tests: `RoomJournalRepositoryTest` is an instrumented test and is not run by `./ag check verify`. Before F-001.4 is marked done, run it on a device or emulator with `./ag check device --module :core:data` and record the result in the sub-task log. This profile runs `:core:data:connectedDebugAndroidTest`.
- UI / screenshot: Not applicable. Android integration tests use an in-memory Room database to verify date uniqueness, nullable fields, ordered bullets, timestamp updates on Entry/Bullet mutations, and explicit read/write failures.

## Decisions
- Keep pure Kotlin value and result types in `:core:model`; keep the repository contract and Room implementation in Android `:core:data` as recorded in ADR-0003.
- Use `LocalDate`, `LocalTime`, and `Instant`; core-library desugaring preserves support for min SDK 24.
- No DI library or UI is introduced; the app composition root can provide the repository in F-002.
- Project-wide Room/module choice: ADR-0001 records Room and the core modules; ADR-0003 records repository-contract placement.
- Quality convention: the root build applies `QualityConventionPlugin` to every subproject, including the new core modules; `build-logic` is unchanged.
- KSP: Room's compiler runs through KSP; ADR-0001 lists Room and KSP as the new dependencies, and F-001.1 verifies they build with AGP 9.5.3 before any data code is written.
- Desugaring: `:core:data` (Room converters, tests) and `:app` both enable core-library desugaring; `:core:model` stays a JVM module.
- Write semantics: saving a Bullet whose Entry does not exist returns a typed `JournalError` (no implicit Entry creation); deleting an unknown Bullet id is a failure; after a delete the remaining Bullets keep their stored positions (no renumbering) and reads order by `position`.

## Risks
- ADR-0001 is still proposed; implementation must wait for acceptance.
- Room writes must update Entry timestamps atomically with Bullet changes, including failures and deletes.
- `:core:model` date/time types require desugaring to remain safe on API 24–25.

## Traceability
| Requirement | Covered by |
|---|---|
| FR-001 | `Entry`, Room Entry entity, repository read/write |
| FR-002 | Unique date key and repository upsert; integration test |
| FR-003 | `Bullet`, ordered DAO query and CRUD; integration test |
| FR-004 | Transactional timestamp update on Entry and Bullet mutations; integration test |
| FR-008 | Typed `JournalResult` failures; integration test |
| NFR-001 | Local Room storage only; no network dependency or journal logging |
