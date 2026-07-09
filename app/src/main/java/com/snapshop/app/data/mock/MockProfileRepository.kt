package com.snapshop.app.data.mock

import android.net.Uri
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.datastore.UserPreferencesDataStore
import com.snapshop.app.core.model.User
import com.snapshop.app.data.mapper.toDomain
import com.snapshop.app.data.repository.BaseRepository
import com.snapshop.app.data.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockProfileRepository @Inject constructor(
    private val mockApi: MockApiService,
    private val preferencesDataStore: UserPreferencesDataStore,
) : BaseRepository(), ProfileRepository {

    private var cachedUser: User? = null

    override fun cachedProfile(): User? = cachedUser

    override fun cacheProfile(user: User) {
        cachedUser = user
    }

    override fun getProfile(): Flow<ApiResult<User>> = flow {
        emit(ApiResult.Loading)
        val userId = preferencesDataStore.userId.first()
        val cached = cachedUser
        if (cached != null && cached.id == userId) {
            emit(ApiResult.Success(cached))
        } else {
            val result = safeApiCall {
                simulateNetworkLatency()
                mockApi.getProfile(userId).toDomain()
            }
            if (result is ApiResult.Success) {
                cachedUser = result.data
            }
            emit(result)
        }
    }

    override suspend fun updateProfile(
        name: String,
        email: String,
        mobileNumber: String,
    ): ApiResult<User> {
        val result = safeApiCall {
            simulateNetworkLatency()
            val userId = preferencesDataStore.userId.first()
            mockApi.updateProfile(userId, name, email, mobileNumber).toDomain()
        }
        if (result is ApiResult.Success) {
            cachedUser = result.data
        }
        return result
    }

    override suspend fun updateProfileImage(imageUri: Uri): ApiResult<User> {
        val result = safeApiCall {
            simulateNetworkLatency()
            val userId = preferencesDataStore.userId.first()
            mockApi.updateProfileImage(userId, imageUri).toDomain()
        }
        if (result is ApiResult.Success) {
            cachedUser = result.data
        }
        return result
    }

    override suspend fun deleteAccount(password: String): ApiResult<Unit> {
        val result = safeApiCall {
            simulateNetworkLatency()
            val userId = preferencesDataStore.userId.first()
            mockApi.deleteAccount(userId, password)
            preferencesDataStore.clearSession()
        }
        if (result is ApiResult.Success) {
            cachedUser = null
        }
        return result
    }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): ApiResult<Unit> =
        safeApiCall {
            simulateNetworkLatency()
            val userId = preferencesDataStore.userId.first()
            mockApi.verifyPassword(userId, currentPassword)

            if (newPassword.length < 8) {
                throw IllegalArgumentException("Password must be at least 8 characters")
            }
            if (!newPassword.any { it.isUpperCase() }) {
                throw IllegalArgumentException("Password must contain at least one uppercase letter")
            }
            if (!newPassword.any { it.isDigit() }) {
                throw IllegalArgumentException("Password must contain at least one number")
            }
            if (!newPassword.any { !it.isLetterOrDigit() }) {
                throw IllegalArgumentException("Password must contain at least one special character")
            }
            if (newPassword != confirmPassword) {
                throw IllegalArgumentException("New passwords do not match")
            }
            if (newPassword == currentPassword) {
                throw IllegalArgumentException("New password must be different from current password")
            }
        }
}
