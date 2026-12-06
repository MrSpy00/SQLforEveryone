package com.aegissoft.sqlforeveryone.data.curriculum

enum class LessonCategory(val displayName: String) {
    ALL("Tümü"),
    TEMEL("Temel SQL"),
    SORGULAMA("Sorgulama"),
    TASARIM("Şema & DDL"),
    ILERI("İleri VTYS")
}

enum class DifficultyLevel(val label: String) {
    KOLAY("Temel"),
    ORTA("Orta"),
    ZOR("İleri")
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
