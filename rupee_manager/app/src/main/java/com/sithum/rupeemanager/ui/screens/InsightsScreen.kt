package com.sithum.rupeemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithum.rupeemanager.data.FinanceTransaction
import com.sithum.rupeemanager.ui.components.CategoryDonutChart
import com.sithum.rupeemanager.ui.components.EmptyState
import com.sithum.rupeemanager.ui.components.MetricCard
import com.sithum.rupeemanager.ui.components.PanelCard
import com.sithum.rupeemanager.ui.components.SectionHeader
import com.sithum.rupeemanager.ui.components.SevenDayBarChart
import com.sithum.rupeemanager.ui.theme.ExpenseColor
import com.sithum.rupeemanager.ui.theme.IncomeColor
import com.sithum.rupeemanager.ui.util.categoryColor
import com.sithum.rupeemanager.ui.util.lastSevenDayTotals
import com.sithum.rupeemanager.ui.util.money

@Composable
internal fun InsightsScreen(
    modifier: Modifier,
    monthTransactions: List<FinanceTransaction>,
    allTransactions: List<FinanceTransaction>,
    weekExpenses: Long,
    monthExpenses: Long,
    foodWaste: Long,
    onBudget: () -> Unit,
    onExport: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val expenses = remember(monthTransactions) { monthTransactions.filter { it.type == "EXPENSE" } }
    val income = remember(monthTransactions) { monthTransactions.filter { it.type == "INCOME" }.sumOf { it.amountCents } }
    val categories = remember(expenses) {
        expenses.groupBy { it.category }.mapValues { (_, values) -> values.sumOf { it.amountCents } }.toList().sortedByDescending { it.second }
    }
    val weekBars = remember(allTransactions) { lastSevenDayTotals(allTransactions) }
    LazyColumn(
        modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Insights", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Understand where your money goes.", color = scheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Income", income, Modifier.weight(1f), IncomeColor)
                MetricCard("Expenses", monthExpenses, Modifier.weight(1f), ExpenseColor)
            }
        }
        item {
            PanelCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Spending this week", fontWeight = FontWeight.SemiBold)
                    Text(money(weekExpenses), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    SevenDayBarChart(weekBars)
                }
            }
        }
        item {
            PanelCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Food, snacks & drinks", fontWeight = FontWeight.SemiBold)
                    Text(money(foodWaste), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("This month's spending in these categories", color = scheme.onSurfaceVariant, fontSize = 11.sp)
                }
            }
        }
        item { SectionHeader("Spending by category") }
        if (categories.isEmpty()) {
            item { EmptyState("Category insights will appear after you record expenses.") }
        } else {
            item {
                PanelCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        CategoryDonutChart(categories, monthExpenses)
                    }
                }
            }
        }
        items(categories, key = { it.first }, contentType = { "category" }) { (category, amount) ->
            val fraction = (amount.toDouble() / monthExpenses.coerceAtLeast(1L)).toFloat().coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(categoryColor(category)))
                    Spacer(Modifier.width(8.dp))
                    Text(category, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Text(money(amount), color = scheme.onSurfaceVariant, fontSize = 12.sp)
                }
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = categoryColor(category),
                    trackColor = scheme.surfaceContainerHighest
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onBudget, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Tune, null); Spacer(Modifier.width(8.dp)); Text("Manage spending limits")
                }
                OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.FileDownload, null); Spacer(Modifier.width(8.dp)); Text("Export transactions as CSV")
                }
            }
        }
    }
}
