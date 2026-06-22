package com.snapshop.app.feature.camera

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.navigation.navFirstFrame
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.gallery.rememberGalleryPickerManager
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.CameraControlBackground
import com.snapshop.app.core.ui.theme.SnapCameraTitleStyle
import com.snapshop.app.core.ui.theme.SnapSpacing

@Composable
fun CameraScreen(
    onNavigateToSearchScope: (String) -> Unit,
    onNavigateBackHome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        val shouldShowRationale = (context as? android.app.Activity)?.let { activity ->
            androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                android.Manifest.permission.CAMERA,
            )
        } ?: false
        viewModel.onAction(
            CameraUiAction.PermissionResult(
                isGranted = isGranted,
                shouldShowRationale = shouldShowRationale,
            ),
        )
    }

    val galleryPickerManager = rememberGalleryPickerManager { uri ->
        viewModel.onAction(CameraUiAction.GalleryImageSelected(uri))
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is CameraUiEvent.NavigateToSearchScope -> onNavigateToSearchScope(event.imageUri)
                CameraUiEvent.NavigateBackHome -> onNavigateBackHome()
                CameraUiEvent.OpenAppSettings -> {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = android.net.Uri.fromParts("package", context.packageName, null)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        },
                    )
                }
            }
        }
    }

    CameraContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                CameraUiAction.Close -> {
                    viewModel.releaseCamera()
                    scope.launch {
                        withFrameNanos { }
                        withFrameNanos { }
                        onNavigateBackHome()
                    }
                }
                CameraUiAction.RequestPermission -> {
                    permissionLauncher.launch(android.Manifest.permission.CAMERA)
                }
                CameraUiAction.OpenGallery -> galleryPickerManager.launchGalleryPicker()
                else -> viewModel.onAction(action)
            }
        },
        onBindPreview = { previewView ->
            viewModel.bindPreview(lifecycleOwner, previewView)
        },
        modifier = modifier,
    )
}

@Composable
private fun CameraContent(
    uiState: CameraUiState,
    onAction: (CameraUiAction) -> Unit,
    onBindPreview: (PreviewView) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .navFirstFrame("Camera")
            .testTag("camera_screen"),
    ) {
        when (uiState) {
            is CameraUiState.PermissionRequired -> {
                CameraPermissionContent(
                    uiState = uiState,
                    onAction = onAction,
                )
            }
            is CameraUiState.Error -> {
                CameraErrorContent(
                    uiState = uiState,
                    onAction = onAction,
                )
            }
            else -> {
                CameraPreviewLayer(
                    uiState = uiState,
                    onBindPreview = onBindPreview,
                )
                CameraOverlay(
                    uiState = uiState,
                    onAction = onAction,
                )
            }
        }
    }
}

@Composable
private fun CameraPreviewLayer(
    uiState: CameraUiState,
    onBindPreview: (PreviewView) -> Unit,
) {
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    LaunchedEffect(previewView) {
        previewView?.let(onBindPreview)
    }

    AndroidView(
        factory = { context ->
            PreviewView(context).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }.also { previewView = it }
        },
        modifier = Modifier.fillMaxSize(),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = SnapSpacing.cameraPreviewScrimAlpha),
                        Color.Transparent,
                        Color.Black.copy(alpha = SnapSpacing.cameraPreviewScrimAlpha),
                    ),
                ),
            ),
    )

    if (uiState is CameraUiState.Capturing) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f))
                .testTag("camera_capturing_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = BaseWhite)
        }
    }
}

@Composable
private fun CameraOverlay(
    uiState: CameraUiState,
    onAction: (CameraUiAction) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        CameraTopBar(
            onClose = { onAction(CameraUiAction.Close) },
            modifier = Modifier.snapStatusBarPadding(),
        )

        Box(modifier = Modifier.weight(1f))

        if (uiState is CameraUiState.PreviewReady || uiState is CameraUiState.Capturing) {
            CameraBottomControls(
                isCapturing = uiState is CameraUiState.Capturing,
                isFlashEnabled = (uiState as? CameraUiState.PreviewReady)?.isFlashEnabled == true,
                onGalleryClick = { onAction(CameraUiAction.OpenGallery) },
                onCaptureClick = { onAction(CameraUiAction.CapturePhoto) },
                onFlashClick = { onAction(CameraUiAction.ToggleFlash) },
                modifier = Modifier.snapNavigationBarPadding(),
            )
        }
    }
}

@Composable
private fun CameraTopBar(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(SnapSpacing.cameraTitleBarHeight)
            .testTag("camera_top_bar"),
    ) {
        Text(
            text = stringResource(R.string.camera_title),
            style = SnapCameraTitleStyle,
            color = BaseWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .testTag("camera_title"),
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .height(SnapSpacing.cameraTitleBarHeight)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose,
                )
                .padding(
                    end = SnapSpacing.cameraCloseEndPadding,
                    top = SnapSpacing.cameraCloseVerticalPadding,
                    bottom = SnapSpacing.cameraCloseVerticalPadding,
                )
                .testTag("camera_close_button"),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_camera_close),
                contentDescription = stringResource(R.string.camera_close_content_description),
                modifier = Modifier.size(SnapSpacing.cameraCloseIconSize),
            )
        }
    }
}

