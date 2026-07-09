package com.snapshop.app.data.repository.remote

import android.content.Context
import android.net.Uri
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.common.mapSuspend
import com.snapshop.app.core.model.User
import com.snapshop.app.core.datastore.UserPreferencesDataStore
import com.snapshop.app.core.network.ApiException
import com.snapshop.app.core.network.ApiResponseStatus
import com.snapshop.app.core.network.MultipartRequestBuilder
import com.snapshop.app.core.network.TokenManager
import com.snapshop.app.data.mapper.toUser
import com.snapshop.app.data.remote.api.AuthApi
import com.snapshop.app.data.remote.api.ProfileApi
import com.snapshop.app.data.remote.dto.ResetPasswordRequestDto
import com.snapshop.app.data.remote.dto.UpdateProfileRequestDto
import com.snapshop.app.data.remote.dto.VerifyOtpRequestDto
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
    private val authApi: AuthApi,
    private val profileApi: ProfileApi,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val tokenManager: TokenManager,
) : BaseRepository(), ProfileRepository {

    @Volatile
    private var cachedUser: User? = null

    override fun cachedProfile(): User? = cachedUser

    override fun cacheProfile(user: User) {
        cachedUser = user
    }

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
        ApiResponseStatus.validateOrThrow(response.statusCode, response.message)
    }.mapSuspend {
        tokenManager.clearBearerToken()
        preferencesDataStore.clearSession()
    }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
    ): ApiResult<Unit> = safeApiCall {
        val user = cachedUser
            ?: throw ApiException("Profile not loaded. Please try again.")

        val response = authApi.resetPassword(
            ResetPasswordRequestDto(
                username = VerifyOtpRequestDto.resolveUsername(user.email, user.mobileNumber),
                password = newPassword,
                confirmPassword = confirmPassword,
            ),
        )
        ApiResponseStatus.validateOrThrow(response.statusCode, response.message)
    }
}
