package com.snapshop.app.wear.feature.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.snapshop.app.wear.R
import com.snapshop.app.wear.phone.PhoneActionLauncher
import com.snapshop.app.wear.theme.WearBackground
import com.snapshop.app.wear.theme.WearPrimary
import com.snapshop.app.wear.ui.WearPrimaryActionButton
import com.snapshop.app.wear.ui.WearProductDetailHeader
import com.snapshop.app.wear.ui.WearRoundScreenPadding
import com.snapshop.app.wear.ui.WearScalingListDefaults
import com.snapshop.app.wear.ui.WearScrollScreenScaffold
import com.snapshop.app.wear.ui.WearScrollToTopOnLaunch
import java.text.DateFormat
import java.util.Date

@Composable
fun SearchDetailsScreen(
    searchId: String,
    title: String,
    timestamp: Long,
    phoneActionLauncher: PhoneActionLauncher,
    modifier: Modifier = Modifier,
    viewModel: SearchDetailsViewModel = viewModel(
        factory = SearchDetailsViewModelFactory(
            searchId = searchId,
            title = title,
            timestamp = timestamp,
            phoneActionLauncher = phoneActionLauncher,
        ),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberScalingLazyListState()
    WearScrollToTopOnLaunch(listState)
    val formattedTime = if (timestamp > 0L) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(timestamp))
    } else {
        ""
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        WearBackground,
                        WearPrimary.copy(alpha = 0.14f),
                        WearBackground,
                    ),
                ),
            ),
    ) {
        WearScrollScreenScaffold(
            listState = listState,
            modifier = Modifier.testTag("wear_search_details_screen"),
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
                    WearProductDetailHeader(
                        title = uiState.title,
                        subtitle = formattedTime.takeIf { it.isNotBlank() },
                        modifier = Modifier.testTag("wear_search_details_header"),
                    )
                }
                item {
                    WearPrimaryActionButton(
                        label = if (uiState.isOpeningPhone) {
                            stringResource(R.string.wear_opening_phone)
                        } else {
                            stringResource(R.string.wear_details_continue_on_phone)
                        },
                        iconRes = R.drawable.ic_wear_phone,
                        onClick = { viewModel.onAction(SearchDetailsUiAction.ContinueOnPhoneClicked) },
                        enabled = !uiState.isOpeningPhone,
                        maxLines = 2,
                        modifier = Modifier.testTag("wear_continue_on_phone_button"),
                    )
                }
                uiState.phoneActionMessage?.let { message ->
                    item {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFF8A8A),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFF8A8A).copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
