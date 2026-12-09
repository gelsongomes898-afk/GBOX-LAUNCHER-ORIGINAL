package com.win11.launcher.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.win11.launcher.model.WinThemeMode

@Immutable
data class WinPalette(
    val mode: WinThemeMode,
    val surfaceGlass: Color,
    val surfaceGlassStrong: Color,
    val cardTile: Color,
    val borderGlow: Color,
    val accent: Color,
    val accentSecondary: Color,
    val clockColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val driveBarFill: Color,
    val driveBarTrack: Color
)

fun getPalette(mode: WinThemeMode): WinPalette = when (mode) {
    WinThemeMode.PLUM_CORAL -> WinPalette(
        mode = mode,
        surfaceGlass = Color(0xD91D192B),
        surfaceGlassStrong = Color(0xEB181424),
        cardTile = Color(0x55362F4B),
        borderGlow = Color(0x45E88885),
        accent = Color(0xFFE88885),
        accentSecondary = Color(0xFFB37892),
        clockColor = Color(0xFFE78E8C),
        textPrimary = Color(0xFFF5EFF7),
        textSecondary = Color(0xFFB7AEC4),
        driveBarFill = Color(0xFF4CC2FF),
        driveBarTrack = Color(0x33FFFFFF)
    )

    WinThemeMode.VIOLET_GLASS -> WinPalette(
        mode = mode,
        surfaceGlass = Color(0xB82A144D),
        surfaceGlassStrong = Color(0xD6200E3D),
        cardTile = Color(0x457C4DFF),
        borderGlow = Color(0x55C084FC),
        accent = Color(0xFFA855F7),
        accentSecondary = Color(0xFF38BDF8),
        clockColor = Color(0xFFE9D5FF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFD8B4FE),
        driveBarFill = Color(0xFF38BDF8),
        driveBarTrack = Color(0x33FFFFFF)
    )
}

fun Modifier.winGlass(
    palette: WinPalette,
    cornerRadius: Dp = 18.dp,
    strong: Boolean = false
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (strong) palette.surfaceGlassStrong else palette.surfaceGlass
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    bg.copy(alpha = (bg.alpha + 0.06f).coerceAtMost(0.96f)),
                    bg
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    palette.borderGlow.copy(alpha = 0.7f),
                    Color.White.copy(alpha = 0.12f),
                    palette.borderGlow.copy(alpha = 0.35f)
                )
            ),
            shape = shape
        )
}

@Composable
fun WinWallpaperBackground(mode: WinThemeMode) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        if (mode == WinThemeMode.PLUM_CORAL) {
            // Fundo escuro Plum + arcos concêntricos Coral (estilo Imagem 1)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1F1B2E), Color(0xFF28223A), Color(0xFF1A1626))
                )
            )
            val centerTopRight = Offset(w * 0.92f, h * 0.12f)
            val radii = listOf(w * 0.62f, w * 0.48f, w * 0.36f, w * 0.25f, w * 0.15f)
            val colors = listOf(
                Color(0xFF372C47),
                Color(0xFF553C58),
                Color(0xFF7D5067),
                Color(0xFFB36874),
                Color(0xFFE58582)
            )
            radii.forEachIndexed { index, r ->
                drawCircle(
                    color = colors[index].copy(alpha = 0.85f),
                    radius = r,
                    center = centerTopRight
                )
            }
            // Arco suave inferior esquerdo
            drawCircle(
                color = Color(0xFF312842).copy(alpha = 0.7f),
                radius = w * 0.42f,
                center = Offset(w * 0.08f, h * 0.95f)
            )
        } else {
            // Fundo Violeta noturno + montanhas + brilho estelar (estilo Imagem 2)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF14082E),
                        Color(0xFF2E1065),
                        Color(0xFF5B21B6),
                        Color(0xFF3B0764)
                    )
                )
            )
            // Brilho central roxo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66C084FC), Color.Transparent),
                    center = Offset(w * 0.55f, h * 0.45f),
                    radius = w * 0.55f
                ),
                center = Offset(w * 0.55f, h * 0.45f),
                radius = w * 0.55f
            )
            // Camada de montanhas traseira
            val hill1 = Path().apply {
                moveTo(0f, h * 0.72f)
                quadraticTo(w * 0.25f, h * 0.54f, w * 0.52f, h * 0.68f)
                quadraticTo(w * 0.8f, h * 0.80f, w, h * 0.58f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(hill1, color = Color(0xFF240B4F).copy(alpha = 0.85f))

            // Camada de montanhas frontal
            val hill2 = Path().apply {
                moveTo(0f, h * 0.84f)
                quadraticTo(w * 0.35f, h * 0.68f, w * 0.68f, h * 0.82f)
                quadraticTo(w * 0.86f, h * 0.88f, w, h * 0.75f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(hill2, color = Color(0xFF140530).copy(alpha = 0.92f))

            // Pontos de estrelas/luzes
            val stars = listOf(
                Offset(0.18f, 0.22f), Offset(0.32f, 0.14f), Offset(0.45f, 0.28f),
                Offset(0.68f, 0.18f), Offset(0.82f, 0.26f), Offset(0.22f, 0.78f),
                Offset(0.75f, 0.84f), Offset(0.58f, 0.62f)
            )
            stars.forEach { pt ->
                drawCircle(
                    color = Color(0xFFE9D5FF).copy(alpha = 0.65f),
                    radius = 3.5f,
                    center = Offset(w * pt.x, h * pt.y)
                )
            }
        }
    }
}
