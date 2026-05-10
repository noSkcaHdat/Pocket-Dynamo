# Android Personal Assistant App — Project Plan

## Overview

A native Android personal assistant app focused on three core pillars:
**Reminders**, **Motivation & Mindset**, and **Time Planning**.
No voice control. Local-first. Clean and minimal UI.

---

## Tech Stack

| Layer | Choice | Reason |
|---|---|---|
| Language | Kotlin | Modern, idiomatic Android |
| UI | Jetpack Compose + Material Design 3 | Declarative, future-proof |
| Local DB | Room | Structured data, supports queries |
| Scheduling | AlarmManager + WorkManager | Reliable notification timing |
| Preferences | Datastore | Simple key-value user settings |
| Architecture | MVVM + Repository pattern | Clean separation of concerns |

---

## App Screens

### 1. Home Screen
- Today's task summary (X of Y done)
- Next upcoming reminder
- Motivational quote of the day
- Streak count and quick stats

### 2. Reminders Tab
- List of all reminders with toggle enable/disable
- Add / edit / delete reminders
- Fields: title, time, frequency (once / daily / weekly), type

### 3. Tasks Tab
- Today's task list with checkboxes
- Quick add button
- Simple date picker for future tasks
- Completion history view

### 4. Motivation Tab
- Daily quote (rotates from local library)
- Achievement badges and streak tracker
- Simple progress history

### 5. Settings
- Notification sound and vibration
- Quiet hours (do-not-disturb window)
- Light / dark theme toggle
- Data backup / export

---

## Data Models

```kotlin
// Reminder
data class Reminder(
    val id: Int,
    val title: String,
    val time: LocalTime,
    val frequency: Frequency,   // ONCE, DAILY, WEEKLY
    val type: ReminderType,     // WORKOUT, MOTIVATION, CUSTOM
    val enabled: Boolean
)

// Task
data class Task(
    val id: Int,
    val title: String,
    val completed: Boolean,
    val dueDate: LocalDate,
    val priority: Priority      // LOW, MEDIUM, HIGH
)

// User stats
data class UserStats(
    val streakCount: Int,
    val totalCompleted: Int,
    val lastActiveDate: LocalDate
)
```

---

## Notification Strategy

- **AlarmManager** for reminders requiring precise timing
- **WorkManager** for background jobs (daily quote refresh, streak check)
- Each notification shows: title, reminder text, snooze action (5 min / 15 min / 1 hr)
- Tapping notification opens app at the relevant screen
- Respect system quiet hours set by the user

---

## Feature Checklist

### Phase 1 — MVP (Weeks 1–4)
- [ ] Project setup (Kotlin, Compose, Room, Material 3)
- [ ] Home screen layout
- [ ] Add / edit / delete reminders
- [ ] Local notification delivery via AlarmManager
- [ ] Basic task list with checkboxes
- [ ] Room database for reminders and tasks
- [ ] Datastore for user preferences

### Phase 2 — Motivation Layer (Weeks 5–6)
- [ ] Local motivational quotes library (50–100 quotes)
- [ ] Daily quote rotation logic
- [ ] Streak tracking (consecutive active days)
- [ ] Achievement badges (first reminder, 7-day streak, etc.)
- [ ] Simple stats dashboard

### Phase 3 — Advanced Time Planning (Weeks 7–9)
- [ ] Time block scheduling (e.g. 9–10am: Deep work)
- [ ] Daily top-3 goals feature
- [ ] Completion history and basic charts
- [ ] Recurring habit patterns
- [ ] Home screen widget
- [ ] Data export / backup

---

## Project Structure

```
app/
├── data/
│   ├── db/                  # Room database, DAOs, entities
│   ├── repository/          # Repository classes
│   └── datastore/           # User preferences
├── domain/
│   ├── model/               # Reminder, Task, UserStats
│   └── usecase/             # Business logic use cases
├── ui/
│   ├── home/                # Home screen
│   ├── reminders/           # Reminders tab
│   ├── tasks/               # Tasks tab
│   ├── motivation/          # Motivation tab
│   └── settings/            # Settings screen
├── notifications/            # AlarmManager, WorkManager, receivers
└── util/                    # Extensions, constants, helpers
```

---

## MVP Scope Rules

> Start with Phase 1 only. No over-engineering.

- No cloud sync in Phase 1 — local Room DB only
- No complex recurring rules — simple once/daily/weekly is enough
- No analytics or tracking
- No login or accounts
- Motivation quotes stored as a static local JSON file initially

---

## Open Questions to Resolve

- [ ] What specific reminder types matter most? (workout, water, sleep, custom?)
- [ ] Should motivation quotes be editable by the user?
- [ ] Quiet hours: hard block or soft preference?
- [ ] Minimum Android SDK version (recommend API 26 / Android 8.0+)
- [ ] Any preference for light vs dark default theme?

---

## Development Notes for Claude Code

- Use **MVVM** architecture throughout — ViewModels expose `StateFlow`, Composables collect it
- Keep each feature in its own package (feature-first structure)
- Use `Hilt` for dependency injection if the project grows; start with manual DI for MVP
- All notification scheduling logic lives in `notifications/` — never in the UI layer
- Room migrations must be handled explicitly — do not use `fallbackToDestructiveMigration` in production
- Write one DAO per entity
- Keep Composables stateless where possible — pass state down, events up

---

*Generated during planning phase. Update this file as the project evolves.*  