package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.BulbColorPreset
import com.example.ui.theme.BulbBaseMetal
import com.example.ui.theme.BulbOffFilament
import com.example.ui.theme.BulbOffGlass

@Composable
fun LightBulbView(
    isLit: Boolean,
    preset: BulbColorPreset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glowProgress by animateFloatAsState(
        targetValue = if (isLit) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "bulbGlowProgress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulseGlow")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bulbPulseAlpha"
    )

    val currentGlowColor by animateColorAsState(
        targetValue = if (isLit) preset.primaryColor else Color.Transparent,
        animationSpec = tween(200),
        label = "glowColor"
    )

    Box(
        modifier = modifier
            .testTag("interactive_lightbulb")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val centerX = canvasWidth / 2f
            val centerY = canvasHeight * 0.44f

            val bulbRadius = minOf(canvasWidth, canvasHeight) * 0.28f

            // 1. Draw Exterior Halo Glow when lit
            if (glowProgress > 0.01f) {
                val haloRadius = bulbRadius * (1.8f + 0.3f * glowProgress * (if (isLit) pulseAlpha else 1f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            preset.primaryColor.copy(alpha = 0.45f * glowProgress),
                            preset.glowColor.copy(alpha = 0.22f * glowProgress),
                            preset.glowColor.copy(alpha = 0.08f * glowProgress),
                            Color.Transparent
                        ),
                        center = Offset(centerX, centerY),
                        radius = haloRadius
                    ),
                    radius = haloRadius,
                    center = Offset(centerX, centerY)
                )
            }

            // 2. Bulb Glass Contour Path
            val bulbPath = Path().apply {
                val neckTopY = centerY + bulbRadius * 0.65f
                val neckBottomY = centerY + bulbRadius * 1.35f
                val neckHalfWidth = bulbRadius * 0.46f

                // Top dome arc
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        left = centerX - bulbRadius,
                        top = centerY - bulbRadius,
                        right = centerX + bulbRadius,
                        bottom = centerY + bulbRadius
                    ),
                    startAngleDegrees = 145f,
                    sweepAngleDegrees = 250f,
                    forceMoveTo = true
                )

                // Right taper to neck
                cubicTo(
                    x1 = centerX + bulbRadius * 0.85f,
                    y1 = centerY + bulbRadius * 0.6f,
                    x2 = centerX + neckHalfWidth * 1.15f,
                    y2 = neckTopY,
                    x3 = centerX + neckHalfWidth,
                    y3 = neckBottomY
                )

                // Bottom of glass neck
                lineTo(centerX - neckHalfWidth, neckBottomY)

                // Left taper from neck back to dome
                cubicTo(
                    x1 = centerX - neckHalfWidth * 1.15f,
                    y1 = neckTopY,
                    x2 = centerX - bulbRadius * 0.85f,
                    y2 = centerY + bulbRadius * 0.6f,
                    x3 = centerX - bulbRadius * kotlin.math.cos(Math.toRadians(35.0)).toFloat(),
                    y3 = centerY + bulbRadius * kotlin.math.sin(Math.toRadians(35.0)).toFloat()
                )
                close()
            }

            // Glass Body Fill
            if (glowProgress > 0.01f) {
                drawPath(
                    path = bulbPath,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            preset.coreColor.copy(alpha = 0.95f * glowProgress),
                            preset.primaryColor.copy(alpha = 0.90f * glowProgress),
                            preset.glowColor.copy(alpha = 0.80f * glowProgress)
                        ),
                        center = Offset(centerX, centerY),
                        radius = bulbRadius * 1.2f
                    )
                )
            } else {
                drawPath(
                    path = bulbPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            BulbOffGlass.copy(alpha = 0.85f),
                            BulbOffGlass.copy(alpha = 0.95f),
                            Color(0xFF181F2C)
                        ),
                        startY = centerY - bulbRadius,
                        endY = centerY + bulbRadius * 1.35f
                    )
                )
            }

            // Glass Outline Rim
            drawPath(
                path = bulbPath,
                color = if (glowProgress > 0.05f) preset.coreColor.copy(alpha = 0.7f) else Color(0xFF3E4C66),
                style = Stroke(width = 2.5f.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // 3. Filament and Electrodes inside
            val filamentColor = if (glowProgress > 0.05f) {
                preset.coreColor
            } else {
                BulbOffFilament
            }

            val supportY1 = centerY + bulbRadius * 0.9f
            val supportY2 = centerY - bulbRadius * 0.05f
            val supportLeftX = centerX - bulbRadius * 0.22f
            val supportRightX = centerX + bulbRadius * 0.22f

            // Support Wires
            drawLine(
                color = if (glowProgress > 0.05f) preset.primaryColor else BulbOffFilament,
                start = Offset(supportLeftX, supportY1),
                end = Offset(supportLeftX, supportY2),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = if (glowProgress > 0.05f) preset.primaryColor else BulbOffFilament,
                start = Offset(supportRightX, supportY1),
                end = Offset(supportRightX, supportY2),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Tungsten Filament Coil (M-shaped zig-zag)
            val filamentPath = Path().apply {
                moveTo(supportLeftX, supportY2)
                lineTo(centerX - bulbRadius * 0.12f, supportY2 - bulbRadius * 0.35f)
                lineTo(centerX, supportY2 - bulbRadius * 0.15f)
                lineTo(centerX + bulbRadius * 0.12f, supportY2 - bulbRadius * 0.35f)
                lineTo(supportRightX, supportY2)
            }

            if (glowProgress > 0.05f) {
                // Filament Glow Aura
                drawPath(
                    path = filamentPath,
                    color = preset.primaryColor,
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            drawPath(
                path = filamentPath,
                color = filamentColor,
                style = Stroke(
                    width = if (glowProgress > 0.05f) 3.5f.dp.toPx() else 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Glass Specular Arc Reflection (Top Left Gloss)
            if (glowProgress < 0.8f) {
                val glossAlpha = 0.35f * (1f - glowProgress)
                drawArc(
                    color = Color.White.copy(alpha = glossAlpha),
                    startAngle = 200f,
                    sweepAngle = 60f,
                    useCenter = false,
                    topLeft = Offset(centerX - bulbRadius * 0.82f, centerY - bulbRadius * 0.82f),
                    size = Size(bulbRadius * 1.64f, bulbRadius * 1.64f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 4. Screw Base (Threaded Metal Socket)
            val baseTopY = centerY + bulbRadius * 1.35f
            val baseHalfWidth = bulbRadius * 0.44f
            val threadHeight = bulbRadius * 0.12f

            for (i in 0..2) {
                val threadY = baseTopY + i * (threadHeight * 1.15f)
                val threadRect = Path().apply {
                    moveTo(centerX - baseHalfWidth + i * 1.5f, threadY)
                    lineTo(centerX + baseHalfWidth - i * 1.5f, threadY)
                    lineTo(centerX + baseHalfWidth - (i + 1) * 1.5f, threadY + threadHeight)
                    lineTo(centerX - baseHalfWidth + (i + 1) * 1.5f, threadY + threadHeight)
                    close()
                }
                drawPath(
                    path = threadRect,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF475569),
                            BulbBaseMetal,
                            Color(0xFF94A3B8),
                            BulbBaseMetal,
                            Color(0xFF334155)
                        ),
                        startX = centerX - baseHalfWidth,
                        endX = centerX + baseHalfWidth
                    )
                )
                drawPath(
                    path = threadRect,
                    color = Color(0xFF1E293B),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Bottom Contact Point (Brass Pin)
            val contactTopY = baseTopY + 3 * (threadHeight * 1.15f)
            val contactPath = Path().apply {
                moveTo(centerX - baseHalfWidth * 0.45f, contactTopY)
                lineTo(centerX + baseHalfWidth * 0.45f, contactTopY)
                cubicTo(
                    x1 = centerX + baseHalfWidth * 0.45f,
                    y1 = contactTopY + threadHeight * 1.2f,
                    x2 = centerX - baseHalfWidth * 0.45f,
                    y2 = contactTopY + threadHeight * 1.2f,
                    x3 = centerX - baseHalfWidth * 0.45f,
                    y3 = contactTopY
                )
                close()
            }
            drawPath(
                path = contactPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF475569), Color(0xFF1E293B)),
                    startY = contactTopY,
                    endY = contactTopY + threadHeight * 1.2f
                )
            )
        }
    }
}
