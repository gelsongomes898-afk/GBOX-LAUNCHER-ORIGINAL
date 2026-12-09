package com.win11.launcher.ui.components

import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.win11.launcher.model.StorageDrive
import com.win11.launcher.ui.theme.WinPalette
import com.win11.launcher.ui.theme.winGlass
import com.win11.launcher.utils.SystemHelper
import java.io.File
import kotlin.math.roundToInt

@Composable
fun ThisPcExplorerWindow(
    palette: WinPalette,
    initialFolder: File?,
    isLandscape: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val drives = remember { SystemHelper.getStorageDrives() }
    var currentDir by remember(initialFolder) { mutableStateOf(initialFolder) }
    var hasPermission by remember { mutableStateOf(SystemHelper.hasStoragePermission(context)) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val quickFolders = remember {
        listOf(
            Triple("Desktop", Icons.Rounded.Computer, null),
            Triple("Downloads", Icons.Rounded.Download, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)),
            Triple("Documents", Icons.Rounded.Description, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)),
            Triple("Pictures", Icons.Rounded.Image, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)),
            Triple("Music", Icons.Rounded.MusicNote, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)),
            Triple("Videos", Icons.Rounded.VideoLibrary, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES))
        )
    }

    Column(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .then(
                if (isLandscape) Modifier.width(560.dp).height(340.dp)
                else Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(430.dp)
            )
            .winGlass(palette, cornerRadius = 16.dp, strong = true)
    ) {
        // Barra de Título (arrastável em paisagem!) + botões macOS (vermelho/amarelo/verde)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.25f))
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    }
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (currentDir != null) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "Voltar",
                        tint = palette.textPrimary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable {
                                val parent = currentDir?.parentFile
                                currentDir = if (parent != null && parent.absolutePath.startsWith(Environment.getExternalStorageDirectory().absolutePath)) {
                                    parent
                                } else null
                            }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Icon(
                    imageVector = Icons.Rounded.Computer,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = currentDir?.name ?: "This PC",
                    color = palette.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Botões coloridos estilo das imagens
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WindowDot(Color(0xFF34D399)) {
                    hasPermission = SystemHelper.hasStoragePermission(context)
                }
                WindowDot(Color(0xFFFBBF24)) { currentDir = null }
                WindowDot(Color(0xFFF87171)) { onClose() }
            }
        }

        // Conteúdo: Sidebar + Painel Principal
        Row(modifier = Modifier.fillMaxSize()) {
            // Barra Lateral
            Column(
                modifier = Modifier
                    .width(if (isLandscape) 145.dp else 115.dp)
                    .fillMaxHeight()
                    .background(Color.Black.copy(alpha = 0.16f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickFolders.forEach { (name, icon, dir) ->
                    val selected = (dir == null && currentDir == null) || (dir != null && currentDir?.absolutePath == dir.absolutePath)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) palette.accent.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable {
                                hasPermission = SystemHelper.hasStoragePermission(context)
                                currentDir = dir
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) palette.accent else palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = name,
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Painel Principal (Drives ou Lista de Arquivos)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(14.dp)
            ) {
                if (currentDir == null) {
                    Column {
                        Text(
                            text = "Devices and drives",
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(drives) { drive ->
                                DriveCard(drive = drive, palette = palette) {
                                    hasPermission = SystemHelper.hasStoragePermission(context)
                                    currentDir = drive.path
                                }
                            }
                        }
                    }
                } else if (!hasPermission) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Permita acesso aos arquivos para navegar nesta pasta",
                            color = palette.textSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Conceder permissão",
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.accent.copy(alpha = 0.35f))
                                .clickable { SystemHelper.requestAllFilesPermission(context) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    val files = remember(currentDir) { SystemHelper.listFiles(currentDir!!) }
                    if (files.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Pasta vazia", color = palette.textSecondary, fontSize = 12.sp)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(files, key = { it.absolutePath }) { file ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .clickable {
                                            if (file.isDirectory) currentDir = file
                                            else SystemHelper.openFile(context, file)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (file.isDirectory) Icons.Rounded.Folder else Icons.Rounded.InsertDriveFile,
                                        contentDescription = null,
                                        tint = if (file.isDirectory) Color(0xFFFBBF24) else palette.accentSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = file.name,
                                        color = palette.textPrimary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!file.isDirectory) {
                                        Text(
                                            text = SystemHelper.formatSize(file.length()),
                                            color = palette.textSecondary,
                                            fontSize = 10.sp
                                        )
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

@Composable
private fun WindowDot(color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(11.dp)
            .clip(CircleShape)
            .background(color)
            .clickable { onClick() }
    )
}

@Composable
private fun DriveCard(
    drive: StorageDrive,
    palette: WinPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.cardTile)
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Storage,
            contentDescription = null,
            tint = palette.driveBarFill,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = drive.name,
                color = palette.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(palette.driveBarTrack)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(drive.usedFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(palette.driveBarFill)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${SystemHelper.formatSize(drive.freeBytes)} free of ${SystemHelper.formatSize(drive.totalBytes)}",
                color = palette.textSecondary,
                fontSize = 10.sp
            )
        }
    }
}
