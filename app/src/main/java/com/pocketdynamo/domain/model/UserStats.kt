package com.pocketdynamo.domain.model

import java.time.LocalDate

data class UserStats(
    val streakCount: Int = 0,
    val totalCompleted: Int = 0,
    val lastActiveDate: LocalDate = LocalDate.now()
)
