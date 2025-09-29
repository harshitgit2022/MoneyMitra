package com.example.moneymitra.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneymitra.DataStoreManager
import com.example.moneymitra.FinanceRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InputViewModel @Inject constructor(
    application: Application,
    private val repository: FinanceRepository,
    private val firebaseAuth: FirebaseAuth
) : AndroidViewModel(application) {

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    // Initialize DataStoreManager using Application context (fixes unresolved 'app')
    private val dataStore = DataStoreManager(application)

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()

    /**
     * Save finance data.
     *
     * - If user is logged in, save income to Firestore (repository.setIncome).
     * - Always persist locally to DataStore (dataStore.saveFinanceData) as a backup/fallback.
     *
     * Note: FinanceRepository currently exposes setIncome(...) and addExpense(...).
     * If you want to persist a total 'expenses' value in Firestore,
     * add a setExpenses(...) method to FinanceRepository and call it here.
     */
    fun saveData(income: Int, expenses: Int) {
        viewModelScope.launch {
            try {
                _isSaving.value = true
                _saveError.value = null

                val currentUser = firebaseAuth.currentUser
                if (currentUser != null) {
                    // Save income to Firestore (repository.setIncome is suspend)
                    repository.setIncome(income)
                    // If you add repository.setExpenses(...) later, call it here.
                }

                // Always persist locally (DataStore)
                dataStore.saveFinanceData(income, expenses)
            } catch (e: Exception) {
                _saveError.value = "Failed to save data: ${e.message}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearError() {
        _saveError.value = null
    }
}
