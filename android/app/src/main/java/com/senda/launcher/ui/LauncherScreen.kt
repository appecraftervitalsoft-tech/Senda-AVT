package com.senda.launcher.ui

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.senda.launcher.model.AppNotificationItem
import com.senda.launcher.model.IconStyleMode
import com.senda.launcher.model.InstalledApp
import com.senda.launcher.model.LauncherSettings
import com.senda.launcher.model.WeatherInfo
import com.senda.launcher.service.AvtTaskReminder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun LauncherScreen(
    apps: List<InstalledApp>,
    recentApps: List<InstalledApp>,
    dockApps: List<InstalledApp>,
    settings: LauncherSettings,
    weather: WeatherInfo?,
    notifications: List<AppNotificationItem>,
    notificationPermissionGranted: Boolean,
    isDrawerOpen: Boolean,
    isDeskMode: Boolean = false,
    isDeskDimmed: Boolean = false,
    homeResetSignal: Int,
    clockTickMillis: Long = 0L,
    loadIcon: (String) -> ImageBitmap?,
    onDrawerOpenChange: (Boolean) -> Unit,
    onToggleDeskMode: (Boolean) -> Unit = {},
    onToggleDeskDim: () -> Unit = {},
    onOpenSettings: (String) -> Unit,
    onSwapDockSlot: (Int) -> Unit,
    onReorderDock: (List<String>) -> Unit,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onClockClick: () -> Unit = {},
    onWeatherClick: () -> Unit,
    onOpenNotification: (AppNotificationItem) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearNotifications: () -> Unit,
    onRequestNotificationAccess: () -> Unit,
    onOpenRestrictedSettings: () -> Unit,
    onTogglePinned: (String) -> Unit = {},
    onLaunchApp: (String) -> Unit,
    onRequestDefaultHome: () -> Unit = {},
    onRequestPostNotifications: () -> Unit = {}
) {
    val context = LocalContext.current
    var avtState by remember { mutableStateOf(AvtStore.load(context)) }
    var activeTab by remember { mutableStateOf(if (isDrawerOpen) AvtTab.APPS else AvtTab.INICIO) }
    var searchQuery by remember { mutableStateOf("") }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var optionsApp by remember { mutableStateOf<Pair<InstalledApp, Int?>?>(null) }

    // Miss Minutes speech bubble state
    var quoteIndex by remember { mutableIntStateOf(0) }
    var missTapCount by remember { mutableIntStateOf(0) }
    var missBubble by remember { mutableStateOf<String?>(null) }

    // Focus timer state
    var focusMinutes by remember { mutableIntStateOf(25) }
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
    var isTimerRunning by remember { mutableStateOf(false) }

    // Return to Inicio on hardware/gesture Back when inside secondary screen
    BackHandler(enabled = activeTab != AvtTab.INICIO) {
        activeTab = AvtTab.INICIO
        missTapCount = 0
        onDrawerOpenChange(false)
    }

    // Live clock state (1s when Miss Minutes or seconds are visible, else 60s)
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(clockTickMillis) {
        currentTimeMillis = System.currentTimeMillis()
    }
    LaunchedEffect(avtState.showMissMinutes, avtState.showSeconds) {
        val tickMs = if (avtState.showMissMinutes || avtState.showSeconds) 1000L else 60_000L
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(tickMs)
        }
    }

    // Focus countdown tick
    LaunchedEffect(isTimerRunning) {
        if (!isTimerRunning) return@LaunchedEffect
        while (isTimerRunning) {
            delay(1000L)
            if (secondsLeft <= 1) {
                isTimerRunning = false
                secondsLeft = 0
                val next = avtState.copy(
                    completedSessions = avtState.completedSessions + 1,
                    totalFocusMinutes = avtState.totalFocusMinutes + focusMinutes
                )
                avtState = next
                AvtStore.save(context, next)
                toastMessage = "+$focusMinutes min"
                missBubble = "Por fin algo productivo. ¡Sigue así!"
            } else {
                secondsLeft -= 1
            }
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2000L)
            toastMessage = null
        }
    }

    LaunchedEffect(missBubble) {
        if (missBubble != null) {
            delay(5000L)
            missBubble = null
        }
    }

    LaunchedEffect(homeResetSignal) {
        if (homeResetSignal > 0) {
            activeTab = AvtTab.INICIO
            searchQuery = ""
            missTapCount = 0
            onDrawerOpenChange(false)
        }
    }

    LaunchedEffect(isDrawerOpen) {
        if (isDrawerOpen && activeTab != AvtTab.APPS) {
            activeTab = AvtTab.APPS
        }
    }

    val updateAvt: (AvtPrefsState) -> Unit = { next ->
        avtState = next
        AvtStore.save(context, next)
    }

    val timePattern = remember(avtState.use24Hour, avtState.showSeconds) {
        when {
            avtState.use24Hour && avtState.showSeconds -> "HH:mm:ss"
            avtState.use24Hour -> "HH:mm"
            avtState.showSeconds -> "hh:mm:ss"
            else -> "hh:mm"
        }
    }
    val timeFormat = remember(timePattern) { SimpleDateFormat(timePattern, Locale.getDefault()) }
    val statusTimeFormat = remember(avtState.use24Hour) {
        SimpleDateFormat(if (avtState.use24Hour) "HH:mm" else "hh:mm", Locale.getDefault())
    }
    val dateFormat = remember { SimpleDateFormat("EEE, d MMM", Locale("es")) }
    val now = Date(currentTimeMillis)
    val timeText = runCatching { timeFormat.format(now) }.getOrDefault("--:--")
    val statusTimeText = runCatching { statusTimeFormat.format(now) }.getOrDefault(timeText)
    val dateLabel = runCatching { dateFormat.format(now).replaceFirstChar { it.uppercase() } }.getOrDefault("")

    // Separate rows: 4 pinned apps + 4 dock apps + 4 recents strictly excluding both pinned and dock
    val visibleApps = remember(apps) { apps.filter { !it.isHidden } }
    val pinnedRowApps = remember(visibleApps) {
        visibleApps.filter { it.isPinned }.take(4)
    }
    val pinnedSet = remember(pinnedRowApps) {
        pinnedRowApps.map { it.packageName }.toSet()
    }
    val effectiveDock = remember(dockApps, visibleApps) {
        if (dockApps.isNotEmpty()) dockApps.take(4) else visibleApps.take(4)
    }
    val dockSet = remember(effectiveDock) {
        effectiveDock.map { it.packageName }.toSet()
    }
    val excludedFromRecents = remember(pinnedSet, dockSet) {
        pinnedSet + dockSet
    }
    val recentRowApps = remember(recentApps, visibleApps, excludedFromRecents) {
        val result = LinkedHashMap<String, InstalledApp>()
        recentApps
            .filter { !it.isHidden && it.packageName !in excludedFromRecents }
            .forEach { if (result.size < 4) result.putIfAbsent(it.packageName, it) }
        if (result.size < 4) {
            visibleApps
                .filter { it.packageName !in excludedFromRecents && it.packageName !in result }
                .forEach { if (result.size < 4) result.putIfAbsent(it.packageName, it) }
        }
        result.values.take(4)
    }
    val notifCountByPkg = remember(notifications) {
        notifications.groupingBy { it.packageName }.eachCount()
    }

    val handlePinToggle: (InstalledApp) -> Unit = { app ->
        onTogglePinned(app.packageName)
        toastMessage = if (app.isPinned) "${app.label} quitada" else "${app.label} fijada"
    }

    val weatherVibe = remember(weather?.condition, settings.showWeather) {
        if (settings.showWeather) classifyWeatherVibe(weather?.condition) else AvtWeatherVibe.NEUTRAL
    }
    val currentCal = remember(currentTimeMillis) {
        Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    }
    val currentHour = currentCal.get(Calendar.HOUR_OF_DAY)
    val currentYear = currentCal.get(Calendar.YEAR)
    val isNewYear = isNewYearCelebration(currentCal)
    val missTimeState = remember(currentHour) { resolveMissTimeState(currentHour) }
    val visibleMissBubble = missBubble ?: if (isNewYear) {
        "¡Feliz Año Nuevo $currentYear! Que esta nueva línea temporal sea épica."
    } else null

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val view = LocalView.current

    // Hide the system status bar when the custom AVT top status strip is enabled (swipe down still reveals OS bar).
    DisposableEffect(avtState.customStatusBar, view) {
        val window = (context as? Activity)?.window
        if (window != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val controller = window.insetsController
                    if (avtState.customStatusBar) {
                        controller?.systemBarsBehavior =
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        controller?.hide(WindowInsets.Type.statusBars())
                    } else {
                        controller?.show(WindowInsets.Type.statusBars())
                    }
                } else {
                    @Suppress("DEPRECATION")
                    if (avtState.customStatusBar) {
                        window.decorView.systemUiVisibility =
                            window.decorView.systemUiVisibility or
                                View.SYSTEM_UI_FLAG_FULLSCREEN or
                                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    } else {
                        window.decorView.systemUiVisibility =
                            window.decorView.systemUiVisibility and
                                View.SYSTEM_UI_FLAG_FULLSCREEN.inv() and
                                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY.inv()
                    }
                }
            } catch (_: Throwable) {
            }
        }
        onDispose {
            if (window != null && avtState.customStatusBar) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        window.insetsController?.show(WindowInsets.Type.statusBars())
                    } else {
                        @Suppress("DEPRECATION")
                        window.decorView.systemUiVisibility =
                            window.decorView.systemUiVisibility and
                                View.SYSTEM_UI_FLAG_FULLSCREEN.inv() and
                                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY.inv()
                    }
                } catch (_: Throwable) {
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AvtColors.Background)
    ) {
        // Selected AVT Wallpaper
        avtState.wallpaper.drawableRes?.let { resId ->
            Image(
                painter = painterResource(resId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = avtState.wallpaperOpacity / 100f }
            )
        }

        // Warm vertical scrim matching web preview
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xC7120D08),
                            0.45f to Color(0xAD120D08),
                            1.0f to Color(0xEB120D08)
                        )
                    )
                )
        )

        if (isNewYear && activeTab == AvtTab.INICIO) {
            AvtNewYearFireworks()
        }

        if ((isLandscape || isDeskMode) && activeTab == AvtTab.INICIO) {
            AvtDeskStation(
                timeText = timeText,
                dateLabel = dateLabel,
                weather = weather,
                settings = settings,
                isDeskMode = isDeskMode,
                isDeskDimmed = isDeskDimmed,
                onToggleDeskDim = onToggleDeskDim,
                onToggleDeskMode = onToggleDeskMode,
                onOpenApps = { activeTab = AvtTab.APPS },
                onOpenSettings = { activeTab = AvtTab.AJUSTES },
                onClockClick = onClockClick,
                onWeatherClick = onWeatherClick
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .let { if (avtState.customStatusBar) it else it.statusBarsPadding() }
            ) {
                if (avtState.customStatusBar) {
                    AvtTopStatusBar(timeText = statusTimeText)
                }
                if (activeTab != AvtTab.INICIO) {
                    AvtSecondaryTopBar(
                        activeTab = activeTab,
                        onBackHome = {
                            activeTab = AvtTab.INICIO
                            missTapCount = 0
                            onDrawerOpenChange(false)
                        },
                        onSelectTab = { tab ->
                            activeTab = tab
                            if (tab == AvtTab.INICIO) missTapCount = 0
                            onDrawerOpenChange(tab == AvtTab.APPS)
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .let { if (activeTab != AvtTab.INICIO) it.navigationBarsPadding() else it }
                ) {
                    when (activeTab) {
                        AvtTab.INICIO -> AvtHomeTab(
                            timeText = timeText,
                            dateLabel = dateLabel,
                            currentTimeMillis = currentTimeMillis,
                            showMissMinutes = avtState.showMissMinutes,
                            monochromeIcons = avtState.monochromeIcons,
                            useVectorIcons = avtState.previewVectorIcons,
                            weatherVibe = weatherVibe,
                            missTimeState = missTimeState,
                            missBubble = visibleMissBubble,
                            onMissClick = {
                                if (isNewYear) {
                                    missBubble = getNewYearQuote(currentYear, quoteIndex)
                                    quoteIndex += 1
                                } else if (missTapCount == 0 && settings.showWeather) {
                                    missBubble = if (missTimeState == AvtMissTimeState.ASLEEP) {
                                        "Zzz... ${formatMissMinutesWeather(weather, settings.weatherFahrenheit)}"
                                    } else {
                                        formatMissMinutesWeather(weather, settings.weatherFahrenheit)
                                    }
                                } else {
                                    missBubble = getMissMinutesQuoteForHour(currentHour, quoteIndex)
                                    quoteIndex += 1
                                }
                                missTapCount += 1
                            },
                            onOpenAppsTab = {
                                activeTab = AvtTab.APPS
                                onDrawerOpenChange(true)
                            },
                            onOpenTimelineTab = { activeTab = AvtTab.LINEA },
                            onOpenSettingsTab = { activeTab = AvtTab.AJUSTES },
                            onEditPinnedApps = { onOpenSettings("pinned") },
                            onSwapDockSlot = onSwapDockSlot,
                            pinnedApps = pinnedRowApps,
                            recentApps = recentRowApps,
                            dockApps = effectiveDock,
                            notifCountByPkg = notifCountByPkg,
                            branches = avtState.branches,
                            onToggleBranch = { id ->
                                val nextBranches = sortBranchesByTime(
                                    avtState.branches.map {
                                        if (it.id == id) it.copy(completed = !it.completed) else it
                                    }
                                )
                                nextBranches.firstOrNull { it.id == id }?.let { updated ->
                                    if (updated.completed) AvtTaskReminder.cancelReminder(context, id)
                                    else AvtTaskReminder.scheduleReminder(context, updated)
                                }
                                updateAvt(avtState.copy(branches = nextBranches))
                            },
                            onClockClick = onClockClick,
                            onLaunchApp = onLaunchApp,
                            onLongPressPin = { app -> optionsApp = app to null },
                            onLongPressDockApp = { app, slot -> optionsApp = app to slot },
                            loadIcon = loadIcon,
                            isNewYear = isNewYear
                        )

                        AvtTab.APPS -> AvtAppsTab(
                            apps = apps,
                            customCards = settings.customCards,
                            onUpdateCustomCards = { nextCards ->
                                onUpdateSettings(settings.copy(customCards = nextCards))
                            },
                            selectedViewModeId = avtState.appsViewMode,
                            onViewModeChange = { modeId ->
                                updateAvt(avtState.copy(appsViewMode = modeId))
                            },
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            monochromeIcons = avtState.monochromeIcons,
                            notifCountByPkg = notifCountByPkg,
                            onLaunchApp = onLaunchApp,
                            onLongPressPin = { app -> optionsApp = app to null },
                            loadIcon = loadIcon,
                            useVectorIcons = avtState.previewVectorIcons
                        )

                        AvtTab.LINEA -> AvtTimelineTab(
                            branches = avtState.branches,
                            onToggleBranch = { id ->
                                val nextBranches = sortBranchesByTime(
                                    avtState.branches.map {
                                        if (it.id == id) it.copy(completed = !it.completed) else it
                                    }
                                )
                                nextBranches.firstOrNull { it.id == id }?.let { updated ->
                                    if (updated.completed) AvtTaskReminder.cancelReminder(context, id)
                                    else AvtTaskReminder.scheduleReminder(context, updated)
                                }
                                updateAvt(avtState.copy(branches = nextBranches))
                            },
                            onAddBranch = { title, time, priority, notifyBefore15 ->
                                val newBranch = AvtBranch(
                                    id = "br_${System.currentTimeMillis()}",
                                    title = title,
                                    time = normalizeTimeString(time),
                                    priority = priority,
                                    completed = false,
                                    notifyBefore15 = notifyBefore15
                                )
                                if (notifyBefore15) {
                                    if (!AvtTaskReminder.hasNotificationPermission(context)) {
                                        onRequestPostNotifications()
                                    }
                                    AvtTaskReminder.scheduleReminder(context, newBranch)
                                    toastMessage = "Aviso 15 min antes activado"
                                }
                                updateAvt(
                                    avtState.copy(
                                        branches = sortBranchesByTime(avtState.branches + newBranch)
                                    )
                                )
                            },
                            onDeleteBranch = { id ->
                                AvtTaskReminder.cancelReminder(context, id)
                                updateAvt(
                                    avtState.copy(
                                        branches = sortBranchesByTime(avtState.branches.filterNot { it.id == id })
                                    )
                                )
                            }
                        )

                        AvtTab.ENFOQUE -> AvtFocusTab(
                            selectedMinutes = focusMinutes,
                            secondsLeft = secondsLeft,
                            isRunning = isTimerRunning,
                            completedSessions = avtState.completedSessions,
                            totalFocusMinutes = avtState.totalFocusMinutes,
                            notes = avtState.notes,
                            onSelectMinutes = { mins ->
                                isTimerRunning = false
                                focusMinutes = mins
                                secondsLeft = mins * 60
                            },
                            onToggleRun = {
                                if (secondsLeft <= 0) secondsLeft = focusMinutes * 60
                                isTimerRunning = !isTimerRunning
                            },
                            onReset = {
                                isTimerRunning = false
                                secondsLeft = focusMinutes * 60
                            },
                            onAddNote = { text ->
                                val note = AvtNote(
                                    id = "note_${System.currentTimeMillis()}",
                                    text = text,
                                    updatedAt = dateLabel
                                )
                                updateAvt(avtState.copy(notes = listOf(note) + avtState.notes))
                            },
                            onDeleteNote = { id ->
                                updateAvt(avtState.copy(notes = avtState.notes.filterNot { it.id == id }))
                            }
                        )

                        AvtTab.AJUSTES -> AvtSettingsTab(
                            avtState = avtState,
                            notificationPermissionGranted = notificationPermissionGranted,
                            onUpdateAvtState = updateAvt,
                            onRequestDefaultHome = onRequestDefaultHome,
                            onRequestNotificationAccess = onRequestNotificationAccess,
                            onOpenRestrictedSettings = onOpenRestrictedSettings,
                            onOpenDeskMode = { onToggleDeskMode(true) },
                            onOpenAdvancedSettings = onOpenSettings
                        )
                    }
                }
            }
        }

        // Amber CRT tube overlay (scanlines, grille, rolling sweep, curved vignette)
        if (avtState.crtEffect) {
            AvtCrtOverlay(intensityPercent = avtState.crtIntensity)
        }

        // Toast pill
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xF01E150C))
                    .border(1.dp, AvtColors.Amber.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    text = toastMessage.orEmpty(),
                    color = AvtColors.Cream,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // App Options Dialog on long-press
        optionsApp?.let { (selectedApp, slotIndex) ->
            val currentApp = apps.firstOrNull { it.packageName == selectedApp.packageName } ?: selectedApp
            AvtAppOptionsDialog(
                app = currentApp,
                customCards = settings.customCards,
                dockSlotIndex = slotIndex,
                monochromeIcons = avtState.monochromeIcons,
                useVectorIcons = avtState.previewVectorIcons,
                loadIcon = loadIcon,
                onDismiss = { optionsApp = null },
                onOpenApp = { onLaunchApp(currentApp.packageName) },
                onTogglePin = { handlePinToggle(currentApp) },
                onToggleInCard = { cardId ->
                    val nextCards = settings.customCards.map { card ->
                        if (card.id != cardId) card
                        else if (card.packageNames.contains(currentApp.packageName)) {
                            card.copy(packageNames = card.packageNames.filterNot { it == currentApp.packageName })
                        } else {
                            card.copy(packageNames = card.packageNames + currentApp.packageName)
                        }
                    }
                    onUpdateSettings(settings.copy(customCards = nextCards))
                    toastMessage = "Tarjetas actualizadas"
                },
                onSwapDockSlot = if (slotIndex != null) {
                    { onSwapDockSlot(slotIndex) }
                } else null,
                onAppInfo = {
                    val infoPkg = if (currentApp.packageName.startsWith("shortcut:")) {
                        currentApp.shortcutPackage
                    } else {
                        currentApp.packageName
                    }
                    if (!infoPkg.isNullOrBlank()) {
                        try {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", infoPkg, null)
                            ).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        } catch (_: Throwable) {
                            toastMessage = "No se pudo abrir info"
                        }
                    }
                },
                onUninstallOrRemove = {
                    try {
                        val intent = Intent(
                            Intent.ACTION_DELETE,
                            Uri.parse("package:${currentApp.packageName}")
                        ).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (_: Throwable) {
                        toastMessage = "No se pudo desinstalar"
                    }
                }
            )
        }
    }
}

