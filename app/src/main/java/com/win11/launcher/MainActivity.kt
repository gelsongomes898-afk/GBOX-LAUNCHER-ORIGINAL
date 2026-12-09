package com.win11.launcher

import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.win11.launcher.model.AppInfo
import com.win11.launcher.model.WinThemeMode
import com.win11.launcher.ui.components.*
import com.win11.launcher.ui.theme.WinWallpaperBackground
import com.win11.launcher.ui.theme.getPalette
import com.win11.launcher.utils.SystemHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Win11DesktopLauncher()
        }
    }
}

@Composable
fun Win11DesktopLauncher() {
    val context = LocalContext.current

    var themeMode by remember { mutableStateOf(WinThemeMode.PLUM_CORAL) }
    val palette = remember(themeMode) { getPalette(themeMode) }

    var allApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var isStartOpen by remember { mutableStateOf(false) }
    var isThisPcOpen by remember { mutableStateOf(true) }
    var explorerInitialDir by remember { mutableStateOf<File?>(null) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var systemStatus by remember { mutableStateOf(SystemHelper.getSystemStatus(context)) }

    // Carrega os apps instalados em segundo plano
    LaunchedEffect(Unit) {
        allApps = withContext(Dispatchers.IO) {
            SystemHelper.loadInstalledApps(context)
        }
    }

    // Atualiza relógio e bateria periodicamente
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            systemStatus = SystemHelper.getSystemStatus(context)
            delay(15_000L)
        }
    }

    // Apps favoritos fixados automaticamente (Chrome, YouTube, Play Store, Câmera, etc.)
    val pinnedApps = remember(allApps) {
        val keywords = listOf("chrome", "youtube", "play", "camera", "spotify", "gallery", "photos", "gmail", "whatsapp", "discord", "settings", "clock")
        val preferred = allApps.filter { app ->
            val pkg = app.packageName.lowercase()
            val lbl = app.label.lowercase()
            keywords.any { pkg.contains(it) || lbl.contains(it) }
        }
        (preferred + allApps).distinctBy { it.packageName }.take(12)
    }

    // Botão voltar do Android fecha janelas sem sair do Launcher
    BackHandler(enabled = isStartOpen || isThisPcOpen) {
        when {
            isStartOpen -> isStartOpen = false
            isThisPcOpen -> isThisPcOpen = false
        }
    }

    val toggleTheme: () -> Unit = {
        themeMode = if (themeMode == WinThemeMode.PLUM_CORAL) {
            WinThemeMode.VIOLET_GLASS
        } else {
            WinThemeMode.PLUM_CORAL
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (isStartOpen) isStartOpen = false
            }
    ) {
        val isLandscape = maxWidth > maxHeight

        // Papel de parede dinâmico dos dois temas
        WinWallpaperBackground(mode = themeMode)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            // 1. Barra Superior + Relógio Gigante
            Column(modifier = Modifier.fillMaxWidth().align(Alignment.TopStart)) {
                TopQuickLinksBar(
                    palette = palette,
                    isLandscape = isLandscape,
                    onOpenThisPc = {
                        explorerInitialDir = null
                        isThisPcOpen = true
                        isStartOpen = false
                    },
                    onOpenFolder = { folderName ->
                        val type = when (folderName) {
                            "Music" -> Environment.DIRECTORY_MUSIC
                            "Pictures" -> Environment.DIRECTORY_PICTURES
                            else -> Environment.DIRECTORY_DOWNLOADS
                        }
                        explorerInitialDir = Environment.getExternalStoragePublicDirectory(type)
                        isThisPcOpen = true
                        isStartOpen = false
                    },
                    onOpenSettings = { SystemHelper.openAndroidSettings(context) },
                    onOpenWebOrApp = { kw, url -> SystemHelper.launchAppOrUrl(context, kw, url) }
                )

                DesktopClockWidget(
                    palette = palette,
                    nowMillis = nowMillis,
                    isLandscape = isLandscape
                )
            }

            // 2. Dock Lateral Flutuante (visível em Paisagem, estilo Imagem 2)
            if (isLandscape) {
                LeftFloatingDock(
                    palette = palette,
                    pinnedApps = pinnedApps,
                    onOpenThisPc = {
                        explorerInitialDir = null
                        isThisPcOpen = !isThisPcOpen
                    },
                    onToggleStart = { isStartOpen = !isStartOpen },
                    onOpenSettings = { SystemHelper.openAndroidSettings(context) },
                    onToggleTheme = toggleTheme,
                    onLaunchApp = { SystemHelper.launchApp(context, it.packageName) },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 14.dp)
                )
            }

            // 3. Janela Flutuante "This PC"
            AnimatedVisibility(
                visible = isThisPcOpen,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f),
                modifier = Modifier
                    .align(if (isLandscape) Alignment.BottomEnd else Alignment.Center)
                    .padding(
                        end = if (isLandscape) 24.dp else 0.dp,
                        bottom = if (isLandscape) 74.dp else 40.dp
                    )
            ) {
                ThisPcExplorerWindow(
                    palette = palette,
                    initialFolder = explorerInitialDir,
                    isLandscape = isLandscape,
                    onClose = { isThisPcOpen = false }
                )
            }

            // 4. Menu Iniciar Flutuante
            AnimatedVisibility(
                visible = isStartOpen,
                enter = fadeIn() + slideInVertically { it / 4 },
                exit = fadeOut() + slideOutVertically { it / 4 },
                modifier = Modifier
                    .align(if (isLandscape) Alignment.BottomStart else Alignment.BottomCenter)
                    .padding(
                        start = if (isLandscape) 16.dp else 0.dp,
                        bottom = 74.dp
                    )
            ) {
                WinStartMenu(
                    palette = palette,
                    allApps = allApps,
                    pinnedApps = pinnedApps,
                    isLandscape = isLandscape,
                    onLaunchApp = { SystemHelper.launchApp(context, it.packageName) },
                    onToggleTheme = toggleTheme,
                    onOpenSettings = { SystemHelper.openAndroidSettings(context) },
                    onOpenHomeChooser = { SystemHelper.openHomeChooser(context) },
                    onClose = { isStartOpen = false }
                )
            }

            // 5. Barra de Tarefas estilo Windows 11
            WinTaskbar(
                palette = palette,
                isStartOpen = isStartOpen,
                isThisPcOpen = isThisPcOpen,
                pinnedApps = pinnedApps,
                systemStatus = systemStatus,
                nowMillis = nowMillis,
                isLandscape = isLandscape,
                onToggleStart = { isStartOpen = !isStartOpen },
                onToggleThisPc = {
                    explorerInitialDir = null
                    isThisPcOpen = !isThisPcOpen
                },
                onToggleTheme = toggleTheme,
                onLaunchApp = { SystemHelper.launchApp(context, it.packageName) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
