package com.snapshop.app.core.model

data class Country(
    val isoCode: String,
    val name: String,
    val dialCode: String,
) {
    val flagEmoji: String
        get() = isoCodeToFlagEmoji(isoCode)

    companion object {
        fun isoCodeToFlagEmoji(isoCode: String): String {
            if (isoCode.length != 2) return ""
            val upper = isoCode.uppercase()
            val first = Character.codePointAt(upper, 0) - 'A'.code + 0x1F1E6
            val second = Character.codePointAt(upper, 1) - 'A'.code + 0x1F1E6
            return String(intArrayOf(first, second), 0, 2)
        }
    }
}

data class ParsedPhone(
    val countryIso: String,
    val dialCode: String,
    val nationalNumber: String,
)
