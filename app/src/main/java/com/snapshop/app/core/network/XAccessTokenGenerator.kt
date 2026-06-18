package com.snapshop.app.core.network

import android.util.Base64
import com.snapshop.app.BuildConfig
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object XAccessTokenGenerator {

    fun generate(secret: String = BuildConfig.API_ACCESS_TOKEN_SECRET): String {
        val timestamp = (System.currentTimeMillis() / 1000).toString()
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        mac.init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), HMAC_ALGORITHM))
        val signatureBase64 = Base64.encodeToString(
            mac.doFinal(timestamp.toByteArray(Charsets.UTF_8)),
            Base64.NO_WRAP,
        )
        return "$timestamp.$signatureBase64"
    }

    private const val HMAC_ALGORITHM = "HmacSHA256"
}
