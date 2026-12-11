package com.tirepressure.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import io.github.angelomarzocchi.lumen.rememberBounceHaptics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.tirepressure.app.R
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import com.tirepressure.app.core.model.AppLanguage
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.domain.model.RimType
import java.util.Locale
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.tirepressure.app.ui.theme.WarningAmber
import com.tirepressure.app.ui.theme.WarningAmberBg
import com.tirepressure.app.ui.theme.WarningAmberBgDark

import io.github.angelomarzocchi.glass.DefaultKeyLight
import io.github.angelomarzocchi.glass.GlassBackdrop
import io.github.angelomarzocchi.glass.GlassLighting
import io.github.angelomarzocchi.glass.GlassMaterial
import io.github.angelomarzocchi.glass.GlassPainter
import io.github.angelomarzocchi.glass.glassLampFollowsFinger
import io.github.angelomarzocchi.glass.glassPosition
import io.github.angelomarzocchi.glass.rememberGlassLamp
import io.github.angelomarzocchi.glass.rememberGlassPainter
import io.github.angelomarzocchi.glass.rememberTiltKeyLight
import io.github.angelomarzocchi.lumen.GlossCardColors
import io.github.angelomarzocchi.lumen.GlossCardDefaults
import io.github.angelomarzocchi.lumen.GlossCardSurface
import io.github.angelomarzocchi.lumen.IslandLights
import io.github.angelomarzocchi.lumen.IslandMaterial
import io.github.angelomarzocchi.lumen.LightTab
import io.github.angelomarzocchi.lumen.LightTabs
import io.github.angelomarzocchi.lumen.LumenColors
import io.github.angelomarzocchi.lumen.LumenDefaults
import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.tirepressure.app.domain.model.BikeCategory

import androidx.compose.ui.window.DialogProperties
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.angelomarzocchi.lumen.LightMenuColors
import io.github.angelomarzocchi.lumen.LightMenuDefaults
import io.github.angelomarzocchi.lumen.LightMenuDivider
import io.github.angelomarzocchi.lumen.LightMenuEntry
import io.github.angelomarzocchi.lumen.LightMenuHeader
import io.github.angelomarzocchi.lumen.LightMenuItem
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

/**
 * Utility to format decimal numbers cleanly up to maxDecimals places without trailing zeros.
 * e.g., 2.35 -> "2.35", 2.0 -> "2", 59.69 -> "59.69", 60.0 -> "60"
 */
fun formatDecimal(value: Double, maxDecimals: Int = 2): String {
    if (value <= 0.0) return ""
    val factor = when (maxDecimals) {
        1 -> 10.0
        2 -> 100.0
        else -> 100.0
    }
    val rounded = Math.round(value * factor) / factor
    return if (Math.abs(rounded - Math.round(rounded)) < 0.0001) {
        rounded.toLong().toString()
    } else {
        val str = String.format(java.util.Locale.US, "%.${maxDecimals}f", rounded)
        str.trimEnd('0').trimEnd('.')
    }
}

/**
 * Shared adaptive colors provider for GlossCard components.
 * Seamlessly adapts surface, highlight, slab border, and shadow between Dark and Light themes.
 */
@Composable
fun appGlossCardColors(
    base: Color = MaterialTheme.colorScheme.surface,
    content: Color = MaterialTheme.colorScheme.onSurface,
    isDark: Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f
): GlossCardColors {
    return if (isDark) {
        GlossCardColors(
            top = Color(0xFF181920),
            middle = base,
            bottom = Color(0xFF121318),
            slab = Color.White.copy(alpha = 0.08f),
            content = content,
            shadow = Color.Black.copy(alpha = 0.60f),
            contactShadow = Color.Black.copy(alpha = 0.30f)
        )
    } else {
        GlossCardColors(
            top = Color.White,
            middle = Color.White,
            bottom = Color.White,
            slab = Color(0xFFE2E8F0),
            content = content,
            shadow = Color(0xFF0F172A).copy(alpha = 0.08f),
            contactShadow = Color(0xFF0F172A).copy(alpha = 0.04f)
        )
    }
}

/**
 * Shared adaptive colors provider for Lumen tactile island components ([LightTabs], [io.github.angelomarzocchi.lumen.LightTabIcons]).
 */
@Composable
fun appLumenColors(): LumenColors = LumenDefaults.colors(
    island = MaterialTheme.colorScheme.surfaceVariant,
    plate = MaterialTheme.colorScheme.primary,
    onPlate = MaterialTheme.colorScheme.onPrimary,
    content = MaterialTheme.colorScheme.onSurfaceVariant,
    lit = MaterialTheme.colorScheme.primary
)

/**
 * Shared adaptive colors provider for Lumen tactile action islands ([io.github.angelomarzocchi.lumen.LightActions]).
 * Adapts the island track, resting action pills, text/icon contrast, and touch bloom to Light/Dark themes and the active accent color.
 */
@Composable
fun appLumenActionColors(): LumenColors {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val primary = MaterialTheme.colorScheme.primary
    return LumenDefaults.colors(
        island = if (isDark) Color(0xFF14161D) else MaterialTheme.colorScheme.surfaceVariant,
        plate = if (isDark) {
            lerp(MaterialTheme.colorScheme.surfaceVariant, primary, 0.18f)
        } else {
            lerp(Color.White, primary, 0.10f)
        },
        onPlate = MaterialTheme.colorScheme.onSurface,
        content = MaterialTheme.colorScheme.onSurface,
        lit = primary
    )
}

@Composable
fun appLightMenuColors(): LightMenuColors {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val primary = MaterialTheme.colorScheme.primary
    val islandColor = if (isDark) {
        lerp(Color(0xFF161922), primary, 0.08f)
    } else {
        lerp(Color(0xFFFDFEFF), primary, 0.05f)
    }
    return LightMenuDefaults.colors(
        island = islandColor,
        content = MaterialTheme.colorScheme.onSurface,
        lit = primary,
        accent = primary,
        destructive = MaterialTheme.colorScheme.error,
        secondary = MaterialTheme.colorScheme.onSurfaceVariant,
        divider = MaterialTheme.colorScheme.outlineVariant
    )
}

@Stable
class AppMenuHandOff {
    internal var pointerInWindow by mutableStateOf(Offset.Unspecified)
        private set
    internal var active by mutableStateOf(false)
        private set
    internal var onCommit: (() -> Unit)? = null

    fun start(posInWindow: Offset) {
        active = true
        pointerInWindow = posInWindow
    }

    fun move(posInWindow: Offset) {
        if (active) {
            pointerInWindow = posInWindow
        }
    }

    fun finish() {
        val commit = onCommit
        active = false
        pointerInWindow = Offset.Unspecified
        onCommit = null
        commit?.invoke()
    }

    fun cancel() {
        active = false
        pointerInWindow = Offset.Unspecified
        onCommit = null
    }
}

@Composable
fun rememberAppMenuHandOff(): AppMenuHandOff = remember { AppMenuHandOff() }

internal data class LightMenuRequest(
    val anchorBounds: Rect,
    val entries: List<LightMenuEntry>,
    val handOff: AppMenuHandOff?,
    val preferRightAlign: Boolean,
    val matchAnchorMinWidth: Boolean,
    val minWidth: Dp,
    val ownerToken: Any? = null
)

@Stable
class LightMenuHostState {
    internal var currentRequest by mutableStateOf<LightMenuRequest?>(null)
        private set

    fun show(
        anchorBoundsInWindow: Rect,
        entries: List<LightMenuEntry>,
        handOff: AppMenuHandOff? = null,
        preferRightAlign: Boolean = false,
        matchAnchorMinWidth: Boolean = false,
        minWidth: Dp = 216.dp,
        ownerToken: Any? = null
    ) {
        currentRequest = LightMenuRequest(
            anchorBounds = anchorBoundsInWindow,
            entries = entries,
            handOff = handOff,
            preferRightAlign = preferRightAlign,
            matchAnchorMinWidth = matchAnchorMinWidth,
            minWidth = minWidth,
            ownerToken = ownerToken
        )
    }

    fun dismiss() {
        currentRequest = null
    }
}

val LocalLightMenuHostState = staticCompositionLocalOf<LightMenuHostState?> { null }

private fun LightMenuEntry.withAutoDismiss(dismiss: () -> Unit): LightMenuEntry = when (this) {
    is LightMenuItem -> LightMenuItem(
        label = label,
        onClick = {
            dismiss()
            onClick()
        },
        icon = icon,
        trailing = trailing,
        checked = checked,
        destructive = destructive,
        enabled = enabled,
        testTag = testTag
    )
    else -> this
}

