package com.tirepressure.wear.tile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.sp
import androidx.wear.protolayout.DimensionBuilders.wrap
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.LayoutElementBuilders.Box
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.FontStyle
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.Image
import androidx.wear.protolayout.LayoutElementBuilders.Row
import androidx.wear.protolayout.LayoutElementBuilders.Spacer
import androidx.wear.protolayout.LayoutElementBuilders.Text
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_CENTER
import androidx.wear.protolayout.ModifiersBuilders.Background
import androidx.wear.protolayout.ModifiersBuilders.Border
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.ModifiersBuilders.Corner
import androidx.wear.protolayout.ModifiersBuilders.Modifiers
import androidx.wear.protolayout.ModifiersBuilders.Padding
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.google.common.util.concurrent.ListenableFuture
import com.tirepressure.wear.MainActivity
import com.tirepressure.wear.R
import com.tirepressure.wear.data.WatchBikeSnapshot
import com.tirepressure.wear.data.WatchSelectionState
import com.tirepressure.wear.data.WatchSetupSnapshot
import com.tirepressure.wear.data.WatchSnapshotRepository
import com.tirepressure.wear.data.WatchSurfacePressure
import com.tirepressure.wear.data.WatchSyncSnapshot
import com.tirepressure.wear.data.resolveActiveBike
import com.tirepressure.wear.data.resolveActiveSetup
import com.tirepressure.wear.data.resolveActiveSurface
import com.tirepressure.wear.data.resolveEffectiveAccentHex
import com.tirepressure.wear.ui.components.surfaceEmoji
import com.tirepressure.wear.ui.components.surfaceLabel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.nio.ByteBuffer

private const val RESOURCE_CARDS_GLOW = "cards_glow"
private const val ACTION_CYCLE_SURFACE = "cycle_surface"
private const val COLOR_BG_BLACK = 0xFF000000.toInt()
private const val COLOR_CARD_DARK = 0xFF121318.toInt()
private const val COLOR_CARD_ELEVATED = 0xFF181920.toInt()
private const val COLOR_TEXT_PRIMARY = 0xFFF0F4F8.toInt()
private const val COLOR_TEXT_SECONDARY = 0xFF94A3B8.toInt()
private const val COLOR_BORDER_SUBTLE = 0xFF2B303D.toInt()
private const val COLOR_WARNING_AMBER = 0xFFF59E0B.toInt()
private const val COLOR_DEFAULT_ACCENT = 0xFFD4FF00.toInt()

/**
 * ProtoLayout Tile providing instant wrist access to the active/favorite bike's
 * front and rear tire pressures with one-tap cycling across activated surfaces.
 */
