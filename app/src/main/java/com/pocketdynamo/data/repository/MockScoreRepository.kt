package com.pocketdynamo.data.repository

import com.pocketdynamo.data.db.dao.MockScoreDao
import com.pocketdynamo.data.db.toDomain
import com.pocketdynamo.data.db.toEntity
import com.pocketdynamo.domain.model.MockScore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MockScoreRepository(private val dao: MockScoreDao) {
    fun getAll(): Flow<List<MockScore>> = dao.getAll().map { list -> list.map { it.toDomain() } }
    suspend fun insert(score: MockScore) = dao.insert(score.toEntity())
    suspend fun delete(score: MockScore) = dao.delete(score.toEntity())
}
