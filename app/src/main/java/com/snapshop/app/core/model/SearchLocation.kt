package com.snapshop.app.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class SearchLocation(
    val latitude: String,
    val longitude: String,
    val locationLabel: String,
)
