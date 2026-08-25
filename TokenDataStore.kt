package com.companion.sheets.core.auth.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.companion.sheets.core.auth.model.UserSession
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class TokenStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        PREFS_FILENAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val _sessionState = MutableStateFlow<UserSession?>(loadSession())
    val sessionState: StateFlow<UserSession?> = _sessionState.asStateFlow()

    @Synchronized
    fun saveSession(session: UserSession) {
        sharedPreferences.edit()
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_DISPLAY_NAME, session.displayName)
            .putString(KEY_PHOTO_URL, session.photoUrl)
            .putString(KEY_ACCESS_TOKEN, session.accessToken)
            .putLong(KEY_TOKEN_EXPIRY, session.tokenExpiryEpochMs)
            .putString(KEY_SERVER_AUTH_CODE, session.serverAuthCode)
            .apply()

        _sessionState.value = session
    }

    @Synchronized
    fun getAccessToken(): String? = sharedPreferences.getString(KEY_ACCESS_TOKEN, null)

    @Synchronized
    fun isTokenExpired(): Boolean {
        val expiry = sharedPreferences.getLong(KEY_TOKEN_EXPIRY, 0L)
        return System.currentTimeMillis() >= (expiry - 60_000L)
    }

    @Synchronized
    fun loadSession(): UserSession? {
        val userId = sharedPreferences.getString(KEY_USER_ID, null) ?: return null
        val email = sharedPreferences.getString(KEY_EMAIL, null) ?: return null
        val accessToken = sharedPreferences.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val expiry = sharedPreferences.getLong(KEY_TOKEN_EXPIRY, 0L)

        return UserSession(
            userId = userId,
            email = email,
            displayName = sharedPreferences.getString(KEY_DISPLAY_NAME, null),
            photoUrl = sharedPreferences.getString(KEY_PHOTO_URL, null),
            accessToken = accessToken,
            tokenExpiryEpochMs = expiry,
            serverAuthCode = sharedPreferences.getString(KEY_SERVER_AUTH_CODE, null)
        )
    }

    @Synchronized
    fun clear() {
        sharedPreferences.edit().clear().apply()
        _sessionState.value = null
    }

    companion object {
        private const val PREFS_FILENAME = "secure_sheets_companion_tokens"
        private const val KEY_USER_ID = "auth_user_id"
        private const val KEY_EMAIL = "auth_email"
        private const val KEY_DISPLAY_NAME = "auth_display_name"
        private const val KEY_PHOTO_URL = "auth_photo_url"
        private const val KEY_ACCESS_TOKEN = "auth_access_token"
        private const val KEY_TOKEN_EXPIRY = "auth_token_expiry"
        private const val KEY_SERVER_AUTH_CODE = "auth_server_auth_code"
    }
}