package com.snapshop.app.data.mock

import android.net.Uri
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.data.remote.dto.ApiResponseDto
import com.snapshop.app.data.remote.dto.AuthRequestDto
import com.snapshop.app.data.remote.dto.SignInDataDto
import com.snapshop.app.data.remote.dto.ForgotPasswordResponseDto
import com.snapshop.app.data.remote.dto.HistoryResponseDto
import com.snapshop.app.data.remote.dto.SearchHistoryApiResponse
import com.snapshop.app.data.remote.dto.ProductsResponseDto
import com.snapshop.app.data.remote.dto.RegisterRequestDto
import com.snapshop.app.data.remote.dto.RegisterResponseDto
import com.snapshop.app.data.remote.dto.ResetPasswordRequestDto
import com.snapshop.app.data.remote.dto.SubscriptionSettingsDataDto
import com.snapshop.app.data.remote.dto.UserDto
import com.snapshop.app.data.remote.dto.VerifyOtpRequestDto
import com.snapshop.app.data.remote.dto.VerifyOtpDataDto
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockApiService @Inject constructor(
    private val mockDataProvider: MockDataProvider,
) {

    suspend fun login(request: AuthRequestDto): ApiResponseDto<SignInDataDto> {
        if (!mockDataProvider.isValidLogin(request.email, request.password)) {
            throw IllegalArgumentException("Invalid email or password")
        }
        return mockDataProvider.authLoginResponse(request)
    }

    suspend fun register(request: RegisterRequestDto): RegisterResponseDto {
        delay(AppConstants.REGISTRATION_MOCK_DELAY_MS)
        return mockDataProvider.register(request)
    }

    suspend fun forgotPassword(email: String): ForgotPasswordResponseDto {
        delay(AppConstants.FORGOT_PASSWORD_MOCK_DELAY_MS)
        return mockDataProvider.forgotPassword(email)
    }

    suspend fun verifyOtp(request: VerifyOtpRequestDto): ApiResponseDto<VerifyOtpDataDto> {
        delay(AppConstants.MOCK_NETWORK_DELAY_MS)
        return mockDataProvider.verifyOtp(request)
    }

    suspend fun resendOtp(email: String) {
        delay(AppConstants.MOCK_NETWORK_DELAY_MS)
        mockDataProvider.resendOtp(email)
    }

    suspend fun resetPassword(request: ResetPasswordRequestDto) {
        delay(AppConstants.MOCK_NETWORK_DELAY_MS)
        mockDataProvider.resetPassword(request)
    }

    suspend fun getProfile(userId: String? = null): UserDto = mockDataProvider.profileResponse(userId)

    suspend fun updateProfile(
        userId: String?,
        name: String,
        email: String,
        mobileNumber: String,
    ): UserDto = mockDataProvider.updateProfile(userId, name, email, mobileNumber)

    suspend fun updateProfileImage(userId: String?, imageUri: Uri): UserDto =
        mockDataProvider.updateProfileImage(userId, imageUri)

    suspend fun getFeaturedProducts(): ProductsResponseDto = mockDataProvider.featuredProductsResponse()

    suspend fun searchProducts(query: String): ProductsResponseDto =
        mockDataProvider.searchProductsResponse(query)

    suspend fun visualSearch(): ProductsResponseDto = mockDataProvider.visualSearchResponse()

    suspend fun getSearchHistory(): SearchHistoryApiResponse = mockDataProvider.searchHistoryResponse()

    suspend fun getSubscriptionSettings(): ApiResponseDto<SubscriptionSettingsDataDto> =
        mockDataProvider.subscriptionSettingsResponse()

    suspend fun verifyPassword(userId: String?, password: String) {
        val profile = mockDataProvider.profileResponse(userId)
        if (!mockDataProvider.isValidLogin(profile.email, password)) {
            throw IllegalArgumentException("Incorrect password")
        }
    }

    suspend fun deleteAccount(userId: String?, password: String) {
        verifyPassword(userId, password)
    }
}
