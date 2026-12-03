package com.tirepressure.app.ui.overview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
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
import com.tirepressure.app.domain.model.RimType
import com.tirepressure.app.domain.model.SetupMultiSurfaceResult
import com.tirepressure.app.domain.model.SurfaceCondition
import com.tirepressure.app.ui.components.LightMenuPopup
import com.tirepressure.app.ui.components.LocalGlassBackdrop
import com.tirepressure.app.ui.components.LocalScreenGlassBackdrop
import com.tirepressure.app.ui.components.PillSelector
import com.tirepressure.app.ui.components.WarningCard
import com.tirepressure.app.ui.components.appGlassMaterial
import com.tirepressure.app.ui.components.appLumenActionColors
import com.tirepressure.app.ui.theme.getCategoryColor
import com.tirepressure.app.ui.theme.getRideStyleColor
import com.tirepressure.app.ui.theme.pressureReading
import io.github.angelomarzocchi.glass.GlassSurface
import io.github.angelomarzocchi.glass.glassBackdrop
import io.github.angelomarzocchi.glass.glassLampFollowsFinger
import io.github.angelomarzocchi.glass.rememberGlassBackdrop
import io.github.angelomarzocchi.glass.rememberGlassLamp
import io.github.angelomarzocchi.lumen.GlossCard
import io.github.angelomarzocchi.lumen.GlossCardColors
import io.github.angelomarzocchi.lumen.LightAction
import io.github.angelomarzocchi.lumen.LightActions
import io.github.angelomarzocchi.lumen.LightMenuEntry
import io.github.angelomarzocchi.lumen.LightMenuHeader
import io.github.angelomarzocchi.lumen.LightMenuItem
import io.github.angelomarzocchi.lumen.LumenDefaults
import io.github.angelomarzocchi.lumen.rememberBounceHaptics

internal fun workshopAccentReadableContentColor(accentColor: Color): Color {
    return if (accentColor.luminance() > 0.28f) Color.Black else Color.White
}

internal fun computeWorkshopPressureFontSizeSp(
    cardInnerWidthDp: Float,
    cardInnerHeightDp: Float,
    pressureText: String
): Float {
    val effectiveChars = pressureText.sumOf { ch ->
        if (ch == '.' || ch == ',') 0.42 else 0.70
    }.toFloat().coerceAtLeast(2.2f)
    val maxByWidth = ((cardInnerWidthDp - 12f).coerceAtLeast(80f)) / effectiveChars
    val maxByHeight = cardInnerHeightDp * 0.46f
    return minOf(maxByWidth, maxByHeight).coerceIn(40f, 118f)
}

