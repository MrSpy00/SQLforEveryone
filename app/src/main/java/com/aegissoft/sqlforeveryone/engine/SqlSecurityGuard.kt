package com.aegissoft.sqlforeveryone.engine

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.TrStrings
import java.util.Locale

/**
 * Security boundary for SQLforEveryone.
 *
 * Enforces:
 * 1. Strict SQL identifier allowlisting to eliminate injection vectors in generated DDL.
 * 2. Sandbox SQL statement guard blocking file/database escape commands (ATTACH, DETACH,
 *    LOAD_EXTENSION, unsafe PRAGMA writes) and optional Safe Mode destructive warnings.
 * 3. Strict HTTPS + domain allowlist verification before opening external links.
 */
object SqlSecurityGuard {

    private val IDENTIFIER_REGEX = Regex("^[a-zA-Z_][a-zA-Z0-9_]{0,31}$")

    private val RESERVED_KEYWORDS = setOf(
        "SELECT", "FROM", "WHERE", "INSERT", "INTO", "UPDATE", "DELETE", "DROP",
        "CREATE", "TABLE", "ALTER", "INDEX", "VIEW", "TRIGGER", "VALUES", "SET",
        "ORDER", "GROUP", "BY", "HAVING", "LIMIT", "OFFSET", "JOIN", "INNER",
        "LEFT", "RIGHT", "OUTER", "CROSS", "ON", "AS", "AND", "OR", "NOT", "NULL",
        "PRIMARY", "KEY", "FOREIGN", "REFERENCES", "UNIQUE", "CHECK", "DEFAULT",
        "CONSTRAINT", "DISTINCT", "UNION", "ALL", "CASE", "WHEN", "THEN", "ELSE",
        "END", "BEGIN", "COMMIT", "ROLLBACK", "TRANSACTION", "PRAGMA", "ATTACH",
        "DETACH", "VACUUM", "EXPLAIN", "WITH", "RECURSIVE", "EXISTS", "IN", "LIKE",
        "BETWEEN", "IS", "AUTOINCREMENT", "INTEGER", "TEXT", "REAL", "BLOB"
    )

    private val ALLOWED_EXTERNAL_HOSTS = setOf(
        "aegissoft.com.tr",
        "www.aegissoft.com.tr",
        "github.com"
    )

    sealed class GuardDecision {
        data object Allowed : GuardDecision()

        /** [kind] identifies which message to render. */
        data class Blocked(val kind: BlockKind) : GuardDecision() {
            fun reason(strings: AppStrings): String = when (kind) {
                BlockKind.EMPTY -> strings.guardEmptyQuery
                BlockKind.TOO_LONG -> strings.guardTooLong
                BlockKind.ATTACH -> strings.guardAttach
                BlockKind.DETACH -> strings.guardDetach
                BlockKind.LOAD_EXTENSION -> strings.guardLoadExtension
                BlockKind.PRAGMA -> strings.guardPragma
                BlockKind.VACUUM_INTO -> strings.guardVacuumInto
            }
        }

        data class RequiresConfirmation(val kind: ConfirmKind) : GuardDecision() {
            fun warning(strings: AppStrings): String = when (kind) {
                ConfirmKind.DROP -> strings.guardConfirmDrop
                ConfirmKind.DELETE_ALL -> strings.guardConfirmDeleteAll
                ConfirmKind.UPDATE_ALL -> strings.guardConfirmUpdateAll
            }
        }
    }

    enum class BlockKind { EMPTY, TOO_LONG, ATTACH, DETACH, LOAD_EXTENSION, PRAGMA, VACUUM_INTO }

    enum class ConfirmKind { DROP, DELETE_ALL, UPDATE_ALL }

