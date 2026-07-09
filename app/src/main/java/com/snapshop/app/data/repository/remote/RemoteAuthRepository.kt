package com.snapshop.app.data.repository.remote

import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.common.ContactInputHelper
import com.snapshop.app.core.common.map
import com.snapshop.app.core.common.mapSuspend
import com.snapshop.app.core.datastore.UserPreferencesDataStore
import com.snapshop.app.core.model.RegistrationResult
import com.snapshop.app.core.model.ResetSession
import com.snapshop.app.core.model.User
import com.snapshop.app.core.model.VerifiedResetSession
import com.snapshop.app.core.network.ApiResponseStatus
import com.snapshop.app.core.network.TokenManager
import com.snapshop.app.data.mapper.toLoginResult
import com.snapshop.app.data.mapper.toResetSession
import com.snapshop.app.data.mapper.toVerifiedResetSession
import com.snapshop.app.data.remote.api.AuthApi
import com.snapshop.app.data.remote.api.ProfileApi
import com.snapshop.app.data.remote.dto.AuthRequestDto
import com.snapshop.app.data.remote.dto.ForgotPasswordRequestDto
import com.snapshop.app.data.remote.dto.RegisterRequestDto
import com.snapshop.app.data.remote.dto.ResendOtpRequestDto
import com.snapshop.app.data.remote.dto.ResetPasswordRequestDto
import com.snapshop.app.data.remote.dto.VerifyOtpRequestDto
import com.snapshop.app.data.remote.dto.ensureSuccess
import com.snapshop.app.data.repository.AuthRepository
import com.snapshop.app.data.repository.BaseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteAuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val profileApi: ProfileApi,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val tokenManager: TokenManager,
) : BaseRepository(), AuthRepository {

    override val isAuthenticated: Flow<Boolean> = preferencesDataStore.authToken.map { it != null }

    override suspend fun login(username: String, password: String): ApiResult<Pair<String, User>> =
        safeApiCall {
            authApi.login(
                AuthRequestDto(
                    username = username,
                    password = password,
                    deviceType = DEVICE_TYPE_ANDROID,
                    deviceToken = tokenManager.deviceToken(),
                ),
            )
        }.mapSuspend { response ->
            val (token, user) = response.toLoginResult(username)
            tokenManager.setBearerToken(token)
            preferencesDataStore.saveUserId(user.id)
            token to user
        }

    override suspend fun register(
        fullName: String,
        username: String,
        password: String,
    ): ApiResult<RegistrationResult> = safeApiCall {
        val response = authApi.register(
            RegisterRequestDto(
                fullName = fullName,
                username = username,
                password = password,
            ),
        )
        response.ensureSuccess()
        val (email, mobileNumber) = ContactInputHelper.splitUsernameForOtp(username)
        RegistrationResult(
            email = email,
            mobileNumber = mobileNumber,
            message = response.message,
        )
    }

    override suspend fun forgotPassword(username: String): ApiResult<ResetSession> =
        safeApiCall {
            val response = authApi.forgotPassword(ForgotPasswordRequestDto(username.trim()))
            response.toResetSession(username.trim())
        }

    override suspend fun verifyOtp(
        email: String,
        mobileNumber: String,
        otp: String,
    ): ApiResult<VerifiedResetSession> = safeApiCall {
        authApi.verifyOtp(
            VerifyOtpRequestDto.create(
                username = VerifyOtpRequestDto.resolveUsername(email, mobileNumber),
                otp = otp,
                deviceType = DEVICE_TYPE_ANDROID,
                deviceToken = tokenManager.deviceToken(),
            ),
        )
    }.mapSuspend { response ->
        val session = response.toVerifiedResetSession()
        session.accessToken?.let { tokenManager.setBearerToken(it) }
        if (session.id.isNotBlank()) {
            preferencesDataStore.saveUserId(session.id)
        }
        session
    }

    override suspend fun resendOtp(username: String): ApiResult<Unit> = safeApiCall {
        val response = authApi.resendOtp(ResendOtpRequestDto(username.trim()))
        ApiResponseStatus.validateOrThrow(response.statusCode, response.message)
    }

    override suspend fun resetPassword(
        username: String,
        password: String,
        confirmPassword: String,
    ): ApiResult<Unit> = safeApiCall {
        val response = authApi.resetPassword(
            ResetPasswordRequestDto(
                username = username,
                password = password,
                confirmPassword = confirmPassword,
            ),
        )
        ApiResponseStatus.validateOrThrow(response.statusCode, response.message)
    }

    override suspend fun logout() {
        runCatching {
            val response = profileApi.logout()
            ApiResponseStatus.validateOrThrow(response.statusCode, response.message)
        }
        tokenManager.clearBearerToken()
        preferencesDataStore.clearSession()
    }

    private companion object {
        const val DEVICE_TYPE_ANDROID = "android"
    }
}
