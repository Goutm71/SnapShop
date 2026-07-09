package com.snapshop.app.core.network

import com.snapshop.app.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

object NetworkHeaders {
    const val ACCESS_TOKEN = "x-access-token"
    const val AUTHORIZATION = "Authorization"
    const val ACCEPT = "Accept"
    const val ACCEPT_LANGUAGE = "accept-language"
    const val DEVICE_TYPE = "devicetype"
    const val KIDS = "kids"

    const val DEFAULT_ACCEPT_LANGUAGE = "en"
    const val DEFAULT_DEVICE_TYPE = "android"
    const val DEFAULT_KIDS = "false"
}

@Singleton
class NetworkClient @Inject constructor(
    private val authInterceptor: AuthInterceptor,
    private val unauthorizedInterceptor: UnauthorizedInterceptor,
) {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.API_FALLBACK_IP.isNotBlank()) {
                dns(FallbackDns(BuildConfig.API_HOST, BuildConfig.API_FALLBACK_IP))
            }
        }
        .addInterceptor(authInterceptor)
        .addInterceptor(unauthorizedInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(BuildConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(BuildConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(BuildConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val xAccessToken = tokenManager.accessToken()
            .trim()
            .replace("\n", "")
            .replace("\r", "")

        val requestBuilder = chain.request().newBuilder()
            .addHeader(NetworkHeaders.ACCEPT, "application/json; charset=UTF-8")
            .addHeader(NetworkHeaders.ACCESS_TOKEN, xAccessToken)
            .addHeader(NetworkHeaders.ACCEPT_LANGUAGE, NetworkHeaders.DEFAULT_ACCEPT_LANGUAGE)
            .addHeader(NetworkHeaders.DEVICE_TYPE, NetworkHeaders.DEFAULT_DEVICE_TYPE)
            .addHeader(NetworkHeaders.KIDS, NetworkHeaders.DEFAULT_KIDS)

        if (chain.request().header("Content-Type") == null) {
            requestBuilder.addHeader("Content-Type", "application/json; charset=UTF-8")
        }

        tokenManager.bearerToken()?.let { token ->
            requestBuilder.addHeader(NetworkHeaders.AUTHORIZATION, "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
