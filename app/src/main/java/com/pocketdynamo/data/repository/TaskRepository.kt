package com.pocketdynamo.data.repository

import com.pocketdynamo.data.db.dao.TaskDao
import com.pocketdynamo.data.db.toDomain
import com.pocketdynamo.data.db.toEntity
import com.pocketdynamo.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class TaskRepository(private val dao: TaskDao) {

    fun getTasksForDate(date: LocalDate): Flow<List<Task>> =
        dao.getByDate(date.toString()).map { list -> list.map { it.toDomain() } }

    fun getAll(): Flow<List<Task>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    fun getCompletedCountForDate(date: LocalDate): Flow<Int> =
        dao.getCompletedCountForDate(date.toString())

    fun getTotalCountForDate(date: LocalDate): Flow<Int> =
        dao.getTotalCountForDate(date.toString())

    suspend fun save(task: Task): Long =
        if (task.id == 0) {
            dao.insert(task.toEntity())
        } else {
            dao.update(task.toEntity())
            task.id.toLong()
        }

    suspend fun delete(task: Task) = dao.delete(task.toEntity())

    suspend fun setCompleted(id: Int, completed: Boolean) = dao.setCompleted(id, completed)
}
