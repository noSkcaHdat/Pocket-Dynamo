# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

**PocketDynamo** is a native Android personal assistant app built with Kotlin and Jetpack Compose. It covers three pillars: Reminders, Motivation & Mindset, and Time Planning. Local-first, no cloud sync, no accounts. Built for personal use by Sanjay.

## Build & Run Commands

```bash
# Build debug APK (output: app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug          # Linux/Mac
.\gradlew assembleDebug          # Windows PowerShell

# Install on connected device/emulator
./gradlew installDebug

# Run all unit tests
./gradlew test

# Run instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest

# Lint + check
./gradlew check
```

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material Design 3 |
| DB | Room 2.7.1 (KSP, explicit migrations only) |
| Preferences | DataStore Preferences 1.1.3 |
| Navigation | Jetpack Navigation Compose 2.8.9 |
| Background | WorkManager 2.10.1 |
| Alarms | AlarmManager (exact alarms with setWindow fallback) |
| Icons | material-icons-extended (added for Pause/Stop icons) |
| DI | Manual via Application class (no Hilt) |
| Min SDK | API 26 (Android 8.0) |
| Compile/Target SDK | 36 |
| AGP | 9.0.1, Gradle 9.1, KSP 2.0.21-1.0.28 |

## Architecture

**MVVM + Repository pattern** across all features.

- ViewModels expose `StateFlow` — Composables collect via `collectAsStateWithLifecycle`
- Composables are stateless: state flows down, events bubble up
- Business logic lives in `domain/usecase/` — not in ViewModels or Repositories
- Notification scheduling only in `notifications/` — never in UI layer
- Manual DI: all singletons are `by lazy` properties on `PocketDynamoApp`

## Package Structure

```
app/src/main/java/com/pocketdynamo/
├── PocketDynamoApp.kt              # App class — lazy singletons + WorkManager midnight scheduling
├── MainActivity.kt                 # Entry — dark theme from DataStore + POST_NOTIFICATIONS request
├── data/
│   ├── db/
│   │   ├── AppDatabase.kt          # Room singleton, version=2, migration 1→2 adds mock_scores
│   │   ├── Mappers.kt              # Top-level extension fns: Entity↔Domain
│   │   ├── dao/ReminderDao.kt
│   │   ├── dao/TaskDao.kt
│   │   ├── dao/MockScoreDao.kt     # getAll() DESC, insert, delete
│   │   ├── entity/ReminderEntity.kt
│   │   ├── entity/TaskEntity.kt
│   │   └── entity/MockScoreEntity.kt
│   ├── repository/
│   │   ├── ReminderRepository.kt
│   │   ├── TaskRepository.kt       # getAll() used for weekly summary in HomeViewModel
│   │   └── MockScoreRepository.kt  # insert, delete, getAll() sorted date DESC
│   └── datastore/
│       └── UserPreferencesDataStore.kt  # all prefs + CAT study time keys
├── domain/
│   ├── model/
│   │   ├── Enums.kt                # Frequency, ReminderType, Priority
│   │   ├── Reminder.kt
│   │   ├── Task.kt
│   │   ├── UserStats.kt
│   │   ├── Subject.kt              # VARC, DILR, QA — for CAT prep
│   │   └── MockScore.kt            # id, date, varc, dilr, qa, notes; total computed val
│   └── usecase/
│       └── UpdateStreakUseCase.kt   # onTaskCompleted() + checkAndResetIfMissed()
├── notifications/
│   ├── AlarmScheduler.kt           # schedules/cancels; canScheduleExactAlarms() → setWindow fallback
│   ├── NotificationHelper.kt       # channel creation, buildNotification() with 3 snooze actions
│   ├── ReminderReceiver.kt
│   ├── SnoozeReceiver.kt
│   ├── BootReceiver.kt             # reschedules all enabled reminders on reboot
│   └── DailyStreakWorker.kt        # WorkManager — resets streak if day missed
├── ui/
│   ├── home/
│   │   ├── HomeScreen.kt           # TaskSummary, WeeklySummary, CatPrepCard, NextReminder, Quote, Streak
│   │   └── HomeViewModel.kt        # DayStat + weekly stats from getAll(), combine() of 5 flows
│   ├── reminders/
│   │   ├── RemindersScreen.kt      # List + ExactAlarmBanner (red card with "Fix" button)
│   │   ├── RemindersViewModel.kt
│   │   ├── AddEditReminderScreen.kt
│   │   └── AddEditReminderViewModel.kt
│   ├── tasks/
│   │   ├── TasksScreen.kt          # DateSelector (±3 days), ProductivityCard, Add Task button, list
│   │   └── TasksViewModel.kt       # TasksUiState with computed completedCount/totalCount/percent
│   ├── motivation/
│   │   └── MotivationScreen.kt     # Quote carousel, streak card, achievement badges (6 badges)
│   ├── settings/
│   │   └── SettingsScreen.kt       # Dark theme toggle (wired), quiet hours sliders
│   ├── catprep/
│   │   ├── CatPrepScreen.kt        # Per-subject stopwatch, daily totals, MockScores card, study tips
│   │   └── CatPrepViewModel.kt     # Timer coroutine, DataStore persist, auto-reset on new day
│   ├── mockscores/
│   │   ├── MockScoresScreen.kt     # List (date DESC), BestScoreCard, AddMockScoreDialog, delete swipe
│   │   └── MockScoresViewModel.kt  # scores StateFlow, addScore(), delete()
│   ├── navigation/
│   │   ├── AppNavigation.kt        # NavHost — all routes incl. CatPrep + MockScores
│   │   └── Screen.kt               # Home, Reminders, Tasks, Motivation, Settings, AddEditReminder, CatPrep, MockScores
│   └── theme/
│       ├── Theme.kt                # PocketDynamoTheme — dynamicColor=false, dark from DataStore
│       ├── Color.kt
│       └── Type.kt
└── util/
    ├── QuoteLoader.kt              # reads assets/quotes.json, rotates by epoch day % size
    └── WorkoutSeeder.kt            # seeds 4 weeks of gym tasks once on first launch
```

