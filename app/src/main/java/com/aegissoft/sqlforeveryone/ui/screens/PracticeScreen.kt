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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.data.curriculum.DifficultyLevel
import com.aegissoft.sqlforeveryone.data.curriculum.SqlChallenge
import com.aegissoft.sqlforeveryone.data.curriculum.TopicQuiz
import com.aegissoft.sqlforeveryone.data.local.QuizAttemptEntity
import com.aegissoft.sqlforeveryone.data.local.UserSettings
import com.aegissoft.sqlforeveryone.engine.SqlExecutionResult
import com.aegissoft.sqlforeveryone.ui.components.AnimatedProgressRing
import com.aegissoft.sqlforeveryone.ui.components.AppMotion
import com.aegissoft.sqlforeveryone.ui.components.CustomBrandIcons
import com.aegissoft.sqlforeveryone.ui.components.PrecisionSurfaceCard
import com.aegissoft.sqlforeveryone.ui.components.PressScaleCard
import com.aegissoft.sqlforeveryone.ui.components.SqlCodeCard
import com.aegissoft.sqlforeveryone.ui.components.SqlDataTable
import com.aegissoft.sqlforeveryone.ui.components.SqlSyntaxVisualTransformation
import com.aegissoft.sqlforeveryone.ui.components.StaggeredEntrance
import com.aegissoft.sqlforeveryone.ui.components.StatusPill
import com.aegissoft.sqlforeveryone.ui.theme.JetBrainsMonoFamily
import com.aegissoft.sqlforeveryone.ui.theme.LocalReducedMotion
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors
import com.aegissoft.sqlforeveryone.viewmodel.ChallengeSessionState

