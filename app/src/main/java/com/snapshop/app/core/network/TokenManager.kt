package com.snapshop.app.core.network

import com.snapshop.app.core.datastore.UserPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    private val preferencesDataStore: UserPreferencesDataStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initMutex = Mutex()

    private val deviceTokenRef = AtomicReference<String?>(null)
    private val bearerTokenRef = AtomicReference<String?>(null)

    @Volatile
    private var initialized = false

    suspend fun initialize() {
        initMutex.withLock {
            if (initialized) return

            val storedDeviceToken = preferencesDataStore.getStoredDeviceToken()
            val storedBearerToken = preferencesDataStore.getStoredAuthToken()

            val deviceToken = storedDeviceToken ?: generateDeviceToken().also { token ->
                preferencesDataStore.saveDeviceToken(token)
            }

            deviceTokenRef.set(deviceToken)
            bearerTokenRef.set(storedBearerToken)
            initialized = true
        }
    }

    /** Fresh HMAC token for the x-access-token header on every request. */
    fun accessToken(): String = XAccessTokenGenerator.generate()

    /** Stable device identifier sent in auth request bodies (device_token). */
    fun deviceToken(): String {
        deviceTokenRef.get()?.let { return it }
        val token = generateDeviceToken()
        deviceTokenRef.set(token)
        scope.launch { preferencesDataStore.saveDeviceToken(token) }
        return token
    }

    fun bearerToken(): String? = bearerTokenRef.get()

    suspend fun setBearerToken(token: String) {
        bearerTokenRef.set(token)
        preferencesDataStore.saveAuthToken(token)
    }

    suspend fun clearBearerToken() {
        bearerTokenRef.set(null)
        preferencesDataStore.clearAuthToken()
    }

    private fun generateDeviceToken(): String = UUID.randomUUID().toString()
}
