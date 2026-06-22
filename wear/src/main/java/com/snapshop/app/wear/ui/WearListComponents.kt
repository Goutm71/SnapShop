package com.snapshop.app.wear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumnDefaults
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.snapshop.app.wear.R
import com.snapshop.app.wear.theme.WearOnSurface
import com.snapshop.app.wear.theme.WearOnSurfaceMuted
import com.snapshop.app.wear.theme.WearPrimaryButton
import com.snapshop.app.wear.theme.WearSpacing
import com.snapshop.app.wear.theme.WearSurfaceVariant
import com.snapshop.app.wear.theme.WearTextLink

/** Extra inset so list content stays inside the round watch face. */
val WearRoundScreenPadding = PaddingValues(
    start = 16.dp,
    end = 16.dp,
    top = 28.dp,
    bottom = 40.dp,
)

/** Top-aligned lists: disable viewport auto-centering so content starts below TimeText. */
object WearScalingListDefaults {
    val autoCentering = null

    val scalingParams = ScalingLazyColumnDefaults.scalingParams(
        edgeScale = 0.68f,
        edgeAlpha = 0.85f,
    )
}

@Composable
fun WearScrollToTopOnLaunch(listState: ScalingLazyListState) {
    LaunchedEffect(listState) {
        listState.scrollToItem(index = 0)
    }
}

@Composable
fun WearScrollScreenScaffold(
    listState: ScalingLazyListState,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    content: @Composable () -> Unit,
) {
    ScreenScaffold(
        modifier = modifier
            .fillMaxSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        scrollState = listState,
        timeText = { TimeText() },
    ) {
        content()
    }
}

@Composable
fun WearProductListItem(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WearCompactButton(
        onClick = onClick,
        modifier = modifier,
        variant = WearButtonVariant.List,
    ) {
        WearProductIconBadge(
            iconSize = WearSpacing.listIconSize,
            containerSize = WearSpacing.listIconBadgeSize,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = WearOnSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = WearOnSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun WearRecentHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = WearTextLink,
            textAlign = TextAlign.Center,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = WearOnSurfaceMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun WearRecentSearchItem(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WearSpacing.recentItemCornerRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = WearSpacing.recentItemMinHeight)
            .clip(shape)
            .background(WearSurfaceVariant.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(
                horizontal = WearSpacing.recentItemHorizontalPadding,
                vertical = WearSpacing.recentItemVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WearProductIconBadge(
            iconSize = WearSpacing.recentIconSize,
            containerSize = WearSpacing.recentIconBadgeSize,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = WearOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = WearTextLink.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            painter = painterResource(R.drawable.ic_wear_chevron),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = WearOnSurfaceMuted,
        )
    }
}

@Composable
fun WearRecentEmptyState(
    message: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WearSpacing.recentItemCornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WearPrimaryButton.copy(alpha = 0.1f))
            .padding(horizontal = 14.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WearProductIconBadge(
            iconSize = WearSpacing.listIconSize,
            containerSize = WearSpacing.listIconBadgeSize,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = WearOnSurfaceMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun WearProductIconBadge(
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = WearSpacing.listIconSize,
    containerSize: androidx.compose.ui.unit.Dp = WearSpacing.listIconBadgeSize,
) {
    Box(
        modifier = modifier
            .size(containerSize)
            .clip(RoundedCornerShape(8.dp))
            .background(WearPrimaryButton.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_wear_product),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = WearTextLink,
        )
    }
}

@Composable
fun WearProductDetailHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WearPrimaryButton.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        WearProductIconBadge(
            iconSize = 18.dp,
            containerSize = 36.dp,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = WearOnSurfaceMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
