package com.snapshop.app.feature.snaps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
            viewModel.loadHistory()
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
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(gridColumnCount),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 20.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalItemSpacing = 20.dp,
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
        SnapAsyncImage(
            model = snap.imageUrl,
            contentDescription = null,
            displaySize = SnapImageDisplaySize.Thumbnail,
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = snap.title,
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                color = SnapTextPrimary,
                lineHeight = 18.sp
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (snap.price.isNotBlank()) {
                val displayPrice = if (snap.price.startsWith("$") || snap.price.startsWith("₹")) {
                    snap.price
                } else {
                    "$${snap.price}"
                }
                Text(
                    text = displayPrice,
                    style = TextStyle(
                        fontFamily = Fraunces,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = SnapTextPrimary
                    )
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (snap.brand.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, SnapBorder)
                ) {
                    Text(
                        text = snap.brand,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        ),
                        style = TextStyle(
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = SnapTextSecondary
                        )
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
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalItemSpacing = 20.dp,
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