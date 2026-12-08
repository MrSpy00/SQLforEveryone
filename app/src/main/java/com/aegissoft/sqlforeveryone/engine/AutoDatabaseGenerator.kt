package com.aegissoft.sqlforeveryone.engine

import android.content.ContentValues
import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.EnStrings
import com.aegissoft.sqlforeveryone.i18n.Language
import com.aegissoft.sqlforeveryone.i18n.TrStrings
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

enum class SqlColumnType(val sqlName: String, val isNumeric: Boolean) {
    INTEGER("INTEGER", true),
    REAL("REAL", true),
    TEXT("TEXT", false)
}

data class GeneratedColumnSpec(
    val name: String,
    val type: SqlColumnType
)

data class AutoDbGenerationConfig(
    val tableName: String,
    val numericColumnCount: Int,
    val textColumnCount: Int,
    val rowCount: Int,
    val domain: GeneratorDomain,
    val columns: List<GeneratedColumnSpec>,
    val replaceExisting: Boolean = true
)

data class GeneratedDatabaseResult(
    val tableName: String,
    val domain: GeneratorDomain,
    val numericCount: Int,
    val textCount: Int,
    val rowCount: Int,
    val columns: List<GeneratedColumnSpec>,
    val createTableSql: String,
    val sampleInsertSql: String,
    val previewHeaders: List<String>,
    val previewRows: List<List<String>>,
    val executionTimeMs: Long
)

/**
 * Automatic SQLite database & realistic Turkish sample data generator.
 *
 * Accepts exact numeric and text column counts, synthesizes a valid normalized SQLite table
 * schema with an auto-incrementing `id` primary key, populates it using parameterized
 * `ContentValues` inside an atomic SQLite transaction, and returns formatted DDL/DML + live rows.
 */
class AutoDatabaseGenerator(private val sandboxEngine: SqlSandboxEngine) {

    private data class NumericTemplate(
        val columnName: String,
        val type: SqlColumnType,
        val min: Double,
        val max: Double,
        val decimals: Int = 0
    )

    private data class TextTemplate(
        val columnName: String,
        val values: List<String>
    )

    fun buildDefaultColumns(
        domain: GeneratorDomain,
        numericCount: Int,
        textCount: Int,
        language: Language = Language.TURKISH
    ): List<GeneratedColumnSpec> {
        val safeNum = numericCount.coerceIn(0, 15)
        val safeText = textCount.coerceIn(0, 15)
        val numericTemplates = numericTemplatesFor(domain)
        val textTemplates = textTemplatesFor(domain, language)
        val specs = mutableListOf<GeneratedColumnSpec>()

        for (i in 0 until safeNum) {
            val tpl = numericTemplates.getOrNull(i)
            val fallbackPrefix = if (language == Language.ENGLISH) "numeric_field" else "sayisal_alan"
            val name = tpl?.columnName ?: "${fallbackPrefix}_${i + 1}"
            val type = tpl?.type ?: if (i % 3 == 1) SqlColumnType.REAL else SqlColumnType.INTEGER
            specs.add(GeneratedColumnSpec(name = name, type = type))
        }
        for (i in 0 until safeText) {
            val tpl = textTemplates.getOrNull(i)
            val fallbackPrefix = if (language == Language.ENGLISH) "text_field" else "metin_alan"
            val name = tpl?.columnName ?: "${fallbackPrefix}_${i + 1}"
            specs.add(GeneratedColumnSpec(name = name, type = SqlColumnType.TEXT))
        }
        return specs
    }

    fun validateConfig(config: AutoDbGenerationConfig, strings: AppStrings = TrStrings): String? {
        val tableError = SqlSecurityGuard.validateIdentifier(config.tableName, strings)
        if (tableError != null) return strings.errInvalidTableName(tableError)
        if (config.tableName.lowercase(Locale.US) in SqlSandboxEngine.BUILT_IN_TABLES) {
            return strings.errBuiltinTable(config.tableName)
        }
        if (config.numericColumnCount + config.textColumnCount < 1) {
            return strings.errNeedOneField
        }
        if (config.columns.isEmpty()) {
            return strings.errEmptyColumns
        }
        if (config.rowCount !in 1..200) {
            return strings.errRowRange
        }
        val seen = mutableSetOf("id")
        for (col in config.columns) {
            val err = SqlSecurityGuard.validateIdentifier(col.name, strings)
            if (err != null) return strings.errInvalidColumn(col.name, err)
            val lower = col.name.lowercase(Locale.US)
            if (!seen.add(lower)) {
                return strings.errDuplicateColumn(col.name)
            }
        }
        return null
    }

