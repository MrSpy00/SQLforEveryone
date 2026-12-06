package com.aegissoft.sqlforeveryone.data.curriculum

import com.aegissoft.sqlforeveryone.i18n.AppStrings

enum class LessonCategory {
    ALL,
    TEMEL,
    SORGULAMA,
    TASARIM,
    ILERI;

    fun displayName(strings: AppStrings): String = when (this) {
        ALL -> strings.categoryAll
        TEMEL -> strings.categoryBasics
        SORGULAMA -> strings.categoryQuerying
        TASARIM -> strings.categoryDesign
        ILERI -> strings.categoryAdvanced
    }
}

enum class DifficultyLevel {
    KOLAY,
    ORTA,
    ZOR;

    fun label(strings: AppStrings): String = when (this) {
        KOLAY -> strings.difficultyEasy
        ORTA -> strings.difficultyMedium
        ZOR -> strings.difficultyHard
    }
}

data class LessonSection(
    val heading: String,
    val body: String,
    val syntaxBlock: String? = null,
    val keyPoints: List<String> = emptyList()
)

data class LessonCodeExample(
    val title: String,
    val explanation: String,
    val sql: String,
    val expectedSummary: String
)

data class LessonItem(
    val id: String,
    val orderNumber: Int,
    val category: LessonCategory,
    val title: String,
    val subtitle: String,
    val readMinutes: Int,
    val difficulty: DifficultyLevel,
    val sections: List<LessonSection>,
    val examples: List<LessonCodeExample>,
    val proTip: String
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class TopicQuiz(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: LessonCategory,
    val difficulty: DifficultyLevel,
    val questions: List<QuizQuestion>
)

data class SqlChallenge(
    val id: String,
    val orderNumber: Int,
    val title: String,
    val difficulty: DifficultyLevel,
    val description: String,
    val targetTables: List<String>,
    val hint: String,
    val starterSql: String,
    val referenceSql: String,
    val orderSensitive: Boolean = false
)
