package com.snapshop.app.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.insets.snapStatusBarPadding
import com.snapshop.app.core.ui.layout.SnapContentContainer
import com.snapshop.app.core.ui.theme.SnapSpacing

@Composable
fun AuthFlowScaffold(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "auth_flow_scaffold",
    content: @Composable ColumnScope.() -> Unit,
) {
    SnapContentContainer(
        modifier = modifier,
        maxWidth = SnapSpacing.authContentMaxWidth,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .snapStatusBarPadding()
                .snapNavigationBarPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SnapSpacing.authHorizontalPadding)
                .padding(top = SnapSpacing.xxxl, bottom = SnapSpacing.xxxl)
                .testTag(testTag),
        ) {
            AppBackButton(onClick = onBackClick)
            Spacer(modifier = Modifier.height(SnapSpacing.authHeaderTopGap))
            content()
        }
    }
}
