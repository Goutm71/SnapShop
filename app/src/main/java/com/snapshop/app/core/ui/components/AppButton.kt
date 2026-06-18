package com.snapshop.app.core.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.SnapButtonTextStyle
import com.snapshop.app.core.ui.theme.SnapShapeButton
import com.snapshop.app.core.ui.theme.SnapSpacing

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "app_button",
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(SnapSpacing.buttonHeight)
            .defaultMinSize(minHeight = SnapSpacing.buttonHeight)
            .testTag(testTag),
        enabled = enabled,
        shape = SnapShapeButton,
        contentPadding = PaddingValues(
            horizontal = SnapSpacing.xxxl,
            vertical = SnapSpacing.padding12,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.38f),
        ),
    ) {
        Text(
            text = text,
            style = SnapButtonTextStyle,
            color = MaterialTheme.colorScheme.onPrimary,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppButtonPreview() {
    AppTheme {
        AppButton(
            text = "Sign In",
            onClick = {},
        )
    }
}
