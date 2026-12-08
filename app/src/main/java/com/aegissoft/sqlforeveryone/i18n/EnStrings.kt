package com.aegissoft.sqlforeveryone.i18n

/** English strings. */
object EnStrings : AppStrings {
    override val language = Language.ENGLISH

    // Navigation
    override val tabAcademy = "Academy"
    override val tabGenerator = "Builder"
    override val tabStudio = "SQL"
    override val tabPractice = "Practice"
    override val tabSettings = "Settings"

    // Academy
    override val academyEyebrow = "DBMS Learning Studio"

    override val academySubtitle =
        "Structured SQL lessons, a live SQLite editor, and an automatic schema generator."
    override val academyActiveTables = "Active Tables"
    override val academyChallenges = "Challenges"
    override val academyEngine = "Engine"
    override val academyQuickGenerator = "Auto DB"
    override val academyQuickEditor = "SQL Editor"
    override val academySearchPlaceholder = "Search a topic or SQL command..."
    override val academyClearSearch = "Clear search"
    override val academyCurriculumModules = "Curriculum Modules"
    override val academyNoMatch = "No matching lessons"
    override val academyNoMatchHint = "Try a different keyword or select all categories."
    override val academyCompleted = "Completed"
    override val academyMarkCompleted = "Mark as completed"
    override val academyOpenLesson = "Open lesson"
    override val academyBackToCurriculum = "Back to curriculum"
    override val academySyntaxPattern = "Syntax Pattern"
    override val academyWorkedExamples = "Worked Examples"
    override val academyEngineeringTip = "Engineering Tip"
    override val academyNextLesson = "Next Lesson"
    override val academyExpectedOutput = "Expected Output"
    override fun academyLessonCounter(number: String, category: String) = "Lesson $number • $category"
    override fun academyLessonCount(count: Int) = "$count lessons"
    override fun academyReadMinutes(minutes: Int) = "$minutes min"
    override fun academyLiveExamples(count: Int) = "$count live examples"
    override fun academyReadingTime(minutes: Int) = "$minutes min read"

    // Generator
    override val generatorEyebrow = "Automatic Schema and Data Engine"
    override val generatorTitle = "Database Builder"
    override val generatorSubtitle =
        "Choose how many numeric and text fields you need; a real SQLite table with sample rows is generated in one tap."
    override val generatorDomainTemplate = "Data Domain Template"
    override val generatorTableNameLabel = "Table Name (SQL identifier)"
    override val generatorTablePlaceholder = "sample_table"
    override val generatorNumericField = "Numeric Field"
    override val generatorTextField = "Text Field"
    override val generatorSampleRows = "Sample Rows"
    override val generatorSchemaPreview = "Live Schema Preview"
    override val generatorCustomize = "Customize"
    override val generatorHide = "Hide"
    override val generatorTypeHint =
        "Tip: tap a numeric field label to switch its type between INT and REAL."
    override val generatorCreating = "Creating..."
    override val generatorPreviewData = "Data Preview"
    override val generatorSqlCode = "SQL Code"
    override val generatorCreateTableSchema = "CREATE TABLE Schema"
    override val generatorSampleInserts = "Sample INSERT Rows"
    override val generatorQueryInStudio = "Query in SQL Studio"
    override val generatedTables = "Generated Tables"
    override val generatorDeleteTable = "Delete table"
    override fun generatorRowCountLabel(rows: Int) = "$rows rows"
    override fun generatorSchemaSummary(numeric: Int, text: Int) =
        "1 PK + $numeric numeric + $text text"
    override fun generatorFieldLabel(index: Int, type: String) = "Field $index ($type)"
    override fun generatorCreateButton(rows: Int) = "Create Database ($rows rows)"
    override fun generatorResultSummary(numeric: Int, text: Int, rows: Int) =
        "$numeric numeric • $text text • $rows rows"
    override fun generatorTableCount(count: Int) = "$count tables"
    override fun generatorTableSummary(numeric: Int, text: Int, rows: Int) =
        "$numeric numeric • $text text • $rows rows"
    override fun generatorDecrease(title: String) = "Decrease $title"
    override fun generatorIncrease(title: String) = "Increase $title"

