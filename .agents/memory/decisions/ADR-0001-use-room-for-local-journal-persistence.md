# ADR-0001: Use Room for local journal persistence

- Status: accepted   <!-- proposed | accepted | superseded by ADR-XXXX -->
- Date: 2026-12-11
- Related: F-001

## Context
V1 journal and health data must remain on-device and be available without network access.
The product defines one Entry per date and ordered Bullet records attached to an Entry.
The existing module map plans shared model and data modules, but the persistence technology is undecided.

## Decision
Use AndroidX Room in a new `:core:data` module for local persistence, with pure Kotlin models and repository contracts in `:core:model`.
Add Room (runtime, ktx, compiler) and the KSP Gradle plugin as the new dependencies; Room's compiler runs through KSP. Use core-library desugaring for date/time values on the app's minimum supported Android version; the app must not send journal content over a network.

## Alternatives considered
- DataStore — rejected because the product needs relational records, date uniqueness, and ordered child records.
- Direct SQLite — rejected because Room provides typed queries and schema validation for this relational model.

## Consequences
- Add `:core:model` and `:core:data` modules and Room dependencies; version schema changes with migrations.
- Enable core-library desugaring in Android consumers of the date/time model types.
- Map Room persistence records to the shared Entry and Bullet models, and expose explicit storage failures to callers.
- Add database tests for date uniqueness, bullet ordering, timestamp updates, and persistence errors.
