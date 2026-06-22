package com.snapshop.app.feature.registration

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.layout.SnapContentContainer
import com.snapshop.app.core.ui.components.AppLoadingButton
import com.snapshop.app.core.ui.components.AppPasswordField
import com.snapshop.app.core.ui.components.AppSocialLoginButton
import com.snapshop.app.core.ui.components.AppTextField
import com.snapshop.app.core.ui.components.SocialProvider
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.PrimaryColor
import com.snapshop.app.core.ui.theme.SnapBodySmallBoldStyle
import com.snapshop.app.core.ui.theme.SnapBodySmallStyle
import com.snapshop.app.core.ui.theme.SnapDarkBackground
import com.snapshop.app.core.ui.theme.SnapDarkSurface
import com.snapshop.app.core.ui.theme.SnapHeadlineStyle
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapSplashGradientEnd
import com.snapshop.app.core.ui.theme.SnapSplashGradientStart

@Composable
fun RegistrationScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToOtpVerification: (email: String, mobileNumber: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegistrationViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                RegistrationUiEvent.NavigateToLogin -> onNavigateToLogin()
                is RegistrationUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is RegistrationUiEvent.NavigateToOtpVerification ->
                    onNavigateToOtpVerification(event.email, event.mobileNumber)
            }
        }
    }

    RegistrationContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun RegistrationContent(
    uiState: RegistrationUiState,
    onAction: (RegistrationUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDarkTheme = false
    val gradientColors = if (isDarkTheme) {
        listOf(SnapDarkBackground, SnapDarkSurface)
    } else {
        listOf(SnapSplashGradientStart, SnapSplashGradientEnd)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(colors = gradientColors),
            ),
    ) {
        SnapContentContainer(maxWidth = SnapSpacing.authContentMaxWidth) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .snapStatusBarPadding()
                    .snapNavigationBarPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SnapSpacing.xxxl)
                    .padding(top = SnapSpacing.xxxl, bottom = SnapSpacing.xxxl)
                    .testTag("registration_screen"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
        RegistrationHeader()

        Spacer(modifier = Modifier.height(SnapSpacing.registrationSectionGap))

        AppTextField(
            value = uiState.fullName,
            onValueChange = { onAction(RegistrationUiAction.FullNameChanged(it)) },
            label = stringResource(R.string.registration_full_name_label),
            placeholder = stringResource(R.string.registration_full_name_placeholder),
            isError = uiState.fullNameError != null,
            supportingText = uiState.fullNameError,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
            ),
            enabled = !uiState.isLoading,
            testTag = "registration_full_name_field",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.registrationFieldGap))


        AppTextField(
            value = uiState.mobileNumber,
            onValueChange = { onAction(RegistrationUiAction.MobileNumberChanged(it)) },
            label = stringResource(R.string.registration_mobile_label),
            placeholder = stringResource(R.string.registration_mobile_placeholder),
            isError = uiState.mobileNumberError != null,
            supportingText = uiState.mobileNumberError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
            ),
            enabled = !uiState.isLoading,
            testTag = "registration_mobile_field",
        )
        Spacer(modifier = Modifier.height(SnapSpacing.registrationFieldGap))

        AppTextField(
            value = uiState.email,
            onValueChange = { onAction(RegistrationUiAction.EmailChanged(it)) },
            label = stringResource(R.string.registration_email_label),
            placeholder = stringResource(R.string.registration_email_placeholder),
            isError = uiState.emailError != null,
            supportingText = uiState.emailError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            enabled = !uiState.isLoading,
            testTag = "registration_email_field",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.registrationFieldGap))

        AppPasswordField(
            value = uiState.password,
            onValueChange = { onAction(RegistrationUiAction.PasswordChanged(it)) },
            label = stringResource(R.string.registration_password_label),
            placeholder = stringResource(R.string.registration_password_placeholder),
            isError = uiState.passwordError != null,
            supportingText = uiState.passwordError,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(
                onDone = {
                    if (uiState.isCreateAccountEnabled) {
                        onAction(RegistrationUiAction.CreateAccountClicked)
                    }
                },
            ),
            enabled = !uiState.isLoading,
            testTag = "registration_password_field",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.registrationFieldGap))

        RegistrationTermsRow(
            accepted = uiState.termsAccepted,
            errorMessage = uiState.termsError,
            enabled = !uiState.isLoading,
            onAcceptedChange = { onAction(RegistrationUiAction.TermsAcceptedChanged(it)) },
        )

        Spacer(modifier = Modifier.height(SnapSpacing.registrationSectionGap))

        AppLoadingButton(
            text = stringResource(R.string.registration_create_account),
            onClick = { onAction(RegistrationUiAction.CreateAccountClicked) },
            isLoading = uiState.isLoading,
            enabled = uiState.isCreateAccountEnabled,
            testTag = "registration_create_account_button",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.registrationSectionGap))

        RegistrationLoginPrompt(
            onLoginClick = { onAction(RegistrationUiAction.LoginClicked) },
        )

        Spacer(modifier = Modifier.height(SnapSpacing.registrationSectionGap))

        Row(
            horizontalArrangement = Arrangement.spacedBy(SnapSpacing.loginSocialGap),
            modifier = Modifier.testTag("registration_social_buttons"),
        ) {
            AppSocialLoginButton(
                provider = SocialProvider.Google,
                onClick = { onAction(RegistrationUiAction.GoogleSignInClicked) },
                enabled = !uiState.isLoading,
                testTag = "registration_google_button",
            )
       /*     AppSocialLoginButton(
                provider = SocialProvider.Apple,
                onClick = { onAction(RegistrationUiAction.AppleSignInClicked) },
                enabled = !uiState.isLoading,
                testTag = "registration_apple_button",
            )*/
        }
            }
        }
    }
}

