package com.aegissoft.sqlforeveryone.data.local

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

@Entity(tableName = "completed_lessons")
data class CompletedLessonEntity(
    @PrimaryKey val lessonId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizId: String,
    val score: Int,
    val totalQuestions: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "solved_challenges")
data class SolvedChallengeEntity(
    @PrimaryKey val challengeId: String,
    val userSql: String,
    val solvedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "generated_databases")
data class GeneratedDatabaseEntity(
    @PrimaryKey val tableName: String,
    val domainKey: String,
    val numericCount: Int,
    val textCount: Int,
    val rowCount: Int,
    val createSql: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "query_history")
data class QueryHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sqlText: String,
    val succeeded: Boolean,
    val summary: String,
    val executionMs: Long,
    val executedAt: Long = System.currentTimeMillis()
)

@Dao
interface AppMetaDao {
    @Query("SELECT * FROM completed_lessons ORDER BY completedAt DESC")
    fun observeCompletedLessons(): Flow<List<CompletedLessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markLessonCompleted(entity: CompletedLessonEntity)

    @Query("DELETE FROM completed_lessons WHERE lessonId = :lessonId")
    suspend fun unmarkLessonCompleted(lessonId: String)

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAt DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(entity: QuizAttemptEntity)

    @Query("SELECT * FROM solved_challenges ORDER BY solvedAt DESC")
    fun observeSolvedChallenges(): Flow<List<SolvedChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markChallengeSolved(entity: SolvedChallengeEntity)

    @Query("SELECT * FROM generated_databases ORDER BY createdAt DESC")
    fun observeGeneratedDatabases(): Flow<List<GeneratedDatabaseEntity>>

    @Query("SELECT tableName FROM generated_databases")
    suspend fun getAllGeneratedTableNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGeneratedDatabase(entity: GeneratedDatabaseEntity)

    @Query("DELETE FROM generated_databases WHERE tableName = :tableName")
    suspend fun deleteGeneratedDatabase(tableName: String)

    @Query("DELETE FROM generated_databases")
    suspend fun clearGeneratedDatabases()

    @Query("SELECT * FROM query_history ORDER BY executedAt DESC LIMIT 30")
    fun observeQueryHistory(): Flow<List<QueryHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueryHistory(entity: QueryHistoryEntity)

    @Query("DELETE FROM query_history")
    suspend fun clearQueryHistory()

    @Query("DELETE FROM completed_lessons")
    suspend fun clearCompletedLessons()

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearQuizAttempts()

    @Query("DELETE FROM solved_challenges")
    suspend fun clearSolvedChallenges()
}

@Database(
    entities = [
        CompletedLessonEntity::class,
        QuizAttemptEntity::class,
        SolvedChallengeEntity::class,
        GeneratedDatabaseEntity::class,
        QueryHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppMetaDatabase : RoomDatabase() {
    abstract fun metaDao(): AppMetaDao

    companion object {
        private const val META_DB_NAME = "sqlforeveryone_meta.db"

        @Volatile
        private var INSTANCE: AppMetaDatabase? = null

        fun getInstance(context: Context): AppMetaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppMetaDatabase::class.java,
                    META_DB_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
