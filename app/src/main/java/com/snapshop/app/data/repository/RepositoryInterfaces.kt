package com.snapshop.app.data.repository

import android.net.Uri
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.RegistrationResult
import com.snapshop.app.core.model.ResetSession
import com.snapshop.app.core.model.VerifiedResetSession
import com.snapshop.app.core.model.Product
import com.snapshop.app.core.model.PageContent
import com.snapshop.app.core.model.Snap
import com.snapshop.app.core.model.SubscriptionPlan
import com.snapshop.app.core.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(username: String, password: String): ApiResult<Pair<String, User>>
    suspend fun register(
        fullName: String,
        username: String,
        password: String,
    ): ApiResult<RegistrationResult>
    suspend fun forgotPassword(username: String): ApiResult<ResetSession>
    suspend fun verifyOtp(
        email: String,
        mobileNumber: String,
        otp: String,
    ): ApiResult<VerifiedResetSession>
    suspend fun resendOtp(username: String): ApiResult<Unit>
    suspend fun resetPassword(
        username: String,
        password: String,
        confirmPassword: String,
    ): ApiResult<Unit>
    val isAuthenticated: Flow<Boolean>
    suspend fun logout()
}

interface ProfileRepository {
    /** Last successfully loaded profile, shared across Profile / Edit Profile. */
    fun cachedProfile(): User?

    /** Updates the in-memory profile cache (e.g. after a local subscription purchase). */
    fun cacheProfile(user: User)

    fun getProfile(): Flow<ApiResult<User>>
    suspend fun updateProfile(name: String, email: String, mobileNumber: String): ApiResult<User>
    suspend fun updateProfileImage(imageUri: Uri): ApiResult<User>
    suspend fun deleteAccount(password: String): ApiResult<Unit>
    suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
    ): ApiResult<Unit>
}

interface SearchRepository {
    fun searchProducts(query: String): Flow<ApiResult<List<Product>>>
}

interface HistoryRepository {
    fun getHistory(): Flow<ApiResult<List<Snap>>>
    fun getSnap(id: String): Flow<ApiResult<Snap>>
}

interface SubscriptionRepository {
    fun getPlans(): Flow<ApiResult<List<SubscriptionPlan>>>
}

interface PageRepository {
    suspend fun getPrivacyPolicy(): ApiResult<PageContent>
    suspend fun getTermsConditions(): ApiResult<PageContent>
}
