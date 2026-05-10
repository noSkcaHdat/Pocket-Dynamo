package com.pocketdynamo.data.db

import com.pocketdynamo.data.db.entity.MockScoreEntity
import com.pocketdynamo.data.db.entity.ReminderEntity
import com.pocketdynamo.data.db.entity.TaskEntity
import com.pocketdynamo.domain.model.*
import java.time.LocalDate
import java.time.LocalTime

fun ReminderEntity.toDomain() = Reminder(
    id = id,
    title = title,
    time = LocalTime.of(hour, minute),
    frequency = Frequency.valueOf(frequency),
    type = ReminderType.valueOf(type),
    enabled = enabled
)

fun Reminder.toEntity() = ReminderEntity(
    id = id,
    title = title,
    hour = time.hour,
    minute = time.minute,
    frequency = frequency.name,
    type = type.name,
    enabled = enabled
)

fun TaskEntity.toDomain() = Task(
    id = id,
    title = title,
    completed = completed,
    dueDate = LocalDate.parse(dueDate),
    priority = Priority.valueOf(priority),
    dueTime = dueTime?.let { LocalTime.parse(it) }
)

fun Task.toEntity() = TaskEntity(
    id = id,
    title = title,
    completed = completed,
    dueDate = dueDate.toString(),
    priority = priority.name,
    dueTime = dueTime?.toString()
)

fun MockScoreEntity.toDomain() = MockScore(
    id = id,
    date = LocalDate.parse(date),
    varc = varc,
    dilr = dilr,
    qa = qa,
    notes = notes
)

fun MockScore.toEntity() = MockScoreEntity(
    id = id,
    date = date.toString(),
    varc = varc,
    dilr = dilr,
    qa = qa,
    notes = notes
)
