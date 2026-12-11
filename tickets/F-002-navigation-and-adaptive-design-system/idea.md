---
verdict: pending   # pending | go | go-with-conditions | no-go  (read by ./ag gate specify)
---
# F-002 — Idea: Navigation and adaptive design system

Separate navigation foundation: six empty destinations, adaptive navigation bar/rail, and a skippable onboarding entry point.

> Quick assessment before investing in a spec. ≤ 1 page.

## Problem
The app has no navigation beyond its template screen, so people cannot move among the V1 destinations. The design system has no navigation component.

## Proposal
Provide empty entry points for Today, History, Search, Export / Backup, Settings, and Onboarding. Use an adaptive navigation bar on compact windows and a navigation rail on wider windows; show onboarding on first launch and persist completion when skipped.

## Value vs cost
| Criterion | Score 1–5 | Rationale |
|---|---|---|
| User value | 3 | Establishes access to V1 areas, while feature behavior is deferred. |
| Product fit | 5 | Directly supports all planned destinations and onboarding. |
| Estimated effort (5 = low) | 2 | Requires navigation, adaptive design-system UI, and persistent onboarding completion. |
| Technical risk (5 = low) | 2 | Navigation dependency needs an ADR; no navigation component currently exists. |
| Design-system impact | 2 | Add an adaptive navigation bar/rail component; DsText and DsButton cover placeholder/error content. |

## Assumptions to validate
- H1: Full destination features remain out of scope; destinations are empty placeholders.
- H2: The Navigation Compose ADR is accepted before implementation.

## Smallest useful version (MVP)
- Navigate among six destinations, start at Today after onboarding is skipped, and adapt navigation presentation to window size.

## Why this verdict
GO with conditions: this unblocks V1 navigation, provided the navigation ADR is accepted and the missing design-system component is delivered first.
