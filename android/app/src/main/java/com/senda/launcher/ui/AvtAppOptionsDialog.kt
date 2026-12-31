package com.senda.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.senda.launcher.model.CustomAppCard
import com.senda.launcher.model.InstalledApp

@Composable
fun AvtAppOptionsDialog(
    app: InstalledApp,
    customCards: List<CustomAppCard>,
    dockSlotIndex: Int?,
    monochromeIcons: Boolean,
    useVectorIcons: Boolean,
    loadIcon: (String) -> ImageBitmap?,
    onDismiss: () -> Unit,
    onOpenApp: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleInCard: (String) -> Unit,
    onSwapDockSlot: (() -> Unit)?,
    onAppInfo: () -> Unit,
    onUninstallOrRemove: () -> Unit
) {
    val isWebShortcut = app.packageName.startsWith("shortcut:") || app.packageName.startsWith("webapp:")
    var showCardsList by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFA1B130B))
                .border(1.dp, AvtColors.BorderAmberStrong, RoundedCornerShape(14.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // App Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvtSquircleIcon(
                    packageName = app.packageName,
                    fallbackInitial = app.label.take(1).uppercase(),
                    monochromeIcons = monochromeIcons,
                    size = 46.dp,
                    badgeCount = 0,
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
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isWebShortcut) "Acceso web" else app.category.labelEs,
                        color = AvtColors.Gold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            HorizontalDivider(color = Color(0x28DAAF72))

            // Primary Actions
            AvtOptionMenuRow(
                label = "Abrir",
                tint = AvtColors.AmberBright,
                onClick = {
                    onDismiss()
                    onOpenApp()
                }
            )
            AvtOptionMenuRow(
                label = if (app.isPinned) "Quitar de fijadas" else "Fijar en Inicio",
                tint = AvtColors.Cream,
                onClick = {
                    onTogglePin()
                    onDismiss()
                }
            )
            if (dockSlotIndex != null && onSwapDockSlot != null) {
                AvtOptionMenuRow(
                    label = "Cambiar app en dock",
                    tint = AvtColors.Cream,
                    onClick = {
                        onDismiss()
                        onSwapDockSlot()
                    }
                )
            }
            if (customCards.isNotEmpty()) {
                AvtOptionMenuRow(
                    label = if (showCardsList) "Ocultar tarjetas" else "Agregar a tarjeta",
                    tint = AvtColors.Cream,
                    onClick = { showCardsList = !showCardsList }
                )
                if (showCardsList) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC120D08))
                            .border(1.dp, Color(0x26DAAF72), RoundedCornerShape(8.dp))
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        customCards.forEach { card ->
                            val isMember = card.packageNames.contains(app.packageName)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isMember) Color(0x33E88528) else Color.Transparent)
                                    .clickable { onToggleInCard(card.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = card.title,
                                    color = if (isMember) AvtColors.AmberBright else AvtColors.Cream,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isMember) AvtColors.Amber else Color.Transparent)
                                        .border(
                                            1.2.dp,
                                            if (isMember) AvtColors.Amber else AvtColors.Gold.copy(alpha = 0.6f),
                                            RoundedCornerShape(4.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isMember) {
                                        AvtCheckIcon(tint = AvtColors.Background, size = 12.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!app.packageName.startsWith("webapp:")) {
                AvtOptionMenuRow(
                    label = "Información de la app",
                    tint = AvtColors.Cream,
                    onClick = {
                        onDismiss()
                        onAppInfo()
                    }
                )
            }

            if (!isWebShortcut) {
                AvtOptionMenuRow(
                    label = "Desinstalar",
                    tint = AvtColors.AlertText,
                    onClick = {
                        onDismiss()
                        onUninstallOrRemove()
                    }
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x662A1F14))
                    .border(1.dp, Color(0x28DAAF72), RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismiss)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Cerrar",
                    color = AvtColors.Muted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AvtOptionMenuRow(
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xB321180F))
            .border(1.dp, Color(0x24DAAF72), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = tint,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        AvtArrowRightIcon(tint = tint.copy(alpha = 0.7f), size = 14.dp)
    }
}
