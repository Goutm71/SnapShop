package com.snapshop.app.feature.auth.forgotpassword

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.snapshop.app.core.navigation.ForgotPassword
import com.snapshop.app.core.navigation.Home
import com.snapshop.app.core.navigation.Login
import com.snapshop.app.core.navigation.navigateAndClearBackStack
import com.snapshop.app.core.navigation.OTPVerification
import com.snapshop.app.core.navigation.OtpVerificationFlow
import com.snapshop.app.core.navigation.ResetPassword

fun NavGraphBuilder.forgotPasswordGraph(navController: NavHostController) {
    composable<ForgotPassword> {
        ForgotPasswordScreen(
            onNavigateToOtpVerification = { email, mobileNumber, sessionId ->
                navController.navigate(
                    OTPVerification(
                        email = email,
                        mobileNumber = mobileNumber,
                        sessionId = sessionId,
                        flow = OtpVerificationFlow.ForgotPassword,
                    ),
                ) {
                    popUpTo(ForgotPassword) { inclusive = true }
                    launchSingleTop = true
                }
            },
            onNavigateToLogin = {
                navController.navigate(Login) {
                    popUpTo(ForgotPassword) { inclusive = true }
                    launchSingleTop = true
                }
            },
            onNavigateBack = { navController.popBackStack() },
        )
    }

    composable<OTPVerification> {
        OtpVerificationScreen(
            onNavigateToHome = {
                navController.navigateAndClearBackStack(Home)
            },
            onNavigateBack = { navController.popBackStack() },
        )
    }

    composable<ResetPassword> {
        ResetPasswordScreen(
            onNavigateToLogin = {
                navController.navigateAndClearBackStack(Login)
            },
            onNavigateBack = { navController.popBackStack() },
        )
    }
}
