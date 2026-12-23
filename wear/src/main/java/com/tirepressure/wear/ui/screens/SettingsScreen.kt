package com.tirepressure.wear.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Sync
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.tirepressure.wear.BuildConfig
import com.tirepressure.wear.R
import com.tirepressure.wear.data.WearAccentOption
import com.tirepressure.wear.ui.components.WearGlassSurface
import com.tirepressure.wear.ui.components.formatRelativeSyncText
import com.tirepressure.wear.ui.components.formatShortSyncClockOrDate
import com.tirepressure.wear.ui.components.labelRes
import com.tirepressure.wear.ui.theme.HubotSans
import com.tirepressure.wear.ui.theme.Inter
import com.tirepressure.wear.ui.theme.WearTextPrimary
import com.tirepressure.wear.ui.theme.WearTextSecondary
import io.github.angelomarzocchi.lumen.rememberBounceHaptics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val StatusConnectedGreen = Color(0xFF34D399)
private val StatusDisconnectedSlate = Color(0xFF64748B)

@Composable
fun SettingsScreen(
    syncedAtEpochMs: Long?,
    selectedAccentOverrideId: String?,
    accentColor: Color,
    isPhoneConnected: Boolean,
    versionName: String = BuildConfig.VERSION_NAME,
    phoneAppVersion: String? = null,
    nowEpochMsOverride: Long? = null,
    initialScrollIndex: Int = 0,
    onManualSyncClick: suspend () -> Unit,
    onOpenAccentPicker: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberScalingLazyListState()
    val focusRequester = remember { FocusRequester() }
    val haptics = rememberBounceHaptics()
    var syncRequested by remember { mutableStateOf(false) }
    var liveNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(nowEpochMsOverride) {
        if (nowEpochMsOverride != null) return@LaunchedEffect
        while (true) {
            liveNowMs = System.currentTimeMillis()
            delay(60_000L)
        }
    }

    LaunchedEffect(Unit) {
        if (initialScrollIndex > 0) {
            listState.scrollToItem(initialScrollIndex)
        }
        runCatching { focusRequester.requestFocus() }
    }

    val effectiveNowMs = nowEpochMsOverride ?: liveNowMs
    val lastSyncLabel = if (syncedAtEpochMs != null && syncedAtEpochMs > 0L) {
        val relative = formatRelativeSyncText(context, syncedAtEpochMs, effectiveNowMs)
        val detail = formatShortSyncClockOrDate(context, syncedAtEpochMs, effectiveNowMs)
        "$relative · $detail"
    } else {
        stringResource(R.string.wear_settings_never_synced)
    }

    val currentAccentLabel = WearAccentOption.fromId(selectedAccentOverrideId)
        ?.let { stringResource(it.labelRes()) }
        ?: stringResource(R.string.wear_settings_accent_sync_phone)

    ScreenScaffold(
        scrollState = listState,
        timeText = { TimeText() }
    ) { contentPadding ->
        ScalingLazyColumn(
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxSize()
                .rotaryScrollable(
                    behavior = RotaryScrollableDefaults.behavior(listState),
                    focusRequester = focusRequester
                )
        ) {
            item {
                Text(
                    text = stringResource(R.string.wear_settings_title),
                    fontFamily = HubotSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = accentColor,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            // Phone Connection & Manual Sync Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isPhoneConnected) StatusConnectedGreen else StatusDisconnectedSlate
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (isPhoneConnected) {
                                    R.string.wear_settings_phone_connected
                                } else {
                                    R.string.wear_settings_phone_disconnected
                                }
                            ),
                            fontFamily = HubotSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = WearTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${stringResource(R.string.wear_settings_last_sync)}: $lastSyncLabel",
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        fontSize = 9.5.sp,
                        color = WearTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isPhoneConnected) {
                        WearGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 38.dp),
                            cornerRadius = 50.dp,
                            accentColor = accentColor,
                            highlighted = true,
                            onClick = {
                                if (!syncRequested) {
                                    haptics.bounce(0.85f, true)
                                    scope.launch {
                                        syncRequested = true
                                        onManualSyncClick()
                                        delay(2_000L)
                                        syncRequested = false
                                    }
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (syncRequested) {
                                            R.string.wear_sync_requested
                                        } else {
                                            R.string.wear_sync_button
                                        }
                                    ),
                                    fontFamily = HubotSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = WearTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.wear_settings_connect_to_sync),
                            fontFamily = Inter,
                            fontWeight = FontWeight.Normal,
                            fontSize = 9.5.sp,
                            color = WearTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }

            // Accent Color Menu Entry
            item {
                WearGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 46.dp),
                    cornerRadius = 18.dp,
                    accentColor = accentColor,
                    highlighted = false,
                    onClick = {
                        haptics.bounce(0.8f, true)
                        onOpenAccentPicker()
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.wear_settings_accent_title),
                                fontFamily = HubotSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = WearTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentAccentLabel,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp,
                                color = WearTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Unboxed Centered App Info & Version Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.app_logo),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("Tire") }
                            withStyle(SpanStyle(color = accentColor)) { append("Pressure") }
                        },
                        fontFamily = HubotSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.wear_settings_version_format, versionName),
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        color = WearTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (!phoneAppVersion.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.wear_settings_phone_version_format, phoneAppVersion),
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            color = WearTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
