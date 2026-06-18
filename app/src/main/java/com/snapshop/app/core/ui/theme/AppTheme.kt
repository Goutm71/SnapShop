package com.snapshop.app.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = SnapPrimaryButton,
    onPrimary = SnapOnPrimaryButton,
    primaryContainer = PrimaryColor,
    onPrimaryContainer = BaseWhite,
    secondary = SnapTextLink,
    onSecondary = SnapTextPrimary,
    secondaryContainer = SnapSocialButtonBackground,
    onSecondaryContainer = SnapTextPrimary,
    tertiary = SnapTextSecondary,
    onTertiary = BaseWhite,
    background = SnapBackgroundFallback,
    onBackground = SnapTextPrimary,
    surface = SnapSurface,
    onSurface = SnapTextPrimary,
    surfaceVariant = SnapSocialButtonBackground,
    onSurfaceVariant = SnapTextSecondary,
    error = SnapError,
    onError = BaseWhite,
    outline = SnapBorder,
)

private val DarkColorScheme = darkColorScheme(
    primary = SnapPrimaryButton,
    onPrimary = SnapOnPrimaryButton,
    primaryContainer = PrimaryColor,
    onPrimaryContainer = BaseWhite,
    secondary = SnapTextLink,
    onSecondary = SnapDarkBackground,
    secondaryContainer = SnapDarkSurfaceVariant,
    onSecondaryContainer = SnapBackground,
    tertiary = SnapDarkTextSecondary,
    onTertiary = SnapDarkBackground,
    background = SnapDarkBackground,
    onBackground = SnapBackground,
    surface = SnapDarkSurface,
    onSurface = SnapBackground,
    surfaceVariant = SnapDarkSurfaceVariant,
    onSurfaceVariant = SnapDarkTextSecondary,
    error = SnapError,
    onError = BaseWhite,
    outline = SnapDarkBorder,
)

@Composable
fun AppTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SnapShopTypography,
        shapes = SnapShopShapes,
        content = content,
    )
}

@Deprecated(
    message = "Use AppTheme instead",
    replaceWith = ReplaceWith("AppTheme(darkTheme, dynamicColor, content)"),
)
@Composable
fun SnapShopTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    AppTheme(
        darkTheme = darkTheme,
        dynamicColor = dynamicColor,
        content = content,
    )
}
