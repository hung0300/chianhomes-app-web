package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class BlossomPetal(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val speed: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val spinSpeed: Float,
    val colorIndex: Int,
    val alpha: Float,
)

private data class FallingStar(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val speedY: Float,
    val twinkleFreq: Float,
    val phase: Float,
    val alpha: Float,
    val isGold: Boolean,
)

private data class ShootingStarSeed(
    val startXFrac: Float,
    val startYFrac: Float,
    val lengthFrac: Float,
    val cycleSec: Float,
    val offsetSec: Float,
)

/**
 * Purely decorative ambient seasonal overlay with zero touch interception.
 * - Light theme: soft falling peach blossom petals (hoa đào).
 * - Dark theme: gentle twinkling/falling stars and occasional shooting stars.
 */
@Composable
fun SeasonalOverlay(
    isDarkMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val petals = remember {
        val rng = Random(2026)
        List(22) {
            BlossomPetal(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusDp = 4.2f + rng.nextFloat() * 4.4f,
                speed = 0.022f + rng.nextFloat() * 0.026f,
                swayAmp = 0.022f + rng.nextFloat() * 0.032f,
                swayFreq = 0.55f + rng.nextFloat() * 0.65f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                spinSpeed = (if (rng.nextBoolean()) 1f else -1f) * (18f + rng.nextFloat() * 34f),
                colorIndex = rng.nextInt(3),
                alpha = 0.42f + rng.nextFloat() * 0.34f,
            )
        }
    }

    val stars = remember {
        val rng = Random(938)
        List(30) {
            FallingStar(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusDp = 1.0f + rng.nextFloat() * 1.9f,
                speedY = 0.012f + rng.nextFloat() * 0.028f,
                twinkleFreq = 1.2f + rng.nextFloat() * 2.2f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.28f + rng.nextFloat() * 0.52f,
                isGold = rng.nextFloat() < 0.38f,
            )
        }
    }

    val shootingSeeds = remember {
        listOf(
            ShootingStarSeed(startXFrac = 0.12f, startYFrac = 0.05f, lengthFrac = 0.16f, cycleSec = 7.5f, offsetSec = 0.8f),
            ShootingStarSeed(startXFrac = 0.52f, startYFrac = 0.10f, lengthFrac = 0.18f, cycleSec = 9.2f, offsetSec = 4.1f),
        )
    }

    val petalPalette = remember {
        listOf(
            Color(0xFFF6A7BC), // warm peach pink
            Color(0xFFFBC8D6), // soft blossom pink
            Color(0xFFEE8AA6), // deeper hoa đào accent
        )
    }

    var timeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.06f)
                    timeSec += dt
                }
                lastNanos = frameNanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        if (isDarkMode) {
            // Soft drifting & twinkling stars
            stars.forEach { star ->
                val yNorm = ((star.yFrac + timeSec * star.speedY) % 1.08f) - 0.04f
                val xNorm = (star.xFrac + sin(timeSec * 0.35f + star.phase) * 0.008f + 1f) % 1f
                val twinkle = 0.55f + 0.45f * sin(timeSec * star.twinkleFreq + star.phase)
                val finalAlpha = (star.alpha * twinkle).coerceIn(0.08f, 0.85f)
                val baseColor = if (star.isGold) Color(0xFFFFDF9B) else Color(0xFFFFF8EE)
                val r = star.radiusDp * density
                val center = Offset(xNorm * w, yNorm * h)

                drawCircle(
                    color = baseColor.copy(alpha = finalAlpha * 0.28f),
                    radius = r * 2.5f,
                    center = center,
                )
                drawCircle(
                    color = baseColor.copy(alpha = finalAlpha),
                    radius = r,
                    center = center,
                )
            }

            // Periodic diagonal shooting stars
            shootingSeeds.forEach { seed ->
                val t = (timeSec + seed.offsetSec) % seed.cycleSec
                val activeDur = 1.05f
                if (t < activeDur) {
                    val p = t / activeDur
                    val fade = sin(p * PI.toFloat()).coerceIn(0f, 1f)
                    val headX = (seed.startXFrac + p * 0.36f) * w
                    val headY = (seed.startYFrac + p * 0.22f) * h
                    val tailLen = seed.lengthFrac * w.coerceAtMost(h * 0.9f)
                    val tailX = headX - tailLen * 0.84f
                    val tailY = headY - tailLen * 0.54f

                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0x00FFF0C8),
                                Color(0xFFFFE6AE).copy(alpha = fade * 0.68f),
                            ),
                            start = Offset(tailX, tailY),
                            end = Offset(headX, headY),
                        ),
                        start = Offset(tailX, tailY),
                        end = Offset(headX, headY),
                        strokeWidth = 2.1f * density,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = Color(0xFFFFF8E8).copy(alpha = fade * 0.92f),
                        radius = 2.2f * density,
                        center = Offset(headX, headY),
                    )
                }
            }
        } else {
            // Soft falling peach blossom petals (hoa đào) on light theme
            val petalPath = Path()
            petals.forEach { petal ->
                val yNorm = ((petal.yFrac + timeSec * petal.speed) % 1.12f) - 0.06f
                val sway = sin(timeSec * petal.swayFreq + petal.phase) * petal.swayAmp
                val drift = cos(timeSec * 0.22f + petal.phase) * 0.014f
                val xNorm = (petal.xFrac + sway + drift + 1f) % 1f
                val cx = xNorm * w
                val cy = yNorm * h
                val r = petal.radiusDp * density
                val angle = (petal.phase * 57.3f + timeSec * petal.spinSpeed) % 360f
                val color = petalPalette[petal.colorIndex].copy(alpha = petal.alpha)

                // Classic notched peach blossom petal silhouette
                petalPath.reset()
                petalPath.moveTo(cx, cy - r * 0.55f)
                petalPath.cubicTo(cx + r * 0.85f, cy - r * 1.1f, cx + r * 0.95f, cy + r * 0.45f, cx, cy + r * 0.95f)
                petalPath.cubicTo(cx - r * 0.95f, cy + r * 0.45f, cx - r * 0.85f, cy - r * 1.1f, cx, cy - r * 0.55f)
                petalPath.close()

                rotate(degrees = angle, pivot = Offset(cx, cy)) {
                    drawPath(path = petalPath, color = color)
                    drawCircle(
                        color = Color(0xFFFFF5F8).copy(alpha = petal.alpha * 0.55f),
                        radius = r * 0.22f,
                        center = Offset(cx, cy - r * 0.12f),
                    )
                }
            }
        }
    }
}
