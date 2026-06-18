package com.snapshop.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.SnapDividerTextStyle
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextPlaceholder

@Composable
fun AppDividerWithText(
    text: String,
    modifier: Modifier = Modifier,
    testTag: String = "app_divider_with_text",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(SnapSpacing.padding12 + SnapSpacing.lg)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SnapSpacing.lg),
    ) {
        HorizontalDivider(
            modifier = Modifier
                .weight(1f)
                .testTag("${testTag}_start"),
            thickness = SnapSpacing.borderWidth,
            color = MaterialTheme.colorScheme.outline,
        )

        Text(
            text = text,
            style = SnapDividerTextStyle,
            color = SnapTextPlaceholder,
            modifier = Modifier.testTag("${testTag}_label"),
        )

        HorizontalDivider(
            modifier = Modifier
                .weight(1f)
                .testTag("${testTag}_end"),
            thickness = SnapSpacing.borderWidth,
            color = MaterialTheme.colorScheme.outline,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppDividerWithTextPreview() {
    AppTheme {
        AppDividerWithText(
            text = "or",
            modifier = Modifier.padding(horizontal = SnapSpacing.xxxl),
        )
    }
}