class TirePressureTileService : TileService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onTileRequest(requestParams: RequestBuilders.TileRequest): ListenableFuture<TileBuilders.Tile> {
        val repo = WatchSnapshotRepository(applicationContext)
        return CallbackToFutureAdapter.getFuture { completer ->
            serviceScope.launch {
                try {
                    if (requestParams.currentState.lastClickableId == ACTION_CYCLE_SURFACE) {
                        repo.cycleSurface()
                    }
                    val snapshot = repo.getSnapshotOnce()
                    val selection = repo.getSelectionOnce()
                    val root = buildTileLayout(applicationContext, snapshot, selection)
                    val tile = TileBuilders.Tile.Builder()
                        .setResourcesVersion(buildTileResourcesVersion(snapshot, selection))
                        .setTileTimeline(
                            TimelineBuilders.Timeline.Builder()
                                .addTimelineEntry(
                                    TimelineBuilders.TimelineEntry.Builder()
                                        .setLayout(
                                            LayoutElementBuilders.Layout.Builder()
                                                .setRoot(root)
                                                .build()
                                        )
                                        .build()
                                )
                                .build()
                        )
                        .build()
                    completer.set(tile)
                } catch (t: Throwable) {
                    completer.setException(t)
                }
            }
            "TirePressureTileRequest"
        }
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ): ListenableFuture<ResourceBuilders.Resources> {
        val repo = WatchSnapshotRepository(applicationContext)
        return CallbackToFutureAdapter.getFuture { completer ->
            serviceScope.launch {
                try {
                    val snapshot = repo.getSnapshotOnce()
                    val selection = repo.getSelectionOnce()
                    completer.set(buildTileResources(snapshot, selection))
                } catch (t: Throwable) {
                    completer.setException(t)
                }
            }
            "TirePressureTileResourcesRequest"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}

internal fun buildTileLayout(
    context: Context,
    snapshot: WatchSyncSnapshot?,
    selection: WatchSelectionState
): LayoutElementBuilders.LayoutElement {
    val accentInt = resolveAccentInt(
        resolveEffectiveAccentHex(snapshot?.accentHex, selection.accentOverrideId)
    )
    val bike = resolveActiveBike(snapshot, selection.selectedBikeId)
    val setup = resolveActiveSetup(bike, selection.selectedSetupId)
    val surface = resolveActiveSurface(setup, selection.selectedSurfaceCondition)

    val openAppClickable = Clickable.Builder()
        .setId("open_app")
        .setOnClick(
            ActionBuilders.LaunchAction.Builder()
                .setAndroidActivity(
                    ActionBuilders.AndroidActivity.Builder()
                        .setPackageName(context.packageName)
                        .setClassName(MainActivity::class.java.name)
                        .build()
                )
                .build()
        )
        .build()

    if (snapshot == null || bike == null || setup == null || surface == null) {
        return buildEmptyTileLayout(context, accentInt, openAppClickable)
    }

    val cycleSurfaceClickable = Clickable.Builder()
        .setId(ACTION_CYCLE_SURFACE)
        .setOnClick(ActionBuilders.LoadAction.Builder().build())
        .build()

    val canCycle = setup.surfaces.size > 1
    val surfaceChipText = "${surfaceEmoji(surface.conditionName)} ${surfaceLabel(surface.conditionName, context)}" +
        if (canCycle) " ⇄" else ""

    return Box.Builder()
        .setWidth(expand())
        .setHeight(expand())
        .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
        .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
        .setModifiers(
            Modifiers.Builder()
                .setBackground(Background.Builder().setColor(argb(COLOR_BG_BLACK)).build())
                .setPadding(
                    Padding.Builder()
                        .setStart(dp(14f))
                        .setEnd(dp(14f))
                        .setTop(dp(16f))
                        .setBottom(dp(14f))
                        .build()
                )
                .build()
        )
        .addContent(
            Column.Builder()
                .setWidth(expand())
                .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
                .setModifiers(Modifiers.Builder().setClickable(openAppClickable).build())
                .addContent(
                    Text.Builder()
                        .setText(bike.name)
                        .setMaxLines(1)
                        .setFontStyle(
                            FontStyle.Builder()
                                .setSize(sp(14f))
                                .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                .setColor(argb(COLOR_TEXT_PRIMARY))
                                .build()
                        )
                        .build()
                )
                .addContent(
                    Text.Builder()
                        .setText(setup.name)
                        .setMaxLines(1)
                        .setFontStyle(
                            FontStyle.Builder()
                                .setSize(sp(11f))
                                .setColor(argb(COLOR_TEXT_SECONDARY))
                                .build()
                        )
                        .build()
                )
                .addContent(Spacer.Builder().setHeight(dp(2f)).build())
                .addContent(
                    Box.Builder()
                        .setWidth(wrap())
                        .setHeight(wrap())
                        .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
                        .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
                        .addContent(
                            Image.Builder()
                                .setResourceId(RESOURCE_CARDS_GLOW)
                                .setWidth(dp(210f))
                                .setHeight(dp(98f))
                                .setContentScaleMode(LayoutElementBuilders.CONTENT_SCALE_MODE_FIT)
                                .build()
                        )
                        .addContent(
                            Row.Builder()
                                .setWidth(wrap())
                                .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
                                .addContent(
                                    buildTileWheelCard(
                                        label = context.getString(R.string.wear_front_short),
                                        pressure = surface.frontFormatted,
                                        unitSymbol = snapshot.pressureUnitSymbol,
                                        tireWidth = setup.frontTireLabel,
                                        hasWarning = surface.hasFrontWarning,
                                        accentInt = accentInt,
                                        highlighted = true
                                    )
                                )
                                .addContent(Spacer.Builder().setWidth(dp(7f)).build())
                                .addContent(
                                    buildTileWheelCard(
                                        label = context.getString(R.string.wear_rear_short),
                                        pressure = surface.rearFormatted,
                                        unitSymbol = snapshot.pressureUnitSymbol,
                                        tireWidth = setup.rearTireLabel,
                                        hasWarning = surface.hasRearWarning,
                                        accentInt = accentInt,
                                        highlighted = true
                                    )
                                )
                                .build()
                        )
                        .build()
                )
                .apply {
                    if (surface.hasAnyWarning) {
                        val warningLabel = if (surface.frontHooklessWarning || surface.rearHooklessWarning) {
                            "⚠ ${context.getString(R.string.wear_warning_hookless)}"
                        } else {
                            "⚠ ${context.getString(R.string.wear_warning_compat)}"
                        }
                        addContent(
                            Text.Builder()
                                .setText(warningLabel)
                                .setMaxLines(1)
                                .setFontStyle(
                                    FontStyle.Builder()
                                        .setSize(sp(10f))
                                        .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                        .setColor(argb(COLOR_WARNING_AMBER))
                                        .build()
                                )
                                .build()
                        )
                        addContent(Spacer.Builder().setHeight(dp(2f)).build())
                    }
                }
                .addContent(
                    Box.Builder()
                        .setWidth(wrap())
                        .setHeight(wrap())
                        .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
                        .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
                        .setModifiers(
                            Modifiers.Builder()
                                .setBackground(
                                    Background.Builder()
                                        .setColor(argb(COLOR_CARD_ELEVATED))
                                        .setCorner(Corner.Builder().setRadius(dp(20f)).build())
                                        .build()
                                )
                                .setBorder(
                                    Border.Builder()
                                        .setWidth(dp(1f))
                                        .setColor(argb(COLOR_BORDER_SUBTLE))
                                        .build()
                                )
                                .setPadding(
                                    Padding.Builder()
                                        .setStart(dp(12f))
                                        .setEnd(dp(12f))
                                        .setTop(dp(5f))
                                        .setBottom(dp(5f))
                                        .build()
                                )
                                .apply {
                                    if (canCycle) setClickable(cycleSurfaceClickable)
                                }
                                .build()
                        )
                        .addContent(
                            Text.Builder()
                                .setText(surfaceChipText)
                                .setMaxLines(1)
                                .setFontStyle(
                                    FontStyle.Builder()
                                        .setSize(sp(11.5f))
                                        .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                        .setColor(argb(COLOR_TEXT_PRIMARY))
                                        .build()
                                )
                                .build()
                        )
                        .build()
                )
                .build()
        )
        .build()
}

private fun buildTileWheelCard(
    label: String,
    pressure: String,
    unitSymbol: String,
    tireWidth: String,
    hasWarning: Boolean,
    accentInt: Int,
    highlighted: Boolean
): LayoutElementBuilders.LayoutElement {
    val cardColor = if (hasWarning) COLOR_WARNING_AMBER else accentInt
    val cardBgColor = if (highlighted) {
        blendColor(COLOR_CARD_ELEVATED, cardColor, 0.14f)
    } else {
        COLOR_CARD_DARK
    }
    val borderColor = when {
        hasWarning -> withAlpha(COLOR_WARNING_AMBER, 0xB8)
        highlighted -> withAlpha(accentInt, 0xA8)
        else -> COLOR_BORDER_SUBTLE
    }

    return Box.Builder()
        .setWidth(dp(84f))
        .setHeight(wrap())
        .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
        .setModifiers(
            Modifiers.Builder()
                .setBackground(
                    Background.Builder()
                        .setColor(argb(cardBgColor))
                        .setCorner(Corner.Builder().setRadius(dp(14f)).build())
                        .build()
                )
                .setBorder(
                    Border.Builder()
                        .setWidth(dp(1f))
                        .setColor(argb(borderColor))
                        .build()
                )
                .setPadding(
                    Padding.Builder()
                        .setStart(dp(6f))
                        .setEnd(dp(6f))
                        .setTop(dp(7f))
                        .setBottom(dp(7f))
                        .build()
                )
                .build()
        )
        .addContent(
            Column.Builder()
                .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
                .addContent(
                    Text.Builder()
                        .setText(if (hasWarning) "$label ⚠" else label)
                        .setMaxLines(1)
                        .setFontStyle(
                            FontStyle.Builder()
                                .setSize(sp(9.5f))
                                .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                .setColor(argb(COLOR_TEXT_SECONDARY))
                                .build()
                        )
                        .build()
                )
                .addContent(
                    Text.Builder()
                        .setText(pressure)
                        .setMaxLines(1)
                        .setFontStyle(
                            FontStyle.Builder()
                                .setSize(sp(if (pressure.length >= 5) 18f else 22f))
                                .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                .setColor(argb(cardColor))
                                .build()
                        )
                        .build()
                )
                .addContent(
                    Text.Builder()
                        .setText("$unitSymbol · $tireWidth")
                        .setMaxLines(1)
                        .setFontStyle(
                            FontStyle.Builder()
                                .setSize(sp(9.5f))
                                .setColor(argb(COLOR_TEXT_SECONDARY))
                                .build()
                        )
                        .build()
                )
                .build()
        )
        .build()
}

private fun buildEmptyTileLayout(
    context: Context,
    accentInt: Int,
    openAppClickable: Clickable
): LayoutElementBuilders.LayoutElement {
    return Box.Builder()
        .setWidth(expand())
        .setHeight(expand())
        .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
        .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
        .setModifiers(
            Modifiers.Builder()
                .setBackground(Background.Builder().setColor(argb(COLOR_BG_BLACK)).build())
                .setClickable(openAppClickable)
                .setPadding(
                    Padding.Builder()
                        .setStart(dp(18f))
                        .setEnd(dp(18f))
                        .setTop(dp(18f))
                        .setBottom(dp(18f))
                        .build()
                )
                .build()
        )
        .addContent(
            Column.Builder()
                .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
                .addContent(
                    Text.Builder()
                        .setText(context.getString(R.string.app_name))
                        .setFontStyle(
                            FontStyle.Builder()
                                .setSize(sp(15f))
                                .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                .setColor(argb(accentInt))
                                .build()
                        )
                        .build()
                )
                .addContent(Spacer.Builder().setHeight(dp(6f)).build())
                .addContent(
                    Text.Builder()
                        .setText(context.getString(R.string.wear_tile_sync_needed))
                        .setMaxLines(2)
                        .setFontStyle(
                            FontStyle.Builder()
                                .setSize(sp(12f))
                                .setColor(argb(COLOR_TEXT_SECONDARY))
                                .build()
                        )
                        .build()
                )
                .addContent(Spacer.Builder().setHeight(dp(8f)).build())
                .addContent(
                    Box.Builder()
                        .setWidth(wrap())
                        .setHeight(wrap())
                        .setModifiers(
                            Modifiers.Builder()
                                .setBackground(
                                    Background.Builder()
                                        .setColor(argb(COLOR_CARD_ELEVATED))
                                        .setCorner(Corner.Builder().setRadius(dp(18f)).build())
                                        .build()
                                )
                                .setBorder(
                                    Border.Builder()
                                        .setWidth(dp(1f))
                                        .setColor(argb(COLOR_BORDER_SUBTLE))
                                        .build()
                                )
                                .setPadding(
                                    Padding.Builder()
                                        .setStart(dp(12f))
                                        .setEnd(dp(12f))
                                        .setTop(dp(5f))
                                        .setBottom(dp(5f))
                                        .build()
                                )
                                .build()
                        )
                        .addContent(
                            Text.Builder()
                                .setText(context.getString(R.string.wear_tile_tap_to_open))
                                .setFontStyle(
                                    FontStyle.Builder()
                                        .setSize(sp(11f))
                                        .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                        .setColor(argb(COLOR_TEXT_PRIMARY))
                                        .build()
                                )
                                .build()
                        )
                        .build()
                )
                .build()
        )
        .build()
}

private fun resolveAccentInt(accentHex: Long?): Int {
    if (accentHex == null || accentHex == 0L) return COLOR_DEFAULT_ACCENT
    return accentHex.toInt()
}

private fun withAlpha(color: Int, alpha: Int): Int =
    Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

private fun blendColor(base: Int, overlay: Int, ratio: Float): Int {
    val inv = 1f - ratio
    val r = (Color.red(base) * inv + Color.red(overlay) * ratio).toInt().coerceIn(0, 255)
    val g = (Color.green(base) * inv + Color.green(overlay) * ratio).toInt().coerceIn(0, 255)
    val b = (Color.blue(base) * inv + Color.blue(overlay) * ratio).toInt().coerceIn(0, 255)
    return Color.argb(255, r, g, b)
}

internal fun buildTileResourcesVersion(
    snapshot: WatchSyncSnapshot?,
    selection: WatchSelectionState
): String {
    val accentInt = resolveAccentInt(
        resolveEffectiveAccentHex(snapshot?.accentHex, selection.accentOverrideId)
    )
    val bike = resolveActiveBike(snapshot, selection.selectedBikeId)
    val setup = resolveActiveSetup(bike, selection.selectedSetupId)
    val surface = resolveActiveSurface(setup, selection.selectedSurfaceCondition)
    return if (snapshot == null || bike == null || setup == null || surface == null) {
        "v2_empty"
    } else {
        "v2_${accentInt}_${surface.hasFrontWarning}_${surface.hasRearWarning}"
    }
}

internal fun buildTileResources(
    snapshot: WatchSyncSnapshot?,
    selection: WatchSelectionState
): ResourceBuilders.Resources {
    val version = buildTileResourcesVersion(snapshot, selection)
    val accentInt = resolveAccentInt(
        resolveEffectiveAccentHex(snapshot?.accentHex, selection.accentOverrideId)
    )
    val bike = resolveActiveBike(snapshot, selection.selectedBikeId)
    val setup = resolveActiveSetup(bike, selection.selectedSetupId)
    val surface = resolveActiveSurface(setup, selection.selectedSurfaceCondition)
    val frontGlow = if (surface?.hasFrontWarning == true) COLOR_WARNING_AMBER else accentInt
    val rearGlow = if (surface?.hasRearWarning == true) COLOR_WARNING_AMBER else accentInt

    val width = 210
    val height = 98
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        maskFilter = BlurMaskFilter(10f, BlurMaskFilter.Blur.NORMAL)
    }

    paint.color = withAlpha(frontGlow, 0x7A)
    canvas.drawRoundRect(RectF(17f, 14f, 101f, 84f), 14f, 14f, paint)

    paint.color = withAlpha(rearGlow, 0x7A)
    canvas.drawRoundRect(RectF(109f, 14f, 193f, 84f), 14f, 14f, paint)

    val buffer = ByteBuffer.allocate(bitmap.byteCount)
    bitmap.copyPixelsToBuffer(buffer)
    val rawPixels = buffer.array()
    bitmap.recycle()

    return ResourceBuilders.Resources.Builder()
        .setVersion(version)
        .addIdToImageMapping(
            RESOURCE_CARDS_GLOW,
            ResourceBuilders.ImageResource.Builder()
                .setInlineResource(
                    ResourceBuilders.InlineImageResource.Builder()
                        .setData(rawPixels)
                        .setWidthPx(width)
                        .setHeightPx(height)
                        .setFormat(ResourceBuilders.IMAGE_FORMAT_ARGB_8888)
                        .build()
                )
                .build()
        )
        .build()
}
