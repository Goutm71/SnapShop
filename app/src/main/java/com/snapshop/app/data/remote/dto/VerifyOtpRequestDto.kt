package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class VerifyOtpRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("otp") val otp: String,
    @SerializedName("device_type") val deviceType: String,
    @SerializedName("device_token") val deviceToken: String,
) {
    companion object {
        fun create(
            email: String,
            otp: String,
            deviceType: String,
            deviceToken: String,
        ): VerifyOtpRequestDto {
            val resolvedEmail = email.trim()
            require(resolvedEmail.isNotBlank()) { "Email must be provided" }
            return VerifyOtpRequestDto(
                email = resolvedEmail,
                otp = otp,
                deviceType = deviceType,
                deviceToken = deviceToken,
            )
        }

        fun displayContact(email: String, mobileNumber: String): String =
            email.trim().ifBlank { mobileNumber.trim() }
    }
}
