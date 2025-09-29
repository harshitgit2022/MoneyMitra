package com.example.moneymitra.auth

import com.example.moneymitra.auth.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    suspend fun saveUserIfNeeded(): UserProfile? {
        val user = auth.currentUser ?: return null
        val profile = UserProfile(
            uid = user.uid,
            name = user.displayName ?: "",
            email = user.email ?: "",
            photoUrl = user.photoUrl?.toString() ?: ""
        )
        val docRef = db.collection("users").document(user.uid)
        // merge to avoid overwriting future fields
        docRef.set(profile).await()
        return profile
    }

    fun currentUser() = auth.currentUser
    fun signOut() = auth.signOut()
}