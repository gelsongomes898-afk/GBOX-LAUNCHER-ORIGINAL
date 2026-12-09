package com.win11.launcher.model

import androidx.compose.ui.graphics.ImageBitmap
import java.io.File

enum class WinThemeMode {
    PLUM_CORAL,   // Imagem 1: Escuro Roxo/Grafite + Coral
    VIOLET_GLASS  // Imagem 2: Violeta vibrante + Glassmorphism
}

data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: ImageBitmap?
)

data class StorageDrive(
    val name: String,
    val letter: String,
    val totalBytes: Long,
    val freeBytes: Long,
    val path: File
) {
    val usedBytes: Long get() = (totalBytes - freeBytes).coerceAtLeast(0L)
    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

data class SystemStatus(
    val batteryLevel: Int = 100,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = true
)
