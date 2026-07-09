package com.snapshop.app.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.model.User
import com.snapshop.app.core.model.UserQuota
import com.snapshop.app.core.navigation.LocalMainTabVisible
import com.snapshop.app.core.navigation.navFirstFrame
import com.snapshop.app.core.ui.components.ErrorMessage
import com.snapshop.app.core.ui.components.LoadingIndicator
import com.snapshop.app.core.ui.components.SnapAsyncImage
import com.snapshop.app.core.ui.components.SnapImageDisplaySize
import com.snapshop.app.core.ui.layout.SnapContentContainer
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.Brand100
import com.snapshop.app.core.ui.theme.Brand200
import com.snapshop.app.core.ui.theme.Fraunces
import com.snapshop.app.core.ui.theme.Inter
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapBorder
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapProfileFreeBadgeBackground
import com.snapshop.app.core.ui.theme.SnapProfileFreeBadgeText
import com.snapshop.app.core.ui.theme.SnapProfilePlanCardBackground
import com.snapshop.app.core.ui.theme.SnapProfileSubscribedBadgeBackground
import com.snapshop.app.core.ui.theme.SnapProfileSubscribedBadgeText
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary
import com.snapshop.app.core.ui.theme.snapAppBackground

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
    onNavigateToChangePassword: () -> Unit = {},
    onNavigateToDeleteAccount: () -> Unit = {},
    onNavigateToPrivacyPolicy: () -> Unit = {},
    onNavigateToSubscription: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = remember(viewModel) { viewModel::onAction }
    val tabVisible = LocalMainTabVisible.current

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LaunchedEffect(tabVisible) {
        if (tabVisible) {
            viewModel.syncFromCache()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ProfileUiEvent.NavigateToChangePassword -> onNavigateToChangePassword()
                ProfileUiEvent.NavigateToDeleteAccount -> onNavigateToDeleteAccount()
                ProfileUiEvent.NavigateToPrivacyPolicy -> onNavigateToPrivacyPolicy()
                ProfileUiEvent.NavigateToSubscription -> onNavigateToSubscription()
                ProfileUiEvent.NavigateToEditProfile -> onNavigateToEditProfile()
            }
        }
    }

    ProfileContent(
        uiState = uiState,
        onAction = onAction,
        modifier = modifier,
    )
}

