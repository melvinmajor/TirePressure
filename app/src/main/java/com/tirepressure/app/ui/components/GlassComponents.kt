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
