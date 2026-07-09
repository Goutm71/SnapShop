package com.snapshop.app.core.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.SnapFieldLabelStyle
import com.snapshop.app.core.ui.theme.SnapFieldTextStyle
import com.snapshop.app.core.ui.theme.SnapShapeTextField
import com.snapshop.app.core.ui.theme.SnapSpacing
import com.snapshop.app.core.ui.theme.SnapTextPlaceholder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    testTag: String = "app_text_field",
) {
    val fieldSupportingText = supportingText
    val interactionSource = remember { MutableInteractionSource() }
    val colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        focusedBorderColor = MaterialTheme.colorScheme.outline,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        disabledBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
        errorBorderColor = MaterialTheme.colorScheme.error,
        cursorColor = MaterialTheme.colorScheme.primary,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = SnapFieldLabelStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = SnapSpacing.lg)
                .testTag("${testTag}_label"),
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(SnapSpacing.textFieldHeight)
                .testTag(testTag),
            enabled = enabled,
            textStyle = SnapFieldTextStyle.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            singleLine = true,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = value,
                    innerTextField = innerTextField,
                    enabled = enabled,
                    singleLine = true,
                    visualTransformation = visualTransformation,
                    interactionSource = interactionSource,
                    isError = isError,
                    placeholder = {
                        Text(
                            text = placeholder,
                            style = SnapFieldTextStyle,
                            color = SnapTextPlaceholder,
                        )
                    },
                    leadingIcon = leadingIcon,
                    trailingIcon = {
                        Box(
                            modifier = Modifier.size(SnapSpacing.textFieldTrailingIconAreaSize),
                            contentAlignment = Alignment.Center,
                        ) {
                            trailingIcon?.invoke()
                        }
                    },
                    colors = colors,
                    contentPadding = PaddingValues(
                        start = if (leadingIcon != null) {
                            0.dp
                        } else {
                            SnapSpacing.textFieldHorizontalPadding
                        },
                        top = SnapSpacing.textFieldVerticalPadding,
                        end = if (trailingIcon != null) {
                            0.dp
                        } else {
                            SnapSpacing.textFieldHorizontalPadding
                        },
                        bottom = SnapSpacing.textFieldVerticalPadding,
                    ),
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = enabled,
                            isError = isError,
                            interactionSource = interactionSource,
                            colors = colors,
                            shape = SnapShapeTextField,
                        )
                    },
                )
            },
        )

        Text(
            text = fieldSupportingText.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = when {
                isError && !fieldSupportingText.isNullOrBlank() -> MaterialTheme.colorScheme.error
                !fieldSupportingText.isNullOrBlank() -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> MaterialTheme.colorScheme.error.copy(alpha = 0f)
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SnapSpacing.fieldSupportingTextMinHeight)
                .testTag("${testTag}_supporting_text"),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppTextFieldPreview() {
    AppTheme {
        AppTextField(
            value = "jane@email.com",
            onValueChange = {},
            label = "Email Address",
            placeholder = "jane@email.com",
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppTextFieldErrorPreview() {
    AppTheme {
        AppTextField(
            value = "",
            onValueChange = {},
            label = "Email Address",
            placeholder = "jane@email.com",
            isError = true,
            supportingText = "Email is required",
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun AppTextFieldWithPasswordPreview() {
    AppTheme {
        Column(modifier = Modifier.padding(SnapSpacing.xxxl)) {
            AppTextField(
                value = "jane@email.com",
                onValueChange = {},
                label = "Email Address",
                placeholder = "jane@email.com",
            )
            AppPasswordField(
                value = "password123",
                onValueChange = {},
                label = "Password",
            )
        }
    }
}
