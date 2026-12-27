package com.senda.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AvtFocusTab(
    selectedMinutes: Int,
    secondsLeft: Int,
    isRunning: Boolean,
    completedSessions: Int,
    totalFocusMinutes: Int,
    notes: List<AvtNote>,
    onSelectMinutes: (Int) -> Unit,
    onToggleRun: () -> Unit,
    onReset: () -> Unit,
    onAddNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var noteDraft by remember { mutableStateOf("") }
    val scroll = rememberScrollState()
    val totalSeconds = (selectedMinutes * 60).coerceAtLeast(1)
    val progress = (secondsLeft.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val mm = (secondsLeft / 60).toString().padStart(2, '0')
    val ss = (secondsLeft % 60).toString().padStart(2, '0')

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Enfoque",
            color = AvtColors.AmberBright,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            modifier = Modifier.fillMaxWidth()
        )

        // Preset selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(25, 45, 5, 15).forEach { mins ->
                val active = selectedMinutes == mins
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) AvtColors.SurfaceChip else Color(0xD618120B))
                        .border(
                            1.dp,
                            if (active) AvtColors.Amber else AvtColors.Border,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectMinutes(mins) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${mins}m",
                        color = if (active) AvtColors.AmberBright else AvtColors.Muted,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Countdown ring
        Box(
            modifier = Modifier.size(220.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 10.dp.toPx()
                drawArc(
                    color = Color(0x28DAAF72),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke)
                )
                drawArc(
                    color = AvtColors.AmberBright,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$mm:$ss",
                    color = AvtColors.Cream,
                    fontSize = 48.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (isRunning) "ACTIVO" else "PAUSA",
                    color = AvtColors.Gold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.6.sp
                )
            }
        }

        // Controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AvtColors.Amber)
                    .clickable(onClick = onToggleRun)
                    .padding(horizontal = 28.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (isRunning) "Pausar" else "Iniciar",
                    color = AvtColors.Background,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AvtColors.Surface)
                    .border(1.dp, AvtColors.Border, RoundedCornerShape(8.dp))
                    .clickable(onClick = onReset)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Reiniciar",
                    color = AvtColors.Cream,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xD918120B))
                    .border(1.dp, AvtColors.Border, RoundedCornerShape(10.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$completedSessions",
                        color = AvtColors.AmberBright,
                        fontSize = 26.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Sesiones", color = AvtColors.Muted, fontSize = 12.sp)
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xD918120B))
                    .border(1.dp, AvtColors.Border, RoundedCornerShape(10.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${totalFocusMinutes}m",
                        color = AvtColors.AmberBright,
                        fontSize = 26.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Acumulado", color = AvtColors.Muted, fontSize = 12.sp)
                }
            }
        }

        // Quick notes
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xD918120B))
                .border(1.dp, AvtColors.Border, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AvtColors.Background)
                        .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (noteDraft.isEmpty()) {
                        Text("Nota rápida...", color = AvtColors.Placeholder, fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        singleLine = true,
                        textStyle = TextStyle(color = AvtColors.Cream, fontSize = 13.sp),
                        cursorBrush = SolidColor(AvtColors.AmberBright),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AvtColors.Amber)
                        .clickable {
                            val clean = noteDraft.trim()
                            if (clean.isNotEmpty()) {
                                onAddNote(clean)
                                noteDraft = ""
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    AvtPlusIcon(tint = AvtColors.Background, size = 16.dp)
                }
            }

            if (notes.isNotEmpty()) {
                notes.forEachIndexed { i, note ->
                    if (i > 0) HorizontalDivider(color = Color(0x1ADAAF72))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = note.text,
                            color = AvtColors.Cream,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { onDeleteNote(note.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            AvtTrashIcon(tint = AvtColors.Placeholder, size = 14.dp)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}
