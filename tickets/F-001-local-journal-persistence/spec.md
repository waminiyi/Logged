---
status: clarified   # draft | clarified
---
# F-001 — Spec: Local journal persistence

> WHAT and WHY, never HOW. No class, library or module names here.
> Every requirement has a stable identifier: sub-tasks reference it (`--spec FR-002`).

## Context
Logged is a local-only journaling app. The app is currently template-only and needs persistent Entry and Bullet records.
This ticket covers the shared local data foundation only. Navigation/design-system is tracked in F-002 and French/English localization in F-003.

## User stories
### US1 — Keep journal records available (P1)
As a person journaling, I want my entries and bullets saved on this device so that my journal remains available without a network connection.
- AC-1.1: Given no entry exists for a date, when an entry is saved for that date, then it can be retrieved as that date's entry.
- AC-1.2: Given an entry already exists for a date, when that date's entry is saved again, then there is still only one entry for the date and the saved values are retrievable.
- AC-1.3: Given bullets in multiple sections with a defined order, when the entry is retrieved, then each section's bullets retain their text and order.
- AC-1.4: Given an entry or one of its bullets changes, when the change is saved, then the entry's `updatedAt` reflects that change.
- AC-1.6: Given a local read or write operation fails, when the operation completes, then the caller receives an explicit failure and not a success-shaped result.

## Functional requirements
- FR-001: The system must store and retrieve Entry records on the device. An Entry has one date, optional mood, sleep quality, bedtime, wake time, and sport values, water in ml, and an `updatedAt` value.
- FR-002: The system must allow one Entry per date; entries for past dates can be created or edited.
- FR-003: The system must store and retrieve Bullet records attached to an Entry date and one journal section. Each Bullet has an identifier, section, position, and text; bullets within each section retain their defined order and can be added, edited, and deleted.
- FR-004: The system must update an Entry's `updatedAt` whenever the Entry or one of its Bullets changes.
- FR-008: Local read and write failures must be reported explicitly to callers; they must not be silently swallowed or represented as successful operations.

## Non-functional requirements
- NFR-001: Journal records must remain on-device; creating, reading, and updating them must not require network access or send journal content over a network.

## Expected UI states
None. This is a data-only ticket; screen states and error/retry presentation are covered by F-002.

## Out of scope
- Navigation and screen presentation (F-002); French and English interface resources (F-003).
- Remote storage, cloud backup, and any V1-excluded product capabilities.

## Open questions

## Transferred requirements
The following existing identifiers are retained for auditability and are no longer in F-001's active scope:
- FR-005, AC-2.1-AC-2.4, and the navigation user story -> F-002.
- FR-006, NFR-002, AC-3.1, and the localization user story -> F-003.
- FR-007 and the UI/retry portion of AC-1.5 -> F-002. F-001 adds the storage-failure contract in FR-008 and AC-1.6.

## Clarifications
- Q: Should this ticket connect all six planned destinations to functional screens, or provide navigation entry points while the feature screens remain for later tickets? -> R: Provide navigation entry points for all six destinations, with empty screens. (2026-12-11)
- Q: How should the active language be selected and changed: device language only, an in-app language setting, or both? -> R: Follow the device language, supporting French and English. (2026-12-11)
- Q: If local journal data cannot be read or saved, what should the foundation screens do? -> R: Show a clear error with a retry action, and never imply that unsaved changes were saved. (2026-12-11)
- Q: How should the six destination entry points be presented in the foundation UI? -> R: Use an adaptive navigation bar on compact screens and navigation rail on wider screens. (2026-12-11)
- Q: Should onboarding be shown only once on first launch, and should skipping it remain remembered after the app restarts? -> R: Show onboarding once on first launch; persist completion when skipped. (2026-12-11)