@Composable
private fun CameraBottomControls(
    isCapturing: Boolean,
    isFlashEnabled: Boolean,
    onGalleryClick: () -> Unit,
    onCaptureClick: () -> Unit,
    onFlashClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = SnapSpacing.cameraControlsBottomGap)
            .testTag("camera_bottom_controls"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SnapSpacing.cameraControlsBottomGap),
    ) {
        Row(
            modifier = Modifier.width(SnapSpacing.cameraControlsWidth),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CameraSideControlButton(
                iconRes = R.drawable.ic_camera_gallery,
                contentDescription = stringResource(R.string.camera_gallery_content_description),
                onClick = onGalleryClick,
                enabled = !isCapturing,
                testTag = "camera_gallery_button",
            )

            Image(
                painter = painterResource(id = R.drawable.ic_camera_shutter),
                contentDescription = stringResource(R.string.camera_capture_content_description),
                modifier = Modifier
                    .size(SnapSpacing.cameraShutterSize)
                    .clickable(
                        enabled = !isCapturing,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCaptureClick,
                    )
                    .testTag("camera_capture_button"),
            )

            CameraSideControlButton(
                iconRes = R.drawable.ic_camera_flash,
                contentDescription = stringResource(R.string.camera_flash_content_description),
                onClick = onFlashClick,
                enabled = !isCapturing,
                alpha = if (isFlashEnabled) 1f else 0.7f,
                testTag = "camera_flash_button",
            )
        }
    }
}

@Composable
private fun CameraSideControlButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    alpha: Float = 1f,
    testTag: String = "camera_side_control",
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(CameraControlBackground)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(SnapSpacing.cameraSideControlPadding)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            modifier = Modifier
                .size(SnapSpacing.cameraSideControlIconSize)
                .then(if (alpha < 1f) Modifier else Modifier),
            alpha = alpha,
        )
    }
}

@Composable
private fun CameraPermissionContent(
    uiState: CameraUiState.PermissionRequired,
    onAction: (CameraUiAction) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("camera_permission_content"),
    ) {
        CameraTopBar(
            onClose = { onAction(CameraUiAction.Close) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .snapStatusBarPadding(),
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = SnapSpacing.xxxl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = uiState.message,
                style = SnapCameraTitleStyle,
                color = BaseWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("camera_permission_message"),
            )

            Button(
                onClick = {
                    when (uiState.status) {
                        CameraPermissionStatus.PermanentlyDenied ->
                            onAction(CameraUiAction.OpenSettings)
                        else -> onAction(CameraUiAction.RequestPermission)
                    }
                },
                modifier = Modifier
                    .padding(top = SnapSpacing.xxxl)
                    .testTag("camera_permission_action_button"),
            ) {
                Text(
                    text = when (uiState.status) {
                        CameraPermissionStatus.PermanentlyDenied ->
                            stringResource(R.string.camera_open_settings)
                        else -> stringResource(R.string.camera_grant_permission)
                    },
                )
            }
        }
    }
}

@Composable
private fun CameraErrorContent(
    uiState: CameraUiState.Error,
    onAction: (CameraUiAction) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("camera_error_content"),
    ) {
        CameraTopBar(
            onClose = { onAction(CameraUiAction.Close) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .snapStatusBarPadding(),
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = SnapSpacing.xxxl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = uiState.message,
                style = SnapCameraTitleStyle,
                color = BaseWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("camera_error_message"),
            )

            Button(
                onClick = { onAction(CameraUiAction.Retry) },
                modifier = Modifier
                    .padding(top = SnapSpacing.xxxl)
                    .testTag("camera_retry_button"),
            ) {
                Text(text = stringResource(R.string.camera_retry))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CameraPreviewReadyPreview() {
    AppTheme {
        CameraContent(
            uiState = CameraUiState.PreviewReady(
                flashMode = CameraFlashMode.Off,
            ),
            onAction = {},
            onBindPreview = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CameraPermissionPreview() {
    AppTheme {
        CameraContent(
            uiState = CameraUiState.PermissionRequired(
                status = CameraPermissionStatus.Denied,
                message = "Camera access is required to take photos.",
            ),
            onAction = {},
            onBindPreview = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CameraErrorPreview() {
    AppTheme {
        CameraContent(
            uiState = CameraUiState.Error(
                message = "Camera unavailable",
                type = CameraErrorType.CameraUnavailable,
            ),
            onAction = {},
            onBindPreview = {},
        )
    }
}