@Composable
fun LightMenuOverlayHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val hostState = remember { LightMenuHostState() }
    var hostBounds by remember { mutableStateOf<Rect?>(null) }
    val request = hostState.currentRequest
    val overlayFocusRequester = remember { FocusRequester() }

    LaunchedEffect(request) {
        if (request != null) {
            overlayFocusRequester.requestFocus()
        }
    }

    CompositionLocalProvider(LocalLightMenuHostState provides hostState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onGloballyPositioned { hostBounds = it.boundsInWindow() }
                .onPreviewKeyEvent { event ->
                    if (request != null && event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                        hostState.dismiss()
                        true
                    } else {
                        false
                    }
                }
        ) {
            content()

            val activeHostBounds = hostBounds
            if (request != null && activeHostBounds != null) {
                BackHandler(enabled = true) {
                    hostState.dismiss()
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .focusRequester(overlayFocusRequester)
                        .focusable()
                        .background(Color.Black.copy(alpha = 0.28f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { hostState.dismiss() }
                        )
                )

                val menuColors = appLightMenuColors()
                val screenBackdrop = LocalScreenGlassBackdrop.current
                val glassMaterial = appGlassMaterial(finish = 0.55f)
                val density = LocalDensity.current
                val wrappedEntries = remember(request) {
                    request.entries.map { it.withAutoDismiss { hostState.dismiss() } }
                }
                val itemHeight = if (wrappedEntries.size > 7) 36.dp else 44.dp
                val hostMaxWidth = with(density) {
                    (activeHostBounds.width.toDp() - 24.dp).coerceAtLeast(240.dp)
                }.coerceAtMost(420.dp)
                val effectiveMinWidth = remember(request, density, hostMaxWidth) {
                    val requested = if (request.matchAnchorMinWidth) {
                        with(density) {
                            maxOf(request.minWidth, request.anchorBounds.width.toDp())
                        }
                    } else {
                        request.minWidth
                    }
                    requested.coerceAtMost(hostMaxWidth)
                }
                val effectiveMaxHeight = with(density) {
                    (activeHostBounds.height.toDp() - 32.dp).coerceAtLeast(200.dp)
                }

                Layout(
                    modifier = Modifier.fillMaxSize(),
                    content = {
                        AppGlassMenu(
                            entries = wrappedEntries,
                            colors = menuColors,
                            itemHeight = itemHeight,
                            backdrop = screenBackdrop,
                            material = glassMaterial,
                            handOff = request.handOff,
                            minWidth = effectiveMinWidth,
                            maxWidth = hostMaxWidth,
                            modifier = Modifier.heightIn(max = effectiveMaxHeight)
                        )
                    }
                ) { measurables, constraints ->
                    val placeable = measurables.first().measure(
                        constraints.copy(minWidth = 0, minHeight = 0)
                    )
                    val marginPx = 12.dp.roundToPx()
                    val gapPx = 4.dp.roundToPx()
                    val relLeft = (request.anchorBounds.left - activeHostBounds.left).roundToInt()
                    val relRight = (request.anchorBounds.right - activeHostBounds.left).roundToInt()
                    val relTop = (request.anchorBounds.top - activeHostBounds.top).roundToInt()
                    val relBottom = (request.anchorBounds.bottom - activeHostBounds.top).roundToInt()

                    val desiredX = if (request.preferRightAlign) {
                        relRight - placeable.width
                    } else {
                        relLeft
                    }
                    val maxX = (constraints.maxWidth - placeable.width - marginPx).coerceAtLeast(marginPx)
                    val x = desiredX.coerceIn(marginPx, maxX)

                    val fitsBelow = relBottom + gapPx + placeable.height <= constraints.maxHeight - marginPx
                    val fitsAbove = relTop - gapPx - placeable.height >= marginPx
                    val desiredY = when {
                        fitsBelow -> relBottom + gapPx
                        fitsAbove -> relTop - gapPx - placeable.height
                        else -> constraints.maxHeight - placeable.height - marginPx
                    }
                    val maxY = (constraints.maxHeight - placeable.height - marginPx).coerceAtLeast(marginPx)
                    val y = desiredY.coerceIn(marginPx, maxY)

                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.placeRelative(x, y)
                    }
                }
            }
        }
    }
}

@Composable
fun LightMenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    entries: List<LightMenuEntry>,
    anchorWidthPx: Int = 0,
    minWidth: Dp = 220.dp
) {
    if (!expanded) return
    val menuColors = appLightMenuColors()
    val backdrop = LocalGlassBackdrop.current
    val glassMaterial = appGlassMaterial(finish = 0.55f)
    val density = LocalDensity.current
    val screenConfig = LocalConfiguration.current
    val wrappedEntries = remember(entries, onDismissRequest) {
        entries.map { it.withAutoDismiss(onDismissRequest) }
    }
    val itemHeight = if (wrappedEntries.size > 7) 36.dp else 44.dp
    val padPx = with(density) { 16.dp.roundToPx() }
    val gapPx = with(density) { 4.dp.roundToPx() }
    val maxMenuWidth = (screenConfig.screenWidthDp.dp - 32.dp).coerceIn(240.dp, 420.dp)
    val effectiveMinWidth = remember(anchorWidthPx, minWidth, density, maxMenuWidth) {
        val baseWidth = if (anchorWidthPx > 0) {
            with(density) {
                maxOf(minWidth, anchorWidthPx.toDp())
            }
        } else {
            minWidth
        }
        baseWidth.coerceAtMost(maxMenuWidth)
    }
    val effectiveMaxHeight = (screenConfig.screenHeightDp.dp - 48.dp).coerceAtLeast(200.dp)

    val positionProvider = remember(padPx, gapPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset {
                val desiredX = anchorBounds.left - padPx
                val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
                val x = desiredX.coerceIn(0, maxX)

                val fitsBelow = anchorBounds.bottom + gapPx + (popupContentSize.height - padPx) <= windowSize.height
                val fitsAbove = anchorBounds.top - gapPx - (popupContentSize.height - padPx) >= 0
                val desiredY = when {
                    fitsBelow -> anchorBounds.bottom + gapPx - padPx
                    fitsAbove -> anchorBounds.top - gapPx - popupContentSize.height + padPx
                    else -> windowSize.height - popupContentSize.height
                }
                val maxY = (windowSize.height - popupContentSize.height).coerceAtLeast(0)
                val y = desiredY.coerceIn(0, maxY)
                return IntOffset(x, y)
            }
        }
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true)
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            AppGlassMenu(
                entries = wrappedEntries,
                colors = menuColors,
                itemHeight = itemHeight,
                backdrop = backdrop,
                material = glassMaterial,
                minWidth = effectiveMinWidth,
                maxWidth = maxMenuWidth,
                modifier = Modifier.heightIn(max = effectiveMaxHeight)
            )
        }
    }
}

internal fun Modifier.slowDropdownMarquee(): Modifier = this.basicMarquee(
    iterations = Int.MAX_VALUE,
    animationMode = MarqueeAnimationMode.Immediately,
    repeatDelayMillis = 1800,
    initialDelayMillis = 1200,
    spacing = MarqueeSpacing(28.dp),
    velocity = 22.dp
)

