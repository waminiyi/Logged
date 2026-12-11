# ADR-0003: Place journal repository contract in core data

- Status: accepted   <!-- proposed | accepted | superseded by ADR-XXXX -->
- Date: 2026-12-11
- Related: F-001

## Context
ADR-0001 places pure Kotlin models and repository contracts in `:core:model`.
`JournalRepository` defines the storage API and should not be located alongside model declarations.
The existing project module map already provides `:core:data` for shared data access.

## Decision
Place `JournalRepository` in `:core:data` and keep its journal value types in `:core:model`.
This supersedes only the repository-contract placement in ADR-0001; its Room and module decisions remain accepted.

## Alternatives considered
- Keep `JournalRepository` in `:core:model` — rejected because that module is for journal models and result types.
- Add a separate domain module — rejected because the existing `:core:data` module provides the requested location without adding a module.

## Consequences
- The contract is compiled as part of the Android-backed `:core:data` module.
- Data implementations and their contract now share a module; the data module continues to depend on `:core:model`.
