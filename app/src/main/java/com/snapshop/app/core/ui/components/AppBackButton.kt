package com.snapshop.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.snapshop.app.R
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.SnapBorder
import com.snapshop.app.core.ui.theme.SnapLinkStyle
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextSecondary

@Composable
fun AppBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "app_back_button",
) {
    val backLabel = stringResource(R.string.common_back)
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .height(SnapSpacing.authBackButtonHeight)
            .semantics { contentDescription = backLabel }
            .testTag(testTag),
        enabled = enabled,
        shape = RoundedCornerShape(percent = 50),
        border = BorderStroke(
            width = SnapSpacing.borderWidth,
            color = SnapBorder,
        ),
        contentPadding = PaddingValues(
            start = SnapSpacing.authBackButtonHorizontalPadding,
            end = SnapSpacing.padding12,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = SnapTextSecondary,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
            disabledContentColor = SnapTextSecondary.copy(alpha = 0.38f),
        ),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = SnapTextSecondary,
        )
        Text(
            text = backLabel,
            style = SnapLinkStyle,
            color = SnapTextSecondary,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppBackButtonPreview() {
    AppTheme {
        AppBackButton(onClick = {})
    }
}
