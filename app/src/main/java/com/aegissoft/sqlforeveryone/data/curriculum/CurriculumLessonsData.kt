package com.aegissoft.sqlforeveryone.data.curriculum

object CurriculumLessonsData {

    val lessons: List<LessonItem> = listOf(
        LessonItem(
            id = "sql_intro",
            orderNumber = 1,
            category = LessonCategory.TEMEL,
            title = "SQL ve İlişkisel Veritabanı Temelleri",
            subtitle = "Tablo, satır, sütun kavramları ve SELECT / DISTINCT kullanımı",
            readMinutes = 4,
            difficulty = DifficultyLevel.KOLAY,
            sections = listOf(
                LessonSection(
                    heading = "İlişkisel Veritabanı Nedir?",
                    body = "Veri Tabanı Yönetim Sistemi (VTYS), verilerin düzenli, tutarlı ve hızlı erişilebilir biçimde saklanmasını sağlar. İlişkisel modelde veriler tablolarda (relation) tutulur; her satır (tuple) bir kaydı, her sütun (attribute) ise o kaydın bir niteliğini temsil eder.",
                    keyPoints = listOf(
                        "Birincil Anahtar (PRIMARY KEY) her satırı benzersiz olarak tanımlar.",
                        "SQL (Structured Query Language), veritabanını tanımlama ve sorgulama için uluslararası standart dildir.",
                        "SELECT ifadesi veritabanındaki kayıtları okumak için kullanılır ve veriyi değiştirmez."
                    )
                ),
                LessonSection(
                    heading = "SELECT ve DISTINCT Sözdizimi",
                    body = "Tüm sütunları getirmek için yıldız (*) kullanılabilir; ancak gerçek projelerde performans ve okunabilirlik için yalnızca gerekli sütun adları yazılır. Yinelenen değerleri tekilleştirmek için DISTINCT eklenir.",
                    syntaxBlock = "SELECT sutun1, sutun2\nFROM tablo_adi;\n\nSELECT DISTINCT sutun1\nFROM tablo_adi;"
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Öğrenci Adı ve Bölümünü Listeleme",
                    explanation = "ogrenciler tablosundan yalnızca ad_soyad, bolum ve not_ortalamasi sütunlarını çeker.",
                    sql = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler;",
                    expectedSummary = "10 öğrencinin adı, bölümü ve not ortalaması listelenir."
                ),
                LessonCodeExample(
                    title = "Tekrar Etmeyen Bölümleri Bulma",
                    explanation = "DISTINCT kullanarak üniversitedeki benzersiz bölüm adlarını döndürür.",
                    sql = "SELECT DISTINCT bolum\nFROM ogrenciler;",
                    expectedSummary = "Her bölüm adı sonuç tablosunda yalnızca bir kez görünür."
                )
            ),
            proTip = "Üretim ortamlarında SELECT * yerine yalnızca ihtiyaç duyulan sütunları belirtmek ağ trafiğini ve bellek kullanımını ciddi oranda azaltır."
        ),
        LessonItem(
            id = "where_filter",
            orderNumber = 2,
            category = LessonCategory.TEMEL,
            title = "WHERE ile Koşullu Filtreleme",
            subtitle = "Karşılaştırma operatörleri, AND/OR, IN, BETWEEN ve LIKE",
            readMinutes = 5,
            difficulty = DifficultyLevel.KOLAY,
            sections = listOf(
                LessonSection(
                    heading = "Kayıtları Koşula Göre Süzme",
                    body = "WHERE cümlesi yalnızca belirtilen mantıksal koşulu sağlayan satırları döndürür. Metin karşılaştırmaları tek tırnak ('...') içine alınır, sayısal değerler ise tırnaksız yazılır.",
                    syntaxBlock = "SELECT sutunlar\nFROM tablo_adi\nWHERE kosul1 AND (kosul2 OR kosul3);",
                    keyPoints = listOf(
                        "BETWEEN alt ve üst sınırları dahil ederek aralık kontrolü yapar.",
                        "IN operatörü birden fazla OR koşulunu temiz bir listede birleştirir.",
                        "LIKE desen eşleştirir: '%' sıfır veya daha fazla karakter, '_' tek karakter temsil eder."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Not Ortalaması 3.50 Üzeri Öğrenciler",
                    explanation = "Karşılaştırma operatörü (>=) ve AND ile çoklu koşul uygular.",
                    sql = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler\nWHERE not_ortalamasi >= 3.50\n  AND sehir IN ('İstanbul', 'Ankara');",
                    expectedSummary = "İstanbul veya Ankara'da bulunan ve ortalaması 3.50 ve üzeri olan öğrenciler listelenir."
                ),
                LessonCodeExample(
                    title = "LIKE ve BETWEEN ile Ürün Filtreleme",
                    explanation = "Fiyatı 1000 ile 6000 TL arasındaki ürünleri veya adında 'SSD' geçenleri bulur.",
                    sql = "SELECT urun_adi, kategori, fiyat\nFROM urunler\nWHERE fiyat BETWEEN 1000 AND 6000\n   OR urun_adi LIKE '%SSD%';",
                    expectedSummary = "Fiyat aralığına uyan veya adında SSD geçen donanım ve depolama ürünleri döner."
                )
            ),
            proTip = "AND operatörü OR operatöründen daha yüksek önceliğe sahiptir. Karmaşık koşullarda her zaman parantez kullanarak mantık hatalarını önleyin."
        ),
        LessonItem(
            id = "order_limit",
            orderNumber = 3,
            category = LessonCategory.TEMEL,
            title = "ORDER BY, LIMIT ve Sayfalama",
            subtitle = "Artan/azalan sıralama, çoklu sütun önceliği ve OFFSET",
            readMinutes = 4,
            difficulty = DifficultyLevel.KOLAY,
            sections = listOf(
                LessonSection(
                    heading = "Sonuçları Sıralama ve Sınırlandırma",
                    body = "ORDER BY dönen kayıtları bir veya birden fazla sütuna göre artan (ASC) veya azalan (DESC) düzende sıralar. LIMIT dönen kayıt sayısını kısıtlar, OFFSET ise başlangıçtan belirli sayıda satır atlar.",
                    syntaxBlock = "SELECT sutunlar\nFROM tablo_adi\nORDER BY sutun1 DESC, sutun2 ASC\nLIMIT 5 OFFSET 0;",
                    keyPoints = listOf(
                        "Varsayılan sıralama yönü ASC (küçükten büyüğe / A'dan Z'ye) şeklindedir.",
                        "En yüksek puanlı ilk N kaydı bulmak için ORDER BY ... DESC LIMIT N kalıbı kullanılır.",
                        "Büyük tablolarda LIMIT kullanmak uygulama tepki süresini hızlandırır."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "En Başarılı İlk 5 Öğrenci",
                    explanation = "Öğrencileri not ortalamasına göre büyükten küçüğe sıralayıp ilk 5 kaydı getirir.",
                    sql = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler\nORDER BY not_ortalamasi DESC, ad_soyad ASC\nLIMIT 5;",
                    expectedSummary = "En yüksek ortalamalı 5 öğrenci sıralı şekilde görüntülenir."
                ),
                LessonCodeExample(
                    title = "En Pahalı 3 Ürün",
                    explanation = "urunler tablosunda fiyat sütununa göre azalan sıralama yapar.",
                    sql = "SELECT urun_adi, fiyat, stok_adedi\nFROM urunler\nORDER BY fiyat DESC\nLIMIT 3;",
                    expectedSummary = "Fiyatı en yüksek 3 ürün listelenir."
                )
            ),
            proTip = "Sıralama kriterinde eşit değerler olabileceği durumlarda ikinci bir sütun (ör. id ASC) eklemek deterministik sayfalama garantiler."
        ),
        LessonItem(
            id = "aggregates_group",
            orderNumber = 4,
            category = LessonCategory.SORGULAMA,
            title = "Toplama Fonksiyonları, GROUP BY ve HAVING",
            subtitle = "COUNT, SUM, AVG, MIN, MAX ile gruplama ve grup filtreleme",
            readMinutes = 6,
            difficulty = DifficultyLevel.ORTA,
            sections = listOf(
                LessonSection(
                    heading = "Özet İstatistikler ve Gruplama",
                    body = "Toplama (aggregate) fonksiyonları birden fazla satır üzerinden tek bir özet değer hesaplar. GROUP BY ile satırlar ortak sütun değerine göre gruplanır ve her grup için ayrı hesaplama yapılır.",
                    syntaxBlock = "SELECT grup_sutunu, COUNT(*) AS adet, AVG(deger) AS ortalama\nFROM tablo_adi\nWHERE satir_kosulu\nGROUP BY grup_sutunu\nHAVING COUNT(*) >= 2;",
                    keyPoints = listOf(
                        "WHERE gruplama öncesinde tekil satırları, HAVING ise gruplama sonrasında grupları filtreler.",
                        "COUNT(*) tüm satırları sayarken COUNT(sutun) NULL olmayan değerleri sayar.",
                        "ROUND(AVG(sutun), 2) ondalıklı ortalamaları iki basamağa yuvarlar."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Bölümlere Göre Öğrenci Sayısı ve Not Ortalaması",
                    explanation = "Her bölümdeki öğrenci adedini ve ortalama başarı puanını hesaplar.",
                    sql = "SELECT bolum,\n       COUNT(*) AS ogrenci_sayisi,\n       ROUND(AVG(not_ortalamasi), 2) AS genel_ortalama,\n       MAX(not_ortalamasi) AS en_yuksek\nFROM ogrenciler\nGROUP BY bolum\nORDER BY genel_ortalama DESC;",
                    expectedSummary = "Bölüm bazlı öğrenci sayısı, ortalama ve en yüksek not özetlenir."
                ),
                LessonCodeExample(
                    title = "Stok Toplamı 40 Üzeri Kategoriler (HAVING)",
                    explanation = "Ürünleri kategoriye göre gruplar ve toplam stoğu 40'tan büyük kategorileri süzer.",
                    sql = "SELECT kategori,\n       COUNT(*) AS urun_cesidi,\n       SUM(stok_adedi) AS toplam_stok\nFROM urunler\nGROUP BY kategori\nHAVING SUM(stok_adedi) > 40;",
                    expectedSummary = "Yalnızca toplam stoğu 40'ı aşan kategoriler listelenir."
                )
            ),
            proTip = "SQL yürütme sırası şöyledir: FROM -> WHERE -> GROUP BY -> HAVING -> SELECT -> ORDER BY -> LIMIT. Bu sırayı bilmek karmaşık sorguları hatasız yazmayı sağlar."
        ),
        LessonItem(
            id = "joins_mastery",
            orderNumber = 5,
            category = LessonCategory.SORGULAMA,
            title = "Tablo Birleştirme: INNER ve LEFT JOIN",
            subtitle = "İlişkisel tabloları yabancı anahtarlar üzerinden birleştirme",
            readMinutes = 7,
            difficulty = DifficultyLevel.ORTA,
            sections = listOf(
                LessonSection(
                    heading = "İlişkisel Veriyi Birleştirme",
                    body = "Normalleştirilmiş veritabanlarında veriler mantıksal tablolara bölünür (ör. ogrenciler, dersler ve kayitlar). JOIN ifadeleri, bu tabloları ortak anahtar sütunlar (PRIMARY KEY = FOREIGN KEY) üzerinden eşleştirerek anlamlı raporlar üretir.",
                    syntaxBlock = "SELECT a.sutun, b.sutun\nFROM tablo_a AS a\nINNER JOIN tablo_b AS b ON a.id = b.a_id;",
                    keyPoints = listOf(
                        "INNER JOIN yalnızca her iki tabloda da eşleşmesi bulunan kayıtları döndürür.",
                        "LEFT JOIN sol tablodaki tüm kayıtları korur; sağ tabloda eşleşme yoksa NULL yazar.",
                        "Tablo takma adları (AS o, AS k, AS d) uzun sorguları sade ve okunabilir kılar."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Öğrenci, Ders ve Sınav Notlarını Birleştirme",
                    explanation = "Üç tabloyu (ogrenciler, kayitlar, dersler) iki INNER JOIN ile birleştirir.",
                    sql = "SELECT o.ad_soyad,\n       d.ders_kodu,\n       d.ders_adi,\n       k.vize,\n       k.final_notu,\n       k.harf_notu\nFROM kayitlar AS k\nINNER JOIN ogrenciler AS o ON k.ogrenci_id = o.id\nINNER JOIN dersler AS d ON k.ders_id = d.id\nORDER BY k.final_notu DESC;",
                    expectedSummary = "Her ders kaydı için öğrenci adı, ders adı ve sınav notları tek tabloda birleşir."
                ),
                LessonCodeExample(
                    title = "Hiç Sipariş Almamış Ürünleri Bulma (LEFT JOIN)",
                    explanation = "LEFT JOIN + IS NULL tekniğiyle siparisler tablosunda kaydı olmayan ürünleri bulur.",
                    sql = "SELECT u.urun_adi, u.kategori, u.fiyat\nFROM urunler AS u\nLEFT JOIN siparisler AS s ON u.id = s.urun_id\nWHERE s.id IS NULL;",
                    expectedSummary = "Henüz hiç sipariş edilmemiş ürün tespit edilir."
                )
            ),
            proTip = "LEFT JOIN kullanırken sağ tabloya ait filtreleri WHERE yerine ON bloğuna yazmazsanız, sorgunuz farkında olmadan INNER JOIN davranışına dönüşebilir."
        ),
        LessonItem(
            id = "subqueries_cte",
            orderNumber = 6,
            category = LessonCategory.SORGULAMA,
            title = "Alt Sorgular (Subquery) ve CTE (WITH)",
            subtitle = "İç içe dinamik filtreleme ve ortak tablo ifadeleri",
            readMinutes = 6,
            difficulty = DifficultyLevel.ZOR,
            sections = listOf(
                LessonSection(
                    heading = "İç İçe Sorgular ve Okunabilir CTE Yapısı",
                    body = "Alt sorgular, bir sorgunun çıktısını başka bir sorgunun koşulu veya veri kaynağı olarak kullanmanızı sağlar. WITH anahtar kelimesiyle yazılan CTE (Common Table Expression) ise karmaşık analizleri okunabilir adımlara böler.",
                    syntaxBlock = "WITH ozet AS (\n    SELECT kategori, AVG(fiyat) AS ort_fiyat\n    FROM urunler\n    GROUP BY kategori\n)\nSELECT * FROM ozet WHERE ort_fiyat > 2000;",
                    keyPoints = listOf(
                        "Skaler alt sorgular tek bir değer (ör. genel ortalama) döndürür.",
                        "CTE blokları karmaşık çok katmanlı alt sorguları modüler hale getirir.",
                        "CASE WHEN ifadeleri sonuç sütunlarına koşullu etiketleme ekler."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Genel Ortalamanın Üzerindeki Öğrenciler",
                    explanation = "WHERE içinde skaler alt sorgu kullanarak dinamik eşik hesaplar.",
                    sql = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler\nWHERE not_ortalamasi > (\n    SELECT AVG(not_ortalamasi) FROM ogrenciler\n)\nORDER BY not_ortalamasi DESC;",
                    expectedSummary = "Tüm öğrencilerin genel ortalamasını aşan başarılı öğrenciler döner."
                ),
                LessonCodeExample(
                    title = "CTE ile Sipariş Cirosu Analizi",
                    explanation = "WITH bloğuyla ürün bazlı toplam satış cirosunu hesaplayıp yüksek ciro yapanları süzer.",
                    sql = "WITH urun_ciro AS (\n    SELECT u.urun_adi,\n           SUM(s.adet) AS satilan_adet,\n           SUM(s.toplam_tutar) AS toplam_ciro\n    FROM siparisler s\n    INNER JOIN urunler u ON s.urun_id = u.id\n    GROUP BY u.urun_adi\n)\nSELECT * FROM urun_ciro\nWHERE toplam_ciro >= 6000\nORDER BY toplam_ciro DESC;",
                    expectedSummary = "6000 TL ve üzeri ciro üreten ürünler en yüksekten başlayarak listelenir."
                )
            ),
            proTip = "CTE'ler özellikle birden fazla JOIN ve gruplama içeren raporlarda kod bakımını kolaylaştırır ve tekrarlı alt sorgu yazımını ortadan kaldırır."
        ),
        LessonItem(
            id = "ddl_schema",
            orderNumber = 7,
            category = LessonCategory.TASARIM,
            title = "DDL: CREATE, ALTER ve DROP TABLE",
            subtitle = "Tablo şeması tasarımı, veri tipleri ve bütünlük kısıtlamaları",
            readMinutes = 6,
            difficulty = DifficultyLevel.ORTA,
            sections = listOf(
                LessonSection(
                    heading = "Veri Tanımlama Dili (DDL)",
                    body = "DDL komutları veritabanının yapısal iskeletini oluşturur ve değiştirir. Doğru veri tipleri (INTEGER, REAL, TEXT) ve bütünlük kısıtlamaları (PRIMARY KEY, NOT NULL, UNIQUE, CHECK, FOREIGN KEY) hatalı verinin daha giriş aşamasında engellenmesini sağlar.",
                    syntaxBlock = "CREATE TABLE kitaplar (\n    id INTEGER PRIMARY KEY AUTOINCREMENT,\n    isbn TEXT NOT NULL UNIQUE,\n    baslik TEXT NOT NULL,\n    sayfa INTEGER CHECK(sayfa > 0)\n);",
                    keyPoints = listOf(
                        "IF NOT EXISTS ifadesi tablo zaten varsa hata oluşmasını önler.",
                        "ALTER TABLE ADD COLUMN mevcut tabloya yeni sütun ekler.",
                        "DROP TABLE tabloyu tüm kayıtlarıyla birlikte kalıcı olarak kaldırır."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Kısıtlamalı Yeni Tablo Oluşturma",
                    explanation = "CHECK ve UNIQUE kısıtlamalarıyla güvenli bir proje takip tablosu oluşturur.",
                    sql = "CREATE TABLE IF NOT EXISTS proje_gorevleri (\n    id INTEGER PRIMARY KEY AUTOINCREMENT,\n    gorev_adi TEXT NOT NULL,\n    oncelik INTEGER NOT NULL CHECK(oncelik BETWEEN 1 AND 5),\n    durum TEXT NOT NULL DEFAULT 'Açık'\n);\nPRAGMA table_info(proje_gorevleri);",
                    expectedSummary = "proje_gorevleri tablosu oluşturulur ve sütun şeması PRAGMA ile görüntülenir."
                )
            ),
            proTip = "Bu uygulamadaki 'Üreteç' sekmesini kullanarak sayısal ve metinsel alan adetlerini girip otomatik DDL + örnek verili tabloları anında oluşturabilirsiniz."
        ),
        LessonItem(
            id = "dml_crud",
            orderNumber = 8,
            category = LessonCategory.TASARIM,
            title = "DML: INSERT, UPDATE ve DELETE",
            subtitle = "Kayıt ekleme, koşullu güncelleme ve güvenli silme işlemleri",
            readMinutes = 5,
            difficulty = DifficultyLevel.KOLAY,
            sections = listOf(
                LessonSection(
                    heading = "Veri İşleme Dili (DML)",
                    body = "DML komutları tablolar içindeki verileri eklemek, değiştirmek ve silmek için kullanılır. Özellikle UPDATE ve DELETE komutlarında WHERE koşulunun unutulması tüm tablonun etkilenmesine yol açar.",
                    syntaxBlock = "INSERT INTO tablo (sutun1, sutun2) VALUES ('deger', 100);\n\nUPDATE tablo SET sutun2 = 120 WHERE id = 1;\n\nDELETE FROM tablo WHERE id = 1;",
                    keyPoints = listOf(
                        "INSERT INTO yazarken sütun adlarını açıkça listelemek şema değişikliklerine karşı güvenlidir.",
                        "UPDATE veya DELETE çalıştırmadan önce aynı WHERE koşulunu SELECT ile test edin.",
                        "Parametreli sorgular (Prepared Statements) SQL Enjeksiyonu saldırılarını tamamen engeller."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Yeni Ürün Ekleme ve Kontrol Etme",
                    explanation = "urunler tablosuna yeni bir kayıt ekler ve son eklenen ürünleri listeler.",
                    sql = "INSERT INTO urunler (urun_adi, kategori, fiyat, stok_adedi, puan)\nVALUES ('Mekanik NumPad', 'Aksesuar', 1150.0, 25, 4.7);\n\nSELECT * FROM urunler ORDER BY id DESC LIMIT 3;",
                    expectedSummary = "Yeni ürün eklenir ve tablonun en güncel 3 satırı gösterilir."
                )
            ),
            proTip = "Ayarlar bölümündeki 'Güvenli Sorgu Koruması' açıkken WHERE koşulsuz UPDATE/DELETE veya DROP çalıştırmak istediğinizde sistem sizi ek onay ile uyarır."
        ),
        LessonItem(
            id = "normalization",
            orderNumber = 9,
            category = LessonCategory.ILERI,
            title = "Normalizasyon Kuralları (1NF, 2NF, 3NF)",
            subtitle = "Veri tekrarını, güncelleme ve silme anomalilerini ortadan kaldırma",
            readMinutes = 7,
            difficulty = DifficultyLevel.ZOR,
            sections = listOf(
                LessonSection(
                    heading = "Neden Normalizasyon Gereklidir?",
                    body = "Normalizasyon, ilişkisel tabloları belirli kurallara göre ayrıştırarak veri tekrarını (redundancy) en aza indirme ve ekleme/güncelleme/silme anomalilerini önleme sürecidir.",
                    keyPoints = listOf(
                        "1NF (Birinci Normal Form): Her hücrede yalnızca tek ve bölünemez (atomik) değer bulunur; tekrarlayan sütun grupları olmaz.",
                        "2NF (İkinci Normal Form): 1NF sağlanır ve anahtar olmayan tüm sütunlar bileşik birincil anahtarın tamamına tam bağımlıdır (kısmi bağımlılık yok).",
                        "3NF (Üçüncü Normal Form): 2NF sağlanır ve anahtar olmayan sütunlar arasında geçişli (transitive) bağımlılık bulunmaz."
                    )
                ),
                LessonSection(
                    heading = "Uygulamamızdaki 3NF Örneği",
                    body = "ogrenciler, dersler ve kayitlar tabloları 3NF'ye uygun tasarlanmıştır. Öğrenci bölümü veya ders kredisi her sınav notu satırında tekrar edilmek yerine yalnızca kendi ana tablosunda tek bir kez tutulur."
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "3NF İlişkisel Tablolardan Birleşik Rapor",
                    explanation = "Veri tekrarı olmadan ayrıştırılmış üç tablodan öğrenci başarı ortalaması çıkarır.",
                    sql = "SELECT o.ad_soyad,\n       COUNT(k.id) AS alinan_ders,\n       ROUND(AVG(k.vize * 0.4 + k.final_notu * 0.6), 1) AS agirlikli_ort\nFROM ogrenciler o\nINNER JOIN kayitlar k ON o.id = k.ogrenci_id\nGROUP BY o.id, o.ad_soyad\nORDER BY agirlikli_ort DESC;",
                    expectedSummary = "Her öğrencinin aldığı ders sayısı ve ağırlıklı sınav ortalaması hesaplanır."
                )
            ),
            proTip = "Çoğu OLTP (işlemsel) yazılım sistemi için 3NF ideal dengedir. Analitik raporlama sistemlerinde ise okuma hızı için bilinçli denormalizasyon yapılabilir."
        ),
        LessonItem(
            id = "indexing_acid",
            orderNumber = 10,
            category = LessonCategory.ILERI,
            title = "İndeksler, Transaction ve ACID İlkeleri",
            subtitle = "B-Tree indeks performansı, sorgu planı analizi ve işlem bütünlüğü",
            readMinutes = 6,
            difficulty = DifficultyLevel.ZOR,
            sections = listOf(
                LessonSection(
                    heading = "İndeksler ve EXPLAIN QUERY PLAN",
                    body = "İndeksler (genellikle B-Tree veri yapısı), büyük tablolarda tam tablo taraması (Full Table Scan) yerine logaritmik sürede O(log n) arama yapılmasını sağlar. Ancak çok fazla indeks INSERT ve UPDATE maliyetini artırır.",
                    syntaxBlock = "CREATE INDEX IF NOT EXISTS idx_ogrenci_bolum\nON ogrenciler(bolum);\n\nEXPLAIN QUERY PLAN\nSELECT * FROM ogrenciler WHERE bolum = 'Yazılım Mühendisliği';"
                ),
                LessonSection(
                    heading = "ACID İşlem Özellikleri",
                    body = "Bankacılık, stok düşümü veya çoklu tablo güncellemelerinde veri bütünlüğü ACID garantisiyle korunur:",
                    keyPoints = listOf(
                        "Atomicity (Bölünmezlik): İşlemdeki tüm adımlar ya hep birlikte tamamlanır ya da hata anında tümü geri alınır (ROLLBACK).",
                        "Consistency (Tutarlılık): Veritabanı her işlem sonrasında tanımlı tüm kısıtlamaları korur.",
                        "Isolation (Yalıtım): Eşzamanlı çalışan işlemler birbirinin ara durumlarını görmez.",
                        "Durability (Kalıcılık): COMMIT edilen veriler güç kesintisinde dahi diskte kalıcıdır."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "İndeks Oluşturma ve Sorgu Planını İnceleme",
                    explanation = "bolum sütununa indeks ekler ve SQLite sorgu optimizasyon planını gösterir.",
                    sql = "CREATE INDEX IF NOT EXISTS idx_ogrenci_bolum ON ogrenciler(bolum);\nEXPLAIN QUERY PLAN\nSELECT ad_soyad, not_ortalamasi\nFROM ogrenciler\nWHERE bolum = 'Yazılım Mühendisliği';",
                    expectedSummary = "SQLite'ın tam tarama yerine idx_ogrenci_bolum indeksini kullandığı görülür."
                )
            ),
            proTip = "WHERE, JOIN ON ve ORDER BY cümlelerinde sık kullanılan yüksek seçiciliğe sahip sütunlara indeks eklemek en büyük performans kazancını sağlar."
        )
    )
}