    suspend fun generateDatabase(
        config: AutoDbGenerationConfig,
        strings: AppStrings = TrStrings
    ): Result<GeneratedDatabaseResult> {
        val validationError = validateConfig(config, strings)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        val createSql = buildCreateTableSql(config.tableName, config.columns)
        val numericTemplates = numericTemplatesFor(config.domain)
        val textTemplates = textTemplatesFor(config.domain, strings.language)
        val rng = Random(System.currentTimeMillis())

        val contentValuesList = mutableListOf<ContentValues>()
        val sampleInsertLines = mutableListOf<String>()

        // Post-increment already yields the 0-based template index for each column.
        var numericIdx = 0
        var textIdx = 0
        val columnTemplateIndex = config.columns.map { spec ->
            if (spec.type.isNumeric) numericIdx++ else textIdx++
        }

        for (rowIdx in 0 until config.rowCount) {
            val cv = ContentValues()
            val literalValues = mutableListOf<String>()

            config.columns.forEachIndexed { colIndex, spec ->
                val groupIdx = columnTemplateIndex[colIndex]
                if (spec.type == SqlColumnType.INTEGER) {
                    val tpl = numericTemplates.getOrNull(groupIdx)
                    val min = tpl?.min?.toInt() ?: 10
                    val max = tpl?.max?.toInt() ?: 1000
                    val value = rng.nextInt(min, (max + 1).coerceAtLeast(min + 1))
                    cv.put(spec.name, value)
                    literalValues.add(value.toString())
                } else if (spec.type == SqlColumnType.REAL) {
                    val tpl = numericTemplates.getOrNull(groupIdx)
                    val min = tpl?.min ?: 1.0
                    val max = tpl?.max ?: 500.0
                    val raw = min + rng.nextDouble() * (max - min)
                    val rounded = (raw * 100.0).roundToInt() / 100.0
                    cv.put(spec.name, rounded)
                    literalValues.add(String.format(Locale.US, "%.2f", rounded))
                } else {
                    val tpl = textTemplates.getOrNull(groupIdx)
                    val value = if (tpl != null) {
                        val base = tpl.values[(rowIdx + rng.nextInt(tpl.values.size)) % tpl.values.size]
                        if (config.rowCount > tpl.values.size && groupIdx == 0) "$base #${rowIdx + 1}" else base
                    } else {
                        val recordPrefix = if (strings.language == Language.ENGLISH) "Record" else "Kayıt"
                        "${recordPrefix}_${groupIdx + 1}_${rowIdx + 1}"
                    }
                    cv.put(spec.name, value)
                    val escaped = value.replace("'", "''")
                    literalValues.add("'$escaped'")
                }
            }
            contentValuesList.add(cv)

            if (rowIdx < 5) {
                val colNames = config.columns.joinToString(", ") { it.name }
                val vals = literalValues.joinToString(", ")
                sampleInsertLines.add("INSERT INTO ${config.tableName} ($colNames)\nVALUES ($vals);")
            }
        }

        if (config.rowCount > 5) {
            val remaining = config.rowCount - 5
            sampleInsertLines.add(
                if (strings.language == Language.ENGLISH) {
                    "-- ... and $remaining more sample rows added automatically."
                } else {
                    "-- ... ve $remaining adet ek örnek kayıt daha otomatik olarak eklendi."
                }
            )
        }

        return runCatching {
            val elapsedMs = sandboxEngine.createAndPopulateTable(
                createTableSql = createSql,
                tableName = config.tableName,
                rows = contentValuesList,
                replaceExisting = config.replaceExisting
            )

            val previewResult = sandboxEngine.previewTable(config.tableName, limit = 50, strings = strings)
            val (headers, previewRows) = when (previewResult) {
                is SqlExecutionResult.QueryResult -> previewResult.columns to previewResult.rows
                else -> (listOf("id") + config.columns.map { it.name }) to emptyList()
            }

            GeneratedDatabaseResult(
                tableName = config.tableName,
                domain = config.domain,
                numericCount = config.columns.count { it.type.isNumeric },
                textCount = config.columns.count { !it.type.isNumeric },
                rowCount = config.rowCount,
                columns = config.columns,
                createTableSql = createSql,
                sampleInsertSql = sampleInsertLines.joinToString("\n\n"),
                previewHeaders = headers,
                previewRows = previewRows,
                executionTimeMs = elapsedMs
            )
        }
    }

