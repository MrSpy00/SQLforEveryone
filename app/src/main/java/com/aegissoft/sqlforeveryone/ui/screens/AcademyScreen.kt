package com.aegissoft.sqlforeveryone.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aegissoft.sqlforeveryone.data.curriculum.DifficultyLevel
import com.aegissoft.sqlforeveryone.data.curriculum.LessonCategory
import com.aegissoft.sqlforeveryone.data.curriculum.LessonItem
import com.aegissoft.sqlforeveryone.data.local.UserSettings
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.components.AnimatedProgressRing
import com.aegissoft.sqlforeveryone.ui.components.AppMotion
import com.aegissoft.sqlforeveryone.ui.components.CustomBrandIcons
import com.aegissoft.sqlforeveryone.ui.components.PrecisionSurfaceCard
import com.aegissoft.sqlforeveryone.ui.components.PressScaleCard
import com.aegissoft.sqlforeveryone.ui.components.SqlCodeCard
import com.aegissoft.sqlforeveryone.ui.components.StaggeredEntrance
import com.aegissoft.sqlforeveryone.ui.components.StatusPill
import com.aegissoft.sqlforeveryone.ui.components.rememberScrollBottomPadding
import com.aegissoft.sqlforeveryone.ui.theme.JetBrainsMonoFamily
import com.aegissoft.sqlforeveryone.ui.theme.LocalReducedMotion
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors

@Composable
fun AcademyScreen(
    lessons: List<LessonItem>,
    completedLessonIds: Set<String>,
    solvedChallengeCount: Int,
    totalChallengeCount: Int,
    activeTableCount: Int,
    selectedCategory: LessonCategory,
    searchQuery: String,
    activeLessonId: String?,
    settings: UserSettings,
    hasFloatingDock: Boolean,
    onSelectCategory: (LessonCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onCloseLesson: () -> Unit,
    onToggleLessonCompleted: (String) -> Unit,
    onTrySqlInStudio: (String) -> Unit,
    onOpenGeneratorTab: () -> Unit,
    onOpenStudioTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val activeLesson = remember(activeLessonId, lessons) {
        lessons.find { it.id == activeLessonId }
    }

    AnimatedContent(
        targetState = activeLesson,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(120)) togetherWith fadeOut(tween(100))
            } else if (targetState != null && initialState == null) {
                (slideInHorizontally(tween(300, easing = AppMotion.SmoothEaseOut)) { it / 5 } +
                    fadeIn(tween(260, easing = AppMotion.SmoothEaseOut))) togetherWith
                    (slideOutHorizontally(tween(220, easing = AppMotion.SmoothEaseOut)) { -it / 8 } +
                        fadeOut(tween(180)))
            } else if (targetState == null && initialState != null) {
                (slideInHorizontally(tween(300, easing = AppMotion.SmoothEaseOut)) { -it / 5 } +
                    fadeIn(tween(260, easing = AppMotion.SmoothEaseOut))) togetherWith
                    (slideOutHorizontally(tween(220, easing = AppMotion.SmoothEaseOut)) { it / 8 } +
                        fadeOut(tween(180)))
            } else {
                val forward = (targetState?.orderNumber ?: 0) >= (initialState?.orderNumber ?: 0)
                (slideInHorizontally(tween(280, easing = AppMotion.SmoothEaseOut)) {
                    if (forward) it / 4 else -it / 4
                } + fadeIn(tween(240, easing = AppMotion.SmoothEaseOut))) togetherWith
                    (slideOutHorizontally(tween(200, easing = AppMotion.SmoothEaseOut)) {
                        if (forward) -it / 6 else it / 6
                    } + fadeOut(tween(160)))
            }
        },
        contentKey = { it?.id ?: "catalog" },
        label = "academy_lesson_transition"
    ) { lesson ->
        if (lesson == null) {
            AcademyCatalogContent(
                lessons = lessons,
                completedLessonIds = completedLessonIds,
                solvedChallengeCount = solvedChallengeCount,
                totalChallengeCount = totalChallengeCount,
                activeTableCount = activeTableCount,
                selectedCategory = selectedCategory,
                searchQuery = searchQuery,
                hapticEnabled = settings.hapticFeedback,
                hasFloatingDock = hasFloatingDock,
                onSelectCategory = onSelectCategory,
                onSearchChange = onSearchChange,
                onOpenLesson = onOpenLesson,
                onOpenGeneratorTab = onOpenGeneratorTab,
                onOpenStudioTab = onOpenStudioTab
            )
        } else {
            val nextLesson = remember(lesson, lessons) {
                lessons.firstOrNull { it.orderNumber == lesson.orderNumber + 1 }
            }
            LessonReaderScreen(
                lesson = lesson,
                isCompleted = lesson.id in completedLessonIds,
                nextLesson = nextLesson,
                settings = settings,
                onBack = onCloseLesson,
                onToggleCompleted = { onToggleLessonCompleted(lesson.id) },
                onTrySql = onTrySqlInStudio,
                onOpenNextLesson = { next -> onOpenLesson(next.id) }
            )
        }
    }
}

