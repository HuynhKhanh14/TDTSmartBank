package com.tdtu.smartbank.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val NavyPrimary = Color(0xFF0B2545)
val EmeraldAccent = Color(0xFF0F766E)
val SlateBackground = Color(0xFFF6F8FB)
val SurfaceWhite = Color(0xFFFFFFFF)
val BorderHairline = Color(0xFFE2E8F0)
val TextPrimary = Color(0xFF0F172A)
val TextMuted = Color(0xFF64748B)
val DangerCrimson = Color(0xFFDC2626)

private val SmartBankLightColors = lightColorScheme(
    primary = NavyPrimary,
    secondary = EmeraldAccent,
    background = SlateBackground,
    surface = SurfaceWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderHairline,
    error = DangerCrimson
)

private val SmartBankTypography = Typography(
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = TextPrimary),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextMuted)
)

@Composable
fun TDTSmartBankTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SmartBankLightColors,
        typography = SmartBankTypography,
        content = content
    )
}
