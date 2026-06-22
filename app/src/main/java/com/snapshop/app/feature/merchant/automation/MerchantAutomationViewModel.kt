package com.snapshop.app.feature.merchant.automation

import android.content.Context
import android.webkit.WebView
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.snapshop.app.R
import com.snapshop.app.core.common.sendUiEvent
import com.snapshop.app.core.merchant.AutomationPhase
import com.snapshop.app.core.merchant.MerchantAutomationLogger
import com.snapshop.app.core.merchant.MerchantHandlerFactory
import com.snapshop.app.core.merchant.WebViewAutomationManager
import com.snapshop.app.core.navigation.MerchantAutomation
import com.snapshop.app.core.util.DispatcherProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class MerchantAutomationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val handlerFactory: MerchantHandlerFactory,
    private val logger: MerchantAutomationLogger,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<MerchantAutomation>()

    private val _uiState = MutableStateFlow(
        MerchantAutomationUiState(
            merchantUrl = route.merchantUrl,
            merchantName = route.merchantName,
            resultId = route.resultId,
            phase = AutomationPhase.LoadingPage,
            statusMessage = context.getString(R.string.merchant_automation_loading_page),
        ),
    )
    val uiState: StateFlow<MerchantAutomationUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MerchantAutomationUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    private var automationManager: WebViewAutomationManager? = null
    private var hasStartedAutomation = false

    fun onAction(action: MerchantAutomationUiAction) {
        when (action) {
            MerchantAutomationUiAction.BackClicked -> {
                releaseAutomation()
                sendEvent(MerchantAutomationUiEvent.NavigateBack)
            }
            MerchantAutomationUiAction.ContinuePurchaseClicked -> {
                _uiState.update { current ->
                    current.copy(
                        showContinuePurchase = false,
                        statusMessage = "",
                        phase = AutomationPhase.Complete,
                    )
                }
            }
            is MerchantAutomationUiAction.WebViewReady -> bindWebView(action.webView)
        }
    }

    private fun bindWebView(webView: WebView) {
        if (automationManager != null) return

        automationManager = WebViewAutomationManager(
            webView = webView,
            handlerFactory = handlerFactory,
            logger = logger,
            coroutineScope = viewModelScope,
            dispatchers = dispatchers,
            onPhaseChanged = ::onAutomationPhaseChanged,
            onAutomationFailed = ::onAutomationFailed,
        ).also { manager ->
            manager.setup()
            if (!hasStartedAutomation) {
                hasStartedAutomation = true
                manager.start(route.merchantUrl)
            }
        }
    }

    private fun onAutomationPhaseChanged(phase: AutomationPhase) {
        _uiState.update { current ->
            current.copy(
                phase = phase,
                statusMessage = phase.toStatusMessage(),
                showContinuePurchase = if (phase == AutomationPhase.AutomationFailed) {
                    true
                } else {
                    current.showContinuePurchase
                },
            )
        }
    }

    private fun onAutomationFailed() {
        _uiState.update { current ->
            current.copy(
                phase = AutomationPhase.AutomationFailed,
                showContinuePurchase = true,
                statusMessage = context.getString(R.string.merchant_automation_failed),
            )
        }
    }

    private fun releaseAutomation() {
        automationManager?.release()
        automationManager = null
    }

    override fun onCleared() {
        releaseAutomation()
        super.onCleared()
    }

    private fun sendEvent(event: MerchantAutomationUiEvent) {
        _uiEvent.sendUiEvent(event)
    }

    private fun AutomationPhase.toStatusMessage(): String {
        return when (this) {
            AutomationPhase.Idle -> ""
            AutomationPhase.LoadingPage -> context.getString(R.string.merchant_automation_loading_page)
            AutomationPhase.PageLoaded -> context.getString(R.string.merchant_automation_page_loaded)
            AutomationPhase.AddingToCart -> context.getString(R.string.merchant_automation_adding_to_cart)
            AutomationPhase.AddToCartSuccess -> context.getString(R.string.merchant_automation_added_to_cart)
            AutomationPhase.AddToCartFailed -> context.getString(R.string.merchant_automation_add_to_cart_failed)
            AutomationPhase.WaitingForNavigation -> context.getString(R.string.merchant_automation_preparing_checkout)
            AutomationPhase.OpeningCart -> context.getString(R.string.merchant_automation_opening_cart)
            AutomationPhase.CartOpened -> context.getString(R.string.merchant_automation_cart_opened)
            AutomationPhase.OpeningCheckout -> context.getString(R.string.merchant_automation_opening_checkout)
            AutomationPhase.CheckoutOpened -> context.getString(R.string.merchant_automation_checkout_opened)
            AutomationPhase.AutomationFailed -> context.getString(R.string.merchant_automation_failed)
            AutomationPhase.Complete -> context.getString(R.string.merchant_automation_complete)
        }
    }
}
