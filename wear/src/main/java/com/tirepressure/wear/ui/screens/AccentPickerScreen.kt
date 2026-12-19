package com.tirepressure.wear.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.tirepressure.wear.R
import com.tirepressure.wear.data.WearAccentOption
import com.tirepressure.wear.ui.components.WearGlassSurface
import com.tirepressure.wear.ui.components.labelRes
import com.tirepressure.wear.ui.theme.HubotSans
import com.tirepressure.wear.ui.theme.Inter
import com.tirepressure.wear.ui.theme.WearTextPrimary
import com.tirepressure.wear.ui.theme.WearTextSecondary
import com.tirepressure.wear.ui.theme.resolvedAccentColor
import io.github.angelomarzocchi.lumen.rememberBounceHaptics

@Composable
fun AccentPickerScreen(
    phoneSyncedAccentHex: Long?,
    selectedAccentOverrideId: String?,
    accentColor: Color,
    initialScrollIndex: Int = 0,
    onSelectAccentOverride: (String?) -> Unit
) {
    val listState = rememberScalingLazyListState()
    val focusRequester = remember { FocusRequester() }
    val haptics = rememberBounceHaptics()

    LaunchedEffect(Unit) {
        if (initialScrollIndex > 0) {
            listState.scrollToItem(initialScrollIndex)
        }
        runCatching { focusRequester.requestFocus() }
    }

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
                    text = stringResource(R.string.wear_settings_accent_title),
                    fontFamily = HubotSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = accentColor,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // Sync with phone option
            item {
                val isSyncSelected = selectedAccentOverrideId.isNullOrBlank()
                val phoneAccent = resolvedAccentColor(phoneSyncedAccentHex)
                WearGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 42.dp),
                    cornerRadius = 18.dp,
                    accentColor = phoneAccent,
                    highlighted = isSyncSelected,
                    onClick = {
                        haptics.bounce(0.8f, true)
                        onSelectAccentOverride(null)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(phoneAccent)
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.wear_settings_accent_sync_phone),
                                fontFamily = HubotSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = WearTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.wear_settings_accent_sync_phone_desc),
                                fontFamily = Inter,
                                fontWeight = FontWeight.Medium,
                                fontSize = 9.5.sp,
                                color = WearTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isSyncSelected) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = phoneAccent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Watch-specific accent color overrides
            items(WearAccentOption.entries, key = { it.id }) { option ->
                val isSelected = selectedAccentOverrideId.equals(option.id, ignoreCase = true)
                val optionColor = Color(option.hex)
                WearGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 40.dp),
                    cornerRadius = 18.dp,
                    accentColor = optionColor,
                    highlighted = isSelected,
                    onClick = {
                        haptics.bounce(0.8f, true)
                        onSelectAccentOverride(option.id)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(optionColor)
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(option.labelRes()),
                            fontFamily = HubotSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = WearTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = optionColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
