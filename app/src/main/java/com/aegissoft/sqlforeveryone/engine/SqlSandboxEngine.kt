package com.aegissoft.sqlforeveryone.engine

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.SystemClock
import androidx.core.database.sqlite.transaction
import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.TrStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class TableColumnInfo(
    val name: String,
    val type: String,
    val isPrimaryKey: Boolean,
    val isNotNull: Boolean
)

data class TableSchemaInfo(
    val name: String,
    val columns: List<TableColumnInfo>,
    val rowCount: Int,
    val isBuiltIn: Boolean
)

sealed class SqlExecutionResult {
    data class QueryResult(
        val columns: List<String>,
        val rows: List<List<String>>,
        val totalReturnedRows: Int,
        val isTruncated: Boolean,
        val executionTimeMs: Long
    ) : SqlExecutionResult()

    data class CommandResult(
        val message: String,
        val affectedRows: Int,
        val executionTimeMs: Long
    ) : SqlExecutionResult()

    data class ErrorResult(
        val title: String,
        val detail: String,
        val hint: String? = null
    ) : SqlExecutionResult()

    data class ConfirmationRequired(
        val warning: String
    ) : SqlExecutionResult()
}

data class ChallengeVerificationResult(
    val passed: Boolean,
    val feedback: String,
    val userResult: SqlExecutionResult,
    val expectedColumns: List<String> = emptyList(),
    val expectedRowCount: Int = 0
)

/**
 * Isolated real Android SQLite sandbox engine (`sqlforeveryone_sandbox.db`).
 * Completely separate from the Room metadata database (`sqlforeveryone_meta.db`),
 * so user queries and generated tables can never compromise app settings or progress.
 */
