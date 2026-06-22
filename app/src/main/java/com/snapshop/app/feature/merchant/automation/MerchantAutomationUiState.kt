package com.snapshop.app.feature.merchant.automation

import com.snapshop.app.core.merchant.AutomationPhase

data class MerchantAutomationUiState(
    val merchantUrl: String,
    val merchantName: String,
    val resultId: String,
    val phase: AutomationPhase = AutomationPhase.Idle,
    val showContinuePurchase: Boolean = false,
    val statusMessage: String = "",
) {
    val showBlockingLoader: Boolean
        get() = when (phase) {
            AutomationPhase.Complete,
            AutomationPhase.AutomationFailed,
            AutomationPhase.Idle,
            -> false
            else -> true
        }
}