    fun buildCreateTableSql(tableName: String, columns: List<GeneratedColumnSpec>): String {
        val defs = buildList {
            add("    id INTEGER PRIMARY KEY AUTOINCREMENT")
            columns.forEach { col ->
                add("    ${col.name} ${col.type.sqlName} NOT NULL")
            }
        }
        return "CREATE TABLE $tableName (\n${defs.joinToString(",\n")}\n);"
    }

    private fun numericTemplatesFor(domain: GeneratorDomain): List<NumericTemplate> = when (domain) {
        GeneratorDomain.UNIVERSITE -> listOf(
            NumericTemplate("ogrenci_no", SqlColumnType.INTEGER, 251900001.0, 251999999.0),
            NumericTemplate("not_ortalamasi", SqlColumnType.REAL, 2.00, 4.00, 2),
            NumericTemplate("sinif", SqlColumnType.INTEGER, 1.0, 4.0),
            NumericTemplate("kredi_toplami", SqlColumnType.INTEGER, 24.0, 180.0),
            NumericTemplate("vize_notu", SqlColumnType.INTEGER, 45.0, 100.0),
            NumericTemplate("final_notu", SqlColumnType.INTEGER, 50.0, 100.0),
            NumericTemplate("devamsizlik", SqlColumnType.INTEGER, 0.0, 8.0),
            NumericTemplate("kayit_yili", SqlColumnType.INTEGER, 2021.0, 2026.0)
        )
        GeneratorDomain.E_TICARET -> listOf(
            NumericTemplate("fiyat_tl", SqlColumnType.REAL, 149.90, 24990.00, 2),
            NumericTemplate("stok_adedi", SqlColumnType.INTEGER, 5.0, 450.0),
            NumericTemplate("degerlendirme", SqlColumnType.REAL, 3.40, 5.00, 2),
            NumericTemplate("indirim_orani", SqlColumnType.INTEGER, 0.0, 40.0),
            NumericTemplate("satis_adedi", SqlColumnType.INTEGER, 12.0, 1800.0),
            NumericTemplate("garanti_ay", SqlColumnType.INTEGER, 12.0, 36.0),
            NumericTemplate("agirlik_gram", SqlColumnType.INTEGER, 120.0, 4800.0),
            NumericTemplate("kargo_suresi", SqlColumnType.INTEGER, 1.0, 5.0)
        )
        GeneratorDomain.KUTUPHANE -> listOf(
            NumericTemplate("sayfa_sayisi", SqlColumnType.INTEGER, 110.0, 920.0),
            NumericTemplate("basim_yili", SqlColumnType.INTEGER, 1985.0, 2026.0),
            NumericTemplate("raf_no", SqlColumnType.INTEGER, 1.0, 45.0),
            NumericTemplate("kopya_adedi", SqlColumnType.INTEGER, 1.0, 14.0),
            NumericTemplate("odunc_sayisi", SqlColumnType.INTEGER, 0.0, 220.0),
            NumericTemplate("okur_puani", SqlColumnType.REAL, 3.20, 5.00, 2),
            NumericTemplate("baski_no", SqlColumnType.INTEGER, 1.0, 18.0)
        )
        GeneratorDomain.SAGLIK -> listOf(
            NumericTemplate("hasta_yasi", SqlColumnType.INTEGER, 18.0, 78.0),
            NumericTemplate("nabiz", SqlColumnType.INTEGER, 58.0, 102.0),
            NumericTemplate("vucut_isisi", SqlColumnType.REAL, 36.10, 38.40, 2),
            NumericTemplate("sistolik_basinc", SqlColumnType.INTEGER, 105.0, 145.0),
            NumericTemplate("diyastolik_basinc", SqlColumnType.INTEGER, 65.0, 95.0),
            NumericTemplate("boy_cm", SqlColumnType.INTEGER, 155.0, 195.0),
            NumericTemplate("kilo_kg", SqlColumnType.REAL, 52.0, 105.0, 2)
        )
        GeneratorDomain.KURUMSAL -> listOf(
            NumericTemplate("maas_tl", SqlColumnType.REAL, 38000.0, 145000.0, 2),
            NumericTemplate("kidem_yili", SqlColumnType.INTEGER, 1.0, 16.0),
            NumericTemplate("performans_puani", SqlColumnType.REAL, 65.0, 99.5, 2),
            NumericTemplate("izin_gunu", SqlColumnType.INTEGER, 0.0, 22.0),
            NumericTemplate("proje_sayisi", SqlColumnType.INTEGER, 1.0, 14.0),
            NumericTemplate("prim_orani", SqlColumnType.INTEGER, 5.0, 25.0),
            NumericTemplate("sicil_no", SqlColumnType.INTEGER, 10001.0, 99999.0)
        )
        GeneratorDomain.OZEL -> listOf(
            NumericTemplate("deger_sayisi", SqlColumnType.INTEGER, 10.0, 999.0),
            NumericTemplate("oran_puani", SqlColumnType.REAL, 1.0, 100.0, 2),
            NumericTemplate("miktar", SqlColumnType.INTEGER, 1.0, 500.0),
            NumericTemplate("tutar", SqlColumnType.REAL, 50.0, 5000.0, 2),
            NumericTemplate("sira_no", SqlColumnType.INTEGER, 1.0, 100.0),
            NumericTemplate("yil", SqlColumnType.INTEGER, 2020.0, 2026.0)
        )
    }

