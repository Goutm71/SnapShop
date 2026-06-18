package com.snapshop.app.feature.profile.privacy

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.model.PageContent
import com.snapshop.app.core.ui.components.HtmlText
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.ConfirmBackButtonBackground
import com.snapshop.app.core.ui.theme.GrayModern600
import com.snapshop.app.core.ui.theme.GrayModern700
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapBorder
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapShapeButton
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary
import com.snapshop.app.core.ui.theme.snapAppBackground
import com.snapshop.app.feature.profile.password.ChangePasswordUiAction

@Composable
fun PrivacyPolicyScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PrivacyPolicyViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                PrivacyPolicyUiEvent.NavigateBack -> onNavigateBack()
                is PrivacyPolicyUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    PrivacyPolicyContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                PrivacyPolicyUiAction.BackClicked,
                PrivacyPolicyUiAction.AcceptClicked,
                -> onNavigateBack()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier
    )
}

@Composable
private fun PrivacyPolicyContent(
    uiState: PrivacyPolicyUiState,
    onAction: (PrivacyPolicyUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .snapAppBackground()
            .snapStatusBarPadding()
            .snapNavigationBarPadding()
            .testTag("privacy_policy_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                // Back button `<`
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(SnapSpacing.confirmBackButtonSize)
                        .clip(CircleShape)
                        .background(ConfirmBackButtonBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onAction(PrivacyPolicyUiAction.BackClicked) },
                        )
                        .semantics { contentDescription = "backContentDescription" }
                        .testTag("confirm_photo_back_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_confirm_back),
                        contentDescription = null,
                        modifier = Modifier.size(SnapSpacing.confirmBackIconSize),
                    )
                }


                // Title
                Text(
                    text = uiState.currentContent?.title ?: "Privacy Policy",
                    color = SnapTextPrimary,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 100.dp), // spacing above fixed bottom button
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Badge info Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.currentContent?.title ?: "SnapShop Privacy Policy",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = SnapTextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Version Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFF5EFFF),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "📄",
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "v1.0.0 · Apr 2025",
                                    color = SnapPrimaryButton,
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Shield Icon
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF5EFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🛡️",
                            fontSize = 28.sp
                        )
                    }
                }

                // Tab chips row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PrivacyTab.entries.forEach { tab ->
                        val isSelected = uiState.selectedTab == tab
                        val tabLabel = when (tab) {
                            PrivacyTab.PRIVACY_POLICY -> "Privacy Policy"
                            PrivacyTab.TERMS_OF_USE -> "Terms of Use"
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isSelected) SnapPrimaryButton else Color.Transparent
                                    )
                                .border(
                                    BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) Color.Transparent else SnapBorder
                                    ),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { onAction(PrivacyPolicyUiAction.TabSelected(tab)) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tabLabel,
                                color = if (isSelected) BaseWhite else SnapTextSecondary,
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            )
                        }
                    }
                }

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = SnapPrimaryButton,
                            modifier = Modifier.testTag("privacy_policy_loading"),
                        )
                    }
                } else {
                    uiState.currentContent?.let { content ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("privacy_policy_content_card"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = BaseWhite),
                            border = BorderStroke(1.dp, SnapBorder),
                        ) {
                            HtmlText(
                                html = content.descriptionHtml,
                                modifier = Modifier.padding(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // Accept Button at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Button(
                onClick = { onAction(PrivacyPolicyUiAction.AcceptClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = SnapShapeButton,
                        clip = false,
                        ambientColor = SnapPrimaryButton,
                        spotColor = SnapPrimaryButton
                    )
                    .testTag("privacy_policy_accept_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SnapPrimaryButton,
                    contentColor = BaseWhite
                ),
                shape = SnapShapeButton
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "✓",
                        color = BaseWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "I Understand",
                        color = BaseWhite,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrivacyPolicyPreview() {
    AppTheme {
        PrivacyPolicyContent(
            uiState = PrivacyPolicyUiState(
                selectedTab = PrivacyTab.PRIVACY_POLICY,
                isLoading = false,
                privacyPolicy = PageContent(
                    title = "Privacy Policy",
                    descriptionHtml = "<p>We collect only the information necessary to provide our services.</p>",
                ),
            ),
            onAction = {}
        )
    }
}
