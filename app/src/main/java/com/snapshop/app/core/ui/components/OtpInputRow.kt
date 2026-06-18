package com.snapshop.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.SnapBorder
import com.snapshop.app.core.ui.theme.SnapFieldTextStyle
import com.snapshop.app.core.ui.theme.SnapSpacing

@Composable
fun OtpInputRow(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    otpLength: Int = AppConstants.OTP_LENGTH,
    testTag: String = "otp_input_row",
) {
    val focusRequester = remember { FocusRequester() }
    val boxShape = RoundedCornerShape(SnapSpacing.otpBoxRadius)
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        else -> SnapBorder
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        BasicTextField(
            value = TextFieldValue(
                text = value,
                selection = TextRange(value.length),
            ),
            onValueChange = { fieldValue ->
                val digits = fieldValue.text.filter { it.isDigit() }.take(otpLength)
                onValueChange(digits)
            },
            modifier = Modifier
                .matchParentSize()
                .alpha(0f)
                .focusRequester(focusRequester)
                .semantics {
                    contentDescription = "One-time password input"
                },
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SnapSpacing.otpBoxGap),
        ) {
            repeat(otpLength) { index ->
                val digit = value.getOrNull(index)?.toString().orEmpty()
                val isFocused = value.length == index && enabled
                Box(
                    modifier = Modifier
                        .size(SnapSpacing.otpBoxSize)
                        .background(MaterialTheme.colorScheme.surface, boxShape)
                        .border(
                            width = SnapSpacing.borderWidth,
                            color = if (isFocused) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                borderColor
                            },
                            shape = boxShape,
                        )
                        .testTag("${testTag}_box_$index"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = digit,
                        style = SnapFieldTextStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OtpInputRowPreview() {
    AppTheme {
        OtpInputRow(
            value = "053",
            onValueChange = {},
            modifier = Modifier.height(SnapSpacing.otpBoxSize),
        )
    }
}