class SqlSandboxEngine(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    SANDBOX_DB_NAME,
    null,
    SANDBOX_DB_VERSION
) {

    companion object {
        private const val SANDBOX_DB_NAME = "sqlforeveryone_sandbox.db"
        private const val SANDBOX_DB_VERSION = 1

        val BUILT_IN_TABLES = setOf(
            "ogrenciler",
            "dersler",
            "kayitlar",
            "urunler",
            "siparisler"
        )
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        seedStarterSchema(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        dropAllUserTables(db)
        seedStarterSchema(db)
    }

    suspend fun executeSql(
        rawSql: String,
        maxRows: Int = 200,
        safeModeEnabled: Boolean = true,
        strings: AppStrings = TrStrings,
        bypassConfirmation: Boolean = false
    ): SqlExecutionResult = withContext(Dispatchers.IO) {
        if (!bypassConfirmation) {
            when (val decision = SqlSecurityGuard.inspectQuery(rawSql, safeModeEnabled)) {
                is SqlSecurityGuard.GuardDecision.Blocked -> {
                    return@withContext SqlExecutionResult.ErrorResult(
                        title = strings.studioSecurityTitle,
                        detail = decision.reason(strings),
                        hint = strings.studioSecurityHint
                    )
                }
                is SqlSecurityGuard.GuardDecision.RequiresConfirmation -> {
                    return@withContext SqlExecutionResult.ConfirmationRequired(decision.warning(strings))
                }
                SqlSecurityGuard.GuardDecision.Allowed -> Unit
            }
        } else {
            // Even when bypassing soft confirmation, still block hard security escapes
            val hardCheck = SqlSecurityGuard.inspectQuery(rawSql, safeModeEnabled = false)
            if (hardCheck is SqlSecurityGuard.GuardDecision.Blocked) {
                return@withContext SqlExecutionResult.ErrorResult(
                    title = strings.studioSecurityTitle,
                    detail = hardCheck.reason(strings)
                )
            }
        }

        val statements = splitSqlStatements(rawSql)
        if (statements.isEmpty()) {
            return@withContext SqlExecutionResult.ErrorResult(
                title = strings.studioEmptyQueryTitle,
                detail = strings.studioEmptyQueryDetail
            )
        }

        val db = writableDatabase
        val startMs = SystemClock.elapsedRealtime()

        try {
            var lastResult: SqlExecutionResult? = null
            var totalAffected = 0
            for (stmt in statements) {
                val trimmed = stmt.trim()
                if (trimmed.isEmpty()) continue
                val leadingUpper = stripLeadingCommentsAndWhitespace(trimmed).uppercase(Locale.US)
                if (leadingUpper.isEmpty()) continue
                val isQuery = leadingUpper.startsWith("SELECT") ||
                    leadingUpper.startsWith("WITH") ||
                    leadingUpper.startsWith("PRAGMA") ||
                    leadingUpper.startsWith("EXPLAIN")

                if (isQuery) {
                    db.rawQuery(trimmed, null).use { cursor ->
                        lastResult = cursorToQueryResult(
                            cursor = cursor,
                            maxRows = maxRows.coerceIn(20, 1000),
                            executionTimeMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                        )
                    }
                } else {
                    db.execSQL(trimmed)
                    val isDml = leadingUpper.startsWith("INSERT") ||
                        leadingUpper.startsWith("UPDATE") ||
                        leadingUpper.startsWith("DELETE")
                    val changes = if (isDml) queryChangesCount(db) else 0
                    totalAffected += changes
                    val elapsed = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                    lastResult = SqlExecutionResult.CommandResult(
                        message = buildCommandSummary(leadingUpper, if (isDml) totalAffected else changes, strings),
                        affectedRows = totalAffected,
                        executionTimeMs = elapsed
                    )
                }
            }
            lastResult ?: SqlExecutionResult.CommandResult(
                message = strings.sandboxSuccess,
                affectedRows = 0,
                executionTimeMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
            )
        } catch (e: Exception) {
            formatSqliteError(e.message ?: strings.sandboxUnknownError, strings)
        }
    }

    suspend fun getAllTables(): List<TableSchemaInfo> = withContext(Dispatchers.IO) {
        val db = readableDatabase
        val tables = mutableListOf<TableSchemaInfo>()
        db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'android_%' ORDER BY name ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val tableName = cursor.getString(0)
                val columns = inspectColumns(db, tableName)
                val count = queryRowCount(db, tableName)
                tables.add(
                    TableSchemaInfo(
                        name = tableName,
                        columns = columns,
                        rowCount = count,
                        isBuiltIn = tableName.lowercase(Locale.US) in BUILT_IN_TABLES
                    )
                )
            }
        }
        tables
    }

    suspend fun previewTable(
        tableName: String,
        limit: Int = 50,
        strings: AppStrings = TrStrings
    ): SqlExecutionResult = withContext(Dispatchers.IO) {
        if (SqlSecurityGuard.validateIdentifier(tableName, strings) != null) {
            return@withContext SqlExecutionResult.ErrorResult(strings.guardInvalidTableTitle, strings.guardInvalidTableDetail)
        }
        executeSql(
            rawSql = "SELECT * FROM \"$tableName\" LIMIT ${limit.coerceIn(1, 200)};",
            maxRows = limit,
            safeModeEnabled = false,
            strings = strings
        )
    }

    suspend fun dropTable(tableName: String): Boolean = withContext(Dispatchers.IO) {
        if (SqlSecurityGuard.validateIdentifier(tableName) != null) return@withContext false
        if (tableName.lowercase(Locale.US) in BUILT_IN_TABLES) return@withContext false
        runCatching {
            writableDatabase.execSQL("DROP TABLE IF EXISTS \"$tableName\";")
            true
        }.getOrDefault(false)
    }

    suspend fun resetSandbox(): Unit = withContext(Dispatchers.IO) {
        val db = writableDatabase
        // Foreign-key enforcement is a connection-level PRAGMA and cannot be toggled inside a
        // transaction, so it is switched off before BEGIN and restored afterwards.
        db.setForeignKeyConstraintsEnabled(false)
        db.beginTransaction()
        try {
            dropAllUserTables(db)
            seedStarterSchema(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            db.setForeignKeyConstraintsEnabled(true)
        }
    }

    /**
     * Verifies a user's SQL solution for a practical challenge against an isolated in-memory
     * SQLite database seeded identically to the starter schema.
     */
    suspend fun verifyChallengeQuery(
        userSql: String,
        referenceSql: String,
        orderSensitive: Boolean,
        strings: AppStrings = TrStrings
    ): ChallengeVerificationResult = withContext(Dispatchers.IO) {
        val guard = SqlSecurityGuard.inspectQuery(userSql, safeModeEnabled = false)
        if (guard is SqlSecurityGuard.GuardDecision.Blocked) {
            return@withContext ChallengeVerificationResult(
                passed = false,
                feedback = guard.reason(strings),
                userResult = SqlExecutionResult.ErrorResult(strings.studioSecurityTitle, guard.reason(strings))
            )
        }

        val statements = splitSqlStatements(userSql)
        val singleStatement = statements.singleOrNull()
        val upper = singleStatement?.let { stripLeadingCommentsAndWhitespace(it).uppercase(Locale.US) }.orEmpty()
        val strippedUpper = singleStatement?.let { SqlSecurityGuard.stripCommentsAndStrings(it).uppercase(Locale.US) }.orEmpty()
        val containsMutationKeyword = Regex("\\b(INSERT|UPDATE|DELETE|DROP|ALTER|CREATE|REPLACE)\\b")
            .containsMatchIn(strippedUpper)
        if (singleStatement == null || (!upper.startsWith("SELECT") && !upper.startsWith("WITH")) || containsMutationKeyword) {
            return@withContext ChallengeVerificationResult(
                passed = false,
                feedback = strings.challengeSelectOnlyFeedback,
                userResult = SqlExecutionResult.ErrorResult(
                    title = strings.challengeSelectOnlyTitle,
                    detail = strings.challengeSelectOnlyDetail
                )
            )
        }

        val memDb = SQLiteDatabase.create(null)
        try {
            memDb.setForeignKeyConstraintsEnabled(true)
            seedStarterSchema(memDb)

            val expected = memDb.rawQuery(referenceSql, null).use { cursor ->
                cursorToQueryResult(cursor, maxRows = 500, executionTimeMs = 1L)
            }

            val startMs = SystemClock.elapsedRealtime()
            val actual = try {
                memDb.rawQuery(singleStatement, null).use { cursor ->
                    cursorToQueryResult(
                        cursor = cursor,
                        maxRows = 500,
                        executionTimeMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                    )
                }
            } catch (e: Exception) {
                val err = formatSqliteError(e.message ?: strings.sandboxErrorPrefix, strings)
                return@withContext ChallengeVerificationResult(
                    passed = false,
                    feedback = err.detail,
                    userResult = err,
                    expectedColumns = expected.columns,
                    expectedRowCount = expected.rows.size
                )
            }

            val colsMatch = actual.columns.size == expected.columns.size
            val rowsMatch = if (!colsMatch) {
                false
            } else if (orderSensitive) {
                actual.rows == expected.rows
            } else {
                actual.rows.map { it.joinToString("\u001F") }.sorted() ==
                    expected.rows.map { it.joinToString("\u001F") }.sorted()
            }

            val feedback = when {
                rowsMatch -> strings.verifyMatched(expected.rows.size)
                !colsMatch -> strings.verifyColumnMismatch(
                    expected.columns.size,
                    expected.columns.joinToString(", "),
                    actual.columns.size
                )
                actual.rows.size != expected.rows.size -> strings.verifyRowMismatch(
                    expected.rows.size,
                    actual.rows.size
                )
                orderSensitive -> strings.verifyOrderMismatch
                else -> strings.verifyValueMismatch
            }

            ChallengeVerificationResult(
                passed = rowsMatch,
                feedback = feedback,
                userResult = actual,
                expectedColumns = expected.columns,
                expectedRowCount = expected.rows.size
            )
        } finally {
            memDb.close()
        }
    }

    /**
     * Internal helper used by AutoDatabaseGenerator to atomically create a validated table
     * and populate it with parameterized ContentValues inserts inside a transaction.
     */
    internal suspend fun createAndPopulateTable(
        createTableSql: String,
        tableName: String,
        rows: List<ContentValues>,
        replaceExisting: Boolean
    ): Long = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val startMs = SystemClock.elapsedRealtime()
        db.transaction {
            if (replaceExisting) {
                db.execSQL("DROP TABLE IF EXISTS \"$tableName\";")
            }
            db.execSQL(createTableSql)
            for (cv in rows) {
                db.insertOrThrow("\"$tableName\"", null, cv)
            }
        }
        (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
    }

    private fun inspectColumns(db: SQLiteDatabase, tableName: String): List<TableColumnInfo> {
        val cols = mutableListOf<TableColumnInfo>()
        db.rawQuery("PRAGMA table_info(\"$tableName\")", null).use { cursor ->
            while (cursor.moveToNext()) {
                cols.add(
                    TableColumnInfo(
                        name = cursor.getString(1),
                        type = cursor.getString(2).ifBlank { "TEXT" },
                        isNotNull = cursor.getInt(3) == 1,
                        isPrimaryKey = cursor.getInt(5) > 0
                    )
                )
            }
        }
        return cols
    }

    private fun queryRowCount(db: SQLiteDatabase, tableName: String): Int {
        return runCatching {
            db.rawQuery("SELECT COUNT(*) FROM \"$tableName\"", null).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
        }.getOrDefault(0)
    }

    private fun queryChangesCount(db: SQLiteDatabase): Int {
        return runCatching {
            db.rawQuery("SELECT changes()", null).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
        }.getOrDefault(0)
    }

    private fun cursorToQueryResult(
        cursor: Cursor,
        maxRows: Int,
        executionTimeMs: Long
    ): SqlExecutionResult.QueryResult {
        val columnCount = cursor.columnCount
        val columns = List(columnCount) { idx -> cursor.getColumnName(idx) }
        val rows = mutableListOf<List<String>>()
        var total = 0
        var truncated = false
        while (cursor.moveToNext()) {
            total++
            if (rows.size < maxRows) {
                val row = List(columnCount) { idx ->
                    when (cursor.getType(idx)) {
                        Cursor.FIELD_TYPE_NULL -> "NULL"
                        Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(idx).toString()
                        Cursor.FIELD_TYPE_FLOAT -> {
                            val d = cursor.getDouble(idx)
                            if (d % 1.0 == 0.0) d.toLong().toString()
                            else String.format(Locale.US, "%.2f", d)
                        }
                        Cursor.FIELD_TYPE_STRING -> cursor.getString(idx)
                        Cursor.FIELD_TYPE_BLOB -> "<BLOB ${cursor.getBlob(idx).size}B>"
                        else -> ""
                    }
                }
                rows.add(row)
            } else {
                truncated = true
            }
        }
        return SqlExecutionResult.QueryResult(
            columns = columns,
            rows = rows,
            totalReturnedRows = total,
            isTruncated = truncated,
            executionTimeMs = executionTimeMs
        )
    }

    internal fun buildCommandSummary(upperSql: String, changes: Int, strings: AppStrings): String = when {
        upperSql.startsWith("INSERT") -> strings.sandboxInsertSummary(changes)
        upperSql.startsWith("UPDATE") -> strings.sandboxUpdated(changes)
        upperSql.startsWith("DELETE") -> strings.sandboxDeleted(changes)
        upperSql.startsWith("CREATE TABLE") -> strings.sandboxTableCreated
        upperSql.startsWith("CREATE INDEX") -> strings.sandboxIndexCreated
        upperSql.startsWith("CREATE VIEW") -> strings.sandboxViewCreated
        upperSql.startsWith("ALTER TABLE") -> strings.sandboxTableAltered
        upperSql.startsWith("DROP") -> strings.sandboxDropped
        else -> strings.sandboxCommandOk
    }

    private fun formatSqliteError(rawMessage: String, strings: AppStrings): SqlExecutionResult.ErrorResult {
        val lower = rawMessage.lowercase(Locale.US)
        val (title, hint) = when {
            lower.contains("no such table") -> strings.errNoSuchTableTitle to strings.hintCheckSchemaExplorer
            lower.contains("no such column") -> strings.errNoSuchColumnTitle to strings.errNoSuchColumnHint
            lower.contains("syntax error") -> strings.errSyntaxTitle to strings.errSyntaxHint
            lower.contains("unique constraint failed") -> strings.errUniqueTitle to strings.errUniqueHint
            lower.contains("foreign key constraint failed") -> strings.errForeignKeyTitle to strings.errForeignKeyHint
            lower.contains("not null constraint failed") -> strings.errNotNullTitle to strings.errNotNullHint
            else -> strings.errGenericTitle to strings.errGenericHint
        }
        return SqlExecutionResult.ErrorResult(title = title, detail = rawMessage, hint = hint)
    }

    /**
     * Splits multi-statement SQL scripts safely without splitting inside quoted literals or comments,
     * and omits comment-only/whitespace-only segments.
     */
    private fun splitSqlStatements(sql: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inSingleQuote = false
        var inDoubleQuote = false
        var i = 0
        val n = sql.length
        while (i < n) {
            val c = sql[i]
            when {
                inSingleQuote -> {
                    current.append(c)
                    if (c == '\'' && i + 1 < n && sql[i + 1] == '\'') {
                        current.append('\'')
                        i += 2
                        continue
                    }
                    if (c == '\'') inSingleQuote = false
                }
                inDoubleQuote -> {
                    current.append(c)
                    if (c == '"' && i + 1 < n && sql[i + 1] == '"') {
                        current.append('"')
                        i += 2
                        continue
                    }
                    if (c == '"') inDoubleQuote = false
                }
                c == '\'' -> {
                    inSingleQuote = true
                    current.append(c)
                }
                c == '"' -> {
                    inDoubleQuote = true
                    current.append(c)
                }
                c == '-' && i + 1 < n && sql[i + 1] == '-' -> {
                    while (i < n && sql[i] != '\n') {
                        current.append(sql[i])
                        i++
                    }
                    if (i < n) current.append(sql[i])
                }
                c == '/' && i + 1 < n && sql[i + 1] == '*' -> {
                    current.append("/*")
                    i += 2
                    while (i < n) {
                        if (sql[i] == '*' && i + 1 < n && sql[i + 1] == '/') {
                            current.append("*/")
                            i += 2
                            break
                        }
                        current.append(sql[i])
                        i++
                    }
                    continue
                }
                c == ';' -> {
                    val stmt = current.toString().trim()
                    if (stripLeadingCommentsAndWhitespace(stmt).isNotEmpty()) {
                        result.add(stmt)
                    }
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        val tail = current.toString().trim()
        if (stripLeadingCommentsAndWhitespace(tail).isNotEmpty()) {
            result.add(tail)
        }
        return result
    }

    private fun stripLeadingCommentsAndWhitespace(sql: String): String {
        var i = 0
        val n = sql.length
        while (i < n) {
            when {
                sql[i].isWhitespace() -> i++
                sql[i] == '-' && i + 1 < n && sql[i + 1] == '-' -> {
                    i += 2
                    while (i < n && sql[i] != '\n') i++
                }
                sql[i] == '/' && i + 1 < n && sql[i + 1] == '*' -> {
                    i += 2
                    while (i + 1 < n && !(sql[i] == '*' && sql[i + 1] == '/')) i++
                    i = if (i + 1 < n) i + 2 else n
                }
                else -> return sql.substring(i)
            }
        }
        return ""
    }

    private fun dropAllUserTables(db: SQLiteDatabase) {
        val tables = mutableListOf<String>()
        db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'android_%'",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) tables.add(cursor.getString(0))
        }
        tables.forEach { name ->
            db.execSQL("DROP TABLE IF EXISTS \"$name\";")
        }
    }

    private fun seedStarterSchema(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS ogrenciler (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ad_soyad TEXT NOT NULL,
                bolum TEXT NOT NULL,
                sinif INTEGER NOT NULL,
                not_ortalamasi REAL NOT NULL,
                sehir TEXT NOT NULL,
                kayit_yili INTEGER NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS dersler (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ders_kodu TEXT NOT NULL UNIQUE,
                ders_adi TEXT NOT NULL,
                kredi INTEGER NOT NULL,
                ogretim_uyesi TEXT NOT NULL,
                kategori TEXT NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS kayitlar (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ogrenci_id INTEGER NOT NULL,
                ders_id INTEGER NOT NULL,
                vize INTEGER NOT NULL,
                final_notu INTEGER NOT NULL,
                harf_notu TEXT NOT NULL,
                FOREIGN KEY (ogrenci_id) REFERENCES ogrenciler(id) ON DELETE CASCADE,
                FOREIGN KEY (ders_id) REFERENCES dersler(id) ON DELETE CASCADE
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS urunler (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                urun_adi TEXT NOT NULL,
                kategori TEXT NOT NULL,
                fiyat REAL NOT NULL,
                stok_adedi INTEGER NOT NULL,
                puan REAL NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS siparisler (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                urun_id INTEGER NOT NULL,
                musteri_adi TEXT NOT NULL,
                adet INTEGER NOT NULL,
                toplam_tutar REAL NOT NULL,
                siparis_tarihi TEXT NOT NULL,
                durum TEXT NOT NULL,
                FOREIGN KEY (urun_id) REFERENCES urunler(id) ON DELETE CASCADE
            );
            """.trimIndent()
        )

        data class SeedStudent(val adSoyad: String, val bolum: String, val sinif: Int, val ort: Double, val sehir: String, val yil: Int)
        data class SeedCourse(val kod: String, val ad: String, val kredi: Int, val hoca: String, val kategori: String)
        data class SeedEnrollment(val ogrenciId: Int, val dersId: Int, val vize: Int, val finalNotu: Int, val harf: String)
        data class SeedProduct(val ad: String, val kategori: String, val fiyat: Double, val stok: Int, val puan: Double)
        data class SeedOrder(val urunId: Int, val musteri: String, val adet: Int, val tutar: Double, val tarih: String, val durum: String)

        val ogrenciler = listOf(
            SeedStudent("Ahmet Yılmaz", "Yazılım Mühendisliği", 2, 3.85, "İstanbul", 2025),
            SeedStudent("Zeynep Karahan", "Bilgisayar Mühendisliği", 3, 3.62, "Ankara", 2024),
            SeedStudent("Ahmet Burak Yıldız", "Yazılım Mühendisliği", 2, 3.18, "İzmir", 2025),
            SeedStudent("Elif Nur Demir", "Veri Bilimi", 4, 3.91, "İstanbul", 2023),
            SeedStudent("Kerem Arslan", "Bilgisayar Mühendisliği", 1, 2.84, "Bursa", 2026),
            SeedStudent("Selin Aydın", "Yazılım Mühendisliği", 3, 3.47, "Eskişehir", 2024),
            SeedStudent("Yusuf Emre Kaya", "Veri Bilimi", 2, 3.29, "Antalya", 2025),
            SeedStudent("Merve Şahin", "Bilgisayar Mühendisliği", 4, 3.74, "Ankara", 2023),
            SeedStudent("Caner Özkan", "Yönetim Bilişim Sistemleri", 3, 2.95, "İzmir", 2024),
            SeedStudent("Defne Çelik", "Yazılım Mühendisliği", 1, 3.55, "İstanbul", 2026)
        )
        for (o in ogrenciler) {
            db.insert("ogrenciler", null, ContentValues().apply {
                put("ad_soyad", o.adSoyad)
                put("bolum", o.bolum)
                put("sinif", o.sinif)
                put("not_ortalamasi", o.ort)
                put("sehir", o.sehir)
                put("kayit_yili", o.yil)
            })
        }

        val dersler = listOf(
            SeedCourse("VTYS201", "Veri Tabanı Yönetim Sistemleri", 5, "Dr. Öğr. Üyesi Hakan Yılmaz", "Veritabanı"),
            SeedCourse("YZM104", "Veri Yapıları ve Algoritmalar", 6, "Prof. Dr. Ayşe Aksoy", "Algoritma"),
            SeedCourse("YZM212", "Mobil Uygulama Geliştirme", 4, "Doç. Dr. Murat Koç", "Yazılım"),
            SeedCourse("BLM305", "Bilgisayar Ağları", 4, "Dr. Öğr. Üyesi Deniz Kurt", "Sistem"),
            SeedCourse("VRB310", "Büyük Veri ve Analitik", 5, "Prof. Dr. Cemil Polat", "Veritabanı"),
            SeedCourse("YZM220", "Yazılım Mimarisi ve Güvenlik", 4, "Doç. Dr. Leyla Erdem", "Yazılım")
        )
        for (d in dersler) {
            db.insert("dersler", null, ContentValues().apply {
                put("ders_kodu", d.kod)
                put("ders_adi", d.ad)
                put("kredi", d.kredi)
                put("ogretim_uyesi", d.hoca)
                put("kategori", d.kategori)
            })
        }

        val kayitlar = listOf(
            SeedEnrollment(1, 1, 92, 96, "AA"),
            SeedEnrollment(1, 3, 88, 94, "AA"),
            SeedEnrollment(2, 1, 84, 88, "BA"),
            SeedEnrollment(2, 2, 79, 85, "BB"),
            SeedEnrollment(3, 1, 70, 76, "CB"),
            SeedEnrollment(4, 1, 95, 98, "AA"),
            SeedEnrollment(4, 5, 90, 92, "AA"),
            SeedEnrollment(5, 2, 62, 68, "CC"),
            SeedEnrollment(6, 3, 82, 86, "BA"),
            SeedEnrollment(7, 5, 76, 82, "BB"),
            SeedEnrollment(8, 4, 88, 90, "AA"),
            SeedEnrollment(9, 1, 64, 72, "CC"),
            SeedEnrollment(10, 2, 85, 89, "BA")
        )
        for (k in kayitlar) {
            db.insert("kayitlar", null, ContentValues().apply {
                put("ogrenci_id", k.ogrenciId)
                put("ders_id", k.dersId)
                put("vize", k.vize)
                put("final_notu", k.finalNotu)
                put("harf_notu", k.harf)
            })
        }

        val urunler = listOf(
            SeedProduct("Mekanik Klavye Pro", "Donanım", 3490.0, 42, 4.8),
            SeedProduct("UltraWide Monitör 34", "Donanım", 14250.0, 12, 4.9),
            SeedProduct("NVMe SSD 2TB", "Depolama", 4890.0, 28, 4.7),
            SeedProduct("Kablosuz Ergonomik Fare", "Donanım", 1650.0, 65, 4.6),
            SeedProduct("USB-C Docking Hub", "Aksesuar", 1290.0, 51, 4.5),
            SeedProduct("Gürültü Önleyici Kulaklık", "Ses", 5990.0, 19, 4.8),
            SeedProduct("Taşınabilir SSD 1TB", "Depolama", 2790.0, 34, 4.6),
            SeedProduct("Laptop Alüminyum Stand", "Aksesuar", 890.0, 80, 4.4)
        )
        for (u in urunler) {
            db.insert("urunler", null, ContentValues().apply {
                put("urun_adi", u.ad)
                put("kategori", u.kategori)
                put("fiyat", u.fiyat)
                put("stok_adedi", u.stok)
                put("puan", u.puan)
            })
        }

        val siparisler = listOf(
            SeedOrder(1, "Emre Koç", 2, 6980.0, "2026-11-12", "Teslim Edildi"),
            SeedOrder(2, "Seda Arıkan", 1, 14250.0, "2026-11-15", "Teslim Edildi"),
            SeedOrder(3, "Kaan Demirci", 3, 14670.0, "2026-11-18", "Kargoda"),
            SeedOrder(4, "Nilüfer Güneş", 2, 3300.0, "2026-11-20", "Teslim Edildi"),
            SeedOrder(6, "Tarik Öztürk", 1, 5990.0, "2026-11-24", "Hazırlanıyor"),
            SeedOrder(7, "Buse Tekin", 2, 5580.0, "2026-11-28", "Teslim Edildi"),
            SeedOrder(5, "Oğuzhan Şen", 4, 5160.0, "2026-12-01", "Kargoda")
        )
        for (s in siparisler) {
            db.insert("siparisler", null, ContentValues().apply {
                put("urun_id", s.urunId)
                put("musteri_adi", s.musteri)
                put("adet", s.adet)
                put("toplam_tutar", s.tutar)
                put("siparis_tarihi", s.tarih)
                put("durum", s.durum)
            })
        }
    }
}
