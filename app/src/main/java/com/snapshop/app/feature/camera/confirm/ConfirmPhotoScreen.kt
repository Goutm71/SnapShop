package com.snapshop.app.feature.camera.confirm

import android.net.Uri
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.util.decodeUriToImageBitmap
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.model.SearchScope
import com.snapshop.app.core.ui.components.AppButton
import com.snapshop.app.core.ui.components.AppSegmentedControl
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.Brand700
import com.snapshop.app.core.ui.theme.BrandSecondary400
import com.snapshop.app.core.ui.theme.ConfirmBackButtonBackground
import com.snapshop.app.core.ui.theme.ConfirmQuotaBackground
import com.snapshop.app.core.ui.theme.ConfirmQuotaBorder
import com.snapshop.app.core.ui.theme.ConfirmQuotaText
import com.snapshop.app.core.ui.theme.GrayModern600
import com.snapshop.app.core.ui.theme.GrayModern950
import com.snapshop.app.core.ui.theme.GrayNeutral900
import com.snapshop.app.core.ui.theme.SnapConfirmScopeLabelStyle
import com.snapshop.app.core.ui.theme.SnapConfirmTitleStyle
import com.snapshop.app.core.ui.theme.SnapQuotaBadgeStyle
import com.snapshop.app.core.ui.theme.SnapSpacing
import androidx.hilt.navigation.compose.hiltViewModel
import com.snapshop.app.core.ui.theme.SnapSplashGradientEnd
import com.snapshop.app.core.ui.theme.SnapSplashGradientStart

@Composable
fun ConfirmPhotoScreen(
    onNavigateBackToCamera: () -> Unit,
    onNavigateRetakeToCamera: () -> Unit,
    onNavigateToSearching: (String, SearchScope) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ConfirmPhotoViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ConfirmPhotoUiEvent.NavigateBackToCamera -> onNavigateBackToCamera()
                ConfirmPhotoUiEvent.NavigateRetakeToCamera -> onNavigateRetakeToCamera()
                is ConfirmPhotoUiEvent.NavigateToSearching ->
                    onNavigateToSearching(event.imageUri, event.searchScope)
            }
        }
    }

    ConfirmPhotoContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                ConfirmPhotoUiAction.BackClicked -> onNavigateBackToCamera()
                ConfirmPhotoUiAction.RetakePhotoClicked -> onNavigateRetakeToCamera()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun ConfirmPhotoContent(
    uiState: ConfirmPhotoUiState,
    onAction: (ConfirmPhotoUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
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
            .testTag("confirm_photo_screen"),
    ) {
     /*   ConfirmPhotoBackgroundGlow(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-171).dp),
        )*/

        ConfirmPhotoHeader(
            quotaUsed = uiState.quotaUsed,
            quotaTotal = uiState.quotaTotal,
            onBackClick = { onAction(ConfirmPhotoUiAction.BackClicked) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SnapSpacing.confirmHorizontalPadding)
                .padding(top = SnapSpacing.confirmHeaderTopPadding),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SnapSpacing.confirmHorizontalPadding)
                .padding(top = SnapSpacing.confirmContentGap)
                .snapNavigationBarPadding(),
            verticalArrangement = Arrangement.spacedBy(SnapSpacing.confirmContentGap),
        ) {
            CapturedImagePreview(
                imageUri = uiState.imageUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SnapSpacing.confirmImageHeight)
                    .testTag("confirm_photo_image_preview"),
            )

            SearchScopeSection(
                selectedScope = uiState.selectedScope,
                onScopeSelected = { onAction(ConfirmPhotoUiAction.ScopeSelected(it)) },
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(SnapSpacing.confirmActionsGap),
            ) {
                AppButton(
                    text = stringResource(R.string.confirm_photo_find_my_item),
                    onClick = { onAction(ConfirmPhotoUiAction.FindMyItemClicked) },
                    testTag = "confirm_photo_find_my_item_button",
                )

                TextButton(
                    onClick = { onAction(ConfirmPhotoUiAction.RetakePhotoClicked) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(SnapSpacing.confirmSecondaryButtonHeight)
                        .testTag("confirm_photo_retake_button"),
                ) {
                    Text(
                        text = stringResource(R.string.confirm_photo_retake),
                        style = com.snapshop.app.core.ui.theme.SnapButtonTextStyle,
                        color = GrayNeutral900,
                    )
                }
            }

            Spacer(modifier = Modifier.height(SnapSpacing.xxxl))
        }
    }
}

