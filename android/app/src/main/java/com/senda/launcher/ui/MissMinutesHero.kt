package com.senda.launcher.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Calendar
import kotlinx.coroutines.delay

@Composable
fun MissMinutesHero(
    currentTimeMillis: Long,
    size: Dp = 196.dp,
    speaking: Boolean = false,
    weatherVibe: AvtWeatherVibe = AvtWeatherVibe.NEUTRAL,
    timeState: AvtMissTimeState = AvtMissTimeState.AFTERNOON,
    celebrating: Boolean = false,
    onClick: () -> Unit
) {
    val isAsleep = !celebrating && timeState == AvtMissTimeState.ASLEEP && !speaking
    val isSleepy = !celebrating && (timeState == AvtMissTimeState.SLEEPY || (timeState == AvtMissTimeState.ASLEEP && speaking))
    val infinite = rememberInfiniteTransition(label = "miss_minutes")
    val floatY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val waveDeg by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveDeg"
    )
    val weatherPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "weatherPhase"
    )
    val shiverX by infinite.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 140),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shiverX"
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3400L)
            isBlinking = true
            delay(145L)
            isBlinking = false
        }
    }

    val cal = remember(currentTimeMillis) {
        Calendar.getInstance().apply {
            timeInMillis = if (currentTimeMillis > 0L) currentTimeMillis else System.currentTimeMillis()
        }
    }
    val seconds = cal.get(Calendar.SECOND)
    val minutes = cal.get(Calendar.MINUTE)
    val hours = cal.get(Calendar.HOUR)
    val secondAngle = seconds * 6f
    val minuteAngle = minutes * 6f + seconds * 0.1f
    val hourAngle = hours * 30f + minutes * 0.5f

    val interaction = remember { MutableInteractionSource() }
    val leftLeg = remember { Path() }
    val leftShoe = remember { Path() }
    val rightLeg = remember { Path() }
    val rightShoe = remember { Path() }
    val leftArm = remember { Path() }
    val leftGlove = remember { Path() }
    val rightArm = remember { Path() }
    val rightGlove = remember { Path() }
    val leftBrow = remember { Path() }
    val rightBrow = remember { Path() }
    val mouthPath = remember { Path() }
    val tonguePath = remember { Path() }
    val eyeHighlight = remember { Path() }

    val boltPath = remember { Path() }

    val zzzPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "zzzPhase"
    )

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                translationY = when {
                    isAsleep -> floatY * 0.45f
                    isSleepy -> floatY * 0.65f
                    else -> floatY
                }
                translationX = if (weatherVibe == AvtWeatherVibe.SNOW && !isAsleep) shiverX else 0f
            }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = minOf(this.size.width, this.size.height) / 240f
            if (s <= 0f) return@Canvas
            val ink = Color(0xFF241509)
            val cream = Color(0xFFFFF3DC)
            val shoeCream = Color(0xFFF7DFB3)

            // Weather & time-of-day reactive halo glow behind clock body
            val haloColor = when {
                celebrating -> Color(0x88FFD07A)
                isAsleep -> Color(0x2E73634B)
                isSleepy -> Color(0x3DB07538)
                weatherVibe == AvtWeatherVibe.SUNNY -> Color(0x70FFA938)
                weatherVibe == AvtWeatherVibe.RAIN || weatherVibe == AvtWeatherVibe.STORM -> Color(0x475E88A8)
                weatherVibe == AvtWeatherVibe.SNOW -> Color(0x52CBE6F7)
                weatherVibe == AvtWeatherVibe.CLOUDY || weatherVibe == AvtWeatherVibe.FOG -> Color(0x3D9E8E76)
                else -> Color(0x55E88528)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(haloColor, haloColor.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(120f * s, 118f * s),
                    radius = 114f * s
                ),
                radius = 114f * s,
                center = Offset(120f * s, 118f * s)
            )

            // Background ambient weather effects
            when (weatherVibe) {
                AvtWeatherVibe.SUNNY -> {
                    val spin = weatherPhase * 360f
                    for (i in 0 until 12) {
                        rotate(degrees = spin * 0.25f + i * 30f, pivot = Offset(120f * s, 118f * s)) {
                            drawLine(
                                color = Color(0x42FFD07A),
                                start = Offset(120f * s, 26f * s),
                                end = Offset(120f * s, 40f * s),
                                strokeWidth = 3.2f * s,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
                AvtWeatherVibe.CLOUDY -> {
                    val drift = (weatherPhase - 0.5f) * 18f * s
                    listOf(Triple(52f, 44f, 22f), Triple(72f, 40f, 18f), Triple(172f, 52f, 20f), Triple(190f, 48f, 16f)).forEach { (cx, cy, r) ->
                        drawOval(
                            color = Color(0x42D8C9B0),
                            topLeft = Offset((cx - r) * s + drift, (cy - r * 0.55f) * s),
                            size = Size(r * 2f * s, r * 1.1f * s)
                        )
                    }
                }
                AvtWeatherVibe.FOG -> {
                    val shift = (weatherPhase - 0.5f) * 26f * s
                    listOf(58f, 174f, 198f).forEachIndexed { idx, y ->
                        val dir = if (idx % 2 == 0) shift else -shift
                        drawOval(
                            color = Color(0x36D8CCB8),
                            topLeft = Offset(20f * s + dir, y * s),
                            size = Size(200f * s, 18f * s)
                        )
                    }
                }
                else -> {}
            }

            // Left cartoon leg & shoe
            leftLeg.reset()
            leftLeg.moveTo(98f * s, 184f * s)
            leftLeg.cubicTo(95f * s, 196f * s, 92f * s, 206f * s, 90f * s, 214f * s)
            drawPath(leftLeg, ink, style = Stroke(4f * s, cap = StrokeCap.Round))

            leftShoe.reset()
            leftShoe.moveTo(76f * s, 215f * s)
            leftShoe.cubicTo(76f * s, 206f * s, 95f * s, 204f * s, 102f * s, 212f * s)
            leftShoe.cubicTo(104f * s, 219f * s, 80f * s, 223f * s, 76f * s, 215f * s)
            leftShoe.close()
            drawPath(leftShoe, shoeCream)
            drawPath(leftShoe, ink, style = Stroke(3.6f * s, join = StrokeJoin.Round))

            // Right cartoon leg & shoe
            rightLeg.reset()
            rightLeg.moveTo(142f * s, 184f * s)
            rightLeg.cubicTo(145f * s, 196f * s, 148f * s, 206f * s, 150f * s, 214f * s)
            drawPath(rightLeg, ink, style = Stroke(4f * s, cap = StrokeCap.Round))

            rightShoe.reset()
            rightShoe.moveTo(164f * s, 215f * s)
            rightShoe.cubicTo(164f * s, 206f * s, 145f * s, 204f * s, 138f * s, 212f * s)
            rightShoe.cubicTo(136f * s, 219f * s, 160f * s, 223f * s, 164f * s, 215f * s)
            rightShoe.close()
            drawPath(rightShoe, shoeCream)
            drawPath(rightShoe, ink, style = Stroke(3.6f * s, join = StrokeJoin.Round))

            // Left arm (still when asleep, slower when sleepy, waving when awake)
            val armAngle = when {
                celebrating -> waveDeg * 1.45f
                isAsleep -> -18f
                isSleepy -> waveDeg * 0.35f - 6f
                else -> waveDeg
            }
            rotate(degrees = armAngle, pivot = Offset(52f * s, 128f * s)) {
                leftArm.reset()
                leftArm.moveTo(52f * s, 128f * s)
                leftArm.cubicTo(36f * s, 123f * s, 26f * s, 108f * s, 24f * s, 94f * s)
                drawPath(leftArm, ink, style = Stroke(5f * s, cap = StrokeCap.Round))

                translate(left = 22f * s, top = 86f * s) {
                    leftGlove.reset()
                    leftGlove.moveTo(-8f * s, 6f * s)
                    leftGlove.cubicTo(-12f * s, 0f, -10f * s, -11f * s, -4f * s, -11f * s)
                    leftGlove.cubicTo(0f, -11f * s, 0f, -5f * s, 1f * s, -4f * s)
                    leftGlove.cubicTo(1f * s, -10f * s, 5f * s, -15f * s, 9f * s, -13f * s)
                    leftGlove.cubicTo(12f * s, -11f * s, 9f * s, -3f * s, 8f * s, -1f * s)
                    leftGlove.cubicTo(11f * s, -5f * s, 15f * s, -4f * s, 15f * s, 0f)
                    leftGlove.cubicTo(15f * s, 5f * s, 11f * s, 9f * s, 7f * s, 11f * s)
                    leftGlove.cubicTo(4f * s, 14f * s, -6f * s, 14f * s, -8f * s, 6f * s)
                    leftGlove.close()
                    drawPath(leftGlove, cream)
                    drawPath(leftGlove, ink, style = Stroke(3f * s, join = StrokeJoin.Round))
                    drawLine(ink, Offset(-4f * s, 4f * s), Offset(2f * s, 4f * s), 1.8f * s, StrokeCap.Round)
                }
            }

            // Right confident arm & cream glove
            rightArm.reset()
            rightArm.moveTo(188f * s, 128f * s)
            rightArm.cubicTo(202f * s, 132f * s, 210f * s, 144f * s, 212f * s, 156f * s)
            drawPath(rightArm, ink, style = Stroke(5f * s, cap = StrokeCap.Round))

            translate(left = 212f * s, top = 160f * s) {
                rightGlove.reset()
                rightGlove.moveTo(-8f * s, -4f * s)
                rightGlove.cubicTo(-10f * s, 3f * s, -6f * s, 12f * s, 1f * s, 12f * s)
                rightGlove.cubicTo(8f * s, 12f * s, 11f * s, 5f * s, 9f * s, -1f * s)
                rightGlove.cubicTo(8f * s, -6f * s, 4f * s, -9f * s, 0f, -9f * s)
                rightGlove.cubicTo(-4f * s, -9f * s, -7f * s, -7f * s, -8f * s, -4f * s)
                rightGlove.close()
                drawPath(rightGlove, cream)
                drawPath(rightGlove, ink, style = Stroke(3f * s, join = StrokeJoin.Round))
                drawLine(ink, Offset(-3f * s, 1f * s), Offset(3f * s, 1f * s), 1.8f * s, StrokeCap.Round)
            }

            // Clock outer shadow rim
            drawCircle(Color(0x8C592808), radius = 76f * s, center = Offset(120f * s, 122f * s))

            // Main clock face radial gradient
            val center = Offset(120f * s, 118f * s)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFFFFB85C),
                        0.55f to Color(0xFFF08B27),
                        1.0f to Color(0xFFC95E12)
                    ),
                    center = Offset(102f * s, 96f * s),
                    radius = 104f * s
                ),
                radius = 74f * s,
                center = center
            )
            drawCircle(ink, radius = 74f * s, center = center, style = Stroke(5.5f * s))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x58FFE1A3), Color.Transparent),
                    center = Offset(120f * s, 112f * s),
                    radius = 66f * s
                ),
                radius = 66f * s,
                center = center
            )
            drawCircle(Color(0x73FFE6B8), radius = 66f * s, center = center, style = Stroke(1.6f * s))

            // 12 vintage clock hour ticks
            for (i in 0 until 12) {
                val angle = i * 30f
                val isQuarter = i % 3 == 0
                rotate(degrees = angle, pivot = center) {
                    drawLine(
                        color = if (isQuarter) cream else Color(0xFF3C1E0B),
                        start = Offset(120f * s, (if (isQuarter) 54f else 58f) * s),
                        end = Offset(120f * s, (if (isQuarter) 66f else 64f) * s),
                        strokeWidth = (if (isQuarter) 3.4f else 2.2f) * s,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Analog clock hands (hour, minute, cream second)
            rotate(degrees = hourAngle, pivot = center) {
                drawLine(ink.copy(alpha = 0.88f), center, Offset(120f * s, 82f * s), 5.5f * s, StrokeCap.Round)
            }
            rotate(degrees = minuteAngle, pivot = center) {
                drawLine(ink.copy(alpha = 0.88f), center, Offset(120f * s, 68f * s), 3.8f * s, StrokeCap.Round)
            }
            rotate(degrees = secondAngle, pivot = center) {
                drawLine(cream.copy(alpha = 0.9f), Offset(120f * s, 126f * s), Offset(120f * s, 62f * s), 1.8f * s, StrokeCap.Round)
            }

            // Eyebrows (relaxed/lowered when sleepy or asleep)
            val browShift = when {
                isAsleep -> 5f
                isSleepy -> 3.5f
                else -> 0f
            }
            leftBrow.reset()
            leftBrow.moveTo(85f * s, (88f + browShift) * s)
            leftBrow.cubicTo(92f * s, (81f + browShift) * s, 100f * s, (81f + browShift) * s, 107f * s, (85f + browShift) * s)
            drawPath(leftBrow, ink, style = Stroke(3.2f * s, cap = StrokeCap.Round))

            rightBrow.reset()
            rightBrow.moveTo(133f * s, (85f + browShift) * s)
            rightBrow.cubicTo(140f * s, (81f + browShift) * s, 148f * s, (81f + browShift) * s, 155f * s, (88f + browShift) * s)
            drawPath(rightBrow, ink, style = Stroke(3.2f * s, cap = StrokeCap.Round))

            // Eyes: asleep (closed calm arcs), sleepy (drooping half-lids), or awake with blink
            if (isAsleep) {
                listOf(96f, 144f).forEach { ex ->
                    val lidPath = Path().apply {
                        moveTo((ex - 12f) * s, 110f * s)
                        cubicTo((ex - 5f) * s, 118f * s, (ex + 5f) * s, 118f * s, (ex + 12f) * s, 110f * s)
                    }
                    drawPath(lidPath, ink, style = Stroke(3.6f * s, cap = StrokeCap.Round))
                }
            } else {
                val eyeScaleY = when {
                    isBlinking -> 0.12f
                    isSleepy -> 0.58f
                    else -> 1f
                }
                listOf(96f, 144f).forEach { ex ->
                    scale(scaleX = 1f, scaleY = eyeScaleY, pivot = Offset(ex * s, 108f * s)) {
                        drawOval(
                            color = Color(0xFFFFF7E6),
                            topLeft = Offset((ex - 13.5f) * s, (108f - 17f) * s),
                            size = Size(27f * s, 34f * s)
                        )
                        drawOval(
                            color = ink,
                            topLeft = Offset((ex - 13.5f) * s, (108f - 17f) * s),
                            size = Size(27f * s, 34f * s),
                            style = Stroke(3.4f * s)
                        )
                        drawOval(
                            color = ink,
                            topLeft = Offset((ex - 6.2f) * s, (109f - 8f) * s),
                            size = Size(12.4f * s, 16f * s)
                        )
                        eyeHighlight.reset()
                        eyeHighlight.moveTo(ex * s, 109f * s)
                        eyeHighlight.lineTo((ex + 6f) * s, 104.5f * s)
                        eyeHighlight.lineTo((ex + 6f) * s, 110.5f * s)
                        eyeHighlight.close()
                        drawPath(eyeHighlight, Color(0xFFFFF7E6))
                    }
                    if (isSleepy) {
                        // Soft drooping upper eyelid line
                        drawLine(
                            color = ink,
                            start = Offset((ex - 13f) * s, 102f * s),
                            end = Offset((ex + 13f) * s, 102f * s),
                            strokeWidth = 3.2f * s,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Cute eyelashes
            if (!isAsleep) {
                drawLine(ink, Offset(85f * s, 96f * s), Offset(79f * s, 92f * s), 2.4f * s, StrokeCap.Round)
                drawLine(ink, Offset(88f * s, 93f * s), Offset(84f * s, 88f * s), 2.4f * s, StrokeCap.Round)
                drawLine(ink, Offset(155f * s, 96f * s), Offset(161f * s, 92f * s), 2.4f * s, StrokeCap.Round)
                drawLine(ink, Offset(152f * s, 93f * s), Offset(156f * s, 88f * s), 2.4f * s, StrokeCap.Round)
            }

            // Center clock pin
            drawCircle(ink, radius = 4.8f * s, center = center)
            drawCircle(shoeCream, radius = 1.4f * s, center = Offset(118.8f * s, 116.8f * s))

            // Cheek blushes
            drawOval(Color(0x52C94E18), Offset(70f * s, 125.6f * s), Size(16f * s, 8.8f * s))
            drawOval(Color(0x52C94E18), Offset(154f * s, 125.6f * s), Size(16f * s, 8.8f * s))

            // Mouth
            if (speaking) {
                mouthPath.reset()
                mouthPath.moveTo(96f * s, 138f * s)
                mouthPath.cubicTo(112f * s, 143f * s, 128f * s, 143f * s, 144f * s, 138f * s)
                mouthPath.cubicTo(140f * s, 162f * s, 100f * s, 162f * s, 96f * s, 138f * s)
                mouthPath.close()
                drawPath(mouthPath, Color(0xFF3A160B))
                drawPath(mouthPath, ink, style = Stroke(3.2f * s, join = StrokeJoin.Round))

                tonguePath.reset()
                tonguePath.moveTo(107f * s, 155f * s)
                tonguePath.cubicTo(116f * s, 149f * s, 124f * s, 149f * s, 133f * s, 155f * s)
                tonguePath.cubicTo(124f * s, 161f * s, 116f * s, 161f * s, 107f * s, 155f * s)
                tonguePath.close()
                drawPath(tonguePath, Color(0xFFE86E38))
            } else if (isAsleep) {
                // Peaceful little "o" breathing mouth
                drawOval(
                    color = Color(0xFF3A160B),
                    topLeft = Offset(115f * s, 142f * s),
                    size = Size(10f * s, 8f * s)
                )
            } else if (isSleepy) {
                // Soft yawn / tired mouth
                mouthPath.reset()
                mouthPath.moveTo(106f * s, 145f * s)
                mouthPath.cubicTo(114f * s, 142f * s, 126f * s, 142f * s, 134f * s, 145f * s)
                drawPath(mouthPath, ink, style = Stroke(3.8f * s, cap = StrokeCap.Round))
            } else if (celebrating) {
                mouthPath.reset()
                mouthPath.moveTo(90f * s, 135f * s)
                mouthPath.cubicTo(110f * s, 141f * s, 130f * s, 141f * s, 150f * s, 135f * s)
                mouthPath.cubicTo(144f * s, 164f * s, 96f * s, 164f * s, 90f * s, 135f * s)
                mouthPath.close()
                drawPath(mouthPath, Color(0xFF3A160B))
                drawPath(mouthPath, ink, style = Stroke(3.2f * s, join = StrokeJoin.Round))

                tonguePath.reset()
                tonguePath.moveTo(105f * s, 155f * s)
                tonguePath.cubicTo(115f * s, 148f * s, 125f * s, 148f * s, 135f * s, 155f * s)
                tonguePath.cubicTo(125f * s, 162f * s, 115f * s, 162f * s, 105f * s, 155f * s)
                tonguePath.close()
                drawPath(tonguePath, Color(0xFFE86E38))
            } else {
                mouthPath.reset()
                mouthPath.moveTo(94f * s, 139f * s)
                mouthPath.cubicTo(108f * s, 157f * s, 132f * s, 157f * s, 146f * s, 139f * s)
                drawPath(mouthPath, ink, style = Stroke(4.1f * s, cap = StrokeCap.Round))
            }

            // Festive New Year party hat & golden sparkles (Jan 1, 00:00-00:14:59)
            if (celebrating) {
                rotate(degrees = -14f, pivot = Offset(120f * s, 52f * s)) {
                    val hatPath = Path().apply {
                        moveTo(98f * s, 54f * s)
                        lineTo(120f * s, 6f * s)
                        lineTo(142f * s, 54f * s)
                        close()
                    }
                    drawPath(hatPath, Color(0xFFD95335))
                    drawPath(hatPath, ink, style = Stroke(3.5f * s, join = StrokeJoin.Round))
                    drawLine(Color(0xFFFFD580), Offset(104f * s, 42f * s), Offset(136f * s, 42f * s), 4f * s, StrokeCap.Round)
                    drawLine(cream, Offset(111f * s, 26f * s), Offset(129f * s, 26f * s), 3.2f * s, StrokeCap.Round)
                    drawCircle(Color(0xFFFFD580), radius = 6.5f * s, center = Offset(120f * s, 6f * s))
                    drawCircle(ink, radius = 6.5f * s, center = Offset(120f * s, 6f * s), style = Stroke(2.6f * s))
                }
                val pulseAlpha = (0.55f + 0.45f * kotlin.math.sin(weatherPhase * 6.28318f)).coerceIn(0.35f, 1f)
                listOf(
                    Triple(38f, 54f, 3.6f) to Color(0xFFFFD580),
                    Triple(204f, 48f, 4.0f) to Color(0xFFFFD580),
                    Triple(200f, 96f, 2.8f) to cream,
                    Triple(42f, 112f, 3.0f) to Color(0xFFFF7043),
                    Triple(186f, 30f, 3.2f) to cream,
                    Triple(54f, 34f, 3.0f) to Color(0xFFFFD580)
                ).forEach { (geom, col) ->
                    val (sx, sy, sr) = geom
                    drawCircle(col.copy(alpha = pulseAlpha), radius = sr * s, center = Offset(sx * s, sy * s))
                }
            }

            // Floating "Zzz" strokes when asleep (23:00 - 06:59)
            if (isAsleep) {
                listOf(
                    Triple(178f, 60f, 11f) to 0.0f,
                    Triple(194f, 44f, 14f) to 0.33f,
                    Triple(210f, 26f, 17f) to 0.66f
                ).forEach { (geom, offset) ->
                    val (bx, by, sz) = geom
                    val t = (zzzPhase + offset) % 1f
                    val alpha = (kotlin.math.sin(t * 3.14159f) * 0.9f).coerceIn(0f, 0.9f)
                    val dx = (t * 8f) * s
                    val dy = (-t * 16f) * s
                    val zColor = Color(0xFFFFD694).copy(alpha = alpha)
                    val x0 = bx * s + dx
                    val y0 = by * s + dy
                    val zw = sz * s
                    val zPath = Path().apply {
                        moveTo(x0, y0)
                        lineTo(x0 + zw, y0)
                        lineTo(x0, y0 + zw)
                        lineTo(x0 + zw, y0 + zw)
                    }
                    drawPath(zPath, zColor, style = Stroke(2.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }

            // Foreground ambient weather particles (smooth back-and-forth without reset jumps)
            when (weatherVibe) {
                AvtWeatherVibe.RAIN, AvtWeatherVibe.STORM -> {
                    val drops = listOf(
                        24f to 0.10f, 54f to 0.45f, 84f to 0.78f, 118f to 0.25f,
                        152f to 0.65f, 186f to 0.32f, 212f to 0.72f, 40f to 0.88f, 200f to 0.08f
                    )
                    drops.forEach { (baseX, offset) ->
                        val t = (offset * 0.45f + weatherPhase * 0.55f).coerceIn(0f, 1f)
                        val y = (14f + t * 194f) * s
                        val x = (baseX - t * 16f) * s
                        val fade = (0.35f + 0.65f * kotlin.math.sin(t * 3.14159f)).coerceIn(0.25f, 1f)
                        val baseColor = if (weatherVibe == AvtWeatherVibe.STORM) Color(0xFF9CC7EA) else Color(0xFFA9D1EF)
                        drawLine(
                            color = baseColor.copy(alpha = (if (weatherVibe == AvtWeatherVibe.STORM) 0.78f else 0.66f) * fade),
                            start = Offset(x, y),
                            end = Offset(x - 5f * s, y + 13f * s),
                            strokeWidth = 2.1f * s,
                            cap = StrokeCap.Round
                        )
                    }
                    if (weatherVibe == AvtWeatherVibe.STORM && weatherPhase > 0.84f) {
                        val flashAlpha = ((weatherPhase - 0.84f) / 0.16f).coerceIn(0f, 1f)
                        boltPath.reset()
                        boltPath.moveTo(188f * s, 20f * s)
                        boltPath.lineTo(176f * s, 44f * s)
                        boltPath.lineTo(186f * s, 44f * s)
                        boltPath.lineTo(170f * s, 72f * s)
                        drawPath(boltPath, Color(0xFFFFE88C).copy(alpha = 0.92f * flashAlpha), style = Stroke(3.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
                AvtWeatherVibe.SNOW -> {
                    val flakes = listOf(
                        28f to 0.12f, 58f to 0.52f, 92f to 0.82f, 128f to 0.34f,
                        166f to 0.70f, 198f to 0.22f, 216f to 0.60f, 44f to 0.88f
                    )
                    flakes.forEachIndexed { idx, (baseX, offset) ->
                        val t = (offset * 0.40f + weatherPhase * 0.60f).coerceIn(0f, 1f)
                        val y = (12f + t * 198f) * s
                        val sway = (if (idx % 2 == 0) 7f else -7f) * kotlin.math.sin(weatherPhase * 3.14159f + offset * 6.28f) * s
                        val fade = (0.4f + 0.6f * kotlin.math.sin(t * 3.14159f)).coerceIn(0.35f, 1f)
                        drawCircle(
                            color = Color(0xFFEEF7FF).copy(alpha = 0.88f * fade),
                            radius = (if (idx % 3 == 0) 3.4f else 2.5f) * s,
                            center = Offset(baseX * s + sway, y)
                        )
                    }
                }
                else -> {}
            }
        }
    }
}
