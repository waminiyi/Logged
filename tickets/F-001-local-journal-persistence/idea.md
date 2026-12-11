---
verdict: go-with-conditions   # pending | go | go-with-conditions | no-go  (read by ./ag gate specify)
---
# F-001 — Idea: Local journal persistence

> Quick assessment before investing in a spec. ≤ 1 page.

## Problem
The app is still template-only and cannot persist the journal's Entry and Bullet records on the device.

## Proposal
Add local persistence for Entry and Bullet records, aligned with the V1 date-keyed entries, ordered section bullets, and local-only data requirement. Navigation/design-system and French/English localization are tracked separately in F-002 and F-003.

## Value vs cost
| Criterion | Score 1–5 | Rationale |
|---|---|---|
| User value | 4 | Enables the core journaling experience, but is infrastructure rather than a user-facing feature. |
| Product fit | 5 | Directly supports the approved local-only V1. |
| Estimated effort (5 = low) | 3 | Introduces shared model/data foundations and persistence tests. |
| Technical risk (5 = low) | 3 | Room is specified; module and persistence choices need an ADR before implementation. |
| Design-system impact | 5 | Data-only scope; no UI components. |

## Assumptions to validate
- H1: Entry and Bullet fields/relationships follow the approved V1 product requirements.
- H2: The Room/core-module decision is recorded and accepted before implementation.

## Smallest useful version (MVP)
- Persist Entry records uniquely by date and preserve ordered Bullet records and `updatedAt` changes.

## Why this verdict
GO with conditions: persistence fits V1 and unblocks journaling work, provided the Room/core-module ADR is accepted before implementation.
