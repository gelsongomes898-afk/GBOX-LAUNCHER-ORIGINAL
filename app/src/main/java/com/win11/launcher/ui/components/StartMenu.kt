package com.win11.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.win11.launcher.model.AppInfo
import com.win11.launcher.ui.theme.WinPalette
import com.win11.launcher.ui.theme.winGlass

@Composable
fun WinStartMenu(
    palette: WinPalette,
    allApps: List<AppInfo>,
    pinnedApps: List<AppInfo>,
    isLandscape: Boolean,
    onLaunchApp: (AppInfo) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHomeChooser: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(allApps, searchQuery) {
        if (searchQuery.isBlank()) allApps
        else allApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    val groupedApps = remember(filteredApps) {
        filteredApps.groupBy { app ->
            val first = app.label.firstOrNull()?.uppercaseChar() ?: '#'
            if (first.isLetter()) first.toString() else "#"
        }
    }

    Column(
        modifier = modifier
            .then(
                if (isLandscape) Modifier.width(620.dp).height(430.dp)
                else Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(520.dp)
            )
            .winGlass(palette, cornerRadius = 20.dp, strong = true)
            .padding(16.dp)
    ) {
        // Barra superior do Menu Iniciar: Usuário + Busca + Tema + Configurações
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
            }

            if (isLandscape) {
                Text(
                    text = "Windows 11",
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Barra de pesquisa
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search for apps...",
                            color = palette.textSecondary.copy(alpha = 0.65f),
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Limpar",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(16.dp).clickable { searchQuery = "" }
                    )
                }
            }

            IconButton(onClick = onToggleTheme, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Palette, contentDescription = "Tema", tint = palette.accent)
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Settings, contentDescription = "Configurações", tint = palette.textSecondary)
            }
            IconButton(onClick = onOpenHomeChooser, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Trocar Launcher", tint = palette.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isLandscape) {
            // Layout 2 colunas (exatamente como a Imagem 1!)
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Esquerda: Lista alfabética All Apps
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.22f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "All (${filteredApps.size})",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 8.dp, start = 6.dp)
                    )
                    AllAppsAlphabeticalList(
                        groupedApps = groupedApps,
                        palette = palette,
                        onLaunchApp = {
                            onLaunchApp(it)
                            onClose()
                        }
                    )
                }

                // Direita: Grade Pinned + Recommended
                Column(
                    modifier = Modifier.weight(1.1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pinned",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(pinnedApps.take(9)) { app ->
                            PinnedAppTile(app = app, palette = palette) {
                                onLaunchApp(app)
                                onClose()
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Recommended",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.cardTile)
                            .clickable {
                                allApps.firstOrNull()?.let {
                                    onLaunchApp(it)
                                    onClose()
                                }
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.InsertDriveFile,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = allApps.firstOrNull()?.label ?: "Launcher Settings",
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Frequently used app",
                                color = palette.textSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        } else {
            // Layout Celular (Retrato) com abas Pinned / All Apps
            var showAllTab by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabChip("Pinned", !showAllTab, palette) { showAllTab = false }
                TabChip("All Apps (${filteredApps.size})", showAllTab, palette) { showAllTab = true }
            }

            if (showAllTab || searchQuery.isNotEmpty()) {
                AllAppsAlphabeticalList(
                    groupedApps = groupedApps,
                    palette = palette,
                    onLaunchApp = {
                        onLaunchApp(it)
                        onClose()
                    }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(pinnedApps.take(12)) { app ->
                        PinnedAppTile(app = app, palette = palette) {
                            onLaunchApp(app)
                            onClose()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabChip(
    text: String,
    selected: Boolean,
    palette: WinPalette,
    onClick: () -> Unit
) {
    Text(
        text = text,
        color = if (selected) palette.textPrimary else palette.textSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) palette.accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.06f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
private fun AllAppsAlphabeticalList(
    groupedApps: Map<String, List<AppInfo>>,
    palette: WinPalette,
    onLaunchApp: (AppInfo) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        groupedApps.forEach { (letter, apps) ->
            item(key = "header_$letter") {
                Text(
                    text = letter,
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            items(apps, key = { it.packageName }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onLaunchApp(app) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (app.icon != null) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            modifier = Modifier.size(24.dp).clip(RoundedCornerShape(6.dp))
                        )
                    } else {
                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = app.label,
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            item { HorizontalDivider(color = Color.White.copy(alpha = 0.05f)) }
        }
    }
}

@Composable
private fun PinnedAppTile(
    app: AppInfo,
    palette: WinPalette,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.cardTile)
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp))
            )
        } else {
            Icon(Icons.Rounded.Apps, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(34.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            color = palette.textPrimary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
