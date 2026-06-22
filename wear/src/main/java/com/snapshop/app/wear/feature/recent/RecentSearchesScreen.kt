package com.snapshop.app.wear.feature.recent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import com.snapshop.app.wear.R
import com.snapshop.app.wear.data.WearDataLayerRepository
import com.snapshop.app.wear.theme.WearBackground
import com.snapshop.app.wear.theme.WearPrimaryButton
import com.snapshop.app.wear.theme.WearSpacing
import com.snapshop.app.wear.ui.WearRecentEmptyState
import com.snapshop.app.wear.ui.WearRecentHeader
import com.snapshop.app.wear.ui.WearRecentSearchItem
import com.snapshop.app.wear.ui.WearRoundScreenPadding
import com.snapshop.app.wear.ui.WearScalingListDefaults
import com.snapshop.app.wear.ui.WearScrollScreenScaffold
import com.snapshop.app.wear.ui.WearScrollToTopOnLaunch
import com.snapshop.app.wear.util.formatWearSearchTimestamp

@Composable
fun RecentSearchesScreen(
    dataLayerRepository: WearDataLayerRepository,
    onNavigateToDetails: (String, String, Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecentSearchesViewModel = viewModel(
        factory = RecentSearchesViewModelFactory(dataLayerRepository),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberScalingLazyListState()
    val searches = uiState.searches
    WearScrollToTopOnLaunch(listState)

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is RecentSearchesUiEvent.NavigateToDetails -> {
                    onNavigateToDetails(event.searchId, event.title, event.timestamp)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        WearBackground,
                        WearPrimaryButton.copy(alpha = 0.12f),
                        WearBackground,
                    ),
                ),
            ),
    ) {
        WearScrollScreenScaffold(
            listState = listState,
            modifier = Modifier.testTag("wear_recent_searches_screen"),
        ) {
            ScalingLazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                autoCentering = WearScalingListDefaults.autoCentering,
                scalingParams = WearScalingListDefaults.scalingParams,
                contentPadding = WearRoundScreenPadding,
                verticalArrangement = Arrangement.spacedBy(WearSpacing.recentListSpacing),
            ) {
                item {
                    WearRecentHeader(
                        title = stringResource(R.string.wear_recent_title),
                        subtitle = if (searches.isNotEmpty()) {
                            stringResource(R.string.wear_recent_count, searches.size)
                        } else {
                            null
                        },
                    )
                }
                if (searches.isEmpty() && !uiState.isLoading) {
                    item {
                        WearRecentEmptyState(
                            message = stringResource(R.string.wear_recent_empty),
                        )
                    }
                } else {
                    items(
                        count = searches.size,
                        key = { index -> searches[index].id },
                    ) { index ->
                        val search = searches[index]
                        WearRecentSearchItem(
                            title = search.title,
                            subtitle = formatWearSearchTimestamp(search.timestamp),
                            onClick = { viewModel.onAction(RecentSearchesUiAction.SearchClicked(search)) },
                            modifier = Modifier.testTag("wear_recent_search_${search.id}"),
                        )
                    }
                }
            }
        }
    }
}
