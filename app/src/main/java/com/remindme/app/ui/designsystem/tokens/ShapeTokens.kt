package com.remindme.app.ui.designsystem.tokens

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

object ShapeTokens {
    val extraSmall = RoundedCornerShape(8.dp)
    val small = RoundedCornerShape(12.dp)
    val medium = RoundedCornerShape(16.dp)
    val large = RoundedCornerShape(24.dp)
    val largeIncreased = RoundedCornerShape(26.dp)
    val extraLarge = RoundedCornerShape(28.dp)
    val extraLargeIncreased = RoundedCornerShape(32.dp)
    val extraExtraLarge = RoundedCornerShape(36.dp)
    val pill: Shape = CircleShape
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val RemindMeShapes = Shapes(
    extraSmall = ShapeTokens.extraSmall,
    small = ShapeTokens.small,
    medium = ShapeTokens.medium,
    large = ShapeTokens.large,
    extraLarge = ShapeTokens.extraLarge,
    largeIncreased = ShapeTokens.largeIncreased,
    extraLargeIncreased = ShapeTokens.extraLargeIncreased,
    extraExtraLarge = ShapeTokens.extraExtraLarge
)
