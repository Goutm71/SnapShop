package com.snapshop.app.feature.snaps

import androidx.compose.runtime.Immutable
import com.snapshop.app.core.model.Snap

@Immutable
data class SnapsUiState(
    val snaps: List<Snap> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
