package com.sithum.rupeemanager.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithum.rupeemanager.ui.theme.ExpenseColor
import com.sithum.rupeemanager.ui.util.categoryColor
import com.sithum.rupeemanager.ui.util.money

/** A seven-day expense chart: gradient-filled, rounded bars that grow in on first appearance. */
@Composable
internal fun SevenDayBarChart(data: List<Pair<String, Long>>) {
    val scheme = MaterialTheme.colorScheme
    val max = data.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L
    val progress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
    }
    val top = scheme.primary
    val bottom = scheme.primary.copy(alpha = 0.35f)
    Canvas(Modifier.fillMaxWidth().height(112.dp)) {
        val barSpace = size.width / (data.size * 1.65f)
        val barWidth = barSpace * 0.78f
        data.forEachIndexed { index, pair ->
            val left = index * (size.width / data.size) + ((size.width / data.size) - barWidth) / 2f
            val fraction = (pair.second.toDouble() / max.toDouble()).toFloat().coerceIn(0f, 1f) * progress.value
            val barHeight = (fraction * (size.height - 6.dp.toPx())).coerceAtLeast(if (pair.second == 0L) 3.dp.toPx() else 4.dp.toPx())
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(top, bottom)),
                topLeft = Offset(left, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(7.dp.toPx()),
                alpha = if (pair.second == 0L) 0.18f else 1f
            )
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        data.forEach { (label, _) -> Text(label, fontSize = 9.sp, color = scheme.onSurfaceVariant) }
    }
}

/**
 * A ring chart of this month's expense categories, with the total centred inside the ring and a
 * small animated sweep-in so the breakdown feels alive rather than a static pie slice.
 */
@Composable
internal fun CategoryDonutChart(categories: List<Pair<String, Long>>, total: Long) {
    val scheme = MaterialTheme.colorScheme
    val progress = remember { Animatable(0f) }
    LaunchedEffect(categories) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
    }
    Box(Modifier.size(168.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxWidth().height(168.dp)) {
            val strokeWidth = 20.dp.toPx()
            val gapDegrees = if (categories.size > 1) 3f else 0f
            val diameter = kotlin.math.min(size.width, size.height) - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            if (categories.isEmpty() || total <= 0L) {
                drawArc(
                    color = scheme.surfaceContainerHighest,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )
            } else {
                var start = -90f
                categories.forEachIndexed { index, (category, amount) ->
                    val sweep = (amount.toDouble() / total.toDouble()).toFloat() * 360f * progress.value
                    drawArc(
                        color = categoryColor(category),
                        startAngle = start + gapDegrees / 2f,
                        sweepAngle = (sweep - gapDegrees).coerceAtLeast(0f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )
                    start += (amount.toDouble() / total.toDouble()).toFloat() * 360f
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("SPENT", color = scheme.onSurfaceVariant, fontSize = 9.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold)
            Text(money(total), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (total > 0) ExpenseColor else scheme.onSurfaceVariant)
        }
    }
}
