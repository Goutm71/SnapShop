package com.snapshop.app.data.repository.remote

import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.common.map
import com.snapshop.app.core.common.mapSuspend
import com.snapshop.app.core.datastore.UserPreferencesDataStore
import com.snapshop.app.core.model.RegistrationResult
import com.snapshop.app.core.model.ResetSession
import com.snapshop.app.core.model.User
import com.snapshop.app.core.model.VerifiedResetSession
import com.snapshop.app.core.network.TokenManager
import com.snapshop.app.data.mapper.toDomain
import com.snapshop.app.data.mapper.toLoginResult
import com.snapshop.app.data.mapper.toVerifiedResetSession
import com.snapshop.app.data.remote.api.AuthApi
import com.snapshop.app.data.remote.api.ProfileApi
import com.snapshop.app.data.remote.dto.AuthRequestDto
import com.snapshop.app.data.remote.dto.ForgotPasswordRequestDto
import com.snapshop.app.data.remote.dto.RegisterRequestDto
import com.snapshop.app.data.remote.dto.ResendOtpRequestDto
import com.snapshop.app.data.remote.dto.ResetPasswordRequestDto
import com.snapshop.app.data.remote.dto.VerifyOtpRequestDto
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

    override suspend fun login(email: String, password: String): ApiResult<Pair<String, User>> =
        safeApiCall {
            authApi.login(
                AuthRequestDto(
                    email = email,
                    password = password,
                    deviceType = DEVICE_TYPE_ANDROID,
                    deviceToken = tokenManager.deviceToken(),
                ),
            )
        }.mapSuspend { response ->
            val (token, user) = response.toLoginResult(email)
            tokenManager.setBearerToken(token)
            preferencesDataStore.saveUserId(user.id)
            token to user
        }

    override suspend fun register(
        fullName: String,
        email: String,
        mobileNumber: String,
        password: String,
    ): ApiResult<RegistrationResult> = safeApiCall {
        val response = authApi.register(
            RegisterRequestDto(
                fullName = fullName,
                email = email,
                mobileNumber = mobileNumber,
                password = password,
            ),
        )
        RegistrationResult(
            email = email.trim(),
            mobileNumber = mobileNumber.trim(),
            message = response.message,
        )
    }

    override suspend fun forgotPassword(email: String): ApiResult<ResetSession> =
        safeApiCall {
            authApi.forgotPassword(ForgotPasswordRequestDto(email.trim()))
        }.map { response ->
            response.toDomain()
        }

    override suspend fun verifyOtp(
        email: String,
        mobileNumber: String,
        otp: String,
    ): ApiResult<VerifiedResetSession> = safeApiCall {
        authApi.verifyOtp(
            VerifyOtpRequestDto.create(
                email = email.ifBlank { mobileNumber }.trim(),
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

    override suspend fun resendOtp(email: String): ApiResult<Unit> = safeApiCall {
        val response = authApi.resendOtp(ResendOtpRequestDto(email.trim()))
        if (response.statusCode != 200) {
            throw IllegalStateException(response.message)
        }
    }

    override suspend fun resetPassword(
        username: String,
        password: String,
        confirmPassword: String,
    ): ApiResult<Unit> = safeApiCall {
        authApi.resetPassword(
            ResetPasswordRequestDto(
                username = username,
                password = password,
                confirmPassword = confirmPassword,
            ),
        )
    }

    override suspend fun logout() {
        runCatching {
            val response = profileApi.logout()
            if (response.statusCode != 200) {
                throw IllegalStateException(response.message)
            }
        }
        tokenManager.clearBearerToken()
        preferencesDataStore.clearSession()
    }

    private companion object {
        const val DEVICE_TYPE_ANDROID = "android"
    }
}
