package com.snapshop.app.feature.subscription

import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.model.SubscriptionPlan
import com.snapshop.app.core.model.User

internal fun SubscriptionPlan.shortDisplayName(): String = when {
    billingPeriod.equals("monthly", ignoreCase = true) ||
        billingPeriod.equals("month", ignoreCase = true) -> "Monthly"
    billingPeriod.equals("yearly", ignoreCase = true) ||
        billingPeriod.equals("year", ignoreCase = true) -> "Yearly"
    else -> name.substringBefore(" ").ifBlank { name }
}

internal fun SubscriptionPlan.periodSuffix(): String = when {
    billingPeriod.equals("monthly", ignoreCase = true) ||
        billingPeriod.equals("month", ignoreCase = true) -> "Per Month"
    billingPeriod.equals("yearly", ignoreCase = true) ||
        billingPeriod.equals("year", ignoreCase = true) -> "Per Year"
    else -> "per $billingPeriod"
}

internal fun SubscriptionPlan.periodSuffixLowercase(): String = when {
    billingPeriod.equals("monthly", ignoreCase = true) ||
        billingPeriod.equals("month", ignoreCase = true) -> "per month"
    billingPeriod.equals("yearly", ignoreCase = true) ||
        billingPeriod.equals("year", ignoreCase = true) -> "per year"
    else -> "per $billingPeriod"
}

internal fun SubscriptionPlan.featuresSummary(): String =
    features.take(2).joinToString(" · ").ifBlank { "Unlimited searches · All features" }

internal fun SubscriptionPlan.formattedPrice(): String = String.format("$%.2f", price)

internal fun resolveCurrentPlanId(user: User, plans: List<SubscriptionPlan>): String? {
    if (!user.isSubscribed) return null

    return plans.firstOrNull { plan ->
        user.planName.contains(plan.shortDisplayName(), ignoreCase = true) ||
            user.planName.contains(plan.billingPeriod, ignoreCase = true) ||
            (
                plan.billingPeriod.contains("year", ignoreCase = true) &&
                    user.planName.contains("year", ignoreCase = true)
                ) ||
            (
                plan.billingPeriod.contains("month", ignoreCase = true) &&
                    user.planName.contains("month", ignoreCase = true)
                )
    }?.id ?: plans.firstOrNull { it.billingPeriod.contains("year", ignoreCase = true) }?.id
}

internal fun calculateYearlySavingsPercent(plans: List<SubscriptionPlan>): Int? {
    val monthly = plans.firstOrNull {
        it.billingPeriod.contains("month", ignoreCase = true)
    }?.price ?: return null
    val yearly = plans.firstOrNull {
        it.billingPeriod.contains("year", ignoreCase = true)
    }?.price ?: return null
    val annualMonthly = monthly * 12
    if (annualMonthly <= 0.0) return null
    return ((1 - yearly / annualMonthly) * 100).toInt().coerceAtLeast(0)
}

internal fun User.withSelectedPlan(plan: SubscriptionPlan): User = copy(
    isSubscribed = true,
    subscriptionType = plan.billingPeriod,
    planName = "${plan.shortDisplayName()} Plan",
    billingCycle = "${plan.formattedPrice()} ${plan.periodSuffixLowercase()}",
    snapsTotal = AppConstants.PREMIUM_SEARCH_LIMIT,
)
