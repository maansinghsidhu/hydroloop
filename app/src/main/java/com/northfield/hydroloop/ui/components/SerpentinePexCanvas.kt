package com.northfield.hydroloop.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.hydroloop.R
import com.northfield.hydroloop.domain.LoopSegment
import com.northfield.hydroloop.domain.TubingSpacing
import com.northfield.hydroloop.domain.ZoneCalculationResult
import com.northfield.hydroloop.ui.theme.HydroLoopNumericStyle
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SerpentinePexCanvasCard(
    zoneResult: ZoneCalculationResult?,
    maxLoopCapFt: Double,
    onSpacingChanged: (TubingSpacing) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var selectedLoopIndex by rememberSaveable(zoneResult?.zoneId) { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        if (zoneResult == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.canvas_no_zone_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.canvas_no_zone_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            return
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = zoneResult.zoneName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(
                        R.string.zone_card_summary,
                        zoneResult.lengthFt,
                        zoneResult.widthFt,
                        zoneResult.loopCount,
                        zoneResult.totalGpm,
                    ),
                    style = HydroLoopNumericStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SpacingChip(
                label = stringResource(R.string.spacing_6_in),
                selected = zoneResult.spacing == TubingSpacing.SPACING_6_IN,
                tag = "btn_spacing_6",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSpacingChanged(TubingSpacing.SPACING_6_IN)
                },
            )
            SpacingChip(
                label = stringResource(R.string.spacing_9_in),
                selected = zoneResult.spacing == TubingSpacing.SPACING_9_IN,
                tag = "btn_spacing_9",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSpacingChanged(TubingSpacing.SPACING_9_IN)
                },
            )
            SpacingChip(
                label = stringResource(R.string.spacing_12_in),
                selected = zoneResult.spacing == TubingSpacing.SPACING_12_IN,
                tag = "btn_spacing_12",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSpacingChanged(TubingSpacing.SPACING_12_IN)
                },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        val slabBg = MaterialTheme.colorScheme.surface
        val manifoldColor = MaterialTheme.colorScheme.onSurface
        val spacingStrokeRatio by animateFloatAsState(
            targetValue = when (zoneResult.spacing) {
                TubingSpacing.SPACING_6_IN -> 1.0f
                TubingSpacing.SPACING_9_IN -> 0.72f
                TubingSpacing.SPACING_12_IN -> 0.5f
            },
            animationSpec = spring(stiffness = 380f),
            label = "spacing_anim",
        )

        val canvasDesc = "${zoneResult.zoneName} ${zoneResult.loopCount} PEX loops"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(slabBg)
                .border(1.dp, gridColor, RoundedCornerShape(14.dp))
                .testTag("canvas_serpentine_pex")
                .semantics { contentDescription = canvasDesc },
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val w = size.width
                val h = size.height
                val headerBandH = 22f
                val slabTop = headerBandH + 14f
                val slabH = (h - slabTop - 8f).coerceAtLeast(60f)

                // Architectural blueprint grid
                val gridStep = 24f
                var gx = 0f
                while (gx <= w) {
                    drawLine(
                        color = gridColor,
                        start = Offset(gx, slabTop),
                        end = Offset(gx, slabTop + slabH),
                        strokeWidth = 1f,
                    )
                    gx += gridStep
                }
                var gy = slabTop
                while (gy <= slabTop + slabH) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 1f,
                    )
                    gy += gridStep
                }

                // Slab outer boundary
                drawRoundRect(
                    color = manifoldColor.copy(alpha = 0.35f),
                    topLeft = Offset(0f, slabTop),
                    size = Size(w, slabH),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 2.5f),
                )

                // Top supply/return manifold header bar
                drawRoundRect(
                    color = manifoldColor.copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.15f, 2f),
                    size = Size(w * 0.70f, headerBandH - 4f),
                    cornerRadius = CornerRadius(6f, 6f),
                )

                val loops = zoneResult.loops
                val loopCount = max(1, loops.size)
                val bandW = w / loopCount
                val passesPerLoop = when (zoneResult.spacing) {
                    TubingSpacing.SPACING_6_IN -> 6
                    TubingSpacing.SPACING_9_IN -> 4
                    TubingSpacing.SPACING_12_IN -> 3
                }

                loops.forEachIndexed { idx, loop ->
                    val isSelected = idx == selectedLoopIndex.coerceIn(0, loopCount - 1)
                    val loopColor = Color(loop.colorArgb)
                    val strokeAlpha = if (isSelected) 1f else 0.72f
                    val strokeW = if (isSelected) 6.5f else (4.2f + 1.2f * spacingStrokeRatio)

                    val left = idx * bandW + 8f
                    val right = (idx + 1) * bandW - 8f
                    val innerTop = slabTop + 10f
                    val innerBottom = slabTop + slabH - 10f
                    val stepX = (right - left) / max(1, passesPerLoop - 1)

                    val path = Path()
                    val manifoldPortX = w * 0.18f + (w * 0.64f) * ((idx + 0.5f) / loopCount)
                    path.moveTo(manifoldPortX, headerBandH - 2f)
                    path.lineTo(left, innerTop)

                    for (p in 0 until passesPerLoop) {
                        val px = left + p * stepX
                        if (p % 2 == 0) {
                            path.lineTo(px, innerBottom)
                            if (p + 1 < passesPerLoop) {
                                val nextX = left + (p + 1) * stepX
                                path.quadraticTo(
                                    (px + nextX) / 2f,
                                    innerBottom + 10f,
                                    nextX,
                                    innerBottom,
                                )
                            }
                        } else {
                            path.lineTo(px, innerTop)
                            if (p + 1 < passesPerLoop) {
                                val nextX = left + (p + 1) * stepX
                                path.quadraticTo(
                                    (px + nextX) / 2f,
                                    innerTop - 10f,
                                    nextX,
                                    innerTop,
                                )
                            }
                        }
                    }
                    path.lineTo(manifoldPortX + 8f, headerBandH - 2f)

                    drawPath(
                        path = path,
                        color = loopColor.copy(alpha = strokeAlpha),
                        style = Stroke(
                            width = strokeW,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = if (loop.exceedsMaxLength) {
                                PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            } else {
                                null
                            },
                        ),
                    )

                    drawCircle(
                        color = loopColor,
                        radius = 5.5f,
                        center = Offset(manifoldPortX, headerBandH * 0.5f),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            zoneResult.loops.forEachIndexed { idx, loop ->
                LoopLegendChip(
                    loop = loop,
                    selected = idx == selectedLoopIndex.coerceIn(0, zoneResult.loops.lastIndex),
                    onClick = {
                        selectedLoopIndex = idx
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                )
            }
        }

        if (zoneResult.loops.any { it.exceedsMaxLength }) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.canvas_max_cap_warning, maxLoopCapFt.toInt()),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("txt_cap_warning"),
            )
        }
    }
}

@Composable
private fun SpacingChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = HydroLoopNumericStyle.copy(fontWeight = FontWeight.Bold),
            )
        },
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag),
    )
}

@Composable
private fun LoopLegendChip(
    loop: LoopSegment,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val loopColor = Color(loop.colorArgb)
    Row(
        modifier = Modifier
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) loopColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) loopColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(loopColor),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.canvas_loop_legend, loop.portNumber, loop.totalLengthFt),
            style = HydroLoopNumericStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
