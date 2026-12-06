package com.aegissoft.sqlforeveryone

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aegissoft.sqlforeveryone.data.local.ThemeMode
import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.LocalStrings
import com.aegissoft.sqlforeveryone.i18n.stringsFor
import com.aegissoft.sqlforeveryone.ui.components.AppMotion
import com.aegissoft.sqlforeveryone.ui.components.CustomBrandIcons
import com.aegissoft.sqlforeveryone.ui.components.FloatingBottomDock
import com.aegissoft.sqlforeveryone.ui.components.FloatingDockItem
import com.aegissoft.sqlforeveryone.ui.screens.AcademyScreen
import com.aegissoft.sqlforeveryone.ui.screens.AutoDbGeneratorScreen
import com.aegissoft.sqlforeveryone.ui.screens.PracticeScreen
import com.aegissoft.sqlforeveryone.ui.screens.SettingsScreen
import com.aegissoft.sqlforeveryone.ui.screens.SqlStudioScreen
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors
import com.aegissoft.sqlforeveryone.ui.theme.SQLforEveryoneTheme
import com.aegissoft.sqlforeveryone.i18n.label
import com.aegissoft.sqlforeveryone.viewmodel.AppTab
import com.aegissoft.sqlforeveryone.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                ThemeMode.DARK_IDE -> true
                ThemeMode.LIGHT_STUDIO -> false
                ThemeMode.SYSTEM -> systemDark
            }

            SideEffect {
                val style = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            val strings = stringsFor(settings.language)
            CompositionLocalProvider(LocalStrings provides strings) {
                SQLforEveryoneTheme(
                    themeMode = settings.themeMode,
                    reducedMotion = settings.reducedMotion
                ) {
                    SQLforEveryoneApp(viewModel = viewModel, strings = strings)
                }
            }
        }
    }
}

private fun dockItems(): List<FloatingDockItem> = listOf(
    FloatingDockItem(AppTab.ACADEMY, CustomBrandIcons.DockAcademy, "nav_tab_academy"),
    FloatingDockItem(AppTab.GENERATOR, CustomBrandIcons.DockGenerator, "nav_tab_generator"),
    FloatingDockItem(AppTab.STUDIO, CustomBrandIcons.DockTerminal, "nav_tab_studio"),
    FloatingDockItem(AppTab.PRACTICE, CustomBrandIcons.DockPractice, "nav_tab_practice"),
    FloatingDockItem(AppTab.SETTINGS, CustomBrandIcons.DockSettings, "nav_tab_settings")
)

