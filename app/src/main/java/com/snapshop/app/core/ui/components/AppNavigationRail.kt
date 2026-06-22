package com.snapshop.app.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.snapshop.app.core.navigation.BottomNavItem
import com.snapshop.app.core.navigation.NavTimingTracker
import com.snapshop.app.core.navigation.routeKey
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.GrayModern500
import com.snapshop.app.core.ui.theme.SnapBottomNavLabelStyle
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapSpacing

@Composable
fun AppNavigationRail(
    items: List<BottomNavItem>,
    selectedItem: BottomNavItem,
    onItemSelected: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(SnapSpacing.navigationRailWidth)
            .fillMaxHeight()
            .snapStatusBarPadding()
            .background(BaseWhite)
            .padding(vertical = SnapSpacing.xxxl)
            .testTag("navigation_rail"),
        verticalArrangement = Arrangement.spacedBy(SnapSpacing.navigationRailItemGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items.forEach { item ->
            AppNavigationRailItem(
                item = item,
                selected = item == selectedItem,
                onClick = {
                    NavTimingTracker.navigationClick(
                        source = "NavigationRail",
                        target = item.routeKey(),
                    )
                    onItemSelected(item)
                },
            )
        }
    }
}

@Composable
private fun AppNavigationRailItem(
    item: BottomNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (selected) SnapPrimaryButton else GrayModern500

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(SnapSpacing.lg))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(SnapSpacing.navigationRailItemPadding)
            .testTag(item.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SnapSpacing.bottomNavItemGap),
    ) {
        Image(
            painter = painterResource(id = item.iconRes),
            contentDescription = item.label,
            modifier = Modifier.size(SnapSpacing.bottomNavIconSize),
            colorFilter = ColorFilter.tint(contentColor),
            alpha = if (selected) 1f else 0.85f,
        )
        Text(
            text = item.label,
            style = SnapBottomNavLabelStyle,
            color = contentColor,
        )
    }
}

@Preview(showBackground = true, widthDp = 88, heightDp = 400)
@Composable
private fun AppNavigationRailPreview() {
    AppTheme {
        AppNavigationRail(
            items = BottomNavItem.items,
            selectedItem = BottomNavItem.HomeTab,
            onItemSelected = {},
        )
    }
}