    // Practice
    override val practiceEyebrow = "Assessment and Evaluation"
    override val practiceTitle = "Quizzes and SQL Challenges"
    override val practiceSubtitle =
        "Test the theory with topic quizzes, or solve challenges whose output is verified on a real SQLite engine."

    override val practiceStartQuiz = "Start quiz"
    override val practiceSolved = "Solved"
    override val practiceOpenChallenge = "Open challenge"
    override val practiceBackToQuizList = "Back to quiz list"
    override val practiceQuizCompleted = "Quiz Completed"
    override val practiceExcellent = "Excellent"
    override val practiceGoodProgress = "Good Progress"
    override val practiceNeedsReview = "Review Recommended"
    override val practiceRetake = "Retake"
    override val practiceBackToTests = "Back to Tests"
    override val practiceCorrect = "Correct"
    override val practiceIncorrect = "Incorrect"
    override val practiceExplanation = "Explanation"
    override val practiceNextQuestion = "Next Question"
    override val practiceSeeResults = "See Results"
    override val practiceBackToChallenges = "Back to challenge list"
    override val practiceVerifying = "Verifying..."
    override val practiceRunAndVerify = "Run and Verify"
    override val practiceHideHint = "Hide Hint"
    override val practiceHint = "Hint"
    override val practiceReferenceSolution = "Reference Solution"
    override val practiceSendToEditor = "Send to Editor"
    override val practiceVerificationPassed = "Verification Passed"
    override val practiceNotMatchedYet = "Not Matching Yet"
    override fun practiceChallengeCount(solved: Int, total: Int) = "Challenges ($solved/$total)"
    override fun practiceQuizCount(count: Int) = "Quizzes ($count)"
    override fun practiceQuestionCount(count: Int) = "$count questions"
    override fun practiceBestScore(score: Int, total: Int) = "Best $score/$total"
    override fun practiceQuestionProgress(current: Int, total: Int) = "Question $current / $total"
    override fun practiceScoreSummary(score: Int, total: Int) =
        "You answered $score of $total questions correctly. Your result was saved to local progress."
    override fun practiceReflectBadge(score: Int, total: Int) = "$score/$total"
    override fun practiceChallengeTitle(number: Int) = "SQL Challenge #$number"
    override fun practiceTableTag(table: String) = "Table: $table"
    override fun practiceSolutionFile(number: Int) = "solution_$number.sql"
    override fun practiceHintLine(hint: String) = "Hint: $hint"
    override fun practiceYourOutput(rows: Int) = "Your Query Output ($rows rows)"

    // Studio
    override val studioSecurityTitle = "Safe Query Guard"
    override val studioRunAnyway = "Run Anyway"
    override val studioCancel = "Cancel"
    override val studioSchemaExplorer = "Schema explorer"
    override val studioQueryHistory = "Query history"
    override val studioRecentQueries = "Recently Run Queries"
    override val studioClear = "Clear"
    override val studioNoHistory = "No queries have been run yet."
    override val studioSafe = "Safe"
    override val studioClearEditor = "Clear editor"
    override val studioPlaceholder =
        "Type your SQL query here (e.g. SELECT * FROM ogrenciler;)"
    override val studioRunning = "Running..."
    override val studioRunQuery = "Run Query"
    override val studioTablesButton = "Tables"
    override val studioResultReady = "Result Console Ready"
    override val studioResultReadyBody =
        "Run a real SQLite query from the editor above. Built-in training tables and every table you create with the Builder are ready to use."
    override val studioActiveSchemas = "Active SQLite Table Schemas"
    override val studioActiveSchemasHint =
        "Tap a table name to query its data; tap a column label to insert it into the editor."
    override val studioBuiltin = "Built-in"
    override val studioGenerated = "Generated"
    override val studioNoColumns = "No columns to display."
    override val studioZeroRows = "The query returned 0 rows."

