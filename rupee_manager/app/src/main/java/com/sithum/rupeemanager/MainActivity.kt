package com.sithum.rupeemanager

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithum.rupeemanager.data.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Bg = Color(0xFF0B0D10)
private val Panel = Color(0xFF171B21)
private val Muted = Color(0xFF929AA6)
private val Green = Color(0xFF9BE3B1)
private val Red = Color(0xFFFF8585)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = FinanceDb.get(this)
        setContent { RupeeApp(db) }
    }
}

@Composable
private fun RupeeApp(db: FinanceDb) {
    val dao = db.dao()
    val tx by dao.transactions().collectAsState(initial = emptyList())
    val goals by dao.goals().collectAsState(initial = emptyList())
    val settings by dao.settings().collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var showGoal by remember { mutableStateOf(false) }
    var showBudget by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<FinanceTransaction?>(null) }
    var editMode by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { dao.insertSettings(FinanceSettings()) }

    val opening = settings?.openingBalanceCents ?: 11_000_000L
    val income = tx.filter { it.type == "INCOME" }.sumOf { it.amountCents }
    val expenses = tx.filter { it.type == "EXPENSE" }.sumOf { it.amountCents }
    val saved = goals.sumOf { it.savedCents }
    val available = opening + income - expenses - saved
    val monthStart = remember { java.util.Calendar.getInstance().apply { set(java.util.Calendar.DAY_OF_MONTH, 1); set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0) }.timeInMillis }
    val monthTx = tx.filter { it.dateMillis >= monthStart }
    val monthIn = monthTx.filter { it.type == "INCOME" }.sumOf { it.amountCents }
    val monthOut = monthTx.filter { it.type == "EXPENSE" }.sumOf { it.amountCents }

    MaterialTheme(colorScheme = darkColorScheme(primary = Green, background = Bg, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Muted) {
                listOf("Home", "Activity", "Savings", "Insights").forEachIndexed { index, label ->
                    NavigationBarItem(selected = tab == index, onClick = { tab = index }, icon = {
                        Icon(when(index) { 0 -> Icons.Default.Home; 1 -> Icons.Default.ReceiptLong; 2 -> Icons.Default.Savings; else -> Icons.Default.PieChart }, null)
                    }, label = { Text(label, fontSize = 11.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Green, selectedTextColor = Green, indicatorColor = Color(0xFF26372D), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }, floatingActionButton = {
            if (tab == 0 || tab == 1) FloatingActionButton(onClick = { showAdd = true }, containerColor = Green, contentColor = Bg) { Icon(Icons.Default.Add, "Add transaction") }
            if (tab == 2) FloatingActionButton(onClick = { showGoal = true }, containerColor = Green, contentColor = Bg) { Icon(Icons.Default.Add, "Add savings goal") }
        }) { padding ->
            when(tab) {
                0 -> Dashboard(Modifier.padding(padding), available, income, expenses, saved, monthIn, monthOut, tx.take(5), settings?.monthlyLimitCents ?: 0L, onBudget = { showBudget = true }, onTx = { selected = it })
                1 -> TransactionsScreen(Modifier.padding(padding), tx, onSelect = { selected = it })
                2 -> SavingsScreen(Modifier.padding(padding), goals, onMove = { goal, amount, add ->
                    scope.launch { dao.updateGoal(goal.copy(savedCents = (goal.savedCents + if (add) amount else -amount).coerceAtLeast(0L))) }
                })
                else -> InsightsScreen(Modifier.padding(padding), monthIn, monthOut, tx, saved, onExport = {
                    val csv = buildString {
                        append("Date,Type,Category,Description,Amount LKR\n")
                        tx.forEach { append("${date(it.dateMillis)},${it.type},\"${it.category}\",\"${it.description.replace("\"", "\"\"")}\",${it.amountCents / 100.0}\n") }
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply { type = "text/csv"; putExtra(Intent.EXTRA_SUBJECT, "Rupee transactions.csv"); putExtra(Intent.EXTRA_TEXT, csv) }
                    context.startActivity(Intent.createChooser(intent, "Export transactions"))
                }, onBudget = { showBudget = true })
            }
        }
    }

    if (showAdd) TransactionDialog(null, onDismiss = { showAdd = false }, onSave = { item -> scope.launch { dao.addTransaction(item) }; showAdd = false })
    if (selected != null) TransactionActionsDialog(selected!!, onDismiss = { selected = null }, onEdit = { editMode = true }, onDelete = { item -> scope.launch { dao.deleteTransaction(item) }; selected = null })
    if (editMode && selected != null) TransactionDialog(selected, onDismiss = { editMode = false; selected = null }, onSave = { item -> scope.launch { dao.updateTransaction(item) }; editMode = false; selected = null })
    if (showGoal) GoalDialog(onDismiss = { showGoal = false }, onSave = { name, target -> scope.launch { dao.addGoal(SavingsGoal(name = name, targetCents = target)) }; showGoal = false })
    if (showBudget) BudgetDialog(settings ?: FinanceSettings(), onDismiss = { showBudget = false }, onSave = { weekly, monthly -> scope.launch { dao.updateSettings((settings ?: FinanceSettings()).copy(weeklyLimitCents = weekly, monthlyLimitCents = monthly)) }; showBudget = false })
}

@Composable private fun Dashboard(modifier: Modifier, balance: Long, income: Long, expenses: Long, saved: Long, monthIn: Long, monthOut: Long, recent: List<FinanceTransaction>, monthlyLimit: Long, onBudget: () -> Unit, onTx: (FinanceTransaction) -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("RUPEE", color = Green, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp); Text("Your money,\nin perspective.", fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold) }
        item { Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2922)), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(22.dp)) { Text("AVAILABLE BALANCE", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp); Spacer(Modifier.height(8.dp)); Text(money(balance), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White); Text("LKR · Spendable", color = Green, fontSize = 12.sp); Spacer(Modifier.height(20.dp)); Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) { SmallMetric("Income", income, Green); SmallMetric("Expenses", expenses, Red) } } } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { MetricCard("Total saved", saved, Modifier.weight(1f), Green); MetricCard("This month", monthOut, Modifier.weight(1f), Red) } }
        item { SectionTitle("Monthly overview"); Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { OverviewLine("Income", monthIn, Green); OverviewLine("Expenses", monthOut, Red); val total = (monthIn + monthOut).coerceAtLeast(1); Row(Modifier.fillMaxWidth().height(8.dp).background(Color(0xFF303640), RoundedCornerShape(8.dp))) { Box(Modifier.weight(monthIn.toFloat().coerceAtLeast(0.001f)).fillMaxHeight().background(Green)); Box(Modifier.weight(monthOut.toFloat().coerceAtLeast(0.001f)).fillMaxHeight().background(Red)) } } } }
        item { Row(verticalAlignment = Alignment.CenterVertically) { SectionTitle("Spending limit"); Spacer(Modifier.weight(1f)); Text("Set limit", color = Green, modifier = Modifier.clickable { onBudget() }, fontSize = 12.sp) } ; if (monthlyLimit > 0) { val pct = (monthOut.toFloat() / monthlyLimit).coerceIn(0f, 1f); Text("${(pct * 100).toInt()}% of ${money(monthlyLimit)} monthly limit", color = if (monthOut > monthlyLimit) Red else Muted, fontSize = 12.sp); LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth().height(7.dp), color = if (monthOut > monthlyLimit) Red else Green, trackColor = Panel) } else Text("Add a monthly limit to keep spending on track.", color = Muted, fontSize = 12.sp) }
        item { SectionTitle("Recent activity") }
        if (recent.isEmpty()) item { EmptyHint("No transactions yet. Add your first income or expense.") }
        items(recent) { TransactionRow(it, Modifier.clickable { onTx(it) }) }
    }
}

