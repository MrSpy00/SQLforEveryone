package com.aegissoft.sqlforeveryone.i18n

import androidx.compose.runtime.staticCompositionLocalOf

/** Supported interface languages. Turkish is the default and reference locale. */
enum class Language(val code: String) {
    TURKISH("tr"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): Language =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: TURKISH
    }
}

/**
 * Every user-visible UI string in the app.
 *
 * Curriculum lesson bodies and generated sample data are localized separately
 * (see the curriculum and generator data sources) because they are long-form content,
 * not chrome.
 */
interface AppStrings {
    val language: Language

    // Navigation
    val tabAcademy: String
    val tabGenerator: String
    val tabStudio: String
    val tabPractice: String
    val tabSettings: String

    // Academy
    val academyEyebrow: String

    val academySubtitle: String
    val academyActiveTables: String
    val academyChallenges: String
    val academyEngine: String
    val academyQuickGenerator: String
    val academyQuickEditor: String
    val academySearchPlaceholder: String
    val academyClearSearch: String
    val academyCurriculumModules: String
    val academyNoMatch: String
    val academyNoMatchHint: String
    val academyCompleted: String
    val academyMarkCompleted: String
    val academyOpenLesson: String
    val academyBackToCurriculum: String
    val academySyntaxPattern: String
    val academyWorkedExamples: String
    val academyEngineeringTip: String
    val academyNextLesson: String
    val academyExpectedOutput: String
    fun academyLessonCounter(number: String, category: String): String
    fun academyLessonCount(count: Int): String
    fun academyReadMinutes(minutes: Int): String
    fun academyLiveExamples(count: Int): String
    fun academyReadingTime(minutes: Int): String

    // Generator
    val generatorEyebrow: String
    val generatorTitle: String
    val generatorSubtitle: String
    val generatorDomainTemplate: String
    val generatorTableNameLabel: String
    val generatorTablePlaceholder: String
    val generatorNumericField: String
    val generatorTextField: String
    val generatorSampleRows: String
    val generatorSchemaPreview: String
    val generatorCustomize: String
    val generatorHide: String
    val generatorTypeHint: String
    val generatorCreating: String
    val generatorPreviewData: String
    val generatorSqlCode: String
    val generatorCreateTableSchema: String
    val generatorSampleInserts: String
    val generatorQueryInStudio: String
    val generatedTables: String
    val generatorDeleteTable: String
    fun generatorRowCountLabel(rows: Int): String
    fun generatorSchemaSummary(numeric: Int, text: Int): String
    fun generatorFieldLabel(index: Int, type: String): String
    fun generatorCreateButton(rows: Int): String
    fun generatorResultSummary(numeric: Int, text: Int, rows: Int): String
    fun generatorTableCount(count: Int): String
    fun generatorTableSummary(numeric: Int, text: Int, rows: Int): String
    fun generatorDecrease(title: String): String
    fun generatorIncrease(title: String): String

    // Practice
    val practiceEyebrow: String
    val practiceTitle: String
    val practiceSubtitle: String

    val practiceStartQuiz: String
    val practiceSolved: String
    val practiceOpenChallenge: String
    val practiceBackToQuizList: String
    val practiceQuizCompleted: String
    val practiceExcellent: String
    val practiceGoodProgress: String
    val practiceNeedsReview: String
    val practiceRetake: String
    val practiceBackToTests: String
    val practiceCorrect: String
    val practiceIncorrect: String
    val practiceExplanation: String
    val practiceNextQuestion: String
    val practiceSeeResults: String
    val practiceBackToChallenges: String
    val practiceVerifying: String
    val practiceRunAndVerify: String
    val practiceHideHint: String
    val practiceHint: String
    val practiceReferenceSolution: String
    val practiceSendToEditor: String
    val practiceVerificationPassed: String
    val practiceNotMatchedYet: String
    fun practiceChallengeCount(solved: Int, total: Int): String
    fun practiceQuizCount(count: Int): String
    fun practiceQuestionCount(count: Int): String
    fun practiceBestScore(score: Int, total: Int): String
    fun practiceQuestionProgress(current: Int, total: Int): String
    fun practiceScoreSummary(score: Int, total: Int): String
    fun practiceReflectBadge(score: Int, total: Int): String
    fun practiceChallengeTitle(number: Int): String
    fun practiceTableTag(table: String): String
    fun practiceSolutionFile(number: Int): String
    fun practiceHintLine(hint: String): String
    fun practiceYourOutput(rows: Int): String

    // Studio
    val studioSecurityTitle: String
    val studioRunAnyway: String
    val studioCancel: String
    val studioSchemaExplorer: String
    val studioQueryHistory: String
    val studioRecentQueries: String
    val studioClear: String
    val studioNoHistory: String
    val studioSafe: String
    val studioClearEditor: String
    val studioPlaceholder: String
    val studioRunning: String
    val studioRunQuery: String
    val studioTablesButton: String
    val studioResultReady: String
    val studioResultReadyBody: String
    val studioActiveSchemas: String
    val studioActiveSchemasHint: String
    val studioBuiltin: String
    val studioGenerated: String
    val studioNoColumns: String
    val studioZeroRows: String
    fun studioTableCount(count: Int): String
    fun studioRowsColumns(rows: Int, columns: Int): String
    fun studioRowLimitTruncated(shown: Int): String
    fun studioSuggestion(hint: String): String
    fun studioTableRowCount(rows: Int): String
    fun studioTableNames(tables: String): String

    val studioHeadline: String
    val studioSampleStudents: String
    val studioSampleJoinReport: String
    val studioSampleDepartment: String
    val studioSampleProducts: String