@Composable
fun AppGlassMenu(
    entries: List<LightMenuEntry>,
    colors: LightMenuColors,
    modifier: Modifier = Modifier,
    itemHeight: Dp = 44.dp,
    backdrop: GlassBackdrop? = null,
    material: GlassMaterial? = null,
    handOff: AppMenuHandOff? = null,
    minWidth: Dp = 216.dp,
    maxWidth: Dp = 380.dp
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val haptics = rememberBounceHaptics()

    val labelStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
    val detailStyle = MaterialTheme.typography.labelMedium
    val headerTitleStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
    val headerSubtitleStyle = MaterialTheme.typography.labelSmall
    val hasAnyChecked = remember(entries) { entries.any { it is LightMenuItem && it.checked } }

    val measuredMaxWidthDp = remember(
        entries,
        density,
        labelStyle,
        detailStyle,
        headerTitleStyle,
        headerSubtitleStyle,
        hasAnyChecked
    ) {
        var maxDp = 0.dp
        entries.forEach { entry ->
            val rowDp = when (entry) {
                is LightMenuHeader -> {
                    val titleWidth = with(density) {
                        textMeasurer.measure(entry.title, style = headerTitleStyle, maxLines = 1, softWrap = false).size.width.toDp()
                    }
                    val subtitleWidth = if (entry.subtitle != null) {
                        with(density) {
                            textMeasurer.measure(entry.subtitle!!, style = headerSubtitleStyle, maxLines = 1, softWrap = false).size.width.toDp()
                        }
                    } else 0.dp
                    40.dp + maxOf(titleWidth, subtitleWidth) + 6.dp
                }
                is LightMenuItem -> {
                    val labelWidth = with(density) {
                        textMeasurer.measure(entry.label, style = labelStyle, maxLines = 1, softWrap = false).size.width.toDp()
                    }
                    val iconSlot = if (entry.icon != null) 28.dp else 0.dp
                    val trailingSlot = if (entry.trailing != null) {
                        with(density) {
                            10.dp + textMeasurer.measure(entry.trailing!!, style = detailStyle, maxLines = 1, softWrap = false).size.width.toDp()
                        }
                    } else 0.dp
                    val checkSlot = if (hasAnyChecked) 16.dp else 0.dp
                    40.dp + iconSlot + labelWidth + trailingSlot + checkSlot + 6.dp
                }
                else -> 0.dp
            }
            if (rowDp > maxDp) maxDp = rowDp
        }
        maxDp
    }
    val computedWidth = measuredMaxWidthDp.coerceIn(minWidth, maxWidth.coerceAtLeast(minWidth))

    var menuBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
    val itemWindowBounds = remember { androidx.compose.runtime.mutableStateMapOf<Int, Rect>() }
    val itemEnabledMap = remember { androidx.compose.runtime.mutableStateMapOf<Int, Boolean>() }
    val itemActionMap = remember { androidx.compose.runtime.mutableStateMapOf<Int, () -> Unit>() }
    val itemHoveredOrPressed = remember { androidx.compose.runtime.mutableStateMapOf<Int, Boolean>() }

    DisposableEffect(entries) {
        onDispose {
            itemWindowBounds.clear()
            itemEnabledMap.clear()
            itemActionMap.clear()
            itemHoveredOrPressed.clear()
        }
    }

    val activeHandOffPos = if (handOff?.active == true) handOff.pointerInWindow else Offset.Unspecified
    val handOffHitIndex = remember(activeHandOffPos, entries, itemWindowBounds.size) {
        if (activeHandOffPos == Offset.Unspecified) {
            -1
        } else {
            itemWindowBounds.entries.firstOrNull { (idx, rect) ->
                itemEnabledMap[idx] == true && rect.contains(activeHandOffPos)
            }?.key ?: -1
        }
    }

    LaunchedEffect(handOff, handOffHitIndex) {
        if (handOff != null && handOff.active) {
            handOff.onCommit = if (handOffHitIndex >= 0) itemActionMap[handOffHitIndex] else null
        }
    }

    LaunchedEffect(handOffHitIndex) {
        if (handOffHitIndex >= 0 && handOff?.active == true) {
            haptics.bounce(0.35f, false)
        }
    }

    val activeHighlightIndex = remember(handOffHitIndex, itemHoveredOrPressed.toMap()) {
        if (handOffHitIndex >= 0) {
            handOffHitIndex
        } else {
            itemHoveredOrPressed.entries.firstOrNull { it.value }?.key ?: -1
        }
    }

    val activeRectInMenu = remember(activeHighlightIndex, menuBoundsInWindow, itemWindowBounds[activeHighlightIndex]) {
        val menuRect = menuBoundsInWindow
        val itemRect = itemWindowBounds[activeHighlightIndex]
        if (menuRect != null && itemRect != null) {
            Rect(
                left = itemRect.left - menuRect.left,
                top = itemRect.top - menuRect.top,
                right = itemRect.right - menuRect.left,
                bottom = itemRect.bottom - menuRect.top
            )
        } else {
            Rect.Zero
        }
    }

    val activePointerInMenu = remember(activeHandOffPos, menuBoundsInWindow) {
        val menuRect = menuBoundsInWindow
        if (activeHandOffPos != Offset.Unspecified && menuRect != null && menuRect.contains(activeHandOffPos)) {
            activeHandOffPos - menuRect.topLeft
        } else {
            Offset.Unspecified
        }
    }

    val menuShape = RoundedCornerShape(20.dp)
    val surfaceModifier = if (backdrop != null && material != null) {
        val glassPainter = rememberGlassPainter()
        val keyLight = rememberTiltKeyLight()
        Modifier
            .clip(menuShape)
            .glassPosition(glassPainter)
            .drawBehind {
                val localMenuRect = Rect(Offset.Zero, size)
                val cornerRadiusPx = 20.dp.toPx()
                glassPainter.light {
                    this.keyLight = keyLight()
                    this.lampColor = colors.lit
                    this.lampInk = if (isDark) Color.White else colors.accent
                    this.selectionColor = colors.accent
                    this.selectionInk = Color.White
                    if (activePointerInMenu != Offset.Unspecified) {
                        this.lamp = activePointerInMenu
                        this.lampOn = 1f
                    } else if (!activeRectInMenu.isEmpty) {
                        this.lamp = activeRectInMenu.center
                        this.lampOn = 0.75f
                    } else {
                        this.lamp = Offset.Zero
                        this.lampOn = 0f
                    }
                    if (!activeRectInMenu.isEmpty) {
                        this.selection = activeRectInMenu
                        this.selectionOn = 1f
                    } else {
                        this.selection = Rect.Zero
                        this.selectionOn = 0f
                    }
                }
                with(glassPainter) {
                    drawBody(backdrop, material, localMenuRect, cornerRadiusPx, isDark, 0f)
                }
            }
            .border(
                width = 1.dp,
                color = if (isDark) Color.White.copy(alpha = 0.14f) else colors.divider.copy(alpha = 0.45f),
                shape = menuShape
            )
    } else {
        Modifier
            .shadow(elevation = 14.dp, shape = menuShape)
            .clip(menuShape)
            .background(colors.island.copy(alpha = 0.96f))
            .border(1.dp, colors.divider.copy(alpha = 0.55f), menuShape)
    }

    Column(
        modifier = modifier
            .width(computedWidth)
            .onGloballyPositioned { menuBoundsInWindow = it.boundsInWindow() }
            .then(surfaceModifier)
            .verticalScroll(rememberScrollState())
            .padding(6.dp)
    ) {
        entries.forEachIndexed { idx, entry ->
            when (entry) {
                is LightMenuHeader -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = entry.title,
                            style = headerTitleStyle,
                            color = colors.secondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clipToBounds()
                                .slowDropdownMarquee()
                        )
                        val subtitle = entry.subtitle
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = headerSubtitleStyle,
                                color = colors.secondary.copy(alpha = 0.8f),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clipToBounds()
                                    .slowDropdownMarquee()
                            )
                        }
                    }
                }
                LightMenuDivider -> {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = colors.divider.copy(alpha = 0.45f)
                    )
                }
                is LightMenuItem -> {
                    val interactionSource = remember { MutableInteractionSource() }
                    val isHovered by interactionSource.collectIsHoveredAsState()
                    val isPressed by interactionSource.collectIsPressedAsState()
                    var isFocused by remember { mutableStateOf(false) }

                    LaunchedEffect(idx, entry.enabled, entry.onClick) {
                        itemEnabledMap[idx] = entry.enabled
                        itemActionMap[idx] = entry.onClick
                    }
                    LaunchedEffect(idx, entry.enabled, isHovered, isPressed, isFocused) {
                        itemHoveredOrPressed[idx] = entry.enabled && (isHovered || isPressed || isFocused)
                    }

                    val isActiveHighlight = entry.enabled && (handOffHitIndex == idx || isHovered || isPressed || isFocused)
                    val baseTint = if (entry.destructive) colors.destructive else colors.content
                    val tinted = when {
                        !entry.enabled -> baseTint.copy(alpha = 0.38f)
                        isActiveHighlight && !entry.destructive -> colors.lit
                        else -> baseTint
                    }
                    val tagModifier = if (entry.testTag != null) Modifier.testTag(entry.testTag!!) else Modifier

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .then(tagModifier)
                            .onGloballyPositioned { itemWindowBounds[idx] = it.boundsInWindow() }
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isActiveHighlight) {
                                    colors.accent.copy(alpha = if (isDark) 0.18f else 0.12f)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .onFocusChanged { isFocused = it.isFocused }
                            .onPreviewKeyEvent { keyEvent ->
                                if (entry.enabled &&
                                    keyEvent.type == KeyEventType.KeyUp &&
                                    (keyEvent.key == Key.Enter || keyEvent.key == Key.Spacebar)
                                ) {
                                    entry.onClick()
                                    true
                                } else {
                                    false
                                }
                            }
                            .focusable(enabled = entry.enabled)
                            .hoverable(interactionSource = interactionSource, enabled = entry.enabled)
                            .clickable(
                                enabled = entry.enabled,
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Button,
                                onClick = entry.onClick
                            )
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (entry.icon != null) {
                            Icon(
                                painter = entry.icon!!,
                                contentDescription = null,
                                tint = tinted,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = entry.label,
                            style = labelStyle,
                            color = tinted,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .weight(1f)
                                .clipToBounds()
                                .slowDropdownMarquee()
                        )

                        val trailing = entry.trailing
                        if (trailing != null) {
                            Text(
                                text = trailing,
                                style = detailStyle,
                                color = if (entry.enabled) colors.accent else colors.accent.copy(alpha = 0.38f),
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        if (hasAnyChecked) {
                            Box(
                                modifier = Modifier.size(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (entry.checked) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(colors.accent, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LightMenuIconButton(
    entries: List<LightMenuEntry>,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.MoreVert,
    iconSize: Dp = 20.dp,
    preferRightAlign: Boolean = true
) {
    val menuHost = LocalLightMenuHostState.current
    val handOff = rememberAppMenuHandOff()
    var anchorBounds by remember { mutableStateOf<Rect?>(null) }
    var openedByHold by remember { mutableStateOf(false) }

    fun openMenu() {
        val bounds = anchorBounds ?: return
        menuHost?.show(
            anchorBoundsInWindow = bounds,
            entries = entries,
            handOff = handOff,
            preferRightAlign = preferRightAlign
        )
    }

    IconButton(
        onClick = {
            if (openedByHold) {
                openedByHold = false
            } else {
                openMenu()
            }
        },
        modifier = modifier
            .pointerHoverIcon(PointerIcon.Hand)
            .onGloballyPositioned { anchorBounds = it.boundsInWindow() }
            .pointerInput(handOff, entries) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    openedByHold = false
                    val startPos = down.position
                    val slop = viewConfiguration.touchSlop
                    var lastLocalPos = startPos
                    val holdOutcome = withTimeoutOrNull(180L) {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: continue
                            lastLocalPos = change.position
                            if (!change.pressed) {
                                return@withTimeoutOrNull false
                            }
                            if ((change.position - startPos).getDistance() > slop) {
                                return@withTimeoutOrNull true
                            }
                        }
                    }
                    if (holdOutcome == null) {
                        openedByHold = true
                        handOff.start((anchorBounds?.topLeft ?: Offset.Zero) + lastLocalPos)
                        openMenu()
                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: continue
                                change.consume()
                                handOff.move((anchorBounds?.topLeft ?: Offset.Zero) + change.position)
                                if (!change.pressed) {
                                    handOff.finish()
                                    break
                                }
                            }
                        } finally {
                            if (handOff.active) {
                                handOff.cancel()
                            }
                        }
                    }
                }
            }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize)
        )
    }
}

internal fun formatLanguageDropdownTrailing(
    language: AppLanguage,
    resolvedSystemCode: String
): String {
    val rawCode = if (language == AppLanguage.SYSTEM) resolvedSystemCode else language.code
    return rawCode.uppercase(Locale.ROOT)
}

internal fun formatRimTypeDropdownTrailing(
    rimType: RimType,
    pressureUnit: PressureUnit,
    tubelessBadge: String
): String? = when {
    rimType.isHookless -> when (pressureUnit) {
        PressureUnit.BAR -> "≤ 5.0 bar"
        PressureUnit.PSI -> "≤ 72.5 psi"
        PressureUnit.KPA -> "≤ 500 kPa"
    }
    rimType == RimType.TUBELESS_CROCHET -> tubelessBadge
    else -> null
}

/**
 * Unified Precision Cockpit dropdown trigger backed by a translucent Liquid Glass [AppGlassMenu].
 * Supports tap-to-open and stationary-hold [AppMenuHandOff] slide selection, with pure left edge
 * typography, slow horizontal marquee on overflowing text, and an unboxed accent-colored rotating chevron.
 */
@Composable
fun AppDropdownField(
    entries: List<LightMenuEntry>,
    modifier: Modifier = Modifier,
    label: String? = null,
    value: String = "",
    supportingText: String? = null,
    leadingInlineIcon: ImageVector? = null,
    enabled: Boolean = true,
    compact: Boolean = false,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val menuHost = LocalLightMenuHostState.current
    val handOff = rememberAppMenuHandOff()
    val haptics = rememberBounceHaptics()
    val ownerToken = remember { Any() }

    var anchorBounds by remember { mutableStateOf<Rect?>(null) }
    var anchorWidthPx by remember { mutableIntStateOf(0) }
    var popupExpanded by remember { mutableStateOf(false) }
    var openedByHold by remember { mutableStateOf(false) }

    val isExpanded = if (menuHost != null) {
        menuHost.currentRequest?.ownerToken === ownerToken
    } else {
        popupExpanded && enabled
    }

    fun openMenu() {
        if (!enabled) return
        haptics.press()
        if (menuHost != null) {
            val bounds = anchorBounds ?: return
            menuHost.show(
                anchorBoundsInWindow = bounds,
                entries = entries,
                handOff = handOff,
                matchAnchorMinWidth = true,
                minWidth = if (compact) 148.dp else 216.dp,
                ownerToken = ownerToken
            )
        } else {
            popupExpanded = true
        }
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val shape = RoundedCornerShape(14.dp)
    val defaultLightBorder = Color(0xFFE2E8F0)
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
            isExpanded -> MaterialTheme.colorScheme.primary
            isDark -> MaterialTheme.colorScheme.outline.copy(alpha = 0.36f)
            else -> defaultLightBorder
        },
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "AppDropdownBorder"
    )
    val borderWidth = if (isExpanded && enabled) 1.5.dp else 1.dp
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "AppDropdownChevron"
    )

    val holdTriggerModifier = if (enabled && menuHost != null) {
        Modifier.pointerInput(handOff, entries) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                openedByHold = false
                val startPos = down.position
                val slop = viewConfiguration.touchSlop
                var lastLocalPos = startPos
                val holdTimedOut = withTimeoutOrNull(220L) {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: continue
                        lastLocalPos = change.position
                        if (!change.pressed || (change.position - startPos).getDistance() > slop) {
                            return@withTimeoutOrNull false
                        }
                    }
                }
                if (holdTimedOut == null) {
                    openedByHold = true
                    handOff.start((anchorBounds?.topLeft ?: Offset.Zero) + lastLocalPos)
                    openMenu()
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: continue
                            change.consume()
                            handOff.move((anchorBounds?.topLeft ?: Offset.Zero) + change.position)
                            if (!change.pressed) {
                                handOff.finish()
                                break
                            }
                        }
                    } finally {
                        if (handOff.active) {
                            handOff.cancel()
                        }
                    }
                }
            }
        }
    } else {
        Modifier
    }

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.45f)
                .onGloballyPositioned {
                    anchorBounds = it.boundsInWindow()
                    anchorWidthPx = it.size.width
                }
                .clip(shape)
                .then(
                    if (enabled) {
                        Modifier
                            .pointerHoverIcon(PointerIcon.Hand)
                            .then(holdTriggerModifier)
                            .clickable {
                                if (openedByHold) {
                                    openedByHold = false
                                } else {
                                    openMenu()
                                }
                            }
                    } else {
                        Modifier
                    }
                ),
            shape = shape,
            color = if (isDark) Color(0xFF15171F) else Color.White,
            shadowElevation = if (!enabled) 0.dp else if (isDark) 2.dp else 3.dp,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            val containerModifier = if (isDark) {
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1A1D26), Color(0xFF13151C))
                        )
                    )
            } else {
                Modifier.fillMaxWidth()
            }

            Row(
                modifier = containerModifier.padding(
                    horizontal = if (compact) 12.dp else 14.dp,
                    vertical = if (compact) 9.dp else 12.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (label != null) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (content != null) {
                        content()
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (leadingInlineIcon != null) {
                                Icon(
                                    imageVector = leadingInlineIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = value,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .clipToBounds()
                                    .slowDropdownMarquee()
                            )
                        }
                        if (supportingText != null) {
                            Text(
                                text = supportingText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clipToBounds()
                                    .slowDropdownMarquee()
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    },
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation)
                )
            }
        }

        if (menuHost == null) {
            LightMenuPopup(
                expanded = popupExpanded && enabled,
                onDismissRequest = { popupExpanded = false },
                entries = entries,
                anchorWidthPx = anchorWidthPx,
                minWidth = if (compact) 148.dp else 220.dp
            )
        }
    }
}

