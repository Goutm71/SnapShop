package com.snapshop.app.wear.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.snapshop.app.wear.R
import com.snapshop.app.wear.phone.PhoneActionLauncher
import com.snapshop.app.wear.theme.WearBackground
import com.snapshop.app.wear.theme.WearOnSurfaceMuted
import com.snapshop.app.wear.theme.WearPrimary
import com.snapshop.app.wear.theme.WearPrimaryLight
import com.snapshop.app.wear.ui.WearPrimaryActionButton
import com.snapshop.app.wear.ui.WearRoundScreenPadding
import com.snapshop.app.wear.ui.WearScalingListDefaults
import com.snapshop.app.wear.ui.WearScrollToTopOnLaunch
import com.snapshop.app.wear.ui.WearSecondaryActionButton

@Composable
fun HomeScreen(
    phoneActionLauncher: PhoneActionLauncher,
    onNavigateToRecentSearches: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(phoneActionLauncher),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                HomeUiEvent.NavigateToRecentSearches -> onNavigateToRecentSearches()
            }
        }
    }

    val listState = rememberScalingLazyListState()
    WearScrollToTopOnLaunch(listState)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        WearBackground,
                        WearPrimary.copy(alpha = 0.18f),
                        WearBackground,
                    ),
                ),
            ),
    ) {
        ScreenScaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("wear_home_screen"),
            timeText = { TimeText() },
        ) {
            ScalingLazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                autoCentering = WearScalingListDefaults.autoCentering,
                scalingParams = WearScalingListDefaults.scalingParams,
                contentPadding = WearRoundScreenPadding,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_wear_logo),
                                contentDescription = null,
                                modifier = Modifier.size(44.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.wear_app_name),
                            style = MaterialTheme.typography.titleMedium,
                            color = WearPrimaryLight,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Text(
                            text = stringResource(R.string.wear_home_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = WearOnSurfaceMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                item {
                    WearPrimaryActionButton(
                        label = if (uiState.isOpeningPhone) {
                            stringResource(R.string.wear_opening_phone)
                        } else {
                            stringResource(R.string.wear_home_scan_on_phone)
                        },
                        iconRes = R.drawable.ic_wear_camera,
                        onClick = { viewModel.onAction(HomeUiAction.ScanOnPhoneClicked) },
                        enabled = !uiState.isOpeningPhone,
                        modifier = Modifier.testTag("wear_scan_on_phone_button"),
                    )
                }
                item {
                    WearSecondaryActionButton(
                        label = stringResource(R.string.wear_home_recent_searches),
                        iconRes = R.drawable.ic_wear_history,
                        onClick = { viewModel.onAction(HomeUiAction.RecentSearchesClicked) },
                        modifier = Modifier.testTag("wear_recent_searches_button"),
                    )
                }
                uiState.phoneActionMessage?.let { message ->
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFF8A8A).copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFF8A8A),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}
