package com.aegissoft.sqlforeveryone.i18n

/** Turkish strings — the app's reference locale. */
object TrStrings : AppStrings {
    override val language = Language.TURKISH

    // Navigation
    override val tabAcademy = "Akademi"
    override val tabGenerator = "Üreteç"
    override val tabStudio = "SQL"
    override val tabPractice = "Test"
    override val tabSettings = "Ayarlar"

    // Academy
    override val academyEyebrow = "VTYS Öğrenme Stüdyosu"

    override val academySubtitle =
        "Yapılandırılmış SQL dersleri, canlı SQLite editörü ve otomatik şema üreteci."
    override val academyActiveTables = "Aktif Tablo"
    override val academyChallenges = "Görevler"
    override val academyEngine = "Motor"
    override val academyQuickGenerator = "Otomatik DB"
    override val academyQuickEditor = "SQL Editörü"
    override val academySearchPlaceholder = "Konu veya SQL komutu ara..."
    override val academyClearSearch = "Aramayı temizle"
    override val academyCurriculumModules = "Müfredat Modülleri"
    override val academyNoMatch = "Eşleşen ders bulunamadı"
    override val academyNoMatchHint = "Farklı bir anahtar kelime deneyin veya tüm kategorileri seçin."
    override val academyCompleted = "Tamamlandı"
    override val academyMarkCompleted = "Tamamlandı işaretle"
    override val academyOpenLesson = "Dersi aç"
    override val academyBackToCurriculum = "Müfredata dön"
    override val academySyntaxPattern = "Sözdizimi Kalıbı"
    override val academyWorkedExamples = "Uygulamalı Örnek Kodlar"
    override val academyEngineeringTip = "Mühendislik İpucu"
    override val academyNextLesson = "Sonraki Ders"
    override val academyExpectedOutput = "Beklenen Çıktı"
    override fun academyLessonCounter(number: String, category: String) = "Ders $number • $category"
    override fun academyLessonCount(count: Int) = "$count ders"
    override fun academyReadMinutes(minutes: Int) = "$minutes dk"
    override fun academyLiveExamples(count: Int) = "$count canlı örnek"
    override fun academyReadingTime(minutes: Int) = "$minutes dk okuma"

    // Generator
    override val generatorEyebrow = "Otomatik Şema ve Veri Motoru"
    override val generatorTitle = "Veritabanı Oluşturucu"
    override val generatorSubtitle =
        "Sayısal ve metinsel alan adetlerini belirleyin; gerçek SQLite tablosu ve örnek kayıtlar tek dokunuşla üretilsin."
    override val generatorDomainTemplate = "Veri Alanı Şablonu"
    override val generatorTableNameLabel = "Tablo Adı (SQL Tanımlayıcı)"
    override val generatorTablePlaceholder = "ornek_tablo"
    override val generatorNumericField = "Sayısal Alan"
    override val generatorTextField = "Metinsel Alan"
    override val generatorSampleRows = "Örnek Kayıt Satırı"
    override val generatorSchemaPreview = "Canlı Şema Önizleme"
    override val generatorCustomize = "Özelleştir"
    override val generatorHide = "Gizle"
    override val generatorTypeHint =
        "İpucu: Sayısal alan etiketlerine dokunarak INT / REAL tipini değiştirebilirsiniz."
    override val generatorCreating = "Oluşturuluyor..."
    override val generatorPreviewData = "Veri Önizleme"
    override val generatorSqlCode = "SQL Kodu"
    override val generatorCreateTableSchema = "CREATE TABLE Şeması"
    override val generatorSampleInserts = "Örnek INSERT Kayıtları"
    override val generatorQueryInStudio = "SQL Stüdyosunda Sorgula"
    override val generatedTables = "Oluşturulan Tablolar"
    override val generatorDeleteTable = "Tabloyu sil"
    override fun generatorRowCountLabel(rows: Int) = "$rows satır"
    override fun generatorSchemaSummary(numeric: Int, text: Int) =
        "1 PK + $numeric Sayısal + $text Metin"
    override fun generatorFieldLabel(index: Int, type: String) = "Alan $index ($type)"
    override fun generatorCreateButton(rows: Int) = "Veritabanını Oluştur ($rows Kayıt)"
    override fun generatorResultSummary(numeric: Int, text: Int, rows: Int) =
        "$numeric sayısal • $text metin • $rows kayıt"
    override fun generatorTableCount(count: Int) = "$count tablo"
    override fun generatorTableSummary(numeric: Int, text: Int, rows: Int) =
        "$numeric sayısal • $text metin • $rows satır"
    override fun generatorDecrease(title: String) = "$title azalt"
    override fun generatorIncrease(title: String) = "$title artır"

