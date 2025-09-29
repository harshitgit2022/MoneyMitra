package com.example.moneymitra


import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property for DataStore
val Context.dataStore by preferencesDataStore("finance_prefs")

class DataStoreManager(private val context: Context) {

    companion object {
        val INCOME_KEY = intPreferencesKey("income")
        val EXPENSES_KEY = intPreferencesKey("expenses")
    }

    // Save values
    suspend fun saveFinanceData(income: Int, expenses: Int) {
        context.dataStore.edit { prefs ->
            prefs[INCOME_KEY] = income
            prefs[EXPENSES_KEY] = expenses
        }
    }

    // Read values as Flow
    val income: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[INCOME_KEY] ?: 0
    }

    val expenses: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[EXPENSES_KEY] ?: 0
    }
}
