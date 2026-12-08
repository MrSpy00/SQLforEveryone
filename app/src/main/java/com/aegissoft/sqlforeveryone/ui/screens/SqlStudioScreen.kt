package com.aegissoft.sqlforeveryone.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aegissoft.sqlforeveryone.data.local.QueryHistoryEntity
import com.aegissoft.sqlforeveryone.data.local.UserSettings
import com.aegissoft.sqlforeveryone.engine.SqlExecutionResult
import com.aegissoft.sqlforeveryone.engine.TableSchemaInfo
import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.components.AppMotion
import com.aegissoft.sqlforeveryone.ui.components.PrecisionSurfaceCard
import com.aegissoft.sqlforeveryone.ui.components.PulsingStatusDot
import com.aegissoft.sqlforeveryone.ui.components.SqlCodeEditorBox
import com.aegissoft.sqlforeveryone.ui.components.SqlDataTable
import com.aegissoft.sqlforeveryone.ui.components.StatusPill
import com.aegissoft.sqlforeveryone.ui.components.rememberScrollBottomPadding
import com.aegissoft.sqlforeveryone.ui.theme.JetBrainsMonoFamily
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors
import com.aegissoft.sqlforeveryone.viewmodel.StudioUiState

private val SAFE_IDENTIFIER_REGEX = Regex("^[a-zA-Z_][a-zA-Z0-9_]*$")

private fun formatSqlIdentifier(name: String): String =
    if (SAFE_IDENTIFIER_REGEX.matches(name)) name else "\"${name.replace("\"", "\"\"")}\""

private fun quickSampleQueries(strings: AppStrings): List<Pair<String, String>> = listOf(
    strings.studioSampleStudents to "SELECT ad_soyad, bolum, not_ortalamasi\nFROM ogrenciler\nORDER BY not_ortalamasi DESC;",
    strings.studioSampleJoinReport to "SELECT o.ad_soyad, d.ders_adi, k.vize, k.final_notu, k.harf_notu\nFROM kayitlar k\nINNER JOIN ogrenciler o ON k.ogrenci_id = o.id\nINNER JOIN dersler d ON k.ders_id = d.id\nORDER BY k.final_notu DESC;",
    strings.studioSampleDepartment to "SELECT bolum, COUNT(*) AS ogrenci_sayisi, ROUND(AVG(not_ortalamasi), 2) AS ort\nFROM ogrenciler\nGROUP BY bolum\nORDER BY ort DESC;",
    strings.studioSampleProducts to "SELECT urun_adi, kategori, fiyat, stok_adedi\nFROM urunler\nWHERE stok_adedi > 15\nORDER BY fiyat DESC;"
)

