package com.snapshop.app.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.snapshop.app.R
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.SnapShapeSocial
import com.snapshop.app.core.ui.theme.SnapSpacing

enum class SocialProvider {
    Google,
    Apple,
}

@Composable
fun AppSocialLoginButton(
    provider: SocialProvider,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "app_social_login_button",
) {
    val iconRes = when (provider) {
        SocialProvider.Google -> R.drawable.ic_google_logo
        SocialProvider.Apple -> R.drawable.ic_apple_logo
    }

    Box(
        modifier = modifier
            .size(SnapSpacing.socialButtonSize)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = SnapShapeSocial,
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = when (provider) {
                SocialProvider.Google -> "Sign in with Google"
                SocialProvider.Apple -> "Sign in with Apple"
            },
            modifier = Modifier
                .padding(SnapSpacing.socialIconPadding)
                .size(SnapSpacing.socialIconSize)
                .testTag("${testTag}_icon"),
            contentScale = ContentScale.Fit,
            colorFilter = if (provider == SocialProvider.Apple) {
                ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
            } else {
                null
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppSocialLoginButtonPreview() {
    AppTheme {
        AppSocialLoginButton(
            provider = SocialProvider.Google,
            onClick = {},
        )
    }
}
