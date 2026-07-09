package com.snapshop.app.feature.subscription

import android.widget.Toast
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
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
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.Fraunces
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapBorder
import com.snapshop.app.core.ui.theme.SnapError
import com.snapshop.app.core.ui.theme.SnapOrangeCTA
import com.snapshop.app.core.ui.theme.SnapOrangeCTADisabled
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapProfilePlanCardBackground
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary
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
            SubscriptionUiAction.CancelPlanClicked,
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

    SubscriptionContent(
        uiState = uiState,
        onAction = onAction,
        modifier = modifier,
    )
}

@Composable
private fun SubscriptionContent(
    uiState: SubscriptionUiState,
    onAction: (SubscriptionUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .snapAppBackground()
            .snapStatusBarPadding()
            .snapNavigationBarPadding()
            .testTag("subscription_screen"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = SnapSpacing.xxxl),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SnapSpacing.xxxl, vertical = SnapSpacing.xxxl),
            ) {
                AppBackButton(
                    onClick = { onAction(SubscriptionUiAction.BackClicked) },
                    testTag = "subscription_back_button",
                )
            }

            if (uiState.isSubscribed) {
                ManageSubscriptionContent(uiState = uiState, onAction = onAction)
            } else {
                SubscribePlansContent(uiState = uiState, onAction = onAction)
            }
        }
    }
}

@Composable
private fun SubscribePlansContent(
    uiState: SubscriptionUiState,
    onAction: (SubscriptionUiAction) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = stringResource(R.string.subscription_logo_content_description),
            modifier = Modifier
                .size(140.dp)
                .testTag("subscription_logo"),
            contentScale = ContentScale.Fit,
        )
    }

    Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

    Text(
        text = stringResource(R.string.subscription_available_plans),
        color = SnapTextPrimary,
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SnapSpacing.xxxl)
            .testTag("subscription_title"),
    )

    Spacer(modifier = Modifier.height(SnapSpacing.lg))

    Text(
        text = stringResource(R.string.subscription_subtitle),
        color = SnapTextSecondary,
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SnapSpacing.xxxl),
    )

    Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

  SubscriptionPlansSection(
        uiState = uiState,
        onAction = onAction,
        isManageMode = false,
    )

    SubscriptionFooter(
        uiState = uiState,
        onAction = onAction,
        isManageMode = false,
    )
}

@Composable
private fun ManageSubscriptionContent(
    uiState: SubscriptionUiState,
    onAction: (SubscriptionUiAction) -> Unit,
) {
    CurrentPlanSummaryCard(
        planName = uiState.currentPlanName,
        renewsOn = uiState.currentPlanRenewsOn,
        planPrice = uiState.currentPlanPrice,
        modifier = Modifier.padding(horizontal = SnapSpacing.xxxl),
    )

    Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

    Text(
        text = stringResource(R.string.subscription_available_plans),
        color = SnapTextPrimary,
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SnapSpacing.xxxl),
    )

    Spacer(modifier = Modifier.height(SnapSpacing.lg))

    Text(
        text = stringResource(R.string.subscription_switch_subtitle),
        color = SnapTextSecondary,
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SnapSpacing.xxxl),
    )

    Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

    SubscriptionPlansSection(
        uiState = uiState,
        onAction = onAction,
        isManageMode = true,
    )

    SubscriptionFooter(
        uiState = uiState,
        onAction = onAction,
        isManageMode = true,
    )
}

@Composable
private fun CurrentPlanSummaryCard(
    planName: String,
    renewsOn: String,
    planPrice: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(SnapSpacing.profileCardRadius),
            color = SnapProfilePlanCardBackground,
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
                    text = renewsOn,
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = SnapTextSecondary,
                    ),
                )
                if (planPrice.isNotBlank()) {
                    Spacer(modifier = Modifier.height(SnapSpacing.lg))
                    Text(
                        text = planPrice,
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

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .testTag("subscription_current_plan_badge"),
            shape = RoundedCornerShape(
                topStart = 0.dp,
                topEnd = SnapSpacing.profileCardRadius,
                bottomStart = SnapSpacing.lg,
                bottomEnd = 0.dp,
            ),
            color = SnapPrimaryButton,
        ) {
            Text(
                text = stringResource(R.string.subscription_current_plan),
                color = BaseWhite,
                modifier = Modifier.padding(
                    horizontal = SnapSpacing.profilePlanRibbonHorizontalPadding,
                    vertical = SnapSpacing.profilePlanRibbonVerticalPadding,
                ),
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                ),
            )
        }
    }
}