    // Practice
    override val practiceEyebrow = "Ölçme ve Değerlendirme"
    override val practiceTitle = "Testler ve SQL Görevleri"
    override val practiceSubtitle =
        "Konu sınavlarıyla teoriyi ölçün veya çıktısı gerçek SQLite motorunda doğrulanan görevleri çözün."

    override val practiceStartQuiz = "Sınavı başlat"
    override val practiceSolved = "Çözüldü"
    override val practiceOpenChallenge = "Görevi aç"
    override val practiceBackToQuizList = "Sınav listesine dön"
    override val practiceQuizCompleted = "Sınav Tamamlandı"
    override val practiceExcellent = "Üstün Başarı"
    override val practiceGoodProgress = "İyi İlerleme"
    override val practiceNeedsReview = "Tekrar Önerilir"
    override val practiceRetake = "Tekrar Çöz"
    override val practiceBackToTests = "Testlere Dön"
    override val practiceCorrect = "Doğru"
    override val practiceIncorrect = "Yanlış"
    override val practiceExplanation = "Açıklama"
    override val practiceNextQuestion = "Sonraki Soru"
    override val practiceSeeResults = "Sonuçları Gör"
    override val practiceBackToChallenges = "Görev listesine dön"
    override val practiceVerifying = "Doğrulanıyor..."
    override val practiceRunAndVerify = "Çalıştır ve Doğrula"
    override val practiceHideHint = "İpucunu Gizle"
    override val practiceHint = "İpucu"
    override val practiceReferenceSolution = "Referans Çözüm"
    override val practiceSendToEditor = "Editöre Aktar"
    override val practiceVerificationPassed = "Doğrulama Başarılı"
    override val practiceNotMatchedYet = "Henüz Eşleşmedi"
    override fun practiceChallengeCount(solved: Int, total: Int) = "Görevler ($solved/$total)"
    override fun practiceQuizCount(count: Int) = "Sınavlar ($count)"
    override fun practiceQuestionCount(count: Int) = "$count soru"
    override fun practiceBestScore(score: Int, total: Int) = "En İyi $score/$total"
    override fun practiceQuestionProgress(current: Int, total: Int) = "Soru $current / $total"
    override fun practiceScoreSummary(score: Int, total: Int) =
        "$total sorudan $score tanesini doğru yanıtladınız. Sonucunuz yerel ilerleme kaydınıza eklendi."
    override fun practiceReflectBadge(score: Int, total: Int) = "$score/$total"
    override fun practiceChallengeTitle(number: Int) = "SQL Görevi #$number"
    override fun practiceTableTag(table: String) = "Tablo: $table"
    override fun practiceSolutionFile(number: Int) = "cozum_$number.sql"
    override fun practiceHintLine(hint: String) = "İpucu: $hint"
    override fun practiceYourOutput(rows: Int) = "Sorgunuzun Çıktısı ($rows satır)"

