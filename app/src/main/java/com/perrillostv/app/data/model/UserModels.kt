package com.perrillostv.app.data.model

import java.util.UUID

data class Session(
    val serverUrl: String,
    val username: String,
    val password: String,
    val listName: String = ""
) {
    val displayName: String get() = listName.ifBlank { username }
}

data class Profile(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val avatarIndex: Int = 0,
    val kids: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

sealed interface SessionState {
    data object Loading : SessionState
    data object None : SessionState
    data class Ready(val session: Session) : SessionState
}

sealed class AuthResult {
    data class Success(val status: String?, val expiresAt: String?) : AuthResult()
    data class Failure(val message: String?) : AuthResult()
}