    private fun textTemplatesFor(domain: GeneratorDomain, language: Language = Language.TURKISH): List<TextTemplate> =
        if (language == Language.ENGLISH) textTemplatesEn(domain) else textTemplatesTr(domain)

    private fun textTemplatesEn(domain: GeneratorDomain): List<TextTemplate> = when (domain) {
        GeneratorDomain.UNIVERSITE -> listOf(
            TextTemplate("ad_soyad", listOf("Ethan Brooks", "Zoe Bennett", "Marcus Reed", "Irene Wells", "Kevin Chase", "Dora Hayes", "Evan Ortiz", "Sue Larson", "Matt Shore", "Ella Kane")),
            TextTemplate("bolum", listOf("Software Engineering", "Computer Engineering", "Data Science", "Artificial Intelligence Engineering", "Management Information Systems")),
            TextTemplate("sehir", listOf("Boston", "Austin", "Seattle", "Denver", "Chicago", "San Diego", "Portland", "Dallas")),
            TextTemplate("danisman", listOf("Dr. Howard Miles", "Prof. Alice Ashton", "Assoc. Mark Cole", "Dr. Dana Kurt", "Prof. Cecil Platt")),
            TextTemplate("burs_durumu", listOf("Full Scholarship", "50% Scholarship", "Merit Scholarship", "State Quota")),
            TextTemplate("donem", listOf("Fall 2026", "Spring 2026", "Summer School 2026"))
        )
        GeneratorDomain.E_TICARET -> listOf(
            TextTemplate("urun_adi", listOf("Mechanical Keyboard", "4K IPS Monitor", "NVMe M.2 SSD", "Wireless Headphones", "Aluminum Laptop Stand", "USB-C Hub", "Ergonomic Mouse", "1080p Webcam", "Smart Desk Lamp", "750W Power Supply")),
            TextTemplate("kategori", listOf("Hardware", "Storage", "Peripherals", "Audio Systems", "Accessories", "Networking")),
            TextTemplate("marka", listOf("aegisTech", "NordicCore", "VertexLab", "ApexLine", "ChronoGear", "PulseWorks")),
            TextTemplate("depo_sehri", listOf("Boston", "Austin", "Seattle", "Denver", "Chicago")),
            TextTemplate("durum", listOf("In Stock", "Fast Shipping", "Last Units", "Pre-Order")),
            TextTemplate("tedarikci", listOf("Northline Supply", "Harbor Systems", "Westgate Tech", "Capital Logistics"))
        )
        GeneratorDomain.KUTUPHANE -> listOf(
            TextTemplate("kitap_adi", listOf("Foundations of Database Systems", "Clean Code Architecture", "Distributed Data Engineering", "Algorithm Design Principles", "Relational Algebra and SQL", "Modern Operating Systems", "Software Security Guide", "Network Protocols Atlas")),
            TextTemplate("yazar", listOf("Dr. Selim Karaca", "Prof. Nina Ellis", "Howard Sloane", "Carol Blake", "Owen Yarrow", "Melvin Tasker")),
            TextTemplate("tur", listOf("Computer Science", "Databases", "Software Engineering", "Systems Architecture", "Data Science")),
            TextTemplate("dil", listOf("English", "German", "French")),
            TextTemplate("yayinevi", listOf("Academy Press", "Technical Bookstore", "Science Publishing", "Engineering Press")),
            TextTemplate("durum", listOf("On Shelf", "Checked Out", "Reserved"))
        )
        GeneratorDomain.SAGLIK -> listOf(
            TextTemplate("hasta_adi", listOf("Adam Foster", "Fiona Yates", "Michael Cross", "Alice Dawson", "Martin Shine", "Helen Ashton", "Alan Porter", "Zara Keene")),
            TextTemplate("poliklinik", listOf("Internal Medicine", "Cardiology", "Neurology", "Orthopedics", "Ophthalmology", "Otolaryngology")),
            TextTemplate("hekim", listOf("Dr. Steven Ash", "Prof. Dr. Melinda Ackers", "Assoc. Dr. Barry Ussher", "Dr. Yara Tune")),
            TextTemplate("kan_grubu", listOf("A Rh+", "B Rh+", "0 Rh+", "AB Rh+", "A Rh-", "0 Rh-")),
            TextTemplate("randevu_durumu", listOf("Completed", "Confirmed", "Awaiting Review"))
        )
        GeneratorDomain.KURUMSAL -> listOf(
            TextTemplate("calisan_adi", listOf("Oscar Klein", "Grace Tolan", "Simon Acker", "Toby Isher", "Victor Gale", "Cora Yule", "Troy Eren", "Eva Soden")),
            TextTemplate("departman", listOf("Software Development", "Data Engineering", "Cybersecurity", "Product Management", "Cloud Infrastructure", "Quality Assurance")),
            TextTemplate("unvan", listOf("Senior Engineer", "Backend Developer", "Database Administrator", "Mobile Developer", "Systems Architect")),
            TextTemplate("ofis", listOf("Boston Tech Park", "Austin Campus", "Seattle Hub", "Remote Hybrid")),
            TextTemplate("calisma_tipi", listOf("Full Time", "Hybrid", "Remote"))
        )
        GeneratorDomain.OZEL -> listOf(
            TextTemplate("baslik", listOf("Alpha Record", "Beta Record", "Gamma Record", "Delta Record", "Epsilon Record", "Zeta Record", "Sigma Record", "Omega Record")),
            TextTemplate("kategori", listOf("Group A", "Group B", "Group C", "Group D")),
            TextTemplate("durum", listOf("Active", "Pending", "Approved", "Archived")),
            TextTemplate("konum", listOf("Boston", "Austin", "Seattle", "Chicago", "Denver")),
            TextTemplate("aciklama", listOf("Auto-generated sample text data", "Standard record for test queries", "Sample relational analysis row"))
        )
    }

