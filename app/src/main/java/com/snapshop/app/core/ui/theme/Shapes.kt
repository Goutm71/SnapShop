package com.snapshop.app.core.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Figma shape tokens
val SnapShapeButton = RoundedCornerShape(SnapSpacing.xl)
val SnapShapeTextField = RoundedCornerShape(SnapSpacing.textFieldRadius)
val SnapShapeSocial = CircleShape

val SnapShopShapes = Shapes(
    extraSmall = RoundedCornerShape(SnapSpacing.lg),
    small = RoundedCornerShape(SnapSpacing.xl),
    medium = SnapShapeTextField,
    large = RoundedCornerShape(SnapSpacing.xxxl),
    extraLarge = RoundedCornerShape(SnapSpacing.xxxl),
)
