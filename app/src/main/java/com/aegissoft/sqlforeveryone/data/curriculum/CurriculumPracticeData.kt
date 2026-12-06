package com.aegissoft.sqlforeveryone.data.curriculum

object CurriculumPracticeData {

    val quizzes: List<TopicQuiz> = listOf(
        TopicQuiz(
            id = "quiz_sql_basics",
            title = "SQL Temelleri ve Filtreleme",
            subtitle = "SELECT, DISTINCT, WHERE, LIKE, BETWEEN ve ORDER BY",
            category = LessonCategory.TEMEL,
            difficulty = DifficultyLevel.KOLAY,
            questions = listOf(
                QuizQuestion(
                    id = "q_b1",
                    prompt = "Bir sütundaki yinelenen değerleri kaldırarak yalnızca benzersiz kayıtları listelemek için hangi anahtar kelime kullanılır?",
                    options = listOf("UNIQUE", "DISTINCT", "GROUP", "ONLY"),
                    correctIndex = 1,
                    explanation = "SELECT DISTINCT komutu, belirtilen sütun veya sütun bileşimindeki tekrar eden satırları tekilleştirir."
                ),
                QuizQuestion(
                    id = "q_b2",
                    prompt = "Aşağıdaki LIKE desenlerinden hangisi 'Veri' kelimesiyle başlayan tüm metinleri eşleştirir?",
                    options = listOf("'%Veri'", "'_Veri_'", "'Veri%'", "'*Veri*'"),
                    correctIndex = 2,
                    explanation = "SQL'de '%' joker karakteri sıfır veya daha fazla karakteri temsil eder. 'Veri%' ifadesi Veri ile başlayan tüm metinleri bulur."
                ),
                QuizQuestion(
                    id = "q_b3",
                    prompt = "ORDER BY ifadesinde sıralama yönü belirtilmezse SQL varsayılan olarak hangi düzeni uygular?",
                    options = listOf("DESC (Azalan)", "RANDOM (Rastgele)", "ASC (Artan)", "Hata verir"),
                    correctIndex = 2,
                    explanation = "ORDER BY varsayılan olarak artan (ASC — küçükten büyüğe / A'dan Z'ye) sıralama yapar."
                ),
                QuizQuestion(
                    id = "q_b4",
                    prompt = "Aşağıdaki sorgu hangi kayıtları döndürür?",
                    codeSnippet = "SELECT urun_adi FROM urunler\nWHERE fiyat BETWEEN 1000 AND 2000;",
                    options = listOf(
                        "Fiyatı 1000'den büyük ve 2000'den küçük olanlar (sınırlar hariç)",
                        "Fiyatı 1000 ile 2000 dahil arasında olanlar",
                        "Fiyatı yalnızca 1000 veya 2000 olanlar",
                        "Fiyatı 1000'den küçük olanlar"
                    ),
                    correctIndex = 1,
                    explanation = "SQL'de BETWEEN operatörü hem alt sınırı hem üst sınırı dahil eder (fiyat >= 1000 AND fiyat <= 2000)."
                ),
                QuizQuestion(
                    id = "q_b5",
                    prompt = "NULL (boş) değerleri kontrol etmek için doğru SQL yazımı hangisidir?",
                    options = listOf("WHERE telefon = NULL", "WHERE telefon == NULL", "WHERE telefon IS NULL", "WHERE telefon IN (NULL)"),
                    correctIndex = 2,
                    explanation = "SQL'de NULL bilinmeyen değeri temsil eder ve '=' ile karşılaştırılamaz; mutlaka IS NULL veya IS NOT NULL kullanılır."
                )
            )
        ),
        TopicQuiz(
            id = "quiz_joins_groups",
            title = "JOIN, Gruplama ve Alt Sorgular",
            subtitle = "INNER/LEFT JOIN, GROUP BY, HAVING ve toplama fonksiyonları",
            category = LessonCategory.SORGULAMA,
            difficulty = DifficultyLevel.ORTA,
            questions = listOf(
                QuizQuestion(
                    id = "q_j1",
                    prompt = "GROUP BY ile oluşturulmuş gruplar üzerinde COUNT(*) > 3 gibi bir koşul uygulamak için hangi cümle kullanılır?",
                    options = listOf("WHERE", "HAVING", "FILTER", "ORDER BY"),
                    correctIndex = 1,
                    explanation = "WHERE gruplama öncesinde tekil satırları filtreler; toplama fonksiyonlarıyla oluşan gruplar ise HAVING ile filtrelenir."
                ),
                QuizQuestion(
                    id = "q_j2",
                    prompt = "Sol tablodaki tüm kayıtları koruyup sağ tabloda karşılığı olmayanlar için NULL döndüren birleştirme türü hangisidir?",
                    options = listOf("INNER JOIN", "CROSS JOIN", "LEFT JOIN", "SELF JOIN"),
                    correctIndex = 2,
                    explanation = "LEFT JOIN (LEFT OUTER JOIN) sol tablodaki her satırı sonuçta tutar; sağ tabloda eşleşme yoksa ilgili alanları NULL doldurur."
                ),
                QuizQuestion(
                    id = "q_j3",
                    prompt = "Bir SQL sorgusunun mantıksal yürütme sırası hangisidir?",
                    options = listOf(
                        "SELECT -> FROM -> WHERE -> GROUP BY",
                        "FROM -> WHERE -> GROUP BY -> HAVING -> SELECT -> ORDER BY",
                        "FROM -> SELECT -> WHERE -> HAVING -> ORDER BY",
                        "WHERE -> FROM -> GROUP BY -> SELECT -> LIMIT"
                    ),
                    correctIndex = 1,
                    explanation = "Veritabanı motoru önce FROM ile tabloları belirler, WHERE ile satırları eler, GROUP BY ile gruplar, HAVING ile grupları süzer, ardından SELECT ve ORDER BY uygular."
                ),
                QuizQuestion(
                    id = "q_j4",
                    prompt = "COUNT(*) ile COUNT(sutun_adi) arasındaki temel fark nedir?",
                    options = listOf(
                        "Hiçbir fark yoktur",
                        "COUNT(*) NULL içeren satırları da sayar, COUNT(sutun_adi) NULL değerleri atlar",
                        "COUNT(sutun_adi) yalnızca benzersiz değerleri sayar",
                        "COUNT(*) yalnızca sayısal sütunlarda çalışır"
                    ),
                    correctIndex = 1,
                    explanation = "COUNT(*) tablodaki toplam satır sayısını verirken, COUNT(sutun_adi) ilgili sütunda NULL olmayan kayıt sayısını döndürür."
                ),
                QuizQuestion(
                    id = "q_j5",
                    prompt = "WITH anahtar kelimesi ile tanımlanan geçici adlandırılmış sonuç kümesine ne ad verilir?",
                    options = listOf("Trigger", "Stored Procedure", "CTE (Common Table Expression)", "Cursor"),
                    correctIndex = 2,
                    explanation = "WITH bloğuyla tanımlanan ifadeler CTE (Ortak Tablo İfadesi) olarak adlandırılır ve karmaşık sorguları modüler kılar."
                )
            )
        ),
        TopicQuiz(
            id = "quiz_ddl_normalization",
            title = "Veritabanı Tasarımı ve Normalizasyon",
            subtitle = "DDL komutları, anahtarlar, 1NF / 2NF / 3NF ilkeleri",
            category = LessonCategory.TASARIM,
            difficulty = DifficultyLevel.ORTA,
            questions = listOf(
                QuizQuestion(
                    id = "q_n1",
                    prompt = "Bir tabloda her hücrenin tek ve bölünemez (atomik) değer içermesini zorunlu kılan normal form hangisidir?",
                    options = listOf("1NF", "2NF", "3NF", "BCNF"),
                    correctIndex = 0,
                    explanation = "Birinci Normal Form (1NF), çoklu değer listeleri veya tekrar eden sütun grupları olmadan her hücrenin atomik olmasını gerektirir."
                ),
                QuizQuestion(
                    id = "q_n2",
                    prompt = "Anahtar olmayan bir sütunun başka bir anahtar olmayan sütuna bağımlı olması (geçişli bağımlılık) hangi normal formu ihlal eder?",
                    options = listOf("1NF", "2NF", "3NF", "Hiçbirini"),
                    correctIndex = 2,
                    explanation = "Üçüncü Normal Form (3NF), anahtar olmayan sütunlar arasındaki geçişli (transitive) bağımlılıkları yasaklar."
                ),
                QuizQuestion(
                    id = "q_n3",
                    prompt = "İki tablo arasında referans bütünlüğünü (referential integrity) sağlayan kısıtlama hangisidir?",
                    options = listOf("CHECK", "DEFAULT", "FOREIGN KEY", "INDEX"),
                    correctIndex = 2,
                    explanation = "FOREIGN KEY (Yabancı Anahtar), alt tablodaki değerin ana tablodaki geçerli bir birincil anahtara karşılık gelmesini zorunlu kılar."
                ),
                QuizQuestion(
                    id = "q_n4",
                    prompt = "Aşağıdakilerden hangisi bir DDL (Veri Tanımlama Dili) komutudur?",
                    options = listOf("UPDATE", "SELECT", "ALTER TABLE", "DELETE"),
                    correctIndex = 2,
                    explanation = "CREATE, ALTER ve DROP komutları şema yapısını yöneten DDL komutlarıdır; INSERT, UPDATE ve DELETE ise DML grubundadır."
                ),
                QuizQuestion(
                    id = "q_n5",
                    prompt = "Bir sütunda yaş değerinin 0'dan büyük olmasını veritabanı düzeyinde garantilemek için hangi kısıtlama eklenir?",
                    options = listOf("UNIQUE(yas > 0)", "CHECK(yas > 0)", "VERIFY(yas > 0)", "NOT NULL(yas > 0)"),
                    correctIndex = 1,
                    explanation = "CHECK kısıtlaması, eklenen veya güncellenen her satırın belirtilen mantıksal kurala uymasını zorunlu tutar."
                )
            )
        ),
        TopicQuiz(
            id = "quiz_acid_security",
            title = "ACID, İndeksleme ve SQL Güvenliği",
            subtitle = "Transaction bütünlüğü, B-Tree indeksleri ve SQL Enjeksiyonu koruması",
            category = LessonCategory.ILERI,
            difficulty = DifficultyLevel.ZOR,
            questions = listOf(
                QuizQuestion(
                    id = "q_a1",
                    prompt = "ACID ilkelerinden 'Atomicity' (Bölünmezlik) neyi ifade eder?",
                    options = listOf(
                        "Verilerin şifreli saklanmasını",
                        "İşlem içindeki tüm adımların ya tamamen gerçekleşmesini ya da hata anında hepsinin geri alınmasını",
                        "Tabloların 1NF'ye uymasını",
                        "Sorguların paralel çalışmasını"
                    ),
                    correctIndex = 1,
                    explanation = "Atomicity, bir transaction içindeki işlemlerin tek bir bütün olarak başarılı olmasını veya hata durumunda tamamen ROLLBACK edilmesini garantiler."
                ),
                QuizQuestion(
                    id = "q_a2",
                    prompt = "SQL Enjeksiyonu (SQL Injection) saldırısını önlemenin en güvenilir ve standart yolu hangisidir?",
                    options = listOf(
                        "Sorgu uzunluğunu 100 karakterle sınırlamak",
                        "Parametreli sorgular (Prepared Statements / Bound Parameters) kullanmak",
                        "Tablo adlarını gizlemek",
                        "Sadece küçük harf kullanmak"
                    ),
                    correctIndex = 1,
                    explanation = "Parametreli sorgular kullanıcı girdisini SQL komut yapısından tamamen ayırarak veri olarak bağlar ve SQL enjeksiyonunu kökten önler."
                ),
                QuizQuestion(
                    id = "q_a3",
                    prompt = "Bir tabloya aşırı sayıda indeks eklemenin temel olumsuz etkisi nedir?",
                    options = listOf(
                        "SELECT sorguları bozulur",
                        "INSERT, UPDATE ve DELETE işlemlerinde indeks güncelleme maliyeti artar ve disk alanı büyür",
                        "PRIMARY KEY devre dışı kalır",
                        "FOREIGN KEY çalışmaz"
                    ),
                    correctIndex = 1,
                    explanation = "İndeksler okuma (SELECT) hızını artırır ancak her yazma işleminde ilgili tüm indeks ağaçlarının da güncellenmesi gerekir."
                ),
                QuizQuestion(
                    id = "q_a4",
                    prompt = "SQLite'da bir sorgunun indeks kullanıp kullanmadığını incelemek için hangi komut kullanılır?",
                    options = listOf("DESCRIBE PLAN", "EXPLAIN QUERY PLAN", "SHOW INDEX USAGE", "ANALYZE TRACE"),
                    correctIndex = 1,
                    explanation = "EXPLAIN QUERY PLAN komutu, SQLite sorgu planlayıcısının SCAN TABLE (tam tarama) mı yoksa SEARCH USING INDEX mi seçtiğini gösterir."
                ),
                QuizQuestion(
                    id = "q_a5",
                    prompt = "COMMIT edilmiş bir işlemin elektrik kesintisinde bile kaybolmamasını hangi ACID özelliği garanti eder?",
                    options = listOf("Atomicity", "Consistency", "Isolation", "Durability"),
                    correctIndex = 3,
                    explanation = "Durability (Kalıcılık), onaylanmış (COMMIT) değişikliklerin kalıcı depolamaya (WAL / günlük dosyalarıyla) güvenle yazılmasını ifade eder."
                )
            )
        )
    )

