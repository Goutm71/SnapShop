package com.snapshop.app.core.common

import com.snapshop.app.core.model.Country

object Countries {

    const val DEFAULT_ISO = "US"
    const val AUSTRALIA_ISO = "AU"

    val default: Country
        get() = requireNotNull(findByIso(DEFAULT_ISO))

    private val allCountries = listOf(
        Country("US", "United States", "+1"),
        Country("CA", "Canada", "+1"),
        Country("IN", "India", "+91"),
        Country("GB", "United Kingdom", "+44"),
        Country("AU", "Australia", "+61"),
        Country("DE", "Germany", "+49"),
        Country("FR", "France", "+33"),
        Country("IT", "Italy", "+39"),
        Country("ES", "Spain", "+34"),
        Country("NL", "Netherlands", "+31"),
        Country("BE", "Belgium", "+32"),
        Country("CH", "Switzerland", "+41"),
        Country("AT", "Austria", "+43"),
        Country("SE", "Sweden", "+46"),
        Country("NO", "Norway", "+47"),
        Country("DK", "Denmark", "+45"),
        Country("FI", "Finland", "+358"),
        Country("IE", "Ireland", "+353"),
        Country("PT", "Portugal", "+351"),
        Country("PL", "Poland", "+48"),
        Country("CZ", "Czech Republic", "+420"),
        Country("GR", "Greece", "+30"),
        Country("RO", "Romania", "+40"),
        Country("HU", "Hungary", "+36"),
        Country("UA", "Ukraine", "+380"),
        Country("RU", "Russia", "+7"),
        Country("TR", "Turkey", "+90"),
        Country("SA", "Saudi Arabia", "+966"),
        Country("AE", "United Arab Emirates", "+971"),
        Country("IL", "Israel", "+972"),
        Country("EG", "Egypt", "+20"),
        Country("ZA", "South Africa", "+27"),
        Country("NG", "Nigeria", "+234"),
        Country("KE", "Kenya", "+254"),
        Country("PK", "Pakistan", "+92"),
        Country("BD", "Bangladesh", "+880"),
        Country("LK", "Sri Lanka", "+94"),
        Country("NP", "Nepal", "+977"),
        Country("CN", "China", "+86"),
        Country("JP", "Japan", "+81"),
        Country("KR", "South Korea", "+82"),
        Country("TW", "Taiwan", "+886"),
        Country("HK", "Hong Kong", "+852"),
        Country("SG", "Singapore", "+65"),
        Country("MY", "Malaysia", "+60"),
        Country("TH", "Thailand", "+66"),
        Country("VN", "Vietnam", "+84"),
        Country("PH", "Philippines", "+63"),
        Country("ID", "Indonesia", "+62"),
        Country("NZ", "New Zealand", "+64"),
        Country("MX", "Mexico", "+52"),
        Country("BR", "Brazil", "+55"),
        Country("AR", "Argentina", "+54"),
        Country("CL", "Chile", "+56"),
        Country("CO", "Colombia", "+57"),
        Country("PE", "Peru", "+51"),
        Country("VE", "Venezuela", "+58"),
        Country("QA", "Qatar", "+974"),
        Country("KW", "Kuwait", "+965"),
        Country("BH", "Bahrain", "+973"),
        Country("OM", "Oman", "+968"),
        Country("JO", "Jordan", "+962"),
        Country("LB", "Lebanon", "+961"),
        Country("IQ", "Iraq", "+964"),
        Country("IR", "Iran", "+98"),
        Country("AF", "Afghanistan", "+93"),
        Country("GH", "Ghana", "+233"),
        Country("ET", "Ethiopia", "+251"),
        Country("MA", "Morocco", "+212"),
        Country("DZ", "Algeria", "+213"),
        Country("TN", "Tunisia", "+216"),
        Country("SK", "Slovakia", "+421"),
        Country("HR", "Croatia", "+385"),
        Country("RS", "Serbia", "+381"),
        Country("BG", "Bulgaria", "+359"),
        Country("SI", "Slovenia", "+386"),
        Country("LT", "Lithuania", "+370"),
        Country("LV", "Latvia", "+371"),
        Country("EE", "Estonia", "+372"),
        Country("IS", "Iceland", "+354"),
        Country("LU", "Luxembourg", "+352"),
        Country("MT", "Malta", "+356"),
        Country("CY", "Cyprus", "+357"),
        Country("CR", "Costa Rica", "+506"),
        Country("PA", "Panama", "+507"),
        Country("DO", "Dominican Republic", "+1"),
        Country("PR", "Puerto Rico", "+1"),
        Country("JM", "Jamaica", "+1"),
        Country("TT", "Trinidad and Tobago", "+1"),
        Country("UY", "Uruguay", "+598"),
        Country("PY", "Paraguay", "+595"),
        Country("BO", "Bolivia", "+591"),
        Country("EC", "Ecuador", "+593"),
        Country("GT", "Guatemala", "+502"),
        Country("HN", "Honduras", "+504"),
        Country("SV", "El Salvador", "+503"),
        Country("NI", "Nicaragua", "+505"),
        Country("CU", "Cuba", "+53"),
    ).sortedBy { it.name }

    val all: List<Country> = allCountries

    private val byIso = allCountries.associateBy { it.isoCode }

    private val popularIsos = listOf("US", "IN", "GB", "CA", "AU", "DE", "FR", "AE", "SG")

    fun findByIso(isoCode: String): Country? = byIso[isoCode.uppercase()]

    fun dialCodeFor(isoCode: String): String =
        findByIso(isoCode)?.dialCode ?: default.dialCode

    fun search(query: String): List<Country> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return popularFirst()

        val lower = normalized.lowercase()
        return allCountries.filter { country ->
            country.name.lowercase().contains(lower) ||
                country.dialCode.contains(normalized) ||
                country.isoCode.lowercase().contains(lower)
        }
    }

    fun popularFirst(): List<Country> {
        val popular = popularIsos.mapNotNull(::findByIso)
        val popularSet = popularIsos.toSet()
        return popular + allCountries.filter { it.isoCode !in popularSet }
    }
}
