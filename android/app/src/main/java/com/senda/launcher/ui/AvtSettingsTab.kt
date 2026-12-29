package com.senda.launcher.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AvtSettingsTab(
    avtState: AvtPrefsState,
    notificationPermissionGranted: Boolean,
    onUpdateAvtState: (AvtPrefsState) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onRequestNotificationAccess: () -> Unit,
    onOpenRestrictedSettings: () -> Unit,
    onOpenDeskMode: () -> Unit,
    onOpenAdvancedSettings: (String) -> Unit
) {
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Ajustes",
            color = AvtColors.AmberBright,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )

        // Wallpaper Picker
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xE018120B))
                .border(1.dp, AvtColors.Border, RoundedCornerShape(10.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Fondo de pantalla", color = AvtColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AvtWallpaper.entries.forEach { wp ->
                    val selected = avtState.wallpaper == wp
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) AvtColors.AmberBright else AvtColors.Border,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onUpdateAvtState(avtState.copy(wallpaper = wp)) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .background(AvtColors.Background)
                        ) {
                            if (wp.drawableRes != null) {
                                Image(
                                    painter = painterResource(wp.drawableRes),
                                    contentDescription = wp.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Text(
                            text = wp.label,
                            color = if (selected) AvtColors.AmberBright else AvtColors.Cream,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(vertical = 5.dp)
                        )
                    }
                }
            }

            if (avtState.wallpaper != AvtWallpaper.NINGUNO) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Intensidad", color = AvtColors.Muted, fontSize = 12.sp)
                        Text(
                            "${avtState.wallpaperOpacity}%",
                            color = AvtColors.AmberBright,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Slider(
                        value = avtState.wallpaperOpacity.toFloat(),
                        onValueChange = { onUpdateAvtState(avtState.copy(wallpaperOpacity = it.toInt())) },
                        valueRange = 15f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = AvtColors.AmberBright,
                            activeTrackColor = AvtColors.Amber,
                            inactiveTrackColor = Color(0x33DAAF72)
                        )
                    )
                }
            }
        }

        // Visual Toggles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xE018120B))
                .border(1.dp, AvtColors.Border, RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            AvtSwitchItem(
                title = "Miss Minutes",
                checked = avtState.showMissMinutes,
                onCheckedChange = { onUpdateAvtState(avtState.copy(showMissMinutes = it)) }
            )
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtSwitchItem(
                title = "Iconos vectoriales AVT",
                checked = avtState.previewVectorIcons,
                onCheckedChange = { onUpdateAvtState(avtState.copy(previewVectorIcons = it)) }
            )
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtSwitchItem(
                title = "Iconos en ámbar AVT",
                checked = avtState.monochromeIcons,
                onCheckedChange = { onUpdateAvtState(avtState.copy(monochromeIcons = it)) }
            )
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtSwitchItem(
                title = "Barra superior AVT",
                checked = avtState.customStatusBar,
                onCheckedChange = { onUpdateAvtState(avtState.copy(customStatusBar = it)) }
            )
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtSwitchItem(
                title = "Efecto CRT",
                checked = avtState.crtEffect,
                onCheckedChange = { onUpdateAvtState(avtState.copy(crtEffect = it)) }
            )
            if (avtState.crtEffect) {
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Intensidad CRT", color = AvtColors.Muted, fontSize = 12.sp)
                        Text(
                            "${avtState.crtIntensity}%",
                            color = AvtColors.AmberBright,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Slider(
                        value = avtState.crtIntensity.toFloat(),
                        onValueChange = { onUpdateAvtState(avtState.copy(crtIntensity = it.toInt())) },
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = AvtColors.AmberBright,
                            activeTrackColor = AvtColors.Amber,
                            inactiveTrackColor = Color(0x33DAAF72)
                        )
                    )
                }
            }
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtSwitchItem(
                title = "Formato 24 horas",
                checked = avtState.use24Hour,
                onCheckedChange = { onUpdateAvtState(avtState.copy(use24Hour = it)) }
            )
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtSwitchItem(
                title = "Segundero",
                checked = avtState.showSeconds,
                onCheckedChange = { onUpdateAvtState(avtState.copy(showSeconds = it)) }
            )
        }

        // Android System Actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xE018120B))
                .border(1.dp, AvtColors.Border, RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            AvtActionRow("Launcher predeterminado", onClick = onRequestDefaultHome)
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtActionRow(
                title = if (notificationPermissionGranted) "Notificaciones (Activo)" else "Activar notificaciones",
                onClick = onRequestNotificationAccess
            )
            if (!notificationPermissionGranted) {
                HorizontalDivider(color = Color(0x1ADAAF72))
                AvtActionRow("Permitir ajustes restringidos", onClick = onOpenRestrictedSettings)
            }
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtActionRow("Fijar apps de inicio", onClick = { onOpenAdvancedSettings("pinned") })
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtActionRow("Modo estación reloj", onClick = onOpenDeskMode)
            HorizontalDivider(color = Color(0x1ADAAF72))
            AvtActionRow("Ajustes avanzados", onClick = { onOpenAdvancedSettings("main") })
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun AvtSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = AvtColors.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AvtColors.Background,
                checkedTrackColor = AvtColors.AmberBright,
                uncheckedThumbColor = AvtColors.Gold,
                uncheckedTrackColor = AvtColors.SurfaceChip,
                uncheckedBorderColor = AvtColors.Border
            )
        )
    }
}

@Composable
private fun AvtActionRow(
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = AvtColors.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        AvtArrowRightIcon(tint = AvtColors.AmberBright, size = 16.dp)
    }
}
