package com.aegissoft.sqlforeveryone

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aegissoft.sqlforeveryone.data.curriculum.CurriculumLessonsData
import com.aegissoft.sqlforeveryone.data.curriculum.CurriculumLessonsDataEn
import com.aegissoft.sqlforeveryone.data.curriculum.CurriculumPracticeData
import com.aegissoft.sqlforeveryone.data.curriculum.CurriculumPracticeDataEn
import com.aegissoft.sqlforeveryone.engine.AutoDatabaseGenerator
import com.aegissoft.sqlforeveryone.engine.AutoDbGenerationConfig
import com.aegissoft.sqlforeveryone.engine.GeneratorDomain
import com.aegissoft.sqlforeveryone.engine.SqlExecutionResult
import com.aegissoft.sqlforeveryone.engine.SqlSandboxEngine
import com.aegissoft.sqlforeveryone.i18n.EnStrings
import com.aegissoft.sqlforeveryone.i18n.Language
import com.aegissoft.sqlforeveryone.i18n.TrStrings
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * JVM Robolectric integration tests covering [SqlSandboxEngine], [AutoDatabaseGenerator],
 * curriculum SQL examples, and SQL practice challenges.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class SqlSandboxEngineTest {

    private lateinit var engine: SqlSandboxEngine
    private lateinit var generator: AutoDatabaseGenerator

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        engine = SqlSandboxEngine(context)
        generator = AutoDatabaseGenerator(engine)
    }

    @After
    fun tearDown() {
        engine.close()
    }

    @Test
    fun leadingCommentsBeforeSelectReturnQueryResult() = runTest {
        val result = engine.executeSql(
            rawSql = "-- list students\n/* multi; line comment */\nSELECT ad_soyad FROM ogrenciler LIMIT 3;",
            safeModeEnabled = true,
            strings = TrStrings
        )
        assertTrue("Expected QueryResult, got $result", result is SqlExecutionResult.QueryResult)
        val qr = result as SqlExecutionResult.QueryResult
        assertEquals(listOf("ad_soyad"), qr.columns)
        assertEquals(3, qr.rows.size)
    }

    @Test
    fun semicolonsInsideCommentsDoNotBreakStatements() = runTest {
        val result = engine.executeSql(
            rawSql = "SELECT COUNT(*) AS toplam /* ; fake semicolon */ FROM ogrenciler; -- ; trailing comment",
            safeModeEnabled = true,
            strings = TrStrings
        )
        assertTrue("Expected QueryResult, got $result", result is SqlExecutionResult.QueryResult)
        val qr = result as SqlExecutionResult.QueryResult
        assertEquals("10", qr.rows.first().first())
    }

    @Test
    fun verifyChallengeAllowsLeadingCommentsAndRejectsMultiStatement() = runTest {
        val ch = CurriculumPracticeData.challenges.first()
        val withComment = engine.verifyChallengeQuery(
            userSql = "-- comment\n${ch.referenceSql};",
            referenceSql = ch.referenceSql,
            orderSensitive = ch.orderSensitive,
            strings = EnStrings
        )
        assertTrue("Challenge should pass with leading comment: ${withComment.feedback}", withComment.passed)

        val multiStatement = engine.verifyChallengeQuery(
            userSql = "${ch.referenceSql}; SELECT 1;",
            referenceSql = ch.referenceSql,
            orderSensitive = ch.orderSensitive,
            strings = EnStrings
        )
        assertFalse("Challenge must reject multiple statements", multiStatement.passed)
    }

    @Test
    fun allTurkishAndEnglishLessonExamplesExecuteCleanly() = runTest {
        for (lesson in CurriculumLessonsData.lessons) {
            engine.resetSandbox()
            for (example in lesson.examples) {
                val res = engine.executeSql(
                    rawSql = example.sql,
                    safeModeEnabled = false,
                    strings = TrStrings
                )
                assertFalse(
                    "TR Lesson '${lesson.id}' example '${example.title}' failed: $res",
                    res is SqlExecutionResult.ErrorResult
                )
            }
        }
        for (lesson in CurriculumLessonsDataEn.lessons) {
            engine.resetSandbox()
            for (example in lesson.examples) {
                val res = engine.executeSql(
                    rawSql = example.sql,
                    safeModeEnabled = false,
                    strings = EnStrings
                )
                assertFalse(
                    "EN Lesson '${lesson.id}' example '${example.title}' failed: $res",
                    res is SqlExecutionResult.ErrorResult
                )
            }
        }
    }

    @Test
    fun allChallengesPassWithTheirReferenceSql() = runTest {
        for (ch in CurriculumPracticeData.challenges) {
            val res = engine.verifyChallengeQuery(
                userSql = ch.referenceSql,
                referenceSql = ch.referenceSql,
                orderSensitive = ch.orderSensitive,
                strings = TrStrings
            )
            assertTrue("TR Challenge '${ch.id}' failed: ${res.feedback}", res.passed)
        }
        for (ch in CurriculumPracticeDataEn.challenges) {
            val res = engine.verifyChallengeQuery(
                userSql = ch.referenceSql,
                referenceSql = ch.referenceSql,
                orderSensitive = ch.orderSensitive,
                strings = EnStrings
            )
            assertTrue("EN Challenge '${ch.id}' failed: ${res.feedback}", res.passed)
        }
    }

    @Test
    fun autoDatabaseGeneratorCreatesEnglishAndTurkishTablesWithOverEightColumns() = runTest {
        // Ask for more fields than the domain has templates (8 numeric / 6 text for e-commerce)
        // so the English fallback column names are exercised too.
        val enCols = generator.buildDefaultColumns(
            domain = GeneratorDomain.E_TICARET,
            numericCount = 9,
            textCount = 7,
            language = Language.ENGLISH
        )
        assertEquals(16, enCols.size)
        assertTrue(enCols.any { it.name.startsWith("numeric_field") })
        assertTrue(enCols.any { it.name.startsWith("text_field") })

        val enConfig = AutoDbGenerationConfig(
            tableName = "en_generated_items",
            numericColumnCount = 9,
            textColumnCount = 7,
            rowCount = 12,
            domain = GeneratorDomain.E_TICARET,
            columns = enCols,
            replaceExisting = true
        )
        assertNull(generator.validateConfig(enConfig, EnStrings))

        val result = generator.generateDatabase(enConfig, EnStrings)
        assertTrue("Generator failed: ${result.exceptionOrNull()}", result.isSuccess)
        val generated = result.getOrThrow()
        assertEquals(12, generated.rowCount)
        assertEquals(17, generated.previewHeaders.size) // id + 16 columns
    }
}
