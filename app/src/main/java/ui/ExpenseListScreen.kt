package com.example.expensetracker.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.Expense
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(
    state: ExpenseUiState,
    snackbarHostState: SnackbarHostState,
    onAdd: () -> Unit,
    onEdit: (Expense) -> Unit,
    onDelete: (Expense) -> Unit,
    onFilter: (String?) -> Unit
) {
    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    Scaffold(
        topBar = { TopAppBar(title = { Text("Expenses") }) },
        snackbarHost = {SnackbarHost(snackbarHostState)},
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text(
                "This month: \$" + "%.2f".format(state.totalForMonth),
                style = MaterialTheme.typography.headlineSmall
            )
            Text("Filtered total: \$" + "%.2f".format(state.filteredTotal))
            Text(
                "Range: ${fmt.format(Date(state.dateFrom))} - ${fmt.format(Date(state.dateTo))}",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            CategoryChips(selected = state.filterCategory, onSelect = onFilter)
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.items, key = { it.id }) { expense ->
                    ExpenseRow(
                        expense,
                        onEdit = { onEdit(expense) },
                        onDelete = { onDelete(expense) }
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryChips(selected: String?, onSelect: (String?) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text("All") }
        )
        expenseCategories.forEach { cat ->
            FilterChip(
                selected = selected == cat,
                onClick = { onSelect(cat) },
                label = { Text(cat) }
            )
        }
    }
}

@Composable
fun ExpenseRow(expense: Expense, onEdit: () -> Unit, onDelete: () -> Unit) {
    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    Card(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(expense.category, style = MaterialTheme.typography.titleMedium)
                Text(fmt.format(Date(expense.dateMillis)), style = MaterialTheme.typography.bodySmall)
                if (expense.note.isNotBlank()) Text(expense.note)
            }
            Text("\$" + "%.2f".format(expense.amount))
            TextButton(onClick = onDelete) { Text("Delete") }
        }
    }
}
