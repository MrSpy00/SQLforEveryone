package com.aegissoft.sqlforeveryone

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aegissoft.sqlforeveryone.data.AppRepository
import com.aegissoft.sqlforeveryone.engine.AutoDbGenerationConfig
import com.aegissoft.sqlforeveryone.engine.GeneratorDomain
import com.aegissoft.sqlforeveryone.engine.SqlExecutionResult
import com.aegissoft.sqlforeveryone.engine.SqlSandboxEngine
import com.aegissoft.sqlforeveryone.i18n.EnStrings
import com.aegissoft.sqlforeveryone.i18n.TrStrings
import com.aegissoft.sqlforeveryone.viewmodel.insertTokenAtSelection
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class SqlforEveryoneComprehensiveTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun insertTokenAtSelectionRespectsCursorAndParentheses() {
        val mid = TextFieldValue(
            text = "SELECT * FROM ogrenciler;",
            selection = TextRange(8)
        )
        val inserted = insertTokenAtSelection(mid, "DISTINCT")
        assertEquals("SELECT * DISTINCT FROM ogrenciler;", inserted.text)

        val empty = TextFieldValue("", TextRange(0))
        val avg = insertTokenAtSelection(empty, "AVG()")
        assertEquals("AVG()", avg.text)
        assertEquals(TextRange(4), avg.selection)
    }

    @Test
    fun challengeRejectsMutatingCteAndMultipleStatements() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = SqlSandboxEngine(context)
        try {
            val result = engine.verifyChallengeQuery(
                userSql = "WITH t AS (SELECT 1) DELETE FROM ogrenciler;",
                referenceSql = "SELECT ad_soyad FROM ogrenciler",
                orderSensitive = false,
                strings = EnStrings
            )
            assertFalse(result.passed)
        } finally {
            engine.close()
        }
    }

    @Test
    fun droppingGeneratedTableInStudioReconcilesCatalog() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = AppRepository(context)
        try {
            val cols = repo.buildGeneratorDefaultColumns(GeneratorDomain.UNIVERSITE, 2, 2)
            val res = repo.generateAutomaticDatabase(
                AutoDbGenerationConfig(
                    tableName = "sync_test_tbl",
                    numericColumnCount = 2,
                    textColumnCount = 2,
                    rowCount = 5,
                    domain = GeneratorDomain.UNIVERSITE,
                    columns = cols
                ),
                TrStrings
            )
            assertTrue(res.isSuccess)
            assertTrue(repo.generatedDatabasesFlow.first().any { it.tableName == "sync_test_tbl" })

            val dropRes = repo.executeSandboxSql(
                sql = "DROP TABLE sync_test_tbl;",
                maxRows = 50,
                safeMode = false,
                strings = TrStrings
            )
            assertTrue(dropRes is SqlExecutionResult.CommandResult)

            repo.loadSandboxTables()
            assertFalse(repo.generatedDatabasesFlow.first().any { it.tableName == "sync_test_tbl" })
        } finally {
            repo.close()
        }
    }

    @Test
    fun horizontalSwipeAndDockNavigationSwitchTabsCleanly() {
        composeRule.onNodeWithTag("academy_lesson_list").assertIsDisplayed()

        // Swipe left from Academy -> Builder
        composeRule.onNodeWithTag("root_horizontal_pager").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auto_db_generator_screen").assertIsDisplayed()

        // Swipe left from Builder -> SQL Studio
        composeRule.onNodeWithTag("root_horizontal_pager").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sql_studio_screen").assertIsDisplayed()

        // Scroll run CTA clearly into view and run a query
        composeRule.onNodeWithTag("sql_studio_screen").performScrollToIndex(5)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_run_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("studio_query_result_table").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("studio_query_result_table").performScrollTo().assertIsDisplayed()

        // Tap Practice tab in floating dock
        composeRule.onNodeWithTag("nav_tab_practice").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_hub_screen").assertIsDisplayed()

        // Switch between Quizzes and Challenges smoothly
        composeRule.onNodeWithTag("practice_tab_challenges").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("challenge_card_ch_01").assertIsDisplayed()

        composeRule.onNodeWithTag("practice_tab_quizzes").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quiz_card_quiz_sql_basics").assertIsDisplayed()

        // Swipe right back to SQL Studio
        composeRule.onNodeWithTag("root_horizontal_pager").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sql_studio_screen").assertIsDisplayed()
    }
}
