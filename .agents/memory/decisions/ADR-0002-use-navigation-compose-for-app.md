# ADR-0002: Use Navigation Compose for app navigation

- Status: accepted   <!-- proposed | accepted | superseded by ADR-XXXX -->
- Date: 2026-12-11
- Related: F-002

## Context
Logged is a Jetpack Compose app with six V1 destinations and Today as its home destination.
All destinations need navigation entry points now, while their full feature behavior is out of scope for F-001.
Navigation should support a compact navigation bar and a wider-window navigation rail.

## Decision
Use AndroidX Navigation Compose in `:app` to manage the six destinations and back stack.
Use a shared adaptive navigation component from `:design-system` to present the selected destination as a bar or rail based on window size.

## Alternatives considered
- Manually switch destination content without a navigation library — rejected because back-stack behavior would need custom app-wide implementation.
- Put navigation chrome directly in the app — rejected because shared UI must be provided by `:design-system`.

## Consequences
- Add the Navigation Compose dependency and destination definitions to the app.
- Add an adaptive navigation bar/rail component to `:design-system` before app screens use it.
- Test home destination, destination selection, back navigation, and compact/wide navigation presentation.
