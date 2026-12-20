package com.acegears.acedrive.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.acegears.acedrive.core.designsystem.theme.AcePalette
import com.acegears.acedrive.core.designsystem.theme.Ace
import com.acegears.acedrive.core.designsystem.theme.GaugeStyle
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val START_ANGLE = 135f
private const val SWEEP = 270f
private const val SEGMENTS = 36

/**
 * Speed readout drawn in the active theme's gauge style.
 *
 * @param value speed in display units, or null when no reliable reading exists; a dash is
 *   shown rather than a number.
 */
@Composable
fun SpeedGauge(value: Float?, maxValue: Float, unitLabel: String, modifier: Modifier = Modifier) {
    val ui = Ace.ui
    val p = ui.palette
    val target = ((value ?: 0f) / maxValue).coerceIn(0f, 1f)
    val fraction by animateFloatAsState(targetValue = target, animationSpec = ui.motion(), label = "speed")
    val text = value?.roundToInt()?.toString() ?: "—"
    val description = if (value == null) "Speed unavailable" else "$text $unitLabel"

    when (ui.spec.gauge) {
        GaugeStyle.BAR, GaugeStyle.DIGITAL -> Column(
            modifier = modifier.semantics { contentDescription = description },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Readout(text, unitLabel)
            Canvas(Modifier.fillMaxWidth().padding(top = 16.dp).height(14.dp)) {
                if (ui.spec.gauge == GaugeStyle.BAR) drawBar(fraction, p) else drawBlocks(fraction, p)
            }
        }

        else -> Box(
            modifier = modifier.aspectRatio(1f).semantics { contentDescription = description },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize().padding(12.dp)) {
                when (ui.spec.gauge) {
                    GaugeStyle.SEGMENTED -> drawSegments(fraction, p)
                    GaugeStyle.NEEDLE -> drawNeedle(fraction, p)
                    else -> drawArcGauge(fraction, p)
                }
            }
            Readout(text, unitLabel)
        }
    }
}

@Composable
private fun Readout(text: String, unitLabel: String) {
    val p = Ace.ui.palette
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = text,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.SemiBold,
            color = p.textPrimary,
            maxLines = 1,
        )
        Text(text = unitLabel, style = MaterialTheme.typography.titleMedium, color = p.textSecondary)
    }
}

private fun DrawScope.arcBounds(strokeWidth: Float): Pair<Offset, Size> {
    val diameter = minOf(size.width, size.height) - strokeWidth
    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
    return topLeft to Size(diameter, diameter)
}

private fun DrawScope.drawArcGauge(fraction: Float, p: AcePalette) {
    val stroke = 14.dp.toPx()
    val (topLeft, arcSize) = arcBounds(stroke)
    drawArc(p.surfaceHigh, START_ANGLE, SWEEP, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
    if (fraction > 0f) {
        drawArc(
            p.accent, START_ANGLE, SWEEP * fraction, false, topLeft, arcSize,
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawSegments(fraction: Float, p: AcePalette) {
    val stroke = 18.dp.toPx()
    val (topLeft, arcSize) = arcBounds(stroke)
    val slot = SWEEP / SEGMENTS
    val lit = (fraction * SEGMENTS).roundToInt()
    for (i in 0 until SEGMENTS) {
        val color = when {
            i >= lit -> p.surfaceHigh
            i >= SEGMENTS * 0.85f -> p.accentSecondary
            else -> p.accent
        }
        drawArc(color, START_ANGLE + i * slot, slot * 0.7f, false, topLeft, arcSize, style = Stroke(stroke))
    }
}

private fun DrawScope.drawNeedle(fraction: Float, p: AcePalette) {
    val stroke = 3.dp.toPx()
    val (topLeft, arcSize) = arcBounds(stroke)
    val radius = arcSize.width / 2f
    val centre = Offset(size.width / 2f, size.height / 2f)
    drawArc(p.outline, START_ANGLE, SWEEP, false, topLeft, arcSize, style = Stroke(stroke))
    for (i in 0..10) {
        val angle = Math.toRadians((START_ANGLE + SWEEP * i / 10f).toDouble())
        val outer = Offset(centre.x + radius * cos(angle).toFloat(), centre.y + radius * sin(angle).toFloat())
        val inner = Offset(
            centre.x + radius * 0.88f * cos(angle).toFloat(),
            centre.y + radius * 0.88f * sin(angle).toFloat(),
        )
        drawLine(p.textSecondary, inner, outer, stroke)
    }
    val needle = Math.toRadians((START_ANGLE + SWEEP * fraction).toDouble())
    val tip = Offset(
        centre.x + radius * 0.92f * cos(needle).toFloat(),
        centre.y + radius * 0.92f * sin(needle).toFloat(),
    )
    val tail = Offset(
        centre.x + radius * 0.62f * cos(needle).toFloat(),
        centre.y + radius * 0.62f * sin(needle).toFloat(),
    )
    // The needle is drawn only outside the central readout so the number stays legible.
    drawLine(p.accent, tail, tip, 4.dp.toPx(), cap = StrokeCap.Round)
}

private fun DrawScope.drawBar(fraction: Float, p: AcePalette) {
    val radius = CornerRadius(size.height / 2f)
    drawRoundRect(p.surfaceHigh, cornerRadius = radius)
    if (fraction > 0f) {
        drawRoundRect(p.accent, size = Size(size.width * fraction, size.height), cornerRadius = radius)
    }
}

private fun DrawScope.drawBlocks(fraction: Float, p: AcePalette) {
    val count = 24
    val gap = 3.dp.toPx()
    val blockWidth = (size.width - gap * (count - 1)) / count
    val lit = (fraction * count).roundToInt()
    for (i in 0 until count) {
        drawRect(
            color = if (i < lit) p.accent else p.surfaceHigh,
            topLeft = Offset(i * (blockWidth + gap), 0f),
            size = Size(blockWidth, size.height),
        )
    }
}
