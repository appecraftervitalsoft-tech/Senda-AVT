package com.senda.launcher.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun AvtTopStatusBar(
    timeText: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var batteryPct by remember { mutableIntStateOf(100) }
    var isCharging by remember { mutableStateOf(false) }
    var hasWifi by remember { mutableStateOf(false) }
    var hasCellular by remember { mutableStateOf(false) }

    fun readNetwork() {
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val net = cm?.activeNetwork
            val caps = if (net != null) cm.getNetworkCapabilities(net) else null
            hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            hasCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        } catch (_: Throwable) {
            hasWifi = false
            hasCellular = false
        }
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent == null) return
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                if (level >= 0) {
                    batteryPct = (level * 100) / scale
                }
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        try {
            val sticky = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(receiver, filter)
            }
            if (sticky != null) {
                val level = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                if (level >= 0) batteryPct = (level * 100) / scale
                val status = sticky.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            }
        } catch (_: Throwable) {
        }
        readNetwork()
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Throwable) {
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            readNetwork()
            delay(20_000L)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xB3140E09))
            .displayCutoutPadding()
            .height(26.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = timeText,
            color = AvtColors.Gold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AvtSignalGlyph(active = hasCellular, tint = AvtColors.Gold)
            AvtWifiGlyph(active = hasWifi, tint = AvtColors.Gold)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$batteryPct%",
                    color = if (isCharging) AvtColors.AmberBright else if (batteryPct <= 15) AvtColors.AlertText else AvtColors.Gold,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                AvtBatteryGlyph(
                    percent = batteryPct,
                    charging = isCharging,
                    tint = if (isCharging) AvtColors.AmberBright else if (batteryPct <= 15) AvtColors.Alert else AvtColors.Gold
                )
            }
        }
    }
}

@Composable
private fun AvtSignalGlyph(active: Boolean, tint: Color) {
    Canvas(modifier = Modifier.size(width = 13.dp, height = 11.dp)) {
        val w = size.width
        val h = size.height
        val barW = w * 0.16f
        val heights = listOf(0.32f, 0.54f, 0.76f, 1.0f)
        heights.forEachIndexed { idx, frac ->
            val x = idx * (w * 0.27f)
            val bh = h * frac
            val alpha = if (active || idx < 2) (if (active) 0.95f else 0.35f) else 0.22f
            drawRoundRect(
                color = tint.copy(alpha = alpha),
                topLeft = Offset(x, h - bh),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(1.5f, 1.5f)
            )
        }
    }
}

@Composable
private fun AvtWifiGlyph(active: Boolean, tint: Color) {
    Canvas(modifier = Modifier.size(width = 13.dp, height = 11.dp)) {
        val w = size.width
        val h = size.height
        val c = if (active) tint else tint.copy(alpha = 0.28f)
        val sw = 1.6f
        val arc1 = Path().apply {
            moveTo(w * 0.06f, h * 0.34f)
            quadraticTo(w * 0.5f, h * -0.06f, w * 0.94f, h * 0.34f)
        }
        val arc2 = Path().apply {
            moveTo(w * 0.22f, h * 0.56f)
            quadraticTo(w * 0.5f, h * 0.26f, w * 0.78f, h * 0.56f)
        }
        drawPath(arc1, c, style = Stroke(sw, cap = StrokeCap.Round))
        drawPath(arc2, c, style = Stroke(sw, cap = StrokeCap.Round))
        drawCircle(c, radius = 1.8f, center = Offset(w * 0.5f, h * 0.80f))
    }
}

@Composable
private fun AvtBatteryGlyph(percent: Int, charging: Boolean, tint: Color) {
    Canvas(modifier = Modifier.size(width = 19.dp, height = 10.dp)) {
        val w = size.width
        val h = size.height
        val bodyW = w * 0.84f
        drawRoundRect(
            color = tint.copy(alpha = 0.9f),
            topLeft = Offset(0.5f, 0.5f),
            size = Size(bodyW - 1f, h - 1f),
            cornerRadius = CornerRadius(2.5f, 2.5f),
            style = Stroke(1.6f, join = StrokeJoin.Round)
        )
        drawRoundRect(
            color = tint.copy(alpha = 0.9f),
            topLeft = Offset(bodyW + 1f, h * 0.28f),
            size = Size(w - bodyW - 1.5f, h * 0.44f),
            cornerRadius = CornerRadius(1.2f, 1.2f)
        )
        val innerPad = 2.6f
        val maxFill = (bodyW - innerPad * 2f).coerceAtLeast(1f)
        val fillW = maxFill * (percent.coerceIn(0, 100) / 100f)
        drawRoundRect(
            color = if (charging) tint else tint.copy(alpha = 0.88f),
            topLeft = Offset(innerPad, innerPad),
            size = Size(fillW, (h - innerPad * 2f).coerceAtLeast(1f)),
            cornerRadius = CornerRadius(1.2f, 1.2f)
        )
    }
}
