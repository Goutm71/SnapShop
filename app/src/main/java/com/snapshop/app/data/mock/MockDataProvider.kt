package com.snapshop.app.data.mock

import android.net.Uri
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.data.remote.dto.ApiResponseDto
import com.snapshop.app.data.remote.dto.AuthRequestDto
import com.snapshop.app.data.remote.dto.SignInDataDto
import com.snapshop.app.data.remote.dto.HistoryResponseDto
import com.snapshop.app.data.remote.dto.ProductSearchHistoryDataDto
import com.snapshop.app.data.remote.dto.SearchHistoryApiResponse
import com.snapshop.app.data.remote.dto.SearchHistoryDto
import com.snapshop.app.data.remote.dto.ProductDto
import com.snapshop.app.data.remote.dto.ProductsResponseDto
import com.snapshop.app.data.remote.dto.RegisterRequestDto
import com.snapshop.app.data.remote.dto.RegisterResponseDto
import com.snapshop.app.data.remote.dto.ResetPasswordRequestDto
import com.snapshop.app.data.remote.dto.VerifyOtpRequestDto
import com.snapshop.app.data.remote.dto.VerifyOtpDataDto
import com.snapshop.app.data.remote.dto.SnapDto
import com.snapshop.app.data.remote.dto.SubscriptionPlanDto
import com.snapshop.app.data.remote.dto.UserDto
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central store of fake API payloads used by [MockApiService] and mock repositories.
 */
@Singleton
class MockDataProvider @Inject constructor() {

    private val usersState = demoUsers.toMutableList()

    fun authLoginResponse(request: AuthRequestDto): ApiResponseDto<SignInDataDto> {
        val username = request.username
        val user = usersState.find {
            it.email.equals(username, ignoreCase = true) ||
                it.mobileNumber?.filter { char -> char.isDigit() } == username.filter { char -> char.isDigit() }
        } ?: UserDto(
            id = "user_${username.hashCode()}",
            name = username.substringBefore("@").replaceFirstChar { it.uppercase() },
            email = if (username.contains('@')) username else "$username@snapshop.app",
            mobileNumber = if (username.contains('@')) null else username,
            avatarUrl = "https://picsum.photos/seed/$username/200/200",
        )

        return ApiResponseDto(
            statusCode = 200,
            message = "Welcome back! You have successfully signed in.",
            data = SignInDataDto(
                mongoId = user.id,
                accessToken = "mock_bearer_${user.id}_${System.currentTimeMillis()}",
                refreshToken = "mock_refresh_${user.id}_${System.currentTimeMillis()}",
            ),
        )
    }

    fun authRegisterResponse(request: AuthRequestDto): ApiResponseDto<SignInDataDto> = authLoginResponse(request)

    fun register(request: RegisterRequestDto): RegisterResponseDto {
        val fullName = request.fullName.trim()
        val username = request.username.trim()

        if (fullName.isBlank()) {
            throw IllegalArgumentException(REGISTER_FULL_NAME_REQUIRED)
        }

        val hasValidEmail = username.isNotBlank() &&
            android.util.Patterns.EMAIL_ADDRESS.matcher(username).matches()
        val hasValidMobile = username.isNotBlank() && isValidMobileNumber(username)

        if (!hasValidEmail && !hasValidMobile) {
            throw IllegalArgumentException(REGISTER_EMAIL_INVALID)
        }
        if (hasValidEmail && emailExists(username)) {
            throw IllegalArgumentException(REGISTER_EMAIL_EXISTS)
        }

        val sessionId = "otp_session_${System.currentTimeMillis()}"
        val otpCode = generateOtpCode()
        val contactKey = if (hasValidEmail) username.lowercase() else username
        val userId = "user_${contactKey.hashCode()}"

        if (hasValidEmail) {
            registeredEmails.add(username.lowercase())
        }
        pendingRegistrations[contactKey] = PendingRegistration(
            userId = userId,
            fullName = fullName,
            email = if (hasValidEmail) username else "",
            mobileNumber = if (hasValidMobile) username else "",
            password = request.password,
            sessionId = sessionId,
            otpCode = otpCode,
            isVerified = false,
        )

        return RegisterResponseDto(
            email = username,
            sessionId = sessionId,
            isVerified = false,
            expiresAt = System.currentTimeMillis() + OTP_EXPIRY_MS,
        )
    }