/**
 * Tabletop & On-Demand "Workshop / Pump Stand" experience for foldables, tablets, and desktops:
 * - Upper half: high-contrast, distance-readable Front and Rear accent [GlossCard] gauges with
 *   pure White or Black readout values and the pressure unit on its own line below.
 * - Hinge gap: explicit clear band aligned to [horizontalHinge] bounds on half-folded devices.
 * - Lower deck (Option A3): all-in-one Bike, Setup (disabled if no bike selected), and Unit
 *   dropdown row paired with a full-width Surface Condition [PillSelector].
 * - Floating bottom navigation island powered by Compose Glass [rememberGlassIsland] + Lumen [LightActions].
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun TabletopWorkshopScreen(
    state: OverviewUiState,
    horizontalHinge: HingeInfo?,
    initialBikeId: String? = null,
    initialSetupId: String? = null,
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
    val resolvedInitialBikeId = remember(bikes, initialBikeId, defaultBike) {
        initialBikeId?.takeIf { id -> bikes.any { it.bike.id == id } } ?: defaultBike.bike.id
    }
    var selectedBikeId by rememberSaveable(initialBikeId) {
        mutableStateOf<String?>(resolvedInitialBikeId)
    }
    val activeBikeOverview = remember(bikes, selectedBikeId) {
        selectedBikeId?.let { id -> bikes.find { it.bike.id == id } }
    }
    val activeBike = activeBikeOverview?.bike
    val isBikeSelected = activeBikeOverview != null
    val setupsList = activeBikeOverview?.setupsWithPressures.orEmpty()

    val defaultSetupResult = remember(activeBikeOverview) {
        activeBikeOverview?.let { bikeOv ->
            bikeOv.setupsWithPressures.find {
                it.setup.isEffectiveDefault(bikeOv.bike.setups)
            } ?: bikeOv.setupsWithPressures.firstOrNull()
        }
    }
    val resolvedInitialSetupId = remember(activeBikeOverview, initialSetupId, defaultSetupResult) {
        if (activeBikeOverview != null && activeBikeOverview.bike.id == initialBikeId) {
            initialSetupId?.takeIf { sid -> activeBikeOverview.setupsWithPressures.any { it.setup.id == sid } }
                ?: defaultSetupResult?.setup?.id
        } else {
            defaultSetupResult?.setup?.id
        }
    }
    var selectedSetupId by rememberSaveable(selectedBikeId, initialSetupId) {
        mutableStateOf<String?>(resolvedInitialSetupId)
    }
    val activeSetupResult = remember(activeBikeOverview, selectedSetupId) {
        selectedSetupId?.let { sid ->
            activeBikeOverview?.setupsWithPressures?.find { it.setup.id == sid }
        }
    }

    var selectedSurface by rememberSaveable { mutableStateOf(SurfaceCondition.DRY) }
    val activeSurfaceResult: PressureCalculationResult? = activeSetupResult?.let { setupRes ->
        when (selectedSurface) {
            SurfaceCondition.DRY -> setupRes.dryResult
            SurfaceCondition.WET -> setupRes.wetResult
            SurfaceCondition.SNOW -> setupRes.snowResult
        }
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val catColor = activeBike?.let { getCategoryColor(it.category) } ?: MaterialTheme.colorScheme.primary
    val effStyle = if (activeBike != null && activeSetupResult != null) {
        activeSetupResult.setup.getEffectiveRideStyle(activeBike.category)
    } else {
        null
    }
    val styleColor = if (activeBike != null && effStyle != null) {
        getRideStyleColor(effStyle, activeBike.category)
    } else {
        catColor
    }

    val parentGlassBackdrop = LocalGlassBackdrop.current
    val localGlassBackdrop = rememberGlassBackdrop()
    val effectiveGlassBackdrop = parentGlassBackdrop ?: localGlassBackdrop

    CompositionLocalProvider(
        LocalGlassBackdrop provides effectiveGlassBackdrop,
        LocalScreenGlassBackdrop provides localGlassBackdrop
    ) {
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
            val topHalfHeightDp = if (hasValidHingeSplit && rawHingeTopDp != null) {
                rawHingeTopDp
            } else {
                (totalHeightDp - hingeGapDp) * 0.52f
            }
            val bottomHalfHeightDp = (totalHeightDp - topHalfHeightDp - hingeGapDp).coerceAtLeast(160.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .glassBackdrop(localGlassBackdrop)
                    .background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // UPPER HALF: Distance-readable pump readout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(topHalfHeightDp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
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

                            if (activeBike != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (activeBike.isDefault) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = stringResource(id = R.string.overview_badge_favorite),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = activeBike.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = catColor.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, catColor.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = stringResource(id = activeBike.category.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = catColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (activeBike != null && activeSetupResult != null && effStyle != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = styleColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, styleColor.copy(alpha = 0.40f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (activeSetupResult.setup.isEffectiveDefault(activeBike.setups)) {
                                                Icons.Default.Star
                                            } else {
                                                Icons.Default.DonutLarge
                                            },
                                            contentDescription = null,
                                            tint = styleColor,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "${activeSetupResult.setup.name} • ${stringResource(id = effStyle.labelRes)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = styleColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // Giant accent-colored Front & Rear pressure cards
                        val primaryColor = MaterialTheme.colorScheme.primary
                        val readableContentColor = workshopAccentReadableContentColor(primaryColor)
                        val accentCardColors = GlossCardColors(
                            top = lerp(primaryColor, Color.White, if (isDark) 0.06f else 0.10f),
                            middle = primaryColor,
                            bottom = lerp(primaryColor, Color.Black, if (isDark) 0.14f else 0.10f),
                            slab = Color.White.copy(alpha = if (isDark) 0.32f else 0.48f),
                            content = readableContentColor,
                            shadow = primaryColor.copy(alpha = if (isDark) 0.45f else 0.25f),
                            contactShadow = Color.Black.copy(alpha = if (isDark) 0.30f else 0.15f)
                        )

                        val frontRimBadge = activeSetupResult?.let { setupRes ->
                            when (setupRes.setup.frontWheel.rimType) {
                                RimType.TUBELESS_STRAIGHT_SIDE,
                                RimType.TUBELESS_CROCHET,
                                RimType.WIDE_AERO_HOOKLESS -> " • ${stringResource(R.string.rim_tubeless_badge)}"
                                RimType.TUBULAR -> " • ${stringResource(R.string.rim_tubular)}"
                                RimType.TUBES -> " • ${stringResource(R.string.rim_tubes_short)}"
                            }
                        }.orEmpty()
                        val rearRimBadge = activeSetupResult?.let { setupRes ->
                            when (setupRes.setup.rearWheel.rimType) {
                                RimType.TUBELESS_STRAIGHT_SIDE,
                                RimType.TUBELESS_CROCHET,
                                RimType.WIDE_AERO_HOOKLESS -> " • ${stringResource(R.string.rim_tubeless_badge)}"
                                RimType.TUBULAR -> " • ${stringResource(R.string.rim_tubular)}"
                                RimType.TUBES -> " • ${stringResource(R.string.rim_tubes_short)}"
                            }
                        }.orEmpty()

                        val frontTireSummary = if (activeSetupResult != null && effStyle != null) {
                            "${activeSetupResult.setup.frontWheel.diameter.getLabelForStyle(effStyle)} • ${activeSetupResult.setup.frontTire.formatWidthWithUnit(effStyle, "\"", " mm")}$frontRimBadge"
                        } else {
                            ""
                        }
                        val rearTireSummary = if (activeSetupResult != null && effStyle != null) {
                            "${activeSetupResult.setup.rearWheel.diameter.getLabelForStyle(effStyle)} • ${activeSetupResult.setup.rearTire.formatWidthWithUnit(effStyle, "\"", " mm")}$rearRimBadge"
                        } else {
                            ""
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            WorkshopPressureGaugeCard(
                                axleTitle = stringResource(id = R.string.workshop_front_tire),
                                pressureValue = activeSurfaceResult?.let { state.pressureUnit.format(it.front.pressureMbar) } ?: "—",
                                unitSymbol = state.pressureUnit.symbol,
                                tireSummary = frontTireSummary,
                                isWarning = activeSurfaceResult?.front?.isHooklessExceeded == true,
                                readableContentColor = readableContentColor,
                                isDark = isDark,
                                colors = accentCardColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )

                            WorkshopPressureGaugeCard(
                                axleTitle = stringResource(id = R.string.workshop_rear_tire),
                                pressureValue = activeSurfaceResult?.let { state.pressureUnit.format(it.rear.pressureMbar) } ?: "—",
                                unitSymbol = state.pressureUnit.symbol,
                                tireSummary = rearTireSummary,
                                isWarning = activeSurfaceResult?.rear?.isHooklessExceeded == true,
                                readableContentColor = readableContentColor,
                                isDark = isDark,
                                colors = accentCardColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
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

                // LOWER HALF (Option A3): Bike / Setup / Unit Dropdowns + Full-Width Surface Bar
                val deckScrollState = rememberScrollState()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bottomHalfHeightDp)
                        .navigationBarsPadding()
                        .padding(bottom = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .fillMaxWidth()
                            .verticalScroll(deckScrollState)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (activeSurfaceResult?.hasHooklessWarning == true) {
                            WarningCard(
                                message = stringResource(id = R.string.workshop_hookless_warning)
                            )
                        }

                        // Row 1: All-in-one Dropdown Row (Bike | Setup [disabled if no bike selected] | Unit)
                        val starPainter = rememberVectorPainter(Icons.Default.Star)
                        val donutPainter = rememberVectorPainter(Icons.Default.DonutLarge)
                        val bikeHeaderLabel = stringResource(id = R.string.workshop_select_bike)
                        val setupHeaderLabel = stringResource(id = R.string.workshop_select_setup)
                        val unitHeaderLabel = stringResource(id = R.string.workshop_select_unit)

                        val bikeEntries = remember(bikes, activeBike?.id, bikeHeaderLabel, starPainter) {
                            buildList<LightMenuEntry> {
                                add(LightMenuHeader(title = bikeHeaderLabel))
                                bikes.forEach { bikeOverview ->
                                    add(
                                        LightMenuItem(
                                            label = bikeOverview.bike.name,
                                            checked = bikeOverview.bike.id == activeBike?.id,
                                            icon = if (bikeOverview.bike.isDefault) starPainter else null,
                                            onClick = {
                                                haptics.press()
                                                selectedBikeId = bikeOverview.bike.id
                                            }
                                        )
                                    )
                                }
                            }
                        }

                        val setupEnabled = isBikeSelected && setupsList.isNotEmpty()
                        val setupEntries = remember(setupsList, activeSetupResult?.setup?.id, activeBike?.setups, setupHeaderLabel, starPainter, donutPainter) {
                            buildList<LightMenuEntry> {
                                add(LightMenuHeader(title = setupHeaderLabel))
                                val bikeSetups = activeBike?.setups.orEmpty()
                                setupsList.forEach { setupResult ->
                                    val isDef = setupResult.setup.isEffectiveDefault(bikeSetups)
                                    add(
                                        LightMenuItem(
                                            label = setupResult.setup.name,
                                            checked = setupResult.setup.id == activeSetupResult?.setup?.id,
                                            icon = if (isDef) starPainter else donutPainter,
                                            onClick = {
                                                haptics.press()
                                                selectedSetupId = setupResult.setup.id
                                            }
                                        )
                                    )
                                }
                            }
                        }

                        val unitEntries = remember(state.pressureUnit, unitHeaderLabel) {
                            buildList<LightMenuEntry> {
                                add(LightMenuHeader(title = unitHeaderLabel))
                                PressureUnit.entries.forEach { unit ->
                                    add(
                                        LightMenuItem(
                                            label = unit.symbol,
                                            checked = unit == state.pressureUnit,
                                            onClick = {
                                                haptics.press()
                                                onPressureUnitSelected(unit)
                                            }
                                        )
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WorkshopDropdownSelector(
                                label = bikeHeaderLabel,
                                value = activeBike?.name ?: stringResource(id = R.string.workshop_no_bike_selected),
                                leadingIcon = if (activeBike?.isDefault == true) Icons.Default.Star else null,
                                enabled = bikes.isNotEmpty(),
                                entries = bikeEntries,
                                modifier = Modifier.weight(1.25f)
                            )

                            WorkshopDropdownSelector(
                                label = setupHeaderLabel,
                                value = if (setupEnabled) {
                                    activeSetupResult?.setup?.name ?: stringResource(id = R.string.workshop_no_setup_selected)
                                } else {
                                    stringResource(id = R.string.workshop_no_setup_selected)
                                },
                                leadingIcon = if (setupEnabled && activeSetupResult != null) {
                                    if (activeBike != null && activeSetupResult.setup.isEffectiveDefault(activeBike.setups)) {
                                        Icons.Default.Star
                                    } else {
                                        Icons.Default.DonutLarge
                                    }
                                } else {
                                    null
                                },
                                enabled = setupEnabled,
                                entries = setupEntries,
                                modifier = Modifier.weight(1.25f)
                            )

                            WorkshopDropdownSelector(
                                label = unitHeaderLabel,
                                value = state.pressureUnit.symbol,
                                leadingIcon = null,
                                enabled = true,
                                entries = unitEntries,
                                modifier = Modifier.weight(0.75f)
                            )
                        }

                        // Row 2: Full-width Surface Condition selector
                        val surfaceDry = "☀️ " + stringResource(R.string.overview_dry)
                        val surfaceWet = "💧 " + stringResource(R.string.overview_wet)
                        val surfaceMud = "🟤 " + stringResource(R.string.overview_snow)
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
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Floating Liquid Glass 2.0 + Lumen Bottom Navigation Island
            val copyPainter = rememberVectorPainter(Icons.Default.ContentCopy)
            val editPainter = rememberVectorPainter(Icons.Default.Edit)
            val exitPainter = rememberVectorPainter(Icons.Default.FullscreenExit)
            val copyLabel = stringResource(id = R.string.action_copy_pressures)
            val editLabel = stringResource(id = R.string.overview_edit_setup)
            val exitLabel = stringResource(id = R.string.workshop_mode_standard_view)

            val workshopActions = remember(
                copyPainter,
                editPainter,
                exitPainter,
                copyLabel,
                editLabel,
                exitLabel,
                activeBikeOverview,
                activeBike,
                activeSetupResult,
                onCopyPressures,
                onEditSetup,
                onExitWorkshopMode
            ) {
                listOf(
                    LightAction(
                        label = copyLabel,
                        icon = copyPainter,
                        onClick = {
                            val bikeOv = activeBikeOverview
                            val setupRes = activeSetupResult
                            if (bikeOv != null && setupRes != null) {
                                onCopyPressures(bikeOv, setupRes)
                            }
                        }
                    ),
                    LightAction(
                        label = editLabel,
                        icon = editPainter,
                        onClick = {
                            val bike = activeBike
                            val setupRes = activeSetupResult
                            if (bike != null && setupRes != null) {
                                onEditSetup(bike.id, setupRes.setup.id)
                            }
                        }
                    ),
                    LightAction(
                        label = exitLabel,
                        icon = exitPainter,
                        onClick = onExitWorkshopMode
                    )
                )
            }

            val bottomBarLamp = rememberGlassLamp()
            val baseActionColors = appLumenActionColors()
            val glassActionColors = LumenDefaults.colors(
                island = Color.Transparent,
                plate = baseActionColors.plate,
                onPlate = baseActionColors.onPlate,
                content = baseActionColors.content,
                lit = baseActionColors.lit
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
            ) {
                if (isDark) {
                    GlassSurface(
                        backdrop = localGlassBackdrop,
                        material = appGlassMaterial(isDark = true, finish = 0.38f),
                        cornerRadius = 31.dp,
                        lamp = bottomBarLamp,
                        dark = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .glassLampFollowsFinger(bottomBarLamp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LightActions(
                                actions = workshopActions,
                                colors = glassActionColors,
                                markSize = 20.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                haptics = true
                            )
                        }
                    }
                } else {
                    val lightIslandColors = LumenDefaults.colors(
                        island = Color.White,
                        plate = lerp(Color.White, MaterialTheme.colorScheme.primary, 0.12f),
                        onPlate = MaterialTheme.colorScheme.onSurface,
                        content = MaterialTheme.colorScheme.onSurface,
                        lit = MaterialTheme.colorScheme.primary
                    )
                    LightActions(
                        actions = workshopActions,
                        colors = lightIslandColors,
                        markSize = 20.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp),
                        haptics = true
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkshopDropdownSelector(
    label: String,
    value: String,
    leadingIcon: ImageVector?,
    enabled: Boolean,
    entries: List<LightMenuEntry>,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var anchorWidthPx by remember { mutableIntStateOf(0) }

    Box(modifier = modifier) {
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.45f)
                .onSizeChanged { anchorWidthPx = it.width }
                .clip(RoundedCornerShape(14.dp))
                .then(
                    if (enabled) {
                        Modifier
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable { expanded = true }
                    } else {
                        Modifier
                    }
                ),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f)
            ),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = if (enabled) 0.40f else 0.20f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (leadingIcon != null) {
                            Icon(
                                imageVector = leadingIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline
                )
            }
        }

        LightMenuPopup(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
            entries = entries,
            anchorWidthPx = anchorWidthPx,
            minWidth = 140.dp
        )
    }
}

@Composable
private fun WorkshopPressureGaugeCard(
    axleTitle: String,
    pressureValue: String,
    unitSymbol: String,
    tireSummary: String,
    isWarning: Boolean,
    readableContentColor: Color,
    isDark: Boolean,
    colors: GlossCardColors,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(22.dp)
    GlossCard(
        modifier = modifier.border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.38f else 0.55f),
                    Color.White.copy(alpha = if (isDark) 0.14f else 0.18f),
                    Color.Transparent
                )
            ),
            shape = cardShape
        ),
        shape = cardShape,
        colors = colors,
        tiltOnTouch = true
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            val dynamicFontSizeSp = computeWorkshopPressureFontSizeSp(
                cardInnerWidthDp = maxWidth.value,
                cardInnerHeightDp = maxHeight.value,
                pressureText = pressureValue
            )
            val titleFontSizeSp = (maxHeight.value * 0.105f).coerceIn(18f, 26f)
            val unitFontSizeSp = (dynamicFontSizeSp * 0.28f).coerceIn(18f, 30f)
            val summaryFontSizeSp = (maxHeight.value * 0.060f).coerceIn(12f, 16f)

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isWarning) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = stringResource(id = R.string.workshop_hookless_warning),
                            tint = readableContentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = axleTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = titleFontSizeSp.sp,
                            letterSpacing = 1.sp
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = readableContentColor.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = pressureValue,
                        style = MaterialTheme.typography.pressureReading.copy(
                            fontSize = dynamicFontSizeSp.sp,
                            lineHeight = (dynamicFontSizeSp * 1.02f).sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = readableContentColor,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = unitSymbol,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = unitFontSizeSp.sp,
                            lineHeight = (unitFontSizeSp * 1.08f).sp
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = readableContentColor.copy(alpha = 0.86f),
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Text(
                    text = tireSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = summaryFontSizeSp.sp),
                    color = readableContentColor.copy(alpha = 0.86f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