@Composable
private fun SubscriptionPlansSection(
    uiState: SubscriptionUiState,
    onAction: (SubscriptionUiAction) -> Unit,
    isManageMode: Boolean,
) {
    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center,
            ) {
                LoadingIndicator()
            }
        }
        uiState.errorMessage != null -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SnapSpacing.xxxl),
                contentAlignment = Alignment.Center,
            ) {
                ErrorMessage(message = uiState.errorMessage)
            }
        }
        else -> {
            val savingsPercent = calculateYearlySavingsPercent(uiState.plans)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SnapSpacing.xxxl),
            ) {
                uiState.plans.forEach { plan ->
                    val isSelected = plan.id == uiState.selectedPlanId
                    val isCurrent = plan.id == uiState.currentPlanId
                    PlanSelectionCard(
                        plan = plan,
                        isSelected = isSelected,
                        isManageMode = isManageMode,
                        isCurrentPlan = isCurrent,
                        savingsPercent = savingsPercent,
                        onClick = { onAction(SubscriptionUiAction.SelectPlan(plan.id)) },
                    )
                    Spacer(modifier = Modifier.height(SnapSpacing.xxxl))
                }
            }
        }
    }
}

@Composable
private fun SubscriptionFooter(
    uiState: SubscriptionUiState,
    onAction: (SubscriptionUiAction) -> Unit,
    isManageMode: Boolean,
) {
    Spacer(modifier = Modifier.height(SnapSpacing.lg))

    Text(
        text = stringResource(R.string.subscription_disclaimer),
        color = SnapTextSecondary,
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        lineHeight = 18.sp,
    )

    Spacer(modifier = Modifier.height(28.dp))

    val selectedPlanName = uiState.selectedPlan?.shortDisplayName().orEmpty()
    val ctaEnabled = when {
        uiState.isSubscribing -> false
        isManageMode -> uiState.canSwitchPlan
        else -> uiState.selectedPlanId != null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SnapSpacing.xxxl)
            .then(
                if (ctaEnabled) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(14.dp),
                        ambientColor = SnapOrangeCTA,
                        spotColor = SnapOrangeCTA,
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        Button(
            onClick = {
                if (isManageMode) {
                    onAction(SubscriptionUiAction.SwitchPlanClicked)
                } else {
                    onAction(SubscriptionUiAction.SubscribeClicked)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag(if (isManageMode) "switch_plan_button" else "subscribe_button"),
            enabled = ctaEnabled,
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp,
                disabledElevation = 0.dp,
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = SnapOrangeCTA,
                contentColor = Color.White,
                disabledContainerColor = SnapOrangeCTADisabled,
                disabledContentColor = Color.White.copy(alpha = 0.85f),
            ),
            shape = RoundedCornerShape(14.dp),
        ) {
            if (uiState.isSubscribing) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isManageMode) {
                            stringResource(R.string.subscription_switch_plan)
                        } else {
                            stringResource(R.string.subscription_subscribe_cta, selectedPlanName)
                        },
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "→",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        if (isManageMode) {
            Text(
                text = stringResource(R.string.subscription_cancel_plan),
                color = SnapError,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier
                    .clickable { onAction(SubscriptionUiAction.CancelPlanClicked) }
                    .padding(SnapSpacing.lg)
                    .testTag("cancel_plan_button"),
            )
        } else {
            Text(
                text = stringResource(R.string.subscription_maybe_later),
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier
                    .clickable { onAction(SubscriptionUiAction.MaybeLaterClicked) }
                    .padding(SnapSpacing.lg)
                    .testTag("maybe_later_button"),
            )
        }
    }
}

@Composable
private fun PlanSelectionCard(
    plan: SubscriptionPlan,
    isSelected: Boolean,
    isManageMode: Boolean,
    isCurrentPlan: Boolean,
    savingsPercent: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        isSelected -> Color(0xFFF9F6FF)
        else -> BaseWhite
    }
    val borderColor = if (isSelected) SnapPrimaryButton else SnapBorder
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("plan_card_${plan.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isSelected) {
                        Modifier.shadow(
                            elevation = 4.dp,
                            shape = cardShape,
                            clip = true,
                        )
                    } else {
                        Modifier
                    },
                )
                .clip(cardShape)
                .background(containerColor)
                .border(BorderStroke(borderWidth, borderColor), cardShape)
                .clickable(onClick = onClick)
                .padding(20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(containerColor)
                        .border(
                            BorderStroke(
                                2.dp,
                                if (isSelected) SnapPrimaryButton else SnapBorder,
                            ),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(SnapPrimaryButton, CircleShape),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(SnapSpacing.xxxl))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.shortDisplayName(),
                        color = SnapTextPrimary,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = plan.featuresSummary(),
                        color = SnapTextSecondary,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                    )
                }

                Spacer(modifier = Modifier.width(SnapSpacing.xxxl))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = plan.formattedPrice(),
                        color = if (isSelected) SnapPrimaryButton else SnapTextPrimary,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isManageMode) 20.sp else 22.sp,
                    )
                    Text(
                        text = if (isManageMode) {
                            plan.periodSuffixLowercase()
                        } else {
                            plan.periodSuffix()
                        },
                        color = SnapTextSecondary,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                    )
                }
            }
        }

        val badgeText = when {
            isManageMode && isCurrentPlan -> stringResource(R.string.subscription_current_plan)
            isManageMode && plan.billingPeriod.contains("month", ignoreCase = true) && !isCurrentPlan ->
                stringResource(R.string.subscription_switch_to_monthly)
            !isManageMode && plan.isPopular && savingsPercent != null ->
                stringResource(R.string.subscription_best_value_save, savingsPercent)
            !isManageMode && plan.isPopular ->
                stringResource(R.string.subscription_best_value_save, 33)
            else -> null
        }

        badgeText?.let { text ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-12).dp, y = (-10).dp)
                    .background(
                        if (isManageMode && !isCurrentPlan) {
                            Color(0xFFF4EBFF)
                        } else {
                            SnapPrimaryButton
                        },
                        RoundedCornerShape(100.dp),
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = text,
                    color = if (isManageMode && !isCurrentPlan) SnapPrimaryButton else BaseWhite,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SubscriptionSubscribePreview() {
    AppTheme {
        SubscriptionContent(
            uiState = SubscriptionUiState(
                plans = listOf(
                    SubscriptionPlan(
                        id = "plan_monthly",
                        name = "Monthly Unlimited",
                        price = 9.99,
                        billingPeriod = "monthly",
                        features = listOf("Unlimited searches", "All features"),
                    ),
                    SubscriptionPlan(
                        id = "plan_yearly",
                        name = "Yearly (Best Value)",
                        price = 59.99,
                        billingPeriod = "yearly",
                        features = listOf("Unlimited searches", "All features"),
                        isPopular = true,
                    ),
                ),
                selectedPlanId = "plan_yearly",
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SubscriptionManagePreview() {
    AppTheme {
        SubscriptionContent(
            uiState = SubscriptionUiState(
                plans = listOf(
                    SubscriptionPlan(
                        id = "plan_monthly",
                        name = "Monthly Unlimited",
                        price = 9.99,
                        billingPeriod = "monthly",
                        features = listOf("Unlimited searches", "All features"),
                    ),
                    SubscriptionPlan(
                        id = "plan_yearly",
                        name = "Yearly Plan",
                        price = 39.99,
                        billingPeriod = "yearly",
                        features = listOf("Unlimited searches", "All features"),
                        isPopular = true,
                    ),
                ),
                selectedPlanId = "plan_yearly",
                isSubscribed = true,
                currentPlanId = "plan_yearly",
                currentPlanName = "Yearly Plan",
                currentPlanRenewsOn = "Renews Apr 19, 2027",
                currentPlanPrice = "$39.99 / year",
                isLoading = false,
            ),
            onAction = {},
        )
    }
}
