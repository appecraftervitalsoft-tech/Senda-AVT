package com.senda.launcher.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.senda.launcher.model.AppCategory
import com.senda.launcher.model.InstalledApp

@Composable
fun AvtHomeTab(
    timeText: String,
    dateLabel: String,
    currentTimeMillis: Long,
    showMissMinutes: Boolean,
    monochromeIcons: Boolean,
    useVectorIcons: Boolean = false,
    weatherVibe: AvtWeatherVibe = AvtWeatherVibe.NEUTRAL,
    missTimeState: AvtMissTimeState = AvtMissTimeState.AFTERNOON,
    missBubble: String?,
    onMissClick: () -> Unit,
    onOpenAppsTab: () -> Unit,
    onOpenTimelineTab: () -> Unit,
    onOpenSettingsTab: () -> Unit,
    onEditPinnedApps: () -> Unit,
    onSwapDockSlot: (Int) -> Unit,
    pinnedApps: List<InstalledApp>,
    recentApps: List<InstalledApp>,
    dockApps: List<InstalledApp>,
    notifCountByPkg: Map<String, Int>,
    branches: List<AvtBranch>,
    onToggleBranch: (String) -> Unit,
    onClockClick: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onLongPressPin: (InstalledApp) -> Unit,
    loadIcon: (String) -> ImageBitmap?,
    onLongPressDockApp: (InstalledApp, Int) -> Unit = { app, _ -> onLongPressPin(app) },
    isNewYear: Boolean = false
) {
    val scrollState = rememberScrollState()
    val pendingBranches = remember(branches) { sortBranchesByTime(branches).filter { !it.completed } }
    val currentOnOpenAppsTab by rememberUpdatedState(onOpenAppsTab)
    var dragUpTotal by remember { mutableFloatStateOf(0f) }

    val swipeUpConnection = remember {
        object : NestedScrollConnection {
            private var overscrollUp = 0f
            private var triggered = false

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (available.y < 0f && !triggered) {
                        overscrollUp += -available.y
                        if (overscrollUp > 100f) {
                            triggered = true
                            overscrollUp = 0f
                            currentOnOpenAppsTab()
                        }
                    } else if (available.y > 0f) {
                        overscrollUp = 0f
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                overscrollUp = 0f
                triggered = false
                return Velocity.Zero
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(swipeUpConnection)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragUpTotal = 0f },
                    onDragCancel = { dragUpTotal = 0f },
                    onDragEnd = {
                        if (dragUpTotal < -95f) {
                            currentOnOpenAppsTab()
                        }
                        dragUpTotal = 0f
                    },
                    onVerticalDrag = { _, dragAmount ->
                        dragUpTotal += dragAmount
                    }
                )
            }
    ) {
        // Scrollable main stack in the exact requested order
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp)
                .padding(top = 6.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtle top utility corner: small Settings gear (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x8018120B))
                        .border(1.dp, Color(0x33DAAF72), RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenSettingsTab),
                    contentAlignment = Alignment.Center
                ) {
                    AvtSettingsIcon(tint = AvtColors.AmberBright, size = 17.dp)
                }
            }

            // 1. Hora digital
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClockClick),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dateLabel,
                    color = AvtColors.Gold,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = timeText,
                    color = AvtColors.Cream,
                    fontSize = 60.sp,
                    lineHeight = 64.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = (-1.5).sp
                )
            }

            // 2. Miss Minutes
            if (showMissMinutes) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MissMinutesHero(
                        currentTimeMillis = currentTimeMillis,
                        size = 176.dp,
                        speaking = missBubble != null,
                        weatherVibe = weatherVibe,
                        timeState = missTimeState,
                        celebrating = isNewYear,
                        onClick = onMissClick
                    )
                    androidx.compose.animation.AnimatedVisibility(
                        visible = missBubble != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isNewYear) Color(0xF52A190C) else Color(0xF21B140C))
                                .border(
                                    1.dp,
                                    if (isNewYear) Color(0xCCFFD580) else AvtColors.Amber.copy(alpha = 0.6f),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = missBubble.orEmpty(),
                                color = AvtColors.Cream,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. 4 apps fijadas a elección
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fijadas",
                    color = AvtColors.Gold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = "Editar",
                    color = AvtColors.AmberBright,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onEditPinnedApps)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (slot in 0 until 4) {
                    val app = pinnedApps.getOrNull(slot)
                    if (app != null) {
                        AvtGridTile(
                            app = app,
                            badgeCount = notifCountByPkg[app.packageName] ?: 0,
                            monochromeIcons = monochromeIcons,
                            useVectorIcons = useVectorIcons,
                            tileSize = 56.dp,
                            loadIcon = loadIcon,
                            onClick = { onLaunchApp(app.packageName) },
                            onLongClick = { onLongPressPin(app) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(17.dp))
                                    .background(Color(0x9918120B))
                                    .border(1.dp, Color(0x47E88528), RoundedCornerShape(17.dp))
                                    .clickable(onClick = onEditPinnedApps),
                                contentAlignment = Alignment.Center
                            ) {
                                AvtPlusIcon(tint = AvtColors.AmberBright.copy(alpha = 0.8f), size = 20.dp)
                            }
                            Text(
                                text = "Fijar",
                                color = AvtColors.Muted,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. 4 apps últimas usadas que no coincidan con las fijadas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recientes",
                    color = AvtColors.Gold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.6.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                recentApps.take(4).forEach { app ->
                    AvtGridTile(
                        app = app,
                        badgeCount = notifCountByPkg[app.packageName] ?: 0,
                        monochromeIcons = monochromeIcons,
                        useVectorIcons = useVectorIcons,
                        tileSize = 56.dp,
                        loadIcon = loadIcon,
                        onClick = { onLaunchApp(app.packageName) },
                        onLongClick = { onLongPressPin(app) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat((4 - recentApps.take(4).size).coerceAtLeast(0)) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 5. Divergencias Temporales
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xDB18120B))
                    .border(1.dp, Color(0x40E88528), RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenTimelineTab)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AvtBranchIcon(tint = AvtColors.AmberBright, size = 16.dp)
                        Text(
                            text = "Divergencias Temporales",
                            color = AvtColors.AmberBright,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.2.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${pendingBranches.size}",
                            color = AvtColors.Gold,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        AvtArrowRightIcon(tint = AvtColors.Gold, size = 14.dp)
                    }
                }

                HorizontalDivider(color = Color(0x1FDAAF72))

                AvtMiniTimelineStrand(
                    branches = pendingBranches,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenTimelineTab)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .height(34.dp)
                )

                if (pendingBranches.isNotEmpty()) {
                    pendingBranches.take(2).forEach { branch ->
                        HorizontalDivider(color = Color(0x1ADAAF72))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = branch.time,
                                    color = AvtColors.AmberBright,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                if (branch.notifyBefore15) {
                                    AvtBellIcon(tint = AvtColors.Gold.copy(alpha = 0.85f), size = 12.dp)
                                }
                                Text(
                                    text = branch.title,
                                    color = AvtColors.Cream,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onToggleBranch(branch.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color.Transparent)
                                        .border(
                                            width = 1.4.dp,
                                            color = if (branch.priority == "alta") AvtColors.Alert else AvtColors.Gold,
                                            shape = RoundedCornerShape(5.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Dock fijo personalizable (siempre anclado abajo, mantener pulsado para cambiar app)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .pointerInput(Unit) {
                    var dockDragUp = 0f
                    detectVerticalDragGestures(
                        onDragStart = { dockDragUp = 0f },
                        onDragCancel = { dockDragUp = 0f },
                        onDragEnd = {
                            if (dockDragUp < -60f) {
                                currentOnOpenAppsTab()
                            }
                            dockDragUp = 0f
                        },
                        onVerticalDrag = { _, dragAmount ->
                            dockDragUp += dragAmount
                        }
                    )
                }
                .padding(horizontal = 18.dp)
                .padding(bottom = 12.dp, top = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xF01B130B))
                    .border(1.dp, Color(0x52E88528), RoundedCornerShape(24.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (slotIndex in 0 until 2) {
                    val app = dockApps.getOrNull(slotIndex)
                    if (app != null) {
                        AvtSquircleIcon(
                            packageName = app.packageName,
                            fallbackInitial = app.label.take(1).uppercase(),
                            monochromeIcons = monochromeIcons,
                            size = 48.dp,
                            badgeCount = notifCountByPkg[app.packageName] ?: 0,
                            loadIcon = loadIcon,
                            onClick = { onLaunchApp(app.packageName) },
                            onLongClick = { onLongPressDockApp(app, slotIndex) },
                            appLabel = app.label,
                            category = app.category,
                            useVectorIcons = useVectorIcons
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x9918120B))
                                .border(1.dp, Color(0x47E88528), RoundedCornerShape(16.dp))
                                .clickable { onSwapDockSlot(slotIndex) },
                            contentAlignment = Alignment.Center
                        ) {
                            AvtPlusIcon(tint = AvtColors.AmberBright.copy(alpha = 0.8f), size = 18.dp)
                        }
                    }
                }

                // Center button: All Applications
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF281C11))
                        .border(1.2.dp, AvtColors.Amber, RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenAppsTab),
                    contentAlignment = Alignment.Center
                ) {
                    AvtGridIcon(tint = AvtColors.AmberBright, size = 20.dp)
                }

                for (slotIndex in 2 until 4) {
                    val app = dockApps.getOrNull(slotIndex)
                    if (app != null) {
                        AvtSquircleIcon(
                            packageName = app.packageName,
                            fallbackInitial = app.label.take(1).uppercase(),
                            monochromeIcons = monochromeIcons,
                            size = 48.dp,
                            badgeCount = notifCountByPkg[app.packageName] ?: 0,
                            loadIcon = loadIcon,
                            onClick = { onLaunchApp(app.packageName) },
                            onLongClick = { onLongPressDockApp(app, slotIndex) },
                            appLabel = app.label,
                            category = app.category,
                            useVectorIcons = useVectorIcons
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x9918120B))
                                .border(1.dp, Color(0x47E88528), RoundedCornerShape(16.dp))
                                .clickable { onSwapDockSlot(slotIndex) },
                            contentAlignment = Alignment.Center
                        ) {
                            AvtPlusIcon(tint = AvtColors.AmberBright.copy(alpha = 0.8f), size = 18.dp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AvtGridTile(
    app: InstalledApp,
    badgeCount: Int,
    monochromeIcons: Boolean,
    tileSize: Dp,
    loadIcon: (String) -> ImageBitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    useVectorIcons: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AvtSquircleIcon(
            packageName = app.packageName,
            fallbackInitial = app.label.take(1).uppercase(),
            monochromeIcons = monochromeIcons,
            size = tileSize,
            badgeCount = badgeCount,
            loadIcon = loadIcon,
            onClick = onClick,
            onLongClick = onLongClick,
            appLabel = app.label,
            category = app.category,
            useVectorIcons = useVectorIcons
        )
        Text(
            text = app.label,
            color = AvtColors.Cream,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AvtSquircleIcon(
    packageName: String,
    fallbackInitial: String,
    monochromeIcons: Boolean,
    size: Dp,
    badgeCount: Int,
    loadIcon: (String) -> ImageBitmap?,
    onClick: (() -> Unit)? = null,
    onLongClick: () -> Unit = {},
    appLabel: String? = null,
    category: AppCategory? = null,
    useVectorIcons: Boolean = false
) {
    val haptics = LocalHapticFeedback.current
    val isWebShortcut = packageName.startsWith("shortcut:") || packageName.startsWith("webapp:")
    val vectorKey = remember(packageName, appLabel, category, useVectorIcons, isWebShortcut) {
        if (useVectorIcons && !isWebShortcut) resolveAvtIconKey(packageName, appLabel, category) else null
    }
    val iconBitmap = remember(packageName, vectorKey) {
        if (vectorKey != null) null else loadIcon(packageName)
    }
    val amberFilter = remember { avtAmberColorFilter() }

    val clickModifier = if (onClick != null) {
        Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
            }
        )
    } else {
        Modifier
    }

    Box(modifier = Modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(17.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xEE21180F), Color(0xF5140E09))
                    )
                )
                .border(1.dp, Color(0x52E88528), RoundedCornerShape(17.dp))
                .then(clickModifier),
            contentAlignment = Alignment.Center
        ) {
            if (vectorKey != null) {
                AvtPreviewVectorIcon(
                    key = vectorKey,
                    tint = if (monochromeIcons) AvtColors.AmberBright else AvtColors.Cream,
                    size = size * 0.48f
                )
            } else if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    colorFilter = if (monochromeIcons) amberFilter else null,
                    modifier = Modifier
                        .size(size * 0.56f)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Text(
                    text = fallbackInitial,
                    color = AvtColors.AmberBright,
                    fontSize = (size.value * 0.34f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(4.dp))
                    .background(AvtColors.Background)
                    .border(1.dp, Color(0x73E88528), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else "$badgeCount",
                    color = AvtColors.AmberBright,
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun AvtMiniTimelineStrand(
    branches: List<AvtBranch>,
    modifier: Modifier = Modifier
) {
    val wave = remember { Path() }
    val branchPath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val midY = h / 2f

        wave.reset()
        wave.moveTo(0f, midY)
        wave.cubicTo(w * 0.22f, midY - 10f, w * 0.42f, midY + 10f, w * 0.62f, midY)
        wave.cubicTo(w * 0.80f, midY - 9f, w * 0.90f, midY + 7f, w, midY)
        drawPath(wave, Color(0x80C97423), style = Stroke(2f))
        drawLine(AvtColors.Amber, Offset(0f, midY), Offset(w, midY), strokeWidth = 3f)

        branches.forEach { b ->
            val x = (b.position / 100f) * (w - 40f) + 12f
            val y = if (b.offset > 0f) 5f else h - 5f
            val color = if (b.priority == "alta") AvtColors.Alert else AvtColors.AmberBright
            branchPath.reset()
            branchPath.moveTo(x, midY)
            branchPath.cubicTo(x + 12f, midY, x + 18f, y, x + 32f, y)
            drawPath(branchPath, color, style = Stroke(2.2f, cap = StrokeCap.Round))
            drawCircle(color, radius = 4.2f, center = Offset(x + 32f, y))
        }
    }
}
