package com.aegissoft.sqlforeveryone.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aegissoft.sqlforeveryone.data.AppRepository
import com.aegissoft.sqlforeveryone.data.curriculum.LessonCategory
import com.aegissoft.sqlforeveryone.data.curriculum.LessonItem
import com.aegissoft.sqlforeveryone.data.curriculum.SqlChallenge
import com.aegissoft.sqlforeveryone.data.curriculum.TopicQuiz
import com.aegissoft.sqlforeveryone.data.local.GeneratedDatabaseEntity
import com.aegissoft.sqlforeveryone.data.local.QueryHistoryEntity
import com.aegissoft.sqlforeveryone.data.local.QuizAttemptEntity
import com.aegissoft.sqlforeveryone.data.local.ThemeMode
import com.aegissoft.sqlforeveryone.data.local.UserSettings
import com.aegissoft.sqlforeveryone.engine.AutoDbGenerationConfig
import com.aegissoft.sqlforeveryone.engine.ChallengeVerificationResult
import com.aegissoft.sqlforeveryone.engine.GeneratedColumnSpec
import com.aegissoft.sqlforeveryone.engine.GeneratedDatabaseResult
import com.aegissoft.sqlforeveryone.engine.GeneratorDomain
import com.aegissoft.sqlforeveryone.engine.SqlColumnType
import com.aegissoft.sqlforeveryone.engine.SqlExecutionResult
import com.aegissoft.sqlforeveryone.engine.SqlSecurityGuard
import com.aegissoft.sqlforeveryone.engine.TableSchemaInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    ACADEMY("Akademi"),
    GENERATOR("Üreteç"),
    STUDIO("SQL"),
    PRACTICE("Test"),
    SETTINGS("Ayarlar")
}

data class GeneratorUiState(
    val domain: GeneratorDomain = GeneratorDomain.UNIVERSITE,
    val tableName: String = "akademi_tablo",
    val numericCount: Int = 3,
    val textCount: Int = 3,
    val rowCount: Int = 15,
    val columns: List<GeneratedColumnSpec> = emptyList(),
    val isGenerating: Boolean = false,
    val validationError: String? = null,
    val lastResult: GeneratedDatabaseResult? = null
)

data class StudioUiState(
    val sqlText: String = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler\nORDER BY not_ortalamasi DESC;",
    val isExecuting: Boolean = false,
    val executionResult: SqlExecutionResult? = null,
    val pendingConfirmationWarning: String? = null,
    val tables: List<TableSchemaInfo> = emptyList()
)

