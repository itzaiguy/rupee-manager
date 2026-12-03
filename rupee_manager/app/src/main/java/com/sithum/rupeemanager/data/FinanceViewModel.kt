package com.sithum.rupeemanager.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = FinanceDb.get(application).dao()

    val transactions = dao.transactions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val goals = dao.goals().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val settings = dao.settings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val tasks = dao.todos().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { dao.insertSettings(FinanceSettings()) }
    }

    fun saveTransaction(item: FinanceTransaction) = viewModelScope.launch {
        if (item.id == 0L) dao.addTransaction(item) else dao.updateTransaction(item)
    }

    fun deleteTransaction(item: FinanceTransaction) = viewModelScope.launch { dao.deleteTransaction(item) }

    /** Re-inserts a deleted transaction (used for "Undo" after a swipe-to-delete). A fresh id is assigned. */
    fun restoreTransaction(item: FinanceTransaction) = viewModelScope.launch { dao.addTransaction(item.copy(id = 0)) }

    fun addGoal(name: String, targetCents: Long) = viewModelScope.launch {
        dao.addGoal(SavingsGoal(name = name, targetCents = targetCents))
    }

    fun moveSavings(goal: SavingsGoal, amountCents: Long, add: Boolean) = viewModelScope.launch {
        val next = if (add) Math.addExact(goal.savedCents, amountCents) else goal.savedCents - amountCents
        if (next >= 0L && (add || amountCents <= goal.savedCents)) {
            dao.updateGoal(goal.copy(savedCents = next))
        }
    }

    fun saveBudgets(weekly: Long, monthly: Long) = viewModelScope.launch {
        val current = settings.value ?: FinanceSettings()
        dao.saveSettings(current.copy(weeklyLimitCents = weekly, monthlyLimitCents = monthly))
    }

    fun setTheme(mode: String) = viewModelScope.launch {
        val current = settings.value ?: FinanceSettings()
        dao.saveSettings(current.copy(themeMode = mode))
    }

    fun addTask(task: TodoTask) = viewModelScope.launch { dao.addTask(task) }
    fun updateTask(task: TodoTask) = viewModelScope.launch { dao.updateTask(task) }
    fun deleteTask(task: TodoTask) = viewModelScope.launch { dao.deleteTask(task) }

    /** Re-inserts a deleted task (used for "Undo" after a swipe-to-delete). A fresh id is assigned. */
    fun restoreTask(task: TodoTask) = viewModelScope.launch { dao.addTask(task.copy(id = 0)) }
}
