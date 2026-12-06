# SQLforEveryone

Türkçe, tamamen çevrimdışı bir **SQL ve Veri Tabanı Yönetim Sistemleri** öğrenme platformu.
W3Schools yaklaşımını mobil bir IDE deneyimiyle birleştirir: konu anlatımı, canlı SQL editörü,
konu sınavları, çıktısı gerçek SQLite üzerinde doğrulanan sorgu görevleri ve sayısal/metinsel
alan adetlerinden otomatik veritabanı üretimi.

## Ne var?

| Modül | İçerik |
|---|---|
| **Akademi** | 12 ders — SELECT/WHERE, sıralama, toplama fonksiyonları, JOIN, alt sorgular, DDL/DML, kısıtlar ve indeksler, normalizasyon (1NF–3NF), transaction ve ACID, veri tipleri, CASE |
| **Üreteç** | Sayısal/metinsel alan sayısı, satır sayısı ve domain şablonu ile gerçek SQLite tablosu üretir; üretilen DDL/DML kodunu ve veriyi gösterir |
| **SQL Stüdyosu** | Sözdizimi renklendirmeli editör, satır numaraları, şema gezgini, sorgu geçmişi, çalışma süresi ve satır metrikleri |
| **Test** | 5 konu sınavı (17 soru) ve 8 uygulamalı sorgu görevi; görev çözümü gerçek sonuç kümesi karşılaştırmasıyla doğrulanır |
| **Ayarlar** | Tema (koyu/açık/sistem), editör yazı boyutu, sözdizimi renklendirme, satır numaraları, azaltılmış hareket, dokunsal geri bildirim, sonuç satırı sınırı, güvenli sorgu koruması |

## Mimari

```
Compose UI (5 sekme + tablet NavigationRail)
        ↓
MainViewModel (StateFlow)
        ↓
AppRepository ──┬── SqlSandboxEngine     (izole SQLite: sqlforeveryone_sandbox.db)
                ├── AutoDatabaseGenerator
                ├── AppMetaDatabase       (Room: ilerleme, geçmiş, katalog)
                └── SettingsDataStore     (DataStore: tercihler)
```

**İki ayrı veritabanı** kasıtlıdır: kullanıcı stüdyoda `DROP TABLE` çalıştırsa bile
uygulamanın ilerleme ve ayar verisi etkilenmez. Sandbox tek dokunuşla fabrika tablolarına döner.

## Güvenlik

- Tüm kullanıcı sorguları yalnızca izole sandbox veritabanında çalışır.
- `ATTACH`, `DETACH`, `LOAD_EXTENSION` ve yazma amaçlı `PRAGMA` komutları engellenir;
  yalnızca salt-okunur şema `PRAGMA`'larına izin verilir.
- Sorgu görevleri `SELECT`/`WITH` ile sınırlıdır.
- Tablo/sütun adları katı bir tanımlayıcı izin listesinden geçer; örnek veriler
  parametreli `ContentValues` ile yazılır.
- Harici bağlantılar yalnızca `https` + alan adı allowlist'i ile açılır.
- Uygulama hiçbir Android izni istemez, `allowBackup="false"` ile derlenir,
  release derlemesinde R8 küçültme ve kaynak daraltma açıktır.

## Derleme

```bash
# Windows
gradlew.bat assembleDebug

# Linux / macOS
./gradlew assembleDebug
```

- Android Studio (Ladybug veya üzeri) ya da JDK 17+ ve Android SDK 36 gerekir.
- `release` imzası ortam değişkenlerinden okunur: `KEYSTORE_PATH`, `STORE_PASSWORD`,
  `KEY_ALIAS`, `KEY_PASSWORD`. Tanımlı değilse release imzasız üretilir.

## Testler

```bash
gradlew.bat testDebugUnitTest
```

`SqlSecurityGuard` için birim testleri: sandbox kaçış komutlarının engellenmesi,
yıkıcı sorgu onay akışı ve tanımlayıcı doğrulaması.

## Teknoloji

Kotlin · Jetpack Compose (Material 3) · Room · DataStore · SQLite · Coroutines
· Space Grotesk / Plus Jakarta Sans / JetBrains Mono

## Bağlantılar

- Web: [aegissoft.com.tr](https://aegissoft.com.tr/)
- GitHub: [MrSpy00](https://github.com/MrSpy00)

## Lisans

Bu proje eğitim amacıyla geliştirilmiştir.
