package com.museai.container.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.museai.container.R

/**
 * Bahasa desain HQ 8-bit retro-terminal, dark-only.
 * Token disalin apa adanya dari inspeksi HQ: radius 0, tanpa gradien, tanpa blur,
 * border hitam tebal + bayangan keras (hard shadow) tanpa blur.
 */
object HqColors {
    val Bg = Color(0xFF161009)
    val Card = Color(0xFF221709)
    val Card2 = Color(0xFF2B1D0B)
    val Text = Color(0xFFF3E9D2)
    val TextDim = Color(0xFFA08B6D)
    val Border = Color(0xFF000000)
    val Tan = Color(0xFFE0C48F)
    val Claude = Color(0xFFD97757)
    val Green = Color(0xFF9EC49A)
    val Red = Color(0xFFE0654F)
    val Field = Color(0xFF17100A)
    val Rail = Color(0xFF1D130A)
    val OnAccent = Color(0xFF000000)
}

/**
 * Nama token lama dipertahankan supaya seluruh layar tetap terkompilasi,
 * nilainya sekarang menunjuk palet HQ. Jangan tambah warna baru di luar HqColors.
 */
object MuseColors {
    val CanvasBg = HqColors.Bg
    val SurfaceWhite = HqColors.Card
    val SurfaceSand = HqColors.Card2
    val Ink = HqColors.Text

    val TextPrimary = HqColors.Text
    val TextSecondary = HqColors.TextDim
    val TextMuted = HqColors.TextDim

    val Teal = HqColors.Tan
    val TealDeep = HqColors.Tan
    val TealSoft = HqColors.Card2
    val TealBg = HqColors.Rail
    val TealInk = HqColors.TextDim

    val Yellow = HqColors.Claude
    val YellowSoft = HqColors.Card2
    val YellowBg = HqColors.Rail
    val YellowInk = HqColors.Text

    val Pink = HqColors.Red
    val PinkSoft = HqColors.Card2
    val PinkBg = HqColors.Rail
    val PinkDeep = HqColors.Red

    val Lavender = HqColors.Tan
    val LavenderSoft = HqColors.Card2
    val LavenderBg = HqColors.Rail
    val LavenderDeep = HqColors.TextDim

    val Orange = HqColors.Claude
    val OrangeSoft = HqColors.Card2
    val OrangeBg = HqColors.Rail
    val OrangeInk = HqColors.OnAccent

    val BorderSubtle = HqColors.Border
    val BorderStrong = HqColors.Border

    // Chrome WebView muse.ai tetap gelap, dipetakan ke token HQ.
    val ObsidianBg = HqColors.Bg
    val SurfaceGlass = HqColors.Card
    val SurfaceElevated = HqColors.Card2
    val MintPrimary = HqColors.Green
    val MintBright = HqColors.Green
    val InkOnMint = HqColors.OnAccent
    val WorkspaceTextPrimary = HqColors.Text
    val WorkspaceTextSecondary = HqColors.TextDim
    val WorkspaceTextMuted = HqColors.TextDim
    val WorkspaceBorder = HqColors.Border

    val StatusActive = HqColors.Green
    val StatusNew = HqColors.Claude
    val DangerRed = HqColors.Red
    val DangerInk = HqColors.OnAccent
}

val HqPixel = FontFamily(Font(R.font.press_start_2p))
val HqMono = FontFamily(Font(R.font.vt323))

private val HqDarkColorScheme = darkColorScheme(
    primary = HqColors.Claude,
    onPrimary = HqColors.OnAccent,
    primaryContainer = HqColors.Card2,
    onPrimaryContainer = HqColors.Text,
    secondary = HqColors.Tan,
    onSecondary = HqColors.OnAccent,
    secondaryContainer = HqColors.Card2,
    onSecondaryContainer = HqColors.Text,
    tertiary = HqColors.Green,
    onTertiary = HqColors.OnAccent,
    background = HqColors.Bg,
    onBackground = HqColors.Text,
    surface = HqColors.Card,
    onSurface = HqColors.Text,
    surfaceVariant = HqColors.Card2,
    onSurfaceVariant = HqColors.TextDim,
    surfaceContainer = HqColors.Card,
    surfaceContainerHigh = HqColors.Card2,
    surfaceContainerLow = HqColors.Rail,
    outline = HqColors.Border,
    outlineVariant = HqColors.Border,
    error = HqColors.Red,
    onError = HqColors.OnAccent,
    scrim = Color.Black
)

/**
 * Angka & body memakai VT323 (glyph-nya kecil, jadi ukuran dinaikkan),
 * judul, label, angka besar, dan tombol memakai Press Start 2P kapital 7-13sp.
 */
val HqTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = HqPixel,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = HqPixel,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp
    ),
    titleLarge = TextStyle(
        fontFamily = HqPixel,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp
    ),
    titleMedium = TextStyle(
        fontFamily = HqPixel,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 17.sp
    ),
    titleSmall = TextStyle(
        fontFamily = HqPixel,
        fontWeight = FontWeight.Normal,
        fontSize = 9.sp,
        lineHeight = 14.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = HqMono,
        fontWeight = FontWeight.Normal,
        fontSize = 19.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = HqMono,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = HqMono,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = HqPixel,
        fontWeight = FontWeight.Normal,
        fontSize = 9.sp,
        lineHeight = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = HqPixel,
        fontWeight = FontWeight.Normal,
        fontSize = 7.sp,
        lineHeight = 12.sp
    ),
    labelSmall = TextStyle(
        fontFamily = HqPixel,
        fontWeight = FontWeight.Normal,
        fontSize = 7.sp,
        lineHeight = 11.sp
    )
)

val HqShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

@Composable
fun MuseVaultTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HqDarkColorScheme,
        typography = HqTypography,
        shapes = HqShapes,
        content = content
    )
}

@Composable
fun MonitorCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HqColors.Bg),
        content = content
    )
}

/**
 * Kartu HQ: kotak, border hitam 3dp, bayangan keras 6x6 tanpa blur.
 * `shadowElevation` dibaca sebagai besar geseran bayangan, bukan blur.
 */
@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(0.dp),
    containerColor: Color = HqColors.Card,
    borderColor: Color = HqColors.Border,
    borderWidth: Dp = 3.dp,
    shadowElevation: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    HqCard(
        modifier = modifier,
        color = containerColor,
        borderColor = borderColor,
        borderWidth = borderWidth,
        shadow = shadowElevation,
        onClick = onClick,
        content = content
    )
}

@Composable
fun HqCard(
    modifier: Modifier = Modifier,
    color: Color = HqColors.Card,
    borderColor: Color = HqColors.Border,
    borderWidth: Dp = 3.dp,
    shadow: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.padding(end = shadow, bottom = shadow)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadow, y = shadow)
                .background(borderColor)
        )
        val body = Modifier
            .fillMaxWidth()
            .background(color)
            .border(borderWidth, borderColor)
        if (onClick != null) {
            Box(modifier = body.clickable(onClick = onClick)) { content() }
        } else {
            Box(modifier = body) { content() }
        }
    }
}

@Composable
fun HqFlatCard(
    modifier: Modifier = Modifier,
    color: Color = HqColors.Card2,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = modifier.padding(end = 4.dp, bottom = 4.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .background(HqColors.Border)
        )
        val body = Modifier
            .fillMaxWidth()
            .background(color)
            .border(2.dp, HqColors.Border)
        Box(modifier = if (onClick != null) body.clickable(onClick = onClick) else body) {
            Column(content = content)
        }
    }
}
