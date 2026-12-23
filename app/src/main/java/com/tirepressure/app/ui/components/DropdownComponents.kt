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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInWindow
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
    isError: Boolean = false,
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
            isError -> MaterialTheme.colorScheme.error
            isExpanded -> MaterialTheme.colorScheme.primary
            isDark -> MaterialTheme.colorScheme.outline.copy(alpha = 0.36f)
            else -> defaultLightBorder
        },
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "AppDropdownBorder"
    )
    val borderWidth = if ((isExpanded || isError) && enabled) 1.5.dp else 1.dp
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

