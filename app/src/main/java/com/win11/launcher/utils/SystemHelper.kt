package com.win11.launcher.utils

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import com.win11.launcher.model.AppInfo
import com.win11.launcher.model.StorageDrive
import com.win11.launcher.model.SystemStatus
import java.io.File
import java.util.Locale

object SystemHelper {

    fun loadInstalledApps(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        val selfPackage = context.packageName

        return resolveInfos
            .filter { it.activityInfo.packageName != selfPackage }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val label = info.loadLabel(pm).toString()
                val bitmap = runCatching {
                    info.loadIcon(pm).toBitmap(width = 96, height = 96).asImageBitmap()
                }.getOrNull()
                AppInfo(
                    label = label,
                    packageName = info.activityInfo.packageName,
                    icon = bitmap
                )
            }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    fun launchApp(context: Context, packageName: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } else {
            Toast.makeText(context, "App não encontrado", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchAppOrUrl(context: Context, possiblePackageKeywords: List<String>, fallbackUrl: String? = null) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        val apps = pm.queryIntentActivities(intent, 0)
        val match = apps.firstOrNull { resolve ->
            val pkg = resolve.activityInfo.packageName.lowercase()
            val lbl = resolve.loadLabel(pm).toString().lowercase()
            possiblePackageKeywords.any { kw -> pkg.contains(kw) || lbl.contains(kw) }
        }
        if (match != null) {
            launchApp(context, match.activityInfo.packageName)
        } else if (fallbackUrl != null) {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        } else {
            Toast.makeText(context, "Nenhum app compatível encontrado", Toast.LENGTH_SHORT).show()
        }
    }

    fun openAndroidSettings(context: Context) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openHomeChooser(context: Context) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun hasStoragePermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            context.checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        }
    }

    fun requestAllFilesPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.onFailure {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    fun getStorageDrives(): List<StorageDrive> {
        val root = Environment.getExternalStorageDirectory()
        val stat = StatFs(root.path)
        val total = stat.blockCountLong * stat.blockSizeLong
        val free = stat.availableBlocksLong * stat.blockSizeLong

        return listOf(
            StorageDrive(
                name = "Win11Pro (C:)",
                letter = "C:",
                totalBytes = total,
                freeBytes = free,
                path = root
            ),
            StorageDrive(
                name = "Downloads (D:)",
                letter = "D:",
                totalBytes = total,
                freeBytes = free,
                path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            ),
            StorageDrive(
                name = "Pictures (E:)",
                letter = "E:",
                totalBytes = total,
                freeBytes = free,
                path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            ),
            StorageDrive(
                name = "Music & Docs (F:)",
                letter = "F:",
                totalBytes = total,
                freeBytes = free,
                path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            )
        )
    }

    fun listFiles(dir: File): List<File> {
        val files = dir.listFiles()?.toList() ?: emptyList()
        return files.sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase() })
    }

    fun openFile(context: Context, file: File) {
        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val ext = file.extension.lowercase()
            val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Não foi possível abrir: ${file.name}", Toast.LENGTH_SHORT).show()
        }
    }

    fun formatSize(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1.0) {
            String.format(Locale.US, "%.1f GB", gb)
        } else {
            val mb = bytes / (1024.0 * 1024.0)
            String.format(Locale.US, "%.0f MB", mb)
        }
    }

    fun getSystemStatus(context: Context): SystemStatus {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val pct = ((level / scale.toFloat()) * 100).toInt().coerceIn(0, 100)

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = cm.getNetworkCapabilities(network)
        val wifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        return SystemStatus(batteryLevel = pct, isCharging = isCharging, isWifiConnected = wifi)
    }
}
