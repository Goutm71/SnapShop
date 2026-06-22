package com.snapshop.app.data.mapper

import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.model.User
import com.snapshop.app.data.remote.dto.ApiResponseDto
import com.snapshop.app.data.remote.dto.CustomerDetailsDto
import com.snapshop.app.data.remote.dto.CustomerSubscriptionDto
import com.snapshop.app.data.remote.dto.CustomerUserDto

fun ApiResponseDto<CustomerDetailsDto>.toUser(): User {
    if (statusCode != 200) {
        throw IllegalStateException(message)
    }
    return data?.toDomain() ?: throw IllegalStateException(message)
}

fun CustomerDetailsDto.toDomain(): User {
    val customer = user ?: throw IllegalStateException("Customer profile is missing user data")
    return customer.toDomain(subscription)
}

fun CustomerUserDto.toDomain(subscription: CustomerSubscriptionDto?): User {
    val subscriptionInfo = subscription ?: CustomerSubscriptionDto()
    val firstName = firstName.orEmpty()
    val lastName = lastName.orEmpty()
    val resolvedName = listOf(firstName, lastName)
        .filter { it.isNotBlank() }
        .joinToString(" ")
        .trim()

    val subscriptionType = subscriptionInfo.type.orEmpty().ifBlank { "free" }
    val isSubscribed = !subscriptionType.equals("free", ignoreCase = true)
    val searchCount = subscriptionInfo.totalSearchCount ?: 0
    val searchLimit = if (isSubscribed) {
        AppConstants.PREMIUM_SEARCH_LIMIT
    } else {
        AppConstants.FREE_SEARCH_LIMIT
    }

    return User(
        id = userId.orEmpty(),
        firstName = firstName,
        lastName = lastName,
        name = resolvedName,
        email = email.orEmpty(),
        mobileNumber = mobileNumber.orEmpty(),
        avatarUrl = imageThumbUrl?.takeIf { it.isNotBlank() },
        notificationsEnabled = notification ?: false,
        snapsUsed = searchCount,
        snapsTotal = searchLimit,
        subscriptionType = subscriptionType,
        planName = subscriptionInfo.planName.orEmpty().ifBlank { "Free" },
        billingCycle = subscriptionInfo.billingCycle,
        isSubscribed = isSubscribed,
    )
}
