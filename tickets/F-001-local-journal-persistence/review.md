---
verdict: changes-requested
---
# F-001 — Review: Local journal persistence

Scope: `9d31623..HEAD` plus tracked and untracked working-tree changes for F-001.1–F-001.4.

## Findings
| # | Severity | File:line | Finding | Rule (C-n / FR / DS) | Proposed fix |
|---|---|---|---|---|---|
| 1 | MAJOR | `core/data/src/main/kotlin/com/sotopatrick/logged/core/data/repositories/RoomJournalRepository.kt:36` | All entry and bullet writes assign the wall-clock instant directly (also lines 47 and 63). Multiple edits in the same clock tick, or a clock adjustment backwards, can leave `updatedAt` unchanged or older. Since backup import replaces only strictly newer entries, a later edit can be skipped during restore. | FR-004, C-3, C-4 | Generate a timestamp strictly later than the previous stored timestamp for every affected entry inside the transaction, including both entries when moving a bullet; test equal and backwards clocks. |
| 2 | MAJOR | `core/data/src/androidTest/java/com/sotopatrick/logged/core/data/repositories/RoomJournalRepositoryTest.kt:37` | Every test uses an in-memory database, so none demonstrates the central requirement that journal records survive closing and reopening storage. A successful in-memory round trip does not verify on-device persistence. | FR-001, US1, C-6 | Add a file-backed Room integration test that saves populated entries and bullets, closes and reopens the database, and checks the values and ordering; clean up only the test database. |

## Requirements coverage
| Requirement | Implemented | Tested |
|---|---|---|
| FR-001, US1 | Room-backed entries and bullets | In-memory only; persistence across reopen not tested |
| FR-002 | Date primary key and upsert | Save same date twice |
| FR-003 | Bullet upsert, delete and ordered read | Ordering, add, delete and move; same-id text edit not independently checked |
| FR-004 | Transactional timestamps on entry and bullet mutations | Normal forward clock and rollback tested; equal/backwards clock not covered |
| FR-008 | Typed read/write failures for handled storage exceptions | Closed database and transactional write failures |
| NFR-001 | Local Room storage | No network path in reviewed implementation |

## Harness
`./ag check verify`: PASS, `:app` and `:core:data` changed-module scope.
`./ag check device --module :core:data`: PASS, 9 tests on API 36 emulator.
