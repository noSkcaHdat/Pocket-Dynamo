package com.pocketdynamo.domain.usecase

import com.pocketdynamo.data.datastore.UserPreferencesDataStore
import java.time.LocalDate

class UpdateStreakUseCase(private val prefs: UserPreferencesDataStore) {

    suspend fun onTaskCompleted() {
        val today = LocalDate.now()
        val last = prefs.getLastActiveDate().takeIf { it.isNotEmpty() }?.let { LocalDate.parse(it) }

        if (last == today) return

        when (last) {
            today.minusDays(1) -> prefs.incrementStreak()
            else -> { prefs.resetStreak(); prefs.incrementStreak() }
        }
        prefs.setLastActiveDate(today.toString())
        prefs.incrementTotalCompleted()
    }

    suspend fun checkAndResetIfMissed() {
        val last = prefs.getLastActiveDate().takeIf { it.isNotEmpty() }?.let { LocalDate.parse(it) }
        if (last != null && last < LocalDate.now().minusDays(1)) {
            prefs.resetStreak()
        }
    }
}
