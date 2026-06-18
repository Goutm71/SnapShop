package com.snapshop.app.feature.subscription

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.model.SubscriptionPlan
import com.snapshop.app.core.ui.components.AppBackButton
import com.snapshop.app.core.ui.components.ErrorMessage
import com.snapshop.app.core.ui.components.LoadingIndicator
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapOrangeCTA
import com.snapshop.app.core.ui.theme.snapAppBackground

@Composable
fun SubscriptionScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubscriptionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val onAction: (SubscriptionUiAction) -> Unit = { action ->
        when (action) {
            SubscriptionUiAction.BackClicked,
            SubscriptionUiAction.MaybeLaterClicked,
            -> onNavigateBack()
            else -> viewModel.onAction(action)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is SubscriptionUiEvent.NavigateBack -> onNavigateBack()
                is SubscriptionUiEvent.NavigateToSuccess -> onNavigateToSuccess()
                is SubscriptionUiEvent.ShowError -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .snapAppBackground()
            .snapStatusBarPadding()
            .snapNavigationBarPadding()
            .testTag("subscription_screen")
    ) {
        // Main scrollable content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // Header: Back Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                AppBackButton(
                    onClick = { onAction(SubscriptionUiAction.BackClicked) },
                    testTag = "subscription_back_button"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Center Circular Avatar Badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {

                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Subscription Badge",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title and Subtitle
            Text(
                text = "You've used all 10 free searches",
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Subscribe to keep shopping in a snap!",
                color = if (false) Color(0xFFB0A0C8) else Color(0xFF7B6A99),
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Plans cards section
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingIndicator()
                    }
                }
                uiState.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorMessage(
                            message = uiState.errorMessage!!
                        )
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    ) {
                        uiState.plans.forEach { plan ->
                            val isSelected = plan.id == uiState.selectedPlanId
                            PlanSelectionCard(
                                plan = plan,
                                isSelected = isSelected,
                                onClick = { onAction(SubscriptionUiAction.SelectPlan(plan.id)) }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Disclaimer text
            Text(
                text = "Cancel anytime • No hidden fees • Billed via Apple Pay or Google Pay.",
                color = if (false) Color(0xFF8B7AA3) else Color(0xFFB0A0C8),
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Orange CTA Button
            val selectedPlanName = uiState.plans.firstOrNull { it.id == uiState.selectedPlanId }?.name ?: ""
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Button(
                    onClick = { onAction(SubscriptionUiAction.SubscribeClicked) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(14.dp),
                            clip = false,
                            ambientColor = SnapOrangeCTA,
                            spotColor = SnapOrangeCTA
                        )
                        .testTag("subscribe_button"),
                    enabled = !uiState.isSubscribing && uiState.selectedPlanId != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SnapOrangeCTA,
                        disabledContainerColor = SnapOrangeCTA.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (uiState.isSubscribing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Subscribe $selectedPlanName",
                                color = Color.White,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "→",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Maybe Later Text Button
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Maybe Later",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .clickable { onAction(SubscriptionUiAction.MaybeLaterClicked) }
                        .padding(8.dp)
                        .testTag("maybe_later_button")
                )
            }
        }
    }
}

@Composable
private fun PlanSelectionCard(
    plan: SubscriptionPlan,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = false
    val containerColor = when {
        isSelected -> if (isDark) Color(0xFF2A1545) else Color(0xFFF9F6FF)
        else -> if (isDark) Color(0xFF22173F) else Color.White
    }
    val borderColor = when {
        isSelected -> Color(0xFF7F56D9)
        else -> if (isDark) Color(0xFF4C3C6F) else Color(0xFFE4D0F5)
    }
    val borderWidth = if (isSelected) 2.dp else 1.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("plan_card_${plan.id}")
    ) {
        // Card content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isSelected) 4.dp else 0.dp,
                    shape = RoundedCornerShape(20.dp),
                    clip = true
                )
                .background(containerColor)
                .border(BorderStroke(borderWidth, borderColor), RoundedCornerShape(20.dp))
                .clickable { onClick() }
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Radio indicator
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .border(
                            BorderStroke(
                                2.dp,
                                if (isSelected) Color(0xFF7F56D9) else if (isDark) Color(0xFF4C3C6F) else Color(0xFFE4D0F5)
                            ),
                            CircleShape
                        )
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF7F56D9), CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Name and details
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.name,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = plan.features.joinToString(" · "),
                        color = if (isDark) Color(0xFFB0A0C8) else Color(0xFF7B6A99),
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Price
                Column(horizontalAlignment = Alignment.End) {
                    val priceString = String.format("$%.2f", plan.price)
                    Text(
                        text = priceString,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Text(
                        text = "per ${plan.billingPeriod}",
                        color = if (isDark) Color(0xFF8B7AA3) else Color(0xFFB0A0C8),
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Overlapping badge for popular/yearly plan
        if (plan.isPopular) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-20).dp, y = (-10).dp)
                    .background(Color(0xFF7F56D9), RoundedCornerShape(100.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Best Value – Save 33%",
                    color = Color.White,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }
    }
}