    val challenges: List<SqlChallenge> = listOf(
        SqlChallenge(
            id = "ch_01",
            orderNumber = 1,
            title = "Yazılım Mühendisliği Öğrencileri",
            difficulty = DifficultyLevel.KOLAY,
            description = "ogrenciler tablosundan bölümü 'Yazılım Mühendisliği' olan öğrencilerin ad_soyad ve not_ortalamasi sütunlarını listeleyin.",
            targetTables = listOf("ogrenciler"),
            hint = "SELECT ad_soyad, not_ortalamasi FROM ogrenciler WHERE bolum = '...' yapısını kullanın.",
            starterSql = "SELECT ad_soyad, not_ortalamasi\nFROM ogrenciler\nWHERE ",
            referenceSql = "SELECT ad_soyad, not_ortalamasi FROM ogrenciler WHERE bolum = 'Yazılım Mühendisliği'",
            orderSensitive = false
        ),
        SqlChallenge(
            id = "ch_02",
            orderNumber = 2,
            title = "En Yüksek Ortalamalı İlk 3 Öğrenci",
            difficulty = DifficultyLevel.KOLAY,
            description = "ogrenciler tablosundan not ortalaması en yüksek ilk 3 öğrencinin ad_soyad ve not_ortalamasi bilgilerini büyükten küçüğe sıralı olarak getirin.",
            targetTables = listOf("ogrenciler"),
            hint = "ORDER BY not_ortalamasi DESC ve LIMIT 3 ifadelerini birleştirin.",
            starterSql = "SELECT ad_soyad, not_ortalamasi\nFROM ogrenciler\n",
            referenceSql = "SELECT ad_soyad, not_ortalamasi FROM ogrenciler ORDER BY not_ortalamasi DESC LIMIT 3",
            orderSensitive = true
        ),
        SqlChallenge(
            id = "ch_03",
            orderNumber = 3,
            title = "Donanım Kategorisi Stok Analizi",
            difficulty = DifficultyLevel.KOLAY,
            description = "urunler tablosunda kategorisi 'Donanım' olan ve fiyatı 2000 TL üzerinde bulunan ürünlerin urun_adi ve fiyat sütunlarını fiyata göre artan sırada getirin.",
            targetTables = listOf("urunler"),
            hint = "WHERE kategori = 'Donanım' AND fiyat > 2000 ORDER BY fiyat ASC kullanın.",
            starterSql = "SELECT urun_adi, fiyat\nFROM urunler\nWHERE ",
            referenceSql = "SELECT urun_adi, fiyat FROM urunler WHERE kategori = 'Donanım' AND fiyat > 2000 ORDER BY fiyat ASC",
            orderSensitive = true
        ),
        SqlChallenge(
            id = "ch_04",
            orderNumber = 4,
            title = "Şehirlere Göre Öğrenci Dağılımı",
            difficulty = DifficultyLevel.ORTA,
            description = "ogrenciler tablosunda her şehirdeki öğrenci sayısını (sehir, ogrenci_sayisi) hesaplayın ve öğrenci sayısına göre azalan, eşitlikte şehre göre artan sıralayın.",
            targetTables = listOf("ogrenciler"),
            hint = "GROUP BY sehir ile gruplayıp COUNT(*) kullanın; ORDER BY COUNT(*) DESC, sehir ASC ekleyin.",
            starterSql = "SELECT sehir, COUNT(*) AS ogrenci_sayisi\nFROM ogrenciler\n",
            referenceSql = "SELECT sehir, COUNT(*) AS ogrenci_sayisi FROM ogrenciler GROUP BY sehir ORDER BY ogrenci_sayisi DESC, sehir ASC",
            orderSensitive = true
        ),
        SqlChallenge(
            id = "ch_05",
            orderNumber = 5,
            title = "AA Harf Notu Alan Öğrenci ve Dersler",
            difficulty = DifficultyLevel.ORTA,
            description = "kayitlar, ogrenciler ve dersler tablolarını birleştirerek harf_notu = 'AA' olan kayıtların ad_soyad, ders_kodu ve final_notu bilgilerini final_notu'na göre azalan sırada listeleyin.",
            targetTables = listOf("kayitlar", "ogrenciler", "dersler"),
            hint = "kayitlar tablosunu ogrenciler (ogrenci_id = o.id) ve dersler (ders_id = d.id) ile INNER JOIN yapın.",
            starterSql = "SELECT o.ad_soyad, d.ders_kodu, k.final_notu\nFROM kayitlar k\nINNER JOIN ogrenciler o ON ",
            referenceSql = "SELECT o.ad_soyad, d.ders_kodu, k.final_notu FROM kayitlar k INNER JOIN ogrenciler o ON k.ogrenci_id = o.id INNER JOIN dersler d ON k.ders_id = d.id WHERE k.harf_notu = 'AA' ORDER BY k.final_notu DESC",
            orderSensitive = true
        ),
        SqlChallenge(
            id = "ch_06",
            orderNumber = 6,
            title = "2 veya Daha Fazla Ürünü Olan Kategoriler",
            difficulty = DifficultyLevel.ORTA,
            description = "urunler tablosunda en az 2 ürünü bulunan kategorilerin kategori adını ve toplam stok miktarını (SUM(stok_adedi)) listeleyin.",
            targetTables = listOf("urunler"),
            hint = "GROUP BY kategori sonrasında HAVING COUNT(*) >= 2 koşulunu ekleyin.",
            starterSql = "SELECT kategori, SUM(stok_adedi) AS toplam_stok\nFROM urunler\n",
            referenceSql = "SELECT kategori, SUM(stok_adedi) AS toplam_stok FROM urunler GROUP BY kategori HAVING COUNT(*) >= 2",
            orderSensitive = false
        ),
        SqlChallenge(
            id = "ch_07",
            orderNumber = 7,
            title = "Hiç Sipariş Almamış Ürünleri Tespit Etme",
            difficulty = DifficultyLevel.ZOR,
            description = "urunler ve siparisler tablolarını LEFT JOIN ile birleştirerek henüz hiç sipariş kaydı bulunmayan ürünlerin urun_adi ve kategori sütunlarını getirin.",
            targetTables = listOf("urunler", "siparisler"),
            hint = "FROM urunler u LEFT JOIN siparisler s ON u.id = s.urun_id WHERE s.id IS NULL kullanın.",
            starterSql = "SELECT u.urun_adi, u.kategori\nFROM urunler u\nLEFT JOIN siparisler s ON ",
            referenceSql = "SELECT u.urun_adi, u.kategori FROM urunler u LEFT JOIN siparisler s ON u.id = s.urun_id WHERE s.id IS NULL",
            orderSensitive = false
        ),
        SqlChallenge(
            id = "ch_08",
            orderNumber = 8,
            title = "Genel Ortalamanın Üstündeki Öğrenciler (Alt Sorgu)",
            difficulty = DifficultyLevel.ZOR,
            description = "Alt sorgu (subquery) kullanarak not_ortalamasi tüm öğrencilerin genel not ortalamasından büyük olanların ad_soyad ve not_ortalamasi bilgilerini azalan sırada getirin.",
            targetTables = listOf("ogrenciler"),
            hint = "WHERE not_ortalamasi > (SELECT AVG(not_ortalamasi) FROM ogrenciler) ORDER BY not_ortalamasi DESC.",
            starterSql = "SELECT ad_soyad, not_ortalamasi\nFROM ogrenciler\nWHERE not_ortalamasi > (\n    \n)",
            referenceSql = "SELECT ad_soyad, not_ortalamasi FROM ogrenciler WHERE not_ortalamasi > (SELECT AVG(not_ortalamasi) FROM ogrenciler) ORDER BY not_ortalamasi DESC",
            orderSensitive = true
        )
    )
}
