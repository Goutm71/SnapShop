package com.snapshop.app.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class SearchQuota(
    val used: Int,
    val total: Int,
    val remaining: Int,
)
