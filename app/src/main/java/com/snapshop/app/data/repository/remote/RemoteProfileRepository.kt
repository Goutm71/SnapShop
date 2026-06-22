package com.snapshop.app.data.repository.remote

import android.content.Context
import android.net.Uri
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.common.mapSuspend
import com.snapshop.app.core.model.User
import com.snapshop.app.core.datastore.UserPreferencesDataStore
import com.snapshop.app.core.network.MultipartRequestBuilder
import com.snapshop.app.core.network.TokenManager
import com.snapshop.app.data.mapper.toUser
import com.snapshop.app.data.remote.api.ProfileApi
import com.snapshop.app.data.remote.dto.UpdateProfileRequestDto
import com.snapshop.app.data.repository.BaseRepository
import com.snapshop.app.data.repository.ProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteProfileRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val profileApi: ProfileApi,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val tokenManager: TokenManager,
) : BaseRepository(), ProfileRepository {

    @Volatile
    private var cachedUser: User? = null

    override fun cachedProfile(): User? = cachedUser

    override fun getProfile(): Flow<ApiResult<User>> =
        safeFlowApiCall {
            profileApi.getCustomerDetails().toUser()
        }.onEach { result ->
            if (result is ApiResult.Success) {
                cachedUser = result.data
            }
        }

    override suspend fun updateProfile(
        name: String,
        email: String,
        mobileNumber: String,
    ): ApiResult<User> = safeApiCall {
        profileApi.updateProfile(
            UpdateProfileRequestDto(
                name = name.trim(),
                email = email.trim(),
                mobileNumber = mobileNumber.trim(),
            ),
        ).toUser()
    }.also { result ->
        if (result is ApiResult.Success) {
            cachedUser = result.data
        }
    }

    override suspend fun updateProfileImage(imageUri: Uri): ApiResult<User> = safeApiCall {
        profileApi.updateProfileImage(
            MultipartRequestBuilder.imagePart(context, imageUri),
        ).toUser()
    }.also { result ->
        if (result is ApiResult.Success) {
            cachedUser = result.data
        }
    }

    override suspend fun deleteAccount(password: String): ApiResult<Unit> = safeApiCall {
        val response = profileApi.deleteAccount()
        if (response.statusCode != 200) {
            throw IllegalStateException(response.message)
        }
    }.mapSuspend {
        tokenManager.clearBearerToken()
        preferencesDataStore.clearSession()
    }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): ApiResult<Unit> {
        return ApiResult.Error("Remote change password not implemented", Exception("Remote change password not implemented"))
    }
}
