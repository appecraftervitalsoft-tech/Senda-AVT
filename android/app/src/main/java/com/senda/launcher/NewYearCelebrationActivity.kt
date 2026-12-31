package com.senda.launcher

import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.senda.launcher.ui.AvtColors
import com.senda.launcher.ui.AvtNewYearFireworks
import com.senda.launcher.ui.MissMinutesHero
import com.senda.launcher.ui.getNewYearQuote
import com.senda.launcher.ui.isNewYearCelebration
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

class NewYearCelebrationActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show over lock screen and turn the display on automatically
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            } else {
                @Suppress("DEPRECATION")
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                )
            }
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val km = getSystemService(KeyguardManager::class.java)
                if (km != null && !km.isKeyguardLocked) {
                    // Already unlocked
                }
            }
        } catch (_: Throwable) {
        }

        try {
            enableEdgeToEdge()
        } catch (_: Throwable) {
        }

        setContent {
            var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
            var quoteIndex by remember { mutableIntStateOf(0) }
            var customQuote by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(Unit) {
                while (true) {
                    nowMillis = System.currentTimeMillis()
                    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
                    if (!isNewYearCelebration(cal)) {
                        finish()
                        break
                    }
                    delay(1000L)
                }
            }

            val cal = remember(nowMillis) {
                Calendar.getInstance().apply { timeInMillis = nowMillis }
            }
            val year = cal.get(Calendar.YEAR)
            val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
            val dateFormat = remember { SimpleDateFormat("EEEE, d MMMM", Locale("es")) }
            val timeText = runCatching { timeFormat.format(Date(nowMillis)) }.getOrDefault("00:00")
            val dateText = runCatching {
                dateFormat.format(Date(nowMillis)).replaceFirstChar { it.uppercase() }
            }.getOrDefault("1 de enero")
            val message = customQuote
                ?: "¡Feliz Año Nuevo $year! Que esta nueva línea temporal sea épica."

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0E0905),
                                Color(0xFF1A1109),
                                Color(0xFF120D08)
                            )
                        )
                    )
            ) {
                AvtNewYearFireworks()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = dateText,
                            color = AvtColors.Gold,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = timeText,
                            color = AvtColors.Cream,
                            fontSize = 68.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "¡Feliz Año Nuevo $year!",
                            color = Color(0xFFFFD580),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        MissMinutesHero(
                            currentTimeMillis = nowMillis,
                            size = 220.dp,
                            speaking = true,
                            celebrating = true,
                            onClick = {
                                customQuote = getNewYearQuote(year, quoteIndex)
                                quoteIndex += 1
                            }
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xEE2A190C))
                                .border(1.dp, Color(0xCCFFD580), RoundedCornerShape(10.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = message,
                                color = Color(0xFFFFF3DC),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC1E150C))
                            .border(1.dp, AvtColors.BorderAmber, RoundedCornerShape(8.dp))
                            .clickable { finish() }
                            .padding(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Cerrar",
                            color = AvtColors.Cream,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