    private fun isValidMobileNumber(phone: String): Boolean {
        val cleaned = phone.replace(" ", "").replace("-", "")
        val digitsOnly = if (cleaned.startsWith("+")) cleaned.substring(1) else cleaned
        return digitsOnly.isNotEmpty() && digitsOnly.all { it.isDigit() } && digitsOnly.length in 7..15
    }

    fun emailExists(email: String): Boolean =
        registeredEmails.contains(email.trim().lowercase())

    private fun generateOtpCode(): String =
        (100_000..999_999).random().toString()

    fun profileResponse(userId: String? = null): UserDto {
        return usersState.find { it.id == userId } ?: usersState.first()
    }

    fun updateProfile(
        userId: String?,
        name: String,
        email: String,
        mobileNumber: String,
    ): UserDto {
        val index = usersState.indexOfFirst { it.id == userId }
        if (index != -1) {
            val updated = usersState[index].copy(
                name = name,
                email = email,
                mobileNumber = mobileNumber,
            )
            usersState[index] = updated
            return updated
        }
        val newUser = UserDto(
            id = userId ?: "user_default",
            name = name,
            email = email,
            mobileNumber = mobileNumber,
            avatarUrl = "https://picsum.photos/seed/default/200/200",
        )
        usersState.add(newUser)
        return newUser
    }

    fun updateProfileImage(userId: String?, imageUri: Uri): UserDto {
        val index = usersState.indexOfFirst { it.id == userId }
        val avatarUrl = imageUri.toString()
        if (index != -1) {
            val updated = usersState[index].copy(avatarUrl = avatarUrl)
            usersState[index] = updated
            return updated
        }
        return UserDto(
            id = userId ?: "user_default",
            name = "Snap Shop User",
            email = "user@snapshop.app",
            avatarUrl = avatarUrl,
        )
    }

    fun featuredProductsResponse(): ProductsResponseDto = ProductsResponseDto(
        products = products.take(4),
    )

    fun searchProductsResponse(query: String): ProductsResponseDto {
        val normalizedQuery = query.trim()
        val filtered = products.filter { product ->
            product.name.contains(normalizedQuery, ignoreCase = true) ||
                product.category.contains(normalizedQuery, ignoreCase = true) ||
                product.description.contains(normalizedQuery, ignoreCase = true) ||
                product.brand.contains(normalizedQuery, ignoreCase = true)
        }
        return ProductsResponseDto(products = filtered)
    }

    fun visualSearchResponse(): ProductsResponseDto = ProductsResponseDto(
        products = listOf(
            products[0].copy(matchScore = 0.94f),
            products[3].copy(matchScore = 0.87f),
            products[5].copy(matchScore = 0.81f),
        ),
    )

    fun searchHistoryResponse(): SearchHistoryApiResponse = SearchHistoryApiResponse(
        statusCode = 200,
        message = "Search history fetched successfully.",
        data = ProductSearchHistoryDataDto(history = searchHistoryItems),
    )

    @Deprecated("Use searchHistoryResponse")
    fun historyResponse(): HistoryResponseDto = HistoryResponseDto(history = historyItems)

    fun subscriptionSettingsResponse(): ApiResponseDto<List<SubscriptionPlanDto>> =
        ApiResponseDto(
            statusCode = 200,
            message = "Subscription settings fetched successfully.",
            data = subscriptionPlans,
        )

    fun isValidLogin(username: String, password: String): Boolean {
        if (username.isBlank() || password.isBlank()) return false
        return demoCredentials.any {
            it.first.equals(username, ignoreCase = true) && it.second == password
        }
    }

    private fun isValidMobile(phone: String): Boolean {
        val cleaned = phone.replace(" ", "").replace("-", "")
        val digitsOnly = if (cleaned.startsWith("+")) cleaned.substring(1) else cleaned
        return digitsOnly.isNotEmpty() && digitsOnly.all { it.isDigit() } && digitsOnly.length in 7..15
    }

