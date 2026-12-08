package com.aegissoft.sqlforeveryone.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aegissoft.sqlforeveryone.i18n.label
import com.aegissoft.sqlforeveryone.i18n.strings
import com.aegissoft.sqlforeveryone.ui.theme.LocalReducedMotion
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors
import com.aegissoft.sqlforeveryone.ui.theme.PlusJakartaSansFamily
import com.aegissoft.sqlforeveryone.viewmodel.AppTab

data class FloatingDockItem(
    val tab: AppTab,
    val icon: ImageVector,
    val testTag: String
)

/**
 * Floating translucent pill bottom dock with critically-damped sliding active capsule,
 * live pager-offset finger tracking, bottom soft fade scrim, top specular edge,
 * and explicit navigationBarsPadding().
 */
@Composable
fun FloatingBottomDock(
    items: List<FloatingDockItem>,
    selectedTab: AppTab,
    hapticEnabled: Boolean,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    pagerPosition: Float? = null,
    isPagerDragging: Boolean = false
) {
    val sqlColors = LocalSqlColors.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val strings = strings
    val selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)
    val effectivePosition = (pagerPosition ?: selectedIndex.toFloat())
        .coerceIn(0f, (items.size - 1).coerceAtLeast(0).toFloat())

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        MaterialTheme.colorScheme.background.copy(alpha = 0.82f),
                        MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                    )
                )
            )
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = sqlColors.floatingDockBg,
            border = BorderStroke(1.dp, sqlColors.floatingDockBorder),
            shadowElevation = 16.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .height(62.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawLine(
                            color = sqlColors.specularTop,
                            start = Offset(28f, 1.2f),
                            end = Offset(size.width - 28f, 1.2f),
                            strokeWidth = 1.4f
                        )
                    }
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val slotWidth = maxWidth / items.size.coerceAtLeast(1)
                val pillOffset by animateDpAsState(
                    targetValue = slotWidth * effectivePosition,
                    animationSpec = when {
                        isPagerDragging -> snap()
                        reducedMotion -> tween(90)
                        else -> AppMotion.SoftSpringDp
                    },
                    label = "floating_dock_pill_offset"
                )

                // Gliding active pill backdrop
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(sqlColors.floatingDockPill)
                        .drawBehind {
                            drawLine(
                                color = Color(0x40F59E0B),
                                start = Offset(size.width * 0.28f, 1.5f),
                                end = Offset(size.width * 0.72f, 1.5f),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val isSelected = item.tab == selectedTab
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                            label = "dock_item_color_${item.tab.name}"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected && !reducedMotion) 1.08f else 1f,
                            animationSpec = AppMotion.SoftSpringFloat,
                            label = "dock_icon_scale_${item.tab.name}"
                        )
                        val iconOffsetY by animateDpAsState(
                            targetValue = if (isSelected && !reducedMotion) (-1.5).dp else 0.dp,
                            animationSpec = AppMotion.SoftSpringDp,
                            label = "dock_icon_lift_${item.tab.name}"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (!isSelected) {
                                            if (hapticEnabled) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            onSelectTab(item.tab)
                                        }
                                    }
                                )
                                .testTag(item.testTag),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.tab.label(strings),
                                    tint = contentColor,
                                    modifier = Modifier
                                        .offset(y = iconOffsetY)
                                        .size(21.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                                Text(
                                    text = item.tab.label(strings),
                                    fontFamily = PlusJakartaSansFamily,
                                    fontSize = 10.5.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = contentColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
