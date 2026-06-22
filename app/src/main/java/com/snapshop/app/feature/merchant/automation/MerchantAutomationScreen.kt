package com.snapshop.app.feature.merchant.automation

import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.merchant.AutomationPhase
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.Brand600
import com.snapshop.app.core.ui.theme.SnapSpacing

@Composable
fun MerchantAutomationScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MerchantAutomationViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MerchantAutomationUiEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    MerchantAutomationContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MerchantAutomationContent(
    uiState: MerchantAutomationUiState,
    onAction: (MerchantAutomationUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.testTag("merchant_automation_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.merchantName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("merchant_automation_title"),
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { onAction(MerchantAutomationUiAction.BackClicked) },
                        modifier = Modifier.testTag("merchant_automation_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.merchant_automation_back),
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (uiState.showContinuePurchase) {
                ContinuePurchaseBar(
                    onContinuePurchase = {
                        onAction(MerchantAutomationUiAction.ContinuePurchaseClicked)
                    },
                    modifier = Modifier.testTag("merchant_automation_continue_bar"),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            MerchantWebView(
                onWebViewReady = { webView ->
                    onAction(MerchantAutomationUiAction.WebViewReady(webView))
                },
                isVisible = !uiState.showBlockingLoader,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("merchant_automation_webview"),
            )

            if (uiState.showBlockingLoader) {
                AutomationLoadingOverlay(
                    message = uiState.statusMessage,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("merchant_automation_loading"),
                )
            }
        }
    }
}

@Composable
private fun MerchantWebView(
    onWebViewReady: (WebView) -> Unit,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val webView = remember {
        WebView(context).apply {
            onWebViewReady(this)
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier.alpha(if (isVisible) 1f else 0f),
    )
}

@Composable
private fun AutomationLoadingOverlay(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = SnapSpacing.authHorizontalPadding)
                .fillMaxWidth(),
            shape = RoundedCornerShape(SnapSpacing.xxxl),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(SnapSpacing.xxxl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(color = Brand600)
                Text(
                    text = message.ifBlank {
                        stringResource(R.string.merchant_automation_loading_page)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = SnapSpacing.xxxl)
                        .testTag("merchant_automation_loading_message"),
                )
            }
        }
    }
}

@Composable
private fun ContinuePurchaseBar(
    onContinuePurchase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(SnapSpacing.lg),
    ) {
        Text(
            text = stringResource(R.string.merchant_automation_fallback_message),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .padding(bottom = SnapSpacing.padding12)
                .testTag("merchant_automation_fallback_message"),
        )
        Button(
            onClick = onContinuePurchase,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("merchant_automation_continue_button"),
        ) {
            Text(text = stringResource(R.string.merchant_automation_continue_purchase))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MerchantAutomationPreview() {
    AppTheme {
        MerchantAutomationContent(
            uiState = MerchantAutomationUiState(
                merchantUrl = "https://www.vijaysales.com",
                merchantName = "Vijay Sales",
                resultId = "preview",
                phase = AutomationPhase.AddingToCart,
                statusMessage = "Adding item to cart...",
            ),
            onAction = {},
        )
    }
}
