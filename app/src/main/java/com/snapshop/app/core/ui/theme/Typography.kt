package com.snapshop.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.snapshop.app.R

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

val Fraunces = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

// Figma typography styles
val SnapAuthTitleStyle = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 28.8.sp,
)

val SnapAuthDescriptionStyle = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 23.8.sp,
)

val SnapHeadlineStyle = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.Bold,
    fontSize = 26.sp,
    lineHeight = 31.2.sp,
)

val SnapSubtitleStyle = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 16.8.sp,
)

val SnapFieldLabelStyle = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    lineHeight = 14.4.sp,
    letterSpacing = 0.96.sp,
)

val SnapFieldTextStyle = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 18.sp,
)

val SnapButtonTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp,
    lineHeight = 24.sp,
)

val SnapLinkStyle = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.SemiBold,
    fontSize = 13.sp,
    lineHeight = 15.6.sp,
)

val SnapBodySmallStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 14.4.sp,
)

val SnapBodySmallBoldStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    lineHeight = 14.4.sp,
)

val SnapDividerTextStyle = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 14.4.sp,
)

val SnapSplashTaglineStyle = TextStyle(
    fontFamily = Fraunces,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    letterSpacing = (-0.18).sp,
)

val SnapHomeTitleStyle = TextStyle(
    fontFamily = Fraunces,
    fontWeight = FontWeight.SemiBold,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    letterSpacing = (-0.15).sp,
)

val SnapHomeSubtitleStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 22.sp,
)

val SnapQuotaTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
)

val SnapHomeLabelStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 12.979.sp,
)

val SnapBottomNavLabelStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 10.sp,
    lineHeight = 12.sp,
)

val SnapCameraTitleStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 22.sp,
)

val SnapConfirmTitleStyle = TextStyle(
    fontFamily = Fraunces,
    fontWeight = FontWeight.SemiBold,
    fontSize = 22.sp,
    lineHeight = 24.sp,
)

val SnapConfirmScopeLabelStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
)

val SnapQuotaBadgeStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Bold,
    fontSize = 8.sp,
    lineHeight = 15.sp,
    letterSpacing = 1.sp,
)

val SnapSegmentSelectedStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 13.333.sp,
    lineHeight = 18.sp,
    letterSpacing = (-0.08).sp,
)

val SnapSegmentUnselectedStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 13.333.sp,
    lineHeight = 18.sp,
    letterSpacing = (-0.08).sp,
)

val SnapSearchingStatusStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 24.sp,
)

val SnapSearchingProgressTextStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
)

val SnapSearchingCounterStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 11.5.sp,
)

val SnapSearchResultVendorStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp,
)

val SnapSearchResultTitleStyle = TextStyle(
    fontFamily = Fraunces,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp,
)

val SnapSearchResultDescriptionStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp,
)

val SnapSearchResultReadMoreStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 15.sp,
)

val SnapSearchResultPriceStyle = TextStyle(
    fontFamily = Fraunces,
    fontWeight = FontWeight.SemiBold,
    fontSize = 24.sp,
)

val SnapSearchResultPriceLabelStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
)

val SnapSearchResultDisclaimerStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
)

val SnapShopTypography = Typography(
    displayLarge = SnapHeadlineStyle.copy(fontSize = 57.sp, lineHeight = 64.sp),
    displayMedium = SnapHeadlineStyle.copy(fontSize = 45.sp, lineHeight = 52.sp),
    headlineLarge = SnapHeadlineStyle,
    headlineMedium = SnapHeadlineStyle.copy(fontSize = 28.sp, lineHeight = 33.6.sp),
    headlineSmall = SnapHeadlineStyle.copy(fontSize = 24.sp, lineHeight = 28.8.sp),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 26.4.sp,
    ),
    titleMedium = SnapFieldLabelStyle.copy(fontSize = 16.sp, letterSpacing = 0.15.sp),
    titleSmall = SnapFieldLabelStyle.copy(fontSize = 14.sp, letterSpacing = 0.1.sp),
    bodyLarge = SnapFieldTextStyle.copy(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = SnapSubtitleStyle,
    bodySmall = SnapDividerTextStyle,
    labelLarge = SnapButtonTextStyle,
    labelMedium = SnapFieldLabelStyle,
    labelSmall = SnapDividerTextStyle.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
)
