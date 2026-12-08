package com.aegissoft.sqlforeveryone.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aegissoft.sqlforeveryone.data.local.GeneratedDatabaseEntity
import com.aegissoft.sqlforeveryone.data.local.UserSettings
import com.aegissoft.sqlforeveryone.engine.GeneratorDomain
import com.aegissoft.sqlforeveryone.engine.SqlColumnType
import com.aegissoft.sqlforeveryone.engine.SqlSecurityGuard
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.components.AppMotion
import com.aegissoft.sqlforeveryone.ui.components.CustomBrandIcons
import com.aegissoft.sqlforeveryone.ui.components.PrecisionSurfaceCard
import com.aegissoft.sqlforeveryone.ui.components.SqlCodeCard
import com.aegissoft.sqlforeveryone.ui.components.SqlDataTable
import com.aegissoft.sqlforeveryone.ui.components.StaggeredEntrance
import com.aegissoft.sqlforeveryone.ui.components.StatusPill
import com.aegissoft.sqlforeveryone.ui.components.rememberScrollBottomPadding
import com.aegissoft.sqlforeveryone.ui.theme.JetBrainsMonoFamily
import com.aegissoft.sqlforeveryone.ui.theme.LocalReducedMotion
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors
import com.aegissoft.sqlforeveryone.viewmodel.GeneratorUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutoDbGeneratorScreen(
    state: GeneratorUiState,
    savedDatabases: List<GeneratedDatabaseEntity>,
    settings: UserSettings,
    hasFloatingDock: Boolean,
    onSelectDomain: (GeneratorDomain) -> Unit,
    onTableNameChange: (String) -> Unit,
    onSanitizeTableName: () -> Unit,
    onNumericCountChange: (Int) -> Unit,
    onTextCountChange: (Int) -> Unit,
    onRowCountChange: (Int) -> Unit,
    onColumnNameChange: (Int, String) -> Unit,
    onToggleNumericType: (Int) -> Unit,
    onGenerateClick: () -> Unit,
    onQueryInStudio: (String) -> Unit,
    onDeleteDatabase: (String) -> Unit,
    onSliderDragStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sqlColors = LocalSqlColors.current
    val reducedMotion = LocalReducedMotion.current
    val listState = rememberLazyListState()
    val bottomPadding = rememberScrollBottomPadding(hasFloatingDock)
    var showColumnEditor by remember { mutableStateOf(false) }
    var resultPreviewTab by remember { mutableIntStateOf(0) }

    BackHandler(enabled = showColumnEditor) {
        showColumnEditor = false
    }

    val sliderInteraction = remember { MutableInteractionSource() }
    val isSliderDragging by sliderInteraction.collectIsDraggedAsState()
    LaunchedEffect(isSliderDragging) {
        onSliderDragStateChange(isSliderDragging)
    }
    DisposableEffect(Unit) {
        onDispose { onSliderDragStateChange(false) }
    }

    var sliderRawValue by remember { mutableFloatStateOf(state.rowCount.toFloat()) }
    LaunchedEffect(state.rowCount) {
        if (!isSliderDragging) {
            sliderRawValue = state.rowCount.toFloat()
        }
    }

    val tableNameError = remember(state.tableName) {
        val trimmed = state.tableName.trim()
        if (trimmed.isEmpty()) null else SqlSecurityGuard.validateIdentifier(trimmed)
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("auto_db_generator_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "gen_header") {
            StaggeredEntrance(index = 0) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = CustomBrandIcons.DockGenerator,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.generatorEyebrow,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = strings.generatorTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = strings.generatorSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "domain_selector") {
            StaggeredEntrance(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.generatorDomainTemplate,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GeneratorDomain.entries) { domain ->
                            val selected = domain == state.domain
                            val bg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                                label = "domain_bg"
                            )
                            val fg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                                label = "domain_fg"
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
                                    .clickable { onSelectDomain(domain) }
                                    .testTag("domain_chip_${domain.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = domain.displayName(strings),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = fg,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = state.domain.description(strings),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "field_counters") {
            StaggeredEntrance(index = 2) {
                PrecisionSurfaceCard(
                    shape = RoundedCornerShape(18.dp),
                    showDotGrid = true,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = state.tableName,
                                onValueChange = onTableNameChange,
                                label = { Text(strings.generatorTableNameLabel) },
                                placeholder = { Text(strings.generatorTablePlaceholder) },
                                singleLine = true,
                                isError = tableNameError != null,
                                trailingIcon = if (tableNameError != null) {
                                    {
                                        IconButton(onClick = onSanitizeTableName) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoFixHigh,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                } else null,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = sqlColors.hairlineBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("generator_table_name_input")
                            )
                            if (tableNameError != null) {
                                val sanitizedPreview = remember(state.tableName, state.domain) {
                                    SqlSecurityGuard.sanitizeToIdentifier(
                                        state.tableName,
                                        state.domain.defaultTablePrefix
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = SqlSecurityGuard.validateIdentifier(state.tableName.trim(), strings).orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(onClick = onSanitizeTableName)
                                    ) {
                                        Text(
                                            text = "→ $sanitizedPreview",
                                            fontFamily = JetBrainsMonoFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FieldStepperCard(
                                title = strings.generatorNumericField,
                                subtitle = "INT / REAL",
                                count = state.numericCount,
                                icon = Icons.Outlined.Numbers,
                                accentColor = MaterialTheme.colorScheme.primary,
                                onDecrement = { onNumericCountChange(state.numericCount - 1) },
                                onIncrement = { onNumericCountChange(state.numericCount + 1) },
                                decrementTag = "numeric_minus_btn",
                                incrementTag = "numeric_plus_btn",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            FieldStepperCard(
                                title = strings.generatorTextField,
                                subtitle = "TEXT",
                                count = state.textCount,
                                icon = Icons.Outlined.TextFields,
                                accentColor = sqlColors.success,
                                onDecrement = { onTextCountChange(state.textCount - 1) },
                                onIncrement = { onTextCountChange(state.textCount + 1) },
                                decrementTag = "text_minus_btn",
                                incrementTag = "text_plus_btn",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.generatorSampleRows,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                StatusPill(
                                    text = strings.generatorRowCountLabel(sliderRawValue.roundToInt()),
                                    containerColor = sqlColors.warningContainer,
                                    contentColor = sqlColors.warning
                                )
                            }
                            Slider(
                                value = sliderRawValue,
                                onValueChange = { raw ->
                                    val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(5, 100)
                                    sliderRawValue = raw
                                    if (snapped != state.rowCount) {
                                        onRowCountChange(snapped)
                                    }
                                },
                                onValueChangeFinished = {
                                    val snapped = ((sliderRawValue / 5f).roundToInt() * 5).coerceIn(5, 100)
                                    sliderRawValue = snapped.toFloat()
                                    onRowCountChange(snapped)
                                },
                                valueRange = 5f..100f,
                                steps = 18,
                                interactionSource = sliderInteraction,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("generator_row_slider")
                            )
                        }
                    }
                }
            }
        }

        item(key = "schema_blueprint") {
            StaggeredEntrance(index = 3) {
                PrecisionSurfaceCard(shape = RoundedCornerShape(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = strings.generatorSchemaPreview,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.generatorSchemaSummary(state.numericCount, state.textCount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            OutlinedButton(
                                onClick = { showColumnEditor = !showColumnEditor },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("toggle_column_editor_btn")
                            ) {
                                Icon(
                                    imageVector = if (showColumnEditor) Icons.Filled.ExpandLess else Icons.Filled.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (showColumnEditor) strings.generatorHide else strings.generatorCustomize,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ColumnBadge(
                                name = "id",
                                typeLabel = "PK",
                                containerColor = sqlColors.infoContainer,
                                accentColor = sqlColors.info,
                                onClick = null
                            )
                            state.columns.forEachIndexed { idx, col ->
                                val isNum = col.type.isNumeric
                                ColumnBadge(
                                    name = col.name,
                                    typeLabel = if (col.type == SqlColumnType.INTEGER) "INT" else col.type.sqlName,
                                    containerColor = if (isNum) sqlColors.warningContainer else sqlColors.successContainer,
                                    accentColor = if (isNum) sqlColors.warning else sqlColors.success,
                                    onClick = if (isNum) {
                                        { onToggleNumericType(idx) }
                                    } else null
                                )
                            }
                        }

                        if (state.numericCount > 0) {
                            Text(
                                text = strings.generatorTypeHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(
                            visible = showColumnEditor && state.columns.isNotEmpty(),
                            enter = expandVertically(tween(240, easing = AppMotion.SmoothEaseOut)) + fadeIn(tween(200)),
                            exit = shrinkVertically(tween(200, easing = AppMotion.SmoothEaseOut)) + fadeOut(tween(150))
                        ) {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.columns.forEachIndexed { idx, col ->
                                    val colError = SqlSecurityGuard.validateIdentifier(col.name) != null
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = col.name,
                                            onValueChange = { onColumnNameChange(idx, it) },
                                            label = { Text(strings.generatorFieldLabel(idx + 1, col.type.sqlName)) },
                                            singleLine = true,
                                            isError = colError,
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = JetBrainsMonoFamily
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (col.type.isNumeric) {
                                            OutlinedButton(
                                                onClick = { onToggleNumericType(idx) },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text(
                                                    text = if (col.type == SqlColumnType.INTEGER) "INT" else "REAL",
                                                    fontFamily = JetBrainsMonoFamily,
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
        }

        if (state.validationError != null) {
            item(key = "gen_error") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = state.validationError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        item(key = "generate_cta") {
            Button(
                onClick = onGenerateClick,
                enabled = !state.isGenerating && (state.numericCount + state.textCount > 0),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("generate_database_button")
            ) {
                if (state.isGenerating) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = strings.generatorCreating,
                        maxLines = 1,
                        softWrap = false
                    )
                } else {
                    Icon(
                        imageVector = CustomBrandIcons.DockGenerator,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.generatorCreateButton(state.rowCount),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        val generated = state.lastResult
        if (generated != null) {
            item(key = "gen_result") {
                PrecisionSurfaceCard(
                    shape = RoundedCornerShape(18.dp),
                    borderColor = sqlColors.success.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generated_result_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = sqlColors.success,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = generated.tableName,
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = strings.generatorResultSummary(generated.numericCount, generated.textCount, generated.rowCount),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            StatusPill(
                                text = "${generated.executionTimeMs} ms",
                                containerColor = sqlColors.successContainer,
                                contentColor = sqlColors.success
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SegmentPill(
                                label = strings.generatorPreviewData,
                                icon = Icons.Filled.TableChart,
                                selected = resultPreviewTab == 0,
                                onClick = { resultPreviewTab = 0 },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            SegmentPill(
                                label = strings.generatorSqlCode,
                                icon = Icons.Filled.Code,
                                selected = resultPreviewTab == 1,
                                onClick = { resultPreviewTab = 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        AnimatedContent(
                            targetState = resultPreviewTab,
                            transitionSpec = {
                                if (reducedMotion) {
                                    fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                                } else {
                                    val forward = targetState > initialState
                                    (slideInHorizontally(tween(240, easing = AppMotion.SmoothEaseOut)) {
                                        if (forward) it / 5 else -it / 5
                                    } + fadeIn(tween(200))) togetherWith
                                        (slideOutHorizontally(tween(180, easing = AppMotion.SmoothEaseOut)) {
                                            if (forward) -it / 6 else it / 6
                                        } + fadeOut(tween(140)))
                                }
                            },
                            label = "gen_preview_tab"
                        ) { tab ->
                            if (tab == 0) {
                                SqlDataTable(
                                    columns = generated.previewHeaders,
                                    rows = generated.previewRows,
                                    maxVisibleRows = 50
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SqlCodeCard(
                                        sql = generated.createTableSql,
                                        title = strings.generatorCreateTableSchema,
                                        syntaxHighlighting = settings.syntaxHighlighting,
                                        showLineNumbers = settings.showLineNumbers,
                                        fontSizeSp = settings.editorFontSizeSp
                                    )
                                    SqlCodeCard(
                                        sql = generated.sampleInsertSql,
                                        title = strings.generatorSampleInserts,
                                        syntaxHighlighting = settings.syntaxHighlighting,
                                        showLineNumbers = false,
                                        fontSizeSp = settings.editorFontSizeSp
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                onQueryInStudio("SELECT * FROM ${generated.tableName}\nORDER BY id ASC\nLIMIT 50;")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("query_generated_table_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.generatorQueryInStudio,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        if (savedDatabases.isNotEmpty()) {
            item(key = "saved_dbs_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.generatedTables,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = strings.generatorTableCount(savedDatabases.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            items(savedDatabases, key = { it.tableName }) { record ->
                PrecisionSurfaceCard(
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = record.tableName,
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.generatorTableSummary(record.numericCount, record.textCount, record.rowCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = {
                                    onQueryInStudio("SELECT * FROM ${record.tableName} LIMIT 50;")
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = strings.generatorQueryTable,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { onDeleteDatabase(record.tableName) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = strings.generatorDeleteTable,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldStepperCard(
    title: String,
    subtitle: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    decrementTag: String,
    incrementTag: String,
    modifier: Modifier = Modifier
) {
    val sqlColors = LocalSqlColors.current
    val animatedCount by animateIntAsState(
        targetValue = count,
        animationSpec = tween(220, easing = AppMotion.SmoothEaseOut),
        label = "stepper_count_$title"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, sqlColors.hairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(17.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = count > 0, onClick = onDecrement)
                        .testTag(decrementTag)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = strings.generatorDecrease(title),
                            tint = if (count > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Text(
                    text = animatedCount.toString(),
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    softWrap = false
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = count < 12, onClick = onIncrement)
                        .testTag(incrementTag)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = strings.generatorIncrease(title),
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnBadge(
    name: String,
    typeLabel: String,
    containerColor: Color,
    accentColor: Color,
    onClick: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
        modifier = if (onClick != null) {
            Modifier
                .clip(RoundedCornerShape(9.dp))
                .clickable(onClick = onClick)
        } else {
            Modifier
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = name,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = typeLabel,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun SegmentPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sqlColors = LocalSqlColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
        label = "seg_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
        label = "seg_fg"
    )

    Surface(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else sqlColors.hairlineBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