/**
 * Material 3 Tooltip wrapper used on standard icon-only buttons so stylus hover and
 * desktop mouse cursors display descriptive labels. Do NOT wrap [LightMenuIconButton]
 * with this, as TooltipBox touch long-press interferes with [LightMenuHandOff].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTooltipBox(
    tooltip: String?,
    modifier: Modifier = Modifier,
    showAbove: Boolean = true,
    content: @Composable () -> Unit
) {
    if (tooltip.isNullOrBlank()) {
        content()
        return
    }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            if (showAbove) TooltipAnchorPosition.Above else TooltipAnchorPosition.Below
        ),
        tooltip = {
            PlainTooltip {
                Text(text = tooltip)
            }
        },
        state = rememberTooltipState(),
        modifier = modifier,
        content = content
    )
}

/**
 * Theme- and accent-aware [GlassMaterial] leveraging Compose Glass 2.0 unified
 * [GlassMaterial.liquid] with tunable [finish] (`0f` = clear liquid, `1f` = matte frosted).
 */
@Composable
fun appGlassMaterial(
    isDark: Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f,
    finish: Float = 1f
): GlassMaterial {
    val primary = MaterialTheme.colorScheme.primary
    val base = GlassMaterial.liquid(isDark, finish = finish)
    val accentTint = lerp(
        base.tint,
        primary,
        if (isDark) 0.10f else 0.06f
    )
    return base.copy(tint = accentTint)
}