    /**
     * Validates a table or column identifier against an ASCII SQL identifier allowlist
     * and blocks SQLite system prefixes and reserved keywords.
     * Returns a localized error message, or null when the identifier is valid.
     */
    fun validateIdentifier(raw: String, strings: AppStrings = TrStrings): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return strings.guardIdentifierEmpty
        if (!IDENTIFIER_REGEX.matches(trimmed)) {
            return strings.guardIdentifierCharset
        }
        val upper = trimmed.uppercase(Locale.US)
        if (upper.startsWith("SQLITE_")) {
            return strings.guardIdentifierSqlitePrefix
        }
        if (upper in RESERVED_KEYWORDS) {
            return strings.guardIdentifierReserved(trimmed)
        }
        return null
    }

    /**
     * Normalizes Turkish characters and whitespace into a safe SQL identifier for auto-suggestions.
     */
    fun sanitizeToIdentifier(input: String, fallback: String): String {
        val mapped = input
            .lowercase(Locale.forLanguageTag("tr"))
            .replace('ç', 'c')
            .replace('ğ', 'g')
            .replace('ı', 'i')
            .replace('ö', 'o')
            .replace('ş', 's')
            .replace('ü', 'u')
            .replace(Regex("[^a-z0-9_]+"), "_")
            .trim('_')
            .take(28)

        val candidate = when {
            mapped.isEmpty() -> fallback
            mapped.first().isDigit() -> "t_$mapped"
            else -> mapped
        }
        return if (validateIdentifier(candidate) == null) candidate else "${candidate}_tbl"
    }

    /**
     * Inspects user-entered SQL before executing on the isolated sandbox SQLite instance.
     * Strips comments and string literals before token inspection to prevent bypasses.
     */
    fun inspectQuery(sql: String, safeModeEnabled: Boolean): GuardDecision {
        val trimmed = sql.trim()
        if (trimmed.isEmpty()) {
            return GuardDecision.Blocked(BlockKind.EMPTY)
        }
        if (trimmed.length > 8_000) {
            return GuardDecision.Blocked(BlockKind.TOO_LONG)
        }

        val normalized = stripCommentsAndStrings(trimmed).uppercase(Locale.US)

        // Always block sandbox-escape or engine-tampering commands
        if (Regex("\\bATTACH\\b").containsMatchIn(normalized)) {
            return GuardDecision.Blocked(BlockKind.ATTACH)
        }
        if (Regex("\\bDETACH\\b").containsMatchIn(normalized)) {
            return GuardDecision.Blocked(BlockKind.DETACH)
        }
        if (Regex("\\bLOAD_EXTENSION\\b").containsMatchIn(normalized)) {
            return GuardDecision.Blocked(BlockKind.LOAD_EXTENSION)
        }
        val statements = normalized.split(';').map { it.trim() }.filter { it.isNotEmpty() }
        val safePragma = Regex("^\\s*PRAGMA\\s+(TABLE_INFO|TABLE_LIST|INDEX_LIST|FOREIGN_KEY_LIST)\\s*(\\([^)]*\\))?\\s*$")
        if (statements.any { Regex("\\bPRAGMA\\b").containsMatchIn(it) && !safePragma.matches(it) }) {
            return GuardDecision.Blocked(BlockKind.PRAGMA)
        }
        if (Regex("\\bVACUUM\\s+INTO\\b").containsMatchIn(normalized)) {
            return GuardDecision.Blocked(BlockKind.VACUUM_INTO)
        }

        if (safeModeEnabled) {
            if (statements.any { Regex("\\bDROP\\s+(TABLE|INDEX|VIEW)\\b").containsMatchIn(it) }) {
                return GuardDecision.RequiresConfirmation(ConfirmKind.DROP)
            }
            if (statements.any {
                    Regex("\\bDELETE\\s+FROM\\b").containsMatchIn(it) &&
                        !Regex("\\bWHERE\\b").containsMatchIn(it)
                }
            ) {
                return GuardDecision.RequiresConfirmation(ConfirmKind.DELETE_ALL)
            }
            if (statements.any {
                    Regex("\\bUPDATE\\b").containsMatchIn(it) &&
                        !Regex("\\bWHERE\\b").containsMatchIn(it)
                }
            ) {
                return GuardDecision.RequiresConfirmation(ConfirmKind.UPDATE_ALL)
            }
        }

        return GuardDecision.Allowed
    }

    /**
     * Strips SQL comments and single-quoted string literals so keyword matching cannot be
     * fooled by string contents or comment-obfuscated tokens.
     */
    internal fun stripCommentsAndStrings(sql: String): String {
        val sb = StringBuilder(sql.length)
        var i = 0
        val n = sql.length
        while (i < n) {
            val c = sql[i]
            when {
                c == '\'' -> {
                    sb.append(' ')
                    i++
                    while (i < n) {
                        if (sql[i] == '\'' && i + 1 < n && sql[i + 1] == '\'') {
                            i += 2
                        } else if (sql[i] == '\'') {
                            i++
                            break
                        } else {
                            i++
                        }
                    }
                }
                c == '-' && i + 1 < n && sql[i + 1] == '-' -> {
                    sb.append(' ')
                    i += 2
                    while (i < n && sql[i] != '\n') i++
                }
                c == '/' && i + 1 < n && sql[i + 1] == '*' -> {
                    sb.append(' ')
                    i += 2
                    while (i + 1 < n && !(sql[i] == '*' && sql[i + 1] == '/')) i++
                    if (i + 1 < n) i += 2
                }
                else -> {
                    sb.append(c)
                    i++
                }
            }
        }
        return sb.toString()
    }

    /**
     * Opens an external HTTPS link only if it matches the verified allowlist of project domains.
     * Returns true if launched, false if blocked or no browser is available.
     */
    fun openVerifiedExternalUrl(context: Context, url: String): Boolean {
        val uri = runCatching { url.toUri() }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
        val host = uri.host?.lowercase(Locale.US) ?: return false
        if (scheme != "https" || host !in ALLOWED_EXTERNAL_HOSTS) {
            return false
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
