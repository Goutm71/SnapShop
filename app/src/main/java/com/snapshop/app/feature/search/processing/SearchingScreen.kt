package com.snapshop.app.feature.search.processing

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.navigation.navFirstFrame
import com.snapshop.app.core.util.decodeUriToImageBitmap
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary
import com.snapshop.app.core.ui.theme.Brand700
import com.snapshop.app.core.ui.theme.BrandSecondary400
import com.snapshop.app.core.ui.theme.GrayModern400
import com.snapshop.app.core.ui.theme.GrayModern700
import com.snapshop.app.core.ui.theme.GrayModern950
import com.snapshop.app.core.ui.theme.Green500
import com.snapshop.app.core.ui.theme.PrimaryColor
import com.snapshop.app.core.ui.theme.SearchingLogoBorder
import com.snapshop.app.core.ui.theme.SearchingProgressCardBackground
import com.snapshop.app.core.ui.theme.SearchingScanOverlay
import com.snapshop.app.core.ui.theme.SnapSearchingCounterStyle
import com.snapshop.app.core.ui.theme.SnapSearchingProgressTextStyle
import com.snapshop.app.core.ui.theme.SnapSearchingStatusStyle
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapSplashGradientEnd
import com.snapshop.app.core.ui.theme.SnapSplashGradientStart

@Composable
fun SearchingScreen(
    onNavigateToSearchResult: (String) -> Unit,
    onNavigateToMerchantAutomation: (merchantUrl: String, merchantName: String, resultId: String) -> Unit,
    onNavigateToNoMatch: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchStarted by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        if (!searchStarted) {
            searchStarted = true
            viewModel.onAction(SearchingUiAction.Start)
        }
    }

    LaunchedEffect(Unit) {
        if (searchStarted) return@LaunchedEffect
        if (viewModel.hasLocationPermission()) {
            searchStarted = true
            viewModel.onAction(SearchingUiAction.Start)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is SearchingUiEvent.NavigateToSearchResult ->
                    onNavigateToSearchResult(event.resultId)
                is SearchingUiEvent.NavigateToMerchantAutomation ->
                    onNavigateToMerchantAutomation(
                        event.merchantUrl,
                        event.merchantName,
                        event.resultId,
                    )
                SearchingUiEvent.NavigateToNoMatch -> onNavigateToNoMatch()
                SearchingUiEvent.NavigateToHome -> onNavigateBack()
            }
        }
    }

    SearchingContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                SearchingUiAction.CloseClicked -> {
                    onNavigateBack()
                    viewModel.cancelSearch()
                }
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun SearchingContent(
    uiState: SearchingUiState,
    onAction: (SearchingUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .snapStatusBarPadding()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SnapSplashGradientStart,
                        SnapSplashGradientEnd,
                    ),
                ),
            )
            .navFirstFrame("Searching")
            .testTag("searching_screen"),
    ) {
 /*       SearchingBackgroundGlow(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-171).dp),
        )*/

        when (uiState) {
            is SearchingUiState.Error -> {
                SearchingErrorContent(
                    uiState = uiState,
                    onRetry = { onAction(SearchingUiAction.Retry) },
                    onClose = { onAction(SearchingUiAction.CloseClicked) },
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            else -> {
                val processingState = uiState as? SearchingUiState.Processing

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = SnapSpacing.searchingContentHorizontalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(SnapSpacing.searchingLogoTopPadding))

                    SearchingLogo(
                        modifier = Modifier.testTag("searching_logo"),
                    )

                    Spacer(modifier = Modifier.height(SnapSpacing.lg))

                    Text(
                        text = stringResource(R.string.searching_status_message),
                        style = SnapSearchingStatusStyle,
                        color = GrayModern950,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("searching_status_text"),
                    )

                    Spacer(modifier = Modifier.weight(0.5f))

                    ScanningImagePreview(
                        imageUri = processingState?.imageUri,
                        modifier = Modifier.testTag("searching_image_preview"),
                    )

                    Spacer(modifier = Modifier.weight(1f))
                }

                if (processingState != null) {
                    SearchingProgressCard(
                        progress = processingState.progress,
                        totalSteps = processingState.totalSteps,
                        currentStep = processingState.currentStep,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .snapNavigationBarPadding()
                            .padding(bottom = SnapSpacing.searchingProgressCardBottomPadding)
                            .testTag("searching_progress_card"),
                    )
                }
            }
        }

        SearchingCloseButton(
            onClick = { onAction(SearchingUiAction.CloseClicked) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(
                    top = SnapSpacing.searchingCloseTopPadding,
                    end = SnapSpacing.searchingCloseEndPadding,
                ),
        )
    }
}

@Composable
private fun SearchingBackgroundGlow(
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
private fun SearchingCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val closeDescription = stringResource(R.string.searching_close_content_description)
    Image(
        painter = painterResource(id = R.drawable.ic_searching_close),
        contentDescription = closeDescription,
        modifier = modifier
            .size(SnapSpacing.searchingCloseIconSize)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .semantics { contentDescription = closeDescription }
            .testTag("searching_close_button"),
    )
}

@Composable
private fun SearchingLogo(
    modifier: Modifier = Modifier,
) {

        Image(
            painter = painterResource(id = R.drawable.logo_border),
            contentDescription = stringResource(R.string.searching_logo_content_description),
            modifier = Modifier.size(80.dp),
            contentScale = ContentScale.Fit,
        )

}

