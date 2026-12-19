package com.tirepressure.wear.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.tirepressure.wear.R
import com.tirepressure.wear.data.WatchBikeSnapshot
import com.tirepressure.wear.data.WatchSetupSnapshot
import com.tirepressure.wear.data.WatchSurfacePressure
import com.tirepressure.wear.ui.components.WearGlassSurface
import com.tirepressure.wear.ui.components.formatRelativeSyncText
import com.tirepressure.wear.ui.components.surfaceEmoji
import com.tirepressure.wear.ui.components.surfaceLabel
import com.tirepressure.wear.ui.theme.HubotSans
import com.tirepressure.wear.ui.theme.Inter
import com.tirepressure.wear.ui.theme.WearTextPrimary
import com.tirepressure.wear.ui.theme.WearTextSecondary
import com.tirepressure.wear.ui.theme.WearWarningAmber
import com.tirepressure.wear.ui.theme.categoryColor
import io.github.angelomarzocchi.lumen.rememberBounceHaptics
import kotlinx.coroutines.delay

@Composable
fun PressureGlanceScreen(
    bike: WatchBikeSnapshot,
    setup: WatchSetupSnapshot,
    surface: WatchSurfacePressure,
    unitSymbol: String,
    accentColor: Color,
    hasMultipleBikes: Boolean,
    hasMultipleSetups: Boolean,
    syncedAtEpochMs: Long,
    nowEpochMsOverride: Long? = null,
    initialScrollToBottom: Boolean = false,
    onHeaderClick: () -> Unit,
    onCycleSurfaceClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = rememberBounceHaptics()
    val canCycleSurface = setup.surfaces.size > 1
    val catColor = categoryColor(bike.categoryName)
    val scrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }
    var liveNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(lifecycleOwner, nowEpochMsOverride) {
        if (nowEpochMsOverride != null) return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                liveNowMs = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(nowEpochMsOverride) {
        if (nowEpochMsOverride != null) return@LaunchedEffect
        while (true) {
            liveNowMs = System.currentTimeMillis()
            delay(60_000L)
        }
    }

    LaunchedEffect(initialScrollToBottom) {
        if (initialScrollToBottom) {
            scrollState.scrollTo(scrollState.maxValue)
        }
        runCatching { focusRequester.requestFocus() }
    }

    val effectiveNowMs = nowEpochMsOverride ?: liveNowMs
    val lastSyncLabel = formatRelativeSyncText(context, syncedAtEpochMs, effectiveNowMs)

    ScreenScaffold(
        scrollState = scrollState,
        timeText = { TimeText() }
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = contentPadding.calculateTopPadding(),
                    start = 14.dp,
                    end = 14.dp
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .rotaryScrollable(
                        behavior = RotaryScrollableDefaults.behavior(scrollState),
                        focusRequester = focusRequester
                    )
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(if (surface.hasAnyWarning) 2.dp else 4.dp))

                // Unified 2-line Bike & Setup header pill
                val canSwitchHeader = hasMultipleBikes || hasMultipleSetups
                WearGlassSurface(
                    modifier = Modifier.defaultMinSize(
                        minWidth = 120.dp,
                        minHeight = if (surface.hasAnyWarning) 42.dp else 46.dp
                    ),
                    cornerRadius = 24.dp,
                    accentColor = accentColor,
                    highlighted = false,
                    onClick = if (canSwitchHeader) {
                        {
                            haptics.bounce(0.75f, true)
                            onHeaderClick()
                        }
                    } else null
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = if (surface.hasAnyWarning) 4.dp else 5.dp
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(catColor)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = bike.name,
                                fontFamily = HubotSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = WearTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (canSwitchHeader) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = stringResource(R.string.wear_change_setup_cd),
                                    tint = accentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = if (hasMultipleSetups) setup.name else "${setup.rideStyleLabel} · ${setup.name}",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            color = WearTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (surface.hasAnyWarning) 3.dp else 5.dp))

                // Center hero pressure cards: Front & Rear
                AnimatedContent(
                    targetState = Triple(setup.id, surface.conditionName, unitSymbol),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "WearPressureSwap"
                ) { _ ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (surface.hasAnyWarning) 2.dp else 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            WheelPressureCard(
                                label = stringResource(R.string.wear_front_short),
                                pressureValue = surface.frontFormatted,
                                unitSymbol = unitSymbol,
                                tireWidth = setup.frontTireLabel,
                                accentColor = accentColor,
                                hasWarning = surface.hasFrontWarning,
                                isCompact = surface.hasAnyWarning,
                                modifier = Modifier.weight(1f)
                            )
                            WheelPressureCard(
                                label = stringResource(R.string.wear_rear_short),
                                pressureValue = surface.rearFormatted,
                                unitSymbol = unitSymbol,
                                tireWidth = setup.rearTireLabel,
                                accentColor = accentColor,
                                hasWarning = surface.hasRearWarning,
                                isCompact = surface.hasAnyWarning,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (surface.hasAnyWarning) {
                            val warningText = if (surface.frontHooklessWarning || surface.rearHooklessWarning) {
                                stringResource(R.string.wear_warning_hookless)
                            } else {
                                stringResource(R.string.wear_warning_compat)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = WearWarningAmber,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = warningText,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp,
                                    color = WearWarningAmber,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (surface.hasAnyWarning) 3.dp else 5.dp))

                // Bottom Surface Condition Pill
                WearGlassSurface(
                    modifier = Modifier.defaultMinSize(
                        minWidth = 48.dp,
                        minHeight = if (surface.hasAnyWarning) 32.dp else 36.dp
                    ),
                    cornerRadius = 50.dp,
                    accentColor = accentColor,
                    highlighted = false,
                    onClick = if (canCycleSurface) {
                        {
                            haptics.bounce(0.85f, true)
                            onCycleSurfaceClick()
                        }
                    } else null
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${surfaceEmoji(surface.conditionName)} ${surfaceLabel(surface.conditionName, context)}",
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            color = WearTextPrimary,
                            maxLines = 1
                        )
                        if (canCycleSurface) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = stringResource(R.string.wear_cycle_surface_cd),
                                tint = accentColor,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (surface.hasAnyWarning) 2.dp else 4.dp))

                // Visible last-sync freshness line (also 1-tap shortcut to Settings)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) {
                            haptics.bounce(0.7f, true)
                            onSettingsClick()
                        }
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = stringResource(R.string.wear_settings_cd),
                        tint = WearTextSecondary,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = lastSyncLabel,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        fontSize = 9.5.sp,
                        color = WearTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Below-the-fold Wear OS standard Settings pill (scroll/crown down)
                Spacer(modifier = Modifier.height(22.dp))

                WearGlassSurface(
                    modifier = Modifier.defaultMinSize(minWidth = 112.dp, minHeight = 42.dp),
                    cornerRadius = 50.dp,
                    accentColor = accentColor,
                    highlighted = false,
                    onClick = {
                        haptics.bounce(0.8f, true)
                        onSettingsClick()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.wear_settings_title),
                            fontFamily = HubotSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = WearTextPrimary,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun WheelPressureCard(
    label: String,
    pressureValue: String,
    unitSymbol: String,
    tireWidth: String,
    accentColor: Color,
    hasWarning: Boolean,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    WearGlassSurface(
        modifier = modifier,
        cornerRadius = 16.dp,
        accentColor = if (hasWarning) WearWarningAmber else accentColor,
        highlighted = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = if (isCompact) 3.dp else 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = WearTextSecondary,
                    letterSpacing = 0.5.sp
                )
                if (hasWarning) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = stringResource(R.string.wear_warning_short),
                        tint = WearWarningAmber,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = pressureValue,
                fontFamily = HubotSans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (pressureValue.length >= 5) 19.sp else 22.sp,
                color = if (hasWarning) WearWarningAmber else accentColor,
                maxLines = 1
            )
            Text(
                text = "$unitSymbol · $tireWidth",
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = 9.5.sp,
                color = WearTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
