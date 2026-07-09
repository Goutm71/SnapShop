package com.snapshop.app.core.network

import com.snapshop.app.core.common.HttpErrorParser
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnauthorizedInterceptor @Inject constructor(
    private val tokenManager: TokenManager,
    private val sessionManager: SessionManager,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (shouldHandleUnauthorized(request.url.encodedPath) &&
            HttpErrorParser.isUnauthorizedStatus(response.code)
        ) {
            sessionManager.clearSessionOnUnauthorized()
        }

        return response
    }

    private fun shouldHandleUnauthorized(path: String): Boolean {
        if (tokenManager.bearerToken().isNullOrBlank()) return false
        return !PUBLIC_AUTH_PATHS.any { path.contains(it) }
    }

    private companion object {
        val PUBLIC_AUTH_PATHS = listOf(
            "auth/customer/sign-in",
            "auth/customer/sign-up",
            "auth/forgot-password",
            "auth/customer/verify-otp",
            "auth/customer/resend-otp",
            "auth/reset-password",
        )
    }
}
