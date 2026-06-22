package com.snapshop.app.feature.search.result

import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.components.SnapAsyncImage
import com.snapshop.app.core.ui.components.SnapImageDisplaySize
import com.snapshop.app.core.model.ProductSearchResult
import com.snapshop.app.core.model.SearchScope
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.Brand600
import com.snapshop.app.core.ui.theme.Brand700
import com.snapshop.app.core.ui.theme.BrandSecondary400
import com.snapshop.app.core.ui.theme.GrayModern200
import com.snapshop.app.core.ui.theme.GrayModern500
import com.snapshop.app.core.ui.theme.GrayModern600
import com.snapshop.app.core.ui.theme.GrayModern700
import com.snapshop.app.core.ui.theme.Green500
import com.snapshop.app.core.ui.theme.SearchResultCloseBackground
import com.snapshop.app.core.ui.theme.SearchResultPriceCardBackground
import com.snapshop.app.core.ui.theme.SearchResultPriceCardBorder
import com.snapshop.app.core.ui.theme.SnapSearchResultDescriptionStyle
import com.snapshop.app.core.ui.theme.SnapSearchResultDisclaimerStyle
import com.snapshop.app.core.ui.theme.SnapSearchResultPriceLabelStyle
import com.snapshop.app.core.ui.theme.SnapSearchResultPriceStyle
import com.snapshop.app.core.ui.theme.SnapSearchResultReadMoreStyle
import com.snapshop.app.core.ui.theme.SnapSearchResultTitleStyle
import com.snapshop.app.core.ui.theme.SnapSearchResultVendorStyle
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapSplashGradientEnd
import com.snapshop.app.core.ui.theme.SnapSplashGradientStart
import com.snapshop.app.core.ui.theme.SnapTextPrimary

@Composable
fun SearchResultScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToCamera: () -> Unit,
    onNavigateToMerchantAutomation: (merchantUrl: String, merchantName: String, resultId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchResultViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val activity = context as? ComponentActivity
        activity?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )
        onDispose {
            val activityRef = activity
            Handler(Looper.getMainLooper()).post {
                activityRef?.enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    ),
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                SearchResultUiEvent.NavigateToHome -> onNavigateToHome()
                SearchResultUiEvent.NavigateToCamera -> onNavigateToCamera()
                is SearchResultUiEvent.OpenVendorUrl -> {
                    val intent = Intent(Intent.ACTION_VIEW, event.url.toUri())
                    runCatching {
                        context.startActivity(intent)
                    }.onFailure {
                        Toast.makeText(
                            context,
                            context.getString(R.string.search_result_vendor_unavailable),
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
                is SearchResultUiEvent.NavigateToMerchantAutomation -> {
                    onNavigateToMerchantAutomation(
                        event.merchantUrl,
                        event.merchantName,
                        event.resultId,
                    )
                }
                SearchResultUiEvent.ShowVendorUnavailable -> {
                    Toast.makeText(
                        context,
                        context.getString(R.string.search_result_vendor_unavailable),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }
    }

    SearchResultContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                SearchResultUiAction.CloseClicked -> onNavigateToHome()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun SearchResultContent(
    uiState: SearchResultUiState,
    onAction: (SearchResultUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SnapSplashGradientStart,
                        SnapSplashGradientEnd,
                    ),
                ),
            )
            .testTag("search_result_screen"),
    ) {
        SearchResultBackgroundGlow(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-171).dp),
        )

        when (uiState) {
            SearchResultUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("search_result_loading"),
                    color = Brand600,
                )
            }
            is SearchResultUiState.Error -> {
                SearchResultErrorContent(
                    message = uiState.message,
                    onRetry = { onAction(SearchResultUiAction.Retry) },
                    onClose = { onAction(SearchResultUiAction.CloseClicked) },
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            is SearchResultUiState.Success -> {
                SearchResultSuccessContent(
                    uiState = uiState,
                    onAction = onAction,
                )

                if (uiState.showOrderConfirmation) {
                    OrderConfirmationDialog(
                        onConfirm = { onAction(SearchResultUiAction.ConfirmOrderClicked) },
                        onDismiss = { onAction(SearchResultUiAction.DismissOrderConfirmation) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultSuccessContent(
    uiState: SearchResultUiState.Success,
    onAction: (SearchResultUiAction) -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SnapSpacing.searchResultImageHeight)
                    .testTag("search_result_image_header"),
            ) {
                SearchResultProductImage(
                    imageUrl = uiState.result.imageUrl,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(
                            RoundedCornerShape(
                                bottomStart = SnapSpacing.searchResultImageBottomRadius,
                                bottomEnd = SnapSpacing.searchResultImageBottomRadius,
                            ),
                        ),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SnapSpacing.searchResultHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(SnapSpacing.searchResultContentGap),
            ) {
                Spacer(modifier = Modifier.height(SnapSpacing.searchResultContentGap))

                SearchResultVendorRow(result = uiState.result)

                Text(
                    text = uiState.result.title,
                    style = SnapSearchResultTitleStyle,
                    color = SnapTextPrimary,
                    modifier = Modifier.testTag("search_result_title"),
                )

                HorizontalDivider(
                    color = GrayModern200,
                    modifier = Modifier.testTag("search_result_divider_top"),
                )

                ExpandableDescriptionSection(
                    description = uiState.result.description,
                    isExpanded = uiState.isDescriptionExpanded,
                    onToggle = { onAction(SearchResultUiAction.ToggleDescription) },
                )

                HorizontalDivider(
                    color = GrayModern200,
                    modifier = Modifier.testTag("search_result_divider_bottom"),
                )

                SearchResultPriceCard(
                    price = uiState.result.price,
                    modifier = Modifier.testTag("search_result_price_card"),
                )

                SearchResultActionsSection(
                    onOrderNow = { onAction(SearchResultUiAction.OrderNowClicked) },
                    onSearchAnother = { onAction(SearchResultUiAction.SearchAnotherItemClicked) },
                    modifier = Modifier.snapNavigationBarPadding(),
                )

                Spacer(modifier = Modifier.height(SnapSpacing.searchResultActionsBottomPadding))
            }
        }

        SearchResultCloseButton(
            onClick = { onAction(SearchResultUiAction.CloseClicked) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .snapStatusBarPadding()
                .padding(
                    top = SnapSpacing.searchResultCloseTopPadding,
                    end = SnapSpacing.searchResultCloseEndPadding,
                ),
        )
    }
}

@Composable
private fun SearchResultBackgroundGlow(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width = 477.dp, height = 478.dp)
            .rotate(5.1f)
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Brand700.copy(alpha = 0.2f),
                        BrandSecondary400.copy(alpha = 0.2f),
                    ),
                ),
            )
            .alpha(0.9f),
    )
}

