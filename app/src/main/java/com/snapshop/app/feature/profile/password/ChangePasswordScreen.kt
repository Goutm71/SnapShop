package com.snapshop.app.feature.profile.password

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.ui.components.AppPasswordField
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.theme.ConfirmBackButtonBackground
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapShapeButton
import com.snapshop.app.core.ui.theme.SnapShapeTextField
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.snapAppBackground

@Composable
fun ChangePasswordScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChangePasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is ChangePasswordUiEvent.NavigateBack -> onNavigateBack()
                is ChangePasswordUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val onAction: (ChangePasswordUiAction) -> Unit = { action ->
        when (action) {
            ChangePasswordUiAction.BackClicked -> onNavigateBack()
            else -> viewModel.onAction(action)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .snapAppBackground()
            .snapStatusBarPadding()
            .snapNavigationBarPadding()
            .imePadding()
            .testTag("change_password_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // Header Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                // Back Button
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(SnapSpacing.confirmBackButtonSize)
                        .clip(CircleShape)
                        .background(ConfirmBackButtonBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onAction(ChangePasswordUiAction.BackClicked) },
                        )
                        .semantics { contentDescription = "backContentDescription" }
                        .testTag("confirm_photo_back_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_confirm_back),
                        contentDescription = null,
                        modifier = Modifier.size(SnapSpacing.confirmBackIconSize),
                    )
                }

                // Title
                Text(
                    text = "Change Password",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Padlock + Keys badge
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🔐",
                        fontSize = 44.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Heading Title
            Text(
                text = "Set a new password",
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle description
            Text(
                text = "Your new password must be different from your\nprevious ones.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Input Fields Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // 1. Current Password
                AppPasswordField(
                    value = uiState.currentPassword,
                    onValueChange = { viewModel.onAction(ChangePasswordUiAction.CurrentPasswordChanged(it)) },
                    label = "Current Password",
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "••••••••",
                    isError = uiState.currentPasswordError != null,
                    supportingText = uiState.currentPasswordError,
                    leadingIcon = { Text("🔒", fontSize = 14.sp, modifier = Modifier.padding(start = 6.dp)) },
                    testTag = "current_password_field"
                )

                // 2. New Password
                AppPasswordField(
                    value = uiState.newPassword,
                    onValueChange = { viewModel.onAction(ChangePasswordUiAction.NewPasswordChanged(it)) },
                    label = "New Password",
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Enter new password",
                    isError = uiState.newPasswordError != null,
                    supportingText = uiState.newPasswordError,
                    leadingIcon = { Text("✨", fontSize = 14.sp, modifier = Modifier.padding(start = 6.dp)) },
                    testTag = "new_password_field"
                )

                // 3. Password Strength Indicators
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Password strength",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = PlusJakartaSans,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val strength = viewModel.computeStrength(uiState.newPassword)
                    val activeColor = when (strength) {
                        1 -> Color(0xFFE53935) // Red
                        2 -> Color(0xFFFFA000) // Yellow/Orange
                        3 -> Color(0xFF43A047).copy(alpha = 0.7f) // Light green
                        4 -> Color(0xFF43A047) // Green
                        else -> Color.Transparent
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (i in 1..4) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (i <= strength) activeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))


                // 4. Confirm New Password
                AppPasswordField(
                    value = uiState.confirmPassword,
                    onValueChange = { viewModel.onAction(ChangePasswordUiAction.ConfirmPasswordChanged(it)) },
                    label = "Confirm New Password",
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Re-enter new password",
                    isError = uiState.confirmPasswordError != null,
                    supportingText = uiState.confirmPasswordError,
                    leadingIcon = { Text("✅", fontSize = 14.sp, modifier = Modifier.padding(start = 6.dp)) },
                    testTag = "confirm_password_field"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Requirements card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .shadow(elevation = 1.dp, shape = SnapShapeTextField)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        SnapShapeTextField
                    )
                    .padding(20.dp)
            ) {
                Text(
                    text = "Password requirements",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                val newPass = uiState.newPassword
                val requirements = listOf(
                    "At least 8 characters" to (newPass.length >= 8),
                    "One uppercase letter (A–Z)" to newPass.any { it.isUpperCase() },
                    "One number (0–9)" to newPass.any { it.isDigit() },
                    "One special character (!@#$...)" to newPass.any { !it.isLetterOrDigit() }
                )

                requirements.forEachIndexed { index, (reqText, satisfied) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Checkbox circle
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (satisfied) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✓",
                                color = if (satisfied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = reqText,
                            color = if (satisfied) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontFamily = PlusJakartaSans,
                            fontSize = 13.sp
                        )
                    }
                    if (index < requirements.lastIndex) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Notice Box (Lightbulb message)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💡",
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "After changing your password, you'll be logged out of all other devices automatically.",
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Change Password CTA Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Button(
                    onClick = { viewModel.onAction(ChangePasswordUiAction.UpdateClicked) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(SnapSpacing.buttonHeight)
                        .shadow(
                            elevation = 8.dp,
                            shape = SnapShapeButton,
                            clip = false,
                            ambientColor = MaterialTheme.colorScheme.primary,
                            spotColor = MaterialTheme.colorScheme.primary
                        )
                        .testTag("update_password_button"),
                    enabled = !uiState.isUpdating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    ),
                    shape = SnapShapeButton
                ) {
                    if (uiState.isUpdating) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Update Password",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