    // Studio
    override val studioSecurityTitle = "Güvenli Sorgu Koruması"
    override val studioRunAnyway = "Yine de Çalıştır"
    override val studioCancel = "Vazgeç"
    override val studioSchemaExplorer = "Şema gezgini"
    override val studioQueryHistory = "Sorgu geçmişi"
    override val studioRecentQueries = "Son Çalıştırılan Sorgular"
    override val studioClear = "Temizle"
    override val studioNoHistory = "Henüz çalıştırılmış sorgu yok."
    override val studioSafe = "Güvenli"
    override val studioClearEditor = "Editörü temizle"
    override val studioPlaceholder =
        "SQL sorgunuzu buraya yazın (ör. SELECT * FROM ogrenciler;)"
    override val studioRunning = "Çalıştırılıyor..."
    override val studioRunQuery = "Sorguyu Çalıştır"
    override val studioTablesButton = "Tablolar"
    override val studioResultReady = "Sonuç Konsolu Hazır"
    override val studioResultReadyBody =
        "Yukarıdaki editörden gerçek SQLite sorgusu çalıştırın. Yerleşik eğitim tabloları ve Üreteç ile oluşturduğunuz tüm tablolar kullanıma hazırdır."
    override val studioActiveSchemas = "Aktif SQLite Tablo Şemaları"
    override val studioActiveSchemasHint =
        "Tablo adına dokunarak verilerini sorgulayın; sütun etiketine dokunarak editöre ekleyin."
    override val studioBuiltin = "Eğitim"
    override val studioGenerated = "Üretilen"
    override val studioNoColumns = "Görüntülenecek sütun bulunamadı."
    override val studioZeroRows = "Sorgu 0 satır döndürdü."

    override val studioHeadline = "Canlı SQL Stüdyosu"
    override val studioSampleStudents = "Öğrenciler"
    override val studioSampleJoinReport = "JOIN Raporu"
    override val studioSampleDepartment = "Bölüm Analizi"
    override val studioSampleProducts = "Ürünler"
    override fun studioTableCount(count: Int) = "SQLite Sandbox • $count Tablo"
    override fun studioRowsColumns(rows: Int, columns: Int) = "$rows satır • $columns sütun"
    override fun studioRowLimitTruncated(shown: Int) =
        "Performans koruması nedeniyle ilk $shown satır gösteriliyor."
    override fun studioSuggestion(hint: String) = "Öneri: $hint"
    override fun studioTableRowCount(rows: Int) = "$rows satır"
    override fun studioTableNames(tables: String) = "Tablolar: $tables"

    // Settings
    override val settingsEyebrow = "Stüdyo Yapılandırması"
    override val settingsTitle = "Ayarlar ve Hakkında"
    override val settingsAppearance = "Görünüm ve Tema"
    override val settingsEditorSection = "SQL Editörü ve Konsol"
    override val settingsEditorFontSize = "Editör Yazı Boyutu"
    override val settingsSyntaxHighlight = "Sözdizimi Renklendirme"
    override val settingsSyntaxHighlightDesc = "SQL anahtar kelimelerini, fonksiyonları ve metinleri renklendir"
    override val settingsLineNumbers = "Satır Numaraları"
    override val settingsLineNumbersDesc = "SQL editöründe ve örnek kod bloklarında satır sayacı göster"
    override val settingsMaxRows = "Maksimum Sonuç Satırı Sınırı"
    override val settingsMaxRowsDesc = "Büyük sorgularda bellek ve arayüz akıcılığını korumak için üst sınır"
    override val settingsMotion = "Hareket ve Etkileşim"
    override val settingsReducedMotion = "Azaltılmış Hareket Modu"
    override val settingsReducedMotionDesc = "Geçiş ve yay animasyonlarını hafif solma moduna alır"
    override val settingsHaptics = "Dokunsal Geri Bildirim"
    override val settingsHapticsDesc = "Kart ve sekme etkileşimlerinde hafif titreşim yanıtı ver"
    override val settingsSecurity = "Güvenlik ve Çalışma Alanı"
    override val settingsSafeGuard = "Güvenli Sorgu Koruması"
    override val settingsSafeGuardDesc =
        "DROP veya WHERE koşulsuz UPDATE/DELETE öncesi ek onay ister; ATTACH/PRAGMA kaçışları her zaman engellenir"
    override val settingsResetSandbox = "Sandbox Sıfırla"
    override val settingsResetProgress = "İlerlemeyi Sil"
    override val settingsReset = "Sıfırla"
    override val settingsDeleteProgress = "İlerlemeyi Sil"
    override val settingsActive = "Aktif"
    override val settingsLanguage = "Uygulama Dili"
    override val settingsLanguageDesc = "Arayüz ve müfredat metinlerinin dilini seçin"
    override val settingsTurkish = "Türkçe"
    override val settingsEnglish = "English"
    override val settingsSandboxResetTitle = "SQLite Çalışma Alanını Sıfırla"
    override val settingsSandboxResetBody =
        "Otomatik oluşturduğunuz tüm özel tablolar ve sorgu geçmişi silinecek; yerleşik eğitim tabloları başlangıç durumuna döndürülecektir."
    override val settingsProgressResetTitle = "Öğrenme İlerlemesini Sıfırla"
    override val settingsProgressResetBody =
        "Tamamlanan tüm ders işaretleri, konu sınavı skorları ve çözülen SQL görev kayıtları kalıcı olarak temizlenecektir."

