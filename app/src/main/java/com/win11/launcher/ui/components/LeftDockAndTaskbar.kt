package com.win11.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.win11.launcher.model.AppInfo
import com.win11.launcher.model.SystemStatus
import com.win11.launcher.ui.theme.WinPalette
import com.win11.launcher.ui.theme.winGlass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LeftFloatingDock(
    palette: WinPalette,
    pinnedApps: List<AppInfo>,
    onOpenThisPc: () -> Unit,
    onToggleStart: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .winGlass(palette, cornerRadius = 24.dp)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DockIconButton(
            icon = Icons.Rounded.Folder,
            tint = Color(0xFF60A5FA),
            onClick = onOpenThisPc
        )
        pinnedApps.take(4).forEach { app ->
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable { onLaunchApp(app) },
                contentAlignment = Alignment.Center
            ) {
                if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.label,
                        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp))
                    )
                } else {
                    Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = palette.textPrimary)
                }
            }
        }
        DockIconButton(
            icon = Icons.Rounded.Settings,
            tint = Color(0xFFFBBF24),
            onClick = onOpenSettings
        )
        HorizontalDivider(
            modifier = Modifier.width(24.dp),
            color = Color.White.copy(alpha = 0.2f)
        )
        DockIconButton(
            icon = Icons.Rounded.GridView,
            tint = palette.accent,
            onClick = onToggleStart
        )
        DockIconButton(
            icon = Icons.Rounded.Palette,
            tint = Color(0xFF34D399),
            onClick = onToggleTheme
        )
    }
}

@Composable
private fun DockIconButton(
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.16f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun WinTaskbar(
    palette: WinPalette,
    isStartOpen: Boolean,
    isThisPcOpen: Boolean,
    pinnedApps: List<AppInfo>,
    systemStatus: SystemStatus,
    nowMillis: Long,
    isLandscape: Boolean,
    onToggleStart: () -> Unit,
    onToggleThisPc: () -> Unit,
    onToggleTheme: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val date = Date(nowMillis)
    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    val dateStr = SimpleDateFormat("EEE dd MMM", Locale.ENGLISH).format(date)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .winGlass(palette, cornerRadius = 16.dp, strong = true)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Esquerda: Clima / Tema (em landscape)
        if (isLandscape) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleTheme() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "Trocar Tema",
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (palette.mode.name == "PLUM_CORAL") "Plum Coral" else "Violet Glass",
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Centro / Esquerda: Iniciar + Explorer + Apps Fixados
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Botão Windows Start
            TaskbarActionIcon(
                selected = isStartOpen,
                palette = palette,
                onClick = onToggleStart
            ) {
                Icon(
                    imageVector = Icons.Rounded.Window,
                    contentDescription = "Menu Iniciar",
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(22.dp)
                )
            }

            // Botão File Explorer / This PC
            TaskbarActionIcon(
                selected = isThisPcOpen,
                palette = palette,
                onClick = onToggleThisPc
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = "This PC",
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(22.dp)
                )
            }

            val maxPinned = if (isLandscape) 6 else 3
            pinnedApps.take(maxPinned).forEach { app ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onLaunchApp(app) }
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (app.icon != null) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            modifier = Modifier.size(26.dp).clip(RoundedCornerShape(6.dp))
                        )
                    } else {
                        Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = palette.textPrimary)
                    }
                }
            }
        }

        // Direita: System Tray (Wi-Fi, Bateria, Relógio)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable { onToggleTheme() }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = if (systemStatus.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                contentDescription = "Wi-Fi",
                tint = palette.textPrimary,
                modifier = Modifier.size(16.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (systemStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                    contentDescription = "Bateria",
                    tint = if (systemStatus.batteryLevel <= 20) Color(0xFFF87171) else palette.textPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${systemStatus.batteryLevel}%",
                    color = palette.textSecondary,
                    fontSize = 11.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = timeStr,
                    color = palette.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (isLandscape) {
                    Text(
                        text = dateStr,
                        color = palette.textSecondary,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskbarActionIcon(
    selected: Boolean,
    palette: WinPalette,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        content()
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 14.dp else 4.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(if (selected) palette.accent else Color.Transparent)
        )
    }
}