    override val studioHeadline = "Live SQL Studio"
    override val studioSampleStudents = "Students"
    override val studioSampleJoinReport = "JOIN Report"
    override val studioSampleDepartment = "Department Analysis"
    override val studioSampleProducts = "Products"
    override fun studioTableCount(count: Int) = "SQLite Sandbox • $count tables"
    override fun studioRowsColumns(rows: Int, columns: Int) = "$rows rows • $columns columns"
    override fun studioRowLimitTruncated(shown: Int) =
        "Showing the first $shown rows for performance protection."
    override fun studioSuggestion(hint: String) = "Suggestion: $hint"
    override fun studioTableRowCount(rows: Int) = "$rows rows"
    override fun studioTableNames(tables: String) = "Tables: $tables"

    // Settings
    override val settingsEyebrow = "Studio Configuration"
    override val settingsTitle = "Settings and About"
    override val settingsAppearance = "Appearance and Theme"
    override val settingsEditorSection = "SQL Editor and Console"
    override val settingsEditorFontSize = "Editor Font Size"
    override val settingsSyntaxHighlight = "Syntax Highlighting"
    override val settingsSyntaxHighlightDesc = "Color SQL keywords, functions, and string literals"
    override val settingsLineNumbers = "Line Numbers"
    override val settingsLineNumbersDesc = "Show a line counter in the SQL editor and example code blocks"
    override val settingsMaxRows = "Maximum Result Rows"
    override val settingsMaxRowsDesc = "Upper limit that keeps memory and UI smooth on large queries"
    override val settingsMotion = "Motion and Interaction"
    override val settingsReducedMotion = "Reduced Motion Mode"
    override val settingsReducedMotionDesc = "Switches transitions and spring animations to a light fade"
    override val settingsHaptics = "Haptic Feedback"
    override val settingsHapticsDesc = "Give a light vibration response on card and tab interactions"
    override val settingsSecurity = "Security and Workspace"
    override val settingsSafeGuard = "Safe Query Guard"
    override val settingsSafeGuardDesc =
        "Asks for extra confirmation before DROP or UPDATE/DELETE without WHERE; ATTACH/PRAGMA escapes are always blocked"
    override val settingsResetSandbox = "Reset Sandbox"
    override val settingsResetProgress = "Delete Progress"
    override val settingsReset = "Reset"
    override val settingsDeleteProgress = "Delete Progress"
    override val settingsActive = "Active"
    override val settingsLanguage = "App Language"
    override val settingsLanguageDesc = "Choose the language for the interface and curriculum"
    override val settingsTurkish = "Türkçe"
    override val settingsEnglish = "English"
    override val settingsSandboxResetTitle = "Reset SQLite Workspace"
    override val settingsSandboxResetBody =
        "Every custom table you generated and the query history will be deleted; built-in training tables return to their initial state."
    override val settingsProgressResetTitle = "Reset Learning Progress"
    override val settingsProgressResetBody =
        "All completed lesson marks, quiz scores, and solved SQL challenge records will be permanently cleared."

    override val settingsProjectInfo = "Project Info"
    override val settingsProjectName = "Project"
    override val settingsVersion = "Version"
    override val settingsDatabase = "Database"
    override val settingsDatabaseValue = "SQLite (offline)"
    override val settingsDeveloper = "Developer"
    override val settingsDeveloperLinks = "Developer Links"
    override val settingsWebsiteSubtitle = "Official website and software projects"
    override val settingsGithubSubtitle = "Open source repositories and developer profile"
    override val settingsNoBrowser = "No compatible web browser was found on this device."
    override val settingsAppIconDescription = "SQLforEveryone icon"
    override val settingsTagline = "Database Management Systems"
    override val settingsStatLessons = "Lessons"
    override val settingsStatChallenges = "Challenges"
    override val settingsStatGenerated = "Generated DBs"
    override fun settingsOpenLink(title: String) = "Open the $title link"

