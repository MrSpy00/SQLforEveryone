package com.aegissoft.sqlforeveryone.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aegissoft.sqlforeveryone.BuildConfig
import com.aegissoft.sqlforeveryone.data.local.ThemeMode
import com.aegissoft.sqlforeveryone.data.local.UserSettings
import com.aegissoft.sqlforeveryone.engine.SqlSecurityGuard
import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.Language
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.components.AppMotion
import com.aegissoft.sqlforeveryone.ui.components.CustomBrandIcons
import com.aegissoft.sqlforeveryone.ui.components.PrecisionSurfaceCard
import com.aegissoft.sqlforeveryone.ui.components.PressScaleCard
import com.aegissoft.sqlforeveryone.ui.components.StaggeredEntrance
import com.aegissoft.sqlforeveryone.ui.components.StatusPill
import com.aegissoft.sqlforeveryone.ui.components.highlightSql
import com.aegissoft.sqlforeveryone.ui.components.rememberScrollBottomPadding
import com.aegissoft.sqlforeveryone.ui.theme.JetBrainsMonoFamily
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors
import kotlin.math.roundToInt

private const val AEGISSOFT_URL = "https://aegissoft.com.tr/"
private const val GITHUB_URL = "https://github.com/MrSpy00"
private val ROW_CAP_OPTIONS = listOf(50, 100, 200, 500)

