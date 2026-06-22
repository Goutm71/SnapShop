package com.snapshop.app.core.merchant

enum class AutomationPhase {
    Idle,
    LoadingPage,
    PageLoaded,
    AddingToCart,
    AddToCartSuccess,
    AddToCartFailed,
    OpeningCart,
    CartOpened,
    WaitingForNavigation,
    OpeningCheckout,
    CheckoutOpened,
    AutomationFailed,
    Complete,
}
