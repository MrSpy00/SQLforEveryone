package com.aegissoft.sqlforeveryone.data

import android.content.Context
import com.aegissoft.sqlforeveryone.data.curriculum.CurriculumLessonsData
import com.aegissoft.sqlforeveryone.data.curriculum.CurriculumLessonsDataEn
import com.aegissoft.sqlforeveryone.data.curriculum.CurriculumPracticeData
import com.aegissoft.sqlforeveryone.data.curriculum.CurriculumPracticeDataEn
import com.aegissoft.sqlforeveryone.data.curriculum.LessonItem
import com.aegissoft.sqlforeveryone.data.curriculum.SqlChallenge
import com.aegissoft.sqlforeveryone.data.curriculum.TopicQuiz
import com.aegissoft.sqlforeveryone.data.local.AppMetaDao
import com.aegissoft.sqlforeveryone.data.local.AppMetaDatabase
import com.aegissoft.sqlforeveryone.data.local.CompletedLessonEntity
import com.aegissoft.sqlforeveryone.data.local.GeneratedDatabaseEntity
import com.aegissoft.sqlforeveryone.data.local.QueryHistoryEntity
import com.aegissoft.sqlforeveryone.data.local.QuizAttemptEntity
import com.aegissoft.sqlforeveryone.data.local.SettingsDataStore
import com.aegissoft.sqlforeveryone.data.local.SolvedChallengeEntity
import com.aegissoft.sqlforeveryone.data.local.ThemeMode
import com.aegissoft.sqlforeveryone.data.local.UserSettings
import com.aegissoft.sqlforeveryone.engine.AutoDatabaseGenerator
import com.aegissoft.sqlforeveryone.engine.AutoDbGenerationConfig
import com.aegissoft.sqlforeveryone.engine.ChallengeVerificationResult
import com.aegissoft.sqlforeveryone.engine.GeneratedColumnSpec
import com.aegissoft.sqlforeveryone.engine.GeneratedDatabaseResult
import com.aegissoft.sqlforeveryone.engine.GeneratorDomain
import com.aegissoft.sqlforeveryone.engine.SqlExecutionResult
import com.aegissoft.sqlforeveryone.engine.SqlSandboxEngine
import com.aegissoft.sqlforeveryone.engine.TableSchemaInfo
import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.Language
import com.aegissoft.sqlforeveryone.i18n.stringsFor
import kotlinx.coroutines.flow.Flow

/**
 * Unified repository coordinating:
 * - Isolated Room metadata storage (progress, quiz history, query log, generated DB catalog)
 * - Jetpack DataStore preferences
 * - Isolated real SQLite Sandbox Engine
 * - Automatic SQLite Database Generator
 * - Turkish DBMS Curriculum, Quizzes, and Verified SQL Challenges
 */
class AppRepository(context: Context) {

    private val appContext = context.applicationContext
    private val metaDao: AppMetaDao = AppMetaDatabase.getInstance(appContext).metaDao()
    private val settingsStore = SettingsDataStore(appContext)
    val sandboxEngine = SqlSandboxEngine(appContext)
    val autoDbGenerator = AutoDatabaseGenerator(sandboxEngine)

    fun lessonsFor(language: Language): List<LessonItem> = when (language) {
        Language.TURKISH -> CurriculumLessonsData.lessons
        Language.ENGLISH -> CurriculumLessonsDataEn.lessons
    }

    fun quizzesFor(language: Language): List<TopicQuiz> = when (language) {
        Language.TURKISH -> CurriculumPracticeData.quizzes
        Language.ENGLISH -> CurriculumPracticeDataEn.quizzes
    }

    fun challengesFor(language: Language): List<SqlChallenge> = when (language) {
        Language.TURKISH -> CurriculumPracticeData.challenges
        Language.ENGLISH -> CurriculumPracticeDataEn.challenges
    }

    val settingsFlow: Flow<UserSettings> = settingsStore.settingsFlow
    val completedLessonsFlow: Flow<List<CompletedLessonEntity>> = metaDao.observeCompletedLessons()
    val quizAttemptsFlow: Flow<List<QuizAttemptEntity>> = metaDao.observeQuizAttempts()
    val solvedChallengesFlow: Flow<List<SolvedChallengeEntity>> = metaDao.observeSolvedChallenges()
    val generatedDatabasesFlow: Flow<List<GeneratedDatabaseEntity>> = metaDao.observeGeneratedDatabases()
    val queryHistoryFlow: Flow<List<QueryHistoryEntity>> = metaDao.observeQueryHistory()

    suspend fun toggleLessonCompletion(lessonId: String, currentlyCompleted: Boolean) {
        if (currentlyCompleted) {
            metaDao.unmarkLessonCompleted(lessonId)
        } else {
            metaDao.markLessonCompleted(CompletedLessonEntity(lessonId = lessonId))
        }
    }

    suspend fun markLessonCompleted(lessonId: String) {
        metaDao.markLessonCompleted(CompletedLessonEntity(lessonId = lessonId))
    }

    suspend fun recordQuizAttempt(quizId: String, score: Int, total: Int) {
        metaDao.insertQuizAttempt(
            QuizAttemptEntity(
                quizId = quizId,
                score = score,
                totalQuestions = total
            )
        )
    }

