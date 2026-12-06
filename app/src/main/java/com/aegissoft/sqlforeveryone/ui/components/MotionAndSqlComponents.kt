package com.aegissoft.sqlforeveryone.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.theme.JetBrainsMonoFamily
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.theme.LocalReducedMotion
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.theme.SqlStudioColors
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Unified silky motion curves & critically-damped springs across SQLforEveryone.
 */
object AppMotion {
    val SmoothEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val SoftSpringFloat = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 380f
    )
    val SoftSpringDp = spring<Dp>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 380f
    )
    val TactilePressSpring = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = 460f
    )
}

private val SQL_KEYWORDS = setOf(
    "SELECT", "FROM", "WHERE", "AND", "OR", "NOT", "IN", "BETWEEN", "LIKE", "IS", "NULL",
    "ORDER", "BY", "ASC", "DESC", "LIMIT", "OFFSET", "GROUP", "HAVING", "DISTINCT",
    "JOIN", "INNER", "LEFT", "RIGHT", "OUTER", "CROSS", "ON", "AS", "WITH", "UNION", "ALL",
    "CASE", "WHEN", "THEN", "ELSE", "END", "CREATE", "TABLE", "IF", "EXISTS", "ALTER", "ADD",
    "COLUMN", "DROP", "INDEX", "VIEW", "INSERT", "INTO", "VALUES", "UPDATE", "SET", "DELETE",
    "PRIMARY", "KEY", "AUTOINCREMENT", "FOREIGN", "REFERENCES", "UNIQUE", "CHECK", "DEFAULT",
    "CONSTRAINT", "INTEGER", "TEXT", "REAL", "BLOB", "PRAGMA", "EXPLAIN", "QUERY", "PLAN",
    "BEGIN", "COMMIT", "ROLLBACK", "TRANSACTION", "CASCADE"
)

private val SQL_FUNCTIONS = setOf(
    "COUNT", "SUM", "AVG", "MIN", "MAX", "ROUND", "COALESCE", "IFNULL", "LOWER", "UPPER",
    "LENGTH", "SUBSTR", "ABS", "CAST", "DATE", "DATETIME", "TOTAL", "GROUP_CONCAT"
)

fun highlightSql(sql: String, colors: SqlStudioColors, enabled: Boolean = true): AnnotatedString {
    if (!enabled || sql.isEmpty()) return AnnotatedString(sql)
    return buildAnnotatedString {
        append(sql)
        var i = 0
        val n = sql.length
        while (i < n) {
            val c = sql[i]
            when {
                c == '-' && i + 1 < n && sql[i + 1] == '-' -> {
                    val start = i
                    while (i < n && sql[i] != '\n') i++
                    addStyle(SpanStyle(color = colors.syntaxComment), start, i)
                }
                c == '\'' -> {
                    val start = i
                    i++
                    while (i < n) {
                        if (sql[i] == '\'' && i + 1 < n && sql[i + 1] == '\'') {
                            i += 2
                        } else if (sql[i] == '\'') {
                            i++
                            break
                        } else {
                            i++
                        }
                    }
                    addStyle(SpanStyle(color = colors.syntaxString), start, i)
                }
                c.isDigit() -> {
                    val start = i
                    while (i < n && (sql[i].isDigit() || sql[i] == '.')) i++
                    addStyle(SpanStyle(color = colors.syntaxNumber, fontWeight = FontWeight.Medium), start, i)
                }
                c.isLetter() || c == '_' -> {
                    val start = i
                    while (i < n && (sql[i].isLetterOrDigit() || sql[i] == '_')) i++
                    val word = sql.substring(start, i).uppercase(Locale.US)
                    when {
                        word in SQL_FUNCTIONS -> addStyle(
                            SpanStyle(color = colors.syntaxFunction, fontWeight = FontWeight.SemiBold),
                            start,
                            i
                        )
                        word in SQL_KEYWORDS -> addStyle(
                            SpanStyle(color = colors.syntaxKeyword, fontWeight = FontWeight.SemiBold),
                            start,
                            i
                        )
                    }
                }
                else -> i++
            }
        }
    }
}

