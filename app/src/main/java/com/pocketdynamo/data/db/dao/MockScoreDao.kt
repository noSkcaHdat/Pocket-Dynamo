package com.pocketdynamo.data.db.dao

import androidx.room.*
import com.pocketdynamo.data.db.entity.MockScoreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MockScoreDao {
    @Query("SELECT * FROM mock_scores ORDER BY date DESC, id DESC")
    fun getAll(): Flow<List<MockScoreEntity>>

    @Insert
    suspend fun insert(score: MockScoreEntity)

    @Delete
    suspend fun delete(score: MockScoreEntity)
}