    suspend fun verifyAndRecordChallenge(
        challenge: SqlChallenge,
        userSql: String,
        strings: AppStrings = stringsFor(Language.TURKISH)
    ): ChallengeVerificationResult {
        val result = sandboxEngine.verifyChallengeQuery(
            userSql = userSql,
            referenceSql = challenge.referenceSql,
            orderSensitive = challenge.orderSensitive,
            strings = strings
        )
        if (result.passed) {
            metaDao.markChallengeSolved(
                SolvedChallengeEntity(
                    challengeId = challenge.id,
                    userSql = userSql.trim()
                )
            )
        }
        return result
    }

    suspend fun executeSandboxSql(
        sql: String,
        maxRows: Int,
        safeMode: Boolean,
        strings: AppStrings = stringsFor(Language.TURKISH),
        bypassConfirmation: Boolean = false
    ): SqlExecutionResult {
        val result = sandboxEngine.executeSql(
            rawSql = sql,
            maxRows = maxRows,
            safeModeEnabled = safeMode,
            strings = strings,
            bypassConfirmation = bypassConfirmation
        )
        when (result) {
            is SqlExecutionResult.QueryResult -> {
                metaDao.insertQueryHistory(
                    QueryHistoryEntity(
                        sqlText = sql.trim(),
                        succeeded = true,
                        summary = strings.studioRowsColumns(result.totalReturnedRows, result.columns.size),
                        executionMs = result.executionTimeMs
                    )
                )
            }
            is SqlExecutionResult.CommandResult -> {
                metaDao.insertQueryHistory(
                    QueryHistoryEntity(
                        sqlText = sql.trim(),
                        succeeded = true,
                        summary = result.message,
                        executionMs = result.executionTimeMs
                    )
                )
            }
            is SqlExecutionResult.ErrorResult -> {
                metaDao.insertQueryHistory(
                    QueryHistoryEntity(
                        sqlText = sql.trim(),
                        succeeded = false,
                        summary = result.title,
                        executionMs = 0L
                    )
                )
            }
            is SqlExecutionResult.ConfirmationRequired -> Unit
        }
        return result
    }

    suspend fun loadSandboxTables(): List<TableSchemaInfo> {
        val tables = sandboxEngine.getAllTables()
        val existingNames = tables.map { it.name.lowercase(java.util.Locale.US) }.toSet()
        val trackedNames = metaDao.getAllGeneratedTableNames()
        trackedNames.forEach { tracked ->
            if (tracked.lowercase(java.util.Locale.US) !in existingNames) {
                metaDao.deleteGeneratedDatabase(tracked)
            }
        }
        return tables
    }

    fun buildGeneratorDefaultColumns(
        domain: GeneratorDomain,
        numericCount: Int,
        textCount: Int,
        language: Language = Language.TURKISH
    ): List<GeneratedColumnSpec> = autoDbGenerator.buildDefaultColumns(domain, numericCount, textCount, language)

    suspend fun generateAutomaticDatabase(
        config: AutoDbGenerationConfig,
        strings: AppStrings = stringsFor(Language.TURKISH)
    ): Result<GeneratedDatabaseResult> {
        val outcome = autoDbGenerator.generateDatabase(config, strings)
        outcome.onSuccess { generated ->
            metaDao.upsertGeneratedDatabase(
                GeneratedDatabaseEntity(
                    tableName = generated.tableName,
                    domainKey = generated.domain.name,
                    numericCount = generated.numericCount,
                    textCount = generated.textCount,
                    rowCount = generated.rowCount,
                    createSql = generated.createTableSql
                )
            )
        }
        return outcome
    }

    suspend fun deleteGeneratedDatabase(tableName: String): Boolean {
        val dropped = sandboxEngine.dropTable(tableName)
        if (dropped) {
            metaDao.deleteGeneratedDatabase(tableName)
        }
        return dropped
    }

    suspend fun resetSandboxWorkspace() {
        sandboxEngine.resetSandbox()
        metaDao.clearGeneratedDatabases()
        metaDao.clearQueryHistory()
    }

    suspend fun resetLearningProgress() {
        metaDao.clearCompletedLessons()
        metaDao.clearQuizAttempts()
        metaDao.clearSolvedChallenges()
    }

    suspend fun clearQueryHistory() = metaDao.clearQueryHistory()

    fun close() {
        sandboxEngine.close()
    }

    // Settings updates
    suspend fun setThemeMode(mode: ThemeMode) = settingsStore.setThemeMode(mode)
    suspend fun setLanguage(language: Language) = settingsStore.setLanguage(language)
    suspend fun setEditorFontSize(sizeSp: Int) = settingsStore.setEditorFontSize(sizeSp)
    suspend fun setSyntaxHighlighting(enabled: Boolean) = settingsStore.setSyntaxHighlighting(enabled)
    suspend fun setShowLineNumbers(enabled: Boolean) = settingsStore.setShowLineNumbers(enabled)
    suspend fun setReducedMotion(enabled: Boolean) = settingsStore.setReducedMotion(enabled)
    suspend fun setHapticFeedback(enabled: Boolean) = settingsStore.setHapticFeedback(enabled)
    suspend fun setMaxResultRows(rows: Int) = settingsStore.setMaxResultRows(rows)
    suspend fun setSafeQueryGuard(enabled: Boolean) = settingsStore.setSafeQueryGuard(enabled)
}
