package com.aegissoft.sqlforeveryone.engine

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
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
        data class Blocked(val reason: String) : GuardDecision()
        data class RequiresConfirmation(val warning: String) : GuardDecision()
    }

    /**
     * Validates a table or column identifier against an ASCII SQL identifier allowlist
     * and blocks SQLite system prefixes and reserved keywords.
     */
    fun validateIdentifier(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "Alan veya tablo adı boş bırakılamaz."
        if (!IDENTIFIER_REGEX.matches(trimmed)) {
            return "Yalnızca harf, rakam ve alt çizgi (_) kullanılabilir; harf veya _ ile başlamalıdır (en fazla 32 karakter)."
        }
        val upper = trimmed.uppercase(Locale.US)
        if (upper.startsWith("SQLITE_")) {
            return "'sqlite_' öneki sistem tabloları için ayrılmıştır."
        }
        if (upper in RESERVED_KEYWORDS) {
            return "'$trimmed' ayrılmış bir SQL anahtar kelimesidir; farklı bir ad seçin."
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
            return GuardDecision.Blocked("Çalıştırmak için geçerli bir SQL sorgusu girin.")
        }
        if (trimmed.length > 8_000) {
            return GuardDecision.Blocked("Sorgu uzunluğu güvenlik sınırını (8.000 karakter) aşıyor.")
        }

        val normalized = stripCommentsAndStrings(trimmed).uppercase(Locale.US)

        // Always block sandbox-escape or engine-tampering commands
        if (Regex("\\bATTACH\\b").containsMatchIn(normalized)) {
            return GuardDecision.Blocked("Güvenlik politikası gereği ATTACH DATABASE komutu korumalı alanda engellenmiştir.")
        }
        if (Regex("\\bDETACH\\b").containsMatchIn(normalized)) {
            return GuardDecision.Blocked("Güvenlik politikası gereği DETACH komutu korumalı alanda engellenmiştir.")
        }
        if (Regex("\\bLOAD_EXTENSION\\b").containsMatchIn(normalized)) {
            return GuardDecision.Blocked("Güvenlik politikası gereği harici eklenti yükleme (load_extension) engellenmiştir.")
        }
        if (Regex("\\bPRAGMA\\b").containsMatchIn(normalized)) {
            val safePragma = Regex("^\\s*PRAGMA\\s+(TABLE_INFO|TABLE_LIST|INDEX_LIST|FOREIGN_KEY_LIST)\\s*(\\([^)]*\\))?\\s*;?\\s*$")
            if (!safePragma.matches(normalized)) {
                return GuardDecision.Blocked("Yalnızca salt-okunur şema inceleme PRAGMA komutlarına (table_info, table_list, index_list) izin verilir.")
            }
        }
        if (Regex("\\bVACUUM\\s+INTO\\b").containsMatchIn(normalized)) {
            return GuardDecision.Blocked("Dosya sistemine yazan VACUUM INTO komutu engellenmiştir.")
        }

        if (safeModeEnabled) {
            if (Regex("\\bDROP\\s+(TABLE|INDEX|VIEW)\\b").containsMatchIn(normalized)) {
                return GuardDecision.RequiresConfirmation(
                    "Güvenli Sorgu Koruması aktif: Bu sorgu bir veritabanı nesnesini kalıcı olarak siler (DROP). Devam etmek istiyor musunuz?"
                )
            }
            if (Regex("\\bDELETE\\s+FROM\\b").containsMatchIn(normalized) && !Regex("\\bWHERE\\b").containsMatchIn(normalized)) {
                return GuardDecision.RequiresConfirmation(
                    "Güvenli Sorgu Koruması uyarısı: WHERE koşulu olmadan DELETE çalıştırmak tablodaki tüm kayıtları siler. Devam etmek istiyor musunuz?"
                )
            }
            if (Regex("\\bUPDATE\\b").containsMatchIn(normalized) && !Regex("\\bWHERE\\b").containsMatchIn(normalized)) {
                return GuardDecision.RequiresConfirmation(
                    "Güvenli Sorgu Koruması uyarısı: WHERE koşulu olmadan UPDATE çalıştırmak tablodaki tüm satırları günceller. Devam etmek istiyor musunuz?"
                )
            }
        }

        return GuardDecision.Allowed
    }

    /**
     * Strips SQL comments and single-quoted string literals so keyword matching cannot be
     * fooled by string contents or comment-obfuscated tokens.
     */
    private fun stripCommentsAndStrings(sql: String): String {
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
