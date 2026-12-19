# SQLforEveryone

<p align="center">
  <img src="docs/banner.svg" alt="SQLforEveryone — çevrimdışı SQL ve veritabanı öğrenme platformu" width="100%">
</p>

<p align="center">
  <strong>Çevrimdışı SQL ve veri tabanı yönetim sistemleri öğrenme platformu</strong><br>
  <em>Offline SQL &amp; database-systems learning platform</em>
</p>

<p align="center">
  <a href="#turkce"><img src="docs/assets/flag_tr.svg" alt="Türkçe" width="22" height="15" valign="middle" /> <strong>Türkçe</strong></a>
  &nbsp;&nbsp;•&nbsp;&nbsp;
  <a href="#english"><img src="docs/assets/flag_gb.svg" alt="English" width="22" height="15" valign="middle" /> <strong>English</strong></a>
</p>

<p align="center">
  <a href="https://github.com/MrSpy00/SQLforEveryone/releases"><img alt="Version" src="https://img.shields.io/badge/version-0.0.1-4ADE80?style=flat-square"></a>
  <img alt="Android" src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?style=flat-square&logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
  <img alt="Offline" src="https://img.shields.io/badge/network-not%20required-22C55E?style=flat-square">
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/license-MIT-blue?style=flat-square"></a>
</p>

---

<a id="turkce"></a>
## <img src="docs/assets/flag_tr.svg" alt="Türkçe" width="28" height="19" valign="middle" /> Türkçe

Tamamen çevrimdışı çalışan bir SQL ve ilişkisel veritabanı öğrenme Android uygulaması. Yapılandırılmış bir müfredatı gerçek bir SQLite motoruyla birleştirir: her örnek, sınav cevabı ve uygulamalı görev cihaz üzerinde çalıştırılıp doğrulanır; hiçbir aşamada ağ erişimi kullanılmaz.

### Neler var

| Modül | İçerik |
|---|---|
| **Akademi** | 10 ders — SELECT/WHERE, sıralama, toplama fonksiyonları, JOIN, alt sorgular, DDL/DML, kısıtlar ve indeksler, normalizasyon (1NF–3NF), transaction ve ACID, veri tipleri ve CASE |
| **Üreteç** | Seçilen sayısal/metinsel alan sayısı ve satır sayısından gerçek bir SQLite tablosu üretir, DDL ve örnek veriyi önizler, doğrudan editöre aktarır |
| **SQL Stüdyosu** | Sözdizimi renklendirmeli editör, satır numaraları, şema gezgini, sorgu geçmişi, çalışma süresi ve satır metrikleri |
| **Test** | 4 konu sınavı (20 soru) ve 8 uygulamalı SQL görevi; görev çözümü gerçek sonuç kümesiyle doğrulanır |
| **Ayarlar** | Dil (Türkçe/İngilizce), tema (koyu/açık/sistem), editör yazı boyutu, sözdizimi renklendirme, satır numaraları, azaltılmış hareket, dokunsal geri bildirim, sonuç satırı sınırı, güvenli sorgu koruması |

Arayüzün ve müfredatın tamamı **Türkçe** ve **İngilizce** olarak kullanılabilir.

### Mimari

```
Compose UI (5 sekme + tablet NavigationRail)
        ↓
MainViewModel (StateFlow)
        ↓
AppRepository ──┬── SqlSandboxEngine     (izole SQLite: sqlforeveryone_sandbox.db)
                ├── AutoDatabaseGenerator
                ├── AppMetaDatabase      (Room: ilerleme, geçmiş, katalog)
                └── SettingsDataStore    (DataStore: tercihler)
```

**İki ayrı veritabanı** kasıtlıdır: kullanıcı stüdyoda `DROP TABLE` çalıştırsa bile uygulamanın ilerleme ve ayar verisi etkilenmez. Sandbox tek dokunuşla fabrika tablolarına döner.

### Güvenlik

- Tüm kullanıcı sorguları yalnızca izole sandbox veritabanında çalışır.
- `ATTACH`, `DETACH`, `LOAD_EXTENSION` ve yazma amaçlı `PRAGMA` komutları engellenir; yalnızca salt-okunur şema `PRAGMA`'larına izin verilir.
- Sorgu görevleri `SELECT`/`WITH` ile sınırlıdır.
- Tablo/sütun adları katı bir ASCII tanımlayıcı izin listesinden geçer; örnek veriler parametreli `ContentValues` ile yazılır.
- Harici bağlantılar yalnızca `https` + alan adı allowlist'i ile açılır.
- Uygulama **hiçbir Android izni istemez**, `allowBackup="false"` ve tüm alanları dışlayan `dataExtractionRules` ile derlenir; release derlemesinde R8 küçültme ve kaynak daraltma açıktır.

### Derleme

```bash
# Windows
gradlew.bat assembleDebug

# Linux / macOS
./gradlew assembleDebug
```

Android Studio Ladybug veya üzeri ya da JDK 17+ ve Android SDK 36 gerekir.

`release` imzası `keystore.properties` dosyasından (git tarafından yok sayılır) ya da `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` ortam değişkenlerinden okunur. Tanımlı değilse release derlemesi imzasız üretilir.