    fun forgotPassword(username: String): ApiResponseDto<Map<String, Any>?> {
        val normalizedContact = username.trim()
        val isEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(normalizedContact).matches()
        val isMobile = isValidMobile(normalizedContact)

        if (normalizedContact.isBlank() || (!isEmail && !isMobile)) {
            throw IllegalArgumentException(FORGOT_PASSWORD_SEND_FAILED)
        }

        if (isEmail && !emailExists(normalizedContact)) {
            throw IllegalArgumentException(FORGOT_PASSWORD_SEND_FAILED)
        }

        val sessionId = "reset_session_${System.currentTimeMillis()}"
        val now = System.currentTimeMillis()
        val session = PasswordResetSession(
            sessionId = sessionId,
            email = normalizedContact,
            otpCode = AppConstants.MOCK_RESET_OTP,
            expiresAt = now + RESET_OTP_EXPIRY_MS,
            resendAvailableAt = now + RESET_RESEND_DELAY_MS,
            currentPassword = resolveCurrentPassword(normalizedContact),
            failureCount = 0,
            verified = false,
            resetToken = null,
            resetTokenExpiresAt = null,
        )
        passwordResetSessions[sessionId] = session

        return ApiResponseDto(
            statusCode = 200,
            message = "A 6 digit code was sent to $normalizedContact. Input the code to continue",
            data = emptyMap(),
        )
    }

    fun verifyOtp(request: VerifyOtpRequestDto): ApiResponseDto<VerifyOtpDataDto> {
        val contact = request.username.trim()

        passwordResetSessions.values.find { session ->
            matchesContact(session.email, contact)
        }?.let { session ->
            return verifyPasswordResetOtp(request, session)
        }

        profileVerificationSessions[normalizeContactKey(contact)]?.let { session ->
            return verifyProfileVerificationOtp(request, session)
        }

        val pending = pendingRegistrations.values.find { registration ->
            matchesContact(registration.email, contact) ||
                matchesContact(registration.mobileNumber, contact)
        } ?: throw IllegalArgumentException(OTP_INVALID_CODE)

        if (request.otp != pending.otpCode) {
            throw IllegalArgumentException(OTP_INVALID_CODE)
        }

        registeredEmails.add(pending.email.lowercase())
        pendingRegistrations.remove(pending.email.lowercase())

        return ApiResponseDto(
            statusCode = 200,
            message = OTP_VERIFICATION_SUCCESS_MESSAGE,
            data = VerifyOtpDataDto(
                id = pending.userId,
                email = pending.email,
                firstName = pending.fullName.substringBefore(" ").ifBlank { pending.fullName },
                lastName = pending.fullName.substringAfter(" ", ""),
                mobileNumber = pending.mobileNumber,
                accessToken = "mock_bearer_${pending.sessionId}_${System.currentTimeMillis()}",
                refreshToken = "mock_refresh_${pending.sessionId}_${System.currentTimeMillis()}",
            ),
        )
    }

    private fun matchesContact(
        storedContact: String,
        contact: String,
    ): Boolean {
        if (storedContact.isBlank() || contact.isBlank()) return false
        return storedContact.equals(contact, ignoreCase = true)
    }

    private fun verifyPasswordResetOtp(
        request: VerifyOtpRequestDto,
        session: PasswordResetSession,
    ): ApiResponseDto<VerifyOtpDataDto> {
        if (System.currentTimeMillis() > session.expiresAt) {
            throw IllegalArgumentException(OTP_CODE_EXPIRED)
        }

        if (session.failureCount >= AppConstants.OTP_MAX_FAILURES) {
            throw IllegalArgumentException(OTP_TOO_MANY_FAILS)
        }

        if (request.otp != session.otpCode) {
            val updated = session.copy(failureCount = session.failureCount + 1)
            passwordResetSessions[session.sessionId] = updated
            if (updated.failureCount >= AppConstants.OTP_MAX_FAILURES) {
                throw IllegalArgumentException(OTP_TOO_MANY_FAILS)
            }
            throw IllegalArgumentException(OTP_INVALID_CODE)
        }

        val resetToken = "reset_token_${session.sessionId}_${System.currentTimeMillis()}"
        val tokenExpiresAt = System.currentTimeMillis() + RESET_TOKEN_EXPIRY_MS
        passwordResetSessions[session.sessionId] = session.copy(
            verified = true,
            resetToken = resetToken,
            resetTokenExpiresAt = tokenExpiresAt,
            failureCount = 0,
        )

        return ApiResponseDto(
            statusCode = 200,
            message = OTP_VERIFICATION_SUCCESS_MESSAGE,
            data = VerifyOtpDataDto(
                email = session.email,
                resetToken = resetToken,
            ),
        )
    }

