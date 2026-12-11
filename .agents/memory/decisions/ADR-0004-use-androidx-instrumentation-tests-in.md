# ADR-0004: Use AndroidX instrumentation tests in core data

- Status: proposed   <!-- proposed | accepted | superseded by ADR-XXXX -->
- Date: 2026-12-11
- Related: F-001

## Context
The local journal repository depends on Android Room and must be tested against a real SQLite database.
The app already uses AndroidX JUnit and AndroidJUnitRunner for instrumented tests.
The data module needs its own test runner and dependencies to run its device tests independently.

## Decision
Use the existing AndroidX JUnit and Espresso dependencies and AndroidJUnitRunner in the `:core:data` androidTest source set.

## Alternatives considered
- JVM-only fakes — rejected because they cannot verify Room's SQLite transactions and foreign keys.
- Add another test framework — rejected because the existing AndroidX tooling supports these tests.

## Consequences
- Device or emulator tests can verify actual Room behavior.
- `:core:data` instrumented tests need a connected device and are not part of `./ag check verify`.
