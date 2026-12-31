package com.senda.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.senda.launcher.model.CustomAppCard
import com.senda.launcher.model.InstalledApp

@Composable
fun AvtCardsSection(
    apps: List<InstalledApp>,
    customCards: List<CustomAppCard>,
    monochromeIcons: Boolean,
    notifCountByPkg: Map<String, Int>,
    onUpdateCustomCards: (List<CustomAppCard>) -> Unit,
    onLaunchApp: (String) -> Unit,
    onLongPressPin: (InstalledApp) -> Unit,
    loadIcon: (String) -> ImageBitmap?,
    modifier: Modifier = Modifier,
    useVectorIcons: Boolean = false,
    searchQuery: String = "",
    onClearSearch: () -> Unit = {}
) {
    var editingCardId by remember { mutableStateOf<String?>(null) }
    var titleDraft by remember { mutableStateOf("") }
    var selectedPackages by remember { mutableStateOf<List<String>>(emptyList()) }
    var pickerQuery by remember { mutableStateOf("") }

    val visibleApps = remember(apps) {
        apps.filter { !it.isHidden }.sortedBy { it.label.lowercase() }
    }
    val appsByPkg = remember(visibleApps) {
        visibleApps.associateBy { it.packageName }
    }

    if (editingCardId != null) {
        val pickerApps = remember(visibleApps, pickerQuery, selectedPackages) {
            val selectedSet = selectedPackages.toSet()
            val q = pickerQuery.trim()
            visibleApps.filter {
                q.isEmpty() ||
                    it.label.contains(q, ignoreCase = true) ||
                    it.category.labelEs.contains(q, ignoreCase = true)
            }.sortedWith(
                compareByDescending<InstalledApp> { selectedSet.contains(it.packageName) }
                    .thenBy { it.label.lowercase() }
            )
        }

        Column(
            modifier = modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Editor header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingCardId == "new") "Nueva tarjeta" else "Editar tarjeta",
                    color = AvtColors.AmberBright,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                            .clickable {
                                editingCardId = null
                                pickerQuery = ""
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Cancelar", color = AvtColors.Muted, fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AvtColors.Amber)
                            .clickable {
                                val cleanTitle = titleDraft.trim().ifBlank {
                                    "Tarjeta ${customCards.size + 1}"
                                }
                                val nextCards = if (editingCardId == "new") {
                                    customCards + CustomAppCard(
                                        id = "card_${System.currentTimeMillis()}",
                                        title = cleanTitle,
                                        packageNames = selectedPackages
                                    )
                                } else {
                                    customCards.map { c ->
                                        if (c.id == editingCardId) {
                                            c.copy(title = cleanTitle, packageNames = selectedPackages)
                                        } else {
                                            c
                                        }
                                    }
                                }
                                onUpdateCustomCards(nextCards)
                                editingCardId = null
                                pickerQuery = ""
                            }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "Guardar",
                            color = AvtColors.Background,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Card name input
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xE618120B))
                    .border(1.dp, AvtColors.BorderAmber, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (titleDraft.isEmpty()) {
                    Text(
                        text = "Nombre (ej. Trabajo, Banco, Viajes)",
                        color = AvtColors.Placeholder,
                        fontSize = 13.sp
                    )
                }
                BasicTextField(
                    value = titleDraft,
                    onValueChange = { titleDraft = it },
                    singleLine = true,
                    textStyle = TextStyle(color = AvtColors.Cream, fontSize = 14.sp),
                    cursorBrush = SolidColor(AvtColors.AmberBright),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (editingCardId == "new") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Trabajo", "Finanzas", "Día a día", "Viajes").forEach { preset ->
                        val active = titleDraft == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) AvtColors.SurfaceChip else Color(0xCC18120B))
                                .border(
                                    1.dp,
                                    if (active) AvtColors.Amber else AvtColors.Border,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { titleDraft = preset }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = preset,
                                color = if (active) AvtColors.AmberBright else AvtColors.Muted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            } else {
                val currentIdx = customCards.indexOfFirst { it.id == editingCardId }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (currentIdx > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                                    .clickable {
                                        val list = customCards.toMutableList()
                                        val moved = list.removeAt(currentIdx)
                                        list.add(currentIdx - 1, moved)
                                        onUpdateCustomCards(list)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("↑ Subir", color = AvtColors.Cream, fontSize = 11.sp)
                            }
                        }
                        if (currentIdx in 0 until customCards.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                                    .clickable {
                                        val list = customCards.toMutableList()
                                        val moved = list.removeAt(currentIdx)
                                        list.add(currentIdx + 1, moved)
                                        onUpdateCustomCards(list)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("↓ Bajar", color = AvtColors.Cream, fontSize = 11.sp)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                onUpdateCustomCards(customCards.filterNot { it.id == editingCardId })
                                editingCardId = null
                                pickerQuery = ""
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AvtTrashIcon(tint = AvtColors.AlertText, size = 14.dp)
                        Text("Eliminar", color = AvtColors.AlertText, fontSize = 12.sp)
                    }
                }
            }

            // Search apps to include
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xE618120B))
                    .border(1.dp, AvtColors.Border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvtSearchIcon(tint = AvtColors.Gold, size = 15.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (pickerQuery.isEmpty()) {
                        Text("Buscar app para añadir...", color = AvtColors.Placeholder, fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = pickerQuery,
                        onValueChange = { pickerQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = AvtColors.Cream, fontSize = 13.sp),
                        cursorBrush = SolidColor(AvtColors.AmberBright),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (pickerQuery.isNotEmpty()) {
                    Text(
                        text = "×",
                        color = AvtColors.Gold,
                        fontSize = 17.sp,
                        modifier = Modifier.clickable { pickerQuery = "" }
                    )
                }
            }

            Text(
                text = "Seleccionadas: ${selectedPackages.size}",
                color = AvtColors.Gold,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(pickerApps, key = { "pick_${it.packageName}" }) { app ->
                    val isSelected = selectedPackages.contains(app.packageName)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Color(0xE6241A10) else Color(0xBF18120B))
                            .border(
                                1.dp,
                                if (isSelected) AvtColors.BorderAmberStrong else Color(0x1FDAAF72),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                selectedPackages = if (isSelected) {
                                    selectedPackages.filterNot { it == app.packageName }
                                } else {
                                    selectedPackages + app.packageName
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AvtSquircleIcon(
                                packageName = app.packageName,
                                fallbackInitial = app.label.take(1).uppercase(),
                                monochromeIcons = monochromeIcons,
                                size = 34.dp,
                                badgeCount = 0,
                                loadIcon = loadIcon,
                                onClick = null,
                                appLabel = app.label,
                                category = app.category,
                                useVectorIcons = useVectorIcons
                            )
                            Text(
                                text = app.label,
                                color = AvtColors.Cream,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (isSelected) AvtColors.Amber else Color.Transparent)
                                .border(
                                    1.2.dp,
                                    if (isSelected) AvtColors.Amber else AvtColors.Placeholder,
                                    RoundedCornerShape(5.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                AvtCheckIcon(tint = AvtColors.Background, size = 13.dp)
                            }
                        }
                    }
                }
            }
        }
    } else {
        val trimmedQuery = searchQuery.trim()
        val filteredCards = remember(customCards, appsByPkg, trimmedQuery) {
            if (trimmedQuery.isEmpty()) {
                customCards.map { card -> card to card.packageNames.mapNotNull { appsByPkg[it] } }
            } else {
                customCards.mapNotNull { card ->
                    val allCardApps = card.packageNames.mapNotNull { appsByPkg[it] }
                    val titleMatches = card.title.contains(trimmedQuery, ignoreCase = true)
                    val matchingApps = allCardApps.filter { app ->
                        app.label.contains(trimmedQuery, ignoreCase = true) ||
                            app.category.labelEs.contains(trimmedQuery, ignoreCase = true)
                    }
                    when {
                        titleMatches -> card to allCardApps
                        matchingApps.isNotEmpty() -> card to matchingApps
                        else -> null
                    }
                }
            }
        }

        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "cards_toolbar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredCards.size} ${if (filteredCards.size == 1) "tarjeta" else "tarjetas"}",
                        color = AvtColors.Gold,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AvtColors.Amber)
                            .clickable {
                                editingCardId = "new"
                                titleDraft = ""
                                selectedPackages = emptyList()
                                pickerQuery = ""
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AvtPlusIcon(tint = AvtColors.Background, size = 14.dp)
                        Text(
                            text = "Nueva tarjeta",
                            color = AvtColors.Background,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (customCards.isEmpty()) {
                item(key = "cards_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xDB18120B))
                            .border(1.dp, AvtColors.BorderAmber, RoundedCornerShape(12.dp))
                            .padding(horizontal = 20.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Sin tarjetas aún",
                            color = AvtColors.Cream,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, AvtColors.Amber, RoundedCornerShape(6.dp))
                                .clickable {
                                    editingCardId = "new"
                                    titleDraft = ""
                                    selectedPackages = emptyList()
                                    pickerQuery = ""
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Crear tarjeta", color = AvtColors.AmberBright, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            } else if (filteredCards.isEmpty()) {
                item(key = "cards_no_results") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xDB18120B))
                            .border(1.dp, AvtColors.Border, RoundedCornerShape(12.dp))
                            .padding(horizontal = 20.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Sin resultados",
                            color = AvtColors.Cream,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                                .clickable(onClick = onClearSearch)
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text("Limpiar búsqueda", color = AvtColors.AmberBright, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                items(filteredCards, key = { "card_${it.first.id}" }) { (card, cardApps) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xDE18120B))
                            .border(1.dp, AvtColors.BorderAmber, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = card.title,
                                    color = AvtColors.AmberBright,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${cardApps.size} ${if (cardApps.size == 1) "app" else "apps"}",
                                    color = AvtColors.Gold,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AvtColors.SurfaceChip)
                                    .border(1.dp, AvtColors.Border, RoundedCornerShape(6.dp))
                                    .clickable {
                                        editingCardId = card.id
                                        titleDraft = card.title
                                        selectedPackages = card.packageNames
                                        pickerQuery = ""
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("Editar", color = AvtColors.Cream, fontSize = 12.sp)
                            }
                        }

                        HorizontalDivider(color = Color(0x1ADAAF72))

                        if (cardApps.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        editingCardId = card.id
                                        titleDraft = card.title
                                        selectedPackages = card.packageNames
                                        pickerQuery = ""
                                    }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Añadir apps", color = AvtColors.Muted, fontSize = 12.sp)
                            }
                        } else {
                            val rows = cardApps.chunked(4)
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                rows.forEach { rowApps ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowApps.forEach { app ->
                                            AvtGridTile(
                                                app = app,
                                                badgeCount = notifCountByPkg[app.packageName] ?: 0,
                                                monochromeIcons = monochromeIcons,
                                                tileSize = 50.dp,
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
                        }
                    }
                }
            }
        }
    }
}