private val RoadCategoryIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "RoadCategoryR1",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero
        ) {
            // Left perspective road shoulder (M6.5 4L3 20h2.2L8.7 4H6.5z)
            moveTo(6.5f, 4f)
            lineTo(3f, 20f)
            horizontalLineToRelative(2.2f)
            lineTo(8.7f, 4f)
            close()
            // Right perspective road shoulder (M17.5 4h-2.2L18.8 20H21L17.5 4z)
            moveTo(17.5f, 4f)
            horizontalLineToRelative(-2.2f)
            lineTo(18.8f, 20f)
            horizontalLineTo(21f)
            lineTo(17.5f, 4f)
            close()
            // 3 center dashed lane markings (M11 4h2v4h-2V4zm0 6h2v4h-2v-4zm0 6h2v4h-2v-4z)
            moveTo(11f, 4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(11f, 10f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(11f, 16f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(-2f)
            close()
        }
    }.build()
}

private val GravelCategoryIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "GravelCategoryG2",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero
        ) {
            // Left trail edge (M7.5 4L4 20h2.2L9.7 4H7.5z)
            moveTo(7.5f, 4f)
            lineTo(4f, 20f)
            horizontalLineToRelative(2.2f)
            lineTo(9.7f, 4f)
            close()
            // Right trail edge (M16.5 4h-2.2L17.8 20H20L16.5 4z)
            moveTo(16.5f, 4f)
            horizontalLineToRelative(-2.2f)
            lineTo(17.8f, 20f)
            horizontalLineTo(20f)
            lineTo(16.5f, 4f)
            close()
            // Pebble 1 (center 11, 8, r = 1.5)
            moveTo(11f, 6.5f)
            arcToRelative(1.5f, 1.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = 3f)
            arcToRelative(1.5f, 1.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = -3f)
            close()
            // Pebble 2 (center 13.2, 12.3, r = 1.3)
            moveTo(13.2f, 11f)
            arcToRelative(1.3f, 1.3f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = 2.6f)
            arcToRelative(1.3f, 1.3f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = -2.6f)
            close()
            // Pebble 3 (center 10.8, 16.8, r = 1.6)
            moveTo(10.8f, 15.2f)
            arcToRelative(1.6f, 1.6f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = 3.2f)
            arcToRelative(1.6f, 1.6f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = -3.2f)
            close()
        }
    }.build()
}

fun BikeCategory.getIcon(): ImageVector = when (this) {
    BikeCategory.ROAD -> RoadCategoryIcon
    BikeCategory.GRAVEL -> GravelCategoryIcon
    BikeCategory.MTB -> Icons.Default.Terrain
    BikeCategory.COMMUTE -> Icons.Default.LocationCity
}

/**
 * Prevents parent vertical scroll containers ([androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid],
 * [androidx.compose.foundation.verticalScroll]) from scrolling the screen when the user activates and plays with
 * a [io.github.angelomarzocchi.lumen.GlossCard]'s 3D tilt and specular light movement.
 *
 * - Immediate vertical swipes (moving vertically past touchSlop within < 130ms) are not intercepted,
 *   allowing normal page scrolling.
 * - Holding on the card for >= 130ms (activating the Lumen press/light bloom) or starting with a
 *   horizontal tilt movement locks the gesture to the card: [io.github.angelomarzocchi.lumen.GlossCard]'s inner
 *   pointerInput processes each unconsumed Move event first in [PointerEventPass.Main], and this outer modifier
 *   then consumes the position change before it reaches the parent scroll container.
 */
fun Modifier.lockScrollOnActiveCardTilt(
    onActiveTiltChanged: ((Boolean) -> Unit)? = null
): Modifier = composed {
    val scope = rememberCoroutineScope()
    this.pointerInput(Unit) {
        val touchSlop = viewConfiguration.touchSlop
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Main)
            val downId = down.id
            val downPos = down.position
            val downTime = down.uptimeMillis
            var decided = false
            var lockedForTilt = false

            val activationJob = scope.launch {
                delay(130)
                if (!decided) {
                    decided = true
                    lockedForTilt = true
                    onActiveTiltChanged?.invoke(true)
                }
            }

            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Main)
                    val change = event.changes.firstOrNull { it.id == downId } ?: break
                    if (!change.pressed) {
                        break
                    }
                    if (!decided) {
                        val dx = kotlin.math.abs(change.position.x - downPos.x)
                        val dy = kotlin.math.abs(change.position.y - downPos.y)
                        val elapsed = change.uptimeMillis - downTime
                        if (elapsed >= 130L || (dx > touchSlop * 0.6f && dx >= dy)) {
                            decided = true
                            lockedForTilt = true
                            activationJob.cancel()
                            onActiveTiltChanged?.invoke(true)
                        } else if (dy > touchSlop && dy > dx) {
                            decided = true
                            lockedForTilt = false
                            activationJob.cancel()
                        }
                    }
                    if (lockedForTilt && change.positionChanged()) {
                        change.consume()
                    }
                }
            } finally {
                activationJob.cancel()
                if (lockedForTilt) {
                    onActiveTiltChanged?.invoke(false)
                }
            }
        }
    }
}

/**
 * Reusable Glassmorphic 3D Card powered by Compose Lumen 0.2.0 [GlossCardSurface]
 * with 3-stop surface gradient, 3D slab border, radial specular gloss, top/bottom edge lighting,
 * and soft ambient/spot depth shadow without intercepting child touch/scroll gestures.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    elevation: androidx.compose.ui.unit.Dp = 4.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cardColors = appGlossCardColors(
        base = if (isDark) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        content = MaterialTheme.colorScheme.onSurface,
        isDark = isDark
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = cardColors.contactShadow,
                spotColor = cardColors.shadow
            )
            .clip(shape)
    ) {
        GlossCardSurface(
            shape = shape,
            colors = cardColors,
            slabShift = { androidx.compose.ui.geometry.Offset.Zero },
            glossCenter = { androidx.compose.ui.geometry.Offset(0.3f, 0f) },
            glossAlpha = { 0.55f }
        )
        androidx.compose.runtime.CompositionLocalProvider(
            LocalContentColor provides cardColors.content
        ) {
            content()
        }
    }
}

val LocalGlassBackdrop = androidx.compose.runtime.compositionLocalOf<GlassBackdrop?> { null }
val LocalScreenGlassBackdrop = androidx.compose.runtime.compositionLocalOf<GlassBackdrop?> { null }

/**
 * Official [IslandMaterial] adapter bridging [GlassBackdrop] + [GlassMaterial]
 * from Compose Glass 2.0 into Compose Lumen 1.3.0 islands ([LightMenu], etc.).
 */
class GlassIsland(
    private val backdrop: GlassBackdrop,
    private val material: GlassMaterial,
    private val painter: GlassPainter,
    private val keyLight: () -> Offset = { DefaultKeyLight },
) : IslandMaterial {
    override val modifier: Modifier = Modifier.glassPosition(painter)

    private fun GlassLighting.from(lights: IslandLights) {
        lamp = lights.lamp
        lampOn = lights.lampOn
        lampInk = if (lights.dark) Color.White else lights.accent
        selection = lights.selection
        selectionOn = if (lights.selection.isEmpty) 0f else 1f
        selectionColor = lights.accent
        selectionInk = Color.White
        keyLight = this@GlassIsland.keyLight()
    }

    override fun DrawScope.drawIsland(shape: Rect, radius: Float, overhang: Float, lights: IslandLights) {
        painter.light { from(lights) }
        with(painter) { drawBody(backdrop, material, shape, radius, lights.dark, overhang) }
    }

    override fun contentEffect(density: Density, shape: Rect, radius: Float, lights: IslandLights): RenderEffect? {
        painter.light { from(lights) }
        return painter.inkEffect(density, material, shape, radius)
    }

    override fun ContentDrawScope.drawMarks(shape: Rect, radius: Float, lights: IslandLights) {
        painter.light { from(lights) }
        with(painter) { drawEngraving(material) }
    }

    override fun isolatesContent(lights: IslandLights): Boolean {
        painter.light { from(lights) }
        return painter.engravingIsolated()
    }
}

@Composable
fun rememberGlassIsland(
    backdrop: GlassBackdrop,
    material: GlassMaterial,
    keyLight: () -> Offset = { DefaultKeyLight },
): GlassIsland {
    val painter = rememberGlassPainter()
    return remember(backdrop, material, painter, keyLight) {
        GlassIsland(backdrop, material, painter, keyLight)
    }
}

