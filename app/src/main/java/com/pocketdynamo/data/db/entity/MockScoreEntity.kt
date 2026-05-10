package com.pocketdynamo.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mock_scores")
data class MockScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val varc: Int,
    val dilr: Int,
    val qa: Int,
    val notes: String
)
