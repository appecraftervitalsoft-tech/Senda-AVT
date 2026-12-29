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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AvtTimelineTab(
    branches: List<AvtBranch>,
    onToggleBranch: (String) -> Unit,
    onAddBranch: (title: String, time: String, priority: String, notifyBefore15: Boolean) -> Unit,
    onDeleteBranch: (String) -> Unit
) {
    var titleDraft by remember { mutableStateOf("") }
    var timeDraft by remember { mutableStateOf("14:00") }
    var priorityDraft by remember { mutableStateOf("media") }
    var notifyDraft by remember { mutableStateOf(false) }
    val sortedBranches = remember(branches) { sortBranchesByTime(branches) }
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Divergencias Temporales",
            color = AvtColors.AmberBright,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp
        )

        // Glowing interactive canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xE018120B))
                .border(1.dp, AvtColors.BorderAmber, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            val wavePath = remember { Path() }
            val branchPath = remember { Path() }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas
                val midY = h / 2f

                // subtle grid
                for (i in 1..4) {
                    val y = h * (i / 5f)
                    drawLine(Color(0x14DAAF72), Offset(0f, y), Offset(w, y), 1f)
                }

                wavePath.reset()
                wavePath.moveTo(0f, midY)
                wavePath.cubicTo(w * 0.2f, midY - 22f, w * 0.45f, midY + 22f, w * 0.7f, midY)
                wavePath.cubicTo(w * 0.85f, midY - 16f, w * 0.94f, midY + 12f, w, midY)
                drawPath(wavePath, Color(0x66C97423), style = Stroke(2.2f))

                drawLine(Color(0x40E88528), Offset(0f, midY), Offset(w, midY), 10f)
                drawLine(AvtColors.AmberBright, Offset(0f, midY), Offset(w, midY), 3.2f)

                sortedBranches.forEach { b ->
                    val x = (b.position / 100f) * (w - 48f) + 12f
                    val y = midY + (b.offset * (h * 0.36f))
                    val c = when {
                        b.completed -> AvtColors.Gold.copy(alpha = 0.4f)
                        b.priority == "alta" -> AvtColors.Alert
                        else -> AvtColors.AmberBright
                    }
                    branchPath.reset()
                    branchPath.moveTo(x, midY)
                    branchPath.cubicTo(x + 14f, midY, x + 20f, y, x + 36f, y)
                    drawPath(branchPath, c, style = Stroke(2.6f, cap = StrokeCap.Round))
                    drawCircle(c, radius = if (b.completed) 4f else 5.8f, center = Offset(x + 36f, y))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("06:00", "10:00", "14:00", "18:00", "22:00").forEach { hr ->
                    Text(
                        text = hr,
                        color = AvtColors.Muted.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Quick Add Form
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xE018120B))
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
                        .height(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AvtColors.Background)
                        .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (titleDraft.isEmpty()) {
                        Text("Nuevo evento...", color = AvtColors.Placeholder, fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = titleDraft,
                        onValueChange = { titleDraft = it },
                        singleLine = true,
                        textStyle = TextStyle(color = AvtColors.Cream, fontSize = 13.sp),
                        cursorBrush = SolidColor(AvtColors.AmberBright),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier
                        .width(74.dp)
                        .height(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AvtColors.Background)
                        .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BasicTextField(
                        value = timeDraft,
                        onValueChange = { if (it.length <= 5) timeDraft = it },
                        singleLine = true,
                        textStyle = TextStyle(color = AvtColors.AmberBright, fontSize = 13.sp, fontFamily = FontFamily.Monospace),
                        cursorBrush = SolidColor(AvtColors.AmberBright),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("media" to "Normal", "alta" to "Alta").forEach { (id, lbl) ->
                        val active = priorityDraft == id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) AvtColors.SurfaceChip else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (active) (if (id == "alta") AvtColors.Alert else AvtColors.Amber) else AvtColors.Border,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { priorityDraft = id }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = lbl,
                                color = if (active) (if (id == "alta") AvtColors.AlertText else AvtColors.AmberBright) else AvtColors.Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AvtColors.Amber)
                        .clickable {
                            val clean = titleDraft.trim()
                            if (clean.isNotEmpty()) {
                                onAddBranch(clean, timeDraft.trim().ifEmpty { "12:00" }, priorityDraft, notifyDraft)
                                titleDraft = ""
                                notifyDraft = false
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AvtPlusIcon(tint = AvtColors.Background, size = 14.dp)
                    Text(text = "Añadir", color = AvtColors.Background, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Reminder toggle: 15 minutes before task time
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { notifyDraft = !notifyDraft }
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (notifyDraft) AvtColors.Amber else Color.Transparent)
                        .border(
                            1.2.dp,
                            if (notifyDraft) AvtColors.Amber else AvtColors.Gold,
                            RoundedCornerShape(4.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (notifyDraft) {
                        AvtCheckIcon(tint = AvtColors.Background, size = 12.dp)
                    }
                }
                AvtBellIcon(
                    tint = if (notifyDraft) AvtColors.AmberBright else AvtColors.Muted,
                    size = 14.dp
                )
                Text(
                    text = "Notificar 15 min antes",
                    color = if (notifyDraft) AvtColors.Cream else AvtColors.Muted,
                    fontSize = 12.sp
                )
            }
        }

        // Branch list
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xE018120B))
                .border(1.dp, AvtColors.Border, RoundedCornerShape(10.dp))
        ) {
            if (sortedBranches.isEmpty()) {
                Text(
                    text = "Sin divergencias pendientes",
                    color = AvtColors.Muted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                sortedBranches.forEachIndexed { idx, branch ->
                    if (idx > 0) HorizontalDivider(color = Color(0x1FDAAF72))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleBranch(branch.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (branch.completed) AvtColors.Amber else Color.Transparent)
                                    .border(
                                        1.2.dp,
                                        if (branch.completed) AvtColors.Amber
                                        else if (branch.priority == "alta") AvtColors.Alert
                                        else AvtColors.Gold,
                                        RoundedCornerShape(5.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (branch.completed) {
                                    AvtCheckIcon(tint = AvtColors.Background, size = 14.dp)
                                }
                            }
                            Text(
                                text = branch.time,
                                color = AvtColors.AmberBright,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            if (branch.notifyBefore15 && !branch.completed) {
                                AvtBellIcon(tint = AvtColors.Gold.copy(alpha = 0.85f), size = 12.dp)
                            }
                            Text(
                                text = branch.title,
                                color = if (branch.completed) AvtColors.Muted else AvtColors.Cream,
                                fontSize = 14.sp,
                                textDecoration = if (branch.completed) TextDecoration.LineThrough else TextDecoration.None,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clickable { onDeleteBranch(branch.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            AvtTrashIcon(tint = AvtColors.Placeholder, size = 15.dp)
                        }
                    }
                }
            }
        }
    }
}
