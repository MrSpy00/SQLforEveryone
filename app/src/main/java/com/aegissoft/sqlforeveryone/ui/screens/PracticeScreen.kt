package com.aegissoft.sqlforeveryone.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aegissoft.sqlforeveryone.data.curriculum.DifficultyLevel
import com.aegissoft.sqlforeveryone.data.curriculum.SqlChallenge
import com.aegissoft.sqlforeveryone.data.curriculum.TopicQuiz
import com.aegissoft.sqlforeveryone.data.local.QuizAttemptEntity
import com.aegissoft.sqlforeveryone.data.local.UserSettings
import com.aegissoft.sqlforeveryone.engine.SqlExecutionResult
import com.aegissoft.sqlforeveryone.engine.TableSchemaInfo
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.components.AnimatedProgressRing
import com.aegissoft.sqlforeveryone.ui.components.AppMotion
import com.aegissoft.sqlforeveryone.ui.components.CustomBrandIcons
import com.aegissoft.sqlforeveryone.ui.components.PrecisionSurfaceCard
import com.aegissoft.sqlforeveryone.ui.components.PressScaleCard
import com.aegissoft.sqlforeveryone.ui.components.SqlCodeCard
import com.aegissoft.sqlforeveryone.ui.components.SqlCodeEditorBox
import com.aegissoft.sqlforeveryone.ui.components.SqlDataTable
import com.aegissoft.sqlforeveryone.ui.components.StaggeredEntrance
import com.aegissoft.sqlforeveryone.ui.components.StatusPill
import com.aegissoft.sqlforeveryone.ui.components.rememberScrollBottomPadding
import com.aegissoft.sqlforeveryone.ui.theme.JetBrainsMonoFamily
import com.aegissoft.sqlforeveryone.ui.theme.LocalReducedMotion
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors
import com.aegissoft.sqlforeveryone.viewmodel.ChallengeSessionState
import com.aegissoft.sqlforeveryone.viewmodel.QuizSessionState

private enum class PracticeMode { HUB, QUIZ, CHALLENGE }