    fun resendOtp(username: String) {
        val contact = username.trim()

        passwordResetSessions.values.find { session ->
            matchesContact(session.email, contact)
        }?.let { session ->
            resendPasswordResetOtp(session)
            return
        }

        val pending = pendingRegistrations.values.find { registration ->
            matchesContact(registration.email, contact) ||
                matchesContact(registration.mobileNumber, contact)
        }
        if (pending != null) {
            pendingRegistrations[pending.email.lowercase()] = pending.copy(
                otpCode = generateOtpCode(),
            )
            return
        }

        storeProfileVerificationOtp(contact)
    }

    private fun storeProfileVerificationOtp(contact: String) {
        val now = System.currentTimeMillis()
        profileVerificationSessions[normalizeContactKey(contact)] = ProfileVerificationSession(
            contact = contact,
            otpCode = AppConstants.MOCK_RESET_OTP,
            expiresAt = now + RESET_OTP_EXPIRY_MS,
        )
    }

    private fun verifyProfileVerificationOtp(
        request: VerifyOtpRequestDto,
        session: ProfileVerificationSession,
    ): ApiResponseDto<VerifyOtpDataDto> {
        val contactKey = normalizeContactKey(request.username.trim())
        if (System.currentTimeMillis() > session.expiresAt) {
            throw IllegalArgumentException(OTP_CODE_EXPIRED)
        }
        if (session.failureCount >= AppConstants.OTP_MAX_FAILURES) {
            throw IllegalArgumentException(OTP_TOO_MANY_FAILS)
        }
        if (request.otp != session.otpCode) {
            val updated = session.copy(failureCount = session.failureCount + 1)
            profileVerificationSessions[contactKey] = updated
            if (updated.failureCount >= AppConstants.OTP_MAX_FAILURES) {
                throw IllegalArgumentException(OTP_TOO_MANY_FAILS)
            }
            throw IllegalArgumentException(OTP_INVALID_CODE)
        }
        profileVerificationSessions.remove(contactKey)
        return ApiResponseDto(
            statusCode = 200,
            message = OTP_VERIFICATION_SUCCESS_MESSAGE,
            data = VerifyOtpDataDto(email = session.contact),
        )
    }

    private fun normalizeContactKey(contact: String): String = contact.trim().lowercase()

    private fun resendPasswordResetOtp(session: PasswordResetSession) {
        val now = System.currentTimeMillis()
        if (now < session.resendAvailableAt) {
            throw IllegalArgumentException(OTP_RESEND_NOT_AVAILABLE)
        }

        val updated = session.copy(
            otpCode = AppConstants.MOCK_RESET_OTP,
            expiresAt = now + RESET_OTP_EXPIRY_MS,
            resendAvailableAt = now + RESET_RESEND_DELAY_MS,
            failureCount = 0,
            verified = false,
            resetToken = null,
            resetTokenExpiresAt = null,
        )
        passwordResetSessions[session.sessionId] = updated
    }

