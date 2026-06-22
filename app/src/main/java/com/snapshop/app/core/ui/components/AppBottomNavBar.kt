package com.snapshop.app.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.snapshop.app.core.navigation.BottomNavItem
import com.snapshop.app.core.navigation.NavTimingTracker
import com.snapshop.app.core.navigation.routeKey
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.GrayModern500
import com.snapshop.app.core.ui.theme.SnapBottomNavLabelStyle
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapSpacing

@Composable
fun AppBottomNavBar(
    items: List<BottomNavItem>,
    selectedItem: BottomNavItem,
    onItemSelected: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val systemBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val isSmallScreen = screenHeight < 680.dp
    val extraBottomPadding = if (systemBottomPadding < 24.dp) {
        if (isSmallScreen) 12.dp else 16.dp
    } else {
        if (isSmallScreen) 6.dp else 8.dp
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SnapSpacing.bottomNavHorizontalPadding)
            .padding(top = SnapSpacing.bottomNavTopPadding)
            .padding(bottom = extraBottomPadding)
            .testTag("bottom_nav_bar"),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(SnapSpacing.bottomNavHeight)
                .shadow(
                    elevation = SnapSpacing.bottomNavShadowElevation,
                    shape = RoundedCornerShape(SnapSpacing.bottomNavCornerRadius),
                    spotColor = Color.Black.copy(alpha = 0.12f),
                    ambientColor = Color.Black.copy(alpha = 0.12f),
                )
                .clip(RoundedCornerShape(SnapSpacing.bottomNavCornerRadius))
                .background(BaseWhite)
                .padding(horizontal = SnapSpacing.bottomNavInnerPadding),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                AppBottomNavBarItem(
                    item = item,
                    selected = item == selectedItem,
                    onClick = {
                        NavTimingTracker.navigationClick(
                            source = "BottomNavBar",
                            target = item.routeKey(),
                        )
                        onItemSelected(item)
                    },
                )
            }
        }
    }
}

@Composable
private fun AppBottomNavBarItem(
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
            .padding(
                horizontal = SnapSpacing.bottomNavItemHorizontalPadding,
                vertical = SnapSpacing.bottomNavItemVerticalPadding,
            )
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

@Preview(showBackground = true)
@Composable
private fun AppBottomNavBarPreview() {
    AppTheme {
        AppBottomNavBar(
            items = BottomNavItem.items,
            selectedItem = BottomNavItem.HomeTab,
            onItemSelected = {},
        )
    }
}
