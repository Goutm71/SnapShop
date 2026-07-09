package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.snapshop.app.core.common.ContactInputHelper

data class VerifyOtpRequestDto(
    @SerializedName("username") val username: String,
    @SerializedName("otp") val otp: String,
    @SerializedName("device_type") val deviceType: String,
    @SerializedName("device_token") val deviceToken: String,
) {
    companion object {
        fun create(
            username: String,
            otp: String,
            deviceType: String,
            deviceToken: String,
        ): VerifyOtpRequestDto {
            val resolvedUsername = username.trim()
            require(resolvedUsername.isNotBlank()) { "Username must be provided" }
            return VerifyOtpRequestDto(
                username = resolvedUsername,
                otp = otp,
                deviceType = deviceType,
                deviceToken = deviceToken,
            )
        }

        fun resolveUsername(email: String, mobileNumber: String): String {
            val emailTrimmed = email.trim()
            if (emailTrimmed.isNotBlank()) return emailTrimmed

            val mobile = mobileNumber.trim()
            if (mobile.startsWith("+")) return mobile

            return ContactInputHelper.formatMobileForApi(mobile)
        }

        fun displayContact(email: String, mobileNumber: String): String =
            email.trim().ifBlank { mobileNumber.trim() }
    }
}
