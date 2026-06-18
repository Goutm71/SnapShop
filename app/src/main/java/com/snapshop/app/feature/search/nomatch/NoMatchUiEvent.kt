package com.snapshop.app.feature.search.nomatch

sealed interface NoMatchUiEvent {
    data object NavigateToCamera : NoMatchUiEvent
    data object NavigateToHome : NoMatchUiEvent
}
