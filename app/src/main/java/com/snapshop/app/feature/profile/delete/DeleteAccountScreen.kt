package com.snapshop.app.feature.profile.delete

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.R
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.theme.ConfirmBackButtonBackground
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextPlaceholder
import com.snapshop.app.core.ui.theme.snapAppBackground

@Composable
fun DeleteAccountScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSplash: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DeleteAccountViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isDark = false

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is DeleteAccountUiEvent.NavigateBack -> onNavigateBack()
                is DeleteAccountUiEvent.NavigateToSplash -> onNavigateToSplash()
                is DeleteAccountUiEvent.ShowError -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .snapAppBackground()
            .snapStatusBarPadding()
            .snapNavigationBarPadding()
            .imePadding()
            .testTag("delete_account_screen")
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
          /*      // Back Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF332255) else Color(0xFFF5EFFF))
                        .clickable { viewModel.onAction(DeleteAccountUiAction.BackClicked) }
                        .align(Alignment.CenterStart)
                        .testTag("delete_account_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "‹",
                        color = Color(0xFF7F56D9),
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        modifier = Modifier.offset(y = (-1).dp)
                    )
                }
*/
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(SnapSpacing.confirmBackButtonSize)
                        .clip(CircleShape)
                        .background(ConfirmBackButtonBackground)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onNavigateBack() },
                        )
                        .semantics { contentDescription = "delete_account_back_button" }
                        .testTag("confirm_photo_back_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_confirm_back),
                        contentDescription = null,
                        modifier = Modifier.size(SnapSpacing.confirmBackIconSize),
                    )
                }

                // Screen Title
                Text(
                    text = "Delete Account",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Center circular trash emoji badge
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF452230) else Color(0xFFFFF0F2)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🗑️",
                        fontSize = 44.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title Header
            Text(
                text = "Delete your account?",
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Description Subtitle
            Text(
                text = "This action is permanent and cannot be undone.\nPlease read carefully before proceeding.",
                color = if (isDark) Color(0xFFB0A0C8) else Color(0xFF7B6A99),
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Warning Pink List Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .shadow(elevation = 1.dp, shape = RoundedCornerShape(20.dp))
                    .background(if (isDark) Color(0xFF3A1C29) else Color(0xFFFFF0F2))
                    .border(
                        BorderStroke(1.dp, if (isDark) Color(0xFF6B2D3F) else Color(0xFFFFD6DC)),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚠️", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "What will be deleted",
                        color = Color(0xFFD32F2F),
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bullet Points
                val bullets = listOf(
                    "Your account and profile information will be permanently removed",
                    "All search history and saved items will be erased",
                    "Your active subscription will be cancelled immediately",
                    "Unused credits will not be refunded"
                )

                bullets.forEachIndexed { index, bulletText ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            color = Color(0xFFD32F2F),
                            fontSize = 16.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = bulletText,
                            color = if (isDark) Color(0xFFD3CBE0) else Color(0xFF7B6A99),
                            fontFamily = PlusJakartaSans,
                            fontSize = 14.sp,
                            lineHeight = 18.sp
                        )
                    }
                    if (index < bullets.lastIndex) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Password Input Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .shadow(elevation = 1.dp, shape = RoundedCornerShape(20.dp))
                    .background(if (isDark) Color(0xFF22173F) else Color.White)
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isDark) Color(0xFF4C3C6F) else Color(0xFFF2ECFC)
                        ),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(20.dp)
            ) {
                Text(
                    text = "Confirm with your password",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                var passwordVisible by rememberSaveable { mutableStateOf(false) }
                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = { viewModel.onAction(DeleteAccountUiAction.PasswordChanged(it)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_password_field"),
                    placeholder = {
                        Text(
                            text = "Enter your password...",
                            color = SnapTextPlaceholder,
                            fontFamily = PlusJakartaSans,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Text(
                            text = "🔒",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { passwordVisible = !passwordVisible }
                        )
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color(0xFF2D1F4F) else Color(0xFFFAF8FF),
                        unfocusedContainerColor = if (isDark) Color(0xFF2D1F4F) else Color(0xFFFAF8FF),
                        focusedBorderColor = if (isDark) Color(0xFF6A54B5) else Color(0xFFF0E5FC),
                        unfocusedBorderColor = if (isDark) Color(0xFF4C3C6F) else Color(0xFFF0E5FC),
                        errorContainerColor = if (isDark) Color(0xFF2D1F4F) else Color(0xFFFAF8FF),
                        errorBorderColor = MaterialTheme.colorScheme.error,
                        cursorColor = Color(0xFF7F56D9),
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                    ),
                    shape = RoundedCornerShape(12.dp),
                    isError = uiState.passwordError != null,
                    supportingText = uiState.passwordError?.let {
                        {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Delete Account Red Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Button(
                    onClick = { viewModel.onAction(DeleteAccountUiAction.DeleteClicked) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(14.dp),
                            clip = false,
                            ambientColor = Color(0xFFE53935),
                            spotColor = Color(0xFFE53935)
                        )
                        .testTag("delete_account_confirm_button"),
                    enabled = !uiState.isDeleting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53935),
                        disabledContainerColor = Color(0xFFE53935).copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "🗑️",
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Delete My Account",
                                color = Color.White,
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
}
