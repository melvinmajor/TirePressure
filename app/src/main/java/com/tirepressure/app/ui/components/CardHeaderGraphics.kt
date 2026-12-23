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