## DataStore Keys

| Key | Type | Purpose |
|---|---|---|
| `quiet_start_hour` | Int | Quiet hours start (default 22) |
| `quiet_end_hour` | Int | Quiet hours end (default 7) |
| `quiet_hours_enabled` | Boolean | Quiet hours toggle |
| `dark_theme` | Boolean | Dark mode — read in MainActivity, passed to PocketDynamoTheme |
| `streak_count` | Int | Current daily streak |
| `total_completed` | Int | All-time tasks completed |
| `last_active_date` | String | ISO date of last streak update |
| `workouts_seeded` | Boolean | One-time gym schedule seed flag |
| `cat_study_date` | String | ISO date of last CAT study session (for daily reset) |
| `cat_varc_mins` | Int | Today's VARC study minutes |
| `cat_dilr_mins` | Int | Today's DILR study minutes |
| `cat_qa_mins` | Int | Today's Quant study minutes |

## Key Behaviours

### Dark Theme
- `MainActivity` reads `userPreferences.darkTheme` Flow and passes to `PocketDynamoTheme(darkTheme=..., dynamicColor=false)`
- `dynamicColor=false` ensures the user toggle is respected instead of Android 12 wallpaper colors
- Toggle lives in SettingsScreen → writes to DataStore → recomposes entire theme

### Streak Tracking (`UpdateStreakUseCase`)
- Called in `TasksViewModel.toggleCompleted()` only when marking **complete** (not uncomplete)
- `lastActiveDate == today` → skip (already counted today)
- `lastActiveDate == yesterday` → increment streak
- Anything else → reset to 1, set lastActiveDate = today
- Also calls `incrementTotalCompleted()` on every completion

### WorkManager (`DailyStreakWorker`)
- Scheduled at next midnight from app launch via `PeriodicWorkRequestBuilder` (1 day period)
- Policy: `ExistingPeriodicWorkPolicy.KEEP` — won't re-enqueue if already queued
- Calls `UpdateStreakUseCase.checkAndResetIfMissed()` — resets streak if lastActiveDate < yesterday

### Notifications
- **3 channels** created in `PocketDynamoApp.onCreate` via `NotificationHelper.createChannels()`:
  - `reminders_workout` — alarm sound (urgent)
  - `reminders_motivation` — ringtone sound (melodic)
  - `reminders_custom` — standard notification sound
- `ReminderType` passed through alarm intent (`EXTRA_REMINDER_TYPE`) → `ReminderReceiver` → `buildNotification(type=)` → picks correct channel
- **Rich notification body**: `ReminderReceiver` uses `goAsync()` + DataStore to read streak count + today's completed task count, shown in notification body
- Type emoji prefix on title: 💪 Workout, 🔥 Motivation, ⏰ Custom
- 3 snooze actions per notification: 5 min, 15 min, 1 hr — type propagated through snooze chain
- `POST_NOTIFICATIONS` requested at runtime on Android 13+ via `registerForActivityResult`
- Exact alarm permission: RemindersScreen shows red `ExactAlarmBanner` with "Fix" button → opens `ACTION_REQUEST_SCHEDULE_EXACT_ALARM` settings on Android 12+

### CAT Prep Timer (`CatPrepViewModel`)
- Subjects: VARC (📖), DILR (🧩), QA (🔢) — defined in `domain/model/Subject.kt`
- `toggleTimer(subject)` — starts coroutine ticking every second; calling again on same subject stops it
- On stop: converts elapsed seconds → minutes, saves to DataStore via `addCatMinutes()`
- On init: checks `cat_study_date` vs today; if different → calls `resetCatStudy()` (new day)
- `onCleared()` calls `stopTimer()` to save partial session on navigation away
- Screen accessible via CatPrepCard on HomeScreen → `Screen.CatPrep` route

