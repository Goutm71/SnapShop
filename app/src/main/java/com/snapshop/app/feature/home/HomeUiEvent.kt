package com.snapshop.app.feature.home

sealed interface HomeUiEvent {
    data object NavigateToCamera : HomeUiEvent
    data object NavigateToSubscription : HomeUiEvent
}
