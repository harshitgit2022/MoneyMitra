package com.example.moneymitra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneymitra.FinanceMetrics
import com.example.moneymitra.FinanceRepository
import com.example.moneymitra.Expense
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repo: FinanceRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _income = MutableStateFlow(0)
    val income: StateFlow<Int> = _income.asStateFlow()

    private val _expenses = MutableStateFlow(0)
    val expenses: StateFlow<Int> = _expenses.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(firebaseAuth.currentUser != null)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _allExpenses = MutableStateFlow<List<Expense>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<String?>(null)

    val filteredExpenses: StateFlow<List<Expense>> = combine(
        _allExpenses, _searchQuery, _selectedCategory
    ) { expenses, query, category ->
        expenses.filter { expense ->
            val matchesQuery = query.isBlank() ||
                    expense.title.contains(query, ignoreCase = true) ||
                    expense.category.contains(query, ignoreCase = true)

            val matchesCategory = category == null || expense.category.equals(category, ignoreCase = true)

            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        if (firebaseAuth.currentUser != null) {
            startDataCollection()
            fetchExpenses()
        }

        firebaseAuth.addAuthStateListener { auth ->
            val wasLoggedIn = _isLoggedIn.value
            val isNowLoggedIn = auth.currentUser != null
            _isLoggedIn.value = isNowLoggedIn

            if (isNowLoggedIn && !wasLoggedIn) {
                startDataCollection()
                fetchExpenses()
            } else if (!isNowLoggedIn && wasLoggedIn) {
                onUserLoggedOut()
            }
        }
    }

    private fun startDataCollection() {
        try {
            repo.metricsFlow()
                .onEach { m: FinanceMetrics ->
                    _income.value = m.income
                    _expenses.value = m.expenses
                }
                .launchIn(viewModelScope)
        } catch (e: Exception) {
            _income.value = 0
            _expenses.value = 0
        }
    }

    private fun fetchExpenses() {
        viewModelScope.launch {
            try {
                repo.expenseFlow()
                    .collect { expenses ->
                        _allExpenses.value = expenses
                    }
            } catch (_: Exception) {
                _allExpenses.value = emptyList()
            }
        }
    }

    private fun onUserLoggedOut() {
        _income.value = 0
        _expenses.value = 0
        _allExpenses.value = emptyList()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun filterByCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun addSampleExpense() = viewModelScope.launch {
        if (firebaseAuth.currentUser != null) {
            try {
                repo.addExpense(
                    Expense(
                        title = "Coffee",
                        amount = 120,
                        category = "Food"
                    )
                )
            } catch (_: Exception) { }
        }
    }

    fun setIncome(value: Int) = viewModelScope.launch {
        if (firebaseAuth.currentUser != null) {
            try {
                repo.setIncome(value)
            } catch (_: Exception) { }
        }
    }

    fun setExpenses(value: Int) = viewModelScope.launch {
        if (firebaseAuth.currentUser != null) {
            try {
                repo.setExpenses(value)
            } catch (_: Exception) { }
        }
    }

    fun addExpense(expense: Expense) = viewModelScope.launch {
        if (firebaseAuth.currentUser != null) {
            try {
                repo.addExpense(expense)
            } catch (e: Exception) {
                // Handle error gracefully
            }
        }
    }
}
