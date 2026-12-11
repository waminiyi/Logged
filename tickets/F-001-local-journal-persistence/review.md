---
verdict: changes-requested
---
# F-001 — Review: Local journal persistence

Scope: `9d31623..183d17d`, F-001.1–F-001.6.

## Findings
| # | Severity | File:line | Finding | Rule (C-n / FR / DS) | Proposed fix |
|---|---|---|---|---|---|
| 1 | BLOCKER | `app/src/main/AndroidManifest.xml:6` | Android Auto Backup is enabled and both backup rule files leave the database domain unrestricted. Once a file-backed journal is created in the app's normal database directory, Android can upload its contents to Google Drive when device backup is enabled. The manifest is pre-existing, but it conflicts with the newly introduced journal persistence and the local-only requirement. | C-3, C-4, NFR-001 | Disable cloud backup or explicitly exclude journal storage on supported Android versions; add a regression check for the effective backup configuration. |
| 2 | MAJOR | `core/data/src/androidTest/java/com/sotopatrick/logged/core/data/repositories/RoomJournalRepositoryTest.kt:174` | The same-id bullet edit is followed only by a timestamp assertion. No test reads back the changed text or verifies that editing preserves a single bullet, so FR-003's edit behavior is not covered. | FR-003, C-6 | Read the entry after editing and assert the updated text, identity, order, and absence of duplicates. |

## Requirements coverage
| Requirement | Implemented | Tested |
|---|---|---|
| FR-001, US1 | Room-backed entries and bullets | Populated file-backed database reopened |
| FR-002 | Date primary key and upsert | Save same date twice |
| FR-003 | Bullet upsert, delete and ordered read | Add, order, delete and move tested; edited text not asserted |
| FR-004 | Transactional monotonic timestamps | Equal, backwards and forward clocks; move and rollback |
| FR-008 | Typed read/write failures for handled storage exceptions | Closed database and transactional write failures |
| NFR-001 | Local Room storage | Android Auto Backup remains enabled |

## Harness
`./ag check verify`: PASS, `:app` and `:core:data` changed-module scope.
`./ag check device --module :core:data`: PASS, 13 tests on API 36 emulator.
