package com.sithum.rupeemanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithum.rupeemanager.data.FinanceTransaction
import com.sithum.rupeemanager.data.TodoTask
import com.sithum.rupeemanager.ui.theme.ExpenseColor
import com.sithum.rupeemanager.ui.theme.IncomeColor
import com.sithum.rupeemanager.ui.util.categoryColor
import com.sithum.rupeemanager.ui.util.categoryIcon
import com.sithum.rupeemanager.ui.util.date
import com.sithum.rupeemanager.ui.util.money

/** Swipe left to delete, with a red reveal behind the row. Used for both transactions and tasks. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteRow(
    modifier: Modifier = Modifier,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        }
    )
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(end = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onErrorContainer)
            }
        },
        content = { content() }
    )
}

@Composable
internal fun TransactionRow(item: FinanceTransaction, modifier: Modifier = Modifier, onClick: () -> Unit = {}, onDelete: (() -> Unit)? = null) {
    val scheme = MaterialTheme.colorScheme
    val row: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(scheme.surfaceContainer)
                .clickable(onClick = onClick)
                .padding(horizontal = 13.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(icon = categoryIcon(item.category), tint = if (item.type == "INCOME") IncomeColor else categoryColor(item.category))
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(item.category, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(item.description.ifBlank { date(item.dateMillis) }, color = scheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (item.type == "INCOME") Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                    contentDescription = null,
                    tint = if (item.type == "INCOME") IncomeColor else ExpenseColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    money(item.amountCents),
                    color = if (item.type == "INCOME") IncomeColor else ExpenseColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
    }
    if (onDelete != null) {
        SwipeToDeleteRow(modifier = modifier, onDelete = onDelete, content = row)
    } else {
        Box(modifier) { row() }
    }
}

@Composable
internal fun TaskRow(task: TodoTask, onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    SwipeToDeleteRow(modifier = modifier, onDelete = onDelete) {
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(task.dueDateMillis?.let { "Due ${date(it)}" } ?: "No due date", color = scheme.onSurfaceVariant, fontSize = 10.sp)
                        Spacer(Modifier.width(7.dp))
                        PriorityLabel(task.priority)
                    }
                    if (task.notes.isNotBlank()) Text(task.notes, color = scheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit task", tint = scheme.onSurfaceVariant) }
            }
        }
    }
}
