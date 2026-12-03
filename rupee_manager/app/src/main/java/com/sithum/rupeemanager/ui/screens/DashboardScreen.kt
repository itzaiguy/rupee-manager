package com.sithum.rupeemanager.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithum.rupeemanager.data.FinanceTransaction
import com.sithum.rupeemanager.data.TodoTask
import com.sithum.rupeemanager.ui.components.AnimatedMoney
import com.sithum.rupeemanager.ui.components.CompactMetric
import com.sithum.rupeemanager.ui.components.EmptyState
import com.sithum.rupeemanager.ui.components.MetricCard
import com.sithum.rupeemanager.ui.components.OverviewLine
import com.sithum.rupeemanager.ui.components.PanelCard
import com.sithum.rupeemanager.ui.components.PriorityLabel
import com.sithum.rupeemanager.ui.components.QuickAction
import com.sithum.rupeemanager.ui.components.BudgetProgress
import com.sithum.rupeemanager.ui.components.SectionHeader
import com.sithum.rupeemanager.ui.components.TransactionRow
import com.sithum.rupeemanager.ui.theme.ExpenseColor
import com.sithum.rupeemanager.ui.theme.IncomeColor
import com.sithum.rupeemanager.ui.theme.SavingsGold
import com.sithum.rupeemanager.ui.util.date
import com.sithum.rupeemanager.ui.util.greeting
import com.sithum.rupeemanager.ui.util.money

@Composable
internal fun DashboardScreen(
    modifier: Modifier,
    balance: Long,
    income: Long,
    expenses: Long,
    saved: Long,
    monthIncome: Long,
    monthExpenses: Long,
    foodWaste: Long,
    weekExpenses: Long,
    weeklyLimit: Long,
    monthlyLimit: Long,
    recent: List<FinanceTransaction>,
    openTasks: List<TodoTask>,
    onAddExpense: () -> Unit,
    onAddTask: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenTasks: () -> Unit,
    onSelectTransaction: (FinanceTransaction) -> Unit,
    onBudget: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(greeting(), fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Here's a clear picture of your money.", color = scheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }
        item {
            HeroBalanceCard(balance, income, expenses)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction("Add expense", Icons.Default.ArrowUpward, Modifier.weight(1f), onAddExpense)
                QuickAction("Add task", Icons.Default.CheckCircle, Modifier.weight(1f), onAddTask)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Total saved", saved, Modifier.weight(1f), SavingsGold, Icons.Default.Savings)
                MetricCard("Spent this month", monthExpenses, Modifier.weight(1f), ExpenseColor)
            }
        }
        item {
            SectionHeader("This month")
            PanelCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OverviewLine("Income", monthIncome, IncomeColor)
                    OverviewLine("Expenses", monthExpenses, ExpenseColor)
                    val max = maxOf(monthIncome, monthExpenses, 1L)
                    Row(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(scheme.surfaceContainerHighest)) {
                        if (monthIncome > 0) Box(Modifier.weight(monthIncome.toFloat() / max).fillMaxHeight().background(IncomeColor))
                        if (monthExpenses > 0) Box(Modifier.weight(monthExpenses.toFloat() / max).fillMaxHeight().background(ExpenseColor))
                        if (monthIncome == 0L && monthExpenses == 0L) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Spending limits", Modifier.weight(1f))
                TextButton(onClick = onBudget) { Text("Manage") }
            }
            PanelCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BudgetProgress("This week", weekExpenses, weeklyLimit)
                    HorizontalDivider(color = scheme.outline.copy(alpha = 0.45f))
                    BudgetProgress("This month", monthExpenses, monthlyLimit)
                }
            }
        }
        item {
            SectionHeader("Food, snacks & drinks")
            PanelCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(money(foodWaste), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Spent on these categories this month", color = scheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                    Text("Track it", color = scheme.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Upcoming tasks", Modifier.weight(1f))
                TextButton(onClick = onOpenTasks) { Text("See all") }
            }
            if (openTasks.isEmpty()) EmptyState("No open tasks. Add one whenever something needs doing.", icon = Icons.Default.TaskAlt)
            else PanelCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    openTasks.forEachIndexed { index, task ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TaskAlt, null, tint = scheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(task.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(task.dueDateMillis?.let { "Due ${date(it)}" } ?: "No due date", color = scheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            PriorityLabel(task.priority)
                        }
                        if (index != openTasks.lastIndex) HorizontalDivider(color = scheme.outline.copy(alpha = 0.35f))
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Recent activity", Modifier.weight(1f))
                TextButton(onClick = onOpenActivity) { Text("View all") }
            }
            if (recent.isEmpty()) EmptyState("Your transactions will appear here once you add them.")
        }
        items(recent, key = { "recent-${it.id}" }, contentType = { "transaction" }) { item ->
            TransactionRow(item, onClick = { onSelectTransaction(item) })
        }
    }
}

/** The hero balance card: a soft gradient, two layered glow circles, and a number that counts up. */
@Composable
private fun HeroBalanceCard(balance: Long, income: Long, expenses: Long) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(scheme.surfaceContainerHigh, scheme.surfaceContainer)
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(listOf(scheme.primary.copy(alpha = 0.14f), Color.Transparent)),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.92f, -size.height * 0.1f)
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(SavingsGold.copy(alpha = 0.10f), Color.Transparent)),
                radius = size.minDimension * 0.5f,
                center = Offset(size.width * 0.05f, size.height * 1.05f)
            )
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("AVAILABLE BALANCE", color = scheme.onSurfaceVariant, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.SemiBold)
            AnimatedMoney(balance, fontSize = 31.sp)
            Text("Spendable money · LKR", color = scheme.onSurfaceVariant, fontSize = 12.sp)
            HorizontalDivider(color = scheme.outline.copy(alpha = 0.55f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                CompactMetric("Income", income, IncomeColor)
                CompactMetric("Expenses", expenses, ExpenseColor)
            }
        }
    }
}
