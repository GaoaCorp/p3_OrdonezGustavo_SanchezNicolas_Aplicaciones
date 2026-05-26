package com.nicolas.microinternships.core.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authDataStore by preferencesDataStore(name = "auth_session")

/**
 * Persiste el id del usuario autenticado actualmente.
 * Para un MVP educativo basta con un Long; en producción se usaría un token.
 */
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val keyUserId = longPreferencesKey("current_user_id")

    val currentUserId: Flow<Long?> =
        context.authDataStore.data.map { prefs ->
            prefs[keyUserId].takeIf { it != null && it != 0L }
        }

    suspend fun setCurrentUserId(id: Long) {
        context.authDataStore.edit { it[keyUserId] = id }
    }

    suspend fun clear() {
        context.authDataStore.edit { it.remove(keyUserId) }
    }
}
