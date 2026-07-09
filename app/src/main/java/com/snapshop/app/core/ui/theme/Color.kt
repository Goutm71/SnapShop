package com.snapshop.app.core.ui.theme

import androidx.compose.ui.graphics.Color

// Figma variable tokens
val PrimaryColor = Color(0xFF40007F)
val BaseWhite = Color(0xFFFFFFFF)
const val BaseWhiteArgb = 0xFFFFFFFF.toInt()
val Slate700 = Color(0xFF334155)

// Brand & surface
/** CSS fallback layer under the app gradient (`#FFF`). */
val SnapBackgroundFallback = BaseWhite
val SnapGradientStart = Color(0xFFFFF7F6)
val SnapGradientEnd = Color(0xFFFFF5FF)
val SnapBackground = SnapBackgroundFallback
val SnapSplashGradientStart = SnapGradientStart
val SnapSplashGradientEnd = SnapGradientEnd
val SnapSurface = Color(0xFFFFFFFF)

// Text
val SnapTextPrimary = Color(0xFF1A0A2E)
val SnapTextSecondary = Color(0xFF7B6A99)
val SnapTextPlaceholder = Color(0xFFB0A0C8)
val SnapTextLink = Color(0xFFA78BFA)
val SnapSplashTagline = Color(0xFF4B5565)

// Interactive
val SnapPrimaryButton = Color(0xFF7F56D9)
val SnapOnPrimaryButton = Color(0xFFFFFFFF)
val SnapOrangeCTA = Color(0xFFFA5E2D)
val SnapOrangeCTADisabled = Color(0xFFF8A48C)
val SnapMembershipOrange = Color(0xFFFF7832)
val SnapProfileFreeBadgeBackground = Color(0xFFFFF4ED)
val SnapProfileFreeBadgeText = Color(0xFFFF7832)
val SnapProfileSubscribedBadgeBackground = Color(0xFFDCFCE7)
val SnapProfileSubscribedBadgeText = Color(0xFF15803D)
val SnapProfilePlanCardBackground = Color(0xFFF5EFFF)

// Borders & dividers
val SnapBorder = Color(0xFFE4D0F5)

// Social
val SnapSocialButtonBackground = Color(0xFFE6DEF8)

// Semantic
val SnapError = Color(0xFFE53935)
val SnapSuccess = Color(0xFF43A047)
val SnapWarning = Color(0xFFFFA000)

// Gray modern (Figma)
val GrayModern200 = Color(0xFFE3E8EF)
val GrayModern400 = Color(0xFF9AA4B2)
val GrayModern500 = Color(0xFF697586)
val GrayModern600 = Color(0xFF4B5565)
val GrayModern700 = Color(0xFF364152)
val GrayModern900 = Color(0xFF121926)
val GrayModern950 = Color(0xFF0D121C)

// Brand accents
val Brand700 = Color(0xFF6941C6)
val BrandSecondary400 = Color(0xFFD8A7E5)

// Camera overlay (Figma node 4002:338)
val CameraControlBackground = Color(0x26FFFFFF)
val CameraOverlayScrim = Color(0x80000000)

// Confirm photo (Figma node 4002:373)
val GrayNeutral900 = Color(0xFF111927)
val SegmentControlBackground = Color(0x0D000000)
val ConfirmQuotaText = Color(0xFF5D3FD3)
val ConfirmQuotaBackground = Color(0x1A5D3FD3)
val ConfirmQuotaBorder = Color(0x335D3FD3)
val ConfirmBackButtonBackground = Color(0x147C3AED)

// Brand scale (Figma)
val Brand600 = Color(0xFF7F56D9)
val Brand100 = Color(0xFFF4EBFF)
val Brand200 = Color(0xFFE9D7FE)

// Searching (Figma node 4002:397)
val Green500 = Color(0xFF16B364)
val SearchingProgressCardBackground = Color(0xA6FFFFFF)
val SearchingScanOverlay = Color(0x367F56D9)
val SearchingLogoBorder = PrimaryColor

// Search result (Figma node 4002:444)
val SearchResultCloseBackground = Color(0x26FFFFFF)
val SearchResultPriceCardBackground = Brand100
val SearchResultPriceCardBorder = Brand200

// Dark theme
val SnapDarkBackground = Color(0xFF1A0A2E)
val SnapDarkSurface = Color(0xFF2A1F4A)
val SnapDarkSurfaceVariant = Color(0xFF3D2E5C)
val SnapDarkBorder = Color(0xFF5C4A7A)
val SnapDarkTextSecondary = Color(0xFFB0A0C8)
