package com.snapshop.app.feature.home

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.gallery.rememberGalleryPickerManager
import com.snapshop.app.core.model.User
import com.snapshop.app.core.model.UserQuota
import com.snapshop.app.core.navigation.LocalMainTabVisible
import com.snapshop.app.core.navigation.navFirstFrame
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.theme.snapAppBackground
import com.snapshop.app.core.ui.components.ErrorMessage
import com.snapshop.app.core.ui.components.LoadingIndicator
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.Brand700
import com.snapshop.app.core.ui.theme.BrandSecondary400
import com.snapshop.app.core.ui.theme.GrayModern200
import com.snapshop.app.core.ui.theme.GrayModern700
import com.snapshop.app.core.ui.theme.GrayModern900
import com.snapshop.app.core.ui.theme.GrayModern950
import com.snapshop.app.core.ui.theme.PrimaryColor
import com.snapshop.app.core.ui.theme.SnapButtonTextStyle
import com.snapshop.app.core.ui.theme.SnapHomeLabelStyle
import com.snapshop.app.core.ui.theme.SnapHomeSubtitleStyle
import com.snapshop.app.core.ui.theme.SnapHomeTitleStyle
import com.snapshop.app.core.ui.theme.SnapMembershipOrange
import com.snapshop.app.core.ui.theme.SnapOnPrimaryButton
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapQuotaTextStyle
import com.snapshop.app.core.ui.theme.SnapShapeButton
import com.snapshop.app.core.ui.layout.SnapContentContainer
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapSplashGradientEnd
import com.snapshop.app.core.ui.theme.SnapSplashGradientStart
import com.snapshop.app.core.ui.theme.SnapSurface

@Composable
fun HomeScreen(
    onNavigateToCamera: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToConfirmPhoto: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val onAction = remember(viewModel) { viewModel::onAction }
    val tabVisible = LocalMainTabVisible.current
    val galleryPicker = rememberGalleryPickerManager { uri ->
        viewModel.onAction(HomeUiAction.GalleryImageSelected(uri))
    }

    LaunchedEffect(tabVisible) {
        if (tabVisible) {
            viewModel.refreshOnTabVisible()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                HomeUiEvent.NavigateToCamera -> onNavigateToCamera()
                HomeUiEvent.NavigateToSubscription -> onNavigateToSubscription()
                HomeUiEvent.LaunchGalleryPicker -> galleryPicker.launchGalleryPicker()
                is HomeUiEvent.NavigateToConfirmPhoto -> onNavigateToConfirmPhoto(event.imageUri)
                is HomeUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    HomeContent(
        uiState = uiState,
        onAction = onAction,
        modifier = modifier,
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onAction: (HomeUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .snapAppBackground()
            .navFirstFrame("Home")
            .testTag("home_screen"),
    ) {
   /*     HomeBackgroundGlow(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-171).dp),
        )*/

        when (uiState) {
            HomeUiState.Loading -> LoadingIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .snapStatusBarPadding(),
            )
            is HomeUiState.Error -> ErrorMessage(
                message = uiState.message,
                modifier = Modifier
                    .fillMaxSize()
                    .snapStatusBarPadding()
                    .testTag("home_error_message"),
            )
            is HomeUiState.Success -> {
                val scrollState = rememberScrollState()
                SnapContentContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .snapStatusBarPadding()
                            .verticalScroll(scrollState),
                    ) {
                    HomeHeader(
                        user = uiState.user,
                        onMembershipClick = { onAction(HomeUiAction.MembershipClicked) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = SnapSpacing.homeHeaderTopPadding),
                    )

                    HomeHeroSection(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = SnapSpacing.lg),
                    )

                    HomeMarketingSection(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SnapSpacing.homeHorizontalPadding)
                            .padding(top = SnapSpacing.homeMarketingTopSpacing),
                    )

                    HomeTakePhotoButton(
                        onClick = { onAction(HomeUiAction.TakePhotoClicked) },
                        enabled = !uiState.isProcessingGalleryImage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SnapSpacing.homeHorizontalPadding)
                            .padding(top = SnapSpacing.homeCtaTopPadding),
                    )

                    HomeUploadFromGalleryButton(
                        onClick = { onAction(HomeUiAction.UploadFromGalleryClicked) },
                        enabled = !uiState.isProcessingGalleryImage,
                        isLoading = uiState.isProcessingGalleryImage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SnapSpacing.homeHorizontalPadding)
                            .padding(top = SnapSpacing.lg),
                    )

                    Spacer(modifier = Modifier.height(SnapSpacing.xxxl))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeBackgroundGlow(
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
private fun HomeHeader(
    user: User,
    onMembershipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showMembership = !user.isSubscribed && !user.quota.hasQuotaRemaining

    Box(
        modifier = modifier
            .padding(horizontal = SnapSpacing.homeHeaderStartPadding)
            .testTag("home_header"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("home_logo_row"),
            ) {

                    Image(
                        painter = painterResource(id = R.drawable.logo_border),
                        contentDescription = stringResource(R.string.home_logo_content_description),
                        modifier = Modifier
                            .width(SnapSpacing.homeLogoIconInnerWidth)
                            .height(SnapSpacing.homeLogoIconInnerHeight)
                            .testTag("home_logo_icon"),
                        contentScale = ContentScale.Fit,
                    )

            }

            if (showMembership) {
                HomeMembershipButton(
                    onClick = onMembershipClick,
                    modifier = Modifier.testTag("home_membership_button"),
                )
            } else {
                HomeQuotaCard(
                    quota = user.quota,
                    modifier = Modifier.testTag("home_quota_card"),
                )
            }
        }
    }
}

@Composable
private fun HomeQuotaCard(
    quota: UserQuota,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .border(
                width = SnapSpacing.borderWidth,
                color = GrayModern200,
                shape = RoundedCornerShape(SnapSpacing.lg),
            )
            .background(
                color = SnapSurface,
                shape = RoundedCornerShape(SnapSpacing.lg),
            )
            .padding(
                horizontal = SnapSpacing.homeQuotaCardHorizontalPadding,
                vertical = SnapSpacing.homeQuotaCardVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SnapSpacing.homeQuotaCardGap),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_home_quota),
            contentDescription = null,
            modifier = Modifier.size(SnapSpacing.homeQuotaIconSize),
        )
        Text(
            text = stringResource(
                R.string.home_quota_format,
                quota.used,
                quota.total,
            ),
            style = SnapQuotaTextStyle,
            color = GrayModern900,
        )
    }
}

