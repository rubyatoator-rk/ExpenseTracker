package com.example.expensetracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.Expense

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditExpenseScreen(
    existing: Expense?,
    onSave: (Expense) -> Unit,
    onBack: () -> Unit
) {
    var amount by rememberSaveable { mutableStateOf(existing?.amount?.toString() ?: "") }
    var category by rememberSaveable { mutableStateOf(existing?.category ?: "Food") }
    var note by rememberSaveable { mutableStateOf(existing?.note ?: "") }
    var dateMillis by rememberSaveable {
        mutableStateOf(existing?.dateMillis ?: defaultExpenseDateMillis())
    }
    var error by remember { mutableStateOf<String?>(null) }
    var showPicker by remember { mutableStateOf(false) }

    Column(
        Modifier.padding(16.dp).statusBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            isError = error != null
        )
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)

        CategoryDropdown(selected = category, onSelect = { category = it })

        OutlinedButton(onClick = { showPicker = true }) {
            Text("Date: " + formatDate(dateMillis))
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note") }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onBack) { Text("Cancel") }
            Button(onClick = {
                val value = amount.toDoubleOrNull()
                if (value == null || value <= 0.0) {
                    error = "Enter a positive number"
                } else {
                    onSave(
                        Expense(
                            id = existing?.id ?: 0,
                            amount = value,
                            category = category,
                            dateMillis = dateMillis,
                            note = note
                        )
                    )
                }
            }) { Text("Save") }
        }
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = toPickerMillis(dateMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = fromPickerMillis(it) }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = pickerState) }
    }
}

@Composable
fun CategoryDropdown(selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text("Category: $selected") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            expenseCategories.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat) },
                    onClick = { onSelect(cat); expanded = false }
                )
            }
        }
    }
}