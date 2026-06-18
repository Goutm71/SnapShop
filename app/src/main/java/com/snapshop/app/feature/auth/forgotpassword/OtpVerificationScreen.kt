package com.snapshop.app.feature.auth.forgotpassword

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.ui.components.AppLoadingButton
import com.snapshop.app.core.ui.components.AuthFlowScaffold
import com.snapshop.app.core.ui.components.OtpInputRow
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.PrimaryColor
import com.snapshop.app.core.ui.theme.SnapAuthDescriptionStyle
import com.snapshop.app.core.ui.theme.SnapAuthTitleStyle
import com.snapshop.app.core.ui.theme.SnapBodySmallBoldStyle
import com.snapshop.app.core.ui.theme.SnapBodySmallStyle
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary
import com.snapshop.app.core.ui.theme.Slate700

@Composable
fun OtpVerificationScreen(
    onNavigateToHome: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OtpVerificationViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                OtpVerificationUiEvent.NavigateToHome -> onNavigateToHome()
                OtpVerificationUiEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    OtpVerificationContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                OtpVerificationUiAction.BackClicked -> onNavigateBack()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun OtpVerificationContent(
    uiState: OtpVerificationUiState,
    onAction: (OtpVerificationUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthFlowScaffold(
        onBackClick = { onAction(OtpVerificationUiAction.BackClicked) },
        modifier = modifier,
        testTag = "otp_verification_screen",
    ) {
        Text(
            text = stringResource(R.string.otp_title),
            style = SnapAuthTitleStyle,
            color = SnapTextPrimary,
            modifier = Modifier.testTag("otp_title"),
        )

        Spacer(modifier = Modifier.height(SnapSpacing.authTitleDescriptionGap))

        Text(
            text = buildOtpDescription(uiState.email),
            style = SnapAuthDescriptionStyle,
            color = SnapTextSecondary,
            modifier = Modifier.testTag("otp_description"),
        )

        Spacer(modifier = Modifier.height(SnapSpacing.authFieldGap))

        OtpInputRow(
            value = uiState.otp,
            onValueChange = { onAction(OtpVerificationUiAction.OtpChanged(it)) },
            enabled = !uiState.isLoading,
            isError = uiState.errorMessage != null,
            testTag = "otp_input",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.otpSectionGap))

        if (uiState.remainingSeconds > 0) {
            val formattedRemainingTime = remember(uiState.remainingSeconds) {
                formatCountdown(uiState.remainingSeconds)
            }

            val timerText = buildAnnotatedString {
                append("Remaining Time: ")
                withStyle(SpanStyle(color = PrimaryColor, fontWeight = FontWeight.SemiBold)) {
                    append(formattedRemainingTime)
                }
            }

            Text(
                text = timerText,
                style = SnapBodySmallStyle,
                color = Slate700,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("otp_timer"),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(SnapSpacing.lg))
        }

        OtpResendPrompt(
            isResendEnabled = uiState.isResendEnabled,
            isResending = uiState.isResending,
            onResendClick = { onAction(OtpVerificationUiAction.ResendClicked) },
        )

        uiState.errorMessage?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SnapSpacing.lg)
                    .testTag("otp_error_message"),
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(SnapSpacing.authSectionGap))

        AppLoadingButton(
            text = stringResource(R.string.otp_verify),
            onClick = { onAction(OtpVerificationUiAction.VerifyClicked) },
            isLoading = uiState.isLoading,
            enabled = uiState.isVerifyEnabled,
            testTag = "otp_verify_button",
        )
    }
}

@Composable
private fun buildOtpDescription(email: String): AnnotatedString = buildAnnotatedString {
    val prefix = stringResource(R.string.otp_description_prefix)
    val suffix = stringResource(R.string.otp_description_suffix)
    append(prefix)
    withStyle(SpanStyle(color = PrimaryColor, fontWeight = FontWeight.SemiBold)) {
        append(" ")
        append(email)
    }
    append("\n")
    append(suffix)
}

@Composable
private fun OtpResendPrompt(
    isResendEnabled: Boolean,
    isResending: Boolean,
    onResendClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("otp_resend_prompt"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.otp_did_not_receive) + " ",
            style = SnapBodySmallStyle,
            color = Slate700,
            textAlign = TextAlign.Center,
        )
        val canClick = isResendEnabled && !isResending
        Text(
            text = stringResource(R.string.otp_resend),
            style = SnapBodySmallBoldStyle,
            color = if (canClick) PrimaryColor else Slate700.copy(alpha = 0.5f),
            modifier = Modifier
                .then(
                    if (canClick) {
                        Modifier.clickable(onClick = onResendClick)
                    } else {
                        Modifier
                    }
                )
                .testTag("otp_resend_link"),
            textAlign = TextAlign.Center,
        )
    }
}

private fun formatCountdown(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Preview(showBackground = true)
@Composable
private fun OtpVerificationScreenPreview() {
    AppTheme {
        OtpVerificationContent(
            uiState = OtpVerificationUiState(
                email = "angela@example.com",
                otp = "053",
                remainingSeconds = 29,
                resendRemainingSeconds = 45,
            ),
            onAction = {},
        )
    }
}
