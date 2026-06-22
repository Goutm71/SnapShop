package com.snapshop.app.feature.profile.edit

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.core.gallery.rememberGalleryPickerManager
import com.snapshop.app.core.ui.components.SnapAsyncImage
import com.snapshop.app.core.ui.components.SnapImageDisplaySize
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.model.User
import com.snapshop.app.core.ui.components.AppTextField
import com.snapshop.app.core.ui.components.ErrorMessage
import com.snapshop.app.core.ui.components.LoadingIndicator
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhite
import com.snapshop.app.core.ui.theme.Brand100
import com.snapshop.app.core.ui.theme.Brand200
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapPrimaryButton
import com.snapshop.app.core.ui.theme.SnapShapeButton
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary
import com.snapshop.app.core.ui.theme.snapAppBackground

@Composable
fun EditProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: EditProfileViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val galleryPicker = rememberGalleryPickerManager { uri ->
        uri?.let { viewModel.onAction(EditProfileUiAction.ImageSelected(it)) }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is EditProfileUiEvent.NavigateBack -> onNavigateBack()
                EditProfileUiEvent.LaunchImagePicker -> galleryPicker.launchGalleryPicker()
                is EditProfileUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    EditProfileContent(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                EditProfileUiAction.CancelClicked -> onNavigateBack()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun EditProfileContent(
    uiState: EditProfileUiState,
    onAction: (EditProfileUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .snapAppBackground()
            .snapStatusBarPadding()
            .snapNavigationBarPadding()
            .imePadding()
            .testTag("edit_profile_screen_content")
    ) {
        when {
            uiState.isLoading -> LoadingIndicator()
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                        .padding(top = 40.dp, bottom = 40.dp)
                ) {
                    // Top Bar with Close/Cancel Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.width(36.dp))

                        Text(
                            text = "Edit Profile",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = SnapTextPrimary
                            ),
                            modifier = Modifier.testTag("edit_profile_title")
                        )

                        IconButton(
                            onClick = { onAction(EditProfileUiAction.CancelClicked) },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF5EFFF))
                                .testTag("edit_profile_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = SnapPrimaryButton,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    if (uiState.errorMessage != null) {
                        ErrorMessage(
                            message = uiState.errorMessage,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    // Card containing user profile form
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                            .testTag("edit_profile_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Brand100
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Avatar Preview with edit badge
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .testTag("edit_profile_avatar_container")
                            ) {
                                SnapAsyncImage(
                                    model = uiState.user?.avatarUrl,
                                    contentDescription = "Avatar",
                                    displaySize = SnapImageDisplaySize.Avatar,
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Brand200, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 2.dp, y = 2.dp)
                                        .clip(CircleShape)
                                        .background(SnapPrimaryButton)
                                        .clickable(
                                            enabled = !uiState.isUploadingImage,
                                            onClick = { onAction(EditProfileUiAction.AvatarClicked) },
                                        )
                                        .testTag("edit_profile_avatar_edit_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Avatar",
                                        tint = BaseWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Name Input
                            AppTextField(
                                value = uiState.name,
                                onValueChange = { onAction(EditProfileUiAction.NameChanged(it)) },
                                label = "FULL NAME",
                                placeholder = "Enter your full name",
                                isError = uiState.nameError != null,
                                supportingText = uiState.nameError,
                                testTag = "edit_profile_name_field"
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Email Input
                            AppTextField(
                                value = uiState.email,
                                onValueChange = { onAction(EditProfileUiAction.EmailChanged(it)) },
                                label = "EMAIL ADDRESS",
                                placeholder = "Enter your email address",
                                isError = uiState.emailError != null,
                                supportingText = uiState.emailError,
                                testTag = "edit_profile_email_field"
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            AppTextField(
                                value = uiState.mobileNumber,
                                onValueChange = {
                                    onAction(EditProfileUiAction.MobileNumberChanged(it))
                                },
                                label = "MOBILE NUMBER",
                                placeholder = "Enter your mobile number",
                                isError = uiState.mobileNumberError != null,
                                supportingText = uiState.mobileNumberError,
                                testTag = "edit_profile_mobile_field"
                            )
                        }
                    }

                    // Save Changes Button
                    Button(
                        onClick = { onAction(EditProfileUiAction.SaveClicked) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("edit_profile_save_btn"),
                        shape = SnapShapeButton,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SnapPrimaryButton,
                            contentColor = BaseWhite
                        ),
                        enabled = !uiState.isSaving && !uiState.isUploadingImage
                    ) {
                        Text(
                            text = when {
                                uiState.isSaving -> "Saving..."
                                uiState.isUploadingImage -> "Uploading image..."
                                else -> "Save Changes"
                            },
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Cancel text button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAction(EditProfileUiAction.CancelClicked) }
                            .padding(vertical = 12.dp)
                            .testTag("edit_profile_cancel_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cancel",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = SnapTextSecondary
                            )
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditProfileContentPreview() {
    AppTheme {
        EditProfileContent(
            uiState = EditProfileUiState(
                user = User(
                    id = "1",
                    name = "Jane Cooper",
                    email = "jane@email.com",
                    mobileNumber = "+919587374676",
                    avatarUrl = "",
                ),
                name = "Jane Cooper",
                email = "jane@email.com",
                mobileNumber = "+919587374676",
            ),
            onAction = {}
        )
    }
}