@Composable
private fun ProfileContent(
    uiState: ProfileUiState,
    onAction: (ProfileUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .snapAppBackground()
            .navFirstFrame("Profile")
            .testTag("profile_screen_content"),
    ) {
        when {
            uiState.isLoading -> LoadingIndicator()
            uiState.errorMessage != null -> ErrorMessage(uiState.errorMessage)
            else -> {
                SnapContentContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = SnapSpacing.xxxl),
                    ) {
                        Text(
                            text = stringResource(R.string.profile_title),
                            style = TextStyle(
                                fontFamily = Fraunces,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 28.sp,
                                color = SnapTextPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    top = SnapSpacing.profileHeaderTopPadding,
                                    bottom = SnapSpacing.xxxl,
                                )
                                .testTag("profile_title"),
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = SnapSpacing.xxxl),
                        ) {
                            ProfileUserCard(
                                user = uiState.user,
                                subscriptionStatus = uiState.subscriptionStatus,
                                isSubscribed = uiState.isSubscribed,
                                onEditAvatarClick = { onAction(ProfileUiAction.EditAvatarClicked) },
                            )

                            Spacer(modifier = Modifier.height(SnapSpacing.profileSectionGap))

                            uiState.quota?.let { quota ->
                                ProfileSearchesCard(quota = quota)
                                Spacer(modifier = Modifier.height(SnapSpacing.profileSectionGap))
                            }

                            ProfilePlanCard(
                                planName = uiState.planName,
                                renewsDate = uiState.renewsDate,
                                planPrice = uiState.planPrice,
                                actionLabel = uiState.planActionLabel,
                                onActionClick = { onAction(ProfileUiAction.ManageSubscriptionClicked) },
                            )

                            Spacer(modifier = Modifier.height(SnapSpacing.profileSectionGap))

                            ProfileMenuCard(
                                onChangePasswordClick = { onAction(ProfileUiAction.ChangePasswordClicked) },
                                onDeleteAccountClick = { onAction(ProfileUiAction.DeleteAccountClicked) },
                                onPrivacyPolicyClick = { onAction(ProfileUiAction.PrivacyPolicyClicked) },
                                onLogoutClick = { onAction(ProfileUiAction.LogoutClicked) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileUserCard(
    user: User?,
    subscriptionStatus: String,
    isSubscribed: Boolean,
    onEditAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("user_info_card"),
        shape = RoundedCornerShape(SnapSpacing.profileCardRadius),
        colors = CardDefaults.cardColors(containerColor = Brand100),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SnapSpacing.xxxl),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(80.dp)) {
                SnapAsyncImage(
                    model = user?.avatarUrl,
                    contentDescription = stringResource(R.string.profile_avatar),
                    displaySize = SnapImageDisplaySize.Avatar,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(2.dp, Brand200, CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                        .clip(CircleShape)
                        .background(SnapPrimaryButton)
                        .clickable(onClick = onEditAvatarClick)
                        .testTag("profile_edit_avatar_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.profile_edit_avatar),
                        tint = BaseWhite,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(SnapSpacing.xxxl))

            Column {
                Text(
                    text = user?.name ?: "Guest Shopper",
                    style = TextStyle(
                        fontFamily = Fraunces,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        color = SnapTextPrimary,
                    ),
                )
                Text(
                    text = user?.email.orEmpty(),
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = SnapTextSecondary,
                    ),
                )
                Spacer(modifier = Modifier.height(SnapSpacing.lg))
                ProfileStatusBadge(
                    label = subscriptionStatus,
                    isSubscribed = isSubscribed,
                )
            }
        }
    }
}

@Composable
private fun ProfileStatusBadge(
    label: String,
    isSubscribed: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.testTag("profile_status_badge"),
        shape = RoundedCornerShape(50),
        color = if (isSubscribed) {
            SnapProfileSubscribedBadgeBackground
        } else {
            SnapProfileFreeBadgeBackground
        },
    ) {
        Text(
            text = label,
            color = if (isSubscribed) {
                SnapProfileSubscribedBadgeText
            } else {
                SnapProfileFreeBadgeText
            },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = TextStyle(
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            ),
        )
    }
}

@Composable
private fun ProfileSearchesCard(
    quota: UserQuota,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("searches_card"),
        shape = RoundedCornerShape(SnapSpacing.profileCardRadius),
        colors = CardDefaults.cardColors(containerColor = BaseWhite),
        border = BorderStroke(SnapSpacing.borderWidth, SnapBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = SnapSpacing.xxxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = String.format("%02d/%02d", quota.used, quota.total),
                style = TextStyle(
                    fontFamily = Fraunces,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = SnapTextPrimary,
                ),
            )
            Spacer(modifier = Modifier.height(SnapSpacing.lg))
            Text(
                text = stringResource(R.string.profile_total_searches),
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = SnapTextSecondary,
                ),
            )
        }
    }
}

