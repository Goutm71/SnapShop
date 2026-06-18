package com.snapshop.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.snapshop.app.core.common.AppConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = AppConstants.DATASTORE_NAME
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val deviceTokenKey = stringPreferencesKey(AppConstants.KEY_DEVICE_TOKEN)
    private val authTokenKey = stringPreferencesKey(AppConstants.KEY_AUTH_TOKEN)
    private val userIdKey = stringPreferencesKey(AppConstants.KEY_USER_ID)
    private val selectedBottomNavTabKey = stringPreferencesKey(AppConstants.KEY_SELECTED_BOTTOM_NAV_TAB)

    val authToken: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[authTokenKey]
    }

    val userId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[userIdKey]
    }

    val selectedBottomNavTab: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[selectedBottomNavTabKey]
    }

    suspend fun getStoredDeviceToken(): String? = context.dataStore.data.first()[deviceTokenKey]

    suspend fun getStoredAuthToken(): String? = context.dataStore.data.first()[authTokenKey]

    suspend fun saveDeviceToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[deviceTokenKey] = token
        }
    }

    suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[authTokenKey] = token
        }
    }

    suspend fun clearAuthToken() {
        context.dataStore.edit { prefs ->
            prefs.remove(authTokenKey)
        }
    }

    suspend fun saveUserId(userId: String) {
        context.dataStore.edit { prefs ->
            prefs[userIdKey] = userId
        }
    }

    suspend fun saveSelectedBottomNavTab(tabKey: String) {
        context.dataStore.edit { prefs ->
            prefs[selectedBottomNavTabKey] = tabKey
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(authTokenKey)
            prefs.remove(userIdKey)
            prefs.remove(selectedBottomNavTabKey)
        }
    }
}