    private fun textTemplatesTr(domain: GeneratorDomain): List<TextTemplate> = when (domain) {
        GeneratorDomain.UNIVERSITE -> listOf(
            TextTemplate("ad_soyad", listOf("Emirhan Kaya", "Zeynep Aktaş", "Burak Demir", "İrem Yılmaz", "Kerem Çelik", "Duru Aydın", "Efe Öztürk", "Sude Arslan", "Mert Şahin", "Elif Koç")),
            TextTemplate("bolum", listOf("Yazılım Mühendisliği", "Bilgisayar Mühendisliği", "Veri Bilimi", "Yapay Zeka Mühendisliği", "Yönetim Bilişim Sistemleri")),
            TextTemplate("sehir", listOf("İstanbul", "Ankara", "İzmir", "Eskişehir", "Bursa", "Antalya", "Trabzon", "Konya")),
            TextTemplate("danisman", listOf("Dr. Hakan Yılmaz", "Prof. Ayşe Aksoy", "Doç. Murat Koç", "Dr. Deniz Kurt", "Prof. Cemil Polat")),
            TextTemplate("burs_durumu", listOf("Tam Burslu", "Yüzde 50 Burslu", "Başarı Burslu", "Devlet Kontenjanı")),
            TextTemplate("donem", listOf("Güz 2026", "Bahar 2026", "Yaz Okulu 2026"))
        )
        GeneratorDomain.E_TICARET -> listOf(
            TextTemplate("urun_adi", listOf("Mekanik Klavye", "4K IPS Monitör", "NVMe M.2 SSD", "Kablosuz Kulaklık", "Alüminyum Laptop Standı", "USB-C Çoklayıcı", "Ergonomik Fare", "Webcam 1080p", "Akıllı Masa Lambası", "Güç Kaynağı 750W")),
            TextTemplate("kategori", listOf("Donanım", "Depolama", "Çevre Birimleri", "Ses Sistemleri", "Aksesuar", "Ağ Ürünleri")),
            TextTemplate("marka", listOf("aegisTech", "NordicCore", "VertexLab", "ApexLine", "ChronoGear", "PulseWorks")),
            TextTemplate("depo_sehri", listOf("İstanbul", "Ankara", "İzmir", "Kocaeli", "Bursa")),
            TextTemplate("durum", listOf("Stokta", "Hızlı Kargo", "Son Ürünler", "Ön Sipariş")),
            TextTemplate("tedarikci", listOf("Anadolu Dağıtım", "Marmara Bilişim", "Ege Teknoloji", "Başkent Lojistik"))
        )
        GeneratorDomain.KUTUPHANE -> listOf(
            TextTemplate("kitap_adi", listOf("Veritabanı Sistemlerinin Temelleri", "Temiz Kod Mimarisi", "Dağıtık Veri Mühendisliği", "Algoritma Tasarım İlkeleri", "İlişkisel Cebir ve SQL", "Modern İşletim Sistemleri", "Yazılım Güvenliği Rehberi", "Ağ Protokolleri Atlası")),
            TextTemplate("yazar", listOf("Dr. Selim Karaca", "Prof. Nilgün Er", "Hakan Soylu", "Canan Bilgin", "Okan Yavuz", "Melih Taşkın")),
            TextTemplate("tur", listOf("Bilgisayar Bilimleri", "Veritabanı", "Yazılım Mühendisliği", "Sistem Mimarisi", "Veri Bilimi")),
            TextTemplate("dil", listOf("Türkçe", "İngilizce", "Almanca")),
            TextTemplate("yayinevi", listOf("Akademi Basım", "Teknik Kitabevi", "Bilim Yayıncılık", "Mühendislik Yayınları")),
            TextTemplate("durum", listOf("Rafta", "Ödünç Verildi", "Rezerve"))
        )
        GeneratorDomain.SAGLIK -> listOf(
            TextTemplate("hasta_adi", listOf("Ahmet Özdemir", "Fatma Yalçın", "Mustafa Kılıç", "Ayşe Doğan", "Mehmet Şimşek", "Hatice Aslan", "Ali Polat", "Zehra Keskin")),
            TextTemplate("poliklinik", listOf("Dahiliye", "Kardiyoloji", "Nöroloji", "Ortopedi", "Göz Hastalıkları", "Kulak Burun Boğaz")),
            TextTemplate("hekim", listOf("Uzm. Dr. Serkan Ateş", "Prof. Dr. Meltem Ak", "Doç. Dr. Barış Uslu", "Op. Dr. Yasemin Tunç")),
            TextTemplate("kan_grubu", listOf("A Rh+", "B Rh+", "0 Rh+", "AB Rh+", "A Rh-", "0 Rh-")),
            TextTemplate("randevu_durumu", listOf("Tamamlandı", "Onaylandı", "Kontrol Bekliyor"))
        )
        GeneratorDomain.KURUMSAL -> listOf(
            TextTemplate("calisan_adi", listOf("Onur Kalkan", "Gizem Toprak", "Sinan Acar", "Tuğba Işık", "Volkan Güler", "Ceren Yüksel", "Tolga Eren", "Ece Soydan")),
            TextTemplate("departman", listOf("Yazılım Geliştirme", "Veri Mühendisliği", "Siber Güvenlik", "Ürün Yönetimi", "Bulut Altyapı", "Kalite Güvence")),
            TextTemplate("unvan", listOf("Kıdemli Mühendis", "Backend Geliştirici", "Veritabanı Yöneticisi", "Mobil Geliştirici", "Sistem Mimarı")),
            TextTemplate("ofis", listOf("İstanbul Teknopark", "Ankara ODTÜ", "İzmir Bilimpark", "Hibrit Çalışma")),
            TextTemplate("calisma_tipi", listOf("Tam Zamanlı", "Hibrit", "Uzaktan"))
        )
        GeneratorDomain.OZEL -> listOf(
            TextTemplate("baslik", listOf("Alfa Kaydı", "Beta Kaydı", "Gama Kaydı", "Delta Kaydı", "Epsilon Kaydı", "Zeta Kaydı", "Sigma Kaydı", "Omega Kaydı")),
            TextTemplate("kategori", listOf("Grup A", "Grup B", "Grup C", "Grup D")),
            TextTemplate("durum", listOf("Aktif", "Beklemede", "Onaylandı", "Arşivlendi")),
            TextTemplate("konum", listOf("İstanbul", "Ankara", "İzmir", "Bursa", "Antalya")),
            TextTemplate("aciklama", listOf("Otomatik üretilen örnek metin verisi", "Test sorguları için standart kayıt", "İlişkisel analiz örnek satırı"))
        )
    }
}
