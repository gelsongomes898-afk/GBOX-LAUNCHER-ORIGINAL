package com.win11.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.win11.launcher.ui.theme.WinPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TopQuickLinksBar(
    palette: WinPalette,
    isLandscape: Boolean,
    onOpenThisPc: () -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWebOrApp: (List<String>, String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLandscape) {
            // Pontinhos decorativos (estilo Imagem 1)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(7) { idx ->
                    Box(
                        modifier = Modifier
                            .size(if (idx == 4) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx >= 3) palette.accent.copy(alpha = 0.8f)
                                else palette.textSecondary.copy(alpha = 0.45f)
                            )
                    )
                }
            }
        }

        val links = listOf(
            "THIS PC" to { onOpenThisPc() },
            "CONTROL PANEL" to { onOpenSettings() },
            "MUSIC" to { onOpenFolder("Music") },
            "PICTURES" to { onOpenFolder("Pictures") },
            "DOWNLOADS" to { onOpenFolder("Downloads") },
            "YOUTUBE" to { onOpenWebOrApp(listOf("youtube"), "https://youtube.com") },
            "GMAIL" to { onOpenWebOrApp(listOf("gmail", "mail"), "https://mail.google.com") }
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            links.forEach { (label, action) ->
                Text(
                    text = label,
                    color = palette.textSecondary.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { action() }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun DesktopClockWidget(
    palette: WinPalette,
    nowMillis: Long,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    val date = Date(nowMillis)
    val timeText = SimpleDateFormat("h:mm", Locale.getDefault()).format(date)
    val amPm = SimpleDateFormat("a", Locale.ENGLISH).format(date).lowercase()
    val dateLine = SimpleDateFormat("'Today is' dd MMMM, yyyy.", Locale.ENGLISH).format(date)

    Column(
        modifier = modifier.padding(
            start = if (isLandscape) 42.dp else 24.dp,
            top = if (isLandscape) 20.dp else 12.dp
        )
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = timeText,
                color = palette.clockColor,
                fontSize = if (isLandscape) 64.sp else 52.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1.5).sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = amPm,
                color = palette.accentSecondary,
                fontSize = if (isLandscape) 26.sp else 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
        Text(
            text = dateLine,
            color = palette.textSecondary,
            fontSize = if (isLandscape) 14.sp else 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
