---
verdict: pending   # pending | go | go-with-conditions | no-go  (read by ./ag gate specify)
---
# F-003 — Idea: French and English localization

Separate localization foundation: English/French resources for all in-scope interface strings, following the device language.

> Quick assessment before investing in a spec. ≤ 1 page.

## Problem
The app's template provides no French resources, and future interface copy needs to follow the device language.

## Proposal
Provide complete English and French wording for the in-scope app interface. The device language selects the matching resources; an in-app language override is not part of this scope.

## Value vs cost
| Criterion | Score 1–5 | Rationale |
|---|---|---|
| User value | 4 | Makes the app usable in both supported V1 languages. |
| Product fit | 5 | French and English are explicit V1 requirements. |
| Estimated effort (5 = low) | 4 | Resource-based localization is a narrow app foundation. |
| Technical risk (5 = low) | 4 | Android resource qualifiers follow the device locale; string completeness needs checking. |
| Design-system impact | 5 | No new components; shared components receive localized labels from app resources. |

## Assumptions to validate
- H1: All in-scope visible strings, including navigation labels and error/retry copy, are included and tested in both languages.
- H2: Language follows the device; no in-app override is required.

## Smallest useful version (MVP)
- Supply complete English and French resources for all foundation screens and navigation labels.

## Why this verdict
GO: low-risk, bounded work required by the approved V1; confirm string completeness against F-002 screens.