    override val settingsProjectInfo = "Proje Künyesi"
    override val settingsProjectName = "Proje Adı"
    override val settingsVersion = "Sürüm"
    override val settingsDatabase = "Veritabanı"
    override val settingsDatabaseValue = "SQLite (çevrimdışı)"
    override val settingsDeveloper = "Geliştirici"
    override val settingsDeveloperLinks = "Geliştirici Bağlantıları"
    override val settingsWebsiteSubtitle = "Resmi web sitesi ve yazılım projeleri"
    override val settingsGithubSubtitle = "Açık kaynak depolar ve geliştirici profili"
    override val settingsNoBrowser = "Bağlantıyı açmak için cihazda uygun bir web tarayıcısı bulunamadı."
    override val settingsAppIconDescription = "SQLforEveryone simgesi"
    override val settingsTagline = "Veri Tabanı Yönetim Sistemleri"
    override val settingsStatLessons = "Dersler"
    override val settingsStatChallenges = "Görevler"
    override val settingsStatGenerated = "Üretilen DB"
    override fun settingsOpenLink(title: String) = "$title bağlantısını aç"

    // Theme
    override val themeDarkLabel = "Modern IDE (Koyu)"
    override val themeDarkDesc = "Derin karbon yüzeyler ve sıcak amber vurgu"
    override val themeLightLabel = "Aydınlık Stüdyo"
    override val themeLightDesc = "Yüksek kontrastlı sıcak taş zemin ve derin kehribar"
    override val themeSystemLabel = "Sistem Teması"
    override val themeSystemDesc = "Android cihaz temasıyla otomatik uyum"

    // Categories + difficulty
    override val categoryAll = "Tümü"
    override val categoryBasics = "Temel SQL"
    override val categoryQuerying = "Sorgulama"
    override val categoryDesign = "Şema & DDL"
    override val categoryAdvanced = "İleri VTYS"
    override val difficultyEasy = "Temel"
    override val difficultyMedium = "Orta"
    override val difficultyHard = "İleri"

    // Domains
    override val domainUniversity = "Üniversite"
    override val domainUniversityDesc = "Öğrenci, not, kredi ve bölüm kayıtları"
    override val domainEcommerce = "E-Ticaret"
    override val domainEcommerceDesc = "Fiyat, stok, puan, ürün ve kategori verileri"
    override val domainLibrary = "Kütüphane"
    override val domainLibraryDesc = "Sayfa, baskı yılı, kitap, yazar ve raf kayıtları"
    override val domainHealth = "Sağlık"
    override val domainHealthDesc = "Yaş, nabız, tansiyon, hasta ve poliklinik verileri"
    override val domainCorporate = "Kurumsal İK"
    override val domainCorporateDesc = "Maaş, kıdem, performans, çalışan ve departmanlar"
    override val domainCustom = "Özel Şema"
    override val domainCustomDesc = "Genel amaçlı sayısal ve metinsel sütun şeması"

    // Messages
    override val msgLessonUnmarked = "Ders tamamlandı işareti kaldırıldı."
    override val msgLessonMarked = "Ders tamamlandı olarak kaydedildi."
    override val msgChallengeVerified = "Görev başarıyla doğrulandı ve tamamlandı."
    override val msgHistoryCleared = "Sorgu geçmişi temizlendi."
    override val msgSandboxReset = "SQLite çalışma alanı fabrika örnek tablolarıyla sıfırlandı."
    override val msgProgressReset = "Ders, sınav ve görev ilerlemesi sıfırlandı."
    override val msgDatabaseCreateFailed = "Veritabanı oluşturulamadı."
    override fun msgTableCreated(table: String, rows: Int) =
        "'$table' tablosu $rows örnek kayıt ile oluşturuldu."
    override fun msgTableDeleted(table: String) = "'$table' tablosu sandbox alanından kaldırıldı."

