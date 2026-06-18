package com.snapshop.app.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class UserQuota(
    val used: Int,
    val total: Int,
) {
    val remaining: Int get() = (total - used).coerceAtLeast(0)

    val hasQuotaRemaining: Boolean get() = remaining > 0
}