    // Settings
    val settingsEyebrow: String
    val settingsTitle: String
    val settingsAppearance: String
    val settingsEditorSection: String
    val settingsEditorFontSize: String
    val settingsSyntaxHighlight: String
    val settingsSyntaxHighlightDesc: String
    val settingsLineNumbers: String
    val settingsLineNumbersDesc: String
    val settingsMaxRows: String
    val settingsMaxRowsDesc: String
    val settingsMotion: String
    val settingsReducedMotion: String
    val settingsReducedMotionDesc: String
    val settingsHaptics: String
    val settingsHapticsDesc: String
    val settingsSecurity: String
    val settingsSafeGuard: String
    val settingsSafeGuardDesc: String
    val settingsResetSandbox: String
    val settingsResetProgress: String
    val settingsReset: String
    val settingsDeleteProgress: String
    val settingsActive: String
    val settingsLanguage: String
    val settingsLanguageDesc: String
    val settingsTurkish: String
    val settingsEnglish: String
    val settingsSandboxResetTitle: String
    val settingsSandboxResetBody: String
    val settingsProgressResetTitle: String
    val settingsProgressResetBody: String

    val settingsProjectInfo: String
    val settingsProjectName: String
    val settingsVersion: String
    val settingsDatabase: String
    val settingsDatabaseValue: String
    val settingsDeveloper: String
    val settingsDeveloperLinks: String
    val settingsWebsiteSubtitle: String
    val settingsGithubSubtitle: String
    val settingsNoBrowser: String
    val settingsAppIconDescription: String
    val settingsTagline: String
    val settingsStatLessons: String
    val settingsStatChallenges: String
    val settingsStatGenerated: String
    fun settingsOpenLink(title: String): String

    // Theme modes
    val themeDarkLabel: String
    val themeDarkDesc: String
    val themeLightLabel: String
    val themeLightDesc: String
    val themeSystemLabel: String
    val themeSystemDesc: String

    // Difficulty + categories
    val categoryAll: String
    val categoryBasics: String
    val categoryQuerying: String
    val categoryDesign: String
    val categoryAdvanced: String
    val difficultyEasy: String
    val difficultyMedium: String
    val difficultyHard: String

    // Generator domains
    val domainUniversity: String
    val domainUniversityDesc: String
    val domainEcommerce: String
    val domainEcommerceDesc: String
    val domainLibrary: String
    val domainLibraryDesc: String
    val domainHealth: String
    val domainHealthDesc: String
    val domainCorporate: String
    val domainCorporateDesc: String
    val domainCustom: String
    val domainCustomDesc: String

    // Snackbar + validation messages
    val msgLessonUnmarked: String
    val msgLessonMarked: String
    val msgChallengeVerified: String
    val msgHistoryCleared: String
    val msgSandboxReset: String
    val msgProgressReset: String
    val msgDatabaseCreateFailed: String
    fun msgTableCreated(table: String, rows: Int): String
    fun msgTableDeleted(table: String): String

    // Validation (generator)
    fun errInvalidTableName(reason: String): String
    fun errBuiltinTable(table: String): String
    val errNeedOneField: String
    val errEmptyColumns: String
    val errRowRange: String
    fun errInvalidColumn(column: String, reason: String): String
    fun errDuplicateColumn(column: String): String

    // Misc shared
    val commonTryInEditor: String
    val commonSqlExample: String
    val commonCopied: String
    val commonCopy: String

    val commonCancel: String
    val generatorQueryTable: String
    val practiceQuestionCode: String

    // Security guard
    val guardEmptyQuery: String
    val guardTooLong: String
    val guardAttach: String
    val guardDetach: String
    val guardLoadExtension: String
    val guardPragma: String
    val guardVacuumInto: String
    val guardConfirmDrop: String
    val guardConfirmDeleteAll: String
    val guardConfirmUpdateAll: String
    val guardIdentifierEmpty: String
    val guardIdentifierCharset: String
    val guardIdentifierSqlitePrefix: String
    fun guardIdentifierReserved(name: String): String
    val guardInvalidTableTitle: String
    val guardInvalidTableDetail: String
    val sandboxTableCreated: String
    val sandboxTableAltered: String
    val errNoSuchTableTitle: String
    fun sandboxInsertSummary(changes: Int): String
    val challengeSelectOnlyTitle: String
    val challengeSelectOnlyDetail: String
    val challengeSelectOnlyFeedback: String

    // Sandbox engine
    val studioSecurityHint: String
    val studioEmptyQueryTitle: String
    val studioEmptyQueryDetail: String
    val sandboxSuccess: String
    val sandboxUnknownError: String
    val sandboxErrorPrefix: String
    fun sandboxUpdated(changes: Int): String
    fun sandboxDeleted(changes: Int): String
    val sandboxIndexCreated: String
    val sandboxViewCreated: String
    val sandboxDropped: String
    val sandboxCommandOk: String
    val hintCheckSchemaExplorer: String
    val errNoSuchColumnTitle: String
    val errNoSuchColumnHint: String
    val errSyntaxTitle: String
    val errSyntaxHint: String
    val errUniqueTitle: String
    val errUniqueHint: String
    val errForeignKeyTitle: String
    val errForeignKeyHint: String
    val errNotNullTitle: String
    val errNotNullHint: String
    val errGenericTitle: String
    val errGenericHint: String

    // Challenge verification feedback
    fun verifyMatched(rows: Int): String
    fun verifyColumnMismatch(expected: Int, expectedCols: String, actual: Int): String
    fun verifyRowMismatch(expected: Int, actual: Int): String
    val verifyOrderMismatch: String
    val verifyValueMismatch: String
}