@Composable
private fun ScanningImagePreview(
    imageUri: Uri?,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_transition")
    val scanOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scan_offset",
    )

    Box(
        modifier = modifier.size(SnapSpacing.searchingImageSize),
        contentAlignment = Alignment.Center,
    ) {
        CircularCapturedImage(
            imageUri = imageUri,
            modifier = Modifier.size(SnapSpacing.searchingScanFrameSize),
        )

        Box(
            modifier = Modifier
                .size(SnapSpacing.searchingScanFrameSize)
                .clip(CircleShape),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SnapSpacing.searchingScanBarHeight)
                    .align(Alignment.Center)
                    .offset(y = (scanOffset * 112).dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                SearchingScanOverlay,
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }

        ScanningFrameOverlay(
            modifier = Modifier.size(SnapSpacing.searchingScanFrameSize),
        )
    }
}

@Composable
private fun CircularCapturedImage(
    imageUri: Uri?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var bitmap by remember(imageUri) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }

    LaunchedEffect(imageUri) {
        bitmap = imageUri?.let { decodeUriToImageBitmap(context, it) }
    }

    Box(
        modifier = modifier.clip(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = stringResource(R.string.searching_image_content_description),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.08f)),
            )
        }
    }
}

@Composable
private fun ScanningFrameOverlay(
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        ScanCorner(
            modifier = Modifier.align(Alignment.TopStart)
                .rotate(-90f),
        )
        ScanCorner(
            modifier = Modifier
                .align(Alignment.TopEnd)
              ,
        )
        ScanCorner(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .rotate(180f),
        )
        ScanCorner(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .rotate(90f),
        )
    }
}

@Composable
private fun ScanCorner(
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = R.drawable.ic_scan_corner),
        contentDescription = null,
        modifier = modifier.size(
            width = SnapSpacing.searchingScanCornerWidth,
            height = SnapSpacing.searchingScanCornerHeight,
        ),
    )
}

@Composable
private fun SearchingProgressCard(
    progress: Int,
    totalSteps: Int,
    currentStep: String,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.toFloat() / totalSteps.coerceAtLeast(1).toFloat(),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "progress_animation",
    )

    Box(
        modifier = modifier
            .width(SnapSpacing.searchingProgressCardWidth)
            .height(SnapSpacing.searchingProgressCardHeight)
            .shadow(
                elevation = SnapSpacing.searchingProgressCardShadowElevation,
                shape = CircleShape,
                spotColor = Color.Black.copy(alpha = 0.12f),
                ambientColor = Color.Black.copy(alpha = 0.12f),
            )
            .clip(CircleShape)
            .background(BaseWhite),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .width(SnapSpacing.searchingProgressContentWidth)
                .padding(
                    horizontal = SnapSpacing.searchingProgressCardHorizontalPadding,
                    vertical = SnapSpacing.searchingProgressCardVerticalPadding,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SnapSpacing.searchingProgressTextGap),
                modifier = Modifier.weight(1f),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_searching_check),
                    contentDescription = null,
                    modifier = Modifier.size(SnapSpacing.searchingProgressIconSize),
                )

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        fadeIn(tween(300)) togetherWith fadeOut(tween(200))
                    },
                    label = "searching_step_text_animation",
                    modifier = Modifier.weight(1f),
                ) { stepText ->
                    Text(
                        text = stepText,
                        style = SnapSearchingProgressTextStyle,
                        color = SnapTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("searching_progress_step_text"),
                    )
                }
            }

            SearchingProgressRing(
                progress = animatedProgress,
                counterText = stringResource(
                    R.string.searching_progress_counter_format,
                    progress.coerceAtMost(totalSteps),
                    totalSteps,
                ),
                modifier = Modifier.testTag("searching_progress_ring"),
            )
        }
    }
}

@Composable
private fun SearchingProgressRing(
    progress: Float,
    counterText: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.width(SnapSpacing.searchingProgressRingWidth).height(SnapSpacing.searchingProgressRingHeight),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 2.5.dp.toPx()
            drawArc(
                color = GrayModern400.copy(alpha = 0.35f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = Green500,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }

        AnimatedContent(
            targetState = counterText,
            transitionSpec = {
                fadeIn(tween(250)) togetherWith fadeOut(tween(250))
            },
            label = "counter_animation",
        ) { text ->
            Text(
                text = text,
                style = SnapSearchingCounterStyle,
                color = SnapTextSecondary,
                modifier = Modifier.testTag("searching_progress_counter"),
            )
        }
    }
}

@Composable
private fun SearchingErrorContent(
    uiState: SearchingUiState.Error,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(SnapSpacing.xxxl)
            .testTag("searching_error_content"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SnapSpacing.xxxl),
    ) {
        Text(
            text = uiState.message,
            style = SnapSearchingStatusStyle,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("searching_error_message"),
        )

        Button(
            onClick = onRetry,
            modifier = Modifier.testTag("searching_retry_button"),
        ) {
            Text(text = stringResource(R.string.searching_retry))
        }

        Text(
            text = stringResource(R.string.searching_close_content_description),
            style = SnapSearchingProgressTextStyle,
            color = GrayModern700,
            modifier = Modifier
                .clickable(onClick = onClose)
                .testTag("searching_error_close"),
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SearchingProcessingPreview() {
    AppTheme {
        SearchingContent(
            uiState = SearchingUiState.Processing(
                imageUri = null,
                progress = 1,
                totalSteps = SearchingUiState.TOTAL_STEPS,
                currentStep = "Uploading Image",
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SearchingProcessingStepFourPreview() {
    AppTheme(darkTheme = true) {
        SearchingContent(
            uiState = SearchingUiState.Processing(
                imageUri = null,
                progress = 4,
                totalSteps = SearchingUiState.TOTAL_STEPS,
                currentStep = "Finding Matches",
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchingErrorPreview() {
    AppTheme {
        SearchingContent(
            uiState = SearchingUiState.Error(
                message = "Network error. Please try again.",
                type = SearchingErrorType.NetworkError,
            ),
            onAction = {},
        )
    }
}