@Composable
private fun RegistrationHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_border),
            contentDescription = stringResource(R.string.registration_logo_content_description),
            modifier = Modifier
                .width(SnapSpacing.loginLogoWidth)
                .height(SnapSpacing.loginLogoHeight)
                .testTag("registration_logo"),
            contentScale = ContentScale.Fit,
        )

        Spacer(modifier = Modifier.height(SnapSpacing.registrationHeaderGap))

        Text(
            text = stringResource(R.string.registration_title),
            style = SnapHeadlineStyle,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("registration_title"),
        )
    }
}

@Composable
private fun RegistrationTermsRow(
    accepted: Boolean,
    errorMessage: String?,
    enabled: Boolean,
    onAcceptedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val termsDescription = stringResource(R.string.registration_terms_checkbox_description)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("registration_terms_row"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = accepted,
                onCheckedChange = onAcceptedChange,
                enabled = enabled,
                modifier = Modifier
                    .size(SnapSpacing.registrationTermsCheckboxSize)
                    .semantics {
                        contentDescription = termsDescription
                        role = Role.Checkbox
                    }
                    .testTag("registration_terms_checkbox"),
                colors = CheckboxDefaults.colors(
                    checkedColor = SnapPrimaryButton,
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                    uncheckedColor = MaterialTheme.colorScheme.outline,
                ),
            )

            Text(
                text = stringResource(R.string.registration_terms_label),
                style = SnapBodySmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = enabled) { onAcceptedChange(!accepted) }
                    .testTag("registration_terms_label"),
            )
        }

        errorMessage?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .padding(start = SnapSpacing.registrationTermsCheckboxSize + SnapSpacing.lg)
                    .testTag("registration_terms_error"),
            )
        }
    }
}

@Composable
private fun RegistrationLoginPrompt(
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.testTag("registration_login_prompt"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.registration_has_account),
            style = SnapBodySmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier.width(5.dp))
        Text(
            text = stringResource(R.string.registration_login),
            style = SnapBodySmallBoldStyle,
            color = PrimaryColor,
            modifier = Modifier
                .clickable(onClick = onLoginClick)
                .semantics { role = Role.Button }
                .testTag("registration_login_link"),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistrationScreenPreview() {
    AppTheme {
        RegistrationContent(
            uiState = RegistrationUiState(),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistrationScreenDarkPreview() {
    AppTheme(darkTheme = true) {
        RegistrationContent(
            uiState = RegistrationUiState(termsAccepted = true),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistrationScreenErrorPreview() {
    AppTheme {
        RegistrationContent(
            uiState = RegistrationUiState(
                fullName = "",
                email = "invalid",
                password = "short",
                termsAccepted = false,
                fullNameError = "Full name is required",
                emailError = "Please enter a valid email",
                passwordError = "Password must be at least 8 characters",
                termsError = "You must agree to Terms",
            ),
            onAction = {},
        )
    }
}