    // Validation
    override fun errInvalidTableName(reason: String) = "Tablo adı geçersiz: $reason"
    override fun errBuiltinTable(table: String) =
        "'$table' yerleşik eğitim tablosudur. Farklı bir tablo adı belirleyin."
    override val errNeedOneField = "En az 1 sayısal veya metinsel alan seçmelisiniz."
    override val errEmptyColumns = "Sütun tanımları boş olamaz."
    override val errRowRange = "Örnek satır adedi 1 ile 200 arasında olmalıdır."
    override fun errInvalidColumn(column: String, reason: String) = "Sütun '$column' geçersiz: $reason"
    override fun errDuplicateColumn(column: String) =
        "Yinelenen sütun adı tespit edildi: '$column' (id sütunu otomatik eklenir)."

    // Common
    override val commonTryInEditor = "Editörde Dene"
    override val commonSqlExample = "SQL Örneği"
    override val commonCopied = "Kopyalandı"
    override val commonCopy = "Kopyala"

    override val commonCancel = "İptal"
    override val generatorQueryTable = "Tabloyu sorgula"
    override val practiceQuestionCode = "Soru Kodu"

    // Security guard
    override val guardEmptyQuery = "Çalıştırmak için geçerli bir SQL sorgusu girin."
    override val guardTooLong = "Sorgu uzunluğu güvenlik sınırını (8.000 karakter) aşıyor."
    override val guardAttach = "Güvenlik politikası gereği ATTACH DATABASE komutu korumalı alanda engellenmiştir."
    override val guardDetach = "Güvenlik politikası gereği DETACH komutu korumalı alanda engellenmiştir."
    override val guardLoadExtension = "Güvenlik politikası gereği harici eklenti yükleme (load_extension) engellenmiştir."
    override val guardPragma = "Yalnızca salt-okunur şema inceleme PRAGMA komutlarına (table_info, table_list, index_list) izin verilir."
    override val guardVacuumInto = "Dosya sistemine yazan VACUUM INTO komutu engellenmiştir."
    override val guardConfirmDrop =
        "Güvenli Sorgu Koruması aktif: Bu sorgu bir veritabanı nesnesini kalıcı olarak siler (DROP). Devam etmek istiyor musunuz?"
    override val guardConfirmDeleteAll =
        "Güvenli Sorgu Koruması uyarısı: WHERE koşulu olmadan DELETE çalıştırmak tablodaki tüm kayıtları siler. Devam etmek istiyor musunuz?"
    override val guardConfirmUpdateAll =
        "Güvenli Sorgu Koruması uyarısı: WHERE koşulu olmadan UPDATE çalıştırmak tablodaki tüm satırları günceller. Devam etmek istiyor musunuz?"
    override val guardIdentifierEmpty = "Alan veya tablo adı boş bırakılamaz."
    override val guardIdentifierCharset =
        "Yalnızca harf, rakam ve alt çizgi (_) kullanılabilir; harf veya _ ile başlamalıdır (en fazla 32 karakter)."
    override val guardIdentifierSqlitePrefix = "'sqlite_' öneki sistem tabloları için ayrılmıştır."
    override fun guardIdentifierReserved(name: String) =
        "'$name' ayrılmış bir SQL anahtar kelimesidir; farklı bir ad seçin."
    override val guardInvalidTableTitle = "Geçersiz Tablo Adı"
    override val guardInvalidTableDetail = "Tablo adı güvenlik doğrulamasından geçemedi."

    // Sandbox engine
    override val studioSecurityHint =
        "Korumalı SQLite alanında yalnızca güvenli sorgu ve şema işlemleri çalıştırılabilir."
    override val studioEmptyQueryTitle = "Boş Sorgu"
    override val studioEmptyQueryDetail = "Çalıştırılacak geçerli bir SQL ifadesi bulunamadı."
    override val sandboxSuccess = "Sorgu başarıyla tamamlandı."
    override val sandboxUnknownError = "Bilinmeyen SQLite hatası."
    override val sandboxErrorPrefix = "SQLite çalıştırma hatası"
    override fun sandboxUpdated(changes: Int) = "UPDATE işlemi tamamlandı. $changes kayıt güncellendi."
    override fun sandboxDeleted(changes: Int) = "DELETE işlemi tamamlandı. $changes kayıt silindi."
    override val sandboxIndexCreated = "İndeks başarıyla oluşturuldu."
    override val sandboxViewCreated = "Görünüm (VIEW) başarıyla oluşturuldu."
    override val sandboxDropped = "Veritabanı nesnesi başarıyla silindi."
    override val sandboxCommandOk = "SQL komutu başarıyla yürütüldü."
    override val sandboxTableCreated = "Yeni tablo şeması başarıyla oluşturuldu."
    override val sandboxTableAltered = "Tablo yapısı başarıyla güncellendi."
    override val errNoSuchTableTitle = "Tablo Bulunamadı"
    override fun sandboxInsertSummary(changes: Int) =
        "INSERT işlemi tamamlandı. $changes yeni kayıt eklendi."
    override val challengeSelectOnlyTitle = "Yalnızca SELECT Sorgusu"
    override val challengeSelectOnlyDetail = "Görev doğrulaması için bir SELECT sorgusu yazın."
    override val challengeSelectOnlyFeedback =
        "Sorgu görevleri veri sorgulama odaklıdır; SELECT veya WITH ifadesi ile başlamalıdır."
    override val hintCheckSchemaExplorer =
        "Şema Gezgini'nden mevcut tablo adlarını (ör. ogrenciler, dersler, urunler) kontrol edin."
    override val errNoSuchColumnTitle = "Sütun Bulunamadı"
    override val errNoSuchColumnHint =
        "Yazdığınız sütun adını ilgili tablonun kolon listesiyle karşılaştırın."
    override val errSyntaxTitle = "Sözdizimi Hatası (Syntax Error)"
    override val errSyntaxHint =
        "Eksik virgül, parantez, tırnak işareti veya yanlış SQL anahtar kelime sırası olabilir."
    override val errUniqueTitle = "Benzersizlik Kısıtlaması (UNIQUE)"
    override val errUniqueHint =
        "Aynı birincil anahtar veya benzersiz alan değerini tekrar eklemeye çalıştınız."
    override val errForeignKeyTitle = "Yabancı Anahtar Hatası (FOREIGN KEY)"
    override val errForeignKeyHint = "Referans verilen ana tabloda karşılık gelen kayıt mevcut değil."
    override val errNotNullTitle = "NOT NULL Kısıtlaması"
    override val errNotNullHint = "Zorunlu bir sütuna boş (NULL) değer atanmaya çalışıldı."
    override val errGenericTitle = "SQLite Çalıştırma Hatası"
    override val errGenericHint =
        "Sorgunuzun tablo adlarını, veri tiplerini ve SQL sözdizimini gözden geçirin."

    // Verification feedback
    override fun verifyMatched(rows: Int) =
        "Tebrikler! Sorgunuz beklenen $rows satırlık sonuç kümesiyle birebir eşleşti."
    override fun verifyColumnMismatch(expected: Int, expectedCols: String, actual: Int) =
        "Dönen sütun sayısı uyuşmuyor. Beklenen: $expected sütun ($expectedCols), sizin sonucunuz: $actual sütun."
    override fun verifyRowMismatch(expected: Int, actual: Int) =
        "Satır sayısı eşleşmedi. Beklenen: $expected satır, dönen: $actual satır. WHERE veya GROUP BY koşullarınızı kontrol edin."
    override val verifyOrderMismatch =
        "Satır verileri yakın ancak sıralama (ORDER BY) veya sütun sırası beklenenle uyuşmuyor."
    override val verifyValueMismatch =
        "Satır değerleri beklenen sonuçla eşleşmiyor. Filtreleme veya hesaplama ifadelerinizi gözden geçirin."
}