@Composable private fun TransactionsScreen(modifier: Modifier, tx: List<FinanceTransaction>, onSelect: (FinanceTransaction) -> Unit) {
    var query by remember { mutableStateOf("") }
    val filtered = tx.filter { "${it.category} ${it.description} ${it.type}".contains(query, true) }
    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) { Spacer(Modifier.height(24.dp)); Text("Activity", fontSize = 28.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(14.dp)); OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search transactions") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, colors = fieldColors()); Spacer(Modifier.height(12.dp)); LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) { if (filtered.isEmpty()) item { EmptyHint("No matching transactions.") }; items(filtered) { TransactionRow(it, Modifier.clickable { onSelect(it) }) } } }
}

@Composable private fun SavingsScreen(modifier: Modifier, goals: List<SavingsGoal>, onMove: (SavingsGoal, Long, Boolean) -> Unit) {
    var selected by remember { mutableStateOf<SavingsGoal?>(null) }
    Column(modifier.fillMaxSize().padding(20.dp)) { Text("Savings", fontSize = 28.sp, fontWeight = FontWeight.Bold); Text("Build towards what matters.", color = Muted); Spacer(Modifier.height(18.dp)); if (goals.isEmpty()) EmptyHint("Create a savings goal to start setting money aside.") else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) { items(goals) { goal -> Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clickable { selected = goal }) { Column(Modifier.padding(18.dp)) { Row { Text(goal.name, fontWeight = FontWeight.SemiBold, fontSize = 17.sp); Spacer(Modifier.weight(1f)); Text("${(goal.savedCents.toDouble() / goal.targetCents.coerceAtLeast(1) * 100).toInt().coerceAtMost(100)}%", color = Green) }; Spacer(Modifier.height(8.dp)); Text(money(goal.savedCents) + " of " + money(goal.targetCents), color = Muted, fontSize = 13.sp); Spacer(Modifier.height(12.dp)); LinearProgressIndicator(progress = { (goal.savedCents.toFloat() / goal.targetCents.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Green, trackColor = Color(0xFF303640)); Spacer(Modifier.height(10.dp)); Text("Tap to add or withdraw", color = Green, fontSize = 12.sp) } } } } }
    if (selected != null) MoveSavingsDialog(selected!!, onDismiss = { selected = null }, onMove = { amount, add -> onMove(selected!!, amount, add); selected = null })
}

