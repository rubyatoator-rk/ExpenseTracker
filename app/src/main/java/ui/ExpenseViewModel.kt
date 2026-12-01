package com.example.expensetracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseRepository
import java.util.Calendar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(private val repo: ExpenseRepository) : ViewModel() {

    companion object {
        const val DEFAULT_RANGE_MONTHS = 2   // K = 1 + (1003 mod 6) = 2
    }

    private val _filter = MutableStateFlow<String?>(null)
    private val _range = MutableStateFlow(defaultRange())

    val state: StateFlow<ExpenseUiState> =
        combine(_filter, _range) { cat, range -> cat to range }
            .flatMapLatest { (cat, range) ->
                repo.observeBetween(range.first, range.second).map { list ->
                    val filtered =
                        if (cat == null) list else list.filter { it.category == cat }
                    val monthStart = startOfCurrentMonth()
                    val monthTotal = filtered
                        .filter { it.dateMillis >= monthStart }
                        .sumOf { it.amount }
                    ExpenseUiState(
                        items = filtered.sortedByDescending { it.dateMillis },
                        totalForMonth = monthTotal,
                        filteredTotal = filtered.sumOf { it.amount },
                        filterCategory = cat,
                        dateFrom = range.first,
                        dateTo = range.second,
                        isLoading = false
                    )
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseUiState())

    fun setFilter(category: String?) { _filter.value = category }

    fun setDateRange(from: Long, to: Long) { _range.value = from to to }

    fun save(expense: Expense) = viewModelScope.launch { repo.save(expense) }
    fun delete(expense: Expense) = viewModelScope.launch { repo.delete(expense) }

    private fun defaultRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val to = cal.timeInMillis
        cal.add(Calendar.MONTH, -DEFAULT_RANGE_MONTHS)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis to to
    }

    private fun startOfCurrentMonth(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}