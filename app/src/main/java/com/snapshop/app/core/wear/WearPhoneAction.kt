package com.snapshop.app.core.wear

import com.snapshop.app.core.navigation.Camera
import com.snapshop.app.core.navigation.Home
import com.snapshop.app.core.navigation.SearchResult

sealed interface WearPhoneAction {
    data object OpenCamera : WearPhoneAction
    data class OpenSearchResult(val resultId: String) : WearPhoneAction
    data object OpenApp : WearPhoneAction
}

fun WearPhoneAction.navigationTarget(): Any? = when (this) {
    WearPhoneAction.OpenCamera -> Camera
    is WearPhoneAction.OpenSearchResult -> SearchResult(resultId)
    WearPhoneAction.OpenApp -> Home
}
