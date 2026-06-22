package com.snapshop.app.wear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.snapshop.app.wear.theme.WearBorder
import com.snapshop.app.wear.theme.WearPrimaryButton
import com.snapshop.app.wear.theme.WearSecondarySurface
import com.snapshop.app.wear.theme.WearSpacing

enum class WearButtonVariant {
    Primary,
    Secondary,
    List,
}

@Composable
fun WearCompactButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: WearButtonVariant = WearButtonVariant.Primary,
    enabled: Boolean = true,
    allowMultiline: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val shape = RoundedCornerShape(WearSpacing.buttonCornerRadius)
    val minHeight = when (variant) {
        WearButtonVariant.List -> WearSpacing.listItemHeight
        WearButtonVariant.Secondary -> WearSpacing.buttonHeightCompact
        WearButtonVariant.Primary -> if (allowMultiline) {
            WearSpacing.buttonHeightMultiline
        } else {
            WearSpacing.buttonHeight
        }
    }

    val backgroundColor: Color
    val borderColor: Color
    val disabledAlpha: Float

    when (variant) {
        WearButtonVariant.Primary -> {
            backgroundColor = WearPrimaryButton
            borderColor = Color.Transparent
            disabledAlpha = 0.45f
        }
        WearButtonVariant.Secondary -> {
            backgroundColor = WearSecondarySurface.copy(alpha = 0.14f)
            borderColor = WearBorder.copy(alpha = 0.5f)
            disabledAlpha = 0.35f
        }
        WearButtonVariant.List -> {
            backgroundColor = WearPrimaryButton.copy(alpha = 0.1f)
            borderColor = WearBorder.copy(alpha = 0.28f)
            disabledAlpha = 0.35f
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (allowMultiline) {
                    Modifier.defaultMinSize(minHeight = minHeight)
                } else {
                    Modifier.height(minHeight)
                },
            )
            .clip(shape)
            .background(backgroundColor.copy(alpha = if (enabled) backgroundColor.alpha else disabledAlpha))
            .then(
                if (borderColor.alpha > 0f) {
                    Modifier.border(width = 1.dp, color = borderColor, shape = shape)
                } else {
                    Modifier
                },
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(
                horizontal = WearSpacing.buttonHorizontalPadding,
                vertical = if (allowMultiline) 6.dp else 0.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (allowMultiline) {
            Arrangement.spacedBy(8.dp)
        } else {
            Arrangement.Center
        },
        content = content,
    )
}