@Composable
private fun HomeMembershipButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .border(
                width = SnapSpacing.borderWidth,
                color = GrayModern200,
                shape = RoundedCornerShape(SnapSpacing.homeMembershipButtonRadius),
            )
            .padding(SnapSpacing.borderWidth),
    ) {
        Row(
            modifier = Modifier
                .background(
                    color = SnapMembershipOrange,
                    shape = RoundedCornerShape(SnapSpacing.homeMembershipButtonRadius),
                )
                .border(
                    width = SnapSpacing.borderWidth,
                    color = BaseWhite,
                    shape = RoundedCornerShape(SnapSpacing.homeMembershipButtonRadius),
                )
                .clickable(onClick = onClick)
                .padding(
                    horizontal = SnapSpacing.homeMembershipButtonHorizontalPadding,
                    vertical = SnapSpacing.homeMembershipButtonVerticalPadding,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SnapSpacing.homeQuotaCardGap),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_membership_diamond),
                contentDescription = null,
                modifier = Modifier.size(SnapSpacing.homeMembershipIconSize),
            )
            Text(
                text = stringResource(R.string.home_membership),
                style = SnapQuotaTextStyle,
                color = BaseWhite,
            )
        }
    }
}

@Composable
private fun HomeHeroSection(
    modifier: Modifier = Modifier,
) {
    val floatingTransition = rememberInfiniteTransition(label = "homeFloating")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SnapSpacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        HomeHeroCollage(
            floatingTransition = floatingTransition,
            modifier = Modifier.testTag("home_hero_section"),
        )
    }
}

@Composable
private fun HomeHeroCollage(
    floatingTransition: InfiniteTransition,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(SnapSpacing.homeHeroCollageWidth)
            .height(SnapSpacing.homeHeroCollageHeight)
            .testTag("home_hero_collage"),
    ) {
        HomeBackgroundDecorations(
            floatingTransition = floatingTransition,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(0f),
        )

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(SnapSpacing.homeHeroClusterWidth)
                .height(230.dp)
                .zIndex(1f)
                .testTag("home_hero_cluster"),
        ) {
            HomeHeroCard(
                imageRes = R.drawable.home_hero_armchair,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 4.dp, y = (-4).dp)
                    .rotate(-7.33f)
                    .size(width = 137.dp, height = 207.dp),
                testTag = "home_hero_armchair",
            )

            HomeHeroCard(
                imageRes = R.drawable.home_hero_sneaker,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(x = (-16).dp, y = -7.dp)
                    .rotate(15.91f)
                    .size(width = 96.dp, height = 131.dp),
                testTag = "home_hero_sneaker",
            )

            HomeHeroCard(
                imageRes = R.drawable.home_hero_necklace,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = -24.dp, y = 28.dp)
                    .rotate(11.95f)
                    .size(width = 119.dp, height = 180.dp),
                testTag = "home_hero_necklace",
            )

            HomeFloatingLabel(
                iconRes = R.drawable.ic_home_shop,
                label = stringResource(R.string.home_label_shop),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(x = 54.dp, y = 2.dp)
                    .testTag("home_label_shop"),
            )

            HomeFloatingLabel(
                iconRes = R.drawable.ic_home_save_money,
                label = stringResource(R.string.home_label_save_money),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-2).dp, y = (-8).dp)
                    .testTag("home_label_save_money"),
            )
        }
    }
}

@Composable
private fun HomeBackgroundDecorations(
    floatingTransition: InfiniteTransition,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.home_bg_decor_1),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 2.dp, y = 6.dp)
                .size(72.dp)
                .rotate(4.83f)
                .alpha(0.70f)
                .sharedFloatingAnimation(
                    floatingTransition,
                    targetTranslationY = -6f,
                    durationMillis = 2200,
                    delayMillis = 200,
                    label = "decor_top_start",
                ),
            contentScale = ContentScale.Crop,
        )
        Image(
            painter = painterResource(id = R.drawable.home_bg_decor_3),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-4).dp, y = 10.dp)
                .size(64.dp)
                .rotate(-15.69f)
                .alpha(0.60f)
                .sharedFloatingAnimation(
                    floatingTransition,
                    targetTranslationY = -5f,
                    durationMillis = 2000,
                    delayMillis = 100,
                    label = "decor_top_end",
                ),
            contentScale = ContentScale.Crop,
        )
        Image(
            painter = painterResource(id = R.drawable.home_bg_decor_4),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-12).dp, y = (-36).dp)
                .size(78.dp)
                .alpha(0.65f)
                .sharedFloatingAnimation(
                    floatingTransition,
                    targetTranslationY = -8f,
                    durationMillis = 2400,
                    delayMillis = 300,
                    label = "decor_bottom_start",
                ),
            contentScale = ContentScale.Crop,
        )
        Image(
            painter = painterResource(id = R.drawable.home_bg_decor_2),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 4.dp, y = (-2).dp)
                .size(74.dp)
                .rotate(-15f)
                .alpha(0.65f)
                .sharedFloatingAnimation(
                    floatingTransition,
                    targetTranslationY = -7f,
                    durationMillis = 2100,
                    delayMillis = 250,
                    label = "decor_bottom_end",
                ),
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
private fun HomeHeroCard(
    imageRes: Int,
    modifier: Modifier = Modifier,
    testTag: String = "home_hero_card",
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(SnapSpacing.homeHeroCardRadius))
            .border(
                width = SnapSpacing.homeHeroCardBorder,
                color = Color.White,
                shape = RoundedCornerShape(SnapSpacing.homeHeroCardRadius),
            )
            .testTag(testTag),
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
private fun HomeFloatingLabel(
    iconRes: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .shadow(
                elevation = SnapSpacing.homeFloatingLabelShadowElevation,
                shape = RoundedCornerShape(SnapSpacing.homeFloatingLabelRadius),
                spotColor = Color.Black.copy(alpha = 0.06f),
                ambientColor = Color.Black.copy(alpha = 0.06f),
            )
            .background(
                color = SnapSurface,
                shape = RoundedCornerShape(SnapSpacing.homeFloatingLabelRadius),
            )
            .padding(
                horizontal = SnapSpacing.homeFloatingLabelHorizontalPadding,
                vertical = SnapSpacing.homeFloatingLabelVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SnapSpacing.homeFloatingLabelGap),
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(SnapSpacing.homeFloatingLabelIconSize),
        )
        Text(
            text = label,
            style = SnapHomeLabelStyle,
            color = GrayModern900,
        )
    }
}

