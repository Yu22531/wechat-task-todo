package com.example.grouptasktodo

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "task")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val rawText: String,
    val source: Int,              // 0 = 个人微信, 1 = 企业微信
    val sourceGroup: String,
    val sender: String?,
    val deadline: Long?,
    val deadlineText: String?,
    val remindAt: Long?,
    val status: Int = 0,          // 0 待办, 1 完成, 2 忽略
    val confidence: Float = 0f,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface TaskDao {
    @Query("SELECT * FROM task WHERE status = 0 ORDER BY deadline IS NULL, deadline ASC, createdAt DESC")
    fun observeOpenTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM task WHERE status = 0 AND remindAt IS NOT NULL")
    suspend fun allWithReminder(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(task: TaskEntity)

    @Query("UPDATE task SET status = :status WHERE id = :id")
    suspend fun setStatus(id: String, status: Int)
}

@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "task.db")
                    .build()
                    .also { instance = it }
            }
    }
}

data class ParsedTask(
    val title: String,
    val deadline: Long?,
    val deadlineText: String?,
    val confidence: Float
)
