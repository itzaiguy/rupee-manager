package com.sithum.rupeemanager

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sithum.rupeemanager.data.FinanceMath
import com.sithum.rupeemanager.data.FinanceSettings
import com.sithum.rupeemanager.data.FinanceTransaction
import com.sithum.rupeemanager.data.FinanceViewModel
import com.sithum.rupeemanager.data.SavingsGoal
import com.sithum.rupeemanager.data.TodoTask
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val IncomeColor = Color(0xFF2EAD73)
private val ExpenseColor = Color(0xFFE36C6C)
private val DarkBackground = Color(0xFF080A0D)
private val DarkSurface = Color(0xFF12161B)
private val DarkElevated = Color(0xFF1B2128)
private val DarkOutline = Color(0xFF303842)
private val LightBackground = Color(0xFFF3F6FB)
private val LightSurface = Color(0xFFFFFFFF)
private val LightElevated = Color(0xFFEAF1FC)
private val LightBlue = Color(0xFF2563EB)
private val LightOutline = Color(0xFFD7E0ED)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val financeViewModel: FinanceViewModel = viewModel()
            RupeeApp(financeViewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RupeeApp(vm: FinanceViewModel) {
    val context = LocalContext.current
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val goals by vm.goals.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf(0) }
    var showAddTransaction by remember { mutableStateOf(false) }
    var showAddGoal by remember { mutableStateOf(false) }
    var showBudget by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showAddTask by remember { mutableStateOf(false) }
    var selectedTransaction by remember { mutableStateOf<FinanceTransaction?>(null) }
    var editingTransaction by remember { mutableStateOf<FinanceTransaction?>(null) }
    var editingTask by remember { mutableStateOf<TodoTask?>(null) }

    val isDark = (settings?.themeMode ?: "DARK") == "DARK"
    val scheme = if (isDark) darkColorScheme(
        primary = Color.White,
        onPrimary = Color(0xFF080A0D),
        secondary = Color(0xFFCAD2DC),
        onSecondary = Color(0xFF101419),
        background = DarkBackground,
        onBackground = Color(0xFFF5F7FA),
        surface = DarkSurface,
        onSurface = Color(0xFFF5F7FA),
        surfaceVariant = DarkElevated,
        onSurfaceVariant = Color(0xFFB5BEC9),
        outline = DarkOutline,
        error = ExpenseColor
    ) else lightColorScheme(
        primary = LightBlue,
        onPrimary = Color.White,
        secondary = Color(0xFFDBEAFE),
        onSecondary = Color(0xFF17366F),
        background = LightBackground,
        onBackground = Color(0xFF172033),
        surface = LightSurface,
        onSurface = Color(0xFF172033),
        surfaceVariant = LightElevated,
        onSurfaceVariant = Color(0xFF526078),
        outline = LightOutline,
        error = Color(0xFFCF4141)
    )
    MaterialTheme(colorScheme = scheme) {
        val incomeTotal = remember(transactions) { transactions.filter { it.type == "INCOME" }.sumOf { it.amountCents } }
        val expenseTotal = remember(transactions) { transactions.filter { it.type == "EXPENSE" }.sumOf { it.amountCents } }
        val savedTotal = remember(goals) { goals.sumOf { it.savedCents } }
        val opening = settings?.openingBalanceCents ?: 11_000_000L
        val available = FinanceMath.availableBalance(opening, incomeTotal, expenseTotal, savedTotal)
        val monthStart = remember { startOfMonth() }
        val weekStart = remember { startOfWeek() }
        val thisMonth = remember(transactions, monthStart) { transactions.filter { it.dateMillis >= monthStart } }
        val thisWeek = remember(transactions, weekStart) { transactions.filter { it.dateMillis >= weekStart } }
        val monthIncome = remember(thisMonth) { thisMonth.filter { it.type == "INCOME" }.sumOf { it.amountCents } }
        val monthExpenses = remember(thisMonth) { thisMonth.filter { it.type == "EXPENSE" }.sumOf { it.amountCents } }
        val weekExpenses = remember(thisWeek) { thisWeek.filter { it.type == "EXPENSE" }.sumOf { it.amountCents } }
        val foodWaste = remember(thisMonth) {
            thisMonth.filter { it.type == "EXPENSE" && it.category.trim().lowercase(Locale.ROOT) in setOf("food", "snacks", "drinks") }
                .sumOf { it.amountCents }
        }

        Scaffold(
            containerColor = scheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("RUPEE", fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 15.sp)
                            Text("PERSONAL FINANCE", color = scheme.onSurfaceVariant, fontSize = 9.sp, letterSpacing = 1.4.sp)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = scheme.background,
                        titleContentColor = scheme.onBackground
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = scheme.surface,
                    contentColor = scheme.onSurfaceVariant,
                    tonalElevation = 0.dp
                ) {
                    val destinations = listOf(
                        Triple("Home", Icons.Default.Home, 0),
                        Triple("Activity", Icons.Default.ReceiptLong, 1),
                        Triple("Tasks", Icons.Default.TaskAlt, 2),
                        Triple("Savings", Icons.Default.Savings, 3),
                        Triple("Insights", Icons.Default.Insights, 4)
                    )
                    destinations.forEach { (label, icon, index) ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = scheme.primary,
                                selectedTextColor = scheme.primary,
                                indicatorColor = scheme.secondary,
                                unselectedIconColor = scheme.onSurfaceVariant,
                                unselectedTextColor = scheme.onSurfaceVariant
                            )
                        )
                    }
                }
            },
            floatingActionButton = {
                when (tab) {
                    0, 1 -> FloatingActionButton(
                        onClick = { showAddTransaction = true },
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary
                    ) { Icon(Icons.Default.Add, contentDescription = "Add transaction") }
                    2 -> FloatingActionButton(
                        onClick = { showAddTask = true },
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary
                    ) { Icon(Icons.Default.Add, contentDescription = "Add task") }
                    3 -> FloatingActionButton(
                        onClick = { showAddGoal = true },
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary
                    ) { Icon(Icons.Default.Add, contentDescription = "Add savings goal") }
                }
            }
        ) { padding ->
            when (tab) {
                0 -> DashboardScreen(
                    Modifier.padding(padding), available, incomeTotal, expenseTotal, savedTotal,
                    monthIncome, monthExpenses, foodWaste, weekExpenses,
                    settings?.weeklyLimitCents ?: 0L, settings?.monthlyLimitCents ?: 0L,
                    transactions.take(5), tasks.filter { !it.isCompleted }.take(3),
                    onAddExpense = { showAddTransaction = true }, onAddTask = { showAddTask = true },
                    onOpenActivity = { tab = 1 }, onOpenTasks = { tab = 2 },
                    onSelectTransaction = { selectedTransaction = it }, onBudget = { showBudget = true }
                )
                1 -> TransactionsScreen(Modifier.padding(padding), transactions, onSelect = { selectedTransaction = it })
                2 -> TasksScreen(
                    Modifier.padding(padding), tasks,
                    onToggle = { vm.updateTask(it.copy(isCompleted = !it.isCompleted)) },
                    onEdit = { editingTask = it }, onDelete = { vm.deleteTask(it) }, onAdd = { showAddTask = true }
                )
                3 -> SavingsScreen(
                    Modifier.padding(padding), goals, savedTotal,
                    onAdd = { showAddGoal = true },
                    onMove = { goal, amount, add -> vm.moveSavings(goal, amount, add) }
                )
                else -> InsightsScreen(
                    Modifier.padding(padding), thisMonth, transactions, weekExpenses, monthExpenses, foodWaste,
                    onBudget = { showBudget = true }, onExport = { exportTransactions(context, transactions) }
                )
            }
        }

        if (showAddTransaction) {
            TransactionEditorDialog(
                existing = null,
                onDismiss = { showAddTransaction = false },
                onSave = { vm.saveTransaction(it); showAddTransaction = false }
            )
        }
        if (editingTransaction != null) {
            TransactionEditorDialog(
                existing = editingTransaction,
                onDismiss = { editingTransaction = null },
                onSave = { vm.saveTransaction(it); editingTransaction = null }
            )
        }
        if (selectedTransaction != null) {
            TransactionOptionsDialog(
                item = selectedTransaction!!,
                onDismiss = { selectedTransaction = null },
                onEdit = { editingTransaction = selectedTransaction; selectedTransaction = null },
                onDelete = { vm.deleteTransaction(selectedTransaction!!); selectedTransaction = null }
            )
        }
        if (showAddGoal) {
            GoalEditorDialog(onDismiss = { showAddGoal = false }, onSave = { name, amount -> vm.addGoal(name, amount); showAddGoal = false })
        }
        if (showBudget) {
            BudgetEditorDialog(
                settings ?: FinanceSettings(),
                onDismiss = { showBudget = false },
                onSave = { weekly, monthly -> vm.saveBudgets(weekly, monthly); showBudget = false }
            )
        }
        if (showAddTask) {
            TaskEditorDialog(null, onDismiss = { showAddTask = false }, onSave = { vm.addTask(it); showAddTask = false })
        }
        if (editingTask != null) {
            TaskEditorDialog(editingTask, onDismiss = { editingTask = null }, onSave = { vm.updateTask(it); editingTask = null })
        }
        if (showSettings) {
            SettingsDialog(
                darkMode = isDark,
                onThemeChange = { vm.setTheme(if (it) "DARK" else "LIGHT") },
                onExport = { exportTransactions(context, transactions) },
                onDismiss = { showSettings = false }
            )
        }
    }
}