@Composable private fun InsightsScreen(modifier: Modifier, income: Long, expenses: Long, tx: List<FinanceTransaction>, saved: Long, onExport: () -> Unit, onBudget: () -> Unit) {
    val categories = tx.filter { it.type == "EXPENSE" }.groupBy { it.category }.mapValues { e -> e.value.sumOf { it.amountCents } }.toList().sortedByDescending { it.second }
    Column(modifier.fillMaxSize().padding(20.dp)) { Text("Insights", fontSize = 28.sp, fontWeight = FontWeight.Bold); Text("A clearer view of your habits.", color = Muted); Spacer(Modifier.height(18.dp)); Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { MetricCard("Income", income, Modifier.weight(1f), Green); MetricCard("Expenses", expenses, Modifier.weight(1f), Red) }; Spacer(Modifier.height(12.dp)); MetricCard("Savings balance", saved, Modifier.fillMaxWidth(), Green); Spacer(Modifier.height(22.dp)); SectionTitle("Spending by category"); if (categories.isEmpty()) EmptyHint("Your category breakdown will appear here.") else categories.forEach { (category, amount) -> Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) { Row { Text(category); Spacer(Modifier.weight(1f)); Text(money(amount), color = Muted) }; LinearProgressIndicator(progress = { (amount.toFloat() / expenses.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().padding(top = 7.dp).height(6.dp), color = Green, trackColor = Panel) } }; Spacer(Modifier.height(18.dp)); OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.FileDownload, null); Spacer(Modifier.width(8.dp)); Text("Export transactions as CSV") }; OutlinedButton(onClick = onBudget, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Tune, null); Spacer(Modifier.width(8.dp)); Text("Manage spending limits") } }
}

