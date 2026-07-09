package com.snapshop.app.feature.profile.edit

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.gallery.rememberGalleryPickerManager
import com.snapshop.app.core.model.User
import com.snapshop.app.core.ui.components.AppBackButton
import com.snapshop.app.core.ui.components.AppEmailOrMobileField
import com.snapshop.app.core.ui.components.AppLoadingButton
import com.snapshop.app.core.ui.components.AppTextField
import com.snapshop.app.core.ui.components.ContactInputMode
import com.snapshop.app.core.ui.components.ErrorMessage
import com.snapshop.app.core.ui.components.FieldIconPrefix
import com.snapshop.app.core.ui.components.LoadingIndicator
import com.snapshop.app.core.ui.components.SnapAsyncImage
import com.snapshop.app.core.ui.components.SnapImageDisplaySize
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.layout.SnapContentContainer
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.Brand200
import com.snapshop.app.core.ui.theme.Inter
import com.snapshop.app.core.ui.theme.SnapSpacing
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
                EditProfileUiAction.BackClicked -> onNavigateBack()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )

    if (uiState.showOtpSheet) {
        EditProfileOtpBottomSheet(
            uiState = uiState,
            onAction = viewModel::onAction,
        )
    }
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
            .testTag("edit_profile_screen_content"),
    ) {
        when {
            uiState.isLoading -> LoadingIndicator()
            else -> {
                SnapContentContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(SnapSpacing.lg))

                        Box(modifier = Modifier.fillMaxWidth()) {
                            AppBackButton(
                                onClick = { onAction(EditProfileUiAction.BackClicked) },
                                modifier = Modifier.align(Alignment.CenterStart),
                                testTag = "edit_profile_back_button",
                            )
                        }

                        Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

                        EditProfileAvatar(
                            avatarUrl = uiState.user?.avatarUrl,
                            isUploading = uiState.isUploadingImage,
                            onClick = { onAction(EditProfileUiAction.AvatarClicked) },
                        )

                        Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

                        if (uiState.errorMessage != null) {
                            ErrorMessage(
                                message = uiState.errorMessage,
                                modifier = Modifier.padding(bottom = SnapSpacing.lg),
                            )
                        }

                        AppTextField(
                            value = uiState.name,
                            onValueChange = { onAction(EditProfileUiAction.NameChanged(it)) },
                            label = stringResource(R.string.edit_profile_full_name_label),
                            placeholder = stringResource(R.string.edit_profile_full_name_placeholder),
                            isError = uiState.nameError != null,
                            supportingText = uiState.nameError,
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                FieldIconPrefix(
                                    icon = Icons.Outlined.Person,
                                    contentDescription = null,
                                )
                            },
                            testTag = "edit_profile_name_field",
                        )

                        Spacer(modifier = Modifier.height(SnapSpacing.registrationFieldGap))

                        AppTextField(
                            value = uiState.email,
                            onValueChange = { onAction(EditProfileUiAction.EmailChanged(it)) },
                            label = stringResource(R.string.edit_profile_email_label),
                            placeholder = stringResource(R.string.edit_profile_email_placeholder),
                            isError = uiState.emailError != null,
                            supportingText = uiState.emailError,
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                FieldIconPrefix(
                                    icon = Icons.Outlined.Email,
                                    contentDescription = null,
                                )
                            },
                            trailingIcon = {
                                FieldVerificationTrailing(
                                    isVerified = uiState.isEmailVerified,
                                    showVerifyButton = uiState.showEmailVerifyButton,
                                    onVerifyClick = { onAction(EditProfileUiAction.VerifyEmailClicked) },
                                    verifyEnabled = !uiState.isSendingOtp,
                                    testTagPrefix = "edit_profile_email",
                                )
                            },
                            testTag = "edit_profile_email_field",
                        )

                        Spacer(modifier = Modifier.height(SnapSpacing.registrationFieldGap))

                        AppEmailOrMobileField(
                            value = uiState.mobileNumber,
                            onValueChange = { onAction(EditProfileUiAction.MobileNumberChanged(it)) },
                            label = stringResource(R.string.edit_profile_mobile_label),
                            placeholder = stringResource(R.string.edit_profile_mobile_placeholder),
                            modifier = Modifier.fillMaxWidth(),
                            mode = ContactInputMode.MobileOnly,
                            isError = uiState.mobileNumberError != null,
                            supportingText = uiState.mobileNumberError,
                            trailingIcon = {
                                FieldVerificationTrailing(
                                    isVerified = uiState.isMobileVerified,
                                    showVerifyButton = uiState.showMobileVerifyButton,
                                    onVerifyClick = { onAction(EditProfileUiAction.VerifyMobileClicked) },
                                    verifyEnabled = !uiState.isSendingOtp,
                                    testTagPrefix = "edit_profile_mobile",
                                )
                            },
                            testTag = "edit_profile_mobile_field",
                        )

                        Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

                        if (uiState.showVerificationPrompt) {
                            EditProfileVerificationPrompt(
                                isEmailVerified = uiState.isEmailVerified,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.height(SnapSpacing.lg))
                        }

                        AppLoadingButton(
                            text = stringResource(R.string.edit_profile_update_button),
                            onClick = { onAction(EditProfileUiAction.SaveClicked) },
                            isLoading = uiState.isSaving,
                            enabled = uiState.canUpdateProfile,
                            testTag = "edit_profile_update_button",
                        )

                        Spacer(modifier = Modifier.height(SnapSpacing.xxxl))
                    }
                }
            }
        }
    }
}

@Composable
private fun EditProfileAvatar(
    avatarUrl: String?,
    isUploading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(120.dp)
            .testTag("edit_profile_avatar_container"),
        contentAlignment = Alignment.Center,
    ) {
        SnapAsyncImage(
            model = avatarUrl,
            contentDescription = "Avatar",
            displaySize = SnapImageDisplaySize.Avatar,
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .border(1.8.dp, Brand200, CircleShape),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .size(30.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 2.dp, y = 2.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    clip = false,
                )
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.background, CircleShape)
                .clickable(enabled = !isUploading, onClick = onClick)
                .padding(8.dp)
                .testTag("edit_profile_avatar_edit_btn"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = "Edit Avatar",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun EditProfileVerificationPrompt(
    isEmailVerified: Boolean,
    modifier: Modifier = Modifier,
) {
    val promptText = if (!isEmailVerified) {
        stringResource(R.string.edit_profile_verify_email_prompt)
    } else {
        stringResource(R.string.edit_profile_verify_mobile_prompt)
    }

    Row(
        modifier = modifier.testTag("edit_profile_verification_prompt"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = SnapTextSecondary,
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = promptText,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            color = SnapTextSecondary,
        )
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun EditProfileContentPreview() {
    AppTheme {
        EditProfileContent(
            uiState = EditProfileUiState(
                user = User(
                    id = "1",
                    name = "John Smith",
                    email = "",
                    mobileNumber = "+19876543210",
                    avatarUrl = "",
                    isVerified = false,
                ),
                name = "John Smith",
                email = "",
                mobileNumber = "9876543210",
                isMobileVerified = true,
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun EditProfileContentEmailVerifyPreview() {
    AppTheme {
        EditProfileContent(
            uiState = EditProfileUiState(
                user = User(
                    id = "1",
                    name = "John Smith",
                    email = "",
                    mobileNumber = "+19876543210",
                    isVerified = false,
                ),
                name = "John Smith",
                email = "johnsmith@gmail.com",
                mobileNumber = "9876543210",
                isMobileVerified = true,
                isEmailVerified = false,
            ),
            onAction = {},
        )
    }
}