@Composable
private fun DashboardScreen(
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
                Text("Your overview", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("A clear picture of your money.", color = scheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = scheme.surfaceVariant)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AVAILABLE BALANCE", color = scheme.onSurfaceVariant, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.SemiBold)
                    Text(money(balance), fontSize = 31.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    Text("Spendable money · LKR", color = scheme.onSurfaceVariant, fontSize = 12.sp)
                    Divider(color = scheme.outline.copy(alpha = 0.55f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        CompactMetric("Income", income, IncomeColor)
                        CompactMetric("Expenses", expenses, ExpenseColor)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction("Add expense", Icons.Default.ArrowUpward, Modifier.weight(1f), onAddExpense)
                QuickAction("Add task", Icons.Default.CheckCircle, Modifier.weight(1f), onAddTask)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Total saved", saved, Modifier.weight(1f), scheme.primary)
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
                    Row(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(scheme.surface)) {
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
                    Divider(color = scheme.outline.copy(alpha = 0.45f))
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
            if (openTasks.isEmpty()) EmptyState("No open tasks. Add one whenever something needs doing.")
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
                        if (index != openTasks.lastIndex) Divider(color = scheme.outline.copy(alpha = 0.35f))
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
            TransactionRow(item, Modifier.clickable { onSelectTransaction(item) })
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun TransactionsScreen(modifier: Modifier, tx: List<FinanceTransaction>, onSelect: (FinanceTransaction) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }
    val filtered = remember(tx, query, filter) {
        tx.filter { item ->
            val matchesQuery = "${item.category} ${item.description} ${item.type}".contains(query.trim(), ignoreCase = true)
            val matchesType = filter == "ALL" || item.type == filter
            matchesQuery && matchesType
        }
    }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Column(Modifier.padding(top = 12.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Activity", fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Your income and spending history.", color = scheme.onSurfaceVariant, fontSize = 13.sp)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search by category or note") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(vertical = 10.dp)) {
            listOf("ALL" to "All", "EXPENSE" to "Expenses", "INCOME" to "Income").forEach { (value, label) ->
                FilterChip(selected = filter == value, onClick = { filter = value }, label = { Text(label) })
            }
        }
        if (filtered.isEmpty()) {
            EmptyState("No transactions match this search.", Modifier.padding(top = 16.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(filtered, key = { it.id }, contentType = { "transaction" }) { item -> TransactionRow(item, Modifier.clickable { onSelect(item) }) }
            }
        }
    }
}

@Composable
private fun TasksScreen(
    modifier: Modifier,
    tasks: List<TodoTask>,
    onToggle: (TodoTask) -> Unit,
    onEdit: (TodoTask) -> Unit,
    onDelete: (TodoTask) -> Unit,
    onAdd: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var filter by remember { mutableStateOf("OPEN") }
    val visibleTasks = remember(tasks, filter) {
        when (filter) {
            "DONE" -> tasks.filter { it.isCompleted }
            "ALL" -> tasks
            else -> tasks.filter { !it.isCompleted }
        }
    }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Column(Modifier.padding(top = 12.dp, bottom = 8.dp)) {
            Text("Tasks", fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Keep your plans and small responsibilities in one place.", color = scheme.onSurfaceVariant, fontSize = 13.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 10.dp)) {
            listOf("OPEN" to "To do", "ALL" to "All", "DONE" to "Completed").forEach { (key, label) ->
                FilterChip(selected = filter == key, onClick = { filter = key }, label = { Text(label) })
            }
        }
        if (visibleTasks.isEmpty()) {
            EmptyState(
                when (filter) {
                    "DONE" -> "Completed tasks will appear here."
                    "ALL" -> "Your task list is empty. Add your first task."
                    else -> "You're all caught up. Add a task when something comes up."
                },
                Modifier.padding(top = 12.dp)
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(visibleTasks, key = { it.id }, contentType = { "task" }) { task ->
                    TaskRow(task, onToggle = { onToggle(task) }, onEdit = { onEdit(task) }, onDelete = { onDelete(task) })
                }
            }
        }
    }
}

@Composable
private fun SavingsScreen(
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
            Card(colors = CardDefaults.cardColors(containerColor = scheme.surfaceVariant), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text("TOTAL SAVED", color = scheme.onSurfaceVariant, letterSpacing = 1.4.sp, fontSize = 10.sp)
                    Text(money(totalSaved), fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 7.dp))
                    Text("Kept separate from your available balance", color = scheme.onSurfaceVariant, fontSize = 11.sp)
                }
            }
        }
        if (goals.isEmpty()) {
            item { EmptyState("Create a savings goal, set a target and move money into it when you're ready.") }
        } else {
            items(goals, key = { it.id }, contentType = { "goal" }) { goal ->
                val progress = (goal.savedCents.toDouble() / goal.targetCents.coerceAtLeast(1L)).toFloat().coerceIn(0f, 1f)
                PanelCard(modifier = Modifier.clickable { activeGoal = goal }) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(goal.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text("${money(goal.savedCents)} of ${money(goal.targetCents)}", color = scheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                            Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Bold, color = scheme.primary)
                        }
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape))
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

@Composable
private fun InsightsScreen(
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
        if (categories.isEmpty()) item { EmptyState("Category insights will appear after you record expenses.") }
        items(categories, key = { it.first }, contentType = { "category" }) { (category, amount) ->
            val fraction = (amount.toDouble() / monthExpenses.coerceAtLeast(1L)).toFloat().coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(category, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Text(money(amount), color = scheme.onSurfaceVariant, fontSize = 12.sp)
                }
                LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape))
            }
        }
        item {
            OutlinedButton(onClick = onBudget, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Tune, null); Spacer(Modifier.width(8.dp)); Text("Manage spending limits") }
            OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text("Export transactions as CSV") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun TransactionEditorDialog(
    existing: FinanceTransaction?,
    onDismiss: () -> Unit,
    onSave: (FinanceTransaction) -> Unit
) {
    var type by remember(existing?.id) { mutableStateOf(existing?.type ?: "EXPENSE") }
    var amount by remember(existing?.id) { mutableStateOf(existing?.let { BigDecimal.valueOf(it.amountCents, 2).toPlainString() } ?: "") }
    var category by remember(existing?.id) { mutableStateOf(existing?.category ?: "Food") }
    var description by remember(existing?.id) { mutableStateOf(existing?.description ?: "") }
    var dateMillis by remember(existing?.id) { mutableStateOf(existing?.dateMillis ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val categories = if (type == "EXPENSE") {
        listOf("Food", "Snacks", "Drinks", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Education", "Subscriptions", "Personal", "Other")
    } else {
        listOf("Salary", "Freelance", "Business", "Gift", "Refund", "Other")
    }
    val parsed = FinanceMath.parseAmountCents(amount)
    ResponsiveFormDialog(
        title = if (existing == null) "New transaction" else "Edit transaction",
        confirmLabel = "Save",
        confirmEnabled = parsed != null && category.isNotBlank(),
        onDismiss = onDismiss,
        onConfirm = {
            val cents = FinanceMath.parseAmountCents(amount)
            if (cents != null && category.isNotBlank()) {
                onSave(FinanceTransaction(
                    id = existing?.id ?: 0,
                    type = type,
                    amountCents = cents,
                    category = category.trim(),
                    description = description.trim(),
                    dateMillis = dateMillis
                ))
            }
        }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChip(selected = type == "EXPENSE", onClick = { type = "EXPENSE"; category = "Food" }, label = { Text("Expense") })
            FilterChip(selected = type == "INCOME", onClick = { type = "INCOME"; category = "Salary" }, label = { Text("Income") })
        }
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Amount") },
            prefix = { Text("LKR ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            isError = amount.isNotBlank() && parsed == null
        )
        Text("CATEGORY", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            maxItemsInEachRow = 3
        ) {
            categories.forEach { option ->
                FilterChip(selected = category == option, onClick = { category = option }, label = { Text(option, maxLines = 1) })
            }
        }
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Category name") },
            singleLine = true
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Description (optional)") },
            minLines = 2,
            maxLines = 3
        )
        OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.CalendarMonth, null); Spacer(Modifier.width(8.dp)); Text(date(dateMillis))
        }
    }
    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { state.selectedDateMillis?.let { dateMillis = it }; showDatePicker = false }) { Text("Select") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state, showModeToggle = false) }
    }
}

