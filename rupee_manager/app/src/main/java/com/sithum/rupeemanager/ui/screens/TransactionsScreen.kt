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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.sithum.rupeemanager.data.FinanceTransaction
import com.sithum.rupeemanager.ui.components.EmptyState
import com.sithum.rupeemanager.ui.components.TransactionRow

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun TransactionsScreen(
    modifier: Modifier,
    tx: List<FinanceTransaction>,
    onSelect: (FinanceTransaction) -> Unit,
    onDelete: (FinanceTransaction) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var filterIndex by remember { mutableStateOf(0) }
    val filterValues = listOf("ALL", "EXPENSE", "INCOME")
    val filtered = remember(tx, query, filterIndex) {
        val filter = filterValues[filterIndex]
        tx.filter { item ->
            val matchesQuery = "${item.category} ${item.description} ${item.type}".contains(query.trim(), ignoreCase = true)
            val matchesType = filter == "ALL" || item.type == filter
            matchesQuery && matchesType
        }
    }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Column(Modifier.padding(top = 12.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Activity", fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Your income and spending history. Swipe a row to delete it.", color = scheme.onSurfaceVariant, fontSize = 13.sp)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search by category or note") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            listOf("All", "Expenses", "Income").forEachIndexed { index, label ->
                SegmentedButton(
                    selected = filterIndex == index,
                    onClick = { filterIndex = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
                ) { Text(label) }
            }
        }
        if (filtered.isEmpty()) {
            EmptyState("No transactions match this search.", Modifier.padding(top = 16.dp), icon = Icons.Default.SearchOff)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(filtered, key = { it.id }, contentType = { "transaction" }) { item ->
                    TransactionRow(
                        item,
                        modifier = Modifier.animateItem(),
                        onClick = { onSelect(item) },
                        onDelete = { onDelete(item) }
                    )
                }
            }
        }
    }
}