@Composable
fun SqlStudioScreen(
    state: StudioUiState,
    queryHistory: List<QueryHistoryEntity>,
    settings: UserSettings,
    hasFloatingDock: Boolean,
    onSqlChange: (TextFieldValue) -> Unit,
    onSetSqlText: (String) -> Unit,
    onAppendToken: (String) -> Unit,
    onExecute: () -> Unit,
    onConfirmDangerousQuery: () -> Unit,
    onDismissConfirmation: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sqlColors = LocalSqlColors.current
    val sampleQueries = quickSampleQueries(strings)
    val listState = rememberLazyListState()
    val bottomPadding = rememberScrollBottomPadding(hasFloatingDock)
    var showSchemaDrawer by remember { mutableStateOf(false) }
    var showHistoryDrawer by remember { mutableStateOf(false) }

    LaunchedEffect(state.executionResult) {
        if (state.executionResult != null) {
            val info = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "execution_output" }
            val viewportEnd = listState.layoutInfo.viewportEndOffset
            if (info == null || info.offset > viewportEnd - 220) {
                listState.animateScrollToItem(index = 5)
            }
        }
    }

    BackHandler(enabled = showSchemaDrawer || showHistoryDrawer) {
        showSchemaDrawer = false
        showHistoryDrawer = false
    }

    if (state.pendingConfirmationWarning != null) {
        AlertDialog(
            onDismissRequest = onDismissConfirmation,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text(strings.studioSecurityTitle) },
            text = { Text(state.pendingConfirmationWarning) },
            confirmButton = {
                Button(
                    onClick = onConfirmDangerousQuery,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(strings.studioRunAnyway, maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissConfirmation) {
                    Text(strings.studioCancel, maxLines = 1, softWrap = false)
                }
            }
        )
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("sql_studio_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "studio_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PulsingStatusDot(color = sqlColors.success)
                        Text(
                            text = strings.studioTableCount(state.tables.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = sqlColors.success,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = strings.studioHeadline,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = if (showSchemaDrawer) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (showSchemaDrawer) MaterialTheme.colorScheme.primary else sqlColors.hairlineBorder
                        )
                    ) {
                        IconButton(
                            onClick = {
                                showSchemaDrawer = !showSchemaDrawer
                                if (showSchemaDrawer) showHistoryDrawer = false
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("studio_schema_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schema,
                                contentDescription = strings.studioSchemaExplorer,
                                tint = if (showSchemaDrawer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = if (showHistoryDrawer) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (showHistoryDrawer) MaterialTheme.colorScheme.primary else sqlColors.hairlineBorder
                        )
                    ) {
                        IconButton(
                            onClick = {
                                showHistoryDrawer = !showHistoryDrawer
                                if (showHistoryDrawer) showSchemaDrawer = false
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("studio_history_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = strings.studioQueryHistory,
                                tint = if (showHistoryDrawer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item(key = "schema_drawer") {
            AnimatedVisibility(
                visible = showSchemaDrawer,
                enter = expandVertically(tween(260, easing = AppMotion.SmoothEaseOut)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200, easing = AppMotion.SmoothEaseOut)) + fadeOut(tween(150))
            ) {
                SchemaExplorerCard(
                    tables = state.tables,
                    onSelectTable = { tableName ->
                        onSetSqlText("SELECT * FROM ${formatSqlIdentifier(tableName)} LIMIT 30;")
                        showSchemaDrawer = false
                        onExecute()
                    },
                    onTapColumn = { colName -> onAppendToken(formatSqlIdentifier(colName)) }
                )
            }
        }

        item(key = "history_drawer") {
            AnimatedVisibility(
                visible = showHistoryDrawer,
                enter = expandVertically(tween(260, easing = AppMotion.SmoothEaseOut)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200, easing = AppMotion.SmoothEaseOut)) + fadeOut(tween(150))
            ) {
                PrecisionSurfaceCard(shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.studioRecentQueries,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (queryHistory.isNotEmpty()) {
                                TextButton(onClick = onClearHistory) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteSweep,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.studioClear, maxLines = 1, softWrap = false)
                                }
                            }
                        }

                        if (queryHistory.isEmpty()) {
                            Text(
                                text = strings.studioNoHistory,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 260.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                queryHistory.forEach { entry ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                onSetSqlText(entry.sqlText)
                                                showHistoryDrawer = false
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = entry.sqlText.replace("\n", " "),
                                                    fontFamily = JetBrainsMonoFamily,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = entry.summary,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (entry.succeeded) sqlColors.success else MaterialTheme.colorScheme.error,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (entry.executionMs > 0) {
                                                        Spacer(Modifier.width(8.dp))
                                                        Text(
                                                            text = "${entry.executionMs} ms",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    onSetSqlText(entry.sqlText)
                                                    showHistoryDrawer = false
                                                    onExecute()
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.PlayArrow,
                                                    contentDescription = strings.studioRunQuery,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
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

        item(key = "sample_presets") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sampleQueries) { (label, sql) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSetSqlText(sql) }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        item(key = "sql_editor_box") {
            SqlCodeEditorBox(
                value = state.sqlValue,
                onValueChange = onSqlChange,
                onInsertToken = onAppendToken,
                title = "query.sql",
                placeholder = strings.studioPlaceholder,
                fontSizeSp = settings.editorFontSizeSp,
                syntaxHighlighting = settings.syntaxHighlighting,
                showLineNumbers = settings.showLineNumbers,
                inputTestTag = "studio_sql_input",
                showSafeBadge = settings.safeQueryGuard,
                onClear = { onSetSqlText("") },
                clearTestTag = "studio_clear_sql_btn",
                minEditorHeight = 108.dp
            )
        }

        item(key = "run_cta") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onExecute,
                    enabled = !state.isExecuting,
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("studio_run_button")
                ) {
                    if (state.isExecuting) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(strings.studioRunning, maxLines = 1, softWrap = false)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.studioRunQuery,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showSchemaDrawer = !showSchemaDrawer },
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, sqlColors.strongBorder),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schema,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.studioTablesButton, maxLines = 1, softWrap = false)
                }
            }
        }

        item(key = "execution_output") {
            AnimatedContent(
                targetState = state.executionResult,
                transitionSpec = {
                    fadeIn(tween(220, easing = AppMotion.SmoothEaseOut)) togetherWith fadeOut(tween(150))
                },
                label = "studio_result_transition"
            ) { result ->
                when (result) {
                    null -> {
                        PrecisionSurfaceCard(shape = RoundedCornerShape(14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.studioResultReady,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = strings.studioResultReadyBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    is SqlExecutionResult.QueryResult -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.testTag("studio_query_result_table")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = sqlColors.success,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = strings.studioRowsColumns(result.totalReturnedRows, result.columns.size),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                StatusPill(
                                    text = "${result.executionTimeMs} ms",
                                    containerColor = sqlColors.successContainer,
                                    contentColor = sqlColors.success
                                )
                            }

                            if (result.isTruncated) {
                                Text(
                                    text = strings.studioRowLimitTruncated(result.rows.size),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sqlColors.warning
                                )
                            }

                            SqlDataTable(
                                columns = result.columns,
                                rows = result.rows,
                                maxVisibleRows = settings.maxResultRows
                            )
                        }
                    }

                    is SqlExecutionResult.CommandResult -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = sqlColors.successContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, sqlColors.success.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = sqlColors.success
                                    )
                                    Text(
                                        text = result.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                StatusPill(
                                    text = "${result.executionTimeMs} ms",
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = sqlColors.success
                                )
                            }
                        }
                    }

                    is SqlExecutionResult.ErrorResult -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = result.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(
                                    text = result.detail,
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                if (result.hint != null) {
                                    Text(
                                        text = strings.studioSuggestion(result.hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    is SqlExecutionResult.ConfirmationRequired -> Unit
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SchemaExplorerCard(
    tables: List<TableSchemaInfo>,
    onSelectTable: (String) -> Unit,
    onTapColumn: (String) -> Unit
) {
    val sqlColors = LocalSqlColors.current
    PrecisionSurfaceCard(shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = strings.studioActiveSchemas,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = strings.studioActiveSchemasHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            tables.forEach { table ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectTable(table.name) },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            ) {
                                Text(
                                    text = table.name,
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StatusPill(
                                    text = if (table.isBuiltIn) strings.studioBuiltin else strings.studioGenerated,
                                    containerColor = if (table.isBuiltIn) sqlColors.infoContainer else sqlColors.warningContainer,
                                    contentColor = if (table.isBuiltIn) sqlColors.info else sqlColors.warning
                                )
                            }
                            Text(
                                text = strings.studioTableRowCount(table.rowCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            table.columns.forEach { col ->
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .clickable { onTapColumn(col.name) }
                                ) {
                                    Text(
                                        text = if (col.isPrimaryKey) "${col.name} [PK]" else "${col.name}:${col.type}",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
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
