package com.sithum.rupeemanager.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sithum.rupeemanager.data.FinanceMath
import com.sithum.rupeemanager.data.FinanceSettings
import com.sithum.rupeemanager.data.FinanceTransaction
import com.sithum.rupeemanager.data.FinanceViewModel
import com.sithum.rupeemanager.data.TodoTask
import com.sithum.rupeemanager.ui.dialogs.BudgetEditorDialog
import com.sithum.rupeemanager.ui.dialogs.GoalEditorDialog
import com.sithum.rupeemanager.ui.dialogs.SettingsDialog
import com.sithum.rupeemanager.ui.dialogs.TaskEditorDialog
import com.sithum.rupeemanager.ui.dialogs.TransactionEditorDialog
import com.sithum.rupeemanager.ui.screens.DashboardScreen
import com.sithum.rupeemanager.ui.screens.InsightsScreen
import com.sithum.rupeemanager.ui.screens.SavingsScreen
import com.sithum.rupeemanager.ui.screens.TasksScreen
import com.sithum.rupeemanager.ui.screens.TransactionsScreen
import com.sithum.rupeemanager.ui.theme.RupeeMotion
import com.sithum.rupeemanager.ui.theme.RupeeShapes
import com.sithum.rupeemanager.ui.theme.RupeeTypography
import com.sithum.rupeemanager.ui.theme.rupeeDarkColorScheme
import com.sithum.rupeemanager.ui.theme.rupeeLightColorScheme
import com.sithum.rupeemanager.ui.util.exportTransactions
import com.sithum.rupeemanager.ui.util.startOfMonth
import com.sithum.rupeemanager.ui.util.startOfWeek
import kotlinx.coroutines.launch
import java.util.Locale

/** One destination in the bottom navigation bar. */
private data class Destination(val label: String, val icon: ImageVector, val index: Int)

private val Destinations = listOf(
    Destination("Home", Icons.Default.Home, 0),
    Destination("Activity", Icons.Default.ReceiptLong, 1),
    Destination("Tasks", Icons.Default.TaskAlt, 2),
    Destination("Savings", Icons.Default.Savings, 3),
    Destination("Insights", Icons.Default.Insights, 4)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RupeeApp(vm: FinanceViewModel) {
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
    var editingTransaction by remember { mutableStateOf<FinanceTransaction?>(null) }
    var editingTask by remember { mutableStateOf<TodoTask?>(null) }

    val isDark = (settings?.themeMode ?: "DARK") == "DARK"
    // Built once per theme toggle, not on every recomposition — MaterialTheme.colorScheme is read
    // by nearly every composable in the app, so handing it a fresh object on every recomposition
    // forces needless work throughout the whole tree. This was the main source of the lag.
    val scheme = remember(isDark) { if (isDark) rupeeDarkColorScheme() else rupeeLightColorScheme() }

    MaterialTheme(colorScheme = scheme, shapes = RupeeShapes, typography = RupeeTypography) {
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
        val recentTransactions = remember(transactions) { transactions.take(5) }
        val openTasks = remember(tasks) { tasks.filter { !it.isCompleted }.take(3) }

        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        fun deleteTransactionWithUndo(item: FinanceTransaction) {
            vm.deleteTransaction(item)
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Transaction deleted",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) vm.restoreTransaction(item)
            }
        }

        fun deleteTaskWithUndo(task: TodoTask) {
            vm.deleteTask(task)
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Task deleted",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) vm.restoreTask(task)
            }
        }

        Scaffold(
            containerColor = scheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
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
                NavigationBar(containerColor = scheme.surfaceContainer, contentColor = scheme.onSurfaceVariant, tonalElevation = 0.dp) {
                    Destinations.forEach { destination ->
                        val selected = tab == destination.index
                        val iconScale by animateFloatAsState(if (selected) 1.12f else 1f, animationSpec = RupeeMotion.Snappy, label = "nav-icon-scale")
                        NavigationBarItem(
                            selected = selected,
                            onClick = { tab = destination.index },
                            icon = {
                                Icon(
                                    destination.icon,
                                    contentDescription = destination.label,
                                    modifier = Modifier.graphicsLayer(scaleX = iconScale, scaleY = iconScale)
                                )
                            },
                            label = { Text(destination.label, fontSize = 10.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = scheme.primary,
                                selectedTextColor = scheme.primary,
                                indicatorColor = scheme.primary.copy(alpha = 0.16f),
                                unselectedIconColor = scheme.onSurfaceVariant,
                                unselectedTextColor = scheme.onSurfaceVariant
                            )
                        )
                    }
                }
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = tab != 4,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.7f),
                    exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.7f)
                ) {
                    FloatingActionButton(
                        onClick = {
                            when (tab) {
                                0, 1 -> showAddTransaction = true
                                2 -> showAddTask = true
                                3 -> showAddGoal = true
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary
                    ) { Icon(Icons.Default.Add, contentDescription = "Add") }
                }
            }
        ) { padding ->
            AnimatedContent(
                targetState = tab,
                // Kept short and fade-only: AnimatedContent keeps both the outgoing and incoming
                // screen composed for the duration of the transition, so a long or multi-part
                // animation here (previously a slide + fade) means two full lists briefly doing
                // layout work at once. A quick fade keeps the polish without that overlap cost.
                transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                label = "tab-content"
            ) { targetTab ->
                when (targetTab) {
                    0 -> DashboardScreen(
                        Modifier.padding(padding), available, incomeTotal, expenseTotal, savedTotal,
                        monthIncome, monthExpenses, foodWaste, weekExpenses,
                        settings?.weeklyLimitCents ?: 0L, settings?.monthlyLimitCents ?: 0L,
                        recentTransactions, openTasks,
                        onAddExpense = { showAddTransaction = true }, onAddTask = { showAddTask = true },
                        onOpenActivity = { tab = 1 }, onOpenTasks = { tab = 2 },
                        onSelectTransaction = { editingTransaction = it }, onBudget = { showBudget = true }
                    )
                    1 -> TransactionsScreen(
                        Modifier.padding(padding), transactions,
                        onSelect = { editingTransaction = it },
                        onDelete = { deleteTransactionWithUndo(it) }
                    )
                    2 -> TasksScreen(
                        Modifier.padding(padding), tasks,
                        onToggle = { vm.updateTask(it.copy(isCompleted = !it.isCompleted)) },
                        onEdit = { editingTask = it },
                        onDelete = { deleteTaskWithUndo(it) },
                        onAdd = { showAddTask = true }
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
        }

        if (showAddTransaction) {
            TransactionEditorDialog(
                existing = null,
                onDismiss = { showAddTransaction = false },
                onSave = { vm.saveTransaction(it); showAddTransaction = false }
            )
        }
        if (editingTransaction != null) {
            val current = editingTransaction
            TransactionEditorDialog(
                existing = current,
                onDismiss = { editingTransaction = null },
                onSave = { vm.saveTransaction(it); editingTransaction = null },
                onDelete = {
                    current?.let { deleteTransactionWithUndo(it) }
                    editingTransaction = null
                }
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
