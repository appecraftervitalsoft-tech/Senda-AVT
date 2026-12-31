package com.senda.launcher.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.cos
import kotlin.math.sin

private data class AvtFireworkBurst(
    val xFrac: Float,
    val yFrac: Float,
    val phaseOffset: Float,
    val radiusFrac: Float,
    val rays: Int,
    val primary: Color,
    val secondary: Color
)

@Composable
fun AvtNewYearFireworks(modifier: Modifier = Modifier) {
    val bursts = remember {
        listOf(
            AvtFireworkBurst(0.20f, 0.22f, 0.00f, 0.17f, 16, Color(0xFFFFD580), Color(0xFFF4A340)),
            AvtFireworkBurst(0.80f, 0.26f, 0.34f, 0.19f, 18, Color(0xFFFF7043), Color(0xFFFFE6B0)),
            AvtFireworkBurst(0.50f, 0.16f, 0.62f, 0.16f, 16, Color(0xFFFFF3DC), Color(0xFFE88528)),
            AvtFireworkBurst(0.16f, 0.42f, 0.80f, 0.14f, 14, Color(0xFFFFAE6B), Color(0xFFFFD580)),
            AvtFireworkBurst(0.84f, 0.44f, 0.18f, 0.15f, 14, Color(0xFFF4A340), Color(0xFFFF8A65))
        )
    }

    val transition = rememberInfiniteTransition(label = "new_year_fireworks")
    val master by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "firework_master"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val minDim = minOf(w, h)
        if (w <= 0f || h <= 0f) return@Canvas

        bursts.forEach { b ->
            val p = (master + b.phaseOffset) % 1f
            val cx = w * b.xFrac
            val targetY = h * b.yFrac

            if (p < 0.26f) {
                // Launch phase: glowing rocket rising toward burst point
                val launchT = p / 0.26f
                val startY = h * 0.78f
                val ry = startY + (targetY - startY) * launchT
                val tailY = (ry + 36f).coerceAtMost(h)
                drawLine(
                    color = b.primary.copy(alpha = 0.55f * (1f - launchT * 0.3f)),
                    start = Offset(cx, ry),
                    end = Offset(cx, tailY),
                    strokeWidth = 3.2f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color(0xFFFFF7E6),
                    radius = 4.2f,
                    center = Offset(cx, ry)
                )
            } else {
                // Explosion phase: radial shimmering trails + embers with slight gravity
                val boomT = (p - 0.26f) / 0.74f
                val eased = 1f - (1f - boomT) * (1f - boomT)
                val maxR = minDim * b.radiusFrac
                val alpha = ((1f - boomT) * 1.15f).coerceIn(0f, 1f)
                val gravity = boomT * boomT * minDim * 0.085f

                // Brief central flash at start of explosion
                if (boomT < 0.16f) {
                    val flashA = (1f - boomT / 0.16f) * 0.7f
                    drawCircle(
                        color = Color(0xFFFFF7E6).copy(alpha = flashA),
                        radius = minDim * 0.045f * (0.6f + boomT * 3f),
                        center = Offset(cx, targetY)
                    )
                }

                for (i in 0 until b.rays) {
                    val angle = (i * 2.0 * Math.PI / b.rays) + (b.phaseOffset * 2.0)
                    val dx = cos(angle).toFloat()
                    val dy = sin(angle).toFloat()
                    val outerR = maxR * eased
                    val innerR = (outerR - maxR * 0.26f).coerceAtLeast(0f)
                    val color = if (i % 2 == 0) b.primary else b.secondary

                    val sx = cx + dx * innerR
                    val sy = targetY + dy * innerR + gravity * 0.65f
                    val ex = cx + dx * outerR
                    val ey = targetY + dy * outerR + gravity

                    drawLine(
                        color = color.copy(alpha = alpha * 0.55f),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = color.copy(alpha = alpha),
                        radius = (3.6f * (1f - boomT * 0.45f)).coerceAtLeast(1.4f),
                        center = Offset(ex, ey)
                    )

                    // Inner secondary ring sparks
                    val midR = outerR * 0.58f
                    drawCircle(
                        color = Color(0xFFFFF3DC).copy(alpha = alpha * 0.7f),
                        radius = 2.0f,
                        center = Offset(cx + dx * midR, targetY + dy * midR + gravity * 0.45f)
                    )
                }
            }
        }
    }
}
