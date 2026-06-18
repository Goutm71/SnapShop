package com.snapshop.app.data.mapper

import com.snapshop.app.core.model.User
import com.snapshop.app.data.remote.dto.ApiResponseDto
import com.snapshop.app.data.remote.dto.CustomerProfileDto

fun ApiResponseDto<CustomerProfileDto>.toUser(): User {
    if (statusCode != 200) {
        throw IllegalStateException(message)
    }
    return data?.toDomain() ?: throw IllegalStateException(message)
}

fun CustomerProfileDto.toDomain(): User = User(
    id = id?.takeIf { it.isNotBlank() } ?: mongoId.orEmpty(),
    name = resolveName(),
    email = email.orEmpty(),
    mobileNumber = mobileNumber.orEmpty(),
    avatarUrl = imageThumbUrl?.takeIf { it.isNotBlank() } ?: image?.takeIf { it.isNotBlank() },
    snapsUsed = used ?: 0,
    snapsTotal = total ?: 10,
)

private fun CustomerProfileDto.resolveName(): String {
    name?.takeIf { it.isNotBlank() }?.let { return it }
    return listOfNotNull(
        firstName?.takeIf { it.isNotBlank() },
        lastName?.takeIf { it.isNotBlank() },
    ).joinToString(" ").trim()
}
