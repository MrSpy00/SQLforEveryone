package com.aegissoft.sqlforeveryone.data.curriculum

object CurriculumLessonsDataEn {

    val lessons: List<LessonItem> = listOf(
        LessonItem(
            id = "sql_intro",
            orderNumber = 1,
            category = LessonCategory.TEMEL,
            title = "SQL and Relational Database Fundamentals",
            subtitle = "Tables, rows and columns, plus using SELECT / DISTINCT",
            readMinutes = 4,
            difficulty = DifficultyLevel.KOLAY,
            sections = listOf(
                LessonSection(
                    heading = "What Is a Relational Database?",
                    body = "A Database Management System (DBMS) stores data in an organized, consistent and quickly accessible form. In the relational model data lives in tables (relations); each row (tuple) represents a record and each column (attribute) represents a property of that record.",
                    keyPoints = listOf(
                        "A Primary Key (PRIMARY KEY) uniquely identifies every row.",
                        "SQL (Structured Query Language) is the international standard language for defining and querying a database.",
                        "The SELECT statement reads records from the database and does not modify data."
                    )
                ),
                LessonSection(
                    heading = "SELECT and DISTINCT Syntax",
                    body = "The asterisk (*) can return every column, but real projects list only the required column names for performance and readability. Add DISTINCT to remove duplicate values.",
                    syntaxBlock = "SELECT sutun1, sutun2\nFROM tablo_adi;\n\nSELECT DISTINCT sutun1\nFROM tablo_adi;"
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Listing Student Name and Department",
                    explanation = "Fetches only the ad_soyad, bolum and not_ortalamasi columns from the ogrenciler table.",
                    sql = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler;",
                    expectedSummary = "The name, department and grade average of 10 students are listed."
                ),
                LessonCodeExample(
                    title = "Finding Distinct Departments",
                    explanation = "Uses DISTINCT to return the unique department names in the university.",
                    sql = "SELECT DISTINCT bolum\nFROM ogrenciler;",
                    expectedSummary = "Each department name appears only once in the result table."
                )
            ),
            proTip = "In production, naming only the columns you need instead of SELECT * substantially reduces network traffic and memory usage."
        ),
        LessonItem(
            id = "where_filter",
            orderNumber = 2,
            category = LessonCategory.TEMEL,
            title = "Conditional Filtering with WHERE",
            subtitle = "Comparison operators, AND/OR, IN, BETWEEN and LIKE",
            readMinutes = 5,
            difficulty = DifficultyLevel.KOLAY,
            sections = listOf(
                LessonSection(
                    heading = "Filtering Records by Condition",
                    body = "The WHERE clause returns only the rows that satisfy the given logical condition. Text comparisons are wrapped in single quotes ('...'), while numeric values are written without quotes.",
                    syntaxBlock = "SELECT sutunlar\nFROM tablo_adi\nWHERE kosul1 AND (kosul2 OR kosul3);",
                    keyPoints = listOf(
                        "BETWEEN checks a range and includes both the lower and upper bounds.",
                        "The IN operator combines several OR conditions into one clean list.",
                        "LIKE matches patterns: '%' stands for zero or more characters and '_' for a single character."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Students with a GPA Above 3.50",
                    explanation = "Applies a comparison operator (>=) and a multi-condition filter with AND.",
                    sql = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler\nWHERE not_ortalamasi >= 3.50\n  AND sehir IN ('İstanbul', 'Ankara');",
                    expectedSummary = "Lists students located in Istanbul or Ankara whose average is 3.50 or above."
                ),
                LessonCodeExample(
                    title = "Filtering Products with LIKE and BETWEEN",
                    explanation = "Finds products priced between 1000 and 6000 TL, or those whose name contains 'SSD'.",
                    sql = "SELECT urun_adi, kategori, fiyat\nFROM urunler\nWHERE fiyat BETWEEN 1000 AND 6000\n   OR urun_adi LIKE '%SSD%';",
                    expectedSummary = "Returns hardware and storage products that fall in the price range or have SSD in their name."
                )
            ),
            proTip = "AND has higher precedence than OR. Always use parentheses in complex conditions to avoid logic errors."
        ),
        LessonItem(
            id = "order_limit",
            orderNumber = 3,
            category = LessonCategory.TEMEL,
            title = "ORDER BY, LIMIT and Pagination",
            subtitle = "Ascending/descending sorting, multi-column priority and OFFSET",
            readMinutes = 4,
            difficulty = DifficultyLevel.KOLAY,
            sections = listOf(
                LessonSection(
                    heading = "Sorting and Limiting Results",
                    body = "ORDER BY sorts returned records by one or more columns in ascending (ASC) or descending (DESC) order. LIMIT restricts the number of returned records, while OFFSET skips a given number of rows from the start.",
                    syntaxBlock = "SELECT sutunlar\nFROM tablo_adi\nORDER BY sutun1 DESC, sutun2 ASC\nLIMIT 5 OFFSET 0;",
                    keyPoints = listOf(
                        "The default sort direction is ASC (smallest to largest / A to Z).",
                        "The ORDER BY ... DESC LIMIT N pattern finds the top N highest-scoring records.",
                        "On large tables, LIMIT speeds up the application's response time."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Top 5 Highest-Performing Students",
                    explanation = "Sorts students by grade average from highest to lowest and returns the first 5 records.",
                    sql = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler\nORDER BY not_ortalamasi DESC, ad_soyad ASC\nLIMIT 5;",
                    expectedSummary = "The 5 students with the highest averages are displayed in order."
                ),
                LessonCodeExample(
                    title = "The 3 Most Expensive Products",
                    explanation = "Sorts the urunler table in descending order by the fiyat column.",
                    sql = "SELECT urun_adi, fiyat, stok_adedi\nFROM urunler\nORDER BY fiyat DESC\nLIMIT 3;",
                    expectedSummary = "Lists the 3 products with the highest price."
                )
            ),
            proTip = "When the sort key can contain equal values, adding a second column (e.g. id ASC) guarantees deterministic pagination."
        ),
        LessonItem(
            id = "aggregates_group",
            orderNumber = 4,
            category = LessonCategory.SORGULAMA,
            title = "Aggregate Functions, GROUP BY and HAVING",
            subtitle = "Grouping and group filtering with COUNT, SUM, AVG, MIN, MAX",
            readMinutes = 6,
            difficulty = DifficultyLevel.ORTA,
            sections = listOf(
                LessonSection(
                    heading = "Summary Statistics and Grouping",
                    body = "Aggregate functions compute a single summary value across many rows. GROUP BY groups rows by a shared column value and computes each group separately.",
                    syntaxBlock = "SELECT grup_sutunu, COUNT(*) AS adet, AVG(deger) AS ortalama\nFROM tablo_adi\nWHERE satir_kosulu\nGROUP BY grup_sutunu\nHAVING COUNT(*) >= 2;",
                    keyPoints = listOf(
                        "WHERE filters individual rows before grouping; HAVING filters groups after grouping.",
                        "COUNT(*) counts every row, while COUNT(sutun) counts only non-NULL values.",
                        "ROUND(AVG(sutun), 2) rounds decimal averages to two places."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Student Count and Grade Average by Department",
                    explanation = "Computes the number of students and the average grade for each department.",
                    sql = "SELECT bolum,\n       COUNT(*) AS ogrenci_sayisi,\n       ROUND(AVG(not_ortalamasi), 2) AS genel_ortalama,\n       MAX(not_ortalamasi) AS en_yuksek\nFROM ogrenciler\nGROUP BY bolum\nORDER BY genel_ortalama DESC;",
                    expectedSummary = "Student count, average and highest grade are summarized per department."
                ),
                LessonCodeExample(
                    title = "Categories with Total Stock Above 40 (HAVING)",
                    explanation = "Groups products by category and filters categories whose total stock exceeds 40.",
                    sql = "SELECT kategori,\n       COUNT(*) AS urun_cesidi,\n       SUM(stok_adedi) AS toplam_stok\nFROM urunler\nGROUP BY kategori\nHAVING SUM(stok_adedi) > 40;",
                    expectedSummary = "Only categories whose total stock is above 40 are listed."
                )
            ),
            proTip = "SQL executes in this order: FROM -> WHERE -> GROUP BY -> HAVING -> SELECT -> ORDER BY -> LIMIT. Knowing this order lets you write complex queries without mistakes."
        ),
        LessonItem(
            id = "joins_mastery",
            orderNumber = 5,
            category = LessonCategory.SORGULAMA,
            title = "Joining Tables: INNER and LEFT JOIN",
            subtitle = "Combining related tables through foreign keys",
            readMinutes = 7,
            difficulty = DifficultyLevel.ORTA,
            sections = listOf(
                LessonSection(
                    heading = "Combining Relational Data",
                    body = "In normalized databases data is split into logical tables (e.g. ogrenciler, dersler and kayitlar). JOIN statements match those tables on shared key columns (PRIMARY KEY = FOREIGN KEY) to produce meaningful reports.",
                    syntaxBlock = "SELECT a.sutun, b.sutun\nFROM tablo_a AS a\nINNER JOIN tablo_b AS b ON a.id = b.a_id;",
                    keyPoints = listOf(
                        "INNER JOIN returns only records that have a match in both tables.",
                        "LEFT JOIN keeps every record from the left table and writes NULL when the right table has no match.",
                        "Table aliases (AS o, AS k, AS d) keep long queries simple and readable."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Joining Student, Course and Exam Grades",
                    explanation = "Joins three tables (ogrenciler, kayitlar, dersler) with two INNER JOINs.",
                    sql = "SELECT o.ad_soyad,\n       d.ders_kodu,\n       d.ders_adi,\n       k.vize,\n       k.final_notu,\n       k.harf_notu\nFROM kayitlar AS k\nINNER JOIN ogrenciler AS o ON k.ogrenci_id = o.id\nINNER JOIN dersler AS d ON k.ders_id = d.id\nORDER BY k.final_notu DESC;",
                    expectedSummary = "Student name, course name and exam grades merge into a single table for each enrollment record."
                ),
                LessonCodeExample(
                    title = "Finding Products with No Orders (LEFT JOIN)",
                    explanation = "Uses the LEFT JOIN + IS NULL technique to find products with no row in the siparisler table.",
                    sql = "SELECT u.urun_adi, u.kategori, u.fiyat\nFROM urunler AS u\nLEFT JOIN siparisler AS s ON u.id = s.urun_id\nWHERE s.id IS NULL;",
                    expectedSummary = "Identifies products that have never been ordered."
                )
            ),
            proTip = "If you put filters on the right table in WHERE rather than in the ON block, your LEFT JOIN can silently behave like an INNER JOIN."
        ),
        LessonItem(
            id = "subqueries_cte",
            orderNumber = 6,
            category = LessonCategory.SORGULAMA,
            title = "Subqueries and CTEs (WITH)",
            subtitle = "Nested dynamic filtering and common table expressions",
            readMinutes = 6,
            difficulty = DifficultyLevel.ZOR,
            sections = listOf(
                LessonSection(
                    heading = "Nested Queries and Readable CTE Structure",
                    body = "Subqueries let you use one query's output as a condition or data source for another query. A CTE (Common Table Expression), written with the WITH keyword, splits complex analysis into readable steps.",
                    syntaxBlock = "WITH ozet AS (\n    SELECT kategori, AVG(fiyat) AS ort_fiyat\n    FROM urunler\n    GROUP BY kategori\n)\nSELECT * FROM ozet WHERE ort_fiyat > 2000;",
                    keyPoints = listOf(
                        "Scalar subqueries return a single value (e.g. the overall average).",
                        "CTE blocks make complex, multi-layered subqueries modular.",
                        "CASE WHEN expressions add conditional labels to result columns."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Students Above the Overall Average",
                    explanation = "Uses a scalar subquery inside WHERE to compute a dynamic threshold.",
                    sql = "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler\nWHERE not_ortalamasi > (\n    SELECT AVG(not_ortalamasi) FROM ogrenciler\n)\nORDER BY not_ortalamasi DESC;",
                    expectedSummary = "Returns high-performing students whose average exceeds the overall average of all students."
                ),
                LessonCodeExample(
                    title = "Order Revenue Analysis with a CTE",
                    explanation = "Uses a WITH block to compute total sales revenue per product and filters the top earners.",
                    sql = "WITH urun_ciro AS (\n    SELECT u.urun_adi,\n           SUM(s.adet) AS satilan_adet,\n           SUM(s.toplam_tutar) AS toplam_ciro\n    FROM siparisler s\n    INNER JOIN urunler u ON s.urun_id = u.id\n    GROUP BY u.urun_adi\n)\nSELECT * FROM urun_ciro\nWHERE toplam_ciro >= 6000\nORDER BY toplam_ciro DESC;",
                    expectedSummary = "Lists products that generate 6000 TL or more in revenue, starting from the highest."
                )
            ),
            proTip = "CTEs make reports with multiple JOINs and groupings easier to maintain and eliminate repeated subqueries."
        ),
        LessonItem(
            id = "ddl_schema",
            orderNumber = 7,
            category = LessonCategory.TASARIM,
            title = "DDL: CREATE, ALTER and DROP TABLE",
            subtitle = "Table schema design, data types and integrity constraints",
            readMinutes = 6,
            difficulty = DifficultyLevel.ORTA,
            sections = listOf(
                LessonSection(
                    heading = "Data Definition Language (DDL)",
                    body = "DDL statements create and change the structural skeleton of a database. Correct data types (INTEGER, REAL, TEXT) and integrity constraints (PRIMARY KEY, NOT NULL, UNIQUE, CHECK, FOREIGN KEY) stop bad data from entering in the first place.",
                    syntaxBlock = "CREATE TABLE kitaplar (\n    id INTEGER PRIMARY KEY AUTOINCREMENT,\n    isbn TEXT NOT NULL UNIQUE,\n    baslik TEXT NOT NULL,\n    sayfa INTEGER CHECK(sayfa > 0)\n);",
                    keyPoints = listOf(
                        "IF NOT EXISTS prevents an error when the table already exists.",
                        "ALTER TABLE ADD COLUMN adds a new column to an existing table.",
                        "DROP TABLE permanently removes the table and all of its rows."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Creating a New Table with Constraints",
                    explanation = "Creates a safe project tracking table with CHECK and UNIQUE constraints.",
                    sql = "CREATE TABLE IF NOT EXISTS proje_gorevleri (\n    id INTEGER PRIMARY KEY AUTOINCREMENT,\n    gorev_adi TEXT NOT NULL,\n    oncelik INTEGER NOT NULL CHECK(oncelik BETWEEN 1 AND 5),\n    durum TEXT NOT NULL DEFAULT 'Açık'\n);\nPRAGMA table_info(proje_gorevleri);",
                    expectedSummary = "The proje_gorevleri table is created and its column schema is shown with PRAGMA."
                )
            ),
            proTip = "Use the 'Generator' tab in this app to enter how many numeric and text fields you want and instantly create tables with generated DDL and sample data."
        ),
        LessonItem(
            id = "dml_crud",
            orderNumber = 8,
            category = LessonCategory.TASARIM,
            title = "DML: INSERT, UPDATE and DELETE",
            subtitle = "Inserting records, conditional updates and safe deletion",
            readMinutes = 5,
            difficulty = DifficultyLevel.KOLAY,
            sections = listOf(
                LessonSection(
                    heading = "Data Manipulation Language (DML)",
                    body = "DML statements add, change and delete the data inside tables. Forgetting the WHERE condition in UPDATE and DELETE statements in particular causes the entire table to be affected.",
                    syntaxBlock = "INSERT INTO tablo (sutun1, sutun2) VALUES ('deger', 100);\n\nUPDATE tablo SET sutun2 = 120 WHERE id = 1;\n\nDELETE FROM tablo WHERE id = 1;",
                    keyPoints = listOf(
                        "Listing column names explicitly in INSERT INTO is safe against schema changes.",
                        "Before running UPDATE or DELETE, test the same WHERE condition with SELECT.",
                        "Parameterized queries (prepared statements) fully prevent SQL injection attacks."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Adding and Verifying a New Product",
                    explanation = "Inserts a new record into the urunler table and lists the most recently added products.",
                    sql = "INSERT INTO urunler (urun_adi, kategori, fiyat, stok_adedi, puan)\nVALUES ('Mekanik NumPad', 'Aksesuar', 1150.0, 25, 4.7);\n\nSELECT * FROM urunler ORDER BY id DESC LIMIT 3;",
                    expectedSummary = "The new product is inserted and the 3 most recent rows of the table are shown."
                )
            ),
            proTip = "With 'Safe Query Protection' enabled in Settings, the system asks for extra confirmation when you try to run an UPDATE/DELETE without WHERE or a DROP."
        ),
        LessonItem(
            id = "normalization",
            orderNumber = 9,
            category = LessonCategory.ILERI,
            title = "Normalization Rules (1NF, 2NF, 3NF)",
            subtitle = "Eliminating data redundancy and update and delete anomalies",
            readMinutes = 7,
            difficulty = DifficultyLevel.ZOR,
            sections = listOf(
                LessonSection(
                    heading = "Why Is Normalization Necessary?",
                    body = "Normalization is the process of decomposing relational tables according to specific rules to minimize data redundancy and prevent insert, update and delete anomalies.",
                    keyPoints = listOf(
                        "1NF (First Normal Form): every cell holds a single, indivisible (atomic) value and there are no repeating column groups.",
                        "2NF (Second Normal Form): 1NF is satisfied and every non-key column depends fully on the whole composite primary key (no partial dependency).",
                        "3NF (Third Normal Form): 2NF is satisfied and there is no transitive dependency between non-key columns."
                    )
                ),
                LessonSection(
                    heading = "A 3NF Example from This App",
                    body = "The ogrenciler, dersler and kayitlar tables are designed to satisfy 3NF. A student's department or a course's credits are stored once in their own base table instead of repeating in every exam grade row."
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Combined Report from 3NF Relational Tables",
                    explanation = "Derives student grade averages from three decomposed tables with no data redundancy.",
                    sql = "SELECT o.ad_soyad,\n       COUNT(k.id) AS alinan_ders,\n       ROUND(AVG(k.vize * 0.4 + k.final_notu * 0.6), 1) AS agirlikli_ort\nFROM ogrenciler o\nINNER JOIN kayitlar k ON o.id = k.ogrenci_id\nGROUP BY o.id, o.ad_soyad\nORDER BY agirlikli_ort DESC;",
                    expectedSummary = "Computes the number of courses each student took and their weighted exam average."
                )
            ),
            proTip = "3NF is the ideal balance for most OLTP (transactional) systems. Analytical reporting systems may denormalize deliberately to speed up reads."
        ),
        LessonItem(
            id = "indexing_acid",
            orderNumber = 10,
            category = LessonCategory.ILERI,
            title = "Indexes, Transactions and ACID Principles",
            subtitle = "B-Tree index performance, query plan analysis and transaction integrity",
            readMinutes = 6,
            difficulty = DifficultyLevel.ZOR,
            sections = listOf(
                LessonSection(
                    heading = "Indexes and EXPLAIN QUERY PLAN",
                    body = "Indexes (usually a B-Tree data structure) allow searches in logarithmic O(log n) time on large tables instead of a full table scan (Full Table Scan). However, too many indexes increase the cost of INSERT and UPDATE.",
                    syntaxBlock = "CREATE INDEX IF NOT EXISTS idx_ogrenci_bolum\nON ogrenciler(bolum);\n\nEXPLAIN QUERY PLAN\nSELECT * FROM ogrenciler WHERE bolum = 'Yazılım Mühendisliği';"
                ),
                LessonSection(
                    heading = "ACID Transaction Properties",
                    body = "In banking, stock deduction or multi-table updates, data integrity is protected by the ACID guarantee:",
                    keyPoints = listOf(
                        "Atomicity: all steps of a transaction either complete together or are fully rolled back on error (ROLLBACK).",
                        "Consistency: the database preserves every defined constraint after each transaction.",
                        "Isolation: concurrently running transactions never see each other's intermediate state.",
                        "Durability: committed data stays on disk even through a power loss."
                    )
                )
            ),
            examples = listOf(
                LessonCodeExample(
                    title = "Creating an Index and Inspecting the Query Plan",
                    explanation = "Adds an index on the bolum column and shows the SQLite query optimization plan.",
                    sql = "CREATE INDEX IF NOT EXISTS idx_ogrenci_bolum ON ogrenciler(bolum);\nEXPLAIN QUERY PLAN\nSELECT ad_soyad, not_ortalamasi\nFROM ogrenciler\nWHERE bolum = 'Yazılım Mühendisliği';",
                    expectedSummary = "Shows that SQLite uses the idx_ogrenci_bolum index instead of a full scan."
                )
            ),
            proTip = "Indexing the frequently used, highly selective columns in WHERE, JOIN ON and ORDER BY clauses delivers the biggest performance gain."
        )
    )
}
