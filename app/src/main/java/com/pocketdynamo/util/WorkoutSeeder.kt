package com.pocketdynamo.util

import com.pocketdynamo.data.datastore.UserPreferencesDataStore
import com.pocketdynamo.data.repository.TaskRepository
import com.pocketdynamo.domain.model.Priority
import com.pocketdynamo.domain.model.Task
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

object WorkoutSeeder {

    private val GYM_TIME = LocalTime.of(19, 30)

    suspend fun seedIfNeeded(repository: TaskRepository, prefs: UserPreferencesDataStore) {
        if (prefs.isWorkoutsSeeded()) return
        val today = LocalDate.now()
        repeat(4) { week -> seedWeek(repository, today.plusWeeks(week.toLong())) }
        prefs.markWorkoutsSeeded()
    }

    private suspend fun seedWeek(repository: TaskRepository, anchor: LocalDate) {
        monday(anchor).forEach { repository.save(it) }
        tuesday(anchor).forEach { repository.save(it) }
        wednesday(anchor).forEach { repository.save(it) }
        thursday(anchor).forEach { repository.save(it) }
        friday(anchor).forEach { repository.save(it) }
        saturday(anchor).forEach { repository.save(it) }
        sunday(anchor).forEach { repository.save(it) }
    }

    private fun day(anchor: LocalDate, dow: DayOfWeek): LocalDate =
        if (anchor.dayOfWeek == dow) anchor
        else anchor.with(TemporalAdjusters.nextOrSame(dow))

    private fun monday(anchor: LocalDate): List<Task> {
        val date = day(anchor, DayOfWeek.MONDAY)
        return listOf(
            gym("🔥 Warmup — Arm circles + shoulder rolls (2 min), Light pushups (15 reps)", date, Priority.LOW),
            gym("Barbell floor press — 4×10", date, Priority.HIGH),
            gym("Ez bar overhead press — 4×12", date, Priority.HIGH),
            gym("Dumbbell lateral raises — 3×15", date, Priority.HIGH),
            gym("Ez bar skull crushers — 3×12", date, Priority.HIGH),
            gym("Diamond pushups — 2×failure", date, Priority.HIGH),
            gym("🧘 Cooldown — Chest + shoulder stretch (5 min), Deep breathing (5 min)", date, Priority.LOW),
        )
    }

    private fun tuesday(anchor: LocalDate): List<Task> {
        val date = day(anchor, DayOfWeek.TUESDAY)
        return listOf(
            gym("🔥 Warmup — Hip hinges + cat cow (2 min), Towel pull-aparts (15 reps)", date, Priority.LOW),
            gym("Barbell bent over rows — 4×10", date, Priority.HIGH),
            gym("Ez bar bicep curls — 4×12", date, Priority.HIGH),
            gym("Dumbbell hammer curls — 4×12", date, Priority.HIGH),
            gym("Dumbbell single arm rows — 3×10 each", date, Priority.HIGH),
            gym("Ez bar reverse curls — 3×12", date, Priority.HIGH),
            gym("🧘 Cooldown — Bicep + forearm stretch (5 min), Child's pose (5 min)", date, Priority.LOW),
        )
    }

    private fun wednesday(anchor: LocalDate): List<Task> {
        val date = day(anchor, DayOfWeek.WEDNESDAY)
        return listOf(
            task("🚶 15 min evening walk", date, Priority.MEDIUM),
            task("🧘 Full body stretch — 10 min", date, Priority.MEDIUM),
            task("💧 Hydration — 4L water", date, Priority.MEDIUM),
        )
    }

    private fun thursday(anchor: LocalDate): List<Task> {
        val date = day(anchor, DayOfWeek.THURSDAY)
        return listOf(
            gym("🔥 Warmup — Leg swings + hip circles (2 min), Bodyweight squats (15 reps)", date, Priority.LOW),
            gym("Barbell squats — 4×12", date, Priority.HIGH),
            gym("Romanian deadlifts — 4×10", date, Priority.HIGH),
            gym("Dumbbell lunges — 3×10 each", date, Priority.HIGH),
            gym("Plank — 3×45 sec", date, Priority.HIGH),
            gym("Lying leg raises — 3×15", date, Priority.HIGH),
            gym("🧘 Cooldown — Quad + hamstring stretch (5 min), Lower back stretch (5 min)", date, Priority.LOW),
        )
    }

    private fun friday(anchor: LocalDate): List<Task> {
        val date = day(anchor, DayOfWeek.FRIDAY)
        return listOf(
            gym("🔥 Warmup — Shoulder rotations (2 min), Light lateral raises (15 reps)", date, Priority.LOW),
            gym("Ez bar upright rows — 4×12", date, Priority.HIGH),
            gym("Dumbbell shoulder press — 3×12", date, Priority.HIGH),
            gym("Dumbbell front raises — 3×12", date, Priority.HIGH),
            gym("Ez bar close grip press — 3×12", date, Priority.HIGH),
            gym("Bicep curl 21s — 3 rounds", date, Priority.HIGH),
            gym("🧘 Cooldown — Tricep + shoulder stretch (5 min), Wrist stretch (5 min)", date, Priority.LOW),
        )
    }

    private fun saturday(anchor: LocalDate): List<Task> {
        val date = day(anchor, DayOfWeek.SATURDAY)
        return listOf(
            gym("🔥 Warmup — Full body mobility flow (5 min)", date, Priority.LOW),
            gym("Barbell deadlifts — 5×5 HEAVY", date, Priority.HIGH),
            gym("Barbell rows — 3×10", date, Priority.HIGH),
            gym("Floor press — 3×10", date, Priority.HIGH),
            gym("Dumbbell Arnold press — 3×12", date, Priority.HIGH),
            gym("Pushup burnout — 1×failure", date, Priority.HIGH),
            gym("🧘 Cooldown — Full body stretch (10 min)", date, Priority.LOW),
        )
    }

    private fun sunday(anchor: LocalDate): List<Task> {
        val date = day(anchor, DayOfWeek.SUNDAY)
        return listOf(
            task("😴 8 hours sleep — non negotiable", date, Priority.HIGH),
            task("🥗 Quiet clean meals", date, Priority.MEDIUM),
            task("📖 CAT prep / revision", date, Priority.MEDIUM),
        )
    }

    private fun gym(title: String, date: LocalDate, priority: Priority) =
        Task(title = title, dueDate = date, priority = priority, dueTime = GYM_TIME)

    private fun task(title: String, date: LocalDate, priority: Priority) =
        Task(title = title, dueDate = date, priority = priority)
}
