package com.snapshop.app.feature.profile.edit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapshop.app.R
import com.snapshop.app.core.ui.theme.Green500
import com.snapshop.app.core.ui.theme.Inter

@Composable
fun FieldVerifiedIcon(
    isVerified: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = "field_verified_icon",
) {
    Icon(
        imageVector = Icons.Filled.CheckCircle,
        contentDescription = null,
        tint = if (isVerified) Green500 else Color(0xFFACB5BB),
        modifier = modifier
            .size(18.dp)
            .testTag(testTag),
    )
}

@Composable
fun FieldVerifyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "field_verify_button",
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(28.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
            disabledContentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
        ),
    ) {
        Text(
            text = stringResource(R.string.edit_profile_verify),
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
        )
    }
}

@Composable
fun FieldVerificationTrailing(
    isVerified: Boolean,
    showVerifyButton: Boolean,
    onVerifyClick: () -> Unit,
    modifier: Modifier = Modifier,
    verifyEnabled: Boolean = true,
    testTagPrefix: String = "field",
) {
    when {
        showVerifyButton -> FieldVerifyButton(
            onClick = onVerifyClick,
            enabled = verifyEnabled,
            modifier = modifier,
            testTag = "${testTagPrefix}_verify_button",
        )
        else -> FieldVerifiedIcon(
            isVerified = isVerified,
            modifier = modifier,
            testTag = "${testTagPrefix}_verified_icon",
        )
    }
}