/**
 * Reusable Frosted Glass Alert Dialog with translucent surface, specular rim border,
 * soft ambient/spot depth shadow, and 24.dp rounded corners.
 * Powered by compose-glass AGSL frosted material when LocalGlassBackdrop is available.
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit = {},
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(24.dp),
    properties: DialogProperties = DialogProperties()
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val backdrop = LocalGlassBackdrop.current
    val glassMaterial = appGlassMaterial(isDark = isDark, finish = 1f)
    val painter = rememberGlassPainter()
    val glassLamp = rememberGlassLamp()
    val roomLight = rememberTiltKeyLight()
    var dialogScreenPos by remember { mutableStateOf(Offset.Unspecified) }
    var anchorInDialogRoot by remember { mutableStateOf(Offset.Zero) }

    // Window blur-behind for Android 12+ (API 31+) to blur content beneath the dialog
    val view = LocalView.current
    DisposableEffect(view) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            var parent = view.parent
            while (parent != null) {
                if (parent is DialogWindowProvider) {
                    val window = parent.window
                    window.addFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    val attrs = window.attributes
                    attrs.blurBehindRadius = 48
                    window.attributes = attrs
                    break
                }
                parent = parent.parent
            }
        }
        onDispose { }
    }

    val glassBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF181920).copy(alpha = 0.90f),
                Color(0xFF121318).copy(alpha = 0.95f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.96f),
                Color.White.copy(alpha = 0.92f)
            )
        )
    }

    val borderBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.03f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE2E8F0),
                Color(0xFFE2E8F0).copy(alpha = 0.85f),
                Color(0xFFE2E8F0).copy(alpha = 0.60f)
            )
        )
    }

    val shadowColor = if (isDark) Color.Black.copy(alpha = 0.65f) else Color(0xFF475569).copy(alpha = 0.22f)

    val dialogModifier = if (backdrop != null) {
        modifier
            .shadow(24.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .onGloballyPositioned { coords ->
                dialogScreenPos = coords.positionOnScreen()
            }
            .drawBehind {
                val radius = 24.dp.toPx()
                drawRoundRect(
                    brush = glassBrush,
                    cornerRadius = CornerRadius(radius, radius)
                )
                painter.light {
                    lamp = Offset(glassLamp.x.value, glassLamp.y.value)
                    lampOn = glassLamp.on.value
                    keyLight = roomLight()
                }
                with(painter) {
                    this@drawBehind.drawBody(
                        backdrop = backdrop,
                        material = glassMaterial,
                        shape = Rect(Offset.Zero, this@drawBehind.size),
                        radius = radius,
                        dark = isDark
                    )
                }
            }
            .glassLampFollowsFinger(glassLamp)
            .border(BorderStroke(1.dp, borderBrush), shape)
    } else {
        modifier
            .shadow(24.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .background(glassBrush, shape)
            .border(BorderStroke(1.dp, borderBrush), shape)
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (backdrop != null) {
                Box(
                    modifier = Modifier
                        .size(0.dp)
                        .onGloballyPositioned { coords ->
                            anchorInDialogRoot = coords.positionInRoot()
                        }
                        .offset {
                            if (dialogScreenPos != Offset.Unspecified) {
                                IntOffset(
                                    x = (dialogScreenPos.x - anchorInDialogRoot.x).roundToInt(),
                                    y = (dialogScreenPos.y - anchorInDialogRoot.y).roundToInt()
                                )
                            } else {
                                IntOffset.Zero
                            }
                        }
                        .glassPosition(painter)
                )
            }
            confirmButton()
        },
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = shape,
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        properties = properties,
        modifier = dialogModifier
    )
}

/**
 * Authentic Topographic Contour Lines Header pattern for MTB (Mountain Bike) cards.
 * Features concentric mountain summits, saddle passes, and elevation isolines on a flat background.
 */
@Composable
fun BikeCardTopoHeader(
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 40.dp,
    shape: Shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val intermediateColor = if (isDark) Color.White.copy(alpha = 0.055f) else Color(0xFF334155).copy(alpha = 0.075f)
    val indexColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF1E293B).copy(alpha = 0.13f)
    val flatBgColor = if (isDark) Color.White.copy(alpha = 0.018f) else Color(0xFF0F172A).copy(alpha = 0.022f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
    ) {
        val w = size.width
        val h = size.height

        // 1. Flat background fill
        drawRect(color = flatBgColor)

        val thinStroke = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val indexStroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        // 2. West Mountain Peak (Summit A at x=0.28w, y=0.48h)
        val cxA = 0.28f * w
        val cyA = 0.48f * h

        // Peak A summit mark (+)
        val tick = 2.0.dp.toPx()
        drawLine(indexColor, androidx.compose.ui.geometry.Offset(cxA - tick, cyA), androidx.compose.ui.geometry.Offset(cxA + tick, cyA), strokeWidth = 1.2.dp.toPx())
        drawLine(indexColor, androidx.compose.ui.geometry.Offset(cxA, cyA - tick), androidx.compose.ui.geometry.Offset(cxA, cyA + tick), strokeWidth = 1.2.dp.toPx())

        // Peak A contour loops (Level 3 summit cap)
        drawPath(
            path = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(cxA - 14.dp.toPx(), cyA - 4.5.dp.toPx(), cxA + 14.dp.toPx(), cyA + 4.5.dp.toPx()))
            },
            color = intermediateColor,
            style = thinStroke
        )

        // Peak A contour loop (Level 2 index loop)
        drawPath(
            path = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(cxA - 28.dp.toPx(), cyA - 8.5.dp.toPx(), cxA + 28.dp.toPx(), cyA + 8.5.dp.toPx()))
            },
            color = indexColor,
            style = indexStroke
        )

        // Peak A contour loop (Level 1 outer loop)
        drawPath(
            path = Path().apply {
                moveTo(cxA - 42.dp.toPx(), cyA)
                cubicTo(cxA - 42.dp.toPx(), cyA - 13.dp.toPx(), cxA + 40.dp.toPx(), cyA - 13.dp.toPx(), cxA + 42.dp.toPx(), cyA)
                cubicTo(cxA + 44.dp.toPx(), cyA + 13.dp.toPx(), cxA - 40.dp.toPx(), cyA + 13.dp.toPx(), cxA - 42.dp.toPx(), cyA)
                close()
            },
            color = intermediateColor,
            style = thinStroke
        )

        // 3. East Mountain Peak (Summit B at x=0.74w, y=0.44h)
        val cxB = 0.74f * w
        val cyB = 0.44f * h

        // Peak B summit mark (+)
        drawLine(indexColor, androidx.compose.ui.geometry.Offset(cxB - tick, cyB), androidx.compose.ui.geometry.Offset(cxB + tick, cyB), strokeWidth = 1.2.dp.toPx())
        drawLine(indexColor, androidx.compose.ui.geometry.Offset(cxB, cyB - tick), androidx.compose.ui.geometry.Offset(cxB, cyB + tick), strokeWidth = 1.2.dp.toPx())

        // Peak B contour loops (Level 3 summit cap)
        drawPath(
            path = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(cxB - 18.dp.toPx(), cyB - 5.dp.toPx(), cxB + 18.dp.toPx(), cyB + 5.dp.toPx()))
            },
            color = intermediateColor,
            style = thinStroke
        )

        // Peak B contour loop (Level 2 index loop)
        drawPath(
            path = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(cxB - 34.dp.toPx(), cyB - 9.5.dp.toPx(), cxB + 34.dp.toPx(), cyB + 9.5.dp.toPx()))
            },
            color = indexColor,
            style = indexStroke
        )

        // Peak B contour loop (Level 1 outer loop)
        drawPath(
            path = Path().apply {
                moveTo(cxB - 50.dp.toPx(), cyB)
                cubicTo(cxB - 50.dp.toPx(), cyB - 14.dp.toPx(), cxB + 48.dp.toPx(), cyB - 14.dp.toPx(), cxB + 50.dp.toPx(), cyB)
                cubicTo(cxB + 52.dp.toPx(), cyB + 14.dp.toPx(), cxB - 48.dp.toPx(), cyB + 14.dp.toPx(), cxB - 50.dp.toPx(), cyB)
                close()
            },
            color = intermediateColor,
            style = thinStroke
        )

        // 4. Saddle / Mountain Col between the peaks (hyperbolic contour pass)
        val saddleP = Path().apply {
            moveTo(0.48f * w, 0f)
            cubicTo(0.49f * w, 0.32f * h, 0.52f * w, 0.38f * h, 0.52f * w, 0.50f * h)
            cubicTo(0.52f * w, 0.62f * h, 0.49f * w, 0.68f * h, 0.48f * w, h)
        }
        drawPath(saddleP, color = intermediateColor, style = thinStroke)

        val saddleP2 = Path().apply {
            moveTo(0.55f * w, 0f)
            cubicTo(0.54f * w, 0.30f * h, 0.52f * w, 0.42f * h, 0.52f * w, 0.50f * h)
            cubicTo(0.52f * w, 0.58f * h, 0.54f * w, 0.70f * h, 0.55f * w, h)
        }
        drawPath(saddleP2, color = intermediateColor, style = thinStroke)

        // 5. Alpine Valley Contours embracing the mountain massif
        val northSlope = Path().apply {
            moveTo(0f, 0.15f * h)
            cubicTo(0.12f * w, 0.08f * h, 0.28f * w, 0.18f * h, 0.42f * w, 0.10f * h)
            cubicTo(0.58f * w, 0.02f * h, 0.74f * w, 0.16f * h, w, 0.08f * h)
        }
        drawPath(northSlope, color = indexColor, style = indexStroke)

        val southSlope = Path().apply {
            moveTo(0f, 0.85f * h)
            cubicTo(0.15f * w, 0.90f * h, 0.28f * w, 0.78f * h, 0.44f * w, 0.88f * h)
            cubicTo(0.60f * w, 0.98f * h, 0.74f * w, 0.82f * h, w, 0.90f * h)
        }
        drawPath(southSlope, color = indexColor, style = indexStroke)
    }
}

/**
 * Aerodynamic Hazard / Speed Chevron Stripes Header pattern for Road bikes.
 * Features crisp diagonal speed stripes on a flat background.
 */
