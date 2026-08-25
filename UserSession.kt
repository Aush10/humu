package com.companion.sheets.core.auth.model

data class UserSession(
    val userId: String,
    val email: String,
    val displayName: String?,
    val photoUrl: String?,
    val accessToken: String,
    val tokenExpiryEpochMs: Long,
    val serverAuthCode: String? = null
) {
    val isExpired: Boolean
        get() = System.currentTimeMillis() >= (tokenExpiryEpochMs - EXPIRY_BUFFER_MS)

    companion object {
        private const val EXPIRY_BUFFER_MS = 60_000L // 1 minute safety window
    }
}

sealed interface AuthState {
    data object Idle : AuthState
    data object Loading : AuthState
    data class Authenticated(val session: UserSession) : AuthState
    data class Error(val message: String, val cause: Throwable? = null) : AuthState
}