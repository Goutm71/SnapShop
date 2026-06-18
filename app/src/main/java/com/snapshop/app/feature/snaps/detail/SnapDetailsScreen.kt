package com.snapshop.app.feature.snaps.detail

import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.saveable.rememberSaveable
import com.snapshop.app.core.ui.components.SnapAsyncImage
import com.snapshop.app.core.model.Snap
import com.snapshop.app.core.ui.components.ErrorMessage
import com.snapshop.app.core.ui.components.LoadingIndicator
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.Brand100
import com.snapshop.app.core.ui.theme.Fraunces
import com.snapshop.app.core.ui.theme.Green500
import com.snapshop.app.core.ui.theme.Inter
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapBorder
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary

@Composable
fun SnapDetailsScreen(
    modifier: Modifier = Modifier,
    viewModel: SnapDetailsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val activity = context as? ComponentActivity
        activity?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )
        onDispose {
            val activityRef = activity
            Handler(Looper.getMainLooper()).post {
                activityRef?.enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    ),
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                SnapDetailsUiEvent.NavigateBack -> onNavigateBack()
                is SnapDetailsUiEvent.OpenUrl -> {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(event.url))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // fallback if browser fails
                    }
                }
            }
        }
    }

    SnapDetailsContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                SnapDetailsUiAction.CloseClicked -> onNavigateBack()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier
    )
}

@Composable
private fun SnapDetailsContent(
    uiState: SnapDetailsUiState,
    onAction: (SnapDetailsUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("snap_details_screen")
    ) {
        when (uiState) {
            is SnapDetailsUiState.Loading -> LoadingIndicator()
            is SnapDetailsUiState.Error -> ErrorMessage(uiState.message)
            is SnapDetailsUiState.Success -> {
                val snap = uiState.snap
                var isExpanded by rememberSaveable { mutableStateOf(false) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Image container with close button overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(341.dp)
                    ) {
                        SnapAsyncImage(
                            model = snap.imageUrl,
                            contentDescription = snap.title,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)),
                            contentScale = ContentScale.Crop
                        )

                        // Close button X
                        IconButton(
                            onClick = { onAction(SnapDetailsUiAction.CloseClicked) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .snapStatusBarPadding()
                                .padding(16.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = BaseWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 20.dp)
                    ) {
                        // Vendor/Brand tag line (e.g. Wayfair • Local)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = snap.brand,
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = SnapTextSecondary,
                                    textDecoration = TextDecoration.Underline
                                )
                            )
                            Text(
                                text = "  •  Local",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = SnapTextSecondary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Product Title
                        Text(
                            text = snap.title,
                            style = TextStyle(
                                fontFamily = Fraunces,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 24.sp,
                                color = SnapTextPrimary,
                                lineHeight = 30.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Divider
                        HorizontalDivider(color = SnapBorder)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Product Description
                        Column {
                            Text(
                                text = snap.description,
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = SnapTextSecondary,
                                    lineHeight = 22.sp
                                ),
                                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier
                                    .clickable { isExpanded = !isExpanded }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isExpanded) "Read less" else "Read more",
                                    style = TextStyle(
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = SnapPrimaryButton
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = SnapPrimaryButton,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Price Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5EFFF))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val displayPrice = if (snap.price.startsWith("$")) snap.price else "$${snap.price}"
                                Text(
                                    text = displayPrice,
                                    style = TextStyle(
                                        fontFamily = Fraunces,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 28.sp,
                                        color = SnapTextPrimary
                                    )
                                )

                                Text(
                                    text = "Lowest Price",
                                    style = TextStyle(
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 12.sp,
                                        color = SnapTextSecondary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Order Now button
                        Button(
                            onClick = { onAction(SnapDetailsUiAction.OrderNowClicked) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("order_now_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Green500),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Order Now",
                                    style = TextStyle(
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = BaseWhite
                                    )
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowOutward,
                                    contentDescription = null,
                                    tint = BaseWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Redirect Disclaimer text
                        Text(
                            text = "You will be redirected to the vendor's site. Snapshop does not handle payments",
                            style = TextStyle(
                                fontFamily = Inter,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                color = SnapTextSecondary
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SnapDetailsScreenPreview() {
    AppTheme {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF5FF))) {
            SnapDetailsContent(
                uiState = SnapDetailsUiState.Success(
                    snap = Snap(
                        id = "snap_004",
                        imageUrl = "https://picsum.photos/seed/headphones/400/600",
                        title = "Sony WH-CH520 Wireless Headphones",
                        price = "$199",
                        brand = "Sony",
                        description = "Sony wireless over-ear headphones with superior sound quality, noise cancellation, and up to 50 hours of battery life."
                    )
                ),
                onAction = {}
            )
        }
    }
}
