package com.tirepressure.wear.ui.components

import android.content.Context
import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tirepressure.wear.R
import com.tirepressure.wear.data.RelativeSyncBucket
import com.tirepressure.wear.data.WearAccentOption
import com.tirepressure.wear.data.computeRelativeSyncBucket
import com.tirepressure.wear.ui.theme.WearOutline
import com.tirepressure.wear.ui.theme.WearSurfaceDark
import com.tirepressure.wear.ui.theme.WearSurfaceElevated
import io.github.angelomarzocchi.glass.DefaultKeyLight
import io.github.angelomarzocchi.glass.GlassBackdrop
import io.github.angelomarzocchi.glass.GlassMaterial
import io.github.angelomarzocchi.glass.glassLampFollowsFinger
import io.github.angelomarzocchi.glass.rememberGlassLamp
import io.github.angelomarzocchi.glass.rememberGlassPainter

val LocalWearGlassBackdrop = compositionLocalOf<GlassBackdrop?> { null }

/**
 * Adapted Liquid Glass container for round Wear OS displays over OLED pitch-black canvas.
 * Mirrors the app's Compose Glass 2.0 material with accent-tinted rim highlights.
 */
@Composable
fun WearGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    accentColor: Color,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val backdrop = LocalWearGlassBackdrop.current
    val painter = rememberGlassPainter()
    val glassLamp = rememberGlassLamp()
    val baseGlass = remember(accentColor) {
        val liquid = GlassMaterial.liquid(dark = true, finish = 1f)
        liquid.copy(tint = lerp(liquid.tint, accentColor, 0.08f))
    }

    val surfaceBrush = remember(accentColor, highlighted) {
        Brush.verticalGradient(
            colors = if (highlighted) {
                listOf(
                    lerp(WearSurfaceElevated, accentColor, 0.18f).copy(alpha = 0.92f),
                    lerp(WearSurfaceDark, accentColor, 0.08f).copy(alpha = 0.88f)
                )
            } else {
                listOf(
                    WearSurfaceElevated.copy(alpha = 0.86f),
                    WearSurfaceDark.copy(alpha = 0.80f)
                )
            }
        )
    }

    val borderBrush = remember(accentColor, highlighted) {
        Brush.linearGradient(
            colors = if (highlighted) {
                listOf(
                    accentColor.copy(alpha = 0.65f),
                    accentColor.copy(alpha = 0.25f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.20f),
                    WearOutline.copy(alpha = 0.70f)
                )
            }
        )
    }

    val density = LocalDensity.current
    val radiusPx = with(density) { cornerRadius.toPx() }

    val styledModifier = modifier
        .clip(shape)
        .then(
            if (backdrop != null) {
                Modifier
                    .drawBehind {
                        drawRoundRect(
                            brush = surfaceBrush,
                            cornerRadius = CornerRadius(radiusPx, radiusPx)
                        )
                        painter.light {
                            lamp = Offset(glassLamp.x.value, glassLamp.y.value)
                            lampOn = glassLamp.on.value
                            keyLight = DefaultKeyLight
                        }
                        with(painter) {
                            this@drawBehind.drawBody(
                                backdrop = backdrop,
                                material = baseGlass,
                                shape = Rect(Offset.Zero, this@drawBehind.size),
                                radius = radiusPx,
                                dark = true
                            )
                        }
                    }
                    .glassLampFollowsFinger(glassLamp)
            } else {
                Modifier.background(surfaceBrush, shape)
            }
        )
        .border(BorderStroke(1.dp, borderBrush), shape)
        .then(
            if (onClick != null) {
                Modifier.clickable(role = Role.Button, onClick = onClick)
            } else {
                Modifier
            }
        )

    Box(
        modifier = styledModifier,
        contentAlignment = Alignment.Center,
        content = content
    )
}

fun surfaceEmoji(conditionName: String): String = when (conditionName.uppercase()) {
    "WET" -> "💧"
    "SNOW" -> "🟤"
    else -> "☀️"
}

fun surfaceLabel(conditionName: String, context: Context): String = when (conditionName.uppercase()) {
    "WET" -> context.getString(R.string.wear_surface_wet)
    "SNOW" -> context.getString(R.string.wear_surface_snow)
    else -> context.getString(R.string.wear_surface_dry)
}

fun formatRelativeSyncText(
    context: Context,
    syncedAtEpochMs: Long,
    nowEpochMs: Long
): String = when (val bucket = computeRelativeSyncBucket(syncedAtEpochMs, nowEpochMs)) {
    RelativeSyncBucket.JustNow -> context.getString(R.string.wear_sync_just_now)
    is RelativeSyncBucket.Minutes -> context.getString(R.string.wear_sync_minutes_ago, bucket.minutes)
    is RelativeSyncBucket.Hours -> context.getString(R.string.wear_sync_hours_ago, bucket.hours)
    is RelativeSyncBucket.Days -> context.getString(R.string.wear_sync_days_ago, bucket.days)
    RelativeSyncBucket.ExactDate -> DateFormat.getMediumDateFormat(context).format(syncedAtEpochMs)
}

fun formatShortSyncClockOrDate(
    context: Context,
    syncedAtEpochMs: Long,
    nowEpochMs: Long
): String {
    val diffMs = (nowEpochMs - syncedAtEpochMs).coerceAtLeast(0L)
    return if (diffMs < 86_400_000L) {
        DateFormat.getTimeFormat(context).format(syncedAtEpochMs)
    } else {
        DateFormat.getDateFormat(context).format(syncedAtEpochMs)
    }
}

@StringRes
fun WearAccentOption.labelRes(): Int = when (this) {
    WearAccentOption.ELECTRIC_LIME -> R.string.wear_accent_lime
    WearAccentOption.LIGHT_BLUE -> R.string.wear_accent_blue
    WearAccentOption.PASTEL_ORANGE -> R.string.wear_accent_orange
    WearAccentOption.GREEN -> R.string.wear_accent_green
    WearAccentOption.PURPLE -> R.string.wear_accent_purple
    WearAccentOption.MONOCHROME -> R.string.wear_accent_monochrome
}
