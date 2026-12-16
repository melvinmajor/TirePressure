package com.tirepressure.wear.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import com.tirepressure.wear.R

val WearBgBlack = Color(0xFF000000)
val WearSurfaceDark = Color(0xFF121318)
val WearSurfaceElevated = Color(0xFF181920)
val WearTextPrimary = Color(0xFFF0F4F8)
val WearTextSecondary = Color(0xFF94A3B8)
val WearOutline = Color(0xFF272A34)

val WearDefaultAccent = Color(0xFFD4FF00)
val WearWarningAmber = Color(0xFFF59E0B)
val WearErrorRed = Color(0xFFEF4444)

val HubotSans = FontFamily(
    Font(R.font.hubot_sans_regular, FontWeight.Normal),
    Font(R.font.hubot_sans_medium, FontWeight.Medium),
    Font(R.font.hubot_sans_semibold, FontWeight.SemiBold),
    Font(R.font.hubot_sans_bold, FontWeight.Bold),
    Font(R.font.hubot_sans_extrabold, FontWeight.ExtraBold)
)

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

fun categoryColor(categoryName: String?): Color = when (categoryName?.uppercase()) {
    "ROAD" -> Color(0xFF38BDF8)
    "GRAVEL" -> Color(0xFFFB923C)
    "MTB" -> Color(0xFF34D399)
    "COMMUTE" -> Color(0xFFA78BFA)
    else -> WearDefaultAccent
}

fun resolvedAccentColor(accentHex: Long?): Color {
    if (accentHex == null || accentHex == 0L) return WearDefaultAccent
    return Color(accentHex)
}

fun onAccentColor(accent: Color): Color =
    if (accent.luminance() > 0.45f) Color(0xFF0E1217) else Color.White

@Composable
fun WearTirePressureTheme(
    accentColor: Color = WearDefaultAccent,
    content: @Composable () -> Unit
) {
    val onAccent = onAccentColor(accentColor)
    val colorScheme = ColorScheme(
        primary = accentColor,
        onPrimary = onAccent,
        primaryContainer = WearSurfaceElevated,
        onPrimaryContainer = WearTextPrimary,
        secondary = WearTextSecondary,
        onSecondary = WearBgBlack,
        secondaryContainer = WearSurfaceDark,
        onSecondaryContainer = WearTextPrimary,
        background = WearBgBlack,
        onBackground = WearTextPrimary,
        surfaceContainerLow = WearSurfaceDark,
        surfaceContainer = WearSurfaceDark,
        surfaceContainerHigh = WearSurfaceElevated,
        onSurface = WearTextPrimary,
        onSurfaceVariant = WearTextSecondary,
        outline = WearOutline,
        error = WearErrorRed,
        onError = Color.White
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
