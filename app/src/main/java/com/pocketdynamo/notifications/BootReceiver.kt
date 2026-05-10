package com.pocketdynamo.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pocketdynamo.PocketDynamoApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as PocketDynamoApp
        CoroutineScope(Dispatchers.IO).launch {
            app.reminderRepository.getAll().first()
                .filter { it.enabled }
                .forEach { app.alarmScheduler.schedule(it) }
        }
    }
}