    // Theme
    override val themeDarkLabel = "Modern IDE (Dark)"
    override val themeDarkDesc = "Deep carbon surfaces with a warm amber accent"
    override val themeLightLabel = "Light Studio"
    override val themeLightDesc = "High-contrast warm stone surfaces with deep amber"
    override val themeSystemLabel = "System Theme"
    override val themeSystemDesc = "Automatically follow the Android device theme"

    // Categories + difficulty
    override val categoryAll = "All"
    override val categoryBasics = "SQL Basics"
    override val categoryQuerying = "Querying"
    override val categoryDesign = "Schema & DDL"
    override val categoryAdvanced = "Advanced DBMS"
    override val difficultyEasy = "Basics"
    override val difficultyMedium = "Medium"
    override val difficultyHard = "Advanced"

    // Domains
    override val domainUniversity = "University"
    override val domainUniversityDesc = "Student, grade, credit, and department records"
    override val domainEcommerce = "E-Commerce"
    override val domainEcommerceDesc = "Price, stock, rating, product, and category data"
    override val domainLibrary = "Library"
    override val domainLibraryDesc = "Page, print year, book, author, and shelf records"
    override val domainHealth = "Healthcare"
    override val domainHealthDesc = "Age, pulse, blood pressure, patient, and clinic data"
    override val domainCorporate = "Corporate HR"
    override val domainCorporateDesc = "Salary, seniority, performance, employee, and department data"
    override val domainCustom = "Custom Schema"
    override val domainCustomDesc = "General-purpose numeric and text column schema"

    // Messages
    override val msgLessonUnmarked = "Lesson completion mark removed."
    override val msgLessonMarked = "Lesson saved as completed."
    override val msgChallengeVerified = "Challenge verified and completed."
    override val msgHistoryCleared = "Query history cleared."
    override val msgSandboxReset = "SQLite workspace reset to the factory sample tables."
    override val msgProgressReset = "Lesson, quiz, and challenge progress reset."
    override val msgDatabaseCreateFailed = "The database could not be created."
    override fun msgTableCreated(table: String, rows: Int) =
        "'$table' was created with $rows sample rows."
    override fun msgTableDeleted(table: String) = "'$table' was removed from the sandbox."

    // Validation
    override fun errInvalidTableName(reason: String) = "Invalid table name: $reason"
    override fun errBuiltinTable(table: String) =
        "'$table' is a built-in training table. Choose a different table name."
    override val errNeedOneField = "Select at least 1 numeric or text field."
    override val errEmptyColumns = "Column definitions cannot be empty."
    override val errRowRange = "Sample row count must be between 1 and 200."
    override fun errInvalidColumn(column: String, reason: String) = "Column '$column' is invalid: $reason"
    override fun errDuplicateColumn(column: String) =
        "Duplicate column name detected: '$column' (the id column is added automatically)."

    // Common
    override val commonTryInEditor = "Try in Editor"
    override val commonSqlExample = "SQL Example"
    override val commonCopied = "Copied"
    override val commonCopy = "Copy"

    override val commonCancel = "Cancel"
    override val generatorQueryTable = "Query table"
    override val practiceQuestionCode = "Question Code"

    // Security guard
    override val guardEmptyQuery = "Enter a valid SQL query to run."
    override val guardTooLong = "The query exceeds the 8,000 character security limit."
    override val guardAttach = "ATTACH DATABASE is blocked in the protected sandbox by security policy."
    override val guardDetach = "DETACH is blocked in the protected sandbox by security policy."
    override val guardLoadExtension = "Loading external extensions (load_extension) is blocked by security policy."
    override val guardPragma = "Only read-only schema inspection PRAGMAs (table_info, table_list, index_list) are allowed."
    override val guardVacuumInto = "VACUUM INTO, which writes to the file system, is blocked."
    override val guardConfirmDrop =
        "Safe Query Guard is on: this query permanently deletes a database object (DROP). Do you want to continue?"
    override val guardConfirmDeleteAll =
        "Safe Query Guard warning: running DELETE without a WHERE clause deletes every row in the table. Do you want to continue?"
    override val guardConfirmUpdateAll =
        "Safe Query Guard warning: running UPDATE without a WHERE clause updates every row in the table. Do you want to continue?"
    override val guardIdentifierEmpty = "A field or table name cannot be empty."
    override val guardIdentifierCharset =
        "Only letters, digits, and underscores (_) are allowed; the name must start with a letter or _ (max 32 characters)."
    override val guardIdentifierSqlitePrefix = "The 'sqlite_' prefix is reserved for system tables."
    override fun guardIdentifierReserved(name: String) =
        "'$name' is a reserved SQL keyword; choose a different name."
    override val guardInvalidTableTitle = "Invalid Table Name"
    override val guardInvalidTableDetail = "The table name failed security validation."

