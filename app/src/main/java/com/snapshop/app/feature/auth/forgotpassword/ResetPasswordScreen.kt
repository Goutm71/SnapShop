package com.snapshop.app.feature.auth.forgotpassword

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.ui.components.AppLoadingButton
import com.snapshop.app.core.ui.components.AppPasswordField
import com.snapshop.app.core.ui.components.AuthFlowScaffold
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.SnapAuthDescriptionStyle
import com.snapshop.app.core.ui.theme.SnapAuthTitleStyle
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary

@Composable
fun ResetPasswordScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResetPasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ResetPasswordUiEvent.NavigateToLogin -> onNavigateToLogin()
                ResetPasswordUiEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    ResetPasswordContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                ResetPasswordUiAction.BackClicked -> onNavigateBack()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun ResetPasswordContent(
    uiState: ResetPasswordUiState,
    onAction: (ResetPasswordUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthFlowScaffold(
        onBackClick = { onAction(ResetPasswordUiAction.BackClicked) },
        modifier = modifier,
        testTag = "reset_password_screen",
    ) {
        Text(
            text = stringResource(R.string.reset_password_title),
            style = SnapAuthTitleStyle,
            color = SnapTextPrimary,
            modifier = Modifier.testTag("reset_password_title"),
        )

        Spacer(modifier = Modifier.height(SnapSpacing.authTitleDescriptionGap))

        Text(
            text = stringResource(R.string.reset_password_description),
            style = SnapAuthDescriptionStyle,
            color = SnapTextSecondary,
            modifier = Modifier.testTag("reset_password_description"),
        )

        Spacer(modifier = Modifier.height(SnapSpacing.authFieldGap))

        AppPasswordField(
            value = uiState.newPassword,
            onValueChange = { onAction(ResetPasswordUiAction.NewPasswordChanged(it)) },
            label = stringResource(R.string.reset_password_new_label),
            placeholder = stringResource(R.string.reset_password_new_placeholder),
            isError = uiState.newPasswordError != null,
            supportingText = uiState.newPasswordError,
            imeAction = ImeAction.Next,
            testTag = "reset_password_new_field",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.loginFieldGap))

        AppPasswordField(
            value = uiState.confirmPassword,
            onValueChange = { onAction(ResetPasswordUiAction.ConfirmPasswordChanged(it)) },
            label = stringResource(R.string.reset_password_confirm_label),
            placeholder = stringResource(R.string.reset_password_confirm_placeholder),
            isError = uiState.confirmPasswordError != null,
            supportingText = uiState.confirmPasswordError,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(
                onDone = { onAction(ResetPasswordUiAction.SaveClicked) },
            ),
            testTag = "reset_password_confirm_field",
        )

        uiState.errorMessage?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SnapSpacing.lg)
                    .testTag("reset_password_error_message"),
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(SnapSpacing.authSectionGap))

        AppLoadingButton(
            text = stringResource(R.string.reset_password_save),
            onClick = { onAction(ResetPasswordUiAction.SaveClicked) },
            isLoading = uiState.isLoading,
            testTag = "reset_password_save_button",
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResetPasswordScreenPreview() {
    AppTheme {
        ResetPasswordContent(
            uiState = ResetPasswordUiState(),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResetPasswordScreenErrorPreview() {
    AppTheme {
        ResetPasswordContent(
            uiState = ResetPasswordUiState(
                newPassword = "short",
                confirmPassword = "different",
                newPasswordError = "Password must be at least 8 characters",
                confirmPasswordError = "Passwords do not match",
            ),
            onAction = {},
        )
    }
}