@Composable
fun BikeCardHazardHeader(
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 40.dp,
    shape: Shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val stripeColor = if (isDark) Color.White.copy(alpha = 0.055f) else Color(0xFF0F172A).copy(alpha = 0.065f)
    val indexStripeColor = if (isDark) Color.White.copy(alpha = 0.095f) else Color(0xFF0F172A).copy(alpha = 0.11f)
    val flatBgColor = if (isDark) Color.White.copy(alpha = 0.018f) else Color(0xFF0F172A).copy(alpha = 0.022f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
    ) {
        val w = size.width
        val h = size.height

        drawRect(color = flatBgColor)

        val stepPx = 22.dp.toPx()
        val stripeWidth = 2.5.dp.toPx()
        val indexStripeWidth = 3.5.dp.toPx()
        val tanAngle = 0.70f // ~35 degree slant
        val deltaX = h * tanAngle

        var index = 0
        var currentX = -deltaX - (stepPx * 2)
        while (currentX < w + deltaX + stepPx) {
            val isIndex = index % 4 == 0
            drawLine(
                color = if (isIndex) indexStripeColor else stripeColor,
                start = androidx.compose.ui.geometry.Offset(currentX, 0f),
                end = androidx.compose.ui.geometry.Offset(currentX + deltaX, h),
                strokeWidth = if (isIndex) indexStripeWidth else stripeWidth,
                cap = StrokeCap.Square
            )
            currentX += stepPx
            index++
        }
    }
}

/**
 * Diamond Micro-Tread & Knurl Matrix Header pattern for Gravel / All-Road bikes.
 * Inspired by classic all-road & gravel tires (e.g. GravelKing SK, G-One Allround).
 * Features an interlocking isometric diamond knurl lattice with centered micro-studs.
 */
@Composable
fun BikeCardGravelHeader(
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 40.dp,
    shape: Shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val treadColor = if (isDark) Color.White.copy(alpha = 0.065f) else Color(0xFF334155).copy(alpha = 0.085f)
    val indexTreadColor = if (isDark) Color.White.copy(alpha = 0.11f) else Color(0xFF0F172A).copy(alpha = 0.13f)
    val studColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFF1E293B).copy(alpha = 0.14f)
    val flatBgColor = if (isDark) Color.White.copy(alpha = 0.018f) else Color(0xFF0F172A).copy(alpha = 0.022f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
    ) {
        val w = size.width
        val h = size.height

        drawRect(color = flatBgColor)

        // Isometric diamond micro-tread matrix
        val stepPx = 14.dp.toPx()
        val tanAngle = 0.85f
        val deltaX = h * tanAngle

        // Family 1: Positive diagonal slashes (/)
        var index = 0
        var x = -deltaX - (stepPx * 2)
        while (x < w + deltaX + stepPx) {
            val isIndex = index % 4 == 0
            drawLine(
                color = if (isIndex) indexTreadColor else treadColor,
                start = androidx.compose.ui.geometry.Offset(x, h),
                end = androidx.compose.ui.geometry.Offset(x + deltaX, 0f),
                strokeWidth = if (isIndex) 1.4.dp.toPx() else 1.0.dp.toPx(),
                cap = StrokeCap.Round
            )
            x += stepPx
            index++
        }

        // Family 2: Negative diagonal slashes (\)
        index = 0
        x = -deltaX - (stepPx * 2)
        while (x < w + deltaX + stepPx) {
            val isIndex = index % 4 == 0
            drawLine(
                color = if (isIndex) indexTreadColor else treadColor,
                start = androidx.compose.ui.geometry.Offset(x, 0f),
                end = androidx.compose.ui.geometry.Offset(x + deltaX, h),
                strokeWidth = if (isIndex) 1.4.dp.toPx() else 1.0.dp.toPx(),
                cap = StrokeCap.Round
            )
            x += stepPx
            index++
        }

        // Center micro-studs at the heart of diamond cells
        val rowHeight = stepPx / (2 * tanAngle)
        val numRows = (h / rowHeight).toInt() + 1
        for (r in 0..numRows) {
            val cy = r * rowHeight
            val xOffset = if (r % 2 == 0) 0f else stepPx / 2f
            var cx = xOffset
            while (cx < w) {
                drawCircle(
                    color = studColor,
                    radius = 1.2.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(cx, cy)
                )
                cx += stepPx
            }
        }
    }
}

/**
 * Urban Transit Grid & Metro Lines Header pattern for Commute / City bikes.
 * Features arterial avenues, 45° transit connections, and station interchange nodes.
 */
@Composable
fun BikeCardCommuteHeader(
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 40.dp,
    shape: Shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val transitLineColor = if (isDark) Color.White.copy(alpha = 0.065f) else Color(0xFF334155).copy(alpha = 0.085f)
    val indexLineColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF1E293B).copy(alpha = 0.13f)
    val stationColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF0F172A).copy(alpha = 0.16f)
    val flatBgColor = if (isDark) Color.White.copy(alpha = 0.018f) else Color(0xFF0F172A).copy(alpha = 0.022f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
    ) {
        val w = size.width
        val h = size.height

        drawRect(color = flatBgColor)

        val thinStroke = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round)
        val mainStroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)

        // 1. Horizontal arterial lines
        drawLine(
            color = indexLineColor,
            start = androidx.compose.ui.geometry.Offset(0f, 0.50f * h),
            end = androidx.compose.ui.geometry.Offset(w, 0.50f * h),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = transitLineColor,
            start = androidx.compose.ui.geometry.Offset(0f, 0.22f * h),
            end = androidx.compose.ui.geometry.Offset(w, 0.22f * h),
            strokeWidth = 1.0.dp.toPx()
        )
        drawLine(
            color = transitLineColor,
            start = androidx.compose.ui.geometry.Offset(0f, 0.78f * h),
            end = androidx.compose.ui.geometry.Offset(w, 0.78f * h),
            strokeWidth = 1.0.dp.toPx()
        )

        // 2. 45-degree diagonal transit routes
        val d1 = Path().apply {
            moveTo(0.12f * w, 0.22f * h)
            lineTo(0.24f * w, 0.50f * h)
            lineTo(0.36f * w, 0.78f * h)
        }
        drawPath(d1, color = transitLineColor, style = thinStroke)

        val d2 = Path().apply {
            moveTo(0.58f * w, 0.78f * h)
            lineTo(0.70f * w, 0.50f * h)
            lineTo(0.82f * w, 0.22f * h)
        }
        drawPath(d2, color = indexLineColor, style = mainStroke)

        // 3. Station interchange nodes (circular rings at transit junctions)
        val stations = listOf(
            androidx.compose.ui.geometry.Offset(0.24f * w, 0.50f * h),
            androidx.compose.ui.geometry.Offset(0.70f * w, 0.50f * h),
            androidx.compose.ui.geometry.Offset(0.12f * w, 0.22f * h),
            androidx.compose.ui.geometry.Offset(0.82f * w, 0.22f * h),
            androidx.compose.ui.geometry.Offset(0.36f * w, 0.78f * h),
            androidx.compose.ui.geometry.Offset(0.58f * w, 0.78f * h)
        )
        stations.forEach { pt ->
            // Outer station ring
            drawCircle(
                color = stationColor,
                radius = 3.2.dp.toPx(),
                center = pt,
                style = Stroke(width = 1.2.dp.toPx())
            )
            // Inner station node
            drawCircle(
                color = stationColor,
                radius = 1.4.dp.toPx(),
                center = pt
            )
        }
    }
}

/**
 * Universal Category-Aware Card Header pattern dispatcher.
 * Selects the differentiated pattern corresponding to the bike's category:
 * - MTB -> Topographic contour mountain map
 * - Road -> Aerodynamic hazard speed stripes
 * - Gravel -> Micro-tread & pebble matrix
 * - Commute -> Urban transit grid & metro lines
 */
@Composable
fun BikeCardCategoryHeader(
    category: BikeCategory,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 40.dp,
    shape: Shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
) {
    when (category) {
        BikeCategory.MTB -> BikeCardTopoHeader(modifier = modifier, height = height, shape = shape)
        BikeCategory.ROAD -> BikeCardHazardHeader(modifier = modifier, height = height, shape = shape)
        BikeCategory.GRAVEL -> BikeCardGravelHeader(modifier = modifier, height = height, shape = shape)
        BikeCategory.COMMUTE -> BikeCardCommuteHeader(modifier = modifier, height = height, shape = shape)
    }
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    isCollapsible: Boolean = false,
    isExpanded: Boolean = true,
    onToggleExpand: (() -> Unit)? = null,
    collapsedSummary: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "SectionCardChevronRotation"
    )

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = 5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            val collapseDesc = stringResource(id = R.string.bike_collapse_section)
            val expandDesc = stringResource(id = R.string.bike_expand_section)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isCollapsible && onToggleExpand != null) {
                            Modifier
                                .semantics {
                                    stateDescription = if (isExpanded) collapseDesc else expandDesc
                                }
                                .clickable(role = Role.Button) { onToggleExpand() }
                        } else Modifier
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(22.dp)
                                .padding(end = 6.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                }

                if (isCollapsible && onToggleExpand != null) {
                    IconButton(
                        onClick = onToggleExpand
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) collapseDesc else expandDesc,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.rotate(arrowRotation)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = !isCollapsible || isExpanded,
                enter = expandVertically(
                    animationSpec = tween(280, easing = FastOutSlowInEasing),
                    expandFrom = Alignment.Top
                ) + fadeIn(
                    animationSpec = tween(250, easing = LinearOutSlowInEasing)
                ),
                exit = shrinkVertically(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    shrinkTowards = Alignment.Top
                ) + fadeOut(
                    animationSpec = tween(180, easing = FastOutLinearInEasing)
                )
            ) {
                Column {
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    content()
                }
            }

            if (isCollapsible && !isExpanded && collapsedSummary != null) {
                AnimatedVisibility(
                    visible = !isExpanded,
                    enter = expandVertically(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        expandFrom = Alignment.Top
                    ) + fadeIn(
                        animationSpec = tween(200, easing = LinearOutSlowInEasing)
                    ),
                    exit = shrinkVertically(
                        animationSpec = tween(180, easing = FastOutSlowInEasing),
                        shrinkTowards = Alignment.Top
                    ) + fadeOut(
                        animationSpec = tween(150, easing = FastOutLinearInEasing)
                    )
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        collapsedSummary()
                    }
                }
            }
        }
    }
}

