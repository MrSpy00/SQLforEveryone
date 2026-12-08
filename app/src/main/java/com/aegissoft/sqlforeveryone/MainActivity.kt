package com.aegissoft.sqlforeveryone

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aegissoft.sqlforeveryone.data.local.ThemeMode
import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.LocalStrings
import com.aegissoft.sqlforeveryone.i18n.label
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
    val lessons by viewModel.lessons.collectAsStateWithLifecycle()
    val quizzes by viewModel.quizzes.collectAsStateWithLifecycle()
    val challenges by viewModel.challenges.collectAsStateWithLifecycle()
    val completedLessonIds by viewModel.completedLessonIds.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val solvedChallengeIds by viewModel.solvedChallengeIds.collectAsStateWithLifecycle()
    val generatedDatabases by viewModel.generatedDatabases.collectAsStateWithLifecycle()
    val queryHistory by viewModel.queryHistory.collectAsStateWithLifecycle()
    val selectedLessonCategory by viewModel.selectedLessonCategory.collectAsStateWithLifecycle()
    val lessonSearchQuery by viewModel.lessonSearchQuery.collectAsStateWithLifecycle()
    val activeLessonId by viewModel.activeLessonId.collectAsStateWithLifecycle()
    val practiceSection by viewModel.practiceSection.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val challengeState by viewModel.challengeState.collectAsStateWithLifecycle()
    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val generatorState by viewModel.generatorState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val sqlColors = LocalSqlColors.current
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    var isSliderDragging by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbarMessage()
        }
    }

    val hasActiveSubscreen = activeLessonId != null ||
        quizSession.quizId != null ||
        challengeState.challengeId != null

    val pagerState = rememberPagerState(
        initialPage = currentTab.ordinal,
        pageCount = { AppTab.entries.size }
    )
    val latestTab by rememberUpdatedState(currentTab)

    LaunchedEffect(currentTab) {
        if (pagerState.currentPage != currentTab.ordinal) {
            if (settings.reducedMotion) {
                pagerState.scrollToPage(currentTab.ordinal)
            } else {
                pagerState.animateScrollToPage(
                    page = currentTab.ordinal,
                    animationSpec = tween(300, easing = AppMotion.SmoothEaseOut)
                )
            }
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            val target = AppTab.entries.getOrNull(page) ?: return@collect
            if (target != latestTab) {
                viewModel.selectTab(target)
            }
        }
    }

    BackHandler(enabled = currentTab != AppTab.ACADEMY && !hasActiveSubscreen) {
        viewModel.selectTab(AppTab.ACADEMY)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavigationRail = maxWidth >= 700.dp
        val showFloatingDock = !useNavigationRail && !hasActiveSubscreen && !imeVisible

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
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState())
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
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(sqlColors.hairlineBorder)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    userScrollEnabled = !hasActiveSubscreen && !isSliderDragging,
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .fillMaxSize()
                        .testTag("root_horizontal_pager")
                ) { page ->
                    when (AppTab.entries[page]) {
                        AppTab.ACADEMY -> AcademyScreen(
                            lessons = lessons,
                            completedLessonIds = completedLessonIds,
                            solvedChallengeCount = solvedChallengeIds.size,
                            totalChallengeCount = challenges.size,
                            activeTableCount = studioState.tables.size,
                            selectedCategory = selectedLessonCategory,
                            searchQuery = lessonSearchQuery,
                            activeLessonId = activeLessonId,
                            settings = settings,
                            hasFloatingDock = !useNavigationRail,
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
                            hasFloatingDock = !useNavigationRail,
                            onSelectDomain = viewModel::selectGeneratorDomain,
                            onTableNameChange = viewModel::updateGeneratorTableName,
                            onSanitizeTableName = viewModel::sanitizeGeneratorTableName,
                            onNumericCountChange = viewModel::updateGeneratorNumericCount,
                            onTextCountChange = viewModel::updateGeneratorTextCount,
                            onRowCountChange = viewModel::updateGeneratorRowCount,
                            onColumnNameChange = viewModel::updateGeneratorColumnName,
                            onToggleNumericType = viewModel::toggleGeneratorNumericType,
                            onGenerateClick = viewModel::generateDatabaseNow,
                            onQueryInStudio = { sql -> viewModel.openSqlInStudio(sql, autoExecute = true) },
                            onDeleteDatabase = viewModel::deleteGeneratedDatabase,
                            onSliderDragStateChange = { dragging -> isSliderDragging = dragging }
                        )

                        AppTab.STUDIO -> SqlStudioScreen(
                            state = studioState,
                            queryHistory = queryHistory,
                            settings = settings,
                            hasFloatingDock = !useNavigationRail,
                            onSqlChange = viewModel::updateStudioSql,
                            onSetSqlText = viewModel::setStudioSqlText,
                            onAppendToken = viewModel::appendStudioToken,
                            onExecute = { viewModel.executeStudioQuery(bypassConfirmation = false) },
                            onConfirmDangerousQuery = { viewModel.executeStudioQuery(bypassConfirmation = true) },
                            onDismissConfirmation = viewModel::dismissStudioConfirmation,
                            onClearHistory = viewModel::clearQueryHistory
                        )

                        AppTab.PRACTICE -> PracticeScreen(
                            quizzes = quizzes,
                            challenges = challenges,
                            quizAttempts = quizAttempts,
                            solvedChallengeIds = solvedChallengeIds,
                            sandboxTables = studioState.tables,
                            selectedSection = practiceSection,
                            quizSession = quizSession,
                            challengeState = challengeState,
                            settings = settings,
                            hasFloatingDock = !useNavigationRail,
                            onSelectSection = viewModel::setPracticeSection,
                            onOpenQuiz = viewModel::openQuiz,
                            onCloseQuiz = viewModel::closeQuiz,
                            onSelectQuizOption = viewModel::selectQuizOption,
                            onAdvanceQuiz = viewModel::advanceQuizQuestion,
                            onRetakeQuiz = viewModel::retakeQuiz,
                            onOpenChallenge = viewModel::openChallenge,
                            onCloseChallenge = viewModel::closeChallenge,
                            onChallengeSqlChange = viewModel::updateChallengeSql,
                            onAppendChallengeToken = viewModel::appendChallengeToken,
                            onVerifyChallenge = viewModel::verifyActiveChallenge,
                            onToggleChallengeHint = viewModel::toggleChallengeHint,
                            onRevealChallengeSolution = viewModel::revealChallengeSolution,
                            onApplyChallengeReference = viewModel::applyChallengeReferenceSql
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            settings = settings,
                            hasFloatingDock = !useNavigationRail,
                            completedLessonsCount = completedLessonIds.size,
                            totalLessonsCount = lessons.size,
                            solvedChallengesCount = solvedChallengeIds.size,
                            totalChallengesCount = challenges.size,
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
                            onShowMessage = viewModel::emitMessage,
                            onSliderDragStateChange = { dragging -> isSliderDragging = dragging }
                        )
                    }
                }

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

                androidx.compose.animation.AnimatedVisibility(
                    visible = showFloatingDock,
                    enter = slideInVertically(
                        animationSpec = tween(260, easing = AppMotion.SmoothEaseOut),
                        initialOffsetY = { it }
                    ) + fadeIn(tween(200)),
                    exit = slideOutVertically(
                        animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                        targetOffsetY = { it }
                    ) + fadeOut(tween(160)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    FloatingBottomDock(
                        items = dockItems(),
                        selectedTab = currentTab,
                        hapticEnabled = settings.hapticFeedback,
                        onSelectTab = viewModel::selectTab,
                        pagerPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                        isPagerDragging = pagerState.isScrollInProgress
                    )
                }
            }
        }
    }
}
