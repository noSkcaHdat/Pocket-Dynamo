package com.pocketdynamo.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferencesDataStore(private val context: Context) {

    companion object {
        val KEY_QUIET_START = intPreferencesKey("quiet_start_hour")
        val KEY_QUIET_END = intPreferencesKey("quiet_end_hour")
        val KEY_QUIET_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
        val KEY_STREAK = intPreferencesKey("streak_count")
        val KEY_TOTAL_COMPLETED = intPreferencesKey("total_completed")
        val KEY_LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val KEY_WORKOUTS_SEEDED = booleanPreferencesKey("workouts_seeded")
        val KEY_CAT_DATE  = stringPreferencesKey("cat_study_date")
        val KEY_CAT_VARC  = intPreferencesKey("cat_varc_mins")
        val KEY_CAT_DILR  = intPreferencesKey("cat_dilr_mins")
        val KEY_CAT_QA    = intPreferencesKey("cat_qa_mins")
        val KEY_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val KEY_WORKOUT_TIMES_PATCHED = booleanPreferencesKey("workout_times_patched_v2")
    }

    val quietHoursEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[KEY_QUIET_ENABLED] ?: false }

    val quietStartHour: Flow<Int> = context.dataStore.data
        .map { it[KEY_QUIET_START] ?: 22 }

    val quietEndHour: Flow<Int> = context.dataStore.data
        .map { it[KEY_QUIET_END] ?: 7 }

    val darkTheme: Flow<Boolean> = context.dataStore.data
        .map { it[KEY_DARK_THEME] ?: false }

    val streakCount: Flow<Int> = context.dataStore.data
        .map { it[KEY_STREAK] ?: 0 }

    val totalCompleted: Flow<Int> = context.dataStore.data
        .map { it[KEY_TOTAL_COMPLETED] ?: 0 }

    suspend fun setQuietHours(enabled: Boolean, startHour: Int, endHour: Int) {
        context.dataStore.edit {
            it[KEY_QUIET_ENABLED] = enabled
            it[KEY_QUIET_START] = startHour
            it[KEY_QUIET_END] = endHour
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_THEME] = enabled }
    }

    suspend fun incrementStreak() {
        context.dataStore.edit { it[KEY_STREAK] = (it[KEY_STREAK] ?: 0) + 1 }
    }

    suspend fun resetStreak() {
        context.dataStore.edit { it[KEY_STREAK] = 0 }
    }

    suspend fun incrementTotalCompleted() {
        context.dataStore.edit { it[KEY_TOTAL_COMPLETED] = (it[KEY_TOTAL_COMPLETED] ?: 0) + 1 }
    }

    suspend fun getLastActiveDate(): String =
        context.dataStore.data.map { it[KEY_LAST_ACTIVE_DATE] ?: "" }.first()

    suspend fun setLastActiveDate(date: String) {
        context.dataStore.edit { it[KEY_LAST_ACTIVE_DATE] = date }
    }

    suspend fun isWorkoutsSeeded(): Boolean =
        context.dataStore.data.map { it[KEY_WORKOUTS_SEEDED] ?: false }.first()

    suspend fun markWorkoutsSeeded() {
        context.dataStore.edit { it[KEY_WORKOUTS_SEEDED] = true }
    }

    val catVarcMins: Flow<Int> = context.dataStore.data.map { it[KEY_CAT_VARC] ?: 0 }
    val catDilrMins: Flow<Int> = context.dataStore.data.map { it[KEY_CAT_DILR] ?: 0 }
    val catQaMins:   Flow<Int> = context.dataStore.data.map { it[KEY_CAT_QA]   ?: 0 }

    suspend fun getCatStudyDate(): String =
        context.dataStore.data.map { it[KEY_CAT_DATE] ?: "" }.first()

    suspend fun addCatMinutes(varc: Int = 0, dilr: Int = 0, qa: Int = 0) {
        context.dataStore.edit {
            it[KEY_CAT_VARC]  = (it[KEY_CAT_VARC]  ?: 0) + varc
            it[KEY_CAT_DILR]  = (it[KEY_CAT_DILR]  ?: 0) + dilr
            it[KEY_CAT_QA]    = (it[KEY_CAT_QA]    ?: 0) + qa
            it[KEY_CAT_DATE]  = java.time.LocalDate.now().toString()
        }
    }

    suspend fun resetCatStudy() {
        context.dataStore.edit {
            it[KEY_CAT_VARC] = 0; it[KEY_CAT_DILR] = 0; it[KEY_CAT_QA] = 0
            it[KEY_CAT_DATE] = java.time.LocalDate.now().toString()
        }
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .map { it[KEY_LOGGED_IN] ?: false }

    suspend fun setLoggedIn(value: Boolean) {
        context.dataStore.edit { it[KEY_LOGGED_IN] = value }
    }

    suspend fun isWorkoutTimesPatched(): Boolean =
        context.dataStore.data.map { it[KEY_WORKOUT_TIMES_PATCHED] ?: false }.first()

    suspend fun markWorkoutTimesPatched() {
        context.dataStore.edit { it[KEY_WORKOUT_TIMES_PATCHED] = true }
    }
}
