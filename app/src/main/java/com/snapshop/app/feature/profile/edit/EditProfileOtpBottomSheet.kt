package com.snapshop.app.feature.profile.edit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.snapshop.app.R
import com.snapshop.app.core.ui.components.AppLoadingButton
import com.snapshop.app.core.ui.components.OtpInputRow
import com.snapshop.app.core.ui.theme.PlusJakartaSans
import com.snapshop.app.core.ui.theme.PrimaryColor
import com.snapshop.app.core.ui.theme.SnapBodySmallStyle
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextPrimary
import com.snapshop.app.core.ui.theme.SnapTextSecondary
import com.snapshop.app.core.ui.theme.Slate700

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileOtpBottomSheet(
    uiState: EditProfileUiState,
    onAction: (EditProfileUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onAction(EditProfileUiAction.DismissOtpSheet) },
        sheetState = sheetState,
        modifier = modifier.testTag("edit_profile_otp_sheet"),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SnapSpacing.xxxl)
                .padding(bottom = SnapSpacing.xxxl),
        ) {
            Spacer(modifier = Modifier.height(SnapSpacing.lg))

            Text(
                text = when (uiState.otpTarget) {
                    EditProfileOtpTarget.Email -> stringResource(R.string.edit_profile_verify_email_title)
                    EditProfileOtpTarget.Mobile -> stringResource(R.string.edit_profile_verify_mobile_title)
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = SnapTextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_otp_title"),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(SnapSpacing.lg))

            Text(
                text = buildOtpSheetDescription(uiState.otpContactLabel),
                style = SnapBodySmallStyle,
                color = SnapTextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_otp_description"),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

            OtpInputRow(
                value = uiState.otp,
                onValueChange = { onAction(EditProfileUiAction.OtpChanged(it)) },
                enabled = !uiState.isVerifyingOtp,
                isError = uiState.otpErrorMessage != null,
                testTag = "edit_profile_otp_input",
            )

            Spacer(modifier = Modifier.height(SnapSpacing.xl))

            if (uiState.otpRemainingSeconds > 0) {
                val formattedRemainingTime = remember(uiState.otpRemainingSeconds) {
                    formatOtpCountdown(uiState.otpRemainingSeconds)
                }
                val timerText = buildAnnotatedString {
                    append(stringResource(R.string.edit_profile_otp_remaining_prefix))
                    withStyle(SpanStyle(color = PrimaryColor, fontWeight = FontWeight.SemiBold)) {
                        append(formattedRemainingTime)
                    }
                }
                Text(
                    text = timerText,
                    style = SnapBodySmallStyle,
                    color = Slate700,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_otp_timer"),
                    textAlign = TextAlign.Center,
                )
            }

            uiState.otpErrorMessage?.let { error ->
                Spacer(modifier = Modifier.height(SnapSpacing.lg))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_otp_error"),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(SnapSpacing.xxxl))

            AppLoadingButton(
                text = stringResource(R.string.edit_profile_verify_otp),
                onClick = { onAction(EditProfileUiAction.VerifyOtpClicked) },
                isLoading = uiState.isVerifyingOtp,
                enabled = uiState.isOtpVerifyEnabled,
                testTag = "edit_profile_verify_otp_button",
            )
        }
    }
}

@Composable
private fun buildOtpSheetDescription(contact: String) = buildAnnotatedString {
    append(stringResource(R.string.edit_profile_otp_sent_prefix))
    withStyle(SpanStyle(color = PrimaryColor, fontWeight = FontWeight.SemiBold)) {
        append(contact)
    }
}

private fun formatOtpCountdown(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
