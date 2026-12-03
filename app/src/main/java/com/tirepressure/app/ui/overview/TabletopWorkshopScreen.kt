package com.tirepressure.app.ui.overview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tirepressure.app.R
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.domain.model.BikeOverviewData
import com.tirepressure.app.domain.model.PressureCalculationResult
import com.tirepressure.app.domain.model.SetupMultiSurfaceResult
import com.tirepressure.app.domain.model.SurfaceCondition
import com.tirepressure.app.ui.components.PillSelector
import com.tirepressure.app.ui.components.appGlossCardColors
import com.tirepressure.app.ui.theme.getCategoryColor
import com.tirepressure.app.ui.theme.pressureReading
import io.github.angelomarzocchi.lumen.GlossCard
import io.github.angelomarzocchi.lumen.rememberBounceHaptics

/**
 * Half-folded horizontal Tabletop "Workshop / Pump Stand" experience:
 * - Upper angled half: high-contrast, hands-free distance pressure readout across Front and Rear gauges.
 * - Hinge gap: explicit clear band aligned to [horizontalHinge] bounds so nothing is split across the fold crease.
 * - Lower flat deck: finger-friendly bike, setup, surface, and unit selectors plus quick actions.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun TabletopWorkshopScreen(
    state: OverviewUiState,
    horizontalHinge: HingeInfo?,
    onPressureUnitSelected: (PressureUnit) -> Unit,
    onCopyPressures: (BikeOverviewData, SetupMultiSurfaceResult) -> Unit,
    onEditSetup: (bikeId: String, setupId: String) -> Unit,
    onExitWorkshopMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bikes = state.bikesWithPressures
    if (bikes.isEmpty()) return

    val haptics = rememberBounceHaptics()
    val defaultBike = remember(bikes) {
        bikes.find { it.bike.isDefault } ?: bikes.first()
    }
    var selectedBikeId by rememberSaveable { mutableStateOf(defaultBike.bike.id) }
    val activeBikeOverview = remember(bikes, selectedBikeId, defaultBike) {
        bikes.find { it.bike.id == selectedBikeId } ?: defaultBike
    }
    val activeBike = activeBikeOverview.bike

    val defaultSetupResult = remember(activeBikeOverview) {
        activeBikeOverview.setupsWithPressures.find {
            it.setup.isEffectiveDefault(activeBike.setups)
        } ?: activeBikeOverview.setupsWithPressures.firstOrNull()
    }
    var selectedSetupId by rememberSaveable(activeBike.id) {
        mutableStateOf(defaultSetupResult?.setup?.id.orEmpty())
    }
    val activeSetupResult = remember(activeBikeOverview, selectedSetupId, defaultSetupResult) {
        activeBikeOverview.setupsWithPressures.find { it.setup.id == selectedSetupId }
            ?: defaultSetupResult
    } ?: return

    var selectedSurface by rememberSaveable { mutableStateOf(SurfaceCondition.DRY) }
    val activeSurfaceResult: PressureCalculationResult = when (selectedSurface) {
        SurfaceCondition.DRY -> activeSetupResult.dryResult
        SurfaceCondition.WET -> activeSetupResult.wetResult
        SurfaceCondition.SNOW -> activeSetupResult.snowResult
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val catColor = getCategoryColor(activeBike.category)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val density = LocalDensity.current
        val totalHeightDp = maxHeight
        val rawHingeTopDp = remember(horizontalHinge, density) {
            horizontalHinge?.let { with(density) { it.bounds.top.toDp() } }
        }
        val rawHingeHeightDp = remember(horizontalHinge, density) {
            horizontalHinge?.let { with(density) { it.bounds.height.toDp() } }
        }

        val hasValidHingeSplit = rawHingeTopDp != null &&
            rawHingeTopDp > totalHeightDp * 0.22f &&
            rawHingeTopDp < totalHeightDp * 0.78f

        val hingeGapDp = if (hasValidHingeSplit) {
            (rawHingeHeightDp ?: 12.dp).coerceIn(12.dp, 40.dp)
        } else {
            12.dp
        }
        val topHalfHeightDp = if (rawHingeTopDp != null &&
            rawHingeTopDp > totalHeightDp * 0.22f &&
            rawHingeTopDp < totalHeightDp * 0.78f
        ) {
            rawHingeTopDp
        } else {
            (totalHeightDp - hingeGapDp) * 0.50f
        }
        val bottomHalfHeightDp = (totalHeightDp - topHalfHeightDp - hingeGapDp).coerceAtLeast(160.dp)

        Column(modifier = Modifier.fillMaxSize()) {
            // UPPER HALF: Angled hands-free pump readout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topHalfHeightDp)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Build,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(id = R.string.workshop_mode_title),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Text(
                            text = activeBike.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = catColor.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, catColor.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = activeSetupResult.setup.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = catColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Giant Front & Rear pressure cards
                val cardColors = appGlossCardColors(
                    base = if (isDark) {
                        androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.surface, catColor, 0.12f)
                    } else {
                        androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.surface, catColor, 0.05f)
                    },
                    content = MaterialTheme.colorScheme.onSurface,
                    isDark = isDark
                )

                val effStyle = activeSetupResult.setup.getEffectiveRideStyle(activeBike.category)
                val fontScale = if (topHalfHeightDp < 320.dp) 38.sp else 48.sp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    WorkshopPressureGaugeCard(
                        axleTitle = stringResource(id = R.string.workshop_front_tire),
                        pressureValue = state.pressureUnit.format(activeSurfaceResult.front.pressureMbar),
                        unitSymbol = state.pressureUnit.symbol,
                        tireSummary = "${activeSetupResult.setup.frontWheel.diameter.getLabelForStyle(effStyle)} • ${activeSetupResult.setup.frontTire.formatWidthWithUnit(effStyle, "\"", " mm")}",
                        isWarning = activeSurfaceResult.front.isHooklessExceeded,
                        fontSizeSp = fontScale,
                        colors = cardColors,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )

                    WorkshopPressureGaugeCard(
                        axleTitle = stringResource(id = R.string.workshop_rear_tire),
                        pressureValue = state.pressureUnit.format(activeSurfaceResult.rear.pressureMbar),
                        unitSymbol = state.pressureUnit.symbol,
                        tireSummary = "${activeSetupResult.setup.rearWheel.diameter.getLabelForStyle(effStyle)} • ${activeSetupResult.setup.rearTire.formatWidthWithUnit(effStyle, "\"", " mm")}",
                        isWarning = activeSurfaceResult.rear.isHooklessExceeded,
                        fontSizeSp = fontScale,
                        colors = cardColors,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }

                if (activeSurfaceResult.hasHooklessWarning) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.workshop_hookless_warning),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // HINGE CREASE CLEARANCE BAND
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(hingeGapDp),
                contentAlignment = Alignment.Center
            ) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
            }

            // LOWER HALF: Flat control deck
            val deckScrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomHalfHeightDp)
                    .verticalScroll(deckScrollState)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Bike chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(bikes, key = { it.bike.id }) { bikeOverview ->
                        val selected = bikeOverview.bike.id == activeBike.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                haptics.press()
                                selectedBikeId = bikeOverview.bike.id
                            },
                            label = {
                                Text(
                                    text = bikeOverview.bike.name,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            leadingIcon = if (bikeOverview.bike.isDefault) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                        )
                    }
                }

                // Wheelset setup chips (shown even with 1 setup so the rider confirms active wheelset)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(activeBikeOverview.setupsWithPressures, key = { it.setup.id }) { setupResult ->
                        val selected = setupResult.setup.id == activeSetupResult.setup.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                haptics.press()
                                selectedSetupId = setupResult.setup.id
                            },
                            label = {
                                Text(
                                    text = setupResult.setup.name,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                        )
                    }
                }

                // Surface & Unit selectors
                val surfaceDry = "☀️ " + stringResource(R.string.overview_dry)
                val surfaceWet = "💧 " + stringResource(R.string.overview_wet)
                val surfaceMud = "🟤 " + stringResource(R.string.overview_snow)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillSelector(
                        items = SurfaceCondition.entries,
                        selectedItem = selectedSurface,
                        onItemSelected = {
                            haptics.press()
                            selectedSurface = it
                        },
                        labelProvider = { condition ->
                            when (condition) {
                                SurfaceCondition.DRY -> surfaceDry
                                SurfaceCondition.WET -> surfaceWet
                                SurfaceCondition.SNOW -> surfaceMud
                            }
                        },
                        modifier = Modifier.weight(1.4f)
                    )

                    PillSelector(
                        items = PressureUnit.entries,
                        selectedItem = state.pressureUnit,
                        onItemSelected = {
                            haptics.press()
                            onPressureUnitSelected(it)
                        },
                        labelProvider = { it.symbol },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Quick actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onCopyPressures(activeBikeOverview, activeSetupResult) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .pointerHoverIcon(PointerIcon.Hand)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.action_copy_pressures),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            haptics.press()
                            onEditSetup(activeBike.id, activeSetupResult.setup.id)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .pointerHoverIcon(PointerIcon.Hand)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.overview_edit_setup),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FilledTonalButton(
                        onClick = {
                            haptics.press()
                            onExitWorkshopMode()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(),
                        modifier = Modifier
                            .weight(1f)
                            .pointerHoverIcon(PointerIcon.Hand)
                    ) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.workshop_mode_standard_view),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkshopPressureGaugeCard(
    axleTitle: String,
    pressureValue: String,
    unitSymbol: String,
    tireSummary: String,
    isWarning: Boolean,
    fontSizeSp: androidx.compose.ui.unit.TextUnit,
    colors: io.github.angelomarzocchi.lumen.GlossCardColors,
    modifier: Modifier = Modifier
) {
    GlossCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = colors,
        tiltOnTouch = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = axleTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = pressureValue,
                    style = MaterialTheme.typography.pressureReading.copy(fontSize = fontSizeSp),
                    color = if (isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = unitSymbol,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Text(
                text = tireSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
