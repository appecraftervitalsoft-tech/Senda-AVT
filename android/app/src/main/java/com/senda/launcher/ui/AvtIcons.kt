package com.senda.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun avtAmberColorFilter(): ColorFilter {
    // Converts colorful app icons into warm monochrome TVA amber (#F4A340)
    val matrix = ColorMatrix(
        floatArrayOf(
            0.34f, 0.56f, 0.14f, 0f, 18f,
            0.22f, 0.36f, 0.09f, 0f, 8f,
            0.07f, 0.12f, 0.03f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    return ColorFilter.colorMatrix(matrix)
}

@Composable
fun AvtHomeIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.085f
        val roof = Path().apply {
            moveTo(w * 0.14f, h * 0.46f)
            lineTo(w * 0.5f, h * 0.15f)
            lineTo(w * 0.86f, h * 0.46f)
        }
        drawPath(roof, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val body = Path().apply {
            moveTo(w * 0.24f, h * 0.41f)
            lineTo(w * 0.24f, h * 0.84f)
            lineTo(w * 0.76f, h * 0.84f)
            lineTo(w * 0.76f, h * 0.41f)
        }
        drawPath(body, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawRect(
            color = tint,
            topLeft = Offset(w * 0.41f, h * 0.56f),
            size = Size(w * 0.18f, h * 0.28f),
            style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun AvtGridIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val sw = w * 0.085f
        val cell = w * 0.28f
        val r = CornerRadius(w * 0.06f, w * 0.06f)
        val positions = listOf(0.16f to 0.16f, 0.56f to 0.16f, 0.16f to 0.56f, 0.56f to 0.56f)
        positions.forEach { (fx, fy) ->
            drawRoundRect(tint, Offset(w * fx, w * fy), Size(cell, cell), r, Stroke(sw))
        }
    }
}

@Composable
fun AvtBranchIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.085f
        drawLine(tint, Offset(w * 0.28f, h * 0.28f), Offset(w * 0.28f, h * 0.72f), sw, StrokeCap.Round)
        val curve = Path().apply {
            moveTo(w * 0.72f, h * 0.34f)
            cubicTo(w * 0.72f, h * 0.58f, w * 0.28f, h * 0.46f, w * 0.28f, h * 0.70f)
        }
        drawPath(curve, tint, style = Stroke(sw, cap = StrokeCap.Round))
        drawCircle(tint, w * 0.10f, Offset(w * 0.28f, h * 0.22f), style = Stroke(sw))
        drawCircle(tint, w * 0.10f, Offset(w * 0.72f, h * 0.26f), style = Stroke(sw))
        drawCircle(tint, w * 0.10f, Offset(w * 0.28f, h * 0.78f), style = Stroke(sw))
    }
}

@Composable
fun AvtTimerIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.085f
        drawLine(tint, Offset(w * 0.40f, h * 0.12f), Offset(w * 0.60f, h * 0.12f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.12f), Offset(w * 0.50f, h * 0.24f), sw, StrokeCap.Round)
        drawCircle(tint, w * 0.32f, Offset(w * 0.50f, h * 0.56f), style = Stroke(sw))
        drawLine(tint, Offset(w * 0.50f, h * 0.56f), Offset(w * 0.64f, h * 0.42f), sw, StrokeCap.Round)
    }
}

@Composable
fun AvtSettingsIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val c = Offset(w / 2f, w / 2f)
        val sw = w * 0.085f
        drawCircle(tint, w * 0.16f, c, style = Stroke(sw))
        drawCircle(tint, w * 0.30f, c, style = Stroke(sw))
        for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            drawLine(
                tint,
                Offset(c.x + (w * 0.30f * cos(a)).toFloat(), c.y + (w * 0.30f * sin(a)).toFloat()),
                Offset(c.x + (w * 0.42f * cos(a)).toFloat(), c.y + (w * 0.42f * sin(a)).toFloat()),
                sw,
                StrokeCap.Round
            )
        }
    }
}

@Composable
fun AvtSearchIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val sw = w * 0.095f
        drawCircle(tint, w * 0.28f, Offset(w * 0.44f, w * 0.44f), style = Stroke(sw))
        drawLine(tint, Offset(w * 0.65f, w * 0.65f), Offset(w * 0.86f, w * 0.86f), sw, StrokeCap.Round)
    }
}

@Composable
fun AvtCheckIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.76f)
            lineTo(w * 0.84f, h * 0.26f)
        }
        drawPath(path, tint, style = Stroke(w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun AvtArrowRightIcon(tint: Color, size: Dp = 16.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.10f
        drawLine(tint, Offset(w * 0.18f, h * 0.5f), Offset(w * 0.80f, h * 0.5f), sw, StrokeCap.Round)
        val tip = Path().apply {
            moveTo(w * 0.56f, h * 0.26f)
            lineTo(w * 0.82f, h * 0.5f)
            lineTo(w * 0.56f, h * 0.74f)
        }
        drawPath(tip, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun AvtPlusIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val sw = w * 0.11f
        drawLine(tint, Offset(w * 0.5f, w * 0.2f), Offset(w * 0.5f, w * 0.8f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.2f, w * 0.5f), Offset(w * 0.8f, w * 0.5f), sw, StrokeCap.Round)
    }
}

@Composable
fun AvtTrashIcon(tint: Color, size: Dp = 16.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        drawLine(tint, Offset(w * 0.18f, h * 0.26f), Offset(w * 0.82f, h * 0.26f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.38f, h * 0.15f), Offset(w * 0.62f, h * 0.15f), sw, StrokeCap.Round)
        val box = Path().apply {
            moveTo(w * 0.26f, h * 0.28f)
            lineTo(w * 0.31f, h * 0.85f)
            lineTo(w * 0.69f, h * 0.85f)
            lineTo(w * 0.74f, h * 0.28f)
        }
        drawPath(box, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun AvtListIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val sw = w * 0.095f
        listOf(0.26f, 0.50f, 0.74f).forEach { y ->
            drawLine(tint, Offset(w * 0.18f, w * y), Offset(w * 0.82f, w * y), sw, StrokeCap.Round)
        }
    }
}

@Composable
fun AvtStarIcon(tint: Color, filled: Boolean, size: Dp = 16.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outer = this.size.width * 0.42f
        val inner = outer * 0.44f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outer else inner
            val angle = Math.toRadians((i * 36.0) - 90.0)
            val px = cx + (r * cos(angle)).toFloat()
            val py = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        if (filled) {
            drawPath(path, tint)
        } else {
            drawPath(path, tint, style = Stroke(this.size.width * 0.09f, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun AvtBellIcon(tint: Color, size: Dp = 16.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.095f
        val bell = Path().apply {
            moveTo(w * 0.22f, h * 0.70f)
            cubicTo(w * 0.22f, h * 0.40f, w * 0.30f, h * 0.20f, w * 0.50f, h * 0.20f)
            cubicTo(w * 0.70f, h * 0.20f, w * 0.78f, h * 0.40f, w * 0.78f, h * 0.70f)
            lineTo(w * 0.86f, h * 0.76f)
            lineTo(w * 0.14f, h * 0.76f)
            close()
        }
        drawPath(bell, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(w * 0.44f, h * 0.88f), Offset(w * 0.56f, h * 0.88f), sw, StrokeCap.Round)
    }
}