@Composable
private fun ProfilePlanCard(
    planName: String,
    renewsDate: String,
    planPrice: String?,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("plan_card"),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(SnapSpacing.profileCardRadius),
            colors = CardDefaults.cardColors(containerColor = SnapProfilePlanCardBackground),
            border = BorderStroke(SnapSpacing.borderWidth, SnapBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SnapSpacing.xxxl)
                    .padding(top = SnapSpacing.padding12),
            ) {
                Text(
                    text = planName,
                    style = TextStyle(
                        fontFamily = Fraunces,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = SnapTextPrimary,
                    ),
                )
                Spacer(modifier = Modifier.height(SnapSpacing.lg))
                Text(
                    text = renewsDate,
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = SnapTextSecondary,
                    ),
                )
                planPrice?.let { price ->
                    Spacer(modifier = Modifier.height(SnapSpacing.lg))
                    Text(
                        text = price,
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = SnapTextSecondary,
                        ),
                        modifier = Modifier.testTag("profile_plan_price"),
                    )
                }
                Spacer(modifier = Modifier.height(SnapSpacing.xxxl))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    ProfilePlanActionButton(
                        label = actionLabel,
                        onClick = onActionClick,
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .testTag("profile_current_plan_badge"),
            shape = RoundedCornerShape(
                topStart = 0.dp,
                topEnd = SnapSpacing.profileCardRadius,
                bottomStart = SnapSpacing.lg,
                bottomEnd = 0.dp,
            ),
            color = SnapPrimaryButton,
        ) {
            Text(
                text = stringResource(R.string.profile_current_plan),
                color = BaseWhite,
                modifier = Modifier.padding(
                    horizontal = SnapSpacing.profilePlanRibbonHorizontalPadding,
                    vertical = SnapSpacing.profilePlanRibbonVerticalPadding,
                ),
                style = TextStyle(
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                ),
            )
        }
    }
}

@Composable
private fun ProfilePlanActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("profile_plan_action_button"),
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(SnapSpacing.borderWidth, SnapPrimaryButton),
    ) {
        Text(
            text = label,
            color = SnapPrimaryButton,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = TextStyle(
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            ),
        )
    }
}

@Composable
private fun ProfileMenuCard(
    onChangePasswordClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("menu_card"),
        shape = RoundedCornerShape(SnapSpacing.profileCardRadius),
        colors = CardDefaults.cardColors(containerColor = BaseWhite),
        border = BorderStroke(SnapSpacing.borderWidth, SnapBorder),
    ) {
        Column {
            ProfileMenuItem(
                title = stringResource(R.string.profile_change_password),
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = Color(0xFF8A9A5B),
                        modifier = Modifier.size(24.dp),
                    )
                },
                onClick = onChangePasswordClick,
                testTag = "profile_change_password",
            )
            HorizontalDivider(color = SnapBorder)
            ProfileMenuItem(
                title = stringResource(R.string.profile_delete_account),
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = Color(0xFFE53935),
                        modifier = Modifier.size(24.dp),
                    )
                },
                onClick = onDeleteAccountClick,
                testTag = "profile_delete_account",
            )
            HorizontalDivider(color = SnapBorder)
            ProfileMenuItem(
                title = stringResource(R.string.profile_privacy_policy),
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                },
                onClick = onPrivacyPolicyClick,
                testTag = "profile_privacy_policy",
            )
            HorizontalDivider(color = SnapBorder)
            ProfileMenuItem(
                title = stringResource(R.string.profile_log_out),
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null,
                        tint = Color(0xFFE53935),
                        modifier = Modifier.size(24.dp),
                    )
                },
                onClick = onLogoutClick,
                testTag = "profile_log_out",
            )
        }
    }
}

@Composable
private fun ProfileMenuItem(
    title: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "profile_menu_item",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = SnapSpacing.xxxl,
                vertical = SnapSpacing.profileMenuItemVerticalPadding,
            )
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = SnapTextPrimary,
            ),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SnapSpacing.lg),
        ) {
            icon()
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = SnapTextSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileFreePlanPreview() {
    AppTheme {
        ProfileContent(
            uiState = User(
                id = "user_002",
                name = "Jane Cooper",
                email = "jane@email.com",
                snapsUsed = 6,
                snapsTotal = 10,
                isSubscribed = false,
            ).toProfileUiState(isLoading = false),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileSubscribedPreview() {
    AppTheme {
        ProfileContent(
            uiState = User(
                id = "user_001",
                name = "Jane Cooper",
                email = "jane@email.com",
                snapsUsed = 4,
                snapsTotal = 10,
                planName = "Yearly Plan",
                billingCycle = "$39.99 / year",
                isSubscribed = true,
            ).toProfileUiState(isLoading = false),
            onAction = {},
        )
    }
}
