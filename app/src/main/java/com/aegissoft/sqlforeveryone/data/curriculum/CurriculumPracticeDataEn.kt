package com.aegissoft.sqlforeveryone.data.curriculum

object CurriculumPracticeDataEn {

    val quizzes: List<TopicQuiz> = listOf(
        TopicQuiz(
            id = "quiz_sql_basics",
            title = "SQL Basics and Filtering",
            subtitle = "SELECT, DISTINCT, WHERE, LIKE, BETWEEN and ORDER BY",
            category = LessonCategory.TEMEL,
            difficulty = DifficultyLevel.KOLAY,
            questions = listOf(
                QuizQuestion(
                    id = "q_b1",
                    prompt = "Which keyword is used to remove duplicate values from a column and list only unique records?",
                    options = listOf("UNIQUE", "DISTINCT", "GROUP", "ONLY"),
                    correctIndex = 1,
                    explanation = "SELECT DISTINCT deduplicates repeated rows in the specified column or combination of columns."
                ),
                QuizQuestion(
                    id = "q_b2",
                    prompt = "Which of the following LIKE patterns matches all texts that start with the word 'Veri'?",
                    options = listOf("'%Veri'", "'_Veri_'", "'Veri%'", "'*Veri*'"),
                    correctIndex = 2,
                    explanation = "In SQL the '%' wildcard represents zero or more characters. 'Veri%' finds all texts that start with Veri."
                ),
                QuizQuestion(
                    id = "q_b3",
                    prompt = "If no sort direction is specified in ORDER BY, which order does SQL apply by default?",
                    options = listOf("DESC (Descending)", "RANDOM (Random)", "ASC (Ascending)", "It returns an error"),
                    correctIndex = 2,
                    explanation = "ORDER BY sorts in ascending order by default (ASC — smallest to largest / A to Z)."
                ),
                QuizQuestion(
                    id = "q_b4",
                    prompt = "Which records does the following query return?",
                    codeSnippet = "SELECT urun_adi FROM urunler\nWHERE fiyat BETWEEN 1000 AND 2000;",
                    options = listOf(
                        "Those with a price greater than 1000 and less than 2000 (boundaries excluded)",
                        "Those with a price between 1000 and 2000 inclusive",
                        "Only those with a price of exactly 1000 or 2000",
                        "Those with a price less than 1000"
                    ),
                    correctIndex = 1,
                    explanation = "In SQL the BETWEEN operator includes both the lower and the upper boundary (fiyat >= 1000 AND fiyat <= 2000)."
                ),
                QuizQuestion(
                    id = "q_b5",
                    prompt = "What is the correct SQL syntax for checking for NULL (empty) values?",
                    options = listOf("WHERE telefon = NULL", "WHERE telefon == NULL", "WHERE telefon IS NULL", "WHERE telefon IN (NULL)"),
                    correctIndex = 2,
                    explanation = "In SQL, NULL represents an unknown value and cannot be compared with '='; you must use IS NULL or IS NOT NULL."
                )
            )
        ),
        TopicQuiz(
            id = "quiz_joins_groups",
            title = "JOINs, Grouping and Subqueries",
            subtitle = "INNER/LEFT JOIN, GROUP BY, HAVING and aggregate functions",
            category = LessonCategory.SORGULAMA,
            difficulty = DifficultyLevel.ORTA,
            questions = listOf(
                QuizQuestion(
                    id = "q_j1",
                    prompt = "Which clause is used to apply a condition such as COUNT(*) > 3 to groups created with GROUP BY?",
                    options = listOf("WHERE", "HAVING", "FILTER", "ORDER BY"),
                    correctIndex = 1,
                    explanation = "WHERE filters individual rows before grouping; groups produced by aggregate functions are filtered with HAVING."
                ),
                QuizQuestion(
                    id = "q_j2",
                    prompt = "Which join type keeps all records from the left table and returns NULL for those with no match in the right table?",
                    options = listOf("INNER JOIN", "CROSS JOIN", "LEFT JOIN", "SELF JOIN"),
                    correctIndex = 2,
                    explanation = "LEFT JOIN (LEFT OUTER JOIN) keeps every row of the left table in the result; if there is no match in the right table, the related fields are filled with NULL."
                ),
                QuizQuestion(
                    id = "q_j3",
                    prompt = "What is the logical execution order of an SQL query?",
                    options = listOf(
                        "SELECT -> FROM -> WHERE -> GROUP BY",
                        "FROM -> WHERE -> GROUP BY -> HAVING -> SELECT -> ORDER BY",
                        "FROM -> SELECT -> WHERE -> HAVING -> ORDER BY",
                        "WHERE -> FROM -> GROUP BY -> SELECT -> LIMIT"
                    ),
                    correctIndex = 1,
                    explanation = "The database engine first determines the tables with FROM, eliminates rows with WHERE, groups with GROUP BY, filters groups with HAVING, and then applies SELECT and ORDER BY."
                ),
                QuizQuestion(
                    id = "q_j4",
                    prompt = "What is the essential difference between COUNT(*) and COUNT(sutun_adi)?",
                    options = listOf(
                        "There is no difference",
                        "COUNT(*) also counts rows containing NULL, while COUNT(sutun_adi) skips NULL values",
                        "COUNT(sutun_adi) counts only unique values",
                        "COUNT(*) works only on numeric columns"
                    ),
                    correctIndex = 1,
                    explanation = "COUNT(*) returns the total number of rows in the table, while COUNT(sutun_adi) returns the number of records that are not NULL in that column."
                ),
                QuizQuestion(
                    id = "q_j5",
                    prompt = "What is the temporary named result set defined with the WITH keyword called?",
                    options = listOf("Trigger", "Stored Procedure", "CTE (Common Table Expression)", "Cursor"),
                    correctIndex = 2,
                    explanation = "Expressions defined with a WITH block are called CTEs (Common Table Expressions) and make complex queries modular."
                )
            )
        ),
        TopicQuiz(
            id = "quiz_ddl_normalization",
            title = "Database Design and Normalization",
            subtitle = "DDL commands, keys, 1NF / 2NF / 3NF principles",
            category = LessonCategory.TASARIM,
            difficulty = DifficultyLevel.ORTA,
            questions = listOf(
                QuizQuestion(
                    id = "q_n1",
                    prompt = "Which normal form requires every cell in a table to hold a single, indivisible (atomic) value?",
                    options = listOf("1NF", "2NF", "3NF", "BCNF"),
                    correctIndex = 0,
                    explanation = "First Normal Form (1NF) requires each cell to be atomic, with no multi-value lists or repeating column groups."
                ),
                QuizQuestion(
                    id = "q_n2",
                    prompt = "A non-key column depending on another non-key column (transitive dependency) violates which normal form?",
                    options = listOf("1NF", "2NF", "3NF", "None of them"),
                    correctIndex = 2,
                    explanation = "Third Normal Form (3NF) forbids transitive dependencies between non-key columns."
                ),
                QuizQuestion(
                    id = "q_n3",
                    prompt = "Which constraint enforces referential integrity between two tables?",
                    options = listOf("CHECK", "DEFAULT", "FOREIGN KEY", "INDEX"),
                    correctIndex = 2,
                    explanation = "FOREIGN KEY requires the value in the child table to correspond to a valid primary key in the parent table."
                ),
                QuizQuestion(
                    id = "q_n4",
                    prompt = "Which of the following is a DDL (Data Definition Language) command?",
                    options = listOf("UPDATE", "SELECT", "ALTER TABLE", "DELETE"),
                    correctIndex = 2,
                    explanation = "CREATE, ALTER and DROP are DDL commands that manage the schema structure; INSERT, UPDATE and DELETE belong to the DML group."
                ),
                QuizQuestion(
                    id = "q_n5",
                    prompt = "Which constraint is added to guarantee at the database level that an age value in a column is greater than 0?",
                    options = listOf("UNIQUE(yas > 0)", "CHECK(yas > 0)", "VERIFY(yas > 0)", "NOT NULL(yas > 0)"),
                    correctIndex = 1,
                    explanation = "The CHECK constraint requires every inserted or updated row to satisfy the specified logical rule."
                )
            )
        ),
        TopicQuiz(
            id = "quiz_acid_security",
            title = "ACID, Indexing and SQL Security",
            subtitle = "Transaction integrity, B-Tree indexes and SQL Injection protection",
            category = LessonCategory.ILERI,
            difficulty = DifficultyLevel.ZOR,
            questions = listOf(
                QuizQuestion(
                    id = "q_a1",
                    prompt = "What does the ACID principle 'Atomicity' mean?",
                    options = listOf(
                        "That data is stored encrypted",
                        "That all steps within a transaction either complete entirely or are all rolled back on failure",
                        "That tables comply with 1NF",
                        "That queries run in parallel"
                    ),
                    correctIndex = 1,
                    explanation = "Atomicity guarantees that the operations within a transaction succeed as a single whole or are fully rolled back (ROLLBACK) on failure."
                ),
                QuizQuestion(
                    id = "q_a2",
                    prompt = "What is the most reliable and standard way to prevent a SQL Injection attack?",
                    options = listOf(
                        "Limiting query length to 100 characters",
                        "Using parameterized queries (Prepared Statements / Bound Parameters)",
                        "Hiding table names",
                        "Using only lowercase letters"
                    ),
                    correctIndex = 1,
                    explanation = "Parameterized queries fully separate user input from the SQL command structure by binding it as data, preventing SQL injection at the root."
                ),
                QuizQuestion(
                    id = "q_a3",
                    prompt = "What is the main negative effect of adding too many indexes to a table?",
                    options = listOf(
                        "SELECT queries break",
                        "Index maintenance cost increases on INSERT, UPDATE and DELETE operations and disk usage grows",
                        "PRIMARY KEY is disabled",
                        "FOREIGN KEY stops working"
                    ),
                    correctIndex = 1,
                    explanation = "Indexes speed up reads (SELECT), but every write operation also has to update all the related index trees."
                ),
                QuizQuestion(
                    id = "q_a4",
                    prompt = "Which command is used in SQLite to inspect whether a query uses an index?",
                    options = listOf("DESCRIBE PLAN", "EXPLAIN QUERY PLAN", "SHOW INDEX USAGE", "ANALYZE TRACE"),
                    correctIndex = 1,
                    explanation = "EXPLAIN QUERY PLAN shows whether the SQLite query planner chose SCAN TABLE (full scan) or SEARCH USING INDEX."
                ),
                QuizQuestion(
                    id = "q_a5",
                    prompt = "Which ACID property guarantees that a COMMITted transaction is not lost even in a power outage?",
                    options = listOf("Atomicity", "Consistency", "Isolation", "Durability"),
                    correctIndex = 3,
                    explanation = "Durability means that confirmed (COMMIT) changes are safely written to persistent storage (via WAL / log files)."
                )
            )
        )
    )

