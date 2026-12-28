package com.northfield.hydroloop.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.hydroloop.R
import com.northfield.hydroloop.domain.LoopSegment
import com.northfield.hydroloop.domain.ManifoldSummary
import com.northfield.hydroloop.ui.theme.HydroLoopNumericStyle
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ManifoldDialsCard(
    summary: ManifoldSummary,
    modifier: Modifier = Modifier,
) {
    val allLoops = summary.zoneResults.flatMap { it.loops }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(14.dp)
            .testTag("canvas_manifold_dials"),
    ) {
        Text(
            text = summary.projectName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(
                R.string.widget_summary_line,
                summary.totalPorts,
                summary.totalGpm,
                summary.totalBtuPerHr.toInt(),
            ),
            style = HydroLoopNumericStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            allLoops.forEach { loop ->
                FlowMeterDialTile(loop = loop)
            }
        }
    }
}

@Composable
private fun FlowMeterDialTile(loop: LoopSegment) {
    val dialColor = Color(loop.colorArgb)
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val needleRatio by animateFloatAsState(
        targetValue = (loop.valveTurns / 4.0).toFloat().coerceIn(0.1f, 1f),
        animationSpec = spring(stiffness = 320f),
        label = "dial_needle_${loop.portNumber}",
    )

    Column(
        modifier = Modifier
            .widthIn(min = 124.dp, max = 164.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, trackColor, RoundedCornerShape(14.dp))
            .padding(10.dp)
            .testTag("dial_port_${loop.portNumber}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "#${loop.portNumber} ${loop.zoneName}",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(modifier = Modifier.size(72.dp)) {
            val strokeW = 9f
            val arcSize = Size(size.width - strokeW, size.height - strokeW)
            val topLeft = Offset(strokeW / 2f, strokeW / 2f)

            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )
            drawArc(
                color = dialColor,
                startAngle = 135f,
                sweepAngle = 270f * needleRatio,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )

            val angleDeg = 135.0 + 270.0 * needleRatio
            val angleRad = Math.toRadians(angleDeg)
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.34f
            val tip = Offset(
                x = center.x + (radius * cos(angleRad)).toFloat(),
                y = center.y + (radius * sin(angleRad)).toFloat(),
            )
            drawLine(
                color = dialColor,
                start = center,
                end = tip,
                strokeWidth = 4f,
                cap = StrokeCap.Round,
            )
            drawCircle(color = dialColor, radius = 5f, center = center)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.unit_gpm_value, loop.requiredGpm),
            style = HydroLoopNumericStyle.copy(
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.labelLarge.fontSize,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.unit_turns_value, loop.valveTurns),
            style = HydroLoopNumericStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}
