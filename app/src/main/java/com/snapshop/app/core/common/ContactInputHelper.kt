package com.snapshop.app.core.common

import com.snapshop.app.core.model.Country
import com.snapshop.app.core.model.ParsedPhone

object ContactInputHelper {

    const val DEFAULT_COUNTRY_CODE = "+1"

    fun defaultApiDialCode(): String = Countries.dialCodeFor(Countries.AUSTRALIA_ISO)

    fun formatMobileForApi(input: String): String =
        formatContactForApi(input.trim(), defaultApiDialCode())

    fun isPhoneInput(input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return false
        if (trimmed.contains('@')) return false
        if (trimmed.any { it.isLetter() }) return false
        return trimmed.any { it.isDigit() }
    }

    fun sanitizePhoneInput(input: String): String =
        input.filter { it.isDigit() }.take(15)

    fun sanitizeEmailOrMobileInput(input: String): String =
        if (isPhoneInput(input)) sanitizePhoneInput(input) else input

    fun formatUsernameForApi(input: String): String {
        val trimmed = input.trim()
        return if (isPhoneInput(trimmed)) sanitizePhoneInput(trimmed) else trimmed
    }

    fun formatRegistrationUsernameForApi(input: String): String {
        val trimmed = input.trim()
        return if (isPhoneInput(trimmed)) formatContactForApi(trimmed, defaultApiDialCode()) else trimmed
    }

    fun splitUsernameForOtp(username: String): Pair<String, String> {
        val trimmed = username.trim()
        return if (trimmed.contains('@')) {
            trimmed to ""
        } else {
            "" to trimmed
        }
    }

    fun formatContactForApi(input: String, dialCode: String = DEFAULT_COUNTRY_CODE): String {
        val trimmed = input.trim()
        if (!isPhoneInput(trimmed)) return trimmed

        val cleaned = trimmed.replace(" ", "").replace("-", "")
        if (cleaned.startsWith("+")) return cleaned

        return "$dialCode${sanitizePhoneInput(trimmed)}"
    }

    fun parseStoredPhone(storedValue: String): ParsedPhone? {
        val cleaned = storedValue.trim().replace(" ", "").replace("-", "")
        if (cleaned.isEmpty()) return null

        if (!cleaned.startsWith("+")) {
            return ParsedPhone(
                countryIso = Countries.DEFAULT_ISO,
                dialCode = Countries.default.dialCode,
                nationalNumber = sanitizePhoneInput(cleaned),
            )
        }

        val match = Countries.all
            .sortedByDescending { it.dialCode.length }
            .firstOrNull { cleaned.startsWith(it.dialCode) }
            ?: return ParsedPhone(
                countryIso = Countries.DEFAULT_ISO,
                dialCode = DEFAULT_COUNTRY_CODE,
                nationalNumber = cleaned.removePrefix("+"),
            )

        return ParsedPhone(
            countryIso = match.isoCode,
            dialCode = match.dialCode,
            nationalNumber = cleaned.removePrefix(match.dialCode),
        )
    }

    fun countryForIso(isoCode: String): Country =
        Countries.findByIso(isoCode) ?: Countries.default
}
