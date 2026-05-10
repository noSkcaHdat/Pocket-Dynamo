package com.pocketdynamo.domain.model

import java.time.LocalTime

data class Reminder(
    val id: Int = 0,
    val title: String,
    val time: LocalTime,
    val frequency: Frequency,
    val type: ReminderType,
    val enabled: Boolean = true
)
