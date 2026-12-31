package com.senda.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.senda.launcher.model.CustomAppCard
import com.senda.launcher.model.InstalledApp

private enum class AvtAppsViewMode(val id: String, val label: String) {
    GRID("grid", "Cuadrícula"),
    LIST("list", "Lista"),
    CARDS("cards", "Tarjetas");

    companion object {
        fun fromId(id: String): AvtAppsViewMode =
            entries.firstOrNull { it.id == id } ?: GRID
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AvtAppsTab(
    apps: List<InstalledApp>,
    customCards: List<CustomAppCard>,
    onUpdateCustomCards: (List<CustomAppCard>) -> Unit,
    selectedViewModeId: String,
    onViewModeChange: (String) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    monochromeIcons: Boolean,
    notifCountByPkg: Map<String, Int>,
    onLaunchApp: (String) -> Unit,
    onLongPressPin: (InstalledApp) -> Unit,
    loadIcon: (String) -> ImageBitmap?,
    useVectorIcons: Boolean = false
) {
    var selectedFilter by remember { mutableStateOf("Todas") }
    val viewMode = remember(selectedViewModeId) { AvtAppsViewMode.fromId(selectedViewModeId) }
    val haptics = LocalHapticFeedback.current

    val isWebApp: (InstalledApp) -> Boolean = remember {
        { app ->
            app.packageName.startsWith("shortcut:") ||
                app.packageName.startsWith("webapp:") ||
                app.packageName.contains(".webapk.", ignoreCase = true) ||
                app.packageName.startsWith("org.chromium.webapk") ||
                app.matchReason.contains("web", ignoreCase = true)
        }
    }

    val filters = remember(apps) {
        val visible = apps.filter { !it.isHidden }
        val presentCats = visible.map { it.category }.distinct().sortedBy { it.ordinal }
        val hasWebApps = visible.any(isWebApp)
        buildList {
            add("Todas")
            add("Fijadas")
            if (hasWebApps) add("Web")
            addAll(presentCats.map { it.labelEs })
        }
    }

    val filtered = remember(apps, searchQuery, selectedFilter) {
        val q = searchQuery.trim()
        apps.filter { app ->
            if (app.isHidden) return@filter false
            val matchesFilter = when (selectedFilter) {
                "Todas" -> true
                "Fijadas" -> app.isPinned
                "Web" -> isWebApp(app)
                else -> app.category.labelEs == selectedFilter
            }
            val matchesQuery = q.isEmpty() ||
                app.label.contains(q, ignoreCase = true) ||
                app.category.labelEs.contains(q, ignoreCase = true) ||
                (isWebApp(app) && "web".contains(q, ignoreCase = true))
            matchesFilter && matchesQuery
        }.sortedWith(compareByDescending<InstalledApp> { it.isPinned }.thenBy { it.label.lowercase() })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp)
    ) {
        // Mode switcher: Cuadrícula | Lista | Tarjetas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xE618120B))
                .border(1.dp, AvtColors.Border, RoundedCornerShape(8.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AvtAppsViewMode.entries.forEach { mode ->
                val active = viewMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) AvtColors.Amber else Color.Transparent)
                        .clickable { onViewModeChange(mode.id) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        color = if (active) AvtColors.Background else AvtColors.Muted,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Row (visible across Cuadrícula, Lista y Tarjetas)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xE618120B))
                .border(1.dp, AvtColors.Border, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvtSearchIcon(tint = AvtColors.Gold, size = 16.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = if (viewMode == AvtAppsViewMode.CARDS) "Buscar tarjetas o apps..." else "Buscar apps...",
                        color = AvtColors.Placeholder,
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = AvtColors.Cream, fontSize = 14.sp),
                    cursorBrush = SolidColor(AvtColors.AmberBright),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                Text(
                    text = "×",
                    color = AvtColors.Gold,
                    fontSize = 18.sp,
                    modifier = Modifier.clickable { onSearchQueryChange("") }
                )
            }
        }

        if (viewMode == AvtAppsViewMode.CARDS) {
            AvtCardsSection(
                apps = apps,
                customCards = customCards,
                monochromeIcons = monochromeIcons,
                notifCountByPkg = notifCountByPkg,
                onUpdateCustomCards = onUpdateCustomCards,
                onLaunchApp = onLaunchApp,
                onLongPressPin = onLongPressPin,
                loadIcon = loadIcon,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                useVectorIcons = useVectorIcons,
                searchQuery = searchQuery,
                onClearSearch = { onSearchQueryChange("") }
            )
            return@Column
        }

        // Category tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(top = 10.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            filters.forEach { label ->
                val active = selectedFilter == label
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) AvtColors.SurfaceChip else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (active) AvtColors.Amber else Color.Transparent,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { selectedFilter = label }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        color = if (active) AvtColors.AmberBright else AvtColors.Muted,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0x22DAAF72))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Sin resultados", color = AvtColors.Cream, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                            .clickable {
                                onSearchQueryChange("")
                                selectedFilter = "Todas"
                            }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(text = "Restablecer", color = AvtColors.AmberBright, fontSize = 12.sp)
                    }
                }
            }
        } else if (viewMode == AvtAppsViewMode.GRID) {
            val rows = remember(filtered) { filtered.chunked(4) }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(rows) { rowApps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowApps.forEach { app ->
                            AvtGridTile(
                                app = app,
                                badgeCount = notifCountByPkg[app.packageName] ?: 0,
                                monochromeIcons = monochromeIcons,
                                tileSize = 56.dp,
                                loadIcon = loadIcon,
                                onClick = { onLaunchApp(app.packageName) },
                                onLongClick = { onLongPressPin(app) },
                                modifier = Modifier.weight(1f),
                                useVectorIcons = useVectorIcons
                            )
                        }
                        repeat(4 - rowApps.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp),
                contentPadding = PaddingValues(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xD918120B))
                            .border(1.dp, Color(0x26DAAF72), RoundedCornerShape(10.dp))
                            .combinedClickable(
                                onClick = { onLaunchApp(app.packageName) },
                                onLongClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onLongPressPin(app)
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AvtSquircleIcon(
                                packageName = app.packageName,
                                fallbackInitial = app.label.take(1).uppercase(),
                                monochromeIcons = monochromeIcons,
                                size = 40.dp,
                                badgeCount = notifCountByPkg[app.packageName] ?: 0,
                                loadIcon = loadIcon,
                                onClick = null,
                                appLabel = app.label,
                                category = app.category,
                                useVectorIcons = useVectorIcons
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = AvtColors.Cream,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.category.labelEs,
                                    color = AvtColors.Muted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { onLongPressPin(app) },
                            contentAlignment = Alignment.Center
                        ) {
                            AvtStarIcon(
                                tint = if (app.isPinned) AvtColors.AmberBright else AvtColors.Placeholder,
                                filled = app.isPinned,
                                size = 16.dp
                            )
                        }
                    }
                }
            }
        }
    }
}