@Composable private fun TransactionDialog(existing: FinanceTransaction?, onDismiss: () -> Unit, onSave: (FinanceTransaction) -> Unit) {
    var type by remember { mutableStateOf(existing?.type ?: "EXPENSE") }; var amount by remember { mutableStateOf(existing?.let { (it.amountCents / 100.0).toString() } ?: "") }; var category by remember { mutableStateOf(existing?.category ?: "Food") }; var description by remember { mutableStateOf(existing?.description ?: "") }
    val categories = if (type == "EXPENSE") listOf("Food", "Snacks", "Drinks", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Education", "Other") else listOf("Salary", "Freelance", "Business", "Gift", "Other")
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "New transaction" else "Edit transaction") }, text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { FilterChip(type == "EXPENSE", { type = "EXPENSE"; category = "Food" }, label = { Text("Expense") }); FilterChip(type == "INCOME", { type = "INCOME"; category = "Salary" }, label = { Text("Income") }) }; OutlinedTextField(amount, { amount = it }, label = { Text("Amount (LKR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true); Text("Category", color = Muted, fontSize = 12.sp); Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) { categories.take(5).forEach { FilterChip(category == it, { category = it }, label = { Text(it) }) } }; OutlinedTextField(category, { category = it }, label = { Text("Category / custom") }, singleLine = true); OutlinedTextField(description, { description = it }, label = { Text("Description") }, singleLine = true); Text("Date: ${date(existing?.dateMillis ?: System.currentTimeMillis())}", color = Muted, fontSize = 12.sp) } }, confirmButton = { TextButton(onClick = { val cents = amount.toBigDecimalOrNull()?.movePointRight(2)?.setScale(0, java.math.RoundingMode.HALF_UP)?.longValueExact(); if (cents != null && cents > 0 && category.isNotBlank()) onSave(FinanceTransaction(id = existing?.id ?: 0, type = type, amountCents = cents, category = category.trim(), description = description.trim(), dateMillis = existing?.dateMillis ?: System.currentTimeMillis())) }, enabled = (amount.toDoubleOrNull() ?: 0.0) > 0 && category.isNotBlank()) { Text("Save") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable private fun TransactionActionsDialog(item: FinanceTransaction, onDismiss: () -> Unit, onEdit: () -> Unit, onDelete: (FinanceTransaction) -> Unit) { AlertDialog(onDismissRequest = onDismiss, title = { Text(item.category) }, text = { Text("${money(item.amountCents)} · ${item.description}\n${date(item.dateMillis)}") }, confirmButton = { TextButton(onClick = onEdit) { Text("Edit") } }, dismissButton = { Row { TextButton(onClick = { onDelete(item) }) { Text("Delete", color = Red) }; TextButton(onClick = onDismiss) { Text("Close") } } }) }

@Composable private fun GoalDialog(onDismiss: () -> Unit, onSave: (String, Long) -> Unit) { var name by remember { mutableStateOf("") }; var target by remember { mutableStateOf("") }; AlertDialog(onDismissRequest = onDismiss, title = { Text("New savings goal") }, text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { OutlinedTextField(name, { name = it }, label = { Text("Goal name") }); OutlinedTextField(target, { target = it }, label = { Text("Target amount (LKR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)) } }, confirmButton = { TextButton(onClick = { parseMoney(target)?.let { if (name.isNotBlank()) onSave(name.trim(), it) } }) { Text("Create") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }) }

@Composable private fun MoveSavingsDialog(goal: SavingsGoal, onDismiss: () -> Unit, onMove: (Long, Boolean) -> Unit) { var amount by remember { mutableStateOf("") }; var add by remember { mutableStateOf(true) }; AlertDialog(onDismissRequest = onDismiss, title = { Text(goal.name) }, text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { Text("Saved: ${money(goal.savedCents)}", color = Muted); Row { FilterChip(add, { add = true }, label = { Text("Add money") }); Spacer(Modifier.width(8.dp)); FilterChip(!add, { add = false }, label = { Text("Withdraw") }) }; OutlinedTextField(amount, { amount = it }, label = { Text("Amount (LKR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)) } }, confirmButton = { TextButton(onClick = { parseMoney(amount)?.let { if (it > 0 && (add || it <= goal.savedCents)) onMove(it, add) } }) { Text("Confirm") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }) }

@Composable private fun BudgetDialog(settings: FinanceSettings, onDismiss: () -> Unit, onSave: (Long, Long) -> Unit) { var weekly by remember { mutableStateOf(if (settings.weeklyLimitCents == 0L) "" else (settings.weeklyLimitCents / 100.0).toString()) }; var monthly by remember { mutableStateOf(if (settings.monthlyLimitCents == 0L) "" else (settings.monthlyLimitCents / 100.0).toString()) }; AlertDialog(onDismissRequest = onDismiss, title = { Text("Spending limits") }, text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { OutlinedTextField(weekly, { weekly = it }, label = { Text("Weekly limit (LKR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)); OutlinedTextField(monthly, { monthly = it }, label = { Text("Monthly limit (LKR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)) } }, confirmButton = { TextButton(onClick = { onSave(parseMoney(weekly) ?: 0L, parseMoney(monthly) ?: 0L) }) { Text("Save") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }) }

@Composable private fun SmallMetric(label: String, amount: Long, color: Color) { Column { Text(label, color = Muted, fontSize = 11.sp); Text(money(amount), color = color, fontWeight = FontWeight.SemiBold, fontSize = 16.sp) } }
@Composable private fun MetricCard(label: String, amount: Long, modifier: Modifier, color: Color) { Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) { Text(label, color = Muted, fontSize = 12.sp); Spacer(Modifier.height(6.dp)); Text(money(amount), color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold) } } }
@Composable private fun OverviewLine(label: String, amount: Long, color: Color) { Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(8.dp).background(color, RoundedCornerShape(50))); Spacer(Modifier.width(8.dp)); Text(label, color = Muted); Spacer(Modifier.weight(1f)); Text(money(amount), fontWeight = FontWeight.SemiBold) } }
@Composable private fun SectionTitle(value: String) { Text(value, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) }
@Composable private fun EmptyHint(value: String) { Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) { Text(value, Modifier.padding(18.dp), color = Muted, fontSize = 13.sp) } }
@Composable private fun TransactionRow(item: FinanceTransaction, modifier: Modifier = Modifier) { Row(modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(38.dp).background(Color(0xFF252D35), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(if (item.type == "INCOME") Icons.Default.ArrowDownward else Icons.Default.ArrowUpward, null, tint = if (item.type == "INCOME") Green else Red) }; Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(item.category, fontWeight = FontWeight.SemiBold); Text(item.description.ifBlank { date(item.dateMillis) }, color = Muted, fontSize = 11.sp) }; Text((if (item.type == "INCOME") "+" else "−") + money(item.amountCents), color = if (item.type == "INCOME") Green else Red, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) } }
@Composable private fun fieldColors() = OutlinedTextFieldDefaults.colors(focusedBorderColor = Green, unfocusedBorderColor = Color(0xFF414852), focusedLabelColor = Green)
private fun money(cents: Long): String = "LKR " + String.format(Locale.US, "%,.2f", cents / 100.0)
private fun parseMoney(value: String): Long? = value.toBigDecimalOrNull()?.takeIf { it > java.math.BigDecimal.ZERO }?.movePointRight(2)?.setScale(0, java.math.RoundingMode.HALF_UP)?.longValueExact()
private fun date(millis: Long): String = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
