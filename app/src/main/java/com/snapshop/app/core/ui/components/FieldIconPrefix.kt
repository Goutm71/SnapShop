package com.snapshop.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.SnapSpacing

@Composable
fun FieldIconPrefix(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    testTag: String = "field_icon_prefix",
) {
    Row(
        modifier = modifier.testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(SnapSpacing.textFieldTrailingIconSize),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(SnapSpacing.lg))
        Box(
            modifier = Modifier
                .width(SnapSpacing.borderWidth)
                .height(SnapSpacing.padding12)
                .background(MaterialTheme.colorScheme.outline),
        )
        Spacer(modifier = Modifier.width(SnapSpacing.lg))
    }
}

@Preview(showBackground = true)
@Composable
private fun FieldIconPrefixPreview() {
    AppTheme {
        FieldIconPrefix(icon = Icons.Outlined.Person)
    }
}