### Weekly Summary (`HomeViewModel` + `HomeScreen`)
- `HomeViewModel` combines 5 flows: completedToday, totalToday, reminders, streak, allTasks
- `buildWeekStats()` filters `allTasks` to current Mon–Sun, groups by date → list of 7 `DayStat`
- `DayStat` has: date, completed, total, percent, isToday
- `WeeklySummaryCard` renders 7 vertical `LinearProgressIndicator` bars (today highlighted in primary color)

### Workout Seeder
- Seeds Mon–Sun gym schedule for 4 weeks ahead on first launch
- Mon: chest/triceps, Tue: back/biceps, Wed: active recovery, Thu: legs/core
- Fri: shoulders/arms, Sat: heavy compound, Sun: rest/study/sleep
- One-time flag: `workouts_seeded` in DataStore

### App Icon (Adaptive)
- Background (`ic_launcher_background.xml`): dark navy gradient `#1a1a2e` → `#12121f`
- Foreground (`ic_launcher_foreground.xml`): compass rose — North needle orange-red (`#ff6b35`→`#ff3366`), South needle slate (`#5b6fa6`→`#3a4870`), subtle crosshairs + rings, center glow dot
- Source SVG: `pocket_dynamo_alt_icon_compass.svg` in project root (690×690 viewport, scaled to 108×108dp)

## TasksScreen — ProductivityCard
- Shown above task list when `tasks.isNotEmpty()`
- Shows `completedCount / totalCount tasks done · [label]` and `emoji %`
- Emoji: 🏆 100%, 🔥 ≥80%, 👍 ≥50%, 📈 >0%, 💪 0%
- `TasksUiState` computes `completedCount`, `totalCount`, `productivityPercent` as class-body vals
- `TasksViewModel` factory now takes both `TaskRepository` and `UserPreferencesDataStore`

## Motivation — Achievement Badges

| Badge | Emoji | Condition |
|---|---|---|
| First Step | 🌱 | totalCompleted ≥ 1 |
| On a Roll | 💪 | streak ≥ 3 |
| Week Warrior | 🔥 | streak ≥ 7 |
| Fortnight Fight | 💎 | streak ≥ 14 |
| Month Master | 🏆 | streak ≥ 30 |
| Centurion | ⚡ | totalCompleted ≥ 100 |

Unearned badges shown at 25% opacity. Grid: 2 rows × 3 columns.

## Assets
- `assets/quotes.json` — 70 motivational quotes, rotated daily by `epoch day % size`

## DB Version
- **Version 2** — migration 1→2 creates `mock_scores` table (date TEXT, varc/dilr/qa INT, notes TEXT)
- Explicit `MIGRATION_1_2` in `AppDatabase.kt` companion object — never use `fallbackToDestructiveMigration`

## Phase Status

**Phase 1 — Complete.**
All screens (Home, Reminders, Tasks, Motivation, Settings), Room DB, DataStore, AlarmManager, snooze, bottom navigation.

**Phase 2 — Complete.**
- Productivity % card on Tasks screen (completedCount/totalCount computed in UiState)
- Streak tracking wired to task completion (UpdateStreakUseCase)
- DailyStreakWorker (WorkManager, fires at midnight, KEEP policy)
- Runtime POST_NOTIFICATIONS permission (Android 13+)
- Exact alarm warning banner on Reminders screen with deep-link to system settings
- 70 quotes in assets/quotes.json
- Achievement badges on Motivation screen (6 badges, opacity-dimmed if unearned)
- Dark theme toggle fully wired to DataStore (dynamicColor=false)
- Custom app icon (compass rose adaptive icon)
- "Add Task" inline button on Tasks screen (FAB was hidden behind bottom nav)

**Phase 3 — In Progress.**
- ✅ CAT prep study tracker (per-subject stopwatch, DataStore persistence, daily reset)
- ✅ Weekly summary card on Home screen (7-bar chart Mon–Sun)
- ✅ CatPrepCard on Home screen → navigates to CatPrep screen
- ✅ Mock test score logger (VARC/DILR/QA per mock, date, notes, best/avg summary card)
- 🔲 Home screen widget (glanceable streak + task count)
- 🔲 Export/share weekly progress as image or text

**UI & Notification Enhancements — Complete.**
- Custom brand color palette (orange-red primary, slate secondary, teal tertiary) — light + dark
- Full Material 3 typography scale with proper weights and letter spacing
- Slide/fade NavHost transitions (300ms, quarter-slide + fade)
- Task item completion animation — card dims + color shifts to surfaceVariant on toggle
- Improved empty state on Tasks screen (emoji + helper text)
- 3 notification channels with distinct sounds per ReminderType (alarm/ringtone/notification)
- Rich notification body shows streak count + today's completed task count (via goAsync + DataStore)
- Type emoji prefix on notification title (💪/🔥/⏰), ReminderType propagated through snooze chain

**Phase 4 — Planned.**
- Calorie / water quick-log
- Weekly summary share card (image export)
- Onboarding flow for first-time setup
