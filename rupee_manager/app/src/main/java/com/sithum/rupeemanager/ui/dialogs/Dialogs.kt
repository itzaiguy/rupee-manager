package com.sithum.rupeemanager.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithum.rupeemanager.data.FinanceMath
import com.sithum.rupeemanager.data.FinanceSettings
import com.sithum.rupeemanager.data.FinanceTransaction
import com.sithum.rupeemanager.data.SavingsGoal
import com.sithum.rupeemanager.data.TodoTask
import com.sithum.rupeemanager.ui.util.date
import com.sithum.rupeemanager.ui.util.money
import java.math.BigDecimal

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionEditorDialog(
    existing: FinanceTransaction?,
    onDismiss: () -> Unit,
    onSave: (FinanceTransaction) -> Unit,
    onDelete: (() -> Unit)? = null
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
                onSave(
                    FinanceTransaction(
                        id = existing?.id ?: 0,
                        type = type,
                        amountCents = cents,
                        category = category.trim(),
                        description = description.trim(),
                        dateMillis = dateMillis
                    )
                )
            }
        },
        cancelLabel = if (existing != null && onDelete != null) "Delete" else "Cancel",
        onCancel = if (existing != null && onDelete != null) onDelete else onDismiss
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("EXPENSE" to "Expense", "INCOME" to "Income").forEachIndexed { index, pair ->
                val (value, label) = pair
                SegmentedButton(
                    selected = type == value,
                    onClick = { type = value; category = if (value == "EXPENSE") "Food" else "Salary" },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = 2)
                ) { Text(label) }
            }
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
internal fun GoalEditorDialog(onDismiss: () -> Unit, onSave: (String, Long) -> Unit) {
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    val parsed = FinanceMath.parseAmountCents(target)
    ResponsiveFormDialog("New savings goal", "Create", parsed != null && name.isNotBlank(), onDismiss, {
        if (parsed != null && name.isNotBlank()) onSave(name.trim(), parsed)
    }) {
        OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Goal name") }, singleLine = true)
        OutlinedTextField(
            target, { target = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Target amount") },
            prefix = { Text("LKR ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SavingsMoveDialog(goal: SavingsGoal, onDismiss: () -> Unit, onMove: (Long, Boolean) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var add by remember { mutableStateOf(true) }
    val parsed = FinanceMath.parseAmountCents(amount)
    val valid = parsed != null && (add || (parsed <= goal.savedCents))
    ResponsiveFormDialog(goal.name, "Confirm", valid, onDismiss, {
        if (parsed != null && (add || parsed <= goal.savedCents)) onMove(parsed, add)
    }) {
        Text("Currently saved", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Text(money(goal.savedCents), fontSize = 23.sp, fontWeight = FontWeight.Bold)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(selected = add, onClick = { add = true }, shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)) {
                Text("Add money")
            }
            SegmentedButton(selected = !add, onClick = { add = false }, shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)) {
                Text("Withdraw")
            }
        }
        OutlinedTextField(
            amount, { amount = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Amount") },
            prefix = { Text("LKR ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true,
            isError = amount.isNotBlank() && !valid
        )
        if (!add && parsed != null && parsed > goal.savedCents) {
            Text("You can't withdraw more than this goal contains.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
    }
}

@Composable
internal fun BudgetEditorDialog(settings: FinanceSettings, onDismiss: () -> Unit, onSave: (Long, Long) -> Unit) {
    var weekly by remember(settings.id) { mutableStateOf(if (settings.weeklyLimitCents == 0L) "" else BigDecimal.valueOf(settings.weeklyLimitCents, 2).toPlainString()) }
    var monthly by remember(settings.id) { mutableStateOf(if (settings.monthlyLimitCents == 0L) "" else BigDecimal.valueOf(settings.monthlyLimitCents, 2).toPlainString()) }
    val weeklyValid = weekly.isBlank() || FinanceMath.parseAmountCents(weekly) != null
    val monthlyValid = monthly.isBlank() || FinanceMath.parseAmountCents(monthly) != null
    ResponsiveFormDialog("Spending limits", "Save", weeklyValid && monthlyValid, onDismiss, {
        onSave(FinanceMath.parseAmountCents(weekly) ?: 0L, FinanceMath.parseAmountCents(monthly) ?: 0L)
    }) {
        Text("Leave a field empty to turn that limit off.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        OutlinedTextField(
            weekly, { weekly = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Weekly limit") },
            prefix = { Text("LKR ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
        )
        OutlinedTextField(
            monthly, { monthly = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Monthly limit") },
            prefix = { Text("LKR ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TaskEditorDialog(existing: TodoTask?, onDismiss: () -> Unit, onSave: (TodoTask) -> Unit) {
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
            if (title.isNotBlank()) {
                onSave(
                    TodoTask(
                        id = existing?.id ?: 0,
                        title = title.trim(),
                        notes = notes.trim(),
                        dueDateMillis = dueDate,
                        priority = priority,
                        isCompleted = existing?.isCompleted ?: false,
                        createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                    )
                )
            }
        }
    ) {
        OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Task") }, singleLine = true)
        OutlinedTextField(notes, { notes = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Notes (optional)") }, minLines = 2, maxLines = 3)
        Text("PRIORITY", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("LOW", "NORMAL", "HIGH").forEachIndexed { index, value ->
                SegmentedButton(
                    selected = priority == value,
                    onClick = { priority = value },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
                ) { Text(value.lowercase().replaceFirstChar { it.uppercase() }) }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsDialog(darkMode: Boolean, onThemeChange: (Boolean) -> Unit, onExport: () -> Unit, onDismiss: () -> Unit) {
    ResponsiveFormDialog("Settings", "Done", true, onDismiss, onDismiss) {
        Text("APPEARANCE", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(selected = darkMode, onClick = { onThemeChange(true) }, shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)) {
                Text("Dark")
            }
            SegmentedButton(selected = !darkMode, onClick = { onThemeChange(false) }, shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)) {
                Text("Light")
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        Text("DATA", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text("Export transactions as CSV") }
        Text("Your finance records and tasks are stored locally on this device. The app works offline.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Text("Available balance = opening balance + income − expenses − savings.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Text("Rupee · Personal Finance · v1.2", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
    }
}
