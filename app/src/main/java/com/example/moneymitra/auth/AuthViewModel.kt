package com.example.moneymitra.auth

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneymitra.R
import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Error(val message: String) : AuthUiState
    data object Success : AuthUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    app: Application,
    private val repo: AuthRepository
) : AndroidViewModel(app) {

    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state

    val googleClient: GoogleSignInClient by lazy {
        val context = getApplication<Application>()
        val clientId = context.getString(R.string.default_web_client_id)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(clientId)
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    fun handleGoogleResult(data: Intent?, onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                _state.value = AuthUiState.Loading

                val task = GoogleSignIn.getSignedInAccountFromIntent(data)
                val account = task.getResult(ApiException::class.java)

                val idToken = account.idToken
                if (idToken == null) {
                    _state.value = AuthUiState.Error("Missing ID token")
                    return@launch
                }

                val credential = GoogleAuthProvider.getCredential(idToken, null)
                FirebaseAuth.getInstance().signInWithCredential(credential).await()

                repo.saveUserIfNeeded()

                _state.value = AuthUiState.Success
                onDone()
            } catch (e: Exception) {
                _state.value = AuthUiState.Error(e.message ?: "Sign-in failed")
            }
        }
    }

    fun setError(message: String) {
        _state.value = AuthUiState.Error(message)
    }

    fun isLoggedIn(): Boolean = repo.currentUser() != null

    fun signOut() {
        viewModelScope.launch {
            repo.signOut()
            googleClient.signOut().await()
            _state.value = AuthUiState.Idle
        }
    }
}