@Composable
private fun ConfirmPhotoBackgroundGlow(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width = 477.dp, height = 478.dp)
            .rotate(5.1f)
            .clip(RoundedCornerShape(270.dp))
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
private fun ConfirmPhotoHeader(
    quotaUsed: Int,
    quotaTotal: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.testTag("confirm_photo_header"),
    ) {
        val backContentDescription = stringResource(R.string.confirm_photo_back_content_description)

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(SnapSpacing.confirmBackButtonSize)
                .clip(CircleShape)
                .background(ConfirmBackButtonBackground)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBackClick,
                )
                .semantics { contentDescription = backContentDescription }
                .testTag("confirm_photo_back_button"),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_confirm_back),
                contentDescription = null,
                modifier = Modifier.size(SnapSpacing.confirmBackIconSize),
            )
        }

        Text(
            text = stringResource(R.string.confirm_photo_title),
            style = SnapConfirmTitleStyle,
            color = GrayModern950,
            modifier = Modifier
                .align(Alignment.Center)
                .testTag("confirm_photo_title"),
        )

        ConfirmQuotaBadge(
            used = quotaUsed,
            total = quotaTotal,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .testTag("confirm_photo_quota_badge"),
        )
    }
}

@Composable
private fun ConfirmQuotaBadge(
    used: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val quotaLabel = stringResource(R.string.confirm_photo_quota_format, used, total)
    Box(
        modifier = modifier
            .height(SnapSpacing.confirmQuotaBadgeHeight)
            .clip(RoundedCornerShape(percent = 50))
            .background(ConfirmQuotaBackground)
            .border(
                width = SnapSpacing.borderWidth,
                color = ConfirmQuotaBorder,
                shape = RoundedCornerShape(percent = 50),
            )
            .padding(
                horizontal = SnapSpacing.confirmQuotaBadgeHorizontalPadding,
                vertical = SnapSpacing.confirmQuotaBadgeVerticalPadding,
            )
            .semantics { contentDescription = quotaLabel },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.confirm_photo_quota_short_format, used, total),
            style = SnapQuotaBadgeStyle,
            color = ConfirmQuotaText,
        )
    }
}

@Composable
private fun CapturedImagePreview(
    imageUri: Uri?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var bitmap by remember(imageUri) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }

    LaunchedEffect(imageUri) {
        bitmap = imageUri?.let { decodeUriToImageBitmap(context, it) }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(SnapSpacing.confirmImageRadius))
            .background(Color.Black.copy(alpha = 0.05f)),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = stringResource(R.string.confirm_photo_image_content_description),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun SearchScopeSection(
    selectedScope: SearchScope,
    onScopeSelected: (SearchScope) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = SnapSpacing.confirmScopeSectionHorizontalPadding,
                vertical = SnapSpacing.confirmScopeSectionVerticalPadding,
            )
            .testTag("confirm_photo_search_scope_section"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SnapSpacing.confirmScopeSectionGap),
    ) {
        Text(
            text = stringResource(R.string.confirm_photo_where_to_search),
            style = SnapConfirmScopeLabelStyle,
            color = GrayModern600,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("confirm_photo_scope_label"),
        )

        val scopeLabels = mapOf(
            SearchScope.LOCAL to stringResource(R.string.confirm_photo_scope_local),
            SearchScope.WORLDWIDE to stringResource(R.string.confirm_photo_scope_worldwide),
        )

        AppSegmentedControl(
            options = SearchScope.entries,
            selectedOption = selectedScope,
            onOptionSelected = onScopeSelected,
            optionLabel = { scope -> scopeLabels[scope] ?: scope.name },
            modifier = Modifier.testTag("confirm_photo_scope_selector"),
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ConfirmPhotoPreview() {
    AppTheme {
        ConfirmPhotoContent(
            uiState = ConfirmPhotoUiState(
                imageUri = null,
                selectedScope = SearchScope.WORLDWIDE,
                quotaUsed = 6,
                quotaTotal = 10,
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ConfirmPhotoLocalScopePreview() {
    AppTheme(darkTheme = true) {
        ConfirmPhotoContent(
            uiState = ConfirmPhotoUiState(
                imageUri = null,
                selectedScope = SearchScope.LOCAL,
                quotaUsed = 6,
                quotaTotal = 10,
            ),
            onAction = {},
        )
    }
}
