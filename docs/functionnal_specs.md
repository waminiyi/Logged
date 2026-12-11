# Journaling app: V1 specifications

## 1. Scope
- Native Android (Kotlin / Compose), published on the Play Store, no monetization
- All data stored locally
- French / English UI

## 2. Daily entry
One entry per date. Past days can be created and edited. Collapsible sections, all fields optional.

| Section | Field | Input |
|---|---|---|
| Health | Mood | 1 choice among 😞 😕 😐 🙂 😁 |
| Health | Sleep | Quality (1 to 5 stars), bedtime, wake time |
| Health | Hydration | − / + buttons |
| Health | Sport | Yes / No |
| What's on my mind | | Bullet list |
| Today | | Bullet list |
| Tomorrow | | Bullet list |

### Rules
- **Sleep**: duration is calculated, including across midnight.
- **Water**: stored in ml. Step of 50, 100 (default) or 250 ml, configurable. Never below 0. No daily goal.
- **Bullets**: add, edit, delete.
- **Carrying over "Tomorrow"**:
  - A button appears when "Today" is empty.
  - It copies "Tomorrow" from the latest previous entry.
  - The source stays unchanged and the copies are regular bullets.
  - It reappears if "Today" becomes empty again.
  - It is hidden when there is nothing to copy.

## 3. Screens
1. **Today** (home): today's entry, auto-save
2. **History**: list and calendar with a mood indicator, entry deletion
3. **Search**: full-text search on bullets, opens the entry
4. **Export / Backup**
5. **Settings**: water step, lock, reminder, language
6. **Onboarding**: reminder and lock, skippable

## 4. Export and backup

### Markdown export
- Period: all, current month, last 30 days, custom range
- Fields: user's choice
- Single file, one heading per date, shared through Android

### JSON backup
- Always complete, with a format version number
- Restored by import:

| Case | Result |
|---|---|
| Date not present | Entry added |
| Date present, imported entry is newer (`updatedAt`) | Whole entry replaced |
| Date present, imported entry is older or same age | Entry skipped |

- Import keeps the `updatedAt` from the file.
- An invalid file changes nothing.
- A deleted entry comes back if the imported backup contains it (shown on screen).

## 5. Security and reminder
- Optional lock using biometrics or the device credential
- Optional daily evening reminder, configurable time
- Privacy policy (required by the Play Store)

## 6. Data model
- **Entry**: `date` (key), `mood?`, `sleepQuality?`, `bedTime?`, `wakeTime?`, `waterMl`, `sport?`, `updatedAt`
- **Bullet**: `id`, `entryDate`, `section`, `position`, `text`

Any change to an entry or its bullets updates `updatedAt`.

## 7. Out of V1
- **V2**: custom sections, statistics, tags
- **Later**: voice input, cloud backup, widgets
