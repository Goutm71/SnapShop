package com.snapshop.app.core.navigation

import com.snapshop.app.core.model.SearchScope
import kotlinx.serialization.Serializable

// Auth
@Serializable
data object Splash

@Serializable
data object Login

@Serializable
data object Register

@Serializable
enum class OtpVerificationFlow {
    Registration,
    ForgotPassword,
}

@Serializable
data class OTPVerification(
    val email: String = "",
    val mobileNumber: String = "",
    val sessionId: String = "",
    val flow: OtpVerificationFlow = OtpVerificationFlow.Registration,
)

@Serializable
data object ForgotPassword

@Serializable
data class ResetPassword(val username: String)

// Main bottom-navigation nested graph (preserves tab back stacks + ViewModels)
@Serializable
data object Main

// Main & search flow
@Serializable
data object Home

@Serializable
data object Camera

@Serializable
data class ConfirmPhoto(val imageUri: String)

@Serializable
data class Searching(
    val imageUri: String,
    val searchScope: SearchScope = SearchScope.WORLDWIDE,
)

@Serializable
data class SearchResult(val resultId: String)

@Serializable
data class MerchantAutomation(
    val merchantUrl: String,
    val merchantName: String,
    val resultId: String,
)

@Serializable
data object NoMatch

@Serializable
data object Snaps

@Serializable
data class SnapDetails(val snapId: String)

// Profile
@Serializable
data object Profile

@Serializable
data object EditProfile

@Serializable
data object ChangePassword

@Serializable
data object DeleteAccount

@Serializable
data object PrivacyPolicy

// Subscription
@Serializable
data object Subscription

@Serializable
data object SubscriptionSuccess
