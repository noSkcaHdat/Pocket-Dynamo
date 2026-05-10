package com.pocketdynamo.domain.model

import java.time.LocalDate
import java.time.LocalTime

data class Task(
    val id: Int = 0,
    val title: String,
    val completed: Boolean = false,
    val dueDate: LocalDate,
    val priority: Priority = Priority.MEDIUM,
    val dueTime: LocalTime? = null
)
