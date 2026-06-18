package com.snapshop.app.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class SearchScope {
    LOCAL,
    WORLDWIDE,
}