@Composable
private fun TransactionOptionsDialog(item: FinanceTransaction, onDismiss: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    ResponsiveFormDialog(
        title = item.category,
        confirmLabel = "Edit",
        confirmEnabled = true,
        onDismiss = onDismiss,
        onConfirm = onEdit,
        cancelLabel = "Delete",
        onCancel = onDelete
    ) {
        Text(money(item.amountCents), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = if (item.type == "INCOME") IncomeColor else ExpenseColor)
        Text(if (item.type == "INCOME") "Income" else "Expense", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        if (item.description.isNotBlank()) Text(item.description)
        Text(date(item.dateMillis), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}

@Composable
private fun GoalEditorDialog(onDismiss: () -> Unit, onSave: (String, Long) -> Unit) {
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    val parsed = FinanceMath.parseAmountCents(target)
    ResponsiveFormDialog("New savings goal", "Create", parsed != null && name.isNotBlank(), onDismiss, {
        if (parsed != null && name.isNotBlank()) onSave(name.trim(), parsed)
    }) {
        OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Goal name") }, singleLine = true)
        OutlinedTextField(target, { target = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Target amount") }, prefix = { Text("LKR ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
    }
}

@Composable
private fun SavingsMoveDialog(goal: SavingsGoal, onDismiss: () -> Unit, onMove: (Long, Boolean) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var add by remember { mutableStateOf(true) }
    val parsed = FinanceMath.parseAmountCents(amount)
    val valid = parsed != null && (add || (parsed <= goal.savedCents))
    ResponsiveFormDialog("${goal.name}", "Confirm", valid, onDismiss, {
        if (parsed != null && (add || parsed <= goal.savedCents)) onMove(parsed, add)
    }) {
        Text("Currently saved", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Text(money(goal.savedCents), fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(add, { add = true }, label = { Text("Add money") })
            FilterChip(!add, { add = false }, label = { Text("Withdraw") })
        }
        OutlinedTextField(amount, { amount = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Amount") }, prefix = { Text("LKR ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, isError = amount.isNotBlank() && !valid)
        if (!add && parsed != null && parsed > goal.savedCents) Text("You can't withdraw more than this goal contains.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
    }
}

@Composable
private fun BudgetEditorDialog(settings: FinanceSettings, onDismiss: () -> Unit, onSave: (Long, Long) -> Unit) {
    var weekly by remember(settings.id) { mutableStateOf(if (settings.weeklyLimitCents == 0L) "" else BigDecimal.valueOf(settings.weeklyLimitCents, 2).toPlainString()) }
    var monthly by remember(settings.id) { mutableStateOf(if (settings.monthlyLimitCents == 0L) "" else BigDecimal.valueOf(settings.monthlyLimitCents, 2).toPlainString()) }
    val weeklyValid = weekly.isBlank() || FinanceMath.parseAmountCents(weekly) != null
    val monthlyValid = monthly.isBlank() || FinanceMath.parseAmountCents(monthly) != null
    ResponsiveFormDialog("Spending limits", "Save", weeklyValid && monthlyValid, onDismiss, {
        onSave(FinanceMath.parseAmountCents(weekly) ?: 0L, FinanceMath.parseAmountCents(monthly) ?: 0L)
    }) {
        Text("Leave a field empty to turn that limit off.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        OutlinedTextField(weekly, { weekly = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Weekly limit") }, prefix = { Text("LKR ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        OutlinedTextField(monthly, { monthly = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Monthly limit") }, prefix = { Text("LKR ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditorDialog(existing: TodoTask?, onDismiss: () -> Unit, onSave: (TodoTask) -> Unit) {
    var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var notes by remember(existing?.id) { mutableStateOf(existing?.notes ?: "") }
    var priority by remember(existing?.id) { mutableStateOf(existing?.priority ?: "NORMAL") }
    var dueDate by remember(existing?.id) { mutableStateOf(existing?.dueDateMillis) }
    var showDatePicker by remember { mutableStateOf(false) }
    ResponsiveFormDialog(
        title = if (existing == null) "New task" else "Edit task",
        confirmLabel = if (existing == null) "Add task" else "Save",
        confirmEnabled = title.isNotBlank(),
        onDismiss = onDismiss,
        onConfirm = {
            if (title.isNotBlank()) onSave(TodoTask(
                id = existing?.id ?: 0,
                title = title.trim(),
                notes = notes.trim(),
                dueDateMillis = dueDate,
                priority = priority,
                isCompleted = existing?.isCompleted ?: false,
                createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
            ))
        }
    ) {
        OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Task") }, singleLine = true)
        OutlinedTextField(notes, { notes = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Notes (optional)") }, minLines = 2, maxLines = 3)
        Text("PRIORITY", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("LOW", "NORMAL", "HIGH").forEach { value ->
                FilterChip(priority == value, { priority = value }, label = { Text(value.lowercase().replaceFirstChar { it.uppercase() }) })
            }
        }
        OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.CalendarMonth, null); Spacer(Modifier.width(8.dp)); Text(dueDate?.let { date(it) } ?: "Add due date")
        }
        if (dueDate != null) TextButton(onClick = { dueDate = null }) { Text("Remove due date") }
    }
    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dueDate ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { dueDate = state.selectedDateMillis; showDatePicker = false }) { Text("Select") } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state, showModeToggle = false) }
    }
}

@Composable
private fun SettingsDialog(darkMode: Boolean, onThemeChange: (Boolean) -> Unit, onExport: () -> Unit, onDismiss: () -> Unit) {
    ResponsiveFormDialog("Settings", "Done", true, onDismiss, onDismiss) {
        Text("APPEARANCE", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = darkMode, onClick = { onThemeChange(true) }, label = { Text("Dark") })
            FilterChip(selected = !darkMode, onClick = { onThemeChange(false) }, label = { Text("Light") })
        }
        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        Text("DATA", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text("Export transactions as CSV") }
        Text("Your finance records and tasks are stored locally on this device. The app works offline.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Text("Available balance = opening balance + income − expenses − savings.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Text("Rupee · Personal Finance · v1.1", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
    }
}

@Composable
private fun ResponsiveFormDialog(
    title: String,
    confirmLabel: String,
    confirmEnabled: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    cancelLabel: String = "Cancel",
    onCancel: () -> Unit = onDismiss,
    body: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val maxDialogHeight = (configuration.screenHeightDp.dp - 100.dp).coerceAtLeast(280.dp)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier.fillMaxWidth().imePadding().padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp).heightIn(max = maxDialogHeight),
                shape = RoundedCornerShape(26.dp),
                color = scheme.surface,
                tonalElevation = 8.dp
            ) {
                Column(Modifier.fillMaxWidth().heightIn(max = maxDialogHeight)) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 22.dp, end = 16.dp, top = 20.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
                    }
                    Column(
                        modifier = Modifier.weight(1f, fill = false).fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(13.dp),
                        content = body
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onCancel) { Text(cancelLabel, color = if (cancelLabel == "Delete") scheme.error else scheme.primary) }
                        Button(onClick = onConfirm, enabled = confirmEnabled, colors = ButtonDefaults.buttonColors(containerColor = scheme.primary, contentColor = scheme.onPrimary)) {
                            Text(confirmLabel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskRow(task: TodoTask, onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    PanelCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = task.isCompleted, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f).clickable { onEdit() }.padding(vertical = 3.dp)) {
                Text(
                    task.title,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (task.isCompleted) scheme.onSurfaceVariant else scheme.onSurface
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(task.dueDateMillis?.let { "Due ${date(it)}" } ?: "No due date", color = scheme.onSurfaceVariant, fontSize = 10.sp)
                    PriorityLabel(task.priority)
                }
                if (task.notes.isNotBlank()) Text(task.notes, color = scheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit task", tint = scheme.onSurfaceVariant) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete task", tint = scheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun TransactionRow(item: FinanceTransaction, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(scheme.surface).padding(horizontal = 13.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(scheme.surfaceVariant), contentAlignment = Alignment.Center) {
            Icon(
                if (item.type == "INCOME") Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                contentDescription = null,
                tint = if (item.type == "INCOME") IncomeColor else ExpenseColor,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(item.category, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.description.ifBlank { date(item.dateMillis) }, color = scheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            (if (item.type == "INCOME") "+" else "−") + money(item.amountCents),
            color = if (item.type == "INCOME") IncomeColor else ExpenseColor,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun SevenDayBarChart(data: List<Pair<String, Long>>) {
    val scheme = MaterialTheme.colorScheme
    val max = data.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L
    Canvas(Modifier.fillMaxWidth().height(112.dp)) {
        val barSpace = size.width / (data.size * 1.65f)
        val barWidth = barSpace * 0.78f
        data.forEachIndexed { index, pair ->
            val left = index * (size.width / data.size) + ((size.width / data.size) - barWidth) / 2f
            val barHeight = (pair.second.toDouble() / max.toDouble()).toFloat().coerceIn(0f, 1f) * (size.height - 6.dp.toPx())
            drawRoundRect(
                color = scheme.primary.copy(alpha = if (pair.second == 0L) 0.12f else 0.88f),
                topLeft = androidx.compose.ui.geometry.Offset(left, size.height - barHeight),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight.coerceAtLeast(3.dp.toPx())),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(7.dp.toPx())
            )
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        data.forEach { (label, _) -> Text(label, fontSize = 9.sp, color = scheme.onSurfaceVariant) }
    }
}

@Composable
private fun QuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    OutlinedButton(onClick = onClick, modifier = modifier.height(48.dp), contentPadding = PaddingValues(horizontal = 8.dp)) {
        Icon(icon, null, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
private fun CompactMetric(label: String, amount: Long, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Text(money(amount), color = color, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
    }
}

@Composable
private fun MetricCard(label: String, amount: Long, modifier: Modifier, color: Color) {
    PanelCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Text(money(amount), color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun BudgetProgress(label: String, spent: Long, limit: Long) {
    val scheme = MaterialTheme.colorScheme
    val progress = if (limit > 0) (spent.toDouble() / limit.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
    val warning = limit > 0 && spent >= limit * 0.8
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(if (limit > 0) "${(progress * 100).toInt()}%" else "Not set", color = if (warning) ExpenseColor else scheme.onSurfaceVariant, fontSize = 11.sp)
        }
        if (limit > 0) {
            Text("${money(spent)} of ${money(limit)}", color = scheme.onSurfaceVariant, fontSize = 11.sp)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = if (spent > limit) ExpenseColor else scheme.primary
            )
            if (spent > limit) Text("Limit exceeded by ${money(spent - limit)}", color = ExpenseColor, fontSize = 11.sp)
            else if (warning) Text("You're getting close to this limit.", color = ExpenseColor, fontSize = 11.sp)
        } else Text("Set a ${label.lowercase()} to track your spending.", color = scheme.onSurfaceVariant, fontSize = 11.sp)
    }
}

@Composable
private fun OverviewLine(label: String, amount: Long, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        Text(money(amount), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun PanelCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        content = { Column(Modifier.padding(16.dp), content = content) }
    )
}

@Composable
private fun EmptyState(text: String, modifier: Modifier = Modifier) {
    PanelCard(modifier) {
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
    }
}

@Composable
private fun PriorityLabel(priority: String) {
    val color = when (priority) {
        "HIGH" -> ExpenseColor
        "LOW" -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.primary
    }
    Text(priority.lowercase().replaceFirstChar { it.uppercase() }, color = color, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
}

private fun exportTransactions(context: android.content.Context, transactions: List<FinanceTransaction>) {
    val csv = buildString {
        append("Date,Type,Category,Description,Amount LKR\n")
        transactions.forEach { item ->
            val safeCategory = item.category.replace("\"", "\"\"")
            val safeDescription = item.description.replace("\"", "\"\"")
            append("${date(item.dateMillis)},${item.type},\"$safeCategory\",\"$safeDescription\",${BigDecimal.valueOf(item.amountCents, 2).toPlainString()}\n")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "Rupee transactions.csv")
        putExtra(Intent.EXTRA_TEXT, csv)
    }
    context.startActivity(Intent.createChooser(intent, "Export transactions"))
}

private fun money(cents: Long): String {
    val formatter = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))
    return "LKR " + formatter.format(BigDecimal.valueOf(cents, 2))
}

private fun date(millis: Long): String = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))

private fun startOfMonth(): Long = Calendar.getInstance().apply {
    set(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun startOfWeek(): Long = Calendar.getInstance().apply {
    firstDayOfWeek = Calendar.MONDAY
    set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun lastSevenDayTotals(transactions: List<FinanceTransaction>): List<Pair<String, Long>> {
    val calendar = Calendar.getInstance()
    val output = ArrayList<Pair<String, Long>>(7)
    calendar.add(Calendar.DAY_OF_YEAR, -6)
    repeat(7) {
        val dayStart = calendar.clone() as Calendar
        dayStart.set(Calendar.HOUR_OF_DAY, 0)
        dayStart.set(Calendar.MINUTE, 0)
        dayStart.set(Calendar.SECOND, 0)
        dayStart.set(Calendar.MILLISECOND, 0)
        val start = dayStart.timeInMillis
        val dayEnd = start + 24L * 60L * 60L * 1000L
        val total = transactions.filter { it.type == "EXPENSE" && it.dateMillis >= start && it.dateMillis < dayEnd }.sumOf { it.amountCents }
        output += SimpleDateFormat("EE", Locale.getDefault()).format(Date(start)) to total
        calendar.add(Calendar.DAY_OF_YEAR, 1)
    }
    return output
}