@Composable
fun PracticeScreen(
    quizzes: List<TopicQuiz>,
    challenges: List<SqlChallenge>,
    quizAttempts: List<QuizAttemptEntity>,
    solvedChallengeIds: Set<String>,
    sandboxTables: List<TableSchemaInfo>,
    selectedSection: Int,
    quizSession: QuizSessionState,
    challengeState: ChallengeSessionState,
    settings: UserSettings,
    hasFloatingDock: Boolean,
    onSelectSection: (Int) -> Unit,
    onOpenQuiz: (String) -> Unit,
    onCloseQuiz: () -> Unit,
    onSelectQuizOption: (Int, Int) -> Unit,
    onAdvanceQuiz: (Int) -> Unit,
    onRetakeQuiz: () -> Unit,
    onOpenChallenge: (SqlChallenge) -> Unit,
    onCloseChallenge: () -> Unit,
    onChallengeSqlChange: (TextFieldValue) -> Unit,
    onAppendChallengeToken: (String) -> Unit,
    onVerifyChallenge: () -> Unit,
    onToggleChallengeHint: () -> Unit,
    onRevealChallengeSolution: () -> Unit,
    onApplyChallengeReference: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val activeQuiz = remember(quizSession.quizId, quizzes) {
        quizzes.find { it.id == quizSession.quizId }
    }
    val activeChallenge = remember(challengeState.challengeId, challenges) {
        challenges.find { it.id == challengeState.challengeId }
    }
    val mode = when {
        activeQuiz != null -> PracticeMode.QUIZ
        activeChallenge != null -> PracticeMode.CHALLENGE
        else -> PracticeMode.HUB
    }

    AnimatedContent(
        targetState = mode,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(120)) togetherWith fadeOut(tween(100))
            } else if (targetState != PracticeMode.HUB) {
                (slideInHorizontally(tween(280, easing = AppMotion.SmoothEaseOut)) { it / 5 } +
                    fadeIn(tween(240, easing = AppMotion.SmoothEaseOut))) togetherWith
                    (slideOutHorizontally(tween(200, easing = AppMotion.SmoothEaseOut)) { -it / 8 } +
                        fadeOut(tween(160)))
            } else {
                (slideInHorizontally(tween(280, easing = AppMotion.SmoothEaseOut)) { -it / 5 } +
                    fadeIn(tween(240, easing = AppMotion.SmoothEaseOut))) togetherWith
                    (slideOutHorizontally(tween(200, easing = AppMotion.SmoothEaseOut)) { it / 8 } +
                        fadeOut(tween(160)))
            }
        },
        label = "practice_view_transition"
    ) { currentMode ->
        when (currentMode) {
            PracticeMode.QUIZ -> {
                val quiz = activeQuiz
                if (quiz != null) {
                    QuizRunnerScreen(
                        quiz = quiz,
                        session = quizSession,
                        settings = settings,
                        onBack = onCloseQuiz,
                        onSelectOption = onSelectQuizOption,
                        onAdvance = { onAdvanceQuiz(quiz.questions.size) },
                        onRetake = onRetakeQuiz
                    )
                }
            }
            PracticeMode.CHALLENGE -> {
                val challenge = activeChallenge
                if (challenge != null) {
                    ChallengeWorkbenchScreen(
                        challenge = challenge,
                        session = challengeState,
                        sandboxTables = sandboxTables,
                        isAlreadySolved = challenge.id in solvedChallengeIds,
                        settings = settings,
                        onBack = onCloseChallenge,
                        onSqlChange = onChallengeSqlChange,
                        onAppendToken = onAppendChallengeToken,
                        onVerify = onVerifyChallenge,
                        onToggleHint = onToggleChallengeHint,
                        onRevealSolution = onRevealChallengeSolution,
                        onApplySolution = { onApplyChallengeReference(challenge.referenceSql) }
                    )
                }
            }
            PracticeMode.HUB -> {
                PracticeHubContent(
                    selectedSection = selectedSection,
                    onSelectSection = onSelectSection,
                    quizzes = quizzes,
                    challenges = challenges,
                    quizAttempts = quizAttempts,
                    solvedChallengeIds = solvedChallengeIds,
                    hapticEnabled = settings.hapticFeedback,
                    hasFloatingDock = hasFloatingDock,
                    onOpenQuiz = onOpenQuiz,
                    onOpenChallenge = onOpenChallenge
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticeHubContent(
    selectedSection: Int,
    onSelectSection: (Int) -> Unit,
    quizzes: List<TopicQuiz>,
    challenges: List<SqlChallenge>,
    quizAttempts: List<QuizAttemptEntity>,
    solvedChallengeIds: Set<String>,
    hapticEnabled: Boolean,
    hasFloatingDock: Boolean,
    onOpenQuiz: (String) -> Unit,
    onOpenChallenge: (SqlChallenge) -> Unit
) {
    val sqlColors = LocalSqlColors.current
    val reducedMotion = LocalReducedMotion.current
    val quizzesListState = rememberLazyListState()
    val challengesListState = rememberLazyListState()
    val bottomPadding = rememberScrollBottomPadding(hasFloatingDock)

    val bestScores = remember(quizAttempts) {
        quizAttempts.groupBy { it.quizId }.mapValues { (_, list) ->
            list.maxByOrNull { it.score }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("practice_hub_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = CustomBrandIcons.DockPractice,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.practiceEyebrow,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = strings.practiceTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.practiceSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // GlidingModeSwitcher stays mounted so its spring indicator glides smoothly across switches
            GlidingModeSwitcher(
                selectedIndex = selectedSection,
                leftLabel = strings.practiceQuizCount(quizzes.size),
                leftIcon = Icons.Filled.Quiz,
                rightLabel = strings.practiceChallengeCount(solvedChallengeIds.size, challenges.size),
                rightIcon = Icons.Filled.Code,
                onSelect = onSelectSection
            )
        }

        AnimatedContent(
            targetState = selectedSection,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                } else {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(260, easing = AppMotion.SmoothEaseOut)) {
                        if (forward) it / 4 else -it / 4
                    } + fadeIn(tween(220, easing = AppMotion.SmoothEaseOut))) togetherWith
                        (slideOutHorizontally(tween(190, easing = AppMotion.SmoothEaseOut)) {
                            if (forward) -it / 6 else it / 6
                        } + fadeOut(tween(150)))
                }
            },
            label = "practice_section_slide"
        ) { section ->
            if (section == 0) {
                QuizzesList(
                    listState = quizzesListState,
                    quizzes = quizzes,
                    bestScores = bestScores,
                    hapticEnabled = hapticEnabled,
                    bottomPadding = bottomPadding,
                    onOpenQuiz = onOpenQuiz
                )
            } else {
                ChallengesList(
                    listState = challengesListState,
                    challenges = challenges,
                    solvedChallengeIds = solvedChallengeIds,
                    hapticEnabled = hapticEnabled,
                    bottomPadding = bottomPadding,
                    onOpenChallenge = onOpenChallenge
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizzesList(
    listState: LazyListState,
    quizzes: List<TopicQuiz>,
    bestScores: Map<String, QuizAttemptEntity?>,
    hapticEnabled: Boolean,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onOpenQuiz: (String) -> Unit
) {
    val sqlColors = LocalSqlColors.current
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(quizzes, key = { _, q -> q.id }) { index, quiz ->
            val best = bestScores[quiz.id]
            StaggeredEntrance(index = index) {
                PressScaleCard(
                    onClick = { onOpenQuiz(quiz.id) },
                    hapticEnabled = hapticEnabled,
                    borderColor = if (best != null && best.score == best.totalQuestions) {
                        sqlColors.success.copy(alpha = 0.5f)
                    } else {
                        sqlColors.hairlineBorder
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_card_${quiz.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = CustomBrandIcons.DockPractice,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatusPill(
                                    text = quiz.difficulty.label(strings),
                                    containerColor = sqlColors.warningContainer,
                                    contentColor = sqlColors.warning
                                )
                                StatusPill(
                                    text = strings.practiceQuestionCount(quiz.questions.size),
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (best != null) {
                                    StatusPill(
                                        text = strings.practiceBestScore(best.score, best.totalQuestions),
                                        containerColor = sqlColors.successContainer,
                                        contentColor = sqlColors.success
                                    )
                                }
                            }
                            Text(
                                text = quiz.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = quiz.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = strings.practiceStartQuiz,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChallengesList(
    listState: LazyListState,
    challenges: List<SqlChallenge>,
    solvedChallengeIds: Set<String>,
    hapticEnabled: Boolean,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onOpenChallenge: (SqlChallenge) -> Unit
) {
    val sqlColors = LocalSqlColors.current
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(challenges, key = { _, ch -> ch.id }) { index, challenge ->
            val solved = challenge.id in solvedChallengeIds
            val (diffBg, diffFg) = when (challenge.difficulty) {
                DifficultyLevel.KOLAY -> sqlColors.successContainer to sqlColors.success
                DifficultyLevel.ORTA -> sqlColors.warningContainer to sqlColors.warning
                DifficultyLevel.ZOR -> sqlColors.infoContainer to sqlColors.info
            }
            StaggeredEntrance(index = index) {
                PressScaleCard(
                    onClick = { onOpenChallenge(challenge) },
                    hapticEnabled = hapticEnabled,
                    borderColor = if (solved) sqlColors.success.copy(alpha = 0.5f) else sqlColors.hairlineBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("challenge_card_${challenge.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (solved) sqlColors.successContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(
                                1.dp,
                                if (solved) sqlColors.success.copy(alpha = 0.5f) else sqlColors.hairlineBorder
                            ),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (solved) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = strings.practiceSolved,
                                        tint = sqlColors.success,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = "#${challenge.orderNumber}",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatusPill(
                                    text = challenge.difficulty.label(strings),
                                    containerColor = diffBg,
                                    contentColor = diffFg
                                )
                                challenge.targetTables.forEach { tbl ->
                                    StatusPill(
                                        text = tbl,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = challenge.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = challenge.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = strings.practiceOpenChallenge,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlidingModeSwitcher(
    selectedIndex: Int,
    leftLabel: String,
    leftIcon: ImageVector,
    rightLabel: String,
    rightIcon: ImageVector,
    onSelect: (Int) -> Unit
) {
    val sqlColors = LocalSqlColors.current
    val reducedMotion = LocalReducedMotion.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, sqlColors.hairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val halfWidth = maxWidth / 2
            val indicatorOffset by animateDpAsState(
                targetValue = halfWidth * selectedIndex,
                animationSpec = if (reducedMotion) tween(90) else AppMotion.SoftSpringDp,
                label = "practice_switcher_offset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(halfWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                val leftFg by animateColorAsState(
                    targetValue = if (selectedIndex == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "left_fg"
                )
                val rightFg by animateColorAsState(
                    targetValue = if (selectedIndex == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "right_fg"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(0) }
                        )
                        .testTag("practice_tab_quizzes"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(leftIcon, contentDescription = null, tint = leftFg, modifier = Modifier.size(16.dp))
                        Text(
                            text = leftLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = leftFg,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(1) }
                        )
                        .testTag("practice_tab_challenges"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(rightIcon, contentDescription = null, tint = rightFg, modifier = Modifier.size(16.dp))
                        Text(
                            text = rightLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = rightFg,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizRunnerScreen(
    quiz: TopicQuiz,
    session: QuizSessionState,
    settings: UserSettings,
    onBack: () -> Unit,
    onSelectOption: (Int, Int) -> Unit,
    onAdvance: () -> Unit,
    onRetake: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sqlColors = LocalSqlColors.current
    val reducedMotion = LocalReducedMotion.current
    val bottomPadding = rememberScrollBottomPadding(hasFloatingDock = false)
    val safeIndex = session.currentIndex.coerceIn(0, (quiz.questions.size - 1).coerceAtLeast(0))

    val progress by animateFloatAsState(
        targetValue = if (session.finished) 1f else (safeIndex + 1).toFloat() / quiz.questions.size.coerceAtLeast(1),
        animationSpec = tween(360, easing = AppMotion.SmoothEaseOut),
        label = "quiz_progress"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("quiz_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.practiceBackToQuizList
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quiz.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (session.finished) strings.practiceQuizCompleted else strings.practiceQuestionProgress(safeIndex + 1, quiz.questions.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = sqlColors.hairlineBorder
        )

        AnimatedContent(
            targetState = Pair(safeIndex, session.finished),
            modifier = Modifier.weight(1f),
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                } else {
                    (slideInHorizontally(tween(260, easing = AppMotion.SmoothEaseOut)) { it / 4 } +
                        fadeIn(tween(220, easing = AppMotion.SmoothEaseOut))) togetherWith
                        (slideOutHorizontally(tween(180, easing = AppMotion.SmoothEaseOut)) { -it / 6 } +
                            fadeOut(tween(140)))
                }
            },
            label = "quiz_question_slide"
        ) { (qIndex, isFinished) ->
            if (isFinished) {
                val ratio = session.score.toFloat() / quiz.questions.size.coerceAtLeast(1)
                val pct = (ratio * 100).toInt()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = bottomPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AnimatedProgressRing(progress = ratio, size = 128.dp, strokeWidth = 9.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "%$pct",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = strings.practiceReflectBadge(session.score, quiz.questions.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = when {
                            pct >= 80 -> strings.practiceExcellent
                            pct >= 60 -> strings.practiceGoodProgress
                            else -> strings.practiceNeedsReview
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.practiceScoreSummary(session.score, quiz.questions.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(24.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRetake,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.practiceRetake, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(strings.practiceBackToTests, maxLines = 1, softWrap = false)
                        }
                    }
                }
            } else {
                val q = quiz.questions[qIndex]
                val listState = rememberLazyListState()
                LaunchedEffect(qIndex) {
                    listState.scrollToItem(0)
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "q_prompt_$qIndex") {
                        Text(
                            text = q.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    if (q.codeSnippet != null) {
                        item(key = "q_code_$qIndex") {
                            SqlCodeCard(
                                sql = q.codeSnippet,
                                title = strings.practiceQuestionCode,
                                syntaxHighlighting = settings.syntaxHighlighting,
                                showLineNumbers = false,
                                fontSizeSp = settings.editorFontSizeSp
                            )
                        }
                    }

                    itemsIndexed(q.options, key = { optIdx, _ -> "q_${qIndex}_opt_$optIdx" }) { optIdx, optionText ->
                        val answered = session.selectedOption != null
                        val isSelected = session.selectedOption == optIdx
                        val isCorrect = optIdx == q.correctIndex

                        val borderColor by animateColorAsState(
                            targetValue = when {
                                !answered -> sqlColors.hairlineBorder
                                isCorrect -> sqlColors.success
                                isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                                else -> sqlColors.hairlineBorder.copy(alpha = 0.5f)
                            },
                            animationSpec = tween(220, easing = AppMotion.SmoothEaseOut),
                            label = "opt_border_$optIdx"
                        )
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                !answered -> MaterialTheme.colorScheme.surface
                                isCorrect -> sqlColors.successContainer.copy(alpha = 0.5f)
                                isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            animationSpec = tween(220, easing = AppMotion.SmoothEaseOut),
                            label = "opt_bg_$optIdx"
                        )

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bgColor,
                            border = BorderStroke(1.2.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !answered) {
                                    onSelectOption(optIdx, q.correctIndex)
                                }
                                .testTag("quiz_option_$optIdx")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = ('A' + optIdx).toString(),
                                            fontFamily = JetBrainsMonoFamily,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                if (answered && isCorrect) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = strings.practiceCorrect,
                                        tint = sqlColors.success
                                    )
                                } else if (answered && isSelected && !isCorrect) {
                                    Icon(
                                        imageVector = Icons.Filled.Cancel,
                                        contentDescription = strings.practiceIncorrect,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    if (session.selectedOption != null) {
                        item(key = "q_expl_$qIndex") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = sqlColors.infoContainer.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, sqlColors.info.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = strings.practiceExplanation,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = sqlColors.info
                                    )
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        item(key = "q_next_$qIndex") {
                            Button(
                                onClick = onAdvance,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("quiz_next_btn")
                            ) {
                                Text(
                                    text = if (qIndex + 1 < quiz.questions.size) strings.practiceNextQuestion else strings.practiceSeeResults,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChallengeWorkbenchScreen(
    challenge: SqlChallenge,
    session: ChallengeSessionState,
    sandboxTables: List<TableSchemaInfo>,
    isAlreadySolved: Boolean,
    settings: UserSettings,
    onBack: () -> Unit,
    onSqlChange: (TextFieldValue) -> Unit,
    onAppendToken: (String) -> Unit,
    onVerify: () -> Unit,
    onToggleHint: () -> Unit,
    onRevealSolution: () -> Unit,
    onApplySolution: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sqlColors = LocalSqlColors.current
    val listState = rememberLazyListState()
    val bottomPadding = rememberScrollBottomPadding(hasFloatingDock = false)
    var showTargetSchemas by remember { mutableStateOf(false) }

    val targetTableSchemas = remember(sandboxTables, challenge.targetTables) {
        val wanted = challenge.targetTables.map { it.lowercase() }.toSet()
        sandboxTables.filter { it.name.lowercase() in wanted }
    }

    LaunchedEffect(challenge.id) {
        listState.scrollToItem(0)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.practiceBackToChallenges
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Text(
                        text = strings.practiceChallengeTitle(challenge.orderNumber),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = challenge.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (targetTableSchemas.isNotEmpty()) {
                    IconButton(
                        onClick = { showTargetSchemas = !showTargetSchemas },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schema,
                            contentDescription = strings.studioSchemaExplorer,
                            tint = if (showTargetSchemas) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isAlreadySolved) {
                    StatusPill(
                        text = strings.practiceSolved,
                        containerColor = sqlColors.successContainer,
                        contentColor = sqlColors.success,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(sqlColors.hairlineBorder)
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "ch_desc") {
                PrecisionSurfaceCard(shape = RoundedCornerShape(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                text = challenge.difficulty.label(strings),
                                containerColor = sqlColors.warningContainer,
                                contentColor = sqlColors.warning
                            )
                            challenge.targetTables.forEach { tbl ->
                                StatusPill(
                                    text = strings.practiceTableTag(tbl),
                                    containerColor = sqlColors.infoContainer,
                                    contentColor = sqlColors.info
                                )
                            }
                        }
                        Text(
                            text = challenge.description,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            item(key = "ch_target_schema") {
                AnimatedVisibility(
                    visible = showTargetSchemas && targetTableSchemas.isNotEmpty(),
                    enter = expandVertically(tween(240, easing = AppMotion.SmoothEaseOut)) + fadeIn(tween(200)),
                    exit = shrinkVertically(tween(200, easing = AppMotion.SmoothEaseOut)) + fadeOut(tween(150))
                ) {
                    PrecisionSurfaceCard(shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = strings.studioActiveSchemas,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            targetTableSchemas.forEach { table ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "${table.name} (${strings.studioTableRowCount(table.rowCount)})",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        table.columns.forEach { col ->
                                            Surface(
                                                shape = RoundedCornerShape(7.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                                border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .clickable { onAppendToken(col.name) }
                                            ) {
                                                Text(
                                                    text = if (col.isPrimaryKey) "${col.name} [PK]" else "${col.name}:${col.type}",
                                                    fontFamily = JetBrainsMonoFamily,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "ch_editor") {
                SqlCodeEditorBox(
                    value = session.userSqlValue,
                    onValueChange = onSqlChange,
                    onInsertToken = onAppendToken,
                    title = strings.practiceSolutionFile(challenge.orderNumber),
                    placeholder = strings.studioPlaceholder,
                    fontSizeSp = settings.editorFontSizeSp,
                    syntaxHighlighting = settings.syntaxHighlighting,
                    showLineNumbers = settings.showLineNumbers,
                    inputTestTag = "challenge_sql_input",
                    onClear = {
                        onSqlChange(
                            TextFieldValue(
                                text = challenge.starterSql,
                                selection = TextRange(challenge.starterSql.length)
                            )
                        )
                    },
                    clearTestTag = "challenge_reset_sql_btn",
                    minEditorHeight = 132.dp
                )
            }

            item(key = "ch_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onVerify,
                        enabled = !session.isVerifying,
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("challenge_verify_btn")
                    ) {
                        if (session.isVerifying) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.practiceVerifying, maxLines = 1, softWrap = false)
                        } else {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.practiceRunAndVerify, maxLines = 1, softWrap = false)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleHint,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (session.showHint) strings.practiceHideHint else strings.practiceHint,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onRevealSolution,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.practiceReferenceSolution,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            item(key = "ch_hint") {
                AnimatedVisibility(
                    visible = session.showHint,
                    enter = expandVertically(tween(240, easing = AppMotion.SmoothEaseOut)) + fadeIn(tween(200)),
                    exit = shrinkVertically(tween(200, easing = AppMotion.SmoothEaseOut)) + fadeOut(tween(150))
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = sqlColors.warningContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.practiceHintLine(challenge.hint),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item(key = "ch_solution") {
                AnimatedVisibility(
                    visible = session.showSolution,
                    enter = expandVertically(tween(240, easing = AppMotion.SmoothEaseOut)) + fadeIn(tween(200)),
                    exit = shrinkVertically(tween(200, easing = AppMotion.SmoothEaseOut)) + fadeOut(tween(150))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SqlCodeCard(
                            sql = challenge.referenceSql,
                            title = strings.practiceReferenceSolution,
                            syntaxHighlighting = settings.syntaxHighlighting,
                            showLineNumbers = false,
                            fontSizeSp = settings.editorFontSizeSp
                        )
                        OutlinedButton(
                            onClick = onApplySolution,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(strings.practiceSendToEditor, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            val verification = session.verificationResult
            if (verification != null) {
                item(key = "ch_verification") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (verification.passed) {
                            sqlColors.successContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                        },
                        border = BorderStroke(
                            1.2.dp,
                            if (verification.passed) sqlColors.success else MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (verification.passed) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                contentDescription = null,
                                tint = if (verification.passed) sqlColors.success else MaterialTheme.colorScheme.error
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (verification.passed) strings.practiceVerificationPassed else strings.practiceNotMatchedYet,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (verification.passed) sqlColors.success else MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = verification.feedback,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                if (verification.userResult is SqlExecutionResult.QueryResult) {
                    item(key = "ch_user_output") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.practiceYourOutput(verification.userResult.totalReturnedRows),
                                style = MaterialTheme.typography.titleSmall
                            )
                            SqlDataTable(
                                columns = verification.userResult.columns,
                                rows = verification.userResult.rows,
                                maxVisibleRows = 50
                            )
                        }
                    }
                }
            }
        }
    }
}