data class ChallengeSessionState(
    val challengeId: String? = null,
    val userSql: String = "",
    val isVerifying: Boolean = false,
    val verificationResult: ChallengeVerificationResult? = null,
    val showHint: Boolean = false,
    val showSolution: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)

    val lessons: List<LessonItem> = repository.lessons
    val quizzes: List<TopicQuiz> = repository.quizzes
    val challenges: List<SqlChallenge> = repository.challenges

    val settings: StateFlow<UserSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    )

    val completedLessonIds: StateFlow<Set<String>> = repository.completedLessonsFlow
        .map { list -> list.map { it.lessonId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = repository.quizAttemptsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val solvedChallengeIds: StateFlow<Set<String>> = repository.solvedChallengesFlow
        .map { list -> list.map { it.challengeId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val generatedDatabases: StateFlow<List<GeneratedDatabaseEntity>> = repository.generatedDatabasesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val queryHistory: StateFlow<List<QueryHistoryEntity>> = repository.queryHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentTab = MutableStateFlow(AppTab.ACADEMY)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _selectedLessonCategory = MutableStateFlow(LessonCategory.ALL)
    val selectedLessonCategory: StateFlow<LessonCategory> = _selectedLessonCategory.asStateFlow()

    private val _lessonSearchQuery = MutableStateFlow("")
    val lessonSearchQuery: StateFlow<String> = _lessonSearchQuery.asStateFlow()

    private val _activeLessonId = MutableStateFlow<String?>(null)
    val activeLessonId: StateFlow<String?> = _activeLessonId.asStateFlow()

    private val _activeQuizId = MutableStateFlow<String?>(null)
    val activeQuizId: StateFlow<String?> = _activeQuizId.asStateFlow()

    private val _challengeState = MutableStateFlow(ChallengeSessionState())
    val challengeState: StateFlow<ChallengeSessionState> = _challengeState.asStateFlow()

    private val _studioState = MutableStateFlow(StudioUiState())
    val studioState: StateFlow<StudioUiState> = _studioState.asStateFlow()

    private val _generatorState = MutableStateFlow(GeneratorUiState())
    val generatorState: StateFlow<GeneratorUiState> = _generatorState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        val defaultCols = repository.buildGeneratorDefaultColumns(
            domain = GeneratorDomain.UNIVERSITE,
            numericCount = 3,
            textCount = 3
        )
        _generatorState.update { it.copy(columns = defaultCols) }
        refreshSandboxTables()
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
        if (tab == AppTab.STUDIO || tab == AppTab.GENERATOR) {
            refreshSandboxTables()
        }
    }

    fun setLessonCategory(category: LessonCategory) {
        _selectedLessonCategory.value = category
    }

    fun setLessonSearchQuery(query: String) {
        _lessonSearchQuery.value = query
    }

    fun openLesson(lessonId: String) {
        _activeLessonId.value = lessonId
    }

    fun closeLesson() {
        _activeLessonId.value = null
    }

    fun toggleLessonCompleted(lessonId: String) {
        val currentlyCompleted = lessonId in completedLessonIds.value
        viewModelScope.launch {
            repository.toggleLessonCompletion(lessonId, currentlyCompleted)
            emitMessage(
                if (currentlyCompleted) "Ders tamamlandı işareti kaldırıldı."
                else "Ders tamamlandı olarak kaydedildi."
            )
        }
    }

    fun openQuiz(quizId: String) {
        _activeQuizId.value = quizId
    }

    fun closeQuiz() {
        _activeQuizId.value = null
    }

    fun recordQuizCompletion(quizId: String, score: Int, total: Int) {
        viewModelScope.launch {
            repository.recordQuizAttempt(quizId, score, total)
        }
    }

    fun openChallenge(challenge: SqlChallenge) {
        _challengeState.value = ChallengeSessionState(
            challengeId = challenge.id,
            userSql = challenge.starterSql
        )
    }

    fun closeChallenge() {
        _challengeState.value = ChallengeSessionState()
    }

    fun updateChallengeSql(sql: String) {
        _challengeState.update { it.copy(userSql = sql) }
    }

    fun toggleChallengeHint() {
        _challengeState.update { it.copy(showHint = !it.showHint) }
    }

    fun revealChallengeSolution() {
        _challengeState.update { it.copy(showSolution = true) }
    }

    fun applyChallengeReferenceSql(referenceSql: String) {
        _challengeState.update { it.copy(userSql = referenceSql) }
    }

    fun verifyActiveChallenge() {
        val id = _challengeState.value.challengeId ?: return
        val challenge = challenges.find { it.id == id } ?: return
        val sql = _challengeState.value.userSql
        viewModelScope.launch {
            _challengeState.update { it.copy(isVerifying = true) }
            val result = repository.verifyAndRecordChallenge(challenge, sql)
            _challengeState.update {
                it.copy(
                    isVerifying = false,
                    verificationResult = result
                )
            }
            if (result.passed) {
                emitMessage("Görev başarıyla doğrulandı ve tamamlandı.")
            }
        }
    }

    // --- Live SQL Studio ---

    fun updateStudioSql(sql: String) {
        _studioState.update { it.copy(sqlText = sql) }
    }

    fun appendStudioToken(token: String) {
        _studioState.update { current ->
            val prefix = if (current.sqlText.isNotEmpty() && !current.sqlText.last().isWhitespace()) " " else ""
            current.copy(sqlText = current.sqlText + prefix + token)
        }
    }

    fun openSqlInStudio(sql: String, autoExecute: Boolean = true) {
        _activeLessonId.value = null
        _activeQuizId.value = null
        _challengeState.value = ChallengeSessionState()
        _studioState.update { it.copy(sqlText = sql, pendingConfirmationWarning = null) }
        _currentTab.value = AppTab.STUDIO
        if (autoExecute) {
            executeStudioQuery()
        }
    }

    fun executeStudioQuery(bypassConfirmation: Boolean = false) {
        val sql = _studioState.value.sqlText
        val currentSettings = settings.value
        viewModelScope.launch {
            _studioState.update {
                it.copy(
                    isExecuting = true,
                    pendingConfirmationWarning = null
                )
            }
            val result = repository.executeSandboxSql(
                sql = sql,
                maxRows = currentSettings.maxResultRows,
                safeMode = currentSettings.safeQueryGuard,
                bypassConfirmation = bypassConfirmation
            )
            when (result) {
                is SqlExecutionResult.ConfirmationRequired -> {
                    _studioState.update {
                        it.copy(
                            isExecuting = false,
                            pendingConfirmationWarning = result.warning
                        )
                    }
                }
                else -> {
                    _studioState.update {
                        it.copy(
                            isExecuting = false,
                            executionResult = result
                        )
                    }
                    refreshSandboxTables()
                }
            }
        }
    }

    fun dismissStudioConfirmation() {
        _studioState.update { it.copy(pendingConfirmationWarning = null) }
    }

    fun refreshSandboxTables() {
        viewModelScope.launch {
            val tables = repository.loadSandboxTables()
            _studioState.update { it.copy(tables = tables) }
        }
    }

    fun clearQueryHistory() {
        viewModelScope.launch {
            repository.clearQueryHistory()
            emitMessage("Sorgu geçmişi temizlendi.")
        }
    }

    // --- Auto Database Generator ---

    fun selectGeneratorDomain(domain: GeneratorDomain) {
        val current = _generatorState.value
        val newCols = repository.buildGeneratorDefaultColumns(
            domain = domain,
            numericCount = current.numericCount,
            textCount = current.textCount
        )
        _generatorState.update {
            it.copy(
                domain = domain,
                tableName = domain.defaultTablePrefix,
                columns = newCols,
                validationError = null
            )
        }
    }

    fun updateGeneratorTableName(name: String) {
        _generatorState.update { it.copy(tableName = name, validationError = null) }
    }

    fun updateGeneratorNumericCount(count: Int) {
        val clamped = count.coerceIn(0, 12)
        val current = _generatorState.value
        val newCols = repository.buildGeneratorDefaultColumns(
            domain = current.domain,
            numericCount = clamped,
            textCount = current.textCount
        )
        _generatorState.update {
            it.copy(
                numericCount = clamped,
                columns = newCols,
                validationError = null
            )
        }
    }

    fun updateGeneratorTextCount(count: Int) {
        val clamped = count.coerceIn(0, 12)
        val current = _generatorState.value
        val newCols = repository.buildGeneratorDefaultColumns(
            domain = current.domain,
            numericCount = current.numericCount,
            textCount = clamped
        )
        _generatorState.update {
            it.copy(
                textCount = clamped,
                columns = newCols,
                validationError = null
            )
        }
    }

    fun updateGeneratorRowCount(rows: Int) {
        _generatorState.update { it.copy(rowCount = rows.coerceIn(5, 100), validationError = null) }
    }

    fun updateGeneratorColumnName(index: Int, newName: String) {
        _generatorState.update { state ->
            val updated = state.columns.toMutableList()
            if (index in updated.indices) {
                updated[index] = updated[index].copy(name = newName)
            }
            state.copy(columns = updated, validationError = null)
        }
    }

    fun toggleGeneratorNumericType(index: Int) {
        _generatorState.update { state ->
            val updated = state.columns.toMutableList()
            if (index in updated.indices && updated[index].type.isNumeric) {
                val nextType = if (updated[index].type == SqlColumnType.INTEGER) {
                    SqlColumnType.REAL
                } else {
                    SqlColumnType.INTEGER
                }
                updated[index] = updated[index].copy(type = nextType)
            }
            state.copy(columns = updated)
        }
    }

    fun generateDatabaseNow() {
        val state = _generatorState.value
        val sanitizedTable = SqlSecurityGuard.sanitizeToIdentifier(
            input = state.tableName,
            fallback = state.domain.defaultTablePrefix
        )
        val config = AutoDbGenerationConfig(
            tableName = state.tableName.trim().ifEmpty { sanitizedTable },
            numericColumnCount = state.numericCount,
            textColumnCount = state.textCount,
            rowCount = state.rowCount,
            domain = state.domain,
            columns = state.columns,
            replaceExisting = true
        )

        viewModelScope.launch {
            _generatorState.update { it.copy(isGenerating = true, validationError = null) }
            val result = repository.generateAutomaticDatabase(config)
            result.fold(
                onSuccess = { generated ->
                    _generatorState.update {
                        it.copy(
                            isGenerating = false,
                            lastResult = generated,
                            validationError = null
                        )
                    }
                    refreshSandboxTables()
                    emitMessage("'${generated.tableName}' tablosu ${generated.rowCount} örnek kayıt ile oluşturuldu.")
                },
                onFailure = { err ->
                    _generatorState.update {
                        it.copy(
                            isGenerating = false,
                            validationError = err.message ?: "Veritabanı oluşturulamadı."
                        )
                    }
                }
            )
        }
    }

    fun deleteGeneratedDatabase(tableName: String) {
        viewModelScope.launch {
            val deleted = repository.deleteGeneratedDatabase(tableName)
            if (deleted) {
                _generatorState.update { state ->
                    if (state.lastResult?.tableName == tableName) state.copy(lastResult = null)
                    else state
                }
                refreshSandboxTables()
                emitMessage("'$tableName' tablosu sandbox alanından kaldırıldı.")
            }
        }
    }

    // --- Settings & Resets ---

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setEditorFontSize(sizeSp: Int) = viewModelScope.launch { repository.setEditorFontSize(sizeSp) }
    fun setSyntaxHighlighting(enabled: Boolean) = viewModelScope.launch { repository.setSyntaxHighlighting(enabled) }
    fun setShowLineNumbers(enabled: Boolean) = viewModelScope.launch { repository.setShowLineNumbers(enabled) }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch { repository.setReducedMotion(enabled) }
    fun setHapticFeedback(enabled: Boolean) = viewModelScope.launch { repository.setHapticFeedback(enabled) }
    fun setMaxResultRows(rows: Int) = viewModelScope.launch { repository.setMaxResultRows(rows) }
    fun setSafeQueryGuard(enabled: Boolean) = viewModelScope.launch { repository.setSafeQueryGuard(enabled) }

    fun resetSandboxDatabase() {
        viewModelScope.launch {
            repository.resetSandboxWorkspace()
            _generatorState.update { it.copy(lastResult = null) }
            _studioState.update { it.copy(executionResult = null) }
            refreshSandboxTables()
            emitMessage("SQLite çalışma alanı fabrika örnek tablolarıyla sıfırlandı.")
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetLearningProgress()
            emitMessage("Ders, sınav ve görev ilerlemesi sıfırlandı.")
        }
    }

    fun emitMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun consumeSnackbarMessage() {
        _snackbarMessage.value = null
    }
}