class SqlSyntaxVisualTransformation(
    private val colors: SqlStudioColors,
    private val enabled: Boolean
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = highlightSql(text.text, colors, enabled),
            offsetMapping = OffsetMapping.Identity
        )
    }
}

/**
 * Architectural precision panel with subtle 1px top specular sheen and optional engineering dot-grid.
 * Replaces cliché diagonal gradients for an authentic native hardware/IDE aesthetic.
 */
@Composable
fun PrecisionSurfaceCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(18.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalSqlColors.current.hairlineBorder,
    showDotGrid: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    val sqlColors = LocalSqlColors.current
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Subtle top specular hairline
                    drawLine(
                        color = sqlColors.specularTop,
                        start = Offset(20f, 1f),
                        end = Offset(size.width - 20f, 1f),
                        strokeWidth = 1.5f
                    )
                    if (showDotGrid) {
                        val step = 22.dp.toPx()
                        var x = step * 0.7f
                        while (x < size.width - 8f) {
                            var y = step * 0.7f
                            while (y < size.height - 8f) {
                                drawCircle(
                                    color = sqlColors.dotGrid,
                                    radius = 1.15.dp.toPx(),
                                    center = Offset(x, y)
                                )
                                y += step
                            }
                            x += step
                        }
                    }
                }
                .padding(contentPadding)
        ) {
            content()
        }
    }
}

/**
 * Soft breathing status indicator dot for live SQLite readiness.
 */
@Composable
fun PulsingStatusDot(
    color: Color,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = if (reducedMotion) 0.25f else 0.12f,
        targetValue = if (reducedMotion) 0.25f else 0.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = AppMotion.SmoothEaseOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Box(
        modifier = modifier.size(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = pulseAlpha))
        )
        Box(
            modifier = Modifier
                .size(6.5.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Silky staggered entrance animation using easeOutQuint deceleration (no jitter or overshoot).
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    var visible by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            delay((index.coerceAtMost(7) * 28L))
            visible = true
        } else {
            visible = true
        }
    }

    if (reducedMotion) {
        Box(modifier = modifier) { content() }
    } else {
        AnimatedVisibility(
            visible = visible,
            modifier = modifier,
            enter = fadeIn(animationSpec = tween(durationMillis = 300, easing = AppMotion.SmoothEaseOut)) +
                slideInVertically(
                    initialOffsetY = { 18 },
                    animationSpec = tween(durationMillis = 320, easing = AppMotion.SmoothEaseOut)
                )
        ) {
            content()
        }
    }
}

/**
 * Tactile precision card with smooth critically-damped scale press feedback and specular hairline.
 */
@Composable
fun PressScaleCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hapticEnabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalSqlColors.current.hairlineBorder,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(15.dp),
    content: @Composable () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val sqlColors = LocalSqlColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.982f else 1f,
        animationSpec = AppMotion.TactilePressSpring,
        label = "card_press_scale"
    )

    val animatedBorder by animateColorAsState(
        targetValue = if (isPressed) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else borderColor,
        animationSpec = tween(180, easing = AppMotion.SmoothEaseOut),
        label = "card_border_color"
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    if (hapticEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick()
                }
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, animatedBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLine(
                        color = sqlColors.specularTop,
                        start = Offset(18f, 1f),
                        end = Offset(size.width - 18f, 1f),
                        strokeWidth = 1.2f
                    )
                }
                .padding(contentPadding)
        ) {
            content()
        }
    }
}

/**
 * Smooth circular progress ring with amber sweep.
 */
@Composable
fun AnimatedProgressRing(
    progress: Float,
    size: Dp = 68.dp,
    strokeWidth: Dp = 5.5.dp,
    modifier: Modifier = Modifier,
    centerContent: @Composable () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(progress, reducedMotion) {
        val target = progress.coerceIn(0f, 1f)
        if (reducedMotion) {
            animatedProgress.snapTo(target)
        } else {
            animatedProgress.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = 720, easing = AppMotion.SmoothEaseOut)
            )
        }
    }

    val trackColor = LocalSqlColors.current.hairlineBorder
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = LocalSqlColors.current.warning

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            val sweep = animatedProgress.value * 360f
            if (sweep > 0.5f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(primaryColor, accentColor, primaryColor)),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = stroke
                )
            }
        }
        centerContent()
    }
}

