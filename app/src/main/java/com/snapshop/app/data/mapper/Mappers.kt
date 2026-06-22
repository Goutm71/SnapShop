package com.snapshop.app.data.mapper

import com.snapshop.app.core.model.OtpSession
import com.snapshop.app.core.model.RegistrationResult
import com.snapshop.app.core.model.ResetSession
import com.snapshop.app.core.model.VerifiedResetSession
import com.snapshop.app.core.model.Product
import com.snapshop.app.core.model.Snap
import com.snapshop.app.core.model.SubscriptionPlan
import com.snapshop.app.core.model.User
import com.snapshop.app.data.remote.dto.ProductDto
import com.snapshop.app.data.remote.dto.ForgotPasswordResponseDto
import com.snapshop.app.data.remote.dto.ApiResponseDto
import com.snapshop.app.data.remote.dto.RegisterResponseDto
import com.snapshop.app.data.remote.dto.SignInDataDto
import com.snapshop.app.data.remote.dto.VerifyOtpDataDto
import com.snapshop.app.data.remote.dto.SnapDto
import com.snapshop.app.data.remote.dto.SubscriptionPlanDto
import com.snapshop.app.data.remote.dto.SubscriptionSettingsDataDto
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.data.remote.dto.UserDto

fun ForgotPasswordResponseDto.toDomain(): ResetSession = ResetSession(
    email = email,
    sessionId = sessionId,
)

fun ApiResponseDto<SignInDataDto>.toLoginResult(email: String): Pair<String, User> {
    if (statusCode != 200) {
        throw IllegalStateException(message)
    }
    val signInData = data ?: throw IllegalStateException(message)
    val userId = signInData.mongoId?.takeIf { it.isNotBlank() }
        ?: signInData.id?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException(message)
    val accessToken = signInData.accessToken?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException(message)

    return accessToken to User(
        id = userId,
        name = "",
        email = email.trim(),
        mobileNumber = "",
        avatarUrl = null,
    )
}

fun ApiResponseDto<VerifyOtpDataDto>.toVerifiedResetSession(): VerifiedResetSession {
    if (statusCode != 200) {
        throw IllegalStateException(message)
    }
    return data?.toDomain() ?: throw IllegalStateException(message)
}

fun VerifyOtpDataDto.toDomain(): VerifiedResetSession = VerifiedResetSession(
    id = id?.takeIf { it.isNotBlank() } ?: mongoId.orEmpty(),
    email = email.orEmpty(),
    firstName = firstName.orEmpty(),
    lastName = lastName.orEmpty(),
    mobileNumber = mobileNumber.orEmpty(),
    accessToken = accessToken,
    refreshToken = refreshToken,
    imageThumbUrl = imageThumbUrl,
    resetToken = resetToken,
)

fun RegisterResponseDto.toDomain(): OtpSession = OtpSession(
    email = email,
    sessionId = sessionId,
)

fun ApiResponseDto<*>.toRegistrationResult(
    email: String,
    mobileNumber: String,
): RegistrationResult = RegistrationResult(
    email = email.trim(),
    mobileNumber = mobileNumber.trim(),
    message = message,
)

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    mobileNumber = mobileNumber.orEmpty(),
    avatarUrl = avatarUrl,
    snapsUsed = if (id == "user_001") 4 else 6,
    snapsTotal = AppConstants.FREE_SEARCH_LIMIT,
    planName = if (id == "user_001") "Yearly Plan" else "Free",
    subscriptionType = if (id == "user_001") "premium" else "free",
    isSubscribed = id == "user_001",
)

fun ProductDto.toDomain(): Product = Product(
    id = id,
    name = name,
    description = description,
    price = price,
    imageUrl = imageUrl,
    category = category,
    brand = brand,
    rating = rating,
    matchScore = matchScore,
)

fun SnapDto.toDomain(): Snap = Snap(
    id = id,
    imageUrl = imageUrl,
    title = title,
    price = price,
    brand = brand,
    description = when (id) {
        "snap_001" -> "925 Sterling Silver Material: Both earrings and necklace are crafted from 925 sterling silver, ensuring comfort and hypoallergenic properties"
        "snap_002" -> "Classic white leather running sneakers with premium breathable material and comfortable sole for daily activities."
        "snap_003" -> "Modern mid-century accent chair in charcoal grey and black velvet, perfect for your living room or office space."
        "snap_004" -> "Sony wireless over-ear headphones with superior sound quality, noise cancellation, and up to 50 hours of battery life."
        else -> "Premium quality item sourced from local and global vendors."
    }
)

fun SubscriptionPlanDto.toDomain(): SubscriptionPlan = SubscriptionPlan(
    id = resolveId(),
    name = resolveName(),
    price = resolvePrice(),
    billingPeriod = resolveBillingPeriod(),
    features = features.orEmpty(),
    isPopular = isPopular,
)

fun ApiResponseDto<SubscriptionSettingsDataDto>.toSubscriptionPlans(): List<SubscriptionPlan> {
    if (statusCode != 200) {
        throw IllegalStateException(message)
    }
    return data?.resolvePlans().orEmpty().map { it.toDomain() }
}

fun List<ProductDto>.toDomainProducts(): List<Product> = map { it.toDomain() }
fun List<SnapDto>.toDomainSnaps(): List<Snap> = map { it.toDomain() }
fun List<SnapDto>.toDomainHistory(): List<Snap> = map { it.toDomain() }
fun List<SubscriptionPlanDto>.toDomainPlans(): List<SubscriptionPlan> = map { it.toDomain() }
