package com.example.myapplication.feature.auth.data.datasource

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication.feature.auth.data.model.AuthSessionEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

/**
 * Local data source for authentication.
 * Stores auth session using DataStore.
 */
@Singleton
class AuthLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private object PreferencesKeys {
        val USER_ID = stringPreferencesKey("user_id")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val EXPIRES_AT = longPreferencesKey("expires_at")
    }

    /**
     * Save auth session to local storage
     */
    suspend fun saveAuthSession(session: AuthSessionEntity) {
        context.authDataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_ID] = session.userId
            preferences[PreferencesKeys.ACCESS_TOKEN] = session.accessToken
            preferences[PreferencesKeys.REFRESH_TOKEN] = session.refreshToken
            preferences[PreferencesKeys.EXPIRES_AT] = session.expiresAt
        }
    }

    /**
     * Get auth session as a Flow (reactive)
     */
    fun getAuthSession(): Flow<AuthSessionEntity?> {
        return context.authDataStore.data.map { preferences ->
            val userId = preferences[PreferencesKeys.USER_ID]
            val accessToken = preferences[PreferencesKeys.ACCESS_TOKEN]
            val refreshToken = preferences[PreferencesKeys.REFRESH_TOKEN]
            val expiresAt = preferences[PreferencesKeys.EXPIRES_AT]

            if (userId != null && accessToken != null && refreshToken != null && expiresAt != null) {
                AuthSessionEntity(
                    userId = userId,
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    expiresAt = expiresAt,
                )
            } else {
                null
            }
        }
    }

    /**
     * Clear auth session (logout)
     */
    suspend fun clearAuthSession() {
        context.authDataStore.edit { preferences ->
            preferences.clear()
        }
    }

    /**
     * Get access token (for interceptor)
     */
    fun getAccessToken(): Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[PreferencesKeys.ACCESS_TOKEN]
        }
    }

    /**
     * Get refresh token
     */
    fun getRefreshToken(): Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[PreferencesKeys.REFRESH_TOKEN]
        }
    }
}