### Testler

```bash
gradlew.bat testDebugUnitTest
```

Yirmi üç birim ve Robolectric entegrasyon testi `SqlSecurityGuard` sınırını, sandbox motorunu ve temel arayüz gezinmesini kapsar: sandbox kaçış komutlarının engellenmesi, yıkıcı sorgu onay akışı, string-literal ile atlatma direnci, tanımlayıcı doğrulaması, sorgu uzunluğu sınırları, yorum toleranslı ifade ayrıştırma, müfredat/görev SQL'lerinin çalıştırılması, otomatik tablo üreteci ve sekme gezinmesi.

Not: Robolectric için JDK 17–22 gerekir; daha yeni JDK'larda yerel SQLite çalışma zamanı yüklenmez. Birim test JVM yereli `en_US` olarak sabitlenmiştir (Türkçe yerel ayarı Windows'ta yerel kütüphane adı çözümlemesini bozar).

### Teknoloji

Kotlin · Jetpack Compose (Material 3) · Room · DataStore · SQLite · Coroutines · Space Grotesk / Plus Jakarta Sans / JetBrains Mono

### Bağlantılar ve lisans

- Web: [aegissoft.com.tr](https://aegissoft.com.tr/)
- GitHub: [MrSpy00](https://github.com/MrSpy00)
- Lisans: MIT — [LICENSE](LICENSE)

---

<a id="english"></a>
## <img src="docs/assets/flag_gb.svg" alt="English" width="28" height="19" valign="middle" /> English

A fully offline Android application for learning SQL and relational database systems. It combines a structured curriculum with a real SQLite engine: every example, quiz answer, and practical challenge is executed and verified on-device, with no network access at any point.

### What's inside

| Module | Contents |
|---|---|
| **Academy** | 10 lessons — SELECT/WHERE, sorting, aggregate functions, JOINs, subqueries, DDL/DML, constraints and indexes, normalization (1NF–3NF), transactions and ACID, data types and CASE |
| **Builder** | Generates a real SQLite table from a chosen numeric/text field count and row count, previews the DDL and sample data, and hands it straight to the editor |
| **SQL Studio** | Syntax-highlighted editor with line numbers, schema explorer, query history, execution timing and row metrics |
| **Practice** | 4 topic quizzes (20 questions) and 8 practical SQL challenges verified against a reference result set |
| **Settings** | Language (Turkish/English), theme (dark/light/system), editor font size, syntax highlighting, line numbers, reduced motion, haptics, result row cap, safe-query guard |

The entire interface and curriculum are available in **Turkish** and **English**.

### Architecture

```
Compose UI (5 tabs + tablet navigation rail)
        ↓
MainViewModel (StateFlow)
        ↓
AppRepository ──┬── SqlSandboxEngine     (isolated SQLite: sqlforeveryone_sandbox.db)
                ├── AutoDatabaseGenerator
                ├── AppMetaDatabase      (Room: progress, history, catalog)
                └── SettingsDataStore    (DataStore: preferences)
```

Two separate databases is deliberate: even if a learner runs `DROP TABLE` in the studio, progress and settings survive. The sandbox resets to the factory sample tables in one tap.

### Security model

- Every user query runs only inside the isolated sandbox database.
- `ATTACH`, `DETACH`, `LOAD_EXTENSION`, and write-capable `PRAGMA` statements are blocked; only read-only schema `PRAGMA`s are allowed.
- Practical challenges are restricted to `SELECT` / `WITH`.
- Table and column names pass a strict ASCII identifier allowlist; sample rows are written through parameterized `ContentValues`.
- External links open only through an `https` + host allowlist.
- The app requests **no Android permissions**, is built with `allowBackup="false"`, `dataExtractionRules` excluding every domain, and release builds enable R8 shrinking and resource shrinking.

### Build

```bash
# Windows
gradlew.bat assembleDebug

# Linux / macOS
./gradlew assembleDebug
```

Requires Android Studio Ladybug or newer, or JDK 17+ with Android SDK 36.

Release signing reads `keystore.properties` (git-ignored) or the `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` environment variables. Without them a release build is produced unsigned.

### Tests

```bash
gradlew.bat testDebugUnitTest
```

Twenty-three unit and Robolectric integration tests cover the `SqlSecurityGuard` boundary, the sandbox engine, and core UI navigation: sandbox escape blocking, destructive-query confirmation, string-literal bypass resistance, identifier validation, query length limits, comment-tolerant statement splitting, curriculum/challenge SQL execution, automatic table generation, and tab navigation.

Note: Robolectric needs a JDK 17–22 toolchain. On newer JDKs its native SQLite runtime fails to load; the unit-test JVM locale is pinned to `en_US` because the Turkish locale breaks native library name resolution on Windows.

### Tech

Kotlin · Jetpack Compose (Material 3) · Room · DataStore · SQLite · Coroutines · Space Grotesk / Plus Jakarta Sans / JetBrains Mono

### Links and license

- Web: [aegissoft.com.tr](https://aegissoft.com.tr/)
- GitHub: [MrSpy00](https://github.com/MrSpy00)
- License: MIT — [LICENSE](LICENSE)
