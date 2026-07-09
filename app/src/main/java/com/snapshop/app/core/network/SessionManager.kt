package com.snapshop.app.core.network

import com.snapshop.app.core.datastore.UserPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val tokenManager: TokenManager,
    private val preferencesDataStore: UserPreferencesDataStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val isClearing = AtomicBoolean(false)

    init {
        UnauthorizedSessionHandler.bind(this)
    }

    fun clearSessionOnUnauthorized() {
        if (!isClearing.compareAndSet(false, true)) return
        scope.launch {
            try {
                clearSession()
            } finally {
                isClearing.set(false)
            }
        }
    }

    suspend fun clearSession() {
        tokenManager.clearBearerToken()
        preferencesDataStore.clearSession()
    }
}
