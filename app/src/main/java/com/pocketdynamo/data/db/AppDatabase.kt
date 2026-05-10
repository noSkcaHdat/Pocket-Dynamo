package com.pocketdynamo.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pocketdynamo.data.db.dao.MockScoreDao
import com.pocketdynamo.data.db.dao.ReminderDao
import com.pocketdynamo.data.db.dao.TaskDao
import com.pocketdynamo.data.db.entity.MockScoreEntity
import com.pocketdynamo.data.db.entity.ReminderEntity
import com.pocketdynamo.data.db.entity.TaskEntity

@Database(
    entities = [ReminderEntity::class, TaskEntity::class, MockScoreEntity::class],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    abstract fun taskDao(): TaskDao
    abstract fun mockScoreDao(): MockScoreDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS mock_scores (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        date TEXT NOT NULL,
                        varc INTEGER NOT NULL,
                        dilr INTEGER NOT NULL,
                        qa INTEGER NOT NULL,
                        notes TEXT NOT NULL
                    )"""
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN dueTime TEXT")
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, "pocketdynamo.db")
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
