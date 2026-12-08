package com.aegissoft.sqlforeveryone

import com.aegissoft.sqlforeveryone.engine.SqlSecurityGuard
import com.aegissoft.sqlforeveryone.i18n.EnStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure unit tests for the single security boundary of the app.
 * No Android runtime required, so they run on any machine and in CI.
 */
class SqlSecurityGuardTest {

    @Test
    fun sandboxEscapeCommandsAreBlocked() {
        listOf(
            "ATTACH DATABASE '/tmp/x.db' AS x",
            "DETACH DATABASE x",
            "SELECT load_extension('/tmp/evil.so')",
            "PRAGMA journal_mode = DELETE",
            "VACUUM INTO '/tmp/dump.db'"
        ).forEach { sql ->
            val decision = SqlSecurityGuard.inspectQuery(sql, safeModeEnabled = false)
            assertTrue(
                "Beklenen engelleme: $sql",
                decision is SqlSecurityGuard.GuardDecision.Blocked
            )
        }
    }

    @Test
    fun readOnlySchemaPragmasAreAllowed() {
        val decision = SqlSecurityGuard.inspectQuery(
            "PRAGMA table_info(ogrenciler)",
            safeModeEnabled = true
        )
        assertTrue(decision is SqlSecurityGuard.GuardDecision.Allowed)
    }

    @Test
    fun destructiveStatementsRequireConfirmation() {
        val drop = SqlSecurityGuard.inspectQuery("DROP TABLE urunler", safeModeEnabled = true)
        assertTrue(drop is SqlSecurityGuard.GuardDecision.RequiresConfirmation)

        val unscopedDelete = SqlSecurityGuard.inspectQuery("DELETE FROM ogrenciler", safeModeEnabled = true)
        assertTrue(unscopedDelete is SqlSecurityGuard.GuardDecision.RequiresConfirmation)

        val unscopedUpdate = SqlSecurityGuard.inspectQuery("UPDATE urunler SET fiyat = 0", safeModeEnabled = true)
        assertTrue(unscopedUpdate is SqlSecurityGuard.GuardDecision.RequiresConfirmation)
    }

    @Test
    fun scopedMutationsPassWithoutConfirmation() {
        val decision = SqlSecurityGuard.inspectQuery(
            "UPDATE urunler SET fiyat = 10 WHERE id = 1",
            safeModeEnabled = true
        )
        assertTrue(decision is SqlSecurityGuard.GuardDecision.Allowed)
    }

    @Test
    fun stringLiteralsCannotBypassGuards() {
        // The keyword only appears inside a quoted literal, so it must not be treated as a command.
        val decision = SqlSecurityGuard.inspectQuery(
            "SELECT 'ATTACH DATABASE x' AS etiket FROM ogrenciler",
            safeModeEnabled = true
        )
        assertTrue(decision is SqlSecurityGuard.GuardDecision.Allowed)
    }

    @Test
    fun identifierValidationRejectsInjectionAndKeywords() {
        assertNull(SqlSecurityGuard.validateIdentifier("ogrenci_tablosu"))
        assertNull(SqlSecurityGuard.validateIdentifier("_ozel"))

        assertNotNull(SqlSecurityGuard.validateIdentifier("users; DROP TABLE x"))
        assertNotNull(SqlSecurityGuard.validateIdentifier("SELECT"))
        assertNotNull(SqlSecurityGuard.validateIdentifier("sqlite_master"))
        assertNotNull(SqlSecurityGuard.validateIdentifier(""))
        assertNotNull(SqlSecurityGuard.validateIdentifier("9llegal"))
        assertNotNull(SqlSecurityGuard.validateIdentifier("a".repeat(33)))
    }

    @Test
    fun turkishCharactersAreSanitizedIntoValidIdentifiers() {
        val sanitized = SqlSecurityGuard.sanitizeToIdentifier("Öğrenci Kayıtları", "fallback")
        assertNull(SqlSecurityGuard.validateIdentifier(sanitized))
        assertEquals("ogrenci_kayitlari", sanitized)
    }

    @Test
    fun overlongQueryIsRejected() {
        val decision = SqlSecurityGuard.inspectQuery("SELECT '" + "x".repeat(9000) + "'", true)
        assertTrue(decision is SqlSecurityGuard.GuardDecision.Blocked)
    }

    @Test
    fun emptyQueryIsRejected() {
        val decision = SqlSecurityGuard.inspectQuery("   ", true)
        assertTrue(decision is SqlSecurityGuard.GuardDecision.Blocked)
        assertFalse(decision is SqlSecurityGuard.GuardDecision.Allowed)
    }

    @Test
    fun multiStatementWithSafePragmaIsAllowed() {
        val decision = SqlSecurityGuard.inspectQuery(
            "CREATE TABLE IF NOT EXISTS test_tbl (id INTEGER PRIMARY KEY); PRAGMA table_info(test_tbl);",
            safeModeEnabled = true
        )
        assertTrue(decision is SqlSecurityGuard.GuardDecision.Allowed)
    }

    @Test
    fun multiStatementWithUnsafePragmaIsBlocked() {
        val decision = SqlSecurityGuard.inspectQuery(
            "SELECT * FROM ogrenciler; PRAGMA journal_mode = DELETE;",
            safeModeEnabled = true
        )
        assertTrue(decision is SqlSecurityGuard.GuardDecision.Blocked)
    }

    @Test
    fun safeModeCannotBeBypassedByWhereInAnotherStatement() {
        val unscopedDeleteAfterWhere = SqlSecurityGuard.inspectQuery(
            "SELECT * FROM ogrenciler WHERE id = 1; DELETE FROM ogrenciler;",
            safeModeEnabled = true
        )
        assertTrue(unscopedDeleteAfterWhere is SqlSecurityGuard.GuardDecision.RequiresConfirmation)

        val unscopedUpdateAfterWhere = SqlSecurityGuard.inspectQuery(
            "UPDATE urunler SET fiyat = 1 WHERE id = 1; UPDATE urunler SET fiyat = 0;",
            safeModeEnabled = true
        )
        assertTrue(unscopedUpdateAfterWhere is SqlSecurityGuard.GuardDecision.RequiresConfirmation)
    }

    @Test
    fun identifierValidationSupportsEnglishLocalization() {
        val reservedMsg = SqlSecurityGuard.validateIdentifier("SELECT", EnStrings)
        assertNotNull(reservedMsg)
        assertTrue(reservedMsg!!.contains("reserved", ignoreCase = true))
    }
}
