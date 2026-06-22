package com.snapshop.app.wear.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Matches phone app tokens from core/ui/theme/Color.kt
val WearPrimaryButton = Color(0xFF7F56D9)
val WearOnPrimaryButton = Color(0xFFFFFFFF)
val WearPrimaryDark = Color(0xFF40007F)
val WearSecondarySurface = Color(0xFFE6DEF8)
val WearBorder = Color(0xFFE4D0F5)
val WearTextLink = Color(0xFFA78BFA)

val WearBackground = Color(0xFF0E0A16)
val WearSurface = Color(0xFF1A1228)
val WearSurfaceVariant = Color(0xFF2A2040)
val WearOnSurface = Color(0xFFF3EEFF)
val WearOnSurfaceMuted = Color(0xFFB8AED4)

// Legacy aliases
val WearPrimary = WearPrimaryButton
val WearPrimaryLight = WearTextLink
val WearOnPrimary = WearOnPrimaryButton

object WearSpacing {
    val buttonHeight = 44.dp
    val buttonHeightMultiline = 48.dp
    val buttonHeightCompact = 40.dp
    val listItemHeight = 44.dp
    val recentItemMinHeight = 34.dp
    val buttonCornerRadius = 12.dp
    val recentItemCornerRadius = 10.dp
    val buttonHorizontalPadding = 12.dp
    val recentItemHorizontalPadding = 10.dp
    val recentItemVerticalPadding = 7.dp
    val buttonIconSize = 14.dp
    val listIconBadgeSize = 26.dp
    val listIconSize = 14.dp
    val recentIconBadgeSize = 22.dp
    val recentIconSize = 12.dp
    val recentListSpacing = 8.dp
}
