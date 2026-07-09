package com.snapshop.app.feature.snaps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.core.navigation.LocalMainTabVisible
import com.snapshop.app.core.ui.components.SnapAsyncImage
import com.snapshop.app.core.ui.components.SnapImageDisplaySize
import com.snapshop.app.core.model.Snap
import com.snapshop.app.core.ui.components.ErrorMessage
import com.snapshop.app.core.ui.components.LoadingIndicator
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.Fraunces
import com.snapshop.app.core.ui.theme.Inter
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapBorder
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapTextPlaceholder
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary
import com.snapshop.app.core.ui.layout.SnapContentContainer
import com.snapshop.app.core.ui.layout.rememberSnapGridColumnCount
import com.snapshop.app.core.ui.theme.SnapSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnapsScreen(
    modifier: Modifier = Modifier,
    viewModel: SnapsViewModel = hiltViewModel(),
    onNavigateToSnapDetails: (String) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tabVisible = LocalMainTabVisible.current

    val onAction = remember(viewModel) { viewModel::onAction }

    LaunchedEffect(tabVisible) {
        if (tabVisible) {
            viewModel.loadHistory(force = true)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is SnapsUiEvent.NavigateToSnapDetails -> onNavigateToSnapDetails(event.snapId)
            }
        }
    }

    val gridColumnCount = rememberSnapGridColumnCount()

    SnapContentContainer(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .testTag("snaps_screen")
        ) {
        HeaderSection(totalCount = uiState.snaps.size)

        SearchSection(
            query = uiState.searchQuery,
            onAction = onAction,
        )

        val errorMessage = uiState.errorMessage
        when {
            uiState.isLoading -> LoadingIndicator()

            errorMessage != null ->
                ErrorMessage(errorMessage)

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumnCount),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = SnapSpacing.xxxl,
                        end = SnapSpacing.xxxl,
                        bottom = SnapSpacing.xxxl,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(SnapSpacing.xxxl),
                    verticalArrangement = Arrangement.spacedBy(SnapSpacing.xxxl),
                ) {
                    items(
                        items = uiState.snaps,
                        key = { it.id },
                        contentType = { "snap_card" },
                    ) { snap ->
                        SnapGridItem(
                            snap = snap,
                            onAction = onAction,
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun HeaderSection(totalCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 24.dp,
                end = 24.dp,
                top = 40.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Snaps",
            style = TextStyle(
                fontFamily = Fraunces,
                fontWeight = FontWeight.SemiBold,
                fontSize = 28.sp,
                color = SnapTextPrimary
            )
        )

        Text(
            text = totalCount.toString(),
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp,
                color = SnapTextSecondary
            )
        )
    }
}

@Composable
private fun SearchSection(
    query: String,
    onAction: (SnapsUiAction) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = { onAction(SnapsUiAction.SearchQueryChanged(it)) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 16.dp
            )
            .testTag("snaps_search_textfield"),
        placeholder = {
            Text(
                "Search...",
                style = TextStyle(
                    fontFamily = PlusJakartaSans,
                    color = SnapTextPlaceholder,
                    fontSize = 16.sp
                )
            )
        },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = SnapTextSecondary
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = BaseWhite,
            unfocusedContainerColor = BaseWhite,
            focusedBorderColor = SnapPrimaryButton,
            unfocusedBorderColor = SnapBorder,
            focusedTextColor = SnapTextPrimary,
            unfocusedTextColor = SnapTextPrimary
        ),
        shape = RoundedCornerShape(14.dp),
        singleLine = true
    )
}

@Composable
private fun SnapGridItem(
    snap: Snap,
    onAction: (SnapsUiAction) -> Unit,
) {
    val onClick = remember(snap.id, onAction) {
        { onAction(SnapsUiAction.SnapClicked(snap.id)) }
    }
    SnapProductCard(
        snap = snap,
        onClick = onClick,
    )
}

@Composable
private fun SnapProductCard(
    snap: Snap,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("snap_card_${snap.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(SnapSpacing.snapsCardImageRadius))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (snap.imageUrl.isNotBlank()) {
                SnapAsyncImage(
                    model = snap.imageUrl,
                    contentDescription = null,
                    displaySize = SnapImageDisplaySize.Thumbnail,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }

        Spacer(modifier = Modifier.height(SnapSpacing.snapsCardImageToTitleGap))

        Text(
            text = snap.title,
            modifier = Modifier.height(SnapSpacing.snapsCardTitleHeight),
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                color = SnapTextPrimary,
                lineHeight = 18.sp,
            ),
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(SnapSpacing.snapsCardTitleToFooterGap))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(SnapSpacing.snapsCardFooterHeight),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (snap.price.isNotBlank()) {
                val displayPrice = if (snap.price.startsWith("$") || snap.price.startsWith("₹")) {
                    snap.price
                } else {
                    "$${snap.price}"
                }
                Text(
                    text = displayPrice,
                    modifier = Modifier.weight(1f),
                    style = TextStyle(
                        fontFamily = Fraunces,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = SnapTextPrimary,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (snap.brand.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(SnapSpacing.borderWidth, SnapBorder),
                ) {
                    Text(
                        text = snap.brand,
                        modifier = Modifier.padding(
                            horizontal = SnapSpacing.padding12,
                            vertical = SnapSpacing.lg,
                        ),
                        style = TextStyle(
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = SnapTextSecondary,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SnapsScreenPreview() {
    AppTheme {
        Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF5FF))) {
            HeaderSection(totalCount = 4)
            SearchSection(query = "", onAction = {})
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(SnapSpacing.xxxl),
                horizontalArrangement = Arrangement.spacedBy(SnapSpacing.xxxl),
                verticalArrangement = Arrangement.spacedBy(SnapSpacing.xxxl),
            ) {
                items(
                    listOf(
                        Snap("1", "https://picsum.photos/200", "YUNKAI 925 Sterling Silver Blue Diamond Ear Necklace", "$50", "Amazon"),
                        Snap("2", "https://picsum.photos/200", "1222 White Running Sneakers", "$89", "Nike")
                    )
                ) {
                    SnapProductCard(snap = it, onClick = {})
                }
            }
        }
    }
}