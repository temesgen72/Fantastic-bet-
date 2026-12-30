package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.ui.theme.GoldBright
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-quality animated image with slow Ken Burns cinema zoom/pan, diagonal shimmer sweep,
 * and floating ambient golden spark particles.
 */
@Composable
fun AnimatedCinemaImage(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    phaseOffset: Float = 0f,
    enableShimmer: Boolean = true,
    enableParticles: Boolean = false,
    alpha: Float = 1f
) {
    val infinite = rememberInfiniteTransition(label = "cinema_img")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns"
    )
    val shimmer by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    val particlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particles"
    )

    val wave = ((progress + phaseOffset) % 1f)
    val scale = 1.04f + 0.11f * wave
    val transX = (wave - 0.5f) * 20f
    val transY = (0.5f - wave) * 10f

    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null

    Box(modifier = modifier) {
        AsyncImage(
            model = resId,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = transX
                    translationY = transY
                    this.alpha = alpha
                }
        )

        if (enableShimmer) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val offset = ((shimmer + phaseOffset * 0.4f) % 2.2f) - 0.6f
                val startX = w * offset
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.08f),
                            GoldBright.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        start = Offset(startX - w * 0.25f, 0f),
                        end = Offset(startX + w * 0.25f, h)
                    )
                )
            }
        }

        if (enableParticles) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                for (i in 0 until 14) {
                    val base = (i * 0.67f) + phaseOffset
                    val x = w * (((i * 0.17f + 0.08f) + sin(particlePhase + base) * 0.03f) % 1f)
                    val y = h * (1f - (((particlePhase / (Math.PI * 2.0).toFloat()) + base * 0.3f) % 1f))
                    val glowAlpha = (0.28f + 0.35f * sin(particlePhase * 2f + i).toFloat()).coerceIn(0.08f, 0.72f)
                    val radius = 2.5f + (i % 3) * 1.6f
                    drawCircle(
                        color = if (i % 2 == 0) GoldBright.copy(alpha = glowAlpha) else Color(0xFF22E59B).copy(alpha = glowAlpha),
                        radius = radius,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = glowAlpha * 0.55f),
                        radius = radius * 0.45f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

/**
 * Ambient animated background artwork for active game arenas (subtle dimmed Ken Burns + particles).
 */
@Composable
fun AnimatedGameBackdrop(
    artworkRes: Int?,
    modifier: Modifier = Modifier
) {
    if (artworkRes == null) return
    AnimatedCinemaImage(
        resId = artworkRes,
        contentDescription = "",
        enableShimmer = false,
        enableParticles = true,
        alpha = 0.22f,
        modifier = modifier.fillMaxSize()
    )
}
