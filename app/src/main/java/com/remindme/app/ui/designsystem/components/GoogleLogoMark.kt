package com.remindme.app.ui.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.remindme.app.ui.designsystem.tokens.SizeTokens

// Official Google "G" brand mark trademark palette (must remain constant across themes).
private val GoogleRed = Color(0xFFEA4335)
private val GoogleYellow = Color(0xFFFBBC05)
private val GoogleGreen = Color(0xFF34A853)
private val GoogleBlue = Color(0xFF4285F4)

@Composable
fun GoogleLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = SizeTokens.iconLg
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.22f
        val rect = Rect(
            left = strokeWidth / 2,
            top = strokeWidth / 2,
            right = w - strokeWidth / 2,
            bottom = h - strokeWidth / 2
        )

        drawArc(
            color = GoogleRed,
            startAngle = -45f,
            sweepAngle = -90f,
            useCenter = false,
            topLeft = Offset(rect.left, rect.top),
            size = Size(rect.width, rect.height),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = GoogleYellow,
            startAngle = -135f,
            sweepAngle = -60f,
            useCenter = false,
            topLeft = Offset(rect.left, rect.top),
            size = Size(rect.width, rect.height),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = GoogleGreen,
            startAngle = 165f,
            sweepAngle = -100f,
            useCenter = false,
            topLeft = Offset(rect.left, rect.top),
            size = Size(rect.width, rect.height),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = GoogleBlue,
            startAngle = 66f,
            sweepAngle = -66f,
            useCenter = false,
            topLeft = Offset(rect.left, rect.top),
            size = Size(rect.width, rect.height),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawRect(
            color = GoogleBlue,
            topLeft = Offset(w / 2, h / 2 - strokeWidth / 2),
            size = Size(w / 2, strokeWidth)
        )
    }
}
