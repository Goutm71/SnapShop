package com.snapshop.app.feature.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.layout.SnapContentContainer
import com.snapshop.app.core.ui.components.AppDividerWithText
import com.snapshop.app.core.ui.components.AppLoadingButton
import com.snapshop.app.core.ui.components.AppPasswordField
import com.snapshop.app.core.ui.components.AppSocialLoginButton
import com.snapshop.app.core.ui.components.AppEmailOrMobileField
import com.snapshop.app.core.ui.components.SocialProvider
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.PrimaryColor
import com.snapshop.app.core.ui.theme.SnapBodySmallBoldStyle
import com.snapshop.app.core.ui.theme.SnapBodySmallStyle
import com.snapshop.app.core.ui.theme.SnapHeadlineStyle
import com.snapshop.app.core.ui.theme.SnapLinkStyle
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapSubtitleStyle
import com.snapshop.app.core.ui.theme.SnapTextLink
import com.snapshop.app.core.ui.theme.Slate700

@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                LoginUiEvent.NavigateToHome -> onNavigateToHome()
                LoginUiEvent.NavigateToForgotPassword -> onNavigateToForgotPassword()
                LoginUiEvent.NavigateToRegister -> onNavigateToRegister()
                is LoginUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LoginContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onAction: (LoginUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    SnapContentContainer(
        modifier = modifier,
        maxWidth = SnapSpacing.authContentMaxWidth,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .snapStatusBarPadding()
                .snapNavigationBarPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SnapSpacing.xxxl)
                .padding(top = SnapSpacing.xxxl, bottom = SnapSpacing.xxxl)
                .testTag("login_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        LoginHeader()

        Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

        AppEmailOrMobileField(
            value = uiState.email,
            onValueChange = { onAction(LoginUiAction.EmailChanged(it)) },
            label = stringResource(R.string.login_email_label),
            placeholder = stringResource(R.string.login_email_placeholder),
            isError = uiState.emailError != null,
            supportingText = uiState.emailError,
            imeAction = ImeAction.Next,
            testTag = "login_email_field",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.loginFieldGap))

        AppPasswordField(
            value = uiState.password,
            onValueChange = { onAction(LoginUiAction.PasswordChanged(it)) },
            label = stringResource(R.string.login_password_label),
            placeholder = stringResource(R.string.login_password_placeholder),
            isError = uiState.passwordError != null,
            supportingText = uiState.passwordError,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(
                onDone = { onAction(LoginUiAction.SignInClicked) },
            ),
            testTag = "login_password_field",
        )

        Text(
            text = stringResource(R.string.login_forgot_password),
            style = SnapLinkStyle,
            color = SnapTextLink,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAction(LoginUiAction.ForgotPasswordClicked) }
                .padding(top = SnapSpacing.lg)
                .testTag("login_forgot_password"),
            textAlign = TextAlign.End,
        )

        Spacer(modifier = Modifier.height(SnapSpacing.loginSectionGap))

        AppLoadingButton(
            text = stringResource(R.string.login_sign_in),
            onClick = { onAction(LoginUiAction.SignInClicked) },
            isLoading = uiState.isLoading,
            testTag = "login_sign_in_button",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.loginSectionGap))

        LoginSignUpPrompt(onSignUpClick = { onAction(LoginUiAction.SignUpClicked) })

        Spacer(modifier = Modifier.height(SnapSpacing.loginSectionGap))

        AppDividerWithText(
            text = stringResource(R.string.login_divider_or),
            testTag = "login_divider",
        )

        Spacer(modifier = Modifier.height(SnapSpacing.loginSectionGap))

        Row(
            horizontalArrangement = Arrangement.spacedBy(SnapSpacing.loginSocialGap),
            modifier = Modifier.testTag("login_social_buttons"),
        ) {
            AppSocialLoginButton(
                provider = SocialProvider.Google,
                onClick = { onAction(LoginUiAction.GoogleSignInClicked) },
                enabled = !uiState.isLoading,
                testTag = "login_google_button",
            )
      /*      AppSocialLoginButton(
                provider = SocialProvider.Apple,
                onClick = { onAction(LoginUiAction.AppleSignInClicked) },
                enabled = !uiState.isLoading,
                testTag = "login_apple_button",
            )*/
        }
        }
    }
}

@Composable
private fun LoginHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = R.drawable.splash_logo),
            contentDescription = stringResource(R.string.login_logo_content_description),
            modifier = Modifier
                .width(SnapSpacing.loginLogoWidth)
                .height(SnapSpacing.loginLogoHeight)
                .testTag("login_logo"),
            contentScale = ContentScale.Fit,
        )

        Spacer(modifier = Modifier.height(SnapSpacing.loginSectionGap))

        Text(
            text = stringResource(R.string.login_welcome_back),
            style = SnapHeadlineStyle,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.testTag("login_title"),
        )

        Spacer(modifier = Modifier.height(SnapSpacing.lg))

        Text(
            text = stringResource(R.string.login_subtitle),
            style = SnapSubtitleStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("login_subtitle"),
        )
    }
}

@Composable
private fun LoginSignUpPrompt(
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.testTag("login_sign_up_prompt"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.login_no_account),
            style = SnapBodySmallStyle,
            color = Slate700,
        )
        Spacer(modifier.width(5.dp))
        Text(
            text = stringResource(R.string.login_sign_up),
            style = SnapBodySmallBoldStyle,
            color = PrimaryColor,
            modifier = Modifier
                .clickable(onClick = onSignUpClick)
                .testTag("login_sign_up_link"),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    AppTheme {
        LoginContent(
            uiState = LoginUiState(),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPhonePreview() {
    AppTheme {
        LoginContent(
            uiState = LoginUiState(
                email = "9845632018",
                password = "password123",
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenErrorPreview() {
    AppTheme {
        LoginContent(
            uiState = LoginUiState(
                email = "invalid",
                password = "short",
                emailError = "Enter a valid email address",
                passwordError = "Password must be at least 8 characters",
            ),
            onAction = {},
        )
    }
}