@Composable
private fun AcademyCatalogContent(
    lessons: List<LessonItem>,
    completedLessonIds: Set<String>,
    solvedChallengeCount: Int,
    totalChallengeCount: Int,
    activeTableCount: Int,
    selectedCategory: LessonCategory,
    searchQuery: String,
    hapticEnabled: Boolean,
    hasFloatingDock: Boolean,
    onSelectCategory: (LessonCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenGeneratorTab: () -> Unit,
    onOpenStudioTab: () -> Unit
) {
    val sqlColors = LocalSqlColors.current
    val listState = rememberLazyListState()
    val bottomPadding = rememberScrollBottomPadding(hasFloatingDock)

    val filteredLessons = remember(lessons, selectedCategory, searchQuery) {
        lessons.filter { item ->
            val catMatch = selectedCategory == LessonCategory.ALL || item.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q)
            catMatch && queryMatch
        }
    }

    val progressFraction = if (lessons.isEmpty()) 0f else completedLessonIds.size.toFloat() / lessons.size
    val animatedPercent by animateIntAsState(
        targetValue = (progressFraction * 100).toInt(),
        animationSpec = tween(600, easing = AppMotion.SmoothEaseOut),
        label = "academy_progress_pct"
    )

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("academy_lesson_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "hero_banner") {
            StaggeredEntrance(index = 0) {
                PrecisionSurfaceCard(
                    shape = RoundedCornerShape(20.dp),
                    showDotGrid = true,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = CustomBrandIcons.DatabaseLayers,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "SQLforEveryone",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = strings.academyEyebrow,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = strings.academySubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            AnimatedProgressRing(
                                progress = progressFraction,
                                size = 70.dp,
                                strokeWidth = 5.5.dp
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "%$animatedPercent",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = "${completedLessonIds.size}/${lessons.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricTile(
                                label = strings.academyActiveTables,
                                value = activeTableCount.toString(),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            MetricTile(
                                label = strings.academyChallenges,
                                value = "$solvedChallengeCount/$totalChallengeCount",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            MetricTile(
                                label = strings.academyEngine,
                                value = "SQLite",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenGeneratorTab,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quick_open_generator")
                            ) {
                                Icon(
                                    imageVector = CustomBrandIcons.DockGenerator,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = strings.academyQuickGenerator,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenStudioTab,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, sqlColors.strongBorder),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quick_open_studio")
                            ) {
                                Icon(
                                    imageVector = CustomBrandIcons.DockTerminal,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = strings.academyQuickEditor,
                                    style = MaterialTheme.typography.labelLarge,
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

        item(key = "search_bar") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = strings.academySearchPlaceholder,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = strings.academySearchPlaceholder,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.academyClearSearch
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = sqlColors.hairlineBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("academy_search_input")
            )
        }

        item(key = "category_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(LessonCategory.entries) { category ->
                    val selected = category == selectedCategory
                    val bg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                        label = "cat_bg"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                        label = "cat_fg"
                    )
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = bg,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else sqlColors.hairlineBorder
                        ),
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { onSelectCategory(category) }
                            .testTag("category_chip_${category.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = category.displayName(strings),
                                style = MaterialTheme.typography.labelLarge,
                                color = fg,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        item(key = "section_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.academyCurriculumModules,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.academyLessonCount(filteredLessons.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (filteredLessons.isEmpty()) {
            item(key = "empty_search") {
                PrecisionSurfaceCard(shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = strings.academyNoMatch,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = strings.academyNoMatchHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                items = filteredLessons,
                key = { _, item -> item.id }
            ) { index, lesson ->
                val isCompleted = lesson.id in completedLessonIds
                StaggeredEntrance(index = index + 1) {
                    LessonCard(
                        lesson = lesson,
                        isCompleted = isCompleted,
                        hapticEnabled = hapticEnabled,
                        onClick = { onOpenLesson(lesson.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val sqlColors = LocalSqlColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, sqlColors.hairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonCard(
    lesson: LessonItem,
    isCompleted: Boolean,
    hapticEnabled: Boolean,
    onClick: () -> Unit
) {
    val sqlColors = LocalSqlColors.current
    val (diffBg, diffFg) = when (lesson.difficulty) {
        DifficultyLevel.KOLAY -> sqlColors.successContainer to sqlColors.success
        DifficultyLevel.ORTA -> sqlColors.warningContainer to sqlColors.warning
        DifficultyLevel.ZOR -> sqlColors.infoContainer to sqlColors.info
    }

    PressScaleCard(
        onClick = onClick,
        hapticEnabled = hapticEnabled,
        borderColor = if (isCompleted) sqlColors.success.copy(alpha = 0.45f) else sqlColors.hairlineBorder,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_card_${lesson.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isCompleted) sqlColors.successContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(
                    1.dp,
                    if (isCompleted) sqlColors.success.copy(alpha = 0.5f) else sqlColors.hairlineBorder
                ),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = strings.academyCompleted,
                            tint = sqlColors.success,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = lesson.orderNumber.toString().padStart(2, '0'),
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
                        text = lesson.category.displayName(strings),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatusPill(
                        text = lesson.difficulty.label(strings),
                        containerColor = diffBg,
                        contentColor = diffFg
                    )
                }
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = lesson.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = strings.academyReadMinutes(lesson.readMinutes),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = strings.academyLiveExamples(lesson.examples.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = strings.academyOpenLesson,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun LessonReaderScreen(
    lesson: LessonItem,
    isCompleted: Boolean,
    nextLesson: LessonItem?,
    settings: UserSettings,
    onBack: () -> Unit,
    onToggleCompleted: () -> Unit,
    onTrySql: (String) -> Unit,
    onOpenNextLesson: (LessonItem) -> Unit
) {
    BackHandler(onBack = onBack)
    val sqlColors = LocalSqlColors.current
    val listState = rememberLazyListState()
    val bottomPadding = rememberScrollBottomPadding(hasFloatingDock = false)

    LaunchedEffect(lesson.id) {
        listState.scrollToItem(0)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("lesson_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.academyBackToCurriculum
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                    Text(
                        text = strings.academyLessonCounter(lesson.orderNumber.toString().padStart(2, '0'), lesson.category.displayName(strings)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onToggleCompleted,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("lesson_complete_toggle")
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = if (isCompleted) strings.academyCompleted else strings.academyMarkCompleted,
                        tint = if (isCompleted) sqlColors.success else MaterialTheme.colorScheme.onSurfaceVariant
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "lesson_header_${lesson.id}") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                            text = lesson.difficulty.label(strings),
                            containerColor = sqlColors.warningContainer,
                            contentColor = sqlColors.warning
                        )
                        StatusPill(
                            text = strings.academyReadingTime(lesson.readMinutes),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = lesson.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            itemsIndexed(lesson.sections, key = { idx, _ -> "sec_${lesson.id}_$idx" }) { _, section ->
                PrecisionSurfaceCard(shape = RoundedCornerShape(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = section.heading,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = section.body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (section.syntaxBlock != null) {
                            SqlCodeCard(
                                sql = section.syntaxBlock,
                                title = strings.academySyntaxPattern,
                                syntaxHighlighting = settings.syntaxHighlighting,
                                showLineNumbers = false,
                                fontSizeSp = settings.editorFontSizeSp
                            )
                        }
                        if (section.keyPoints.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                section.keyPoints.forEach { point ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 7.dp)
                                                .size(5.5.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                        Text(
                                            text = point,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "examples_title_${lesson.id}") {
                Text(
                    text = strings.academyWorkedExamples,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            itemsIndexed(lesson.examples, key = { idx, _ -> "ex_${lesson.id}_$idx" }) { _, example ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = example.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = example.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SqlCodeCard(
                        sql = example.sql,
                        title = example.title,
                        syntaxHighlighting = settings.syntaxHighlighting,
                        showLineNumbers = settings.showLineNumbers,
                        fontSizeSp = settings.editorFontSizeSp,
                        onTryInStudio = { onTrySql(example.sql) }
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = sqlColors.infoContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, sqlColors.info.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${strings.academyExpectedOutput}: ${example.expectedSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item(key = "pro_tip_${lesson.id}") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = sqlColors.warningContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.academyEngineeringTip,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = lesson.proTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item(key = "lesson_footer_${lesson.id}") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleCompleted,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isCompleted) sqlColors.success else sqlColors.strongBorder
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lesson_mark_done_button")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (isCompleted) sqlColors.success else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isCompleted) strings.academyCompleted else strings.academyMarkCompleted,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (nextLesson != null) {
                        Button(
                            onClick = { onOpenNextLesson(nextLesson) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("lesson_next_button")
                        ) {
                            Text(
                                text = strings.academyNextLesson,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
