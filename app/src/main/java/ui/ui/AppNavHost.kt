package com.example.expensetracker.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

// W = 3 + (1003 mod 6) = 4 seconds
const val UNDO_WINDOW_SECONDS = 4

@Composable
fun AppNavHost(vm: ExpenseViewModel) {
    val nav = rememberNavController()
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    NavHost(navController = nav, startDestination = "list") {
        composable("list") {
            ExpenseListScreen(
                state = state,
                snackbarHostState = snackbarHostState,
                onAdd = { nav.navigate("edit/0") },
                onEdit = { nav.navigate("edit/${it.id}") },
                onDelete = { expense ->
                    vm.delete(expense)
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val result = withTimeoutOrNull(UNDO_WINDOW_SECONDS * 1000L) {
                            snackbarHostState.showSnackbar(
                                message = "Deleted. Undo (${UNDO_WINDOW_SECONDS}s)",
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Indefinite
                            )
                        }
                        if (result == SnackbarResult.ActionPerformed) vm.save(expense)
                    }
                },
                onFilter = { vm.setFilter(it) }
            )
        }
        composable("edit/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toLongOrNull() ?: 0L
            val existing = state.items.firstOrNull { it.id == id }
            AddEditExpenseScreen(
                existing = existing,
                onSave = { vm.save(it); nav.popBackStack() },
                onBack = { nav.popBackStack() }
            )
        }
    }
}