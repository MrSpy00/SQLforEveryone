package com.aegissoft.sqlforeveryone.viewmodel

import android.app.Application
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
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
import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.Language
import com.aegissoft.sqlforeveryone.i18n.TrStrings
import com.aegissoft.sqlforeveryone.i18n.stringsFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    ACADEMY,
    GENERATOR,
    STUDIO,
    PRACTICE,
    SETTINGS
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
    val sqlValue: TextFieldValue = TextFieldValue(
        text = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler\nORDER BY not_ortalamasi DESC;",
        selection = TextRange(80)
    ),
    val isExecuting: Boolean = false,
    val executionResult: SqlExecutionResult? = null,
    val pendingConfirmationWarning: String? = null,
    val tables: List<TableSchemaInfo> = emptyList()
) {
    val sqlText: String get() = sqlValue.text
}

data class QuizSessionState(
    val quizId: String? = null,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false
)

data class ChallengeSessionState(
    val challengeId: String? = null,
    val userSqlValue: TextFieldValue = TextFieldValue(""),
    val isVerifying: Boolean = false,
    val verificationResult: ChallengeVerificationResult? = null,
    val showHint: Boolean = false,
    val showSolution: Boolean = false
) {
    val userSql: String get() = userSqlValue.text
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)

    private val _language = MutableStateFlow(Language.TURKISH)
    val language: StateFlow<Language> = _language.asStateFlow()

    val lessons: StateFlow<List<LessonItem>> = _language
        .map { repository.lessonsFor(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, repository.lessonsFor(Language.TURKISH))

    val quizzes: StateFlow<List<TopicQuiz>> = _language
        .map { repository.quizzesFor(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, repository.quizzesFor(Language.TURKISH))

    val challenges: StateFlow<List<SqlChallenge>> = _language
        .map { repository.challengesFor(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, repository.challengesFor(Language.TURKISH))

    private val _strings = MutableStateFlow<AppStrings>(TrStrings)
    val strings: StateFlow<AppStrings> = _strings.asStateFlow()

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

    private val _practiceSection = MutableStateFlow(0)
    val practiceSection: StateFlow<Int> = _practiceSection.asStateFlow()

    private val _quizSession = MutableStateFlow(QuizSessionState())
    val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

    private val _challengeState = MutableStateFlow(ChallengeSessionState())
    val challengeState: StateFlow<ChallengeSessionState> = _challengeState.asStateFlow()

    private val _studioState = MutableStateFlow(StudioUiState())
    val studioState: StateFlow<StudioUiState> = _studioState.asStateFlow()

    private val _generatorState = MutableStateFlow(GeneratorUiState())
    val generatorState: StateFlow<GeneratorUiState> = _generatorState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.settingsFlow.collect { s ->
                val oldLang = _language.value
                if (oldLang != s.language) {
                    _language.value = s.language
                    _strings.value = stringsFor(s.language)
                    // Only refresh column names that still match the previous language's default template
                    // so user-customized column names survive language changes.
                    _generatorState.update { state ->
                        val oldDefaults = repository.buildGeneratorDefaultColumns(
                            domain = state.domain,
                            numericCount = state.numericCount,
                            textCount = state.textCount,
                            language = oldLang
                        )
                        val newDefaults = repository.buildGeneratorDefaultColumns(
                            domain = state.domain,
                            numericCount = state.numericCount,
                            textCount = state.textCount,
                            language = s.language
                        )
                        val mergedColumns = if (state.columns.size == newDefaults.size && oldDefaults.size == newDefaults.size) {
                            state.columns.mapIndexed { idx, existing ->
                                if (existing.name == oldDefaults[idx].name) {
                                    existing.copy(name = newDefaults[idx].name)
                                } else {
                                    existing
                                }
                            }
                        } else {
                            newDefaults
                        }
                        state.copy(columns = mergedColumns)
                    }
                }
            }
        }
        val defaultCols = repository.buildGeneratorDefaultColumns(
            domain = GeneratorDomain.UNIVERSITE,
            numericCount = 3,
            textCount = 3
        )
        _generatorState.update { it.copy(columns = defaultCols) }
        refreshSandboxTables()
    }

    fun selectTab(tab: AppTab) {
        if (_currentTab.value != tab) {
            _currentTab.value = tab
        }
        if (tab == AppTab.STUDIO || tab == AppTab.GENERATOR || tab == AppTab.ACADEMY) {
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
                if (currentlyCompleted) _strings.value.msgLessonUnmarked
                else _strings.value.msgLessonMarked
            )
        }
    }

    fun setPracticeSection(section: Int) {
        _practiceSection.value = section.coerceIn(0, 1)
    }

    fun openQuiz(quizId: String) {
        _quizSession.value = QuizSessionState(quizId = quizId)
    }

    fun closeQuiz() {
        _quizSession.value = QuizSessionState()
    }

    fun selectQuizOption(optionIndex: Int, correctIndex: Int) {
        _quizSession.update { state ->
            if (state.selectedOption != null) state
            else state.copy(
                selectedOption = optionIndex,
                score = if (optionIndex == correctIndex) state.score + 1 else state.score
            )
        }
    }

    fun advanceQuizQuestion(totalQuestions: Int) {
        val current = _quizSession.value
        val quizId = current.quizId ?: return
        if (current.currentIndex + 1 < totalQuestions) {
            _quizSession.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOption = null
                )
            }
        } else if (!current.finished) {
            _quizSession.update { it.copy(finished = true) }
            viewModelScope.launch {
                repository.recordQuizAttempt(quizId, current.score, totalQuestions)
            }
        }
    }

    fun retakeQuiz() {
        _quizSession.update { state ->
            QuizSessionState(quizId = state.quizId)
        }
    }

    fun openChallenge(challenge: SqlChallenge) {
        _challengeState.value = ChallengeSessionState(
            challengeId = challenge.id,
            userSqlValue = TextFieldValue(
                text = challenge.starterSql,
                selection = TextRange(challenge.starterSql.length)
            )
        )
    }

    fun closeChallenge() {
        _challengeState.value = ChallengeSessionState()
    }

    fun updateChallengeSql(value: TextFieldValue) {
        _challengeState.update { it.copy(userSqlValue = value) }
    }

    fun appendChallengeToken(token: String) {
        _challengeState.update { current ->
            current.copy(userSqlValue = insertTokenAtSelection(current.userSqlValue, token))
        }
    }

    fun toggleChallengeHint() {
        _challengeState.update { it.copy(showHint = !it.showHint) }
    }

    fun revealChallengeSolution() {
        _challengeState.update { it.copy(showSolution = true) }
    }

    fun applyChallengeReferenceSql(referenceSql: String) {
        _challengeState.update {
            it.copy(
                userSqlValue = TextFieldValue(
                    text = referenceSql,
                    selection = TextRange(referenceSql.length)
                )
            )
        }
    }

    fun verifyActiveChallenge() {
        val id = _challengeState.value.challengeId ?: return
        val challenge = challenges.value.find { it.id == id } ?: return
        val sql = _challengeState.value.userSql
        viewModelScope.launch {
            _challengeState.update { it.copy(isVerifying = true) }
            val result = repository.verifyAndRecordChallenge(challenge, sql, _strings.value)
            _challengeState.update {
                it.copy(
                    isVerifying = false,
                    verificationResult = result
                )
            }
            if (result.passed) {
                emitMessage(_strings.value.msgChallengeVerified)
            }
        }
    }

    // --- Live SQL Studio ---

    fun updateStudioSql(value: TextFieldValue) {
        _studioState.update { it.copy(sqlValue = value) }
    }

    fun setStudioSqlText(sql: String) {
        _studioState.update {
            it.copy(
                sqlValue = TextFieldValue(
                    text = sql,
                    selection = TextRange(sql.length)
                )
            )
        }
    }

    fun appendStudioToken(token: String) {
        _studioState.update { current ->
            current.copy(sqlValue = insertTokenAtSelection(current.sqlValue, token))
        }
    }

    fun openSqlInStudio(sql: String, autoExecute: Boolean = true) {
        _activeLessonId.value = null
        _quizSession.value = QuizSessionState()
        _challengeState.value = ChallengeSessionState()
        _studioState.update {
            it.copy(
                sqlValue = TextFieldValue(
                    text = sql,
                    selection = TextRange(sql.length)
                ),
                pendingConfirmationWarning = null
            )
        }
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
                strings = _strings.value,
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
            emitMessage(_strings.value.msgHistoryCleared)
        }
    }

    // --- Auto Database Generator ---

    fun selectGeneratorDomain(domain: GeneratorDomain) {
        val current = _generatorState.value
        val newCols = repository.buildGeneratorDefaultColumns(
            domain = domain,
            numericCount = current.numericCount,
            textCount = current.textCount,
            language = _language.value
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

    fun sanitizeGeneratorTableName() {
        _generatorState.update { state ->
            val sanitized = SqlSecurityGuard.sanitizeToIdentifier(
                input = state.tableName,
                fallback = state.domain.defaultTablePrefix
            )
            state.copy(tableName = sanitized, validationError = null)
        }
    }

    fun updateGeneratorNumericCount(count: Int) {
        val clamped = count.coerceIn(0, 12)
        val current = _generatorState.value
        val newCols = mergeResizedColumns(
            existing = current.columns,
            domain = current.domain,
            newNumericCount = clamped,
            newTextCount = current.textCount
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
        val newCols = mergeResizedColumns(
            existing = current.columns,
            domain = current.domain,
            newNumericCount = current.numericCount,
            newTextCount = clamped
        )
        _generatorState.update {
            it.copy(
                textCount = clamped,
                columns = newCols,
                validationError = null
            )
        }
    }

    private fun mergeResizedColumns(
        existing: List<GeneratedColumnSpec>,
        domain: GeneratorDomain,
        newNumericCount: Int,
        newTextCount: Int
    ): List<GeneratedColumnSpec> {
        val defaults = repository.buildGeneratorDefaultColumns(
            domain = domain,
            numericCount = newNumericCount,
            textCount = newTextCount,
            language = _language.value
        )
        val existingNums = existing.filter { it.type.isNumeric }
        val existingTexts = existing.filter { !it.type.isNumeric }
        var nIdx = 0
        var tIdx = 0
        return defaults.map { def ->
            if (def.type.isNumeric) {
                existingNums.getOrNull(nIdx++) ?: def
            } else {
                existingTexts.getOrNull(tIdx++) ?: def
            }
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
            val result = repository.generateAutomaticDatabase(config, _strings.value)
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
                    emitMessage(_strings.value.msgTableCreated(generated.tableName, generated.rowCount))
                },
                onFailure = { err ->
                    _generatorState.update {
                        it.copy(
                            isGenerating = false,
                            validationError = err.message ?: _strings.value.msgDatabaseCreateFailed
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
                emitMessage(_strings.value.msgTableDeleted(tableName))
            }
        }
    }

    // --- Settings & Resets ---

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setLanguage(language: Language) = viewModelScope.launch { repository.setLanguage(language) }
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
            emitMessage(_strings.value.msgSandboxReset)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetLearningProgress()
            emitMessage(_strings.value.msgProgressReset)
        }
    }

    fun emitMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun consumeSnackbarMessage() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}

/**
 * Inserts a SQL token at the active cursor/selection range with smart spacing and
 * places the caret inside parentheses for aggregate helpers like `AVG()`.
 */
internal fun insertTokenAtSelection(current: TextFieldValue, token: String): TextFieldValue {
    val text = current.text
    val start = current.selection.start.coerceIn(0, text.length)
    val end = current.selection.end.coerceIn(0, text.length)
    val selStart = minOf(start, end)
    val selEnd = maxOf(start, end)

    val needsLeadingSpace = selStart > 0 &&
        !text[selStart - 1].isWhitespace() &&
        text[selStart - 1] != '(' &&
        token != ";"
    val needsTrailingSpace = selEnd < text.length &&
        !text[selEnd].isWhitespace() &&
        text[selEnd] != ';' &&
        text[selEnd] != ')' &&
        token != ";"

    val prefix = if (needsLeadingSpace) " " else ""
    val suffix = if (needsTrailingSpace) " " else ""
    val inserted = prefix + token + suffix
    val updatedText = text.substring(0, selStart) + inserted + text.substring(selEnd)

    val cursorOffset = if (token.endsWith("()") && token != "COUNT(*)") {
        selStart + prefix.length + token.length - 1
    } else {
        selStart + inserted.length
    }
    return TextFieldValue(
        text = updatedText,
        selection = TextRange(cursorOffset.coerceIn(0, updatedText.length))
    )
}
