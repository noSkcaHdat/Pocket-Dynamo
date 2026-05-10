package com.pocketdynamo.data.repository

import com.pocketdynamo.data.db.dao.ReminderDao
import com.pocketdynamo.data.db.toDomain
import com.pocketdynamo.data.db.toEntity
import com.pocketdynamo.domain.model.Reminder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReminderRepository(private val dao: ReminderDao) {

    fun getAll(): Flow<List<Reminder>> = dao.getAll().map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Int): Reminder? = dao.getById(id)?.toDomain()

    suspend fun save(reminder: Reminder): Long =
        if (reminder.id == 0) {
            dao.insert(reminder.toEntity())
        } else {
            dao.update(reminder.toEntity())
            reminder.id.toLong()
        }

    suspend fun delete(reminder: Reminder) = dao.delete(reminder.toEntity())

    suspend fun setEnabled(id: Int, enabled: Boolean) = dao.setEnabled(id, enabled)
}
