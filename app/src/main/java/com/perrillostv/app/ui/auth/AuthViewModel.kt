package com.perrillostv.app.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perrillostv.app.data.local.PreferencesManager
import com.perrillostv.app.data.model.AuthResult
import com.perrillostv.app.data.remote.XtreamUrls
import com.perrillostv.app.data.repository.XtreamRepository
import kotlinx.coroutines.launch

enum class AuthError { FIELDS, CREDENTIALS }

data class AuthUiState(
    val loading: Boolean = false,
    val error: AuthError? = null
)

class AuthViewModel(
    private val repository: XtreamRepository,
    private val preferences: PreferencesManager
) : ViewModel() {

    var state by mutableStateOf(AuthUiState())
        private set

    fun login(server: String, username: String, password: String, listName: String) {
        if (state.loading) return
        if (server.isBlank() || username.isBlank() || password.isBlank()) {
            state = AuthUiState(error = AuthError.FIELDS)
            return
        }
        viewModelScope.launch {
            state = AuthUiState(loading = true)
            when (repository.authenticate(server, username, password)) {
                is AuthResult.Success -> {
                    preferences.saveSession(
                        serverUrl = XtreamUrls.normalizeBase(server),
                        username = username.trim(),
                        password = password,
                        listName = listName
                    )
                    state = AuthUiState()
                }
                is AuthResult.Failure -> {
                    state = AuthUiState(error = AuthError.CREDENTIALS)
                }
            }
        }
    }
}