@Composable
private fun SearchResultProductImage(
    imageUrl: String,
    modifier: Modifier = Modifier,
) {
    val drawableRes = resolveProductImageDrawable(imageUrl)
    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = stringResource(R.string.search_result_image_content_description),
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    } else if (imageUrl.isNotBlank()) {
        SnapAsyncImage(
            model = imageUrl,
            contentDescription = stringResource(R.string.search_result_image_content_description),
            displaySize = SnapImageDisplaySize.Hero,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.search_result_image_placeholder),
                style = SnapSearchResultDescriptionStyle,
                color = GrayModern500,
            )
        }
    }
}

@Composable
private fun SearchResultCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val closeDescription = stringResource(R.string.search_result_close_content_description)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(SearchResultCloseBackground)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(SnapSpacing.searchResultCloseButtonPadding)
            .semantics { contentDescription = closeDescription }
            .testTag("search_result_close_button"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(SnapSpacing.searchResultCloseButtonSize),
        )
    }
}

@Composable
private fun SearchResultVendorRow(
    result: ProductSearchResult,
    modifier: Modifier = Modifier,
) {
    val scopeLabel = when (result.scope) {
        SearchScope.WORLDWIDE -> stringResource(R.string.confirm_photo_scope_worldwide)
        SearchScope.LOCAL -> stringResource(R.string.confirm_photo_scope_local)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("search_result_vendor_row"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SnapSpacing.searchResultVendorRowGap),
    ) {
        Text(
            text = result.vendor,
            style = SnapSearchResultVendorStyle,
            color = GrayModern600,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.testTag("search_result_vendor_name"),
        )

        Box(
            modifier = Modifier
                .size(SnapSpacing.searchResultVendorDotSize)
                .clip(CircleShape)
                .background(GrayModern600),
        )

        Text(
            text = scopeLabel,
            style = SnapSearchResultVendorStyle,
            color = GrayModern600,
            modifier = Modifier.testTag("search_result_scope_badge"),
        )
    }
}

@Composable
private fun ExpandableDescriptionSection(
    description: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "description_chevron_rotation",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            )
            .testTag("search_result_description_section"),
        verticalArrangement = Arrangement.spacedBy(SnapSpacing.searchResultDescriptionSectionGap),
    ) {
        Text(
            text = description,
            style = SnapSearchResultDescriptionStyle,
            color = GrayModern600,
            maxLines = if (isExpanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("search_result_description"),
        )

        Row(
            modifier = Modifier
                .clickable(onClick = onToggle)
                .testTag("search_result_read_more_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SnapSpacing.searchResultReadMoreGap),
        ) {
            Text(
                text = stringResource(
                    if (isExpanded) {
                        R.string.search_result_read_less
                    } else {
                        R.string.search_result_read_more
                    },
                ),
                style = SnapSearchResultReadMoreStyle,
                color = Brand600,
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Brand600,
                modifier = Modifier
                    .size(SnapSpacing.searchResultReadMoreIconSize)
                    .rotate(chevronRotation),
            )
        }
    }
}

@Composable
private fun SearchResultPriceCard(
    price: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = SearchResultPriceCardBorder,
                shape = RoundedCornerShape(SnapSpacing.searchResultPriceCardRadius),
            )
            .clip(RoundedCornerShape(SnapSpacing.searchResultPriceCardRadius))
            .background(SearchResultPriceCardBackground)
            .padding(SnapSpacing.searchResultPriceCardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = price,
            style = SnapSearchResultPriceStyle,
            color = SnapTextPrimary,
            modifier = Modifier.testTag("search_result_price"),
        )

        Text(
            text = stringResource(R.string.search_result_lowest_price),
            style = SnapSearchResultPriceLabelStyle,
            color = GrayModern700,
            modifier = Modifier.testTag("search_result_price_label"),
        )
    }
}