@Composable
private fun SQLforEveryoneApp(viewModel: MainViewModel, strings: AppStrings) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val completedLessonIds by viewModel.completedLessonIds.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val solvedChallengeIds by viewModel.solvedChallengeIds.collectAsStateWithLifecycle()
    val generatedDatabases by viewModel.generatedDatabases.collectAsStateWithLifecycle()
    val queryHistory by viewModel.queryHistory.collectAsStateWithLifecycle()
    val selectedLessonCategory by viewModel.selectedLessonCategory.collectAsStateWithLifecycle()
    val lessonSearchQuery by viewModel.lessonSearchQuery.collectAsStateWithLifecycle()
    val activeLessonId by viewModel.activeLessonId.collectAsStateWithLifecycle()
    val activeQuizId by viewModel.activeQuizId.collectAsStateWithLifecycle()
    val challengeState by viewModel.challengeState.collectAsStateWithLifecycle()
    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val generatorState by viewModel.generatorState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val sqlColors = LocalSqlColors.current

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbarMessage()
        }
    }

    val hasActiveSubscreen = activeLessonId != null || activeQuizId != null || challengeState.challengeId != null
    BackHandler(enabled = currentTab != AppTab.ACADEMY && !hasActiveSubscreen) {
        viewModel.selectTab(AppTab.ACADEMY)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavigationRail = maxWidth >= 700.dp
        val showFloatingDock = !useNavigationRail && !hasActiveSubscreen

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
        ) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .navigationBarsPadding()
                ) {
                    dockItems().forEach { dest ->
                        val selected = currentTab == dest.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (settings.hapticFeedback) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                viewModel.selectTab(dest.tab)
                            },
                            icon = {
                                Icon(
                                    imageVector = dest.icon,
                                    contentDescription = dest.tab.label(strings)
                                )
                            },
                            label = { Text(dest.tab.label(strings), maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = sqlColors.floatingDockPill,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(sqlColors.hairlineBorder)
                )
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        if (settings.reducedMotion) {
                            fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                        } else {
                            val movingForward = targetState.ordinal >= initialState.ordinal
                            val enterOffset = if (movingForward) 32 else -32
                            val exitOffset = if (movingForward) -24 else 24
                            (slideInHorizontally(
                                animationSpec = tween(280, easing = AppMotion.SmoothEaseOut),
                                initialOffsetX = { enterOffset }
                            ) + fadeIn(tween(260, easing = AppMotion.SmoothEaseOut))) togetherWith
                                (slideOutHorizontally(
                                    animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                                    targetOffsetX = { exitOffset }
                                ) + fadeOut(tween(160)))
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 860.dp),
                    label = "root_tab_transition"
                ) { tab ->
                    when (tab) {
                        AppTab.ACADEMY -> AcademyScreen(
                            lessons = viewModel.lessons,
                            completedLessonIds = completedLessonIds,
                            solvedChallengeCount = solvedChallengeIds.size,
                            totalChallengeCount = viewModel.challenges.size,
                            activeTableCount = studioState.tables.size,
                            selectedCategory = selectedLessonCategory,
                            searchQuery = lessonSearchQuery,
                            activeLessonId = activeLessonId,
                            settings = settings,
                            onSelectCategory = viewModel::setLessonCategory,
                            onSearchChange = viewModel::setLessonSearchQuery,
                            onOpenLesson = viewModel::openLesson,
                            onCloseLesson = viewModel::closeLesson,
                            onToggleLessonCompleted = viewModel::toggleLessonCompleted,
                            onTrySqlInStudio = { sql -> viewModel.openSqlInStudio(sql, autoExecute = true) },
                            onOpenGeneratorTab = { viewModel.selectTab(AppTab.GENERATOR) },
                            onOpenStudioTab = { viewModel.selectTab(AppTab.STUDIO) }
                        )

                        AppTab.GENERATOR -> AutoDbGeneratorScreen(
                            state = generatorState,
                            savedDatabases = generatedDatabases,
                            settings = settings,
                            onSelectDomain = viewModel::selectGeneratorDomain,
                            onTableNameChange = viewModel::updateGeneratorTableName,
                            onNumericCountChange = viewModel::updateGeneratorNumericCount,
                            onTextCountChange = viewModel::updateGeneratorTextCount,
                            onRowCountChange = viewModel::updateGeneratorRowCount,
                            onColumnNameChange = viewModel::updateGeneratorColumnName,
                            onToggleNumericType = viewModel::toggleGeneratorNumericType,
                            onGenerateClick = viewModel::generateDatabaseNow,
                            onQueryInStudio = { sql -> viewModel.openSqlInStudio(sql, autoExecute = true) },
                            onDeleteDatabase = viewModel::deleteGeneratedDatabase
                        )

                        AppTab.STUDIO -> SqlStudioScreen(
                            state = studioState,
                            queryHistory = queryHistory,
                            settings = settings,
                            onSqlChange = viewModel::updateStudioSql,
                            onAppendToken = viewModel::appendStudioToken,
                            onExecute = { viewModel.executeStudioQuery(bypassConfirmation = false) },
                            onConfirmDangerousQuery = { viewModel.executeStudioQuery(bypassConfirmation = true) },
                            onDismissConfirmation = viewModel::dismissStudioConfirmation,
                            onClearHistory = viewModel::clearQueryHistory
                        )

                        AppTab.PRACTICE -> PracticeScreen(
                            quizzes = viewModel.quizzes,
                            challenges = viewModel.challenges,
                            quizAttempts = quizAttempts,
                            solvedChallengeIds = solvedChallengeIds,
                            activeQuizId = activeQuizId,
                            challengeState = challengeState,
                            settings = settings,
                            onOpenQuiz = viewModel::openQuiz,
                            onCloseQuiz = viewModel::closeQuiz,
                            onQuizFinished = viewModel::recordQuizCompletion,
                            onOpenChallenge = viewModel::openChallenge,
                            onCloseChallenge = viewModel::closeChallenge,
                            onChallengeSqlChange = viewModel::updateChallengeSql,
                            onVerifyChallenge = viewModel::verifyActiveChallenge,
                            onToggleChallengeHint = viewModel::toggleChallengeHint,
                            onRevealChallengeSolution = viewModel::revealChallengeSolution,
                            onApplyChallengeReference = viewModel::applyChallengeReferenceSql
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            settings = settings,
                            completedLessonsCount = completedLessonIds.size,
                            totalLessonsCount = viewModel.lessons.size,
                            solvedChallengesCount = solvedChallengeIds.size,
                            totalChallengesCount = viewModel.challenges.size,
                            generatedTablesCount = generatedDatabases.size,
                            onThemeModeChange = viewModel::setThemeMode,
                            onLanguageChange = viewModel::setLanguage,
                            onEditorFontSizeChange = viewModel::setEditorFontSize,
                            onSyntaxHighlightChange = viewModel::setSyntaxHighlighting,
                            onLineNumbersChange = viewModel::setShowLineNumbers,
                            onReducedMotionChange = viewModel::setReducedMotion,
                            onHapticFeedbackChange = viewModel::setHapticFeedback,
                            onMaxResultRowsChange = viewModel::setMaxResultRows,
                            onSafeQueryGuardChange = viewModel::setSafeQueryGuard,
                            onResetSandbox = viewModel::resetSandboxDatabase,
                            onResetProgress = viewModel::resetAllProgress,
                            onShowMessage = viewModel::emitMessage
                        )
                    }
                }

                // Snackbar positioned cleanly above the floating dock
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = if (showFloatingDock) 92.dp else 16.dp
                        )
                )

                // Floating Pill Bottom Dock with smooth vertical slide/fade visibility
                androidx.compose.animation.AnimatedVisibility(
                    visible = showFloatingDock,
                    enter = slideInVertically(
                        animationSpec = tween(280, easing = AppMotion.SmoothEaseOut),
                        initialOffsetY = { it }
                    ) + fadeIn(tween(220)),
                    exit = slideOutVertically(
                        animationSpec = tween(220, easing = AppMotion.SmoothEaseOut),
                        targetOffsetY = { it }
                    ) + fadeOut(tween(180)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    FloatingBottomDock(
                        items = dockItems(),
                        selectedTab = currentTab,
                        hapticEnabled = settings.hapticFeedback,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        }
    }
}