@Composable
fun SettingsScreen(
    settings: UserSettings,
    hasFloatingDock: Boolean,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    solvedChallengesCount: Int,
    totalChallengesCount: Int,
    generatedTablesCount: Int,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (Language) -> Unit,
    onEditorFontSizeChange: (Int) -> Unit,
    onSyntaxHighlightChange: (Boolean) -> Unit,
    onLineNumbersChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onHapticFeedbackChange: (Boolean) -> Unit,
    onMaxResultRowsChange: (Int) -> Unit,
    onSafeQueryGuardChange: (Boolean) -> Unit,
    onResetSandbox: () -> Unit,
    onResetProgress: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSliderDragStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sqlColors = LocalSqlColors.current
    val listState = rememberLazyListState()
    val bottomPadding = rememberScrollBottomPadding(hasFloatingDock)
    val noBrowserMessage = strings.settingsNoBrowser
    var showResetSandboxDialog by remember { mutableStateOf(false) }
    var showResetProgressDialog by remember { mutableStateOf(false) }

    val sliderInteraction = remember { MutableInteractionSource() }
    val isSliderDragging by sliderInteraction.collectIsDraggedAsState()
    LaunchedEffect(isSliderDragging) {
        onSliderDragStateChange(isSliderDragging)
    }
    DisposableEffect(Unit) {
        onDispose { onSliderDragStateChange(false) }
    }

    var localFontSize by remember { mutableFloatStateOf(settings.editorFontSizeSp.toFloat()) }
    LaunchedEffect(settings.editorFontSizeSp) {
        if (!isSliderDragging) {
            localFontSize = settings.editorFontSizeSp.toFloat()
        }
    }

    if (showResetSandboxDialog) {
        AlertDialog(
            onDismissRequest = { showResetSandboxDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text(strings.settingsSandboxResetTitle) },
            text = {
                Text(strings.settingsSandboxResetBody)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetSandboxDialog = false
                        onResetSandbox()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(strings.settingsReset, maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetSandboxDialog = false }) {
                    Text(strings.commonCancel, maxLines = 1, softWrap = false)
                }
            }
        )
    }

    if (showResetProgressDialog) {
        AlertDialog(
            onDismissRequest = { showResetProgressDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text(strings.settingsProgressResetTitle) },
            text = {
                Text(strings.settingsProgressResetBody)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetProgressDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(strings.settingsDeleteProgress, maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetProgressDialog = false }) {
                    Text(strings.commonCancel, maxLines = 1, softWrap = false)
                }
            }
        )
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "settings_header") {
            StaggeredEntrance(index = 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = CustomBrandIcons.DockSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.settingsEyebrow,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        item(key = "theme_section") {
            StaggeredEntrance(index = 1) {
                SettingsCard(
                    title = strings.settingsAppearance,
                    icon = Icons.Filled.Palette
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            val borderColor by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else sqlColors.hairlineBorder,
                                animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                                label = "theme_border"
                            )
                            val bg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                                label = "theme_bg"
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onThemeModeChange(mode) }
                                    .testTag("theme_option_${mode.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(
                                            text = themeLabel(mode, strings),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = themeDescription(mode, strings),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (selected) {
                                        StatusPill(
                                            text = strings.settingsActive,
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "language_section") {
            StaggeredEntrance(index = 2) {
                SettingsCard(
                    title = strings.settingsLanguage,
                    icon = Icons.Filled.Language
                ) {
                    Text(
                        text = strings.settingsLanguageDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Language.entries.forEach { language ->
                            val selected = settings.language == language
                            val borderColor by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else sqlColors.hairlineBorder,
                                animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                                label = "lang_border"
                            )
                            val bg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                                label = "lang_bg"
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onLanguageChange(language) }
                                    .testTag("language_option_${language.code}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = if (language == Language.TURKISH) strings.settingsTurkish else strings.settingsEnglish,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "editor_section") {
            StaggeredEntrance(index = 3) {
                SettingsCard(
                    title = strings.settingsEditorSection,
                    icon = Icons.Filled.Code
                ) {
                    val previewFontSp = localFontSize.roundToInt().coerceIn(12, 20)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.settingsEditorFontSize,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                StatusPill(
                                    text = "$previewFontSp sp",
                                    containerColor = sqlColors.warningContainer,
                                    contentColor = sqlColors.warning
                                )
                            }
                            Slider(
                                value = localFontSize,
                                onValueChange = { localFontSize = it },
                                onValueChangeFinished = {
                                    val snapped = localFontSize.roundToInt().coerceIn(12, 20)
                                    localFontSize = snapped.toFloat()
                                    onEditorFontSizeChange(snapped)
                                },
                                valueRange = 12f..20f,
                                steps = 7,
                                interactionSource = sliderInteraction,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("settings_font_slider")
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = sqlColors.codeBackground,
                                border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = highlightSql(
                                        "SELECT ad_soyad, not_ortalamasi FROM ogrenciler WHERE sinif >= 2;",
                                        sqlColors,
                                        settings.syntaxHighlighting
                                    ),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = previewFontSp.sp,
                                    lineHeight = (previewFontSp + 6).sp,
                                    color = sqlColors.syntaxDefault,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = sqlColors.hairlineBorder)

                        SettingToggleRow(
                            title = strings.settingsSyntaxHighlight,
                            subtitle = strings.settingsSyntaxHighlightDesc,
                            checked = settings.syntaxHighlighting,
                            onCheckedChange = onSyntaxHighlightChange,
                            testTag = "toggle_syntax_highlight"
                        )

                        HorizontalDivider(color = sqlColors.hairlineBorder)

                        SettingToggleRow(
                            title = strings.settingsLineNumbers,
                            subtitle = strings.settingsLineNumbersDesc,
                            checked = settings.showLineNumbers,
                            onCheckedChange = onLineNumbersChange,
                            testTag = "toggle_line_numbers"
                        )

                        HorizontalDivider(color = sqlColors.hairlineBorder)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.settingsMaxRows,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = strings.settingsMaxRowsDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ROW_CAP_OPTIONS.forEach { cap ->
                                    val selected = settings.maxResultRows == cap
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else sqlColors.hairlineBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onMaxResultRowsChange(cap) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$cap",
                                                fontFamily = JetBrainsMonoFamily,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                softWrap = false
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

        item(key = "motion_section") {
            StaggeredEntrance(index = 4) {
                SettingsCard(
                    title = strings.settingsMotion,
                    icon = Icons.Filled.Animation
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingToggleRow(
                            title = strings.settingsReducedMotion,
                            subtitle = strings.settingsReducedMotionDesc,
                            checked = settings.reducedMotion,
                            onCheckedChange = onReducedMotionChange,
                            testTag = "toggle_reduced_motion"
                        )
                        HorizontalDivider(color = sqlColors.hairlineBorder)
                        SettingToggleRow(
                            title = strings.settingsHaptics,
                            subtitle = strings.settingsHapticsDesc,
                            checked = settings.hapticFeedback,
                            onCheckedChange = onHapticFeedbackChange,
                            testTag = "toggle_haptics"
                        )
                    }
                }
            }
        }

        item(key = "security_section") {
            StaggeredEntrance(index = 5) {
                SettingsCard(
                    title = strings.settingsSecurity,
                    icon = Icons.Filled.Security
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingToggleRow(
                            title = strings.settingsSafeGuard,
                            subtitle = strings.settingsSafeGuardDesc,
                            checked = settings.safeQueryGuard,
                            onCheckedChange = onSafeQueryGuardChange,
                            testTag = "toggle_safe_guard"
                        )

                        HorizontalDivider(color = sqlColors.hairlineBorder)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showResetSandboxDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, sqlColors.strongBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reset_sandbox_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.settingsResetSandbox,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { showResetProgressDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reset_progress_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteForever,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.settingsResetProgress,
                                    color = MaterialTheme.colorScheme.error,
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

        item(key = "about_section") {
            StaggeredEntrance(index = 6) {
                PrecisionSurfaceCard(
                    shape = RoundedCornerShape(20.dp),
                    showDotGrid = true,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_project_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, sqlColors.strongBorder),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = CustomBrandIcons.DatabaseLayers,
                                        contentDescription = strings.settingsAppIconDescription,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "SQLforEveryone",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${strings.settingsTagline} • v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AboutStatBox(
                                value = "$completedLessonsCount/$totalLessonsCount",
                                label = strings.settingsStatLessons,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            AboutStatBox(
                                value = "$solvedChallengesCount/$totalChallengesCount",
                                label = strings.settingsStatChallenges,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            AboutStatBox(
                                value = generatedTablesCount.toString(),
                                label = strings.settingsStatGenerated,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = strings.settingsProjectInfo,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InfoKeyValueRow(label = strings.settingsProjectName, value = "SQLforEveryone")
                                HorizontalDivider(color = sqlColors.hairlineBorder.copy(alpha = 0.6f))
                                InfoKeyValueRow(label = strings.settingsVersion, value = BuildConfig.VERSION_NAME, monospace = true)
                                HorizontalDivider(color = sqlColors.hairlineBorder.copy(alpha = 0.6f))
                                InfoKeyValueRow(label = strings.settingsDatabase, value = strings.settingsDatabaseValue, monospace = true)
                                HorizontalDivider(color = sqlColors.hairlineBorder.copy(alpha = 0.6f))
                                InfoKeyValueRow(label = strings.settingsDeveloper, value = "aegisSoft")
                            }
                        }

                        Text(
                            text = strings.settingsDeveloperLinks,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        ExternalLinkCard(
                            title = "aegisSoft",
                            subtitle = strings.settingsWebsiteSubtitle,
                            icon = CustomBrandIcons.aegisSoftShield,
                            hapticEnabled = settings.hapticFeedback,
                            testTag = "link_aegissoft_card",
                            onClick = {
                                val opened = SqlSecurityGuard.openVerifiedExternalUrl(context, AEGISSOFT_URL)
                                if (!opened) {
                                    onShowMessage(noBrowserMessage)
                                }
                            }
                        )

                        ExternalLinkCard(
                            title = "GitHub — MrSpy00",
                            subtitle = strings.settingsGithubSubtitle,
                            icon = CustomBrandIcons.GitHubMark,
                            hapticEnabled = settings.hapticFeedback,
                            testTag = "link_github_card",
                            onClick = {
                                val opened = SqlSecurityGuard.openVerifiedExternalUrl(context, GITHUB_URL)
                                if (!opened) {
                                    onShowMessage(noBrowserMessage)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val sqlColors = LocalSqlColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, sqlColors.hairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    PrecisionSurfaceCard(shape = RoundedCornerShape(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun InfoKeyValueRow(
    label: String,
    value: String,
    monospace: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = if (monospace) JetBrainsMonoFamily else MaterialTheme.typography.titleSmall.fontFamily,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ExternalLinkCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    hapticEnabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val sqlColors = LocalSqlColors.current
    PressScaleCard(
        onClick = onClick,
        hapticEnabled = hapticEnabled,
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        borderColor = sqlColors.hairlineBorder,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(13.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = strings.settingsOpenLink(title),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

private fun themeLabel(mode: ThemeMode, strings: AppStrings): String = when (mode) {
    ThemeMode.DARK_IDE -> strings.themeDarkLabel
    ThemeMode.LIGHT_STUDIO -> strings.themeLightLabel
    ThemeMode.SYSTEM -> strings.themeSystemLabel
}

private fun themeDescription(mode: ThemeMode, strings: AppStrings): String = when (mode) {
    ThemeMode.DARK_IDE -> strings.themeDarkDesc
    ThemeMode.LIGHT_STUDIO -> strings.themeLightDesc
    ThemeMode.SYSTEM -> strings.themeSystemDesc
}
