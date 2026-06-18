package com.snapshop.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.GrayModern950
import com.snapshop.app.core.ui.theme.SegmentControlBackground
import com.snapshop.app.core.ui.theme.SnapSegmentSelectedStyle
import com.snapshop.app.core.ui.theme.SnapSegmentUnselectedStyle
import com.snapshop.app.core.ui.theme.SnapSpacing

@Composable
fun <T> AppSegmentedControl(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    optionLabel: (T) -> String,
    modifier: Modifier = Modifier,
    testTag: String = "app_segmented_control",
) {
    Row(
        modifier = modifier
            .width(SnapSpacing.segmentControlWidth)
            .height(SnapSpacing.segmentControlHeight)
            .clip(RoundedCornerShape(SnapSpacing.segmentControlCornerRadius))
            .background(SegmentControlBackground)
            .padding(SnapSpacing.segmentControlContainerPadding)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEach { option ->
            SegmentOptionItem(
                label = optionLabel(option),
                isSelected = option == selectedOption,
                onClick = { onOptionSelected(option) },
                testTag = "${testTag}_${optionLabel(option).lowercase()}",
            )
        }
    }
}

@Composable
private fun RowScope.SegmentOptionItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(SnapSpacing.segmentControlItemRadius))
            .background(if (isSelected) BaseWhite else SegmentControlBackground)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .semantics {
                role = Role.Tab
                selected = isSelected
            }
            .padding(
                horizontal = SnapSpacing.segmentControlItemHorizontalPadding,
                vertical = SnapSpacing.segmentControlItemVerticalPadding,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (isSelected) SnapSegmentSelectedStyle else SnapSegmentUnselectedStyle,
            color = GrayModern950,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppSegmentedControlPreview() {
    AppTheme {
        AppSegmentedControl(
            options = listOf("Local", "Worldwide"),
            selectedOption = "Worldwide",
            onOptionSelected = {},
            optionLabel = { it },
        )
    }
}