    fun resetPassword(request: ResetPasswordRequestDto): ApiResponseDto<Map<String, Any>?> {
        val session = passwordResetSessions.values.find {
            it.email.equals(request.username, ignoreCase = true) && it.verified
        } ?: throw IllegalArgumentException(RESET_LINK_EXPIRED)

        if (request.password.length < 8) {
            throw IllegalArgumentException(RESET_PASSWORD_TOO_SHORT)
        }

        if (request.password != request.confirmPassword) {
            throw IllegalArgumentException(RESET_PASSWORDS_DO_NOT_MATCH)
        }

        if (request.password == session.currentPassword) {
            throw IllegalArgumentException(RESET_PASSWORD_SAME_AS_CURRENT)
        }

        passwordResetSessions.remove(session.sessionId)

        return ApiResponseDto(
            statusCode = 200,
            message = "Password reset successfully",
            data = emptyMap(),
        )
    }

    fun getPasswordResetSession(sessionId: String): PasswordResetSession? =
        passwordResetSessions[sessionId]

    private fun resolveCurrentPassword(email: String): String =
        demoCredentials.find { it.first.equals(email, ignoreCase = true) }?.second
            ?: AppConstants.MOCK_CURRENT_PASSWORD

    companion object {
        const val FORGOT_PASSWORD_SUCCESS_MESSAGE =
            "If this email is registered a reset link has been sent."
        const val FORGOT_PASSWORD_SEND_FAILED = "Failed to send. Try again."
        const val OTP_VERIFICATION_SUCCESS_MESSAGE = "OTP verification successful"
        const val OTP_INVALID_CODE = "Invalid code"
        const val OTP_CODE_EXPIRED = "Code expired"
        const val OTP_TOO_MANY_FAILS = "Too many fails. Request new code."
        const val OTP_RESEND_NOT_AVAILABLE = "Resend is not available yet"
        const val RESET_PASSWORDS_DO_NOT_MATCH = "Passwords do not match"
        const val RESET_PASSWORD_SAME_AS_CURRENT = "Must be different from current password"
        const val RESET_PASSWORD_TOO_SHORT = "Password must be at least 8 characters"
        const val RESET_LINK_EXPIRED = "Link has expired"

        private const val OTP_EXPIRY_MS = 10 * 60 * 1000L
        private const val RESET_OTP_EXPIRY_MS = AppConstants.OTP_EXPIRY_SECONDS * 1000L
        private const val RESET_RESEND_DELAY_MS = AppConstants.OTP_RESEND_DELAY_SECONDS * 1000L
        private const val RESET_TOKEN_EXPIRY_MS = 15 * 60 * 1000L

        val passwordResetSessions: MutableMap<String, PasswordResetSession> = mutableMapOf()
        val profileVerificationSessions: MutableMap<String, ProfileVerificationSession> = mutableMapOf()

        data class PasswordResetSession(
            val sessionId: String,
            val email: String,
            val otpCode: String,
            val expiresAt: Long,
            val resendAvailableAt: Long,
            val currentPassword: String,
            val failureCount: Int,
            val verified: Boolean,
            val resetToken: String?,
            val resetTokenExpiresAt: Long?,
        )

        data class ProfileVerificationSession(
            val contact: String,
            val otpCode: String,
            val expiresAt: Long,
            val failureCount: Int = 0,
        )

        const val REGISTER_FULL_NAME_REQUIRED = "Full name is required"
        const val REGISTER_EMAIL_INVALID = "Please enter a valid email"
        const val REGISTER_EMAIL_EXISTS = "Email already exists"

        val demoCredentials = listOf(
            "demo@snapshop.com" to "Password@123",
            "jane@email.com" to "password",
            "demo@snapshop.app" to "SnapShop123!",
        )

        val demoUsers: List<UserDto> = listOf(
            UserDto(
                id = "user_demo",
                name = "Demo Shopper",
                email = "demo@snapshop.com",
                avatarUrl = "https://picsum.photos/seed/demo-shopper/200/200",
            ),
            UserDto(
                id = "user_001",
                name = "Jane Cooper",
                email = "jane@email.com",
                avatarUrl = "https://picsum.photos/seed/jane-cooper/200/200",
            ),
            UserDto(
                id = "user_002",
                name = "Alex Rivera",
                email = "demo@snapshop.app",
                avatarUrl = "https://picsum.photos/seed/alex-rivera/200/200",
            ),
        )

        val registeredEmails: MutableSet<String> = demoUsers
            .map { it.email.lowercase() }
            .toMutableSet()

        val pendingRegistrations: MutableMap<String, PendingRegistration> = mutableMapOf()

        data class PendingRegistration(
            val userId: String,
            val fullName: String,
            val email: String,
            val mobileNumber: String,
            val password: String,
            val sessionId: String,
            val otpCode: String,
            val isVerified: Boolean,
        )

        val products: List<ProductDto> = listOf(
            ProductDto(
                id = "prod_001",
                name = "Lululemon Align High-Rise Pant",
                description = "Buttery-soft Nulu fabric legging in navy, 25\" inseam",
                price = 98.00,
                imageUrl = "https://picsum.photos/seed/lululemon-align/400/400",
                category = "Activewear",
                brand = "Lululemon",
                rating = 4.8f,
                matchScore = 0.94f,
            ),
            ProductDto(
                id = "prod_002",
                name = "Nike Air Force 1 '07",
                description = "Classic white leather sneaker with Air cushioning",
                price = 115.00,
                imageUrl = "https://picsum.photos/seed/nike-af1/400/400",
                category = "Footwear",
                brand = "Nike",
                rating = 4.7f,
                matchScore = 0.91f,
            ),
            ProductDto(
                id = "prod_003",
                name = "Zara Oversized Blazer",
                description = "Structured double-breasted blazer in charcoal",
                price = 89.90,
                imageUrl = "https://picsum.photos/seed/zara-blazer/400/400",
                category = "Outerwear",
                brand = "Zara",
                rating = 4.4f,
                matchScore = 0.88f,
            ),
            ProductDto(
                id = "prod_004",
                name = "Coach Tabby Shoulder Bag",
                description = "Pebbled leather shoulder bag with signature hardware",
                price = 395.00,
                imageUrl = "https://picsum.photos/seed/coach-tabby/400/400",
                category = "Accessories",
                brand = "Coach",
                rating = 4.6f,
                matchScore = 0.86f,
            ),
            ProductDto(
                id = "prod_005",
                name = "Ray-Ban Aviator Classic",
                description = "Gold frame sunglasses with green G-15 lenses",
                price = 163.00,
                imageUrl = "https://picsum.photos/seed/rayban-aviator/400/400",
                category = "Accessories",
                brand = "Ray-Ban",
                rating = 4.5f,
                matchScore = 0.83f,
            ),
            ProductDto(
                id = "prod_006",
                name = "Uniqlo Ultra Light Down Jacket",
                description = "Packable puffer jacket in matte black",
                price = 69.90,
                imageUrl = "https://picsum.photos/seed/uniqlo-down/400/400",
                category = "Outerwear",
                brand = "Uniqlo",
                rating = 4.3f,
                matchScore = 0.81f,
            ),
            ProductDto(
                id = "prod_007",
                name = "Adidas Samba OG",
                description = "Retro suede sneaker with gum sole",
                price = 100.00,
                imageUrl = "https://picsum.photos/seed/adidas-samba/400/400",
                category = "Footwear",
                brand = "Adidas",
                rating = 4.6f,
                matchScore = 0.79f,
            ),
            ProductDto(
                id = "prod_008",
                name = "Skims Cotton Jersey T-Shirt",
                description = "Fitted crew neck tee in stone",
                price = 48.00,
                imageUrl = "https://picsum.photos/seed/skims-tee/400/400",
                category = "Apparel",
                brand = "Skims",
                rating = 4.2f,
                matchScore = 0.76f,
            ),
        )

        val searchHistoryItems: List<SearchHistoryDto> = listOf(
            SearchHistoryDto(
                id = "snap_001",
                productImageUrl = "https://picsum.photos/seed/necklace/400/600",
                imageName = "YUNKAI 925 Sterling Silver Blue Diamond Ear Necklace",
                price = "$50",
                sourceSite = "Amazon",
                productKey = "sterling silver necklace",
                detailsPageUrl = "https://www.amazon.com",
                mode = "worldwide",
            ),
            SearchHistoryDto(
                id = "snap_002",
                productImageUrl = "https://picsum.photos/seed/sneakers/400/600",
                imageName = "1222 White Running Sneakers",
                price = "$89",
                sourceSite = "Nike",
                productKey = "white running sneakers",
                detailsPageUrl = "https://www.nike.com",
                mode = "worldwide",
            ),
            SearchHistoryDto(
                id = "snap_003",
                productImageUrl = "https://picsum.photos/seed/chair/400/600",
                imageName = "Mid-Century Accent Grey-Black Chair",
                price = "$75",
                sourceSite = "Wayfair",
                productKey = "accent chair",
                detailsPageUrl = "https://www.wayfair.com",
                mode = "local",
            ),
            SearchHistoryDto(
                id = "snap_004",
                productImageUrl = "https://picsum.photos/seed/headphones/400/600",
                imageName = "Sony WH-CH520 Wireless Headphones",
                price = "$199",
                sourceSite = "Sony",
                productKey = "wireless headphones",
                detailsPageUrl = "https://www.sony.com",
                mode = "worldwide",
            ),
            SearchHistoryDto(
                id = "snap_005",
                productImageUrl = "https://picsum.photos/seed/lamp/400/600",
                imageName = "Modern Gold Table Lamp",
                price = "$120",
                sourceSite = "IKEA",
                productKey = "table lamp",
                detailsPageUrl = "https://www.ikea.com",
                mode = "local",
            ),
            SearchHistoryDto(
                id = "snap_006",
                productImageUrl = "https://picsum.photos/seed/coffeemachine/400/600",
                imageName = "Stainless Steel Coffee Machine",
                price = "$349",
                sourceSite = "Breville",
                productKey = "coffee machine",
                detailsPageUrl = "https://www.breville.com",
                mode = "worldwide",
            ),
        )

        val historyItems: List<SnapDto> = listOf(
            SnapDto(
                id = "snap_001",
                imageUrl = "https://picsum.photos/seed/necklace/400/600",
                title = "YUNKAI 925 Sterling Silver Blue Diamond Ear Necklace",
                price = "$50",
                brand = "Amazon",
                createdAt = System.currentTimeMillis() - 3_600_000,
            ),
            SnapDto(
                id = "snap_002",
                imageUrl = "https://picsum.photos/seed/sneakers/400/600",
                title = "1222 White Running Sneakers",
                price = "$89",
                brand = "Nike",
                createdAt = System.currentTimeMillis() - 86_400_000,
            ),
            SnapDto(
                id = "snap_003",
                imageUrl = "https://picsum.photos/seed/chair/400/600",
                title = "Mid-Century Accent Grey-Black Chair",
                price = "$75",
                brand = "Wayfair",
                createdAt = System.currentTimeMillis() - 172_800_000,
            ),
            SnapDto(
                id = "snap_004",
                imageUrl = "https://picsum.photos/seed/headphones/400/600",
                title = "Sony WH-CH520 Wireless Headphones",
                price = "$199",
                brand = "Sony",
                createdAt = System.currentTimeMillis() - 259_200_000,
            ),
            SnapDto(
                id = "snap_005",
                imageUrl = "https://picsum.photos/seed/lamp/400/600",
                title = "Modern Gold Table Lamp",
                price = "$120",
                brand = "IKEA",
                createdAt = System.currentTimeMillis() - 432_000_000,
            ),
            SnapDto(
                id = "snap_006",
                imageUrl = "https://picsum.photos/seed/coffeemachine/400/600",
                title = "Stainless Steel Coffee Machine",
                price = "$349",
                brand = "Breville",
                createdAt = System.currentTimeMillis() - 518_400_000,
            ),
        )

        val subscriptionPlans: List<SubscriptionPlanDto> = listOf(
            SubscriptionPlanDto(
                id = "plan_monthly",
                name = "Monthly",
                price = 4.99,
                billingPeriod = "month",
                features = listOf(
                    "Unlimited searches",
                    "All features"
                ),
            ),
            SubscriptionPlanDto(
                id = "plan_yearly",
                name = "Yearly",
                price = 39.99,
                billingPeriod = "year",
                features = listOf(
                    "Unlimited searches",
                    "All features"
                ),
                isPopular = true,
            ),
        )
    }
}