/**
 * IDE-grade syntax-highlighted SQL code block with Copy and single-line "Editörde Dene" CTA.
 */
@Composable
fun SqlCodeCard(
    sql: String,
    title: String = strings.commonSqlExample,
    syntaxHighlighting: Boolean = true,
    showLineNumbers: Boolean = true,
    fontSizeSp: Int = 13,
    onTryInStudio: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val sqlColors = LocalSqlColors.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val lines = remember(sql) { sql.trimEnd().lines() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = sqlColors.codeBackground,
        border = BorderStroke(1.dp, sqlColors.hairlineBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(sqlColors.codeGutterBg)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = sqlColors.syntaxDefault,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = sqlColors.codeBackground,
                        border = BorderStroke(1.dp, sqlColors.hairlineBorder)
                    ) {
                        Text(
                            text = "SQLite",
                            style = MaterialTheme.typography.labelSmall,
                            color = sqlColors.syntaxKeyword,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(sql))
                            copied = true
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("copy_sql_button")
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                            contentDescription = if (copied) strings.commonCopied else strings.commonCopy,
                            tint = if (copied) sqlColors.success else sqlColors.codeLineNumber,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 12.dp, horizontal = 10.dp)
            ) {
                if (showLineNumbers) {
                    Column(
                        modifier = Modifier.padding(end = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        lines.forEachIndexed { idx, _ ->
                            Text(
                                text = (idx + 1).toString(),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp + 7).sp,
                                color = sqlColors.codeLineNumber
                            )
                        }
                    }
                }
                Text(
                    text = highlightSql(sql.trimEnd(), sqlColors, syntaxHighlighting),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp + 7).sp,
                    color = sqlColors.syntaxDefault
                )
            }

            if (onTryInStudio != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(sqlColors.hairlineBorder.copy(alpha = 0.7f))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(sqlColors.codeGutterBg.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onTryInStudio,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("try_in_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.commonTryInEditor,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

/**
 * Scrollable precision tabular result grid for SQLite outputs.
 */
@Composable
fun SqlDataTable(
    columns: List<String>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier,
    maxVisibleRows: Int = 50
) {
    val sqlColors = LocalSqlColors.current
    val horizontalScroll = rememberScrollState()
    val displayRows = remember(rows, maxVisibleRows) { rows.take(maxVisibleRows) }

    if (columns.isEmpty()) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, sqlColors.hairlineBorder)
        ) {
            Text(
                text = strings.studioNoColumns,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    val colWidths = remember(columns, displayRows) {
        columns.mapIndexed { colIdx, header ->
            val maxChars = maxOf(
                header.length,
                displayRows.maxOfOrNull { row -> row.getOrNull(colIdx)?.length ?: 0 } ?: 0
            ).coerceIn(6, 26)
            (maxChars * 9 + 28).dp.coerceIn(88.dp, 224.dp)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, sqlColors.hairlineBorder)
    ) {
        Column(modifier = Modifier.horizontalScroll(horizontalScroll)) {
            Row(
                modifier = Modifier
                    .background(sqlColors.tableHeaderBg)
                    .padding(vertical = 10.dp)
            ) {
                columns.forEachIndexed { idx, col ->
                    Text(
                        text = col,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .width(colWidths[idx])
                            .padding(horizontal = 12.dp)
                    )
                }
            }

            if (displayRows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 280.dp)
                        .padding(16.dp)
                ) {
                    Text(
                        text = strings.studioZeroRows,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                displayRows.forEachIndexed { rowIdx, row ->
                    val bg = if (rowIdx % 2 == 1) sqlColors.tableRowAltBg else Color.Transparent
                    Row(
                        modifier = Modifier
                            .background(bg)
                            .border(
                                width = 0.5.dp,
                                color = sqlColors.hairlineBorder.copy(alpha = 0.45f)
                            )
                            .padding(vertical = 9.dp)
                    ) {
                        columns.indices.forEach { colIdx ->
                            val value = row.getOrNull(colIdx) ?: ""
                            val isNull = value == "NULL"
                            Text(
                                text = value,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = if (isNull) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .width(colWidths[colIdx])
                                    .padding(horizontal = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(7.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
        )
    }
}
