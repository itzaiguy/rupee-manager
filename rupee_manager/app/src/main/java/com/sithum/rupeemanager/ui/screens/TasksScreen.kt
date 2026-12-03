package com.sithum.rupeemanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithum.rupeemanager.data.TodoTask
import com.sithum.rupeemanager.ui.components.EmptyState
import com.sithum.rupeemanager.ui.components.TaskRow

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun TasksScreen(
    modifier: Modifier,
    tasks: List<TodoTask>,
    onToggle: (TodoTask) -> Unit,
    onEdit: (TodoTask) -> Unit,
    onDelete: (TodoTask) -> Unit,
    onAdd: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var filterIndex by remember { mutableStateOf(0) }
    val filterValues = listOf("OPEN", "ALL", "DONE")
    val visibleTasks = remember(tasks, filterIndex) {
        when (filterValues[filterIndex]) {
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
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            listOf("To do", "All", "Completed").forEachIndexed { index, label ->
                SegmentedButton(
                    selected = filterIndex == index,
                    onClick = { filterIndex = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
                ) { Text(label) }
            }
        }
        if (visibleTasks.isEmpty()) {
            EmptyState(
                when (filterValues[filterIndex]) {
                    "DONE" -> "Completed tasks will appear here."
                    "ALL" -> "Your task list is empty. Add your first task."
                    else -> "You're all caught up. Add a task when something comes up."
                },
                Modifier.padding(top = 12.dp),
                icon = Icons.Default.TaskAlt
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(visibleTasks, key = { it.id }, contentType = { "task" }) { task ->
                    TaskRow(
                        task,
                        modifier = Modifier.animateItem(),
                        onToggle = { onToggle(task) },
                        onEdit = { onEdit(task) },
                        onDelete = { onDelete(task) }
                    )
                }
            }
        }
    }
}
