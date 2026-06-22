package com.snapshop.app.data.remote.api

import com.snapshop.app.data.remote.dto.ApiResponseDto
import com.snapshop.app.data.remote.dto.AuthRequestDto
import com.snapshop.app.data.remote.dto.ForgotPasswordRequestDto
import com.snapshop.app.data.remote.dto.ForgotPasswordResponseDto
import com.snapshop.app.data.remote.dto.ProductSearchDataDto
import com.snapshop.app.data.remote.dto.ResendOtpRequestDto
import com.snapshop.app.data.remote.dto.ResetPasswordRequestDto
import com.snapshop.app.data.remote.dto.SignInDataDto
import com.snapshop.app.data.remote.dto.VerifyOtpRequestDto
import com.snapshop.app.data.remote.dto.VerifyOtpDataDto
import com.snapshop.app.data.remote.dto.RegisterRequestDto
import com.snapshop.app.data.remote.dto.SearchHistoryApiResponse
import com.snapshop.app.data.remote.dto.ProductsResponseDto
import com.snapshop.app.data.remote.dto.SubscriptionSettingsDataDto
import com.snapshop.app.data.remote.dto.CustomerDetailsDto
import com.snapshop.app.data.remote.dto.PageDetailDto
import com.snapshop.app.data.remote.dto.UpdateProfileRequestDto
import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import okhttp3.MultipartBody
import okhttp3.RequestBody

interface AuthApi {
    @POST("auth/customer/sign-in")
    suspend fun login(@Body request: AuthRequestDto): ApiResponseDto<SignInDataDto>

    @POST("auth/customer/sign-up")
    suspend fun register(@Body request: RegisterRequestDto): ApiResponseDto<Map<String, Any>?>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequestDto): ForgotPasswordResponseDto

    @POST("auth/customer/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequestDto): ApiResponseDto<VerifyOtpDataDto>

    @POST("auth/customer/resend-otp")
    suspend fun resendOtp(@Body request: ResendOtpRequestDto): ApiResponseDto<Unit?>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequestDto)
}

interface ProfileApi {
    @GET("customer/details")
    suspend fun getCustomerDetails(): ApiResponseDto<CustomerDetailsDto>

    @PUT("customer/update")
    suspend fun updateProfile(@Body request: UpdateProfileRequestDto): ApiResponseDto<CustomerDetailsDto>

    @Multipart
    @POST("customer/profile-image")
    suspend fun updateProfileImage(@Part image: MultipartBody.Part): ApiResponseDto<CustomerDetailsDto>

    @GET("customer/logout")
    suspend fun logout(): ApiResponseDto<Map<String, Any>?>

    @DELETE("customer/account-delete")
    suspend fun deleteAccount(): ApiResponseDto<Map<String, Any>?>
}

interface SearchApi {
    @GET("products/search")
    suspend fun searchProducts(@Query("q") query: String): ProductsResponseDto

    @Multipart
    @POST("product-search")
    suspend fun productSearch(
        @Part image: MultipartBody.Part,
        @Part("mode") mode: RequestBody,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part("location") location: RequestBody,
    ): ApiResponseDto<ProductSearchDataDto>
}

interface HistoryApi {
    @GET("product-search/history")
    suspend fun getSearchHistory(): SearchHistoryApiResponse
}

interface SubscriptionApi {
    @GET("settings/subscription")
    suspend fun getSubscriptionSettings(): ApiResponseDto<SubscriptionSettingsDataDto>
}

interface PageApi {
    @GET("page/detail/privacy-policy")
    suspend fun getPrivacyPolicy(): ApiResponseDto<PageDetailDto>

    @GET("page/detail/terms-conditions")
    suspend fun getTermsConditions(): ApiResponseDto<PageDetailDto>
}
