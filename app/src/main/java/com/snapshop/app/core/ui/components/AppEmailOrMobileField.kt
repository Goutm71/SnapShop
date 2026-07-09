package com.snapshop.app.core.ui.components

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.snapshop.app.core.common.ContactInputHelper
import com.snapshop.app.core.ui.theme.AppTheme

enum class ContactInputMode {
    EmailOrMobile,
    MobileOnly,
}

@Composable
fun AppEmailOrMobileField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    mode: ContactInputMode = ContactInputMode.EmailOrMobile,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: @Composable (() -> Unit)? = null,
    testTag: String = "email_or_mobile_field",
) {
    val isPhone = when (mode) {
        ContactInputMode.MobileOnly -> true
        ContactInputMode.EmailOrMobile -> ContactInputHelper.isPhoneInput(value)
    }

    val showPhoneIcon = when (mode) {
        ContactInputMode.MobileOnly -> true
        ContactInputMode.EmailOrMobile -> value.isNotBlank() && isPhone
    }
    val showEmailIcon = when (mode) {
        ContactInputMode.MobileOnly -> false
        ContactInputMode.EmailOrMobile -> !showPhoneIcon
    }

    val keyboardType = when {
        mode == ContactInputMode.MobileOnly -> KeyboardType.Phone
        isPhone && value.isNotBlank() -> KeyboardType.Phone
        showEmailIcon -> KeyboardType.Email
        else -> KeyboardType.Text
    }

    AppTextField(
        value = value,
        onValueChange = { input ->
            val sanitized = when (mode) {
                ContactInputMode.MobileOnly -> ContactInputHelper.sanitizePhoneInput(input)
                ContactInputMode.EmailOrMobile -> ContactInputHelper.sanitizeEmailOrMobileInput(input)
            }
            onValueChange(sanitized)
        },
        label = label,
        placeholder = placeholder,
        modifier = modifier,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        keyboardActions = keyboardActions,
        leadingIcon = when {
            showPhoneIcon -> {
                {
                    FieldIconPrefix(
                        icon = Icons.Outlined.Phone,
                        testTag = "${testTag}_phone_icon",
                    )
                }
            }
            showEmailIcon -> {
                {
                    FieldIconPrefix(
                        icon = Icons.Outlined.Email,
                        testTag = "${testTag}_email_icon",
                    )
                }
            }
            else -> null
        },
        trailingIcon = trailingIcon,
        testTag = testTag,
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun AppEmailOrMobileFieldEmailPreview() {
    AppTheme {
        AppEmailOrMobileField(
            value = "jane@email.com",
            onValueChange = {},
            label = "Email/Mobile number",
            placeholder = "Enter email or mobile number",
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun AppEmailOrMobileFieldPhonePreview() {
    AppTheme {
        AppEmailOrMobileField(
            value = "9845632018",
            onValueChange = {},
            label = "Email/Mobile number",
            placeholder = "Enter email or mobile number",
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun AppMobileFieldPreview() {
    AppTheme {
        AppEmailOrMobileField(
            value = "9845632018",
            onValueChange = {},
            label = "Mobile number",
            placeholder = "Enter your mobile number",
            mode = ContactInputMode.MobileOnly,
        )
    }
}
