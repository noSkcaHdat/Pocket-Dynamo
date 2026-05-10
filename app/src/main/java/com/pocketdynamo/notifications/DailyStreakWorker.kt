package com.pocketdynamo.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pocketdynamo.PocketDynamoApp
import com.pocketdynamo.domain.usecase.UpdateStreakUseCase

class DailyStreakWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val prefs = (applicationContext as PocketDynamoApp).userPreferences
        UpdateStreakUseCase(prefs).checkAndResetIfMissed()
        return Result.success()
    }
}
