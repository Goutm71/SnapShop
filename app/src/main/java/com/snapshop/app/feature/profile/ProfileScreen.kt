package com.snapshop.app.feature.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.core.navigation.navFirstFrame
import com.snapshop.app.core.ui.components.SnapAsyncImage
import com.snapshop.app.core.ui.components.SnapImageDisplaySize
import com.snapshop.app.core.ui.theme.snapAppBackground
import com.snapshop.app.core.model.User
import com.snapshop.app.core.model.UserQuota
import com.snapshop.app.core.ui.components.ErrorMessage
import com.snapshop.app.core.ui.components.LoadingIndicator
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.Brand100
import com.snapshop.app.core.ui.theme.Brand200
import com.snapshop.app.core.ui.theme.Fraunces
import com.snapshop.app.core.ui.theme.Inter
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapBorder
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary
import com.snapshop.app.core.ui.layout.SnapContentContainer
import com.snapshop.app.core.ui.theme.SnapSpacing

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

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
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
            .testTag("profile_screen_content")
    ) {
        when {
            uiState.isLoading -> LoadingIndicator()
            uiState.errorMessage != null -> ErrorMessage(uiState.errorMessage)
            else -> {
                SnapContentContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp)
                    ) {
                    // Title Header (Fixed)
                    Text(
                        text = "Profile",
                        style = TextStyle(
                            fontFamily = Fraunces,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 28.sp,
                            color = SnapTextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, bottom = 24.dp)
                            .testTag("profile_title")
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 20.dp)
                    ) {

                    // 1. User Info Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("user_info_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Brand100
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(80.dp)) {
                                SnapAsyncImage(
                                    model = uiState.user?.avatarUrl,
                                    contentDescription = "Avatar",
                                    displaySize = SnapImageDisplaySize.Avatar,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Brand200, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 2.dp, y = 2.dp)
                                        .clip(CircleShape)
                                        .background(SnapPrimaryButton)
                                        .clickable { onAction(ProfileUiAction.EditAvatarClicked) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Avatar",
                                        tint = BaseWhite,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = uiState.user?.name ?: "Guest Shopper",
                                    style = TextStyle(
                                        fontFamily = Fraunces,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 22.sp,
                                        color = SnapTextPrimary
                                    )
                                )
                                Text(
                                    text = uiState.user?.email.orEmpty(),
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp,
                                        color = SnapTextSecondary
                                    )
                                )
                                uiState.user?.mobileNumber?.takeIf { it.isNotBlank() }?.let { mobile ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = mobile,
                                        style = TextStyle(
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 14.sp,
                                            color = SnapTextSecondary
                                        ),
                                        modifier = Modifier.testTag("profile_mobile"),
                                    )
                                }
                                // Active / Free badge
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (uiState.isSubscribed) {
                                        Color(0xFFDCFCE7)
                                    } else {
                                        Color(0xFFF3E8FF)
                                    },
                                ) {
                                    Text(
                                        text = uiState.subscriptionStatus,
                                        color = if (uiState.isSubscribed) {
                                            Color(0xFF15803D)
                                        } else {
                                            SnapPrimaryButton
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = TextStyle(
                                            fontFamily = Inter,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // 2. Searches Card
                    uiState.quota?.let { quota ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .testTag("searches_card"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = BaseWhite),
                            border = BorderStroke(1.dp, SnapBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = String.format("%02d/%02d", quota.used, quota.total),
                                    style = TextStyle(
                                        fontFamily = Fraunces,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 20.sp,
                                        color = SnapTextPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Total Searches",
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp,
                                        color = SnapTextSecondary
                                    )
                                )
                            }
                        }
                    }

                    // 3. Yearly Plan Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("plan_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5EFFF)), // soft lavender
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.planName,
                                    style = TextStyle(
                                        fontFamily = Fraunces,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 18.sp,
                                        color = SnapTextPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = uiState.renewsDate,
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp,
                                        color = SnapTextSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = uiState.planPrice,
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp,
                                        color = SnapTextSecondary
                                    )
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Active button
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SnapPrimaryButton,
                                    modifier = Modifier.clip(RoundedCornerShape(50))
                                ) {
                                    Text(
                                        text = if (uiState.isSubscribed) "Active" else "Free",
                                        color = BaseWhite,
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                                        style = TextStyle(
                                            fontFamily = Inter,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                    )
                                }

                                // Manage button
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, SnapPrimaryButton),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onAction(ProfileUiAction.ManageSubscriptionClicked) }
                                ) {
                                    Text(
                                        text = "Manage",
                                        color = SnapPrimaryButton,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        style = TextStyle(
                                            fontFamily = Inter,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // 4. Menu Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                            .testTag("menu_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = BaseWhite),
                        border = BorderStroke(1.dp, SnapBorder)
                    ) {
                        Column {
                            MenuOptionItem(
                                title = "Change Password",
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFF8A9A5B), // Goldish green padlock
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                onClick = { onAction(ProfileUiAction.ChangePasswordClicked) }
                            )

                            HorizontalDivider(color = SnapBorder)

                            MenuOptionItem(
                                title = "Delete Account",
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = Color.Red,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                onClick = { onAction(ProfileUiAction.DeleteAccountClicked) }
                            )

                            HorizontalDivider(color = SnapBorder)

                            MenuOptionItem(
                                title = "Privacy Policy",
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        tint = SnapTextSecondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                onClick = { onAction(ProfileUiAction.PrivacyPolicyClicked) }
                            )
                        }
                    }

                    // Logout Button (optional or for sign out)
                    Button(
                        onClick = { onAction(ProfileUiAction.LogoutClicked) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("logout_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Sign Out",
                            style = TextStyle(
                                fontFamily = Inter,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp
                            )
                        )
                    }
                } // End scrollable Column
                    } // End outer Column
                } // End SnapContentContainer
            } // End else
        } // End when
    } // End Box
}

@Composable
private fun MenuOptionItem(
    title: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = SnapTextPrimary
            )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            icon()
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = SnapTextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    AppTheme {
        ProfileContent(
            uiState = ProfileUiState(
                user = User(
                    id = "user_001",
                    name = "Jane Cooper",
                    email = "jane@email.com",
                    avatarUrl = null,
                    isVerified = true
                ),
                quota = UserQuota(used = 4, total = 10),
                isSubscribed = true,
                isLoading = false
            ),
            onAction = {}
        )
    }
}