/**
 * Ensures any focused input field remains visible and properly aligned above the soft keyboard
 * (or within the active scroll container) whenever the user taps it or the IME animates open.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.keepVisibleAboveKeyboard(): Modifier {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()
    var isFocused by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)

    LaunchedEffect(isFocused, imeBottom) {
        if (isFocused && imeBottom > 0) {
            bringIntoViewRequester.bringIntoView()
        }
    }

    return this
        .bringIntoViewRequester(bringIntoViewRequester)
        .onFocusChanged { focusState ->
            val nowFocused = focusState.isFocused || focusState.hasFocus
            isFocused = nowFocused
            if (nowFocused) {
                coroutineScope.launch {
                    delay(100)
                    bringIntoViewRequester.bringIntoView()
                }
            }
        }
}

@Composable
fun NumberInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suffix: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    Column(modifier = modifier.keepVisibleAboveKeyboard()) {
        OutlinedTextField(
            value = value,
            onValueChange = { newVal ->
                // N'accepter que les nombres positifs avec au plus une virgule/point
                val filtered = newVal.replace(',', '.')
                if (filtered.isEmpty() || filtered.matches(Regex("""^\d*\.?\d*$"""))) {
                    onValueChange(filtered)
                }
            },
            label = { Text(label) },
            suffix = { Text(suffix, style = MaterialTheme.typography.labelMedium) },
            singleLine = true,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
        if (isError && !errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
fun <T> PillSelector(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    iconProvider: ((T) -> ImageVector)? = null,
    captionProvider: ((T) -> String?)? = null
) {
    val tabs = androidx.compose.runtime.remember(items, labelProvider, iconProvider, captionProvider) {
        items.mapIndexed { index, item ->
            val label = labelProvider(item)
            val caption = captionProvider?.invoke(item)
            if (iconProvider != null) {
                val iconVector = iconProvider(item)
                LightTab(
                    id = index,
                    title = label,
                    description = label,
                    caption = caption,
                    icon = { _, tint ->
                        Icon(
                            imageVector = iconVector,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            } else {
                LightTab(
                    id = index,
                    title = label,
                    description = label,
                    caption = caption
                )
            }
        }
    }
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)

    LightTabs(
        tabs = tabs,
        selectedId = selectedIndex,
        onSelect = { id ->
            val index = id as? Int ?: return@LightTabs
            if (index in items.indices) {
                onItemSelected(items[index])
            }
        },
        fillWidth = true,
        height = when {
            captionProvider != null -> 54.dp
            iconProvider != null -> 48.dp
            else -> 44.dp
        },
        colors = appLumenColors(),
        modifier = modifier.fillMaxWidth(),
        haptics = true
    )
}

@Composable
fun WarningCard(
    message: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = WarningAmberBg.copy(alpha = 0.8f)
        ),
        border = BorderStroke(1.dp, WarningAmber)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = stringResource(id = R.string.warning_title),
                tint = WarningAmber,
                modifier = Modifier
                    .size(24.dp)
                    .padding(top = 2.dp, end = 8.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF78350F), // Brun foncé lisible
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Smooth top edge gradient fade indicating more content above during scroll.
 */
@Composable
fun BoxScope.ScrollTopFade(
    visible: Boolean,
    height: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(200)),
        exit = fadeOut(animationSpec = tween(200)),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .align(Alignment.TopCenter)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * Smooth bottom edge gradient fade indicating more content below during scroll.
 * Optionally displays a floating "scroll for more" indicator pill if showIndicator = true.
 */
@Composable
fun BoxScope.ScrollBottomFade(
    visible: Boolean,
    height: Dp = 48.dp,
    modifier: Modifier = Modifier,
    showIndicator: Boolean = false,
    indicatorText: String? = null
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(200)),
        exit = fadeOut(animationSpec = tween(200)),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .align(Alignment.BottomCenter)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (showIndicator && indicatorText != null) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = indicatorText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive Tire Pressure App Icon with Option B "Double Onde Sonique de Gonflage" (Double Concentric Sonic Pressure Wave).
 * A short tap triggers a punchy inflation pulse (expanding visibly to 1.20x like a high-pressure pump burst)
 * accompanied by two concentric circular shockwaves in dynamic accent color that burst outwards into the background,
 * synchronized with tactile bounce haptics.
 */
@Composable
fun TirePressurePulseLogo(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    shape: Shape = RoundedCornerShape(22.dp),
    imageModifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val haptics = rememberBounceHaptics()
    val primaryColor = MaterialTheme.colorScheme.primary

    var pulseTrigger by remember { mutableIntStateOf(0) }
    val logoScale = remember { Animatable(1f) }
    val wave1Scale = remember { Animatable(1f) }
    val wave1Alpha = remember { Animatable(0f) }
    val wave2Scale = remember { Animatable(1f) }
    val wave2Alpha = remember { Animatable(0f) }
    val wave3Scale = remember { Animatable(1f) }
    val wave3Alpha = remember { Animatable(0f) }

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0) {
            // Punchy logo inflation pulse - expanding visibly to 1.22x and bouncing back
            launch {
                logoScale.snapTo(1f)
                logoScale.animateTo(
                    targetValue = 1.22f,
                    animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
                )
                logoScale.animateTo(
                    targetValue = 1.0f,
                    animationSpec = spring(
                        dampingRatio = 0.38f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            // Wave 1: Inner primary sonic pressure wave expanding to 3.8x
            launch {
                wave1Scale.snapTo(1.0f)
                wave1Alpha.snapTo(0.92f)
                launch {
                    wave1Scale.animateTo(
                        targetValue = 3.8f,
                        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    wave1Alpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 680, easing = LinearOutSlowInEasing)
                    )
                }
            }
            // Wave 2: Middle concentric circular wave, delayed by 65ms and expanding to 5.4x
            launch {
                delay(65)
                wave2Scale.snapTo(1.0f)
                wave2Alpha.snapTo(0.75f)
                launch {
                    wave2Scale.animateTo(
                        targetValue = 5.4f,
                        animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    wave2Alpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 780, easing = LinearOutSlowInEasing)
                    )
                }
            }
            // Wave 3: Far-reaching outer sonic halo, delayed by 130ms and expanding to 7.2x across the screen
            launch {
                delay(130)
                wave3Scale.snapTo(1.0f)
                wave3Alpha.snapTo(0.58f)
                launch {
                    wave3Scale.animateTo(
                        targetValue = 7.2f,
                        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    wave3Alpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 900, easing = LinearOutSlowInEasing)
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptics.bounce(1f, true)
                pulseTrigger++
            },
        contentAlignment = Alignment.Center
    ) {
        // Wave 3: Far-reaching outer sonic halo
        if (wave3Alpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = wave3Scale.value
                        scaleY = wave3Scale.value
                        alpha = wave3Alpha.value
                        clip = false
                    }
                    .border(
                        width = 1.8.dp,
                        color = primaryColor.copy(alpha = 0.85f),
                        shape = CircleShape
                    )
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                primaryColor.copy(alpha = 0.14f)
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }

        // Wave 2: Middle concentric circular wave
        if (wave2Alpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = wave2Scale.value
                        scaleY = wave2Scale.value
                        alpha = wave2Alpha.value
                        clip = false
                    }
                    .border(
                        width = 2.6.dp,
                        color = primaryColor,
                        shape = CircleShape
                    )
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.06f),
                                primaryColor.copy(alpha = 0.18f)
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }

        // Wave 1: Inner primary concentric circular wave
        if (wave1Alpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = wave1Scale.value
                        scaleY = wave1Scale.value
                        alpha = wave1Alpha.value
                        clip = false
                    }
                    .border(
                        width = 3.5.dp,
                        color = primaryColor,
                        shape = CircleShape
                    )
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.10f),
                                primaryColor.copy(alpha = 0.24f)
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }

        // App logo with Flight shared-element anchor and interactive tactile bounce
        Image(
            painter = painterResource(id = R.drawable.app_logo),
            contentDescription = contentDescription,
            modifier = Modifier
                .size(size)
                .then(imageModifier)
                .clip(shape)
                .graphicsLayer {
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                }
        )
    }
}

