package com.snapshop.app.wear.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.snapshop.app.wear.theme.WearOnPrimaryButton
import com.snapshop.app.wear.theme.WearSpacing
import com.snapshop.app.wear.theme.WearTextLink

@Composable
fun WearPrimaryActionButton(
    label: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxLines: Int = 1,
) {
    WearCompactButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        variant = WearButtonVariant.Primary,
        allowMultiline = maxLines > 1,
    ) {
        WearActionButtonContent(
            label = label,
            iconRes = iconRes,
            iconTint = WearOnPrimaryButton,
            labelColor = WearOnPrimaryButton,
            maxLines = maxLines,
        )
    }
}

@Composable
fun WearSecondaryActionButton(
    label: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxLines: Int = 1,
) {
    WearCompactButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        variant = WearButtonVariant.Secondary,
        allowMultiline = maxLines > 1,
    ) {
        WearActionButtonContent(
            label = label,
            iconRes = iconRes,
            iconTint = WearTextLink,
            labelColor = WearTextLink,
            maxLines = maxLines,
        )
    }
}

@Composable
private fun RowScope.WearActionButtonContent(
    label: String,
    @DrawableRes iconRes: Int,
    iconTint: Color,
    labelColor: Color,
    maxLines: Int,
) {
    if (maxLines > 1) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(WearSpacing.buttonIconSize),
            tint = iconTint,
        )
        Text(
            text = label,
            color = labelColor,
            style = MaterialTheme.typography.labelMedium,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(WearSpacing.buttonIconSize),
                tint = iconTint,
            )
            Text(
                text = label,
                color = labelColor,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}
