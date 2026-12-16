package com.tirepressure.wear.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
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
import com.tirepressure.wear.data.WatchBikeSnapshot
import com.tirepressure.wear.data.orderSetupsForPicker
import com.tirepressure.wear.data.resolveActiveSurface
import com.tirepressure.wear.ui.components.WearGlassSurface
import com.tirepressure.wear.ui.theme.HubotSans
import com.tirepressure.wear.ui.theme.Inter
import com.tirepressure.wear.ui.theme.WearTextPrimary
import com.tirepressure.wear.ui.theme.WearTextSecondary
import com.tirepressure.wear.ui.theme.categoryColor
import io.github.angelomarzocchi.lumen.rememberBounceHaptics

@Composable
fun SetupPickerScreen(
    bike: WatchBikeSnapshot,
    selectedSetupId: String?,
    unitSymbol: String,
    accentColor: Color,
    hasMultipleBikes: Boolean = false,
    onSwitchBikeClick: () -> Unit = {},
    onSetupSelected: (String) -> Unit
) {
    val listState = rememberScalingLazyListState()
    val focusRequester = remember { FocusRequester() }
    val haptics = rememberBounceHaptics()
    val orderedSetups = remember(bike.setups, selectedSetupId) {
        orderSetupsForPicker(bike.setups, selectedSetupId)
    }

    LaunchedEffect(Unit) {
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.wear_pick_setup_title),
                        fontFamily = HubotSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = accentColor,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    if (hasMultipleBikes) {
                        val catColor = categoryColor(bike.categoryName)
                        WearGlassSurface(
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 34.dp),
                            cornerRadius = 50.dp,
                            accentColor = accentColor,
                            highlighted = false,
                            onClick = {
                                haptics.bounce(0.75f, true)
                                onSwitchBikeClick()
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = WearTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = stringResource(R.string.wear_change_bike_cd),
                                    tint = accentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = bike.name,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            color = WearTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            items(orderedSetups, key = { it.id }) { setup ->
                val isSelected = setup.id == selectedSetupId
                val drySurface = resolveActiveSurface(setup, "DRY")

                WearGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    accentColor = accentColor,
                    highlighted = isSelected,
                    onClick = {
                        haptics.bounce(0.8f, true)
                        onSetupSelected(setup.id)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = setup.name,
                                fontFamily = HubotSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = WearTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (setup.isDefault) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        if (drySurface != null) {
                            Text(
                                text = "${setup.frontTireLabel}/${setup.rearTireLabel} · ${drySurface.frontFormatted}/${drySurface.rearFormatted} $unitSymbol",
                                fontFamily = Inter,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp,
                                color = WearTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
