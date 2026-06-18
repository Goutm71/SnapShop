package com.snapshop.app.feature.auth.forgotpassword

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.ui.components.AppLoadingButton
import com.snapshop.app.core.ui.components.AppTextField
import com.snapshop.app.core.ui.components.AuthFlowScaffold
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
fun ForgotPasswordScreen(
    onNavigateToOtpVerification: (email: String, mobileNumber: String, sessionId: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is ForgotPasswordUiEvent.NavigateToOtpVerification ->
                    onNavigateToOtpVerification(event.email, event.mobileNumber, event.sessionId)
                ForgotPasswordUiEvent.NavigateToLogin -> onNavigateToLogin()
                ForgotPasswordUiEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    ForgotPasswordContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                ForgotPasswordUiAction.BackClicked -> onNavigateBack()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun ForgotPasswordContent(
    uiState: ForgotPasswordUiState,
    onAction: (ForgotPasswordUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthFlowScaffold(
        onBackClick = { onAction(ForgotPasswordUiAction.BackClicked) },
        modifier = modifier.testTag("forgot_password_screen"),
        testTag = "forgot_password_screen",
    ) {
        Text(
            text = stringResource(R.string.forgot_password_title),
            style = SnapAuthTitleStyle,
            color = SnapTextPrimary,
            modifier = Modifier.testTag("forgot_password_title"),
        )

        Spacer(modifier = Modifier.height(SnapSpacing.authTitleDescriptionGap))

        Text(
            text = stringResource(R.string.forgot_password_description),
            style = SnapAuthDescriptionStyle,
            color = SnapTextSecondary,
            modifier = Modifier.testTag("forgot_password_description"),
        )

        Spacer(modifier = Modifier.height(SnapSpacing.authFieldGap))

        AppTextField(
            value = uiState.email,
            onValueChange = { onAction(ForgotPasswordUiAction.EmailChanged(it)) },
            label = stringResource(R.string.forgot_password_email_label),
            placeholder = stringResource(R.string.forgot_password_email_placeholder),
            isError = uiState.emailError != null,
            supportingText = uiState.emailError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { onAction(ForgotPasswordUiAction.SendResetLinkClicked) },
            ),
            testTag = "forgot_password_email_field",
        )

        uiState.errorMessage?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SnapSpacing.lg)
                    .testTag("forgot_password_error_message"),
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(SnapSpacing.authSectionGap))

        AppLoadingButton(
            text = stringResource(R.string.forgot_password_send_reset_link),
            onClick = { onAction(ForgotPasswordUiAction.SendResetLinkClicked) },
            isLoading = uiState.isLoading,
            testTag = "forgot_password_send_reset_link_button",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.authFooterGap))

        ForgotPasswordSignInPrompt(
            onSignInClick = { onAction(ForgotPasswordUiAction.SignInClicked) },
        )
    }
}

@Composable
private fun ForgotPasswordSignInPrompt(
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("forgot_password_sign_in_prompt"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.forgot_password_remember_it),
            style = SnapBodySmallStyle,
            color = Slate700,
        )
        Spacer(modifier.width(5.dp))
        Text(
            text = stringResource(R.string.forgot_password_sign_in),
            style = SnapBodySmallBoldStyle,
            color = PrimaryColor,
            modifier = Modifier
                .clickable(onClick = onSignInClick)
                .testTag("forgot_password_sign_in_link"),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ForgotPasswordScreenPreview() {
    AppTheme {
        ForgotPasswordContent(
            uiState = ForgotPasswordUiState(),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ForgotPasswordScreenErrorPreview() {
    AppTheme {
        ForgotPasswordContent(
            uiState = ForgotPasswordUiState(
                email = "invalid",
                emailError = "Enter a valid email address",
                errorMessage = "Failed to send. Try again.",
            ),
            onAction = {},
        )
    }
}