@Composable
private fun SearchResultActionsSection(
    onOrderNow: () -> Unit,
    onSearchAnother: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SnapSpacing.searchResultActionsGap),
    ) {
        Button(
            onClick = onOrderNow,
            modifier = Modifier
                .fillMaxWidth()
                .height(SnapSpacing.buttonHeight)
                .testTag("search_result_order_now_button"),
            shape = RoundedCornerShape(SnapSpacing.searchResultOrderButtonRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green500,
                contentColor = Color.White,
            ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = SnapSpacing.searchResultOrderButtonHorizontalPadding,
                vertical = SnapSpacing.searchResultOrderButtonVerticalPadding,
            ),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SnapSpacing.searchResultOrderButtonIconGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.search_result_order_now),
                    style = MaterialTheme.typography.labelLarge,
                )
                Icon(
                    imageVector = Icons.Default.ArrowOutward,
                    contentDescription = null,
                    modifier = Modifier.size(SnapSpacing.searchResultOrderButtonIconSize),
                )
            }
        }

        Text(
            text = stringResource(R.string.search_result_redirect_disclaimer),
            style = SnapSearchResultDisclaimerStyle,
            color = GrayModern500,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_result_disclaimer"),
        )

        TextButton(
            onClick = onSearchAnother,
            modifier = Modifier
                .fillMaxWidth()
                .height(SnapSpacing.searchResultSecondaryButtonHeight)
                .testTag("search_result_search_another_button"),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SnapSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    tint = Brand600,
                    modifier = Modifier.size(SnapSpacing.searchResultOrderButtonIconSize),
                )
                Text(
                    text = stringResource(R.string.search_result_search_another),
                    style = MaterialTheme.typography.labelLarge,
                    color = Brand600,
                )
            }
        }
    }
}

@Composable
private fun OrderConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.search_result_order_dialog_title))
        },
        text = {
            Text(text = stringResource(R.string.search_result_order_dialog_message))
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag("search_result_order_confirm_button"),
            ) {
                Text(text = stringResource(R.string.search_result_order_dialog_continue))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("search_result_order_cancel_button"),
            ) {
                Text(text = stringResource(R.string.search_result_order_dialog_cancel))
            }
        },
        modifier = Modifier.testTag("search_result_order_dialog"),
    )
}

@Composable
private fun SearchResultErrorContent(
    message: String,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(SnapSpacing.xxxl)
            .testTag("search_result_error_content"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SnapSpacing.xxxl),
    ) {
        Text(
            text = message,
            style = SnapSearchResultTitleStyle,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("search_result_error_message"),
        )

        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.search_result_retry))
        }

        TextButton(onClick = onClose) {
            Text(text = stringResource(R.string.search_result_close_content_description))
        }
    }
}

private fun resolveProductImageDrawable(imageUrl: String): Int? {
    return when (imageUrl) {
        "search_result_product_sample" -> R.drawable.search_result_product_sample
        else -> null
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SearchResultWorldwidePreview() {
    AppTheme {
        SearchResultContent(
            uiState = SearchResultUiState.Success(
                result = previewSearchResult(SearchScope.WORLDWIDE),
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SearchResultLocalPreview() {
    AppTheme(darkTheme = true) {
        SearchResultContent(
            uiState = SearchResultUiState.Success(
                result = previewSearchResult(SearchScope.LOCAL),
                isDescriptionExpanded = true,
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchResultLoadingPreview() {
    AppTheme {
        SearchResultContent(
            uiState = SearchResultUiState.Loading,
            onAction = {},
        )
    }
}

private fun previewSearchResult(scope: SearchScope): ProductSearchResult {
    return ProductSearchResult(
        resultId = "preview",
        vendor = if (scope == SearchScope.WORLDWIDE) "Amazon.in" else "Vijay Sales",
        scope = scope,
        title = "Apple 35W Dual USB-C Power Adapter",
        description = "Apple USB-C Power Adapter. Brand: Apple. Category: Power Adapters. Color: White",
        imageUrl = "search_result_product_sample",
        price = if (scope == SearchScope.WORLDWIDE) "₹4,899" else "₹4,900",
        vendorUrl = if (scope == SearchScope.WORLDWIDE) {
            "https://www.amazon.in"
        } else {
            "https://www.vijaysales.com"
        },
        brand = "Apple",
        category = "Power Adapters",
        rating = 4.7,
        reviews = 1807,
        priceRange = "₹4,899-₹5,800",
        location = "New Delhi, India",
    )
}