    val challenges: List<SqlChallenge> = listOf(
        SqlChallenge(
            id = "ch_01",
            orderNumber = 1,
            title = "Software Engineering Students",
            difficulty = DifficultyLevel.KOLAY,
            description = "From the ogrenciler table, list the ad_soyad and not_ortalamasi columns of students whose bolum is 'Yazılım Mühendisliği'.",
            targetTables = listOf("ogrenciler"),
            hint = "Use the structure SELECT ad_soyad, not_ortalamasi FROM ogrenciler WHERE bolum = '...'.",
            starterSql = "SELECT ad_soyad, not_ortalamasi\nFROM ogrenciler\nWHERE ",
            referenceSql = "SELECT ad_soyad, not_ortalamasi FROM ogrenciler WHERE bolum = 'Yazılım Mühendisliği'",
            orderSensitive = false
        ),
        SqlChallenge(
            id = "ch_02",
            orderNumber = 2,
            title = "Top 3 Students by Highest Average",
            difficulty = DifficultyLevel.KOLAY,
            description = "From the ogrenciler table, retrieve the ad_soyad and not_ortalamasi of the top 3 students with the highest grade average, sorted from highest to lowest.",
            targetTables = listOf("ogrenciler"),
            hint = "Combine ORDER BY not_ortalamasi DESC and LIMIT 3.",
            starterSql = "SELECT ad_soyad, not_ortalamasi\nFROM ogrenciler\n",
            referenceSql = "SELECT ad_soyad, not_ortalamasi FROM ogrenciler ORDER BY not_ortalamasi DESC LIMIT 3",
            orderSensitive = true
        ),
        SqlChallenge(
            id = "ch_03",
            orderNumber = 3,
            title = "Hardware Category Stock Analysis",
            difficulty = DifficultyLevel.KOLAY,
            description = "In the urunler table, retrieve the urun_adi and fiyat columns of products whose kategori is 'Donanım' and whose price is above 2000 TL, sorted by price in ascending order.",
            targetTables = listOf("urunler"),
            hint = "Use WHERE kategori = 'Donanım' AND fiyat > 2000 ORDER BY fiyat ASC.",
            starterSql = "SELECT urun_adi, fiyat\nFROM urunler\nWHERE ",
            referenceSql = "SELECT urun_adi, fiyat FROM urunler WHERE kategori = 'Donanım' AND fiyat > 2000 ORDER BY fiyat ASC",
            orderSensitive = true
        ),
        SqlChallenge(
            id = "ch_04",
            orderNumber = 4,
            title = "Student Distribution by City",
            difficulty = DifficultyLevel.ORTA,
            description = "In the ogrenciler table, calculate the number of students in each city (sehir, ogrenci_sayisi) and sort by student count descending, then by city ascending on ties.",
            targetTables = listOf("ogrenciler"),
            hint = "Group with GROUP BY sehir and use COUNT(*); add ORDER BY COUNT(*) DESC, sehir ASC.",
            starterSql = "SELECT sehir, COUNT(*) AS ogrenci_sayisi\nFROM ogrenciler\n",
            referenceSql = "SELECT sehir, COUNT(*) AS ogrenci_sayisi FROM ogrenciler GROUP BY sehir ORDER BY ogrenci_sayisi DESC, sehir ASC",
            orderSensitive = true
        ),
        SqlChallenge(
            id = "ch_05",
            orderNumber = 5,
            title = "Students with an AA Letter Grade and Their Courses",
            difficulty = DifficultyLevel.ORTA,
            description = "Joining the kayitlar, ogrenciler and dersler tables, list the ad_soyad, ders_kodu and final_notu of records with harf_notu = 'AA', sorted by final_notu in descending order.",
            targetTables = listOf("kayitlar", "ogrenciler", "dersler"),
            hint = "INNER JOIN the kayitlar table with ogrenciler (ogrenci_id = o.id) and dersler (ders_id = d.id).",
            starterSql = "SELECT o.ad_soyad, d.ders_kodu, k.final_notu\nFROM kayitlar k\nINNER JOIN ogrenciler o ON ",
            referenceSql = "SELECT o.ad_soyad, d.ders_kodu, k.final_notu FROM kayitlar k INNER JOIN ogrenciler o ON k.ogrenci_id = o.id INNER JOIN dersler d ON k.ders_id = d.id WHERE k.harf_notu = 'AA' ORDER BY k.final_notu DESC",
            orderSensitive = true
        ),
        SqlChallenge(
            id = "ch_06",
            orderNumber = 6,
            title = "Categories with 2 or More Products",
            difficulty = DifficultyLevel.ORTA,
            description = "In the urunler table, list the category name and total stock quantity (SUM(stok_adedi)) of categories that have at least 2 products.",
            targetTables = listOf("urunler"),
            hint = "After GROUP BY kategori, add the condition HAVING COUNT(*) >= 2.",
            starterSql = "SELECT kategori, SUM(stok_adedi) AS toplam_stok\nFROM urunler\n",
            referenceSql = "SELECT kategori, SUM(stok_adedi) AS toplam_stok FROM urunler GROUP BY kategori HAVING COUNT(*) >= 2",
            orderSensitive = false
        ),
        SqlChallenge(
            id = "ch_07",
            orderNumber = 7,
            title = "Identifying Products That Never Received an Order",
            difficulty = DifficultyLevel.ZOR,
            description = "Joining the urunler and siparisler tables with a LEFT JOIN, retrieve the urun_adi and kategori columns of products that have no order records yet.",
            targetTables = listOf("urunler", "siparisler"),
            hint = "Use FROM urunler u LEFT JOIN siparisler s ON u.id = s.urun_id WHERE s.id IS NULL.",
            starterSql = "SELECT u.urun_adi, u.kategori\nFROM urunler u\nLEFT JOIN siparisler s ON ",
            referenceSql = "SELECT u.urun_adi, u.kategori FROM urunler u LEFT JOIN siparisler s ON u.id = s.urun_id WHERE s.id IS NULL",
            orderSensitive = false
        ),
        SqlChallenge(
            id = "ch_08",
            orderNumber = 8,
            title = "Students Above the Overall Average (Subquery)",
            difficulty = DifficultyLevel.ZOR,
            description = "Using a subquery, retrieve the ad_soyad and not_ortalamasi of students whose not_ortalamasi is greater than the overall grade average of all students, sorted in descending order.",
            targetTables = listOf("ogrenciler"),
            hint = "WHERE not_ortalamasi > (SELECT AVG(not_ortalamasi) FROM ogrenciler) ORDER BY not_ortalamasi DESC.",
            starterSql = "SELECT ad_soyad, not_ortalamasi\nFROM ogrenciler\nWHERE not_ortalamasi > (\n    \n)",
            referenceSql = "SELECT ad_soyad, not_ortalamasi FROM ogrenciler WHERE not_ortalamasi > (SELECT AVG(not_ortalamasi) FROM ogrenciler) ORDER BY not_ortalamasi DESC",
            orderSensitive = true
        )
    )
}