@Composable
private fun HomeMarketingSection(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.testTag("home_marketing_section"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SnapSpacing.homeMarketingGap),
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = SnapHomeTitleStyle,
            color = GrayModern950,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_title"),
        )
        Text(
            text = stringResource(R.string.home_subtitle),
            style = SnapHomeSubtitleStyle,
            color = GrayModern700,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_subtitle"),
        )
    }
}

@Composable
private fun HomeTakePhotoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(SnapSpacing.buttonHeight)
            .testTag("home_take_photo_button"),
        shape = SnapShapeButton,
        colors = ButtonDefaults.buttonColors(
            containerColor = SnapPrimaryButton,
            contentColor = SnapOnPrimaryButton,
        ),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SnapSpacing.homeCtaGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_home_camera),
                contentDescription = null,
                modifier = Modifier.size(SnapSpacing.homeCtaIconSize),
            )
            Text(
                text = stringResource(R.string.home_take_photo),
                style = SnapButtonTextStyle,
                color = SnapOnPrimaryButton,
            )
        }
    }
}

@Composable
private fun HomeUploadFromGalleryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(SnapSpacing.buttonHeight)
            .testTag("home_upload_from_gallery_button"),
        shape = SnapShapeButton,
        border = BorderStroke(SnapSpacing.borderWidth, PrimaryColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = BaseWhite,
            contentColor = PrimaryColor,
            disabledContainerColor = BaseWhite,
            disabledContentColor = PrimaryColor.copy(alpha = 0.5f),
        ),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SnapSpacing.homeCtaGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_home_gallery),
                contentDescription = null,
                modifier = Modifier.size(SnapSpacing.homeCtaIconSize),
            )
            Text(
                text = stringResource(R.string.home_upload_from_gallery),
                style = SnapButtonTextStyle,
                color = PrimaryColor,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeQuotaExhaustedPreview() {
    AppTheme {
        HomeContent(
            uiState = HomeUiState.Success(
                user = User(
                    id = "user_001",
                    name = "Demo User",
                    email = "demo@snapshop.app",
                    snapsUsed = 10,
                    snapsTotal = 10,
                    isSubscribed = false,
                ),
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomePreview() {
    AppTheme {
        HomeContent(
            uiState = HomeUiState.Success(
                user = User(
                    id = "user_001",
                    name = "Demo User",
                    email = "demo@snapshop.app",
                    snapsUsed = 6,
                    snapsTotal = 10,
                ),
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeDarkPreview() {
    AppTheme(darkTheme = true) {
        HomeContent(
            uiState = HomeUiState.Success(
                user = User(
                    id = "user_001",
                    name = "Demo User",
                    email = "demo@snapshop.app",
                    snapsUsed = 6,
                    snapsTotal = 10,
                ),
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeLoadingPreview() {
    AppTheme {
        HomeContent(
            uiState = HomeUiState.Loading,
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeErrorPreview() {
    AppTheme {
        HomeContent(
            uiState = HomeUiState.Error(message = "Unable to load profile"),
            onAction = {},
        )
    }
}

@Composable
private fun Modifier.sharedFloatingAnimation(
    infiniteTransition: InfiniteTransition,
    initialTranslationY: Float = 0f,
    targetTranslationY: Float = -15f,
    durationMillis: Int = 2000,
    delayMillis: Int = 0,
    label: String = "translationY",
): Modifier {
    val translationY by infiniteTransition.animateFloat(
        initialValue = initialTranslationY,
        targetValue = targetTranslationY,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = durationMillis,
                delayMillis = delayMillis,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = label,
    )
    return this.graphicsLayer {
        this.translationY = translationY
    }
}
