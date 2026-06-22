package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SubscriptionSettingsDataDto(
    @SerializedName("plans") val plans: List<SubscriptionPlanDto>? = null,
    @SerializedName("subscriptionPlans") val subscriptionPlans: List<SubscriptionPlanDto>? = null,
    @SerializedName("items") val items: List<SubscriptionPlanDto>? = null,
    @SerializedName("free_search_limit") val freeSearchLimit: Int? = null,
    @SerializedName("freeSearchLimit") val freeSearchLimitCamel: Int? = null,
) {
    fun resolvePlans(): List<SubscriptionPlanDto> {
        return plans.orEmpty()
            .ifEmpty { subscriptionPlans.orEmpty() }
            .ifEmpty { items.orEmpty() }
    }

    fun resolveFreeSearchLimit(): Int? = freeSearchLimit ?: freeSearchLimitCamel
}
