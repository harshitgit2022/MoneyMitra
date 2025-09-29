package com.example.moneymitra

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FinanceRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) {

    private val uid: String?
        get() = firebaseAuth.currentUser?.uid

    private fun metricsDoc(): DocumentReference? {
        val userId = uid ?: return null
        return firestore.collection("users")
            .document(userId)
            .collection("metrics")
            .document("summary")
    }

    fun metricsFlow(): Flow<FinanceMetrics> {
        val userId = uid
        if (userId == null) {
            return flowOf(FinanceMetrics(income = 0, expenses = 0))
        }

        val metricsDoc = metricsDoc() ?: return flowOf(FinanceMetrics())

        return callbackFlow {
            val listener = metricsDoc.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val metrics = if (snapshot?.exists() == true) {
                    snapshot.toObject<FinanceMetrics>() ?: FinanceMetrics()
                } else {
                    FinanceMetrics()
                }
                trySend(metrics)
            }
            awaitClose { listener.remove() }
        }
    }

    suspend fun addExpense(expense: Expense) {
        val userId = uid ?: throw IllegalStateException("User must be logged in to add expenses")

        // Add expense record
        firestore.collection("users")
            .document(userId)
            .collection("expenses")
            .add(expense)
            .await()

        // Update summary metrics
        updateMetrics()
    }

    suspend fun setIncome(value: Int) {
        val metricsDoc = metricsDoc() ?: return
        try {
            metricsDoc.set(mapOf("income" to value), SetOptions.merge()).await()
        } catch (_: Exception) { }
    }

    suspend fun setExpenses(value: Int) {
        val metricsDoc = metricsDoc() ?: return
        try {
            metricsDoc.set(mapOf("expenses" to value), SetOptions.merge()).await()
        } catch (_: Exception) { }
    }

    private suspend fun updateMetrics() {
        val userId = uid ?: return
        val metricsDoc = metricsDoc() ?: return

        // 🔹 Recalculate total expenses from subcollection
        val expensesSnapshot = firestore.collection("users")
            .document(userId)
            .collection("expenses")
            .get()
            .await()

        val totalExpenses = expensesSnapshot.documents
            .mapNotNull { it.toObject<Expense>()?.amount }
            .sum()

        try {
            metricsDoc.set(mapOf("expenses" to totalExpenses), SetOptions.merge()).await()
        } catch (_: Exception) { }
    }
    fun expenseFlow(): Flow<List<Expense>> {
        val userId = uid
        if (userId == null) return flowOf(emptyList())

        return callbackFlow {
            val listener = firestore.collection("users")
                .document(userId)
                .collection("expenses")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val expenses = snapshot?.documents?.mapNotNull { it.toObject<Expense>() } ?: emptyList()
                    trySend(expenses)
                }
            awaitClose { listener.remove() }
        }
    }

}


// Data classes
data class FinanceMetrics(
    val income: Int = 0,
    val expenses: Int = 0
)

data class Expense(
    val title: String = "",
    val amount: Int = 0,
    val category: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