    // Sandbox engine
    override val studioSecurityHint =
        "Only safe queries and schema operations can run inside the protected SQLite sandbox."
    override val studioEmptyQueryTitle = "Empty Query"
    override val studioEmptyQueryDetail = "No valid SQL statement was found to run."
    override val sandboxSuccess = "Query completed successfully."
    override val sandboxUnknownError = "Unknown SQLite error."
    override val sandboxErrorPrefix = "SQLite execution error"
    override fun sandboxUpdated(changes: Int) = "UPDATE completed. $changes rows updated."
    override fun sandboxDeleted(changes: Int) = "DELETE completed. $changes rows deleted."
    override val sandboxIndexCreated = "Index created successfully."
    override val sandboxViewCreated = "View created successfully."
    override val sandboxDropped = "Database object dropped successfully."
    override val sandboxCommandOk = "SQL command executed successfully."
    override val sandboxTableCreated = "New table schema created successfully."
    override val sandboxTableAltered = "Table structure updated successfully."
    override val errNoSuchTableTitle = "Table Not Found"
    override fun sandboxInsertSummary(changes: Int) =
        "INSERT completed. $changes new rows added."
    override val challengeSelectOnlyTitle = "SELECT Queries Only"
    override val challengeSelectOnlyDetail = "Write a SELECT query for challenge verification."
    override val challengeSelectOnlyFeedback =
        "Challenges focus on data querying; your statement must start with SELECT or WITH."
    override val hintCheckSchemaExplorer =
        "Check the available table names in the Schema Explorer (e.g. ogrenciler, dersler, urunler)."
    override val errNoSuchColumnTitle = "Column Not Found"
    override val errNoSuchColumnHint =
        "Compare the column name you typed with the column list of the table you queried."
    override val errSyntaxTitle = "Syntax Error"
    override val errSyntaxHint =
        "A missing comma, parenthesis, or quote, or a wrong SQL keyword order may be the cause."
    override val errUniqueTitle = "Unique Constraint (UNIQUE)"
    override val errUniqueHint =
        "You tried to insert a duplicate primary key or unique field value."
    override val errForeignKeyTitle = "Foreign Key Error (FOREIGN KEY)"
    override val errForeignKeyHint =
        "The referenced parent table has no matching record."
    override val errNotNullTitle = "NOT NULL Constraint"
    override val errNotNullHint = "A NULL value was assigned to a required column."
    override val errGenericTitle = "SQLite Execution Error"
    override val errGenericHint =
        "Review your query's table names, data types, and SQL syntax."

    // Verification feedback
    override fun verifyMatched(rows: Int) =
        "Well done! Your query matched the expected $rows-row result set exactly."
    override fun verifyColumnMismatch(expected: Int, expectedCols: String, actual: Int) =
        "Returned column count does not match. Expected: $expected columns ($expectedCols), yours: $actual columns."
    override fun verifyRowMismatch(expected: Int, actual: Int) =
        "Row count does not match. Expected: $expected rows, returned: $actual rows. Check your WHERE or GROUP BY conditions."
    override val verifyOrderMismatch =
        "Row values are close, but the ordering (ORDER BY) or column order does not match the expected output."
    override val verifyValueMismatch =
        "Row values do not match the expected result. Review your filtering or calculation expressions."
}