@Composable
fun PracticeScreen(
    quizzes: List<TopicQuiz>,
    challenges: List<SqlChallenge>,
    quizAttempts: List<QuizAttemptEntity>,
    solvedChallengeIds: Set<String>,
    activeQuizId: String?,
    challengeState: ChallengeSessionState,
    settings: UserSettings,
    onOpenQuiz: (String) -> Unit,
    onCloseQuiz: () -> Unit,
    onQuizFinished: (String, Int, Int) -> Unit,
    onOpenChallenge: (SqlChallenge) -> Unit,
    onCloseChallenge: () -> Unit,
    onChallengeSqlChange: (String) -> Unit,
    onVerifyChallenge: () -> Unit,
    onToggleChallengeHint: () -> Unit,
    onRevealChallengeSolution: () -> Unit,
    onApplyChallengeReference: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableIntStateOf(0) }

    val activeQuiz = remember(activeQuizId, quizzes) {
        quizzes.find { it.id == activeQuizId }
    }
    val activeChallenge = remember(challengeState.challengeId, challenges) {
        challenges.find { it.id == challengeState.challengeId }
    }

    AnimatedContent(
        targetState = Triple(activeQuiz, activeChallenge, selectedSection),
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            fadeIn(tween(220, easing = AppMotion.SmoothEaseOut)) togetherWith fadeOut(tween(150))
        },
        label = "practice_view_transition"
    ) { (quiz, challenge, section) ->
        when {
            quiz != null -> {
                QuizRunnerScreen(
                    quiz = quiz,
                    settings = settings,
                    onBack = onCloseQuiz,
                    onFinish = { score, total -> onQuizFinished(quiz.id, score, total) }
                )
            }
            challenge != null -> {
                ChallengeWorkbenchScreen(
                    challenge = challenge,
                    session = challengeState,
                    isAlreadySolved = challenge.id in solvedChallengeIds,
                    settings = settings,
                    onBack = onCloseChallenge,
                    onSqlChange = onChallengeSqlChange,
                    onVerify = onVerifyChallenge,
                    onToggleHint = onToggleChallengeHint,
                    onRevealSolution = onRevealChallengeSolution,
                    onApplySolution = { onApplyChallengeReference(challenge.referenceSql) }
                )
            }
            else -> {
                PracticeHubContent(
                    selectedSection = section,
                    onSelectSection = { selectedSection = it },
                    quizzes = quizzes,
                    challenges = challenges,
                    quizAttempts = quizAttempts,
                    solvedChallengeIds = solvedChallengeIds,
                    hapticEnabled = settings.hapticFeedback,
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
    onOpenQuiz: (String) -> Unit,
    onOpenChallenge: (SqlChallenge) -> Unit
) {
    val sqlColors = LocalSqlColors.current
    val bestScores = remember(quizAttempts) {
        quizAttempts.groupBy { it.quizId }.mapValues { (_, list) ->
            list.maxByOrNull { it.score }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("practice_hub_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "practice_header") {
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
        }

        // Gliding spring pill mode switcher (strictly single-line non-wrapping)
        item(key = "practice_mode_tabs") {
            GlidingModeSwitcher(
                selectedIndex = selectedSection,
                leftLabel = strings.practiceQuizCount(quizzes.size),
                leftIcon = Icons.Filled.Quiz,
                rightLabel = strings.practiceChallengeCount(solvedChallengeIds.size, challenges.size),
                rightIcon = Icons.Filled.Code,
                onSelect = onSelectSection
            )
        }

        if (selectedSection == 0) {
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
        } else {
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

            // Smooth gliding active capsule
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
    settings: UserSettings,
    onBack: () -> Unit,
    onFinish: (Int, Int) -> Unit
) {
    BackHandler(onBack = onBack)
    val sqlColors = LocalSqlColors.current
    var currentIndex by remember(quiz.id) { mutableIntStateOf(0) }
    var selectedOption by remember(quiz.id, currentIndex) { mutableStateOf<Int?>(null) }
    var score by remember(quiz.id) { mutableIntStateOf(0) }
    var finished by remember(quiz.id) { mutableStateOf(false) }

    val progress by animateFloatAsState(
        targetValue = if (finished) 1f else (currentIndex + 1).toFloat() / quiz.questions.size,
        animationSpec = tween(360, easing = AppMotion.SmoothEaseOut),
        label = "quiz_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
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
                        text = if (finished) strings.practiceQuizCompleted else strings.practiceQuestionProgress(currentIndex + 1, quiz.questions.size),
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

        if (finished) {
            val ratio = score.toFloat() / quiz.questions.size.coerceAtLeast(1)
            val pct = (ratio * 100).toInt()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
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
                            text = strings.practiceReflectBadge(score, quiz.questions.size),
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
                    text = strings.practiceScoreSummary(score, quiz.questions.size),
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
                        onClick = {
                            currentIndex = 0
                            selectedOption = null
                            score = 0
                            finished = false
                        },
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
            val q = quiz.questions[currentIndex]
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = q.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (q.codeSnippet != null) {
                    item {
                        SqlCodeCard(
                            sql = q.codeSnippet,
                            title = strings.practiceQuestionCode,
                            syntaxHighlighting = settings.syntaxHighlighting,
                            showLineNumbers = false,
                            fontSizeSp = settings.editorFontSizeSp
                        )
                    }
                }

                itemsIndexed(q.options) { optIdx, optionText ->
                    val answered = selectedOption != null
                    val isSelected = selectedOption == optIdx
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
                                selectedOption = optIdx
                                if (optIdx == q.correctIndex) score++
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

                if (selectedOption != null) {
                    item {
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

                    item {
                        Button(
                            onClick = {
                                if (currentIndex + 1 < quiz.questions.size) {
                                    currentIndex++
                                } else {
                                    finished = true
                                    onFinish(score, quiz.questions.size)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quiz_next_btn")
                        ) {
                            Text(
                                text = if (currentIndex + 1 < quiz.questions.size) strings.practiceNextQuestion else strings.practiceSeeResults,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChallengeWorkbenchScreen(
    challenge: SqlChallenge,
    session: ChallengeSessionState,
    isAlreadySolved: Boolean,
    settings: UserSettings,
    onBack: () -> Unit,
    onSqlChange: (String) -> Unit,
    onVerify: () -> Unit,
    onToggleHint: () -> Unit,
    onRevealSolution: () -> Unit,
    onApplySolution: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sqlColors = LocalSqlColors.current
    val visualTransformation = remember(sqlColors, settings.syntaxHighlighting) {
        SqlSyntaxVisualTransformation(sqlColors, settings.syntaxHighlighting)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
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
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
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
                                    text = "Tablo: $tbl",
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

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = sqlColors.codeBackground,
                    border = BorderStroke(1.dp, sqlColors.strongBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(sqlColors.codeGutterBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = CustomBrandIcons.DockTerminal,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "cozum_${challenge.orderNumber}.sql",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = sqlColors.syntaxDefault,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        BasicTextField(
                            value = session.userSql,
                            onValueChange = onSqlChange,
                            textStyle = TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = settings.editorFontSizeSp.sp,
                                lineHeight = (settings.editorFontSizeSp + 7).sp,
                                color = sqlColors.syntaxDefault
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            visualTransformation = visualTransformation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 132.dp)
                                .padding(14.dp)
                                .testTag("challenge_sql_input")
                        )
                    }
                }
            }

            item {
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

            item {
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

            item {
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
                item {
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
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.practiceYourOutput(verification.userResult.totalReturnedRows),
                                style = MaterialTheme.typography.titleSmall
                            )
                            SqlDataTable(
                                columns = verification.userResult.columns,
                                rows = verification.userResult.rows,
                                maxVisibleRows = 30
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
