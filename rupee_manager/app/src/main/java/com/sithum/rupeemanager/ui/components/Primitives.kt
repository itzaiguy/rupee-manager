package com.sithum.rupeemanager.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithum.rupeemanager.ui.theme.ExpenseColor
import com.sithum.rupeemanager.ui.theme.RupeeMotion
import com.sithum.rupeemanager.ui.util.money

/** The base elevated container used across every screen — one shape, one surface tone, everywhere. */
@Composable
internal fun PanelCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(20.dp),
        content = { Column(Modifier.padding(16.dp), content = content) }
    )
}

@Composable
internal fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
}

/** An empty state with a soft icon badge so a blank list reads as "nothing yet" rather than "broken". */
@Composable
internal fun EmptyState(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    PanelCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.width(12.dp))
            }
            Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        }
    }
}

/** Money text that gently counts up to its target whenever the underlying cents value changes. */
@Composable
internal fun AnimatedMoney(
    cents: Long,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 31.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Bold
) {
    val animated by animateFloatAsState(
        targetValue = cents.toFloat(),
        animationSpec = RupeeMotion.NumberCountUp,
        label = "money-count-up"
    )
    Text(
        money(animated.toLong()),
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip
    )
}

@Composable
internal fun CompactMetric(label: String, amount: Long, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Text(money(amount), color = color, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
    }
}

@Composable
internal fun MetricCard(label: String, amount: Long, modifier: Modifier, color: Color, icon: ImageVector? = null) {
    PanelCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                Text(money(amount), color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            if (icon != null) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(color.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/** A quick-action button with a subtle press-in scale so taps feel acknowledged immediately. */
@Composable
internal fun QuickAction(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, animationSpec = RupeeMotion.Snappy, label = "press-scale")
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .height(50.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale),
        shape = RoundedCornerShape(16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
        interactionSource = interactionSource
    ) {
        Icon(icon, null, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
internal fun BudgetProgress(label: String, spent: Long, limit: Long) {
    val scheme = MaterialTheme.colorScheme
    val progress = if (limit > 0) (spent.toDouble() / limit.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(progress, animationSpec = RupeeMotion.NumberCountUp, label = "budget-progress")
    val warning = limit > 0 && spent >= limit * 0.8
    val over = limit > 0 && spent > limit
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            StatusChip(
                text = when {
                    limit <= 0 -> "Not set"
                    over -> "Over"
                    warning -> "Close"
                    else -> "On track"
                },
                tone = if (over || warning) ExpenseColor else scheme.primary,
                muted = limit <= 0
            )
        }
        if (limit > 0) {
            Text("${money(spent)} of ${money(limit)}", color = scheme.onSurfaceVariant, fontSize = 11.sp)
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = if (over) ExpenseColor else scheme.primary,
                trackColor = scheme.surfaceContainerHighest
            )
            if (over) Text("Limit exceeded by ${money(spent - limit)}", color = ExpenseColor, fontSize = 11.sp)
            else if (warning) Text("You're getting close to this limit.", color = ExpenseColor, fontSize = 11.sp)
        } else Text("Set a ${label.lowercase()} to track your spending.", color = scheme.onSurfaceVariant, fontSize = 11.sp)
    }
}

@Composable
internal fun StatusChip(text: String, tone: Color, muted: Boolean = false) {
    val background = if (muted) MaterialTheme.colorScheme.surfaceContainerHighest else tone.copy(alpha = 0.16f)
    val content = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else tone
    Box(Modifier.clip(RoundedCornerShape(50)).background(background).padding(horizontal = 9.dp, vertical = 3.dp)) {
        Text(text, color = content, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun OverviewLine(label: String, amount: Long, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        Text(money(amount), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
internal fun PriorityLabel(priority: String) {
    val color = when (priority) {
        "HIGH" -> ExpenseColor
        "LOW" -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.primary
    }
    Text(priority.lowercase().replaceFirstChar { it.uppercase() }, color = color, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
}

/** A round, colored icon badge — used for category avatars on transaction rows and section accents. */
@Composable
internal fun IconBadge(icon: ImageVector, tint: Color, size: androidx.compose.ui.unit.Dp = 40.dp, iconSize: androidx.compose.ui.unit.Dp = 19.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}