@Composable
private fun AvtSecondaryTopBar(
    activeTab: AvtTab,
    onBackHome: () -> Unit,
    onSelectTab: (AvtTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xD6140E09))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onBackHome)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AvtHomeIcon(tint = AvtColors.AmberBright, size = 16.dp)
                Text(
                    text = "Inicio",
                    color = AvtColors.AmberBright,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(AvtTab.APPS, AvtTab.LINEA, AvtTab.ENFOQUE, AvtTab.AJUSTES).forEach { tab ->
                    val active = activeTab == tab
                    val tint = if (active) AvtColors.AmberBright else AvtColors.Muted
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) AvtColors.SurfaceChip else Color.Transparent)
                            .clickable { onSelectTab(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        when (tab) {
                            AvtTab.APPS -> AvtGridIcon(tint, 16.dp)
                            AvtTab.LINEA -> AvtBranchIcon(tint, 16.dp)
                            AvtTab.ENFOQUE -> AvtTimerIcon(tint, 16.dp)
                            AvtTab.AJUSTES -> AvtSettingsIcon(tint, 16.dp)
                            else -> {}
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = Color(0x28DAAF72))
    }
}

@Composable
private fun AvtDeskStation(
    timeText: String,
    dateLabel: String,
    weather: WeatherInfo?,
    settings: LauncherSettings,
    isDeskMode: Boolean,
    isDeskDimmed: Boolean,
    onToggleDeskDim: () -> Unit,
    onToggleDeskMode: (Boolean) -> Unit,
    onOpenApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onClockClick: () -> Unit,
    onWeatherClick: () -> Unit
) {
    val tempUnit = if (settings.weatherFahrenheit) "°F" else "°C"
    fun formatTemp(c: Int?): String = c?.let {
        val v = if (settings.weatherFahrenheit) (it * 9.0 / 5.0 + 32.0).roundToInt() else it
        "$v°"
    } ?: "—"

    val tempVal = weather?.let {
        if (settings.weatherFahrenheit) (it.tempCelsius * 9.0 / 5.0 + 32.0).roundToInt() else it.tempCelsius
    }
    val feelsText = formatTemp(weather?.feelsLikeCelsius)
    val humidityText = weather?.humidityPercent?.let { "$it%" } ?: "—"
    val windText = weather?.windKmh?.let { "$it km/h" } ?: "—"
    val minMaxText = if (weather?.tempMinCelsius != null && weather.tempMaxCelsius != null) {
        "${formatTemp(weather.tempMinCelsius)} / ${formatTemp(weather.tempMaxCelsius)}"
    } else {
        "—"
    }
    val pressureText = weather?.pressureHpa?.let { "$it hPa" } ?: "—"
    val cloudText = weather?.cloudCoverPercent?.let { "$it%" } ?: "—"
    val precipText = weather?.precipProbPercent?.let { "$it%" }
    val updatedText = weather?.let {
        runCatching { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.updatedAtMillis)) }.getOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SENDA AVT",
                color = AvtColors.Gold,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.6.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AvtColors.Surface)
                        .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                        .clickable(onClick = onToggleDeskDim)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(if (isDeskDimmed) "Brillo" else "Atenuar", color = AvtColors.Cream, fontSize = 12.sp)
                }
                if (isDeskMode) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AvtColors.Surface)
                            .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                            .clickable { onToggleDeskMode(false) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Salir", color = AvtColors.Cream, fontSize = 12.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AvtColors.Surface)
                        .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenApps)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Apps", color = AvtColors.AmberBright, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AvtColors.Surface)
                        .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenSettings)
                        .padding(7.dp)
                ) {
                    AvtSettingsIcon(AvtColors.AmberBright, 16.dp)
                }
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .graphicsLayer { alpha = if (isDeskDimmed) 0.45f else 1f },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .clickable(onClick = onClockClick),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = timeText,
                    color = AvtColors.Cream,
                    fontSize = 80.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = dateLabel,
                    color = AvtColors.Gold,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight(0.68f)
                    .background(AvtColors.Border)
            )
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .clickable(onClick = onWeatherClick)
                    .padding(start = 24.dp, end = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (tempVal != null) "$tempVal$tempUnit" else "--°",
                        color = AvtColors.AmberBright,
                        fontSize = 48.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium
                    )
                    Column(modifier = Modifier.padding(bottom = 8.dp)) {
                        Text(
                            text = weather?.condition ?: "Sin datos",
                            color = AvtColors.Cream,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (!weather?.city.isNullOrBlank()) {
                            Text(
                                text = weather?.city.orEmpty(),
                                color = AvtColors.Muted,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0x28DAAF72))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AvtDeskMetricCell(label = "Sensación", value = feelsText, modifier = Modifier.weight(1f))
                    AvtDeskMetricCell(label = "Humedad", value = humidityText, modifier = Modifier.weight(1f))
                    AvtDeskMetricCell(label = "Viento", value = windText, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AvtDeskMetricCell(label = "Mín / Máx", value = minMaxText, modifier = Modifier.weight(1f))
                    AvtDeskMetricCell(label = "Presión", value = pressureText, modifier = Modifier.weight(1f))
                    AvtDeskMetricCell(label = "Nubosidad", value = cloudText, modifier = Modifier.weight(1f))
                }
                val footerParts = buildList {
                    if (precipText != null) add("Prob. lluvia: $precipText")
                    if (!updatedText.isNullOrBlank()) add("Act. $updatedText")
                }
                if (footerParts.isNotEmpty()) {
                    Text(
                        text = footerParts.joinToString("  ·  "),
                        color = AvtColors.Gold.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun AvtDeskMetricCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = AvtColors.Muted,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = AvtColors.Cream,
            fontSize = 15.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun LauncherAppIcon(
    packageName: String,
    fallbackInitial: String,
    iconStyle: IconStyleMode,
    size: androidx.compose.ui.unit.Dp,
    fgColor: Color,
    surfaceColor: Color,
    mutedColor: Color,
    loadIcon: (String) -> ImageBitmap?
) {
    // Kept public so SettingsScreen.kt continues to compile without modification
    AvtSquircleIcon(
        packageName = packageName,
        fallbackInitial = fallbackInitial,
        monochromeIcons = iconStyle != IconStyleMode.ORIGINAL,
        size = size,
        badgeCount = 0,
        loadIcon = loadIcon,
        onClick = null
    )
}

@Composable
private fun AvtCrtOverlay(intensityPercent: Int) {
    val t = (intensityPercent.coerceIn(10, 100) / 100f)
    val infiniteTransition = rememberInfiniteTransition(label = "avtCrt")
    val sweepProgress by infiniteTransition.animateFloat(
        initialValue = -0.18f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "crtSweep"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Horizontal dark scanlines + faint warm amber phosphor sub-line
        val lineStep = 6f
        val darkAlpha = (0.14f + t * 0.34f).coerceIn(0f, 0.56f)
        val amberAlpha = (0.015f + t * 0.045f).coerceIn(0f, 0.09f)
        val darkLineColor = Color.Black.copy(alpha = darkAlpha)
        val amberLineColor = AvtColors.Amber.copy(alpha = amberAlpha)
        var y = 0f
        while (y < h) {
            drawLine(
                color = darkLineColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 2f
            )
            drawLine(
                color = amberLineColor,
                start = Offset(0f, y + 2f),
                end = Offset(w, y + 2f),
                strokeWidth = 1f
            )
            y += lineStep
        }

        // 2. Subtle vertical phosphor aperture grille
        if (t >= 0.25f) {
            val grilleColor = AvtColors.AmberBright.copy(alpha = (t * 0.04f).coerceIn(0f, 0.055f))
            val colStep = 9f
            var x = 0f
            while (x < w) {
                drawLine(
                    color = grilleColor,
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
                x += colStep
            }
        }

        // 3. Slow rolling CRT refresh sweep band
        val bandHeight = h * 0.16f
        val bandTop = sweepProgress * h - bandHeight / 2f
        val sweepAlpha = (0.03f + t * 0.08f).coerceIn(0f, 0.14f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    AvtColors.Amber.copy(alpha = sweepAlpha * 0.55f),
                    AvtColors.Cream.copy(alpha = sweepAlpha),
                    AvtColors.Amber.copy(alpha = sweepAlpha * 0.45f),
                    Color.Transparent
                ),
                startY = bandTop,
                endY = bandTop + bandHeight
            ),
            topLeft = Offset(0f, bandTop),
            size = Size(w, bandHeight)
        )

        // 4. Curved tube radial vignette darkening corners
        val maxDim = maxOf(w, h)
        drawRect(
            brush = Brush.radialGradient(
                0.0f to Color.Transparent,
                0.46f to Color.Transparent,
                0.78f to Color(0xFF0C0703).copy(alpha = 0.22f + t * 0.26f),
                1.0f to Color(0xFF060301).copy(alpha = 0.40f + t * 0.46f),
                center = Offset(w / 2f, h / 2f),
                radius = maxDim * 0.66f
            ),
            size = size
        )

        // 5. Soft warm amber bezel edge sheen
        val edgeAlpha = (0.04f + t * 0.12f).coerceIn(0f, 0.18f)
        val edgeColor = AvtColors.Amber.copy(alpha = edgeAlpha)
        val edgeWidth = 22f
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(edgeColor, Color.Transparent),
                startX = 0f,
                endX = edgeWidth
            ),
            size = Size(edgeWidth, h)
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, edgeColor),
                startX = w - edgeWidth,
                endX = w
            ),
            topLeft = Offset(w - edgeWidth, 0f),
            size = Size(edgeWidth, h)
        )
    }
}

