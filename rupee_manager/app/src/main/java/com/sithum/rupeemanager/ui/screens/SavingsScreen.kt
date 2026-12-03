package com.sithum.rupeemanager.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithum.rupeemanager.data.SavingsGoal
import com.sithum.rupeemanager.ui.components.EmptyState
import com.sithum.rupeemanager.ui.components.IconBadge
import com.sithum.rupeemanager.ui.components.PanelCard
import com.sithum.rupeemanager.ui.dialogs.SavingsMoveDialog
import com.sithum.rupeemanager.ui.theme.RupeeMotion
import com.sithum.rupeemanager.ui.theme.SavingsGold
import com.sithum.rupeemanager.ui.util.money

@Composable
internal fun SavingsScreen(
    modifier: Modifier,
    goals: List<SavingsGoal>,
    totalSaved: Long,
    onAdd: () -> Unit,
    onMove: (SavingsGoal, Long, Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var activeGoal by remember { mutableStateOf<SavingsGoal?>(null) }
    LazyColumn(
        modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Savings", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Money you've deliberately set aside.", color = scheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainer), shape = RoundedCornerShape(26.dp)) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TOTAL SAVED", color = scheme.onSurfaceVariant, letterSpacing = 1.4.sp, fontSize = 10.sp)
                        Text(money(totalSaved), fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 7.dp))
                        Text("Kept separate from your available balance", color = scheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                    IconBadge(icon = Icons.Default.Savings, tint = SavingsGold, size = 46.dp, iconSize = 22.dp)
                }
            }
        }
        if (goals.isEmpty()) {
            item { EmptyState("Create a savings goal, set a target and move money into it when you're ready.", icon = Icons.Default.Savings) }
        } else {
            items(goals, key = { it.id }, contentType = { "goal" }) { goal ->
                val targetProgress = (goal.savedCents.toDouble() / goal.targetCents.coerceAtLeast(1L)).toFloat().coerceIn(0f, 1f)
                val progress by animateFloatAsState(targetProgress, animationSpec = RupeeMotion.NumberCountUp, label = "goal-progress")
                PanelCard(modifier = Modifier.clickable { activeGoal = goal }) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(goal.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text("${money(goal.savedCents)} of ${money(goal.targetCents)}", color = scheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                            Text("${(targetProgress * 100).toInt()}%", fontWeight = FontWeight.Bold, color = SavingsGold)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = SavingsGold,
                            trackColor = scheme.surfaceContainerHighest
                        )
                        Text("Tap to add savings or withdraw", color = scheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Create savings goal")
            }
        }
    }
    if (activeGoal != null) {
        SavingsMoveDialog(activeGoal!!, onDismiss = { activeGoal = null }, onMove = { amount, add -> onMove(activeGoal!!, amount, add); activeGoal = null })
    }
}
