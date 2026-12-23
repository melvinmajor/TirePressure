package com.tirepressure.app.ui.overview

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.draw.blur
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tirepressure.app.R
import com.tirepressure.app.core.AppVersion
import com.tirepressure.app.launchInAdjacentWindow
import com.tirepressure.app.ui.components.AppTooltipBox
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.domain.model.*
import com.tirepressure.app.core.model.MassUnit
import com.tirepressure.app.core.util.UnitConverter
import io.github.angelomarzocchi.glass.GlassSurface
import io.github.angelomarzocchi.glass.glassBackdrop
import io.github.angelomarzocchi.glass.glassLampFollowsFinger
import io.github.angelomarzocchi.glass.rememberGlassBackdrop
import io.github.angelomarzocchi.glass.rememberGlassLamp
import io.github.angelomarzocchi.glass.rememberTiltKeyLight
import io.github.angelomarzocchi.lumen.GlossCard


import io.github.angelomarzocchi.lumen.LightTab
import io.github.angelomarzocchi.lumen.LightTabIcons
import io.github.angelomarzocchi.lumen.LightTabs
import io.github.angelomarzocchi.lumen.rememberBounceHaptics
import com.tirepressure.app.ui.components.LocalGlassBackdrop
import com.tirepressure.app.ui.components.LocalScreenGlassBackdrop
import com.tirepressure.app.ui.components.appGlassMaterial
import com.tirepressure.app.ui.components.AddSetupDialog
import com.tirepressure.app.ui.components.BikeCardCategoryHeader
import com.tirepressure.app.ui.components.EditBikeDialog
import com.tirepressure.app.ui.components.GlassAlertDialog
import com.tirepressure.app.ui.components.GlassCard
import com.tirepressure.app.ui.components.LightMenuIconButton
import com.tirepressure.app.ui.components.LightMenuOverlayHost
import com.tirepressure.app.ui.components.WhatsNewBanner
import com.tirepressure.app.ui.components.WhatsNewDialog
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import io.github.angelomarzocchi.lumen.LightMenuDivider
import io.github.angelomarzocchi.lumen.LightMenuEntry
import io.github.angelomarzocchi.lumen.LightMenuHeader
import io.github.angelomarzocchi.lumen.LightMenuItem
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import com.tirepressure.app.ui.components.PillSelector
import com.tirepressure.app.ui.components.ScrollTopFade
import com.tirepressure.app.ui.components.ScrollBottomFade
import com.tirepressure.app.ui.components.appGlossCardColors
import com.tirepressure.app.ui.components.lockScrollOnActiveCardTilt
import com.tirepressure.app.ui.components.appLumenColors
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import com.tirepressure.app.ui.theme.ElectricLime
import com.tirepressure.app.ui.theme.ElectricLimeContainerDark
import com.tirepressure.app.ui.theme.getCategoryColor
import com.tirepressure.app.ui.theme.getRideStyleColor
import com.tirepressure.app.ui.theme.pressureReading

internal fun formatSetupPressuresShareText(
    context: Context,
    bikeOverview: BikeOverviewData,
    setupResult: SetupMultiSurfaceResult,
    pressureUnit: PressureUnit,
    showWetSurface: Boolean,
    showSnowSurface: Boolean
): String = buildString {
    val dryLabel = context.getString(R.string.overview_dry)
    val wetLabel = context.getString(R.string.overview_wet)
    val snowLabel = context.getString(R.string.overview_snow)
    val frontAbbr = context.getString(R.string.widget_front_abbr)
    val rearAbbr = context.getString(R.string.widget_rear_abbr)
    val effStyle = setupResult.setup.getEffectiveRideStyle(bikeOverview.bike.category)
    val catName = context.getString(bikeOverview.bike.category.labelRes)
    val styleName = context.getString(effStyle.labelRes)
    appendLine("🚴‍♂️ ${bikeOverview.bike.name} ($catName) - ${setupResult.setup.name} [$styleName]")
    appendLine("☀️ $dryLabel : $frontAbbr ${pressureUnit.format(setupResult.dryResult.front.pressureMbar)} / $rearAbbr ${pressureUnit.format(setupResult.dryResult.rear.pressureMbar)} ${pressureUnit.symbol}")
    if (showWetSurface) {
        appendLine("💧 $wetLabel : $frontAbbr ${pressureUnit.format(setupResult.wetResult.front.pressureMbar)} / $rearAbbr ${pressureUnit.format(setupResult.wetResult.rear.pressureMbar)} ${pressureUnit.symbol}")
    }
    if (showSnowSurface) {
        appendLine("🟤 $snowLabel : $frontAbbr ${pressureUnit.format(setupResult.snowResult.front.pressureMbar)} / $rearAbbr ${pressureUnit.format(setupResult.snowResult.rear.pressureMbar)} ${pressureUnit.symbol}")
    }
    if (setupResult.dryResult.hasHooklessWarning) {
        val thresholdBar = setupResult.dryResult.activeHooklessMaxThresholdBar
        if (thresholdBar != null) {
            val formattedCap = "${pressureUnit.format(thresholdBar * 1000.0)} ${pressureUnit.symbol}"
            appendLine("⚠️ ${context.getString(R.string.warning_hookless_capped_detail, formattedCap)}")
        } else {
            appendLine(context.getString(R.string.warning_badge_hookless))
        }
    }
    if (setupResult.dryResult.hasCompatibilityWarning) {
        appendLine("⚠️ ${context.getString(R.string.workshop_compat_warning)}")
    }
    if (setupResult.dryResult.hasSidewallMaxWarning) {
        val maxBar = setupResult.dryResult.activeSidewallMaxThresholdBar
        if (maxBar != null) {
            val formattedMax = "${pressureUnit.format(maxBar * 1000.0)} ${pressureUnit.symbol}"
            appendLine("⚠️ ${context.getString(R.string.warning_sidewall_max_capped, formattedMax)}")
        }
    }
    if (setupResult.dryResult.hasSidewallMinWarning) {
        val minBar = setupResult.dryResult.activeSidewallMinThresholdBar
        if (minBar != null) {
            val formattedMin = "${pressureUnit.format(minBar * 1000.0)} ${pressureUnit.symbol}"
            appendLine("⚠️ ${context.getString(R.string.warning_sidewall_min_raised, formattedMin)}")
        }
    }
}.trimEnd()

internal fun copySetupPressuresToClipboard(
    context: Context,
    bikeOverview: BikeOverviewData,
    setupResult: SetupMultiSurfaceResult,
    pressureUnit: PressureUnit,
    showWetSurface: Boolean,
    showSnowSurface: Boolean,
    haptics: io.github.angelomarzocchi.lumen.BounceHaptics
) {
    val textToCopy = formatSetupPressuresShareText(
        context = context,
        bikeOverview = bikeOverview,
        setupResult = setupResult,
        pressureUnit = pressureUnit,
        showWetSurface = showWetSurface,
        showSnowSurface = showSnowSurface
    )
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.app_name), textToCopy))
    haptics.bounce(1f, true)
    Toast.makeText(context, context.getString(R.string.overview_toast_copied), Toast.LENGTH_SHORT).show()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun OverviewScreen(
    viewModel: OverviewViewModel,
    isDualPane: Boolean = false,
    supportsWorkshopMode: Boolean = false,
    focusedBikeEvent: Pair<Long, String>? = null,
    forcedViewModeEvent: Pair<Long, Boolean>? = null,
    onOpenWorkshopMode: (String?, String?) -> Unit = { _, _ -> },
    onNavigateToAddBike: () -> Unit,
    onNavigateToEditBike: (String, String?) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAppInfo: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var userSelectedSimplified by rememberSaveable { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(forcedViewModeEvent?.first) {
        forcedViewModeEvent?.let { (_, simplified) ->
            userSelectedSimplified = simplified
        }
    }
    var highlightedBikeId by remember { mutableStateOf<String?>(null) }
    val isSimplifiedView = userSelectedSimplified ?: state.defaultOverviewCompact
    val showWorkshopTab = supportsWorkshopMode && state.bikesWithPressures.isNotEmpty()

    val parentGlassBackdrop = LocalGlassBackdrop.current
    val isPopupActive = state.bikeToDelete != null ||
        state.setupToDelete != null ||
        state.editingBikeDraft != null ||
        state.addSetupDraft != null ||
        state.showWhatsNewDialog
    val blurRadius by animateDpAsState(
        targetValue = if (isPopupActive && parentGlassBackdrop == null) 14.dp else 0.dp,
        animationSpec = tween(250),
        label = "OverviewDialogBlur"
    )

    val localGlassBackdrop = rememberGlassBackdrop()
    val effectiveGlassBackdrop = parentGlassBackdrop ?: localGlassBackdrop
    val tilt = rememberTiltKeyLight()
    val haptics = rememberBounceHaptics()

    CompositionLocalProvider(
        LocalGlassBackdrop provides effectiveGlassBackdrop,
        LocalScreenGlassBackdrop provides localGlassBackdrop
    ) {
        LightMenuOverlayHost {
            Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .glassBackdrop(localGlassBackdrop)
                    .background(MaterialTheme.colorScheme.background)
                    .blur(blurRadius),
                topBar = {
                    TopAppBar(
                        title = {
                            AppTooltipBox(
                                tooltip = stringResource(id = R.string.app_info_title),
                                showAbove = false
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .clickable { onNavigateToAppInfo() }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                                    val tireColor = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = tireColor)) {
                                                append("Tire")
                                            }
                                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                                append("Pressure")
                                            }
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.semantics { heading() }
                                    )
                                }
                            }
                        },
                        actions = {
                            // Reserve horizontal space for the floating top-right action buttons
                            Spacer(modifier = Modifier.width(if (showWorkshopTab) 190.dp else 150.dp))
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            scrolledContainerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val columnsCount = if (!isDualPane && (maxWidth > maxHeight || maxWidth >= 600.dp)) 2 else 1
            val horizontalPadding = 14.dp
            val spacing = 12.dp

            val copySuffix = stringResource(id = R.string.overview_duplicate_suffix)
            val supportsMultiWindow = LocalConfiguration.current.smallestScreenWidthDp >= 600
            val copyPressuresAction: (BikeOverviewData, SetupMultiSurfaceResult) -> Unit = { bikeOverview, setupResult ->
                copySetupPressuresToClipboard(
                    context = context,
                    bikeOverview = bikeOverview,
                    setupResult = setupResult,
                    pressureUnit = state.pressureUnit,
                    showWetSurface = state.showWetSurface,
                    showSnowSurface = state.showSnowSurface,
                    haptics = haptics
                )
            }

            var isCardTiltActive by remember { mutableStateOf(false) }

            @Composable
            fun RenderBikeCard(bikeOverview: BikeOverviewData) {
                AnimatedContent(
                    targetState = isSimplifiedView,
                    transitionSpec = {
                        if (targetState) {
                            (slideInHorizontally(
                                initialOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                            ) + fadeIn(tween(250)) togetherWith
                            slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                            ) + fadeOut(tween(200))) using SizeTransform(clip = false)
                        } else {
                            (slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.End,
                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                            ) + fadeIn(tween(250)) togetherWith
                            slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.End,
                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                            ) + fadeOut(tween(200))) using SizeTransform(clip = false)
                        }
                    },
                    label = "ViewModeCardTransition"
                ) { simplified ->
                    val defaultPrefix = stringResource(id = R.string.setup_default_prefix)
                    val openInNewWindowHandler: ((String?) -> Unit)? = if (supportsMultiWindow) {
                        { setupId -> context.launchInAdjacentWindow(bikeId = bikeOverview.bike.id, setupId = setupId) }
                    } else {
                        null
                    }
                    val openInWorkshopHandler: ((String?) -> Unit)? = if (supportsWorkshopMode) {
                        { setupId -> onOpenWorkshopMode(bikeOverview.bike.id, setupId) }
                    } else {
                        null
                    }
                    if (simplified) {
                        BikeOverviewCardSimplified(
                            bikeOverview = bikeOverview,
                            massUnit = state.massUnit,
                            pressureUnit = state.pressureUnit,
                            showWetSurface = state.showWetSurface,
                            showSnowSurface = state.showSnowSurface,
                            isHighlighted = highlightedBikeId == bikeOverview.bike.id,
                            onEditBike = { setupId -> onNavigateToEditBike(bikeOverview.bike.id, setupId) },
                            onEditBikeInfo = { viewModel.startEditBikeInfo(bikeOverview.bike, state.massUnit) },
                            onToggleFavorite = {
                                haptics.bounce(0.8f, true)
                                viewModel.toggleFavoriteBike(bikeOverview.bike)
                            },
                            onDuplicateBike = { viewModel.duplicateBike(bikeOverview.bike, copySuffix) },
                            onDeleteBike = { viewModel.requestDeleteBike(bikeOverview.bike) },
                            onAddSetup = { viewModel.startAddSetup(bikeOverview.bike, defaultPrefix) },
                            onSetDefaultSetup = { setup -> viewModel.setDefaultSetup(bikeOverview.bike, setup.id) },
                            onDuplicateSetup = { setup -> viewModel.duplicateSetup(bikeOverview.bike, setup, copySuffix) },
                            onDeleteSetup = { setup -> viewModel.requestDeleteSetup(bikeOverview.bike, setup) },
                            onCopyPressures = { setupResult -> copyPressuresAction(bikeOverview, setupResult) },
                            onOpenInWorkshopMode = openInWorkshopHandler,
                            onOpenInNewWindow = openInNewWindowHandler,
                            onCardTiltActiveChanged = { isCardTiltActive = it }
                        )
                    } else {
                        BikeOverviewCard(
                            bikeOverview = bikeOverview,
                            massUnit = state.massUnit,
                            pressureUnit = state.pressureUnit,
                            showWetSurface = state.showWetSurface,
                            showSnowSurface = state.showSnowSurface,
                            isHighlighted = highlightedBikeId == bikeOverview.bike.id,
                            onEditBike = { setupId -> onNavigateToEditBike(bikeOverview.bike.id, setupId) },
                            onEditBikeInfo = { viewModel.startEditBikeInfo(bikeOverview.bike, state.massUnit) },
                            onToggleFavorite = {
                                haptics.bounce(0.8f, true)
                                viewModel.toggleFavoriteBike(bikeOverview.bike)
                            },
                            onDuplicateBike = { viewModel.duplicateBike(bikeOverview.bike, copySuffix) },
                            onDeleteBike = { viewModel.requestDeleteBike(bikeOverview.bike) },
                            onAddSetup = { viewModel.startAddSetup(bikeOverview.bike, defaultPrefix) },
                            onSetDefaultSetup = { setup -> viewModel.setDefaultSetup(bikeOverview.bike, setup.id) },
                            onDuplicateSetup = { setup -> viewModel.duplicateSetup(bikeOverview.bike, setup, copySuffix) },
                            onDeleteSetup = { setup -> viewModel.requestDeleteSetup(bikeOverview.bike, setup) },
                            onCopyPressures = { setupResult -> copyPressuresAction(bikeOverview, setupResult) },
                            onOpenInWorkshopMode = openInWorkshopHandler,
                            onOpenInNewWindow = openInNewWindowHandler,
                            onCardTiltActiveChanged = { isCardTiltActive = it }
                        )
                    }
                }
            }

            val gridState = rememberLazyStaggeredGridState()
            val displayedBikes = remember(state.bikesWithPressures, state.filterFavoritesOnly) {
                if (state.filterFavoritesOnly) {
                    state.bikesWithPressures.filter { it.bike.isDefault }.ifEmpty { state.bikesWithPressures }
                } else {
                    state.bikesWithPressures
                }
            }

            LaunchedEffect(focusedBikeEvent?.first, displayedBikes) {
                val (nonce, bikeId) = focusedBikeEvent ?: return@LaunchedEffect
                if (nonce <= 0L) return@LaunchedEffect
                val targetIdx = displayedBikes.indexOfFirst { it.bike.id == bikeId }
                if (targetIdx >= 0) {
                    highlightedBikeId = bikeId
                    gridState.animateScrollToItem(targetIdx + 1)
                    kotlinx.coroutines.delay(2200)
                    if (highlightedBikeId == bikeId) {
                        highlightedBikeId = null
                    }
                }
            }

            LazyVerticalStaggeredGrid(
                state = gridState,
                userScrollEnabled = !isCardTiltActive,
                columns = StaggeredGridCells.Fixed(columnsCount),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp, start = horizontalPadding, end = horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalItemSpacing = spacing
            ) {
                // Bandeau de réglages rapides : Bascule d'unité de pression instantanée + filtre favoris si pertinent
                item(span = StaggeredGridItemSpan.FullLine) {
                    val hasAnyFavorite = state.bikesWithPressures.any { it.bike.isDefault }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedVisibility(
                            visible = state.showUpdateBanner,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            WhatsNewBanner(
                                versionText = AppVersion.DISPLAY_VERSION,
                                onOpenClick = {
                                    haptics.press()
                                    viewModel.openWhatsNewDialog()
                                },
                                onDismissClick = {
                                    haptics.press()
                                    viewModel.dismissUpdateBanner()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        val favoritesFilterActive = state.bikesWithPressures.size >= 2 && hasAnyFavorite

                        @Composable
                        fun PressuresUnitSelectorRow(spreadFullWidth: Boolean) {
                            Row(
                                modifier = if (spreadFullWidth) Modifier.fillMaxWidth() else Modifier,
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = if (spreadFullWidth) {
                                    Arrangement.SpaceBetween
                                } else {
                                    Arrangement.spacedBy(8.dp)
                                }
                            ) {
                                Text(
                                    text = stringResource(id = R.string.overview_pressures_display_in),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                PillSelector(
                                    items = PressureUnit.entries,
                                    selectedItem = state.pressureUnit,
                                    onItemSelected = {
                                        haptics.press()
                                        viewModel.setPressureUnit(it)
                                    },
                                    labelProvider = { it.symbol },
                                    modifier = Modifier.width(140.dp)
                                )
                            }
                        }

                        @Composable
                        fun FavoritesFilterTabs(tabsModifier: Modifier = Modifier) {
                            val allLabel = stringResource(id = R.string.overview_filter_all)
                            val favoritesLabel = "★ " + stringResource(id = R.string.overview_filter_favorites)
                            val filterTabs = remember(allLabel, favoritesLabel) {
                                listOf(
                                    LightTab(
                                        id = false,
                                        title = allLabel,
                                        description = allLabel
                                    ),
                                    LightTab(
                                        id = true,
                                        title = favoritesLabel,
                                        description = favoritesLabel
                                    )
                                )
                            }
                            LightTabs(
                                tabs = filterTabs,
                                selectedId = state.filterFavoritesOnly,
                                onSelect = { id ->
                                    val favOnly = id as? Boolean ?: return@LightTabs
                                    if (favOnly != state.filterFavoritesOnly) {
                                        viewModel.setFavoritesFilter(favOnly)
                                    }
                                },
                                fillWidth = true,
                                height = 38.dp,
                                colors = appLumenColors(),
                                modifier = tabsModifier,
                                haptics = true
                            )
                        }

                        if (columnsCount > 1 && favoritesFilterActive) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    FavoritesFilterTabs(
                                        tabsModifier = Modifier
                                            .widthIn(max = 260.dp)
                                            .fillMaxWidth()
                                    )
                                }
                                PressuresUnitSelectorRow(spreadFullWidth = false)
                            }
                        } else {
                            PressuresUnitSelectorRow(spreadFullWidth = true)
                            if (favoritesFilterActive) {
                                FavoritesFilterTabs(tabsModifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }

                // Si aucun vélo enregistré
                if (state.bikesWithPressures.isEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.DirectionsBike,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Text(
                                    text = stringResource(id = R.string.overview_no_bikes),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(id = R.string.overview_no_bikes_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Button(
                                    onClick = {
                                        haptics.press()
                                        onNavigateToAddBike()
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(id = R.string.overview_add_bike))
                                }
                            }
                        }
                    }
                } else {
                    items(
                        items = displayedBikes,
                        key = { it.bike.id }
                    ) { bikeOverview ->
                        RenderBikeCard(bikeOverview)
                    }

                    // Bouton visible après la liste des vélos pour ajouter un vélo
                    item(span = StaggeredGridItemSpan.FullLine) {
                        Button(
                            onClick = {
                                haptics.press()
                                onNavigateToAddBike()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(id = R.string.overview_add_bike),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            ScrollTopFade(visible = gridState.canScrollBackward)
            ScrollBottomFade(
                visible = gridState.canScrollForward,
                showIndicator = true,
                indicatorText = stringResource(id = R.string.settings_scroll_more)
            )
            }
        }

        // Top-right actions: separate view-mode selector island and settings glass button
        val isTopBarDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 10.dp, end = 12.dp)
                .then(if (blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Detailed / Compact / Workshop view mode selector (Compose Lumen LightTabIcons island)
            val detailedTitle = stringResource(id = R.string.overview_mode_detailed)
            val detailedDesc = stringResource(id = R.string.overview_view_detailed)
            val compactTitle = stringResource(id = R.string.overview_mode_compact)
            val compactDesc = stringResource(id = R.string.overview_view_simplified)
            val workshopTitle = stringResource(id = R.string.workshop_mode_title)
            val viewModeTabs = remember(detailedTitle, detailedDesc, compactTitle, compactDesc, workshopTitle, showWorkshopTab) {
                buildList {
                    add(
                        LightTab(
                            id = "detailed",
                            title = detailedTitle,
                            description = detailedDesc,
                            icon = { _, tint -> Icon(Icons.Default.TableRows, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp)) }
                        )
                    )
                    add(
                        LightTab(
                            id = "compact",
                            title = compactTitle,
                            description = compactDesc,
                            icon = { _, tint -> Icon(Icons.Default.ViewAgenda, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp)) }
                        )
                    )
                    if (showWorkshopTab) {
                        add(
                            LightTab(
                                id = "workshop",
                                title = workshopTitle,
                                description = workshopTitle,
                                icon = { _, tint -> Icon(Icons.Default.Build, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp)) }
                            )
                        )
                    }
                }
            }
            val topBarGlassMaterial = appGlassMaterial(isDark = isTopBarDark, finish = 0.35f)
            val viewModeLamp = rememberGlassLamp()
            val settingsLamp = rememberGlassLamp()

            GlassSurface(
                backdrop = localGlassBackdrop,
                material = topBarGlassMaterial,
                cornerRadius = 22.dp,
                lamp = viewModeLamp,
                dark = isTopBarDark,
                modifier = Modifier
                    .height(44.dp)
                    .glassLampFollowsFinger(viewModeLamp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LightTabIcons(
                        tabs = viewModeTabs,
                        selectedId = if (isSimplifiedView) "compact" else "detailed",
                        onSelect = { id ->
                            when (id) {
                                "detailed" -> userSelectedSimplified = false
                                "compact" -> userSelectedSimplified = true
                                "workshop" -> onOpenWorkshopMode(null, null)
                            }
                        },
                        cell = 36.dp,
                        colors = appLumenColors(),
                        haptics = true
                    )
                }
            }

            // 2. Settings button: Liquid Glass 2.0 circular surface
            AppTooltipBox(
                tooltip = stringResource(id = R.string.nav_settings),
                showAbove = false
            ) {
                GlassSurface(
                    backdrop = localGlassBackdrop,
                    material = topBarGlassMaterial,
                    cornerRadius = 22.dp,
                    lamp = settingsLamp,
                    dark = isTopBarDark,
                    modifier = Modifier
                        .size(44.dp)
                        .glassLampFollowsFinger(settingsLamp)
                        .clip(CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable {
                            haptics.press()
                            onNavigateToSettings()
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(id = R.string.nav_settings),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Dialogue confirmation suppression vélo avec message d'avertissement
        state.bikeToDelete?.let { bike ->
            GlassAlertDialog(
                onDismissRequest = { viewModel.cancelDeleteBike() },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = { Text(stringResource(R.string.delete_bike_dialog_title)) },
                text = { Text(stringResource(R.string.delete_bike_dialog_msg, bike.name)) },
                confirmButton = {
                    Button(
                        onClick = { viewModel.confirmDeleteBike() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(R.string.action_delete))
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { viewModel.cancelDeleteBike() }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }

        // Dialogue confirmation suppression profil / configuration (déclenché via le bouton '...' du profil)
        state.setupToDelete?.let { (bike, setup) ->
            GlassAlertDialog(
                onDismissRequest = { viewModel.cancelDeleteSetup() },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = { Text(stringResource(R.string.delete_setup_dialog_title)) },
                text = { Text(stringResource(R.string.delete_setup_dialog_msg, setup.name)) },
                confirmButton = {
                    Button(
                        onClick = { viewModel.confirmDeleteSetup() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(R.string.action_delete))
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { viewModel.cancelDeleteSetup() }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }

        // Dialogue d'ajout de configuration avec sélection de template et discipline
        state.addSetupDraft?.let { draft ->
            val bike = state.bikesWithPressures.find { it.bike.id == draft.bikeId }?.bike
            if (bike != null) {
                AddSetupDialog(
                    draft = draft,
                    existingSetups = bike.setups,
                    massUnit = state.massUnit,
                    onDraftChange = { viewModel.updateAddSetupDraft(it) },
                    onDismiss = { viewModel.cancelAddSetup() },
                    onConfirm = { setupName, templateSetup, overrideRideStyle ->
                        val defaultSetupPrefix = context.getString(R.string.setup_default_prefix)
                        viewModel.addSetupToBike(bike, setupName, templateSetup, overrideRideStyle, defaultSetupPrefix)
                        viewModel.cancelAddSetup()
                        Toast.makeText(context, context.getString(R.string.overview_toast_setup_created, setupName), Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        // Dialogue d'édition des informations du vélo (nom, marque, modèle, année, taille, poids)
        state.editingBikeDraft?.let { draft ->
            val bike = state.bikesWithPressures.find { it.bike.id == draft.bikeId }?.bike
            if (bike != null) {
                EditBikeDialog(
                    draft = draft,
                    originalBike = bike,
                    massUnit = state.massUnit,
                    onDraftChange = { viewModel.updateEditBikeDraft(it) },
                    onDismiss = { viewModel.cancelEditBikeInfo() },
                    onConfirm = { updatedBike ->
                        viewModel.confirmEditBikeInfo(updatedBike)
                        Toast.makeText(context, context.getString(R.string.overview_toast_bike_updated), Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        if (state.showWhatsNewDialog) {
            WhatsNewDialog(
                onDismiss = { viewModel.dismissWhatsNewDialog() }
            )
        }
        }
    }
}
}

@Composable
private fun rememberBikeLightMenuEntries(
    bike: BikeProfile,
    onEditBikeInfo: () -> Unit,
    onEditBike: (String?) -> Unit,
    onAddSetup: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDuplicateBike: () -> Unit,
    onDeleteBike: () -> Unit,
    onOpenInWorkshopMode: (() -> Unit)? = null,
    onOpenInNewWindow: (() -> Unit)? = null
): List<LightMenuEntry> {
    val categoryLabel = stringResource(id = bike.category.labelRes)
    val editInfoLabel = stringResource(id = R.string.overview_edit_bike_info)
    val wheelsLabel = stringResource(id = R.string.overview_configure_wheels)
    val addSetupLabel = stringResource(id = R.string.overview_add_config)
    val favLabel = if (bike.isDefault) {
        stringResource(R.string.overview_remove_favorite)
    } else {
        stringResource(R.string.overview_set_as_favorite)
    }
    val dupLabel = stringResource(id = R.string.overview_duplicate_bike)
    val workshopLabel = stringResource(id = R.string.action_open_workshop_mode)
    val openWindowLabel = stringResource(id = R.string.action_open_new_window)
    val deleteLabel = stringResource(R.string.delete_bike_button)

    val editIcon = rememberVectorPainter(Icons.Default.Edit)
    val tuneIcon = rememberVectorPainter(Icons.Default.Tune)
    val addIcon = rememberVectorPainter(Icons.Default.Add)
    val favIcon = rememberVectorPainter(if (bike.isDefault) Icons.Default.StarOutline else Icons.Default.Star)
    val copyIcon = rememberVectorPainter(Icons.Default.ContentCopy)
    val workshopIcon = rememberVectorPainter(Icons.Default.Build)
    val openWindowIcon = rememberVectorPainter(Icons.AutoMirrored.Filled.OpenInNew)
    val deleteIcon = rememberVectorPainter(Icons.Default.Delete)

    return remember(bike, categoryLabel, favLabel, workshopLabel, openWindowLabel, onEditBikeInfo, onEditBike, onAddSetup, onToggleFavorite, onDuplicateBike, onDeleteBike, onOpenInWorkshopMode, onOpenInNewWindow) {
        buildList {
            add(LightMenuHeader(title = bike.name, subtitle = categoryLabel))
            add(LightMenuItem(label = editInfoLabel, icon = editIcon, onClick = onEditBikeInfo))
            add(LightMenuItem(label = wheelsLabel, icon = tuneIcon, onClick = { onEditBike(null) }))
            add(LightMenuItem(label = addSetupLabel, icon = addIcon, onClick = onAddSetup))
            add(LightMenuItem(label = favLabel, icon = favIcon, checked = bike.isDefault, onClick = onToggleFavorite))
            add(LightMenuItem(label = dupLabel, icon = copyIcon, onClick = onDuplicateBike))
            if (onOpenInWorkshopMode != null) {
                add(LightMenuItem(label = workshopLabel, icon = workshopIcon, onClick = onOpenInWorkshopMode))
            }
            if (onOpenInNewWindow != null) {
                add(LightMenuItem(label = openWindowLabel, icon = openWindowIcon, onClick = onOpenInNewWindow))
            }
            add(LightMenuDivider)
            add(LightMenuItem(label = deleteLabel, icon = deleteIcon, destructive = true, onClick = onDeleteBike))
        }
    }
}

@Composable
private fun rememberSetupLightMenuEntries(
    setup: WheelSetup,
    bikeCategory: BikeCategory,
    setupCount: Int,
    isDefaultSetup: Boolean,
    onEditSetup: () -> Unit,
    onCopyPressures: () -> Unit,
    onSetDefaultSetup: () -> Unit,
    onDuplicateSetup: () -> Unit,
    onDeleteSetup: () -> Unit,
    onOpenInWorkshopMode: (() -> Unit)? = null,
    onOpenInNewWindow: (() -> Unit)? = null
): List<LightMenuEntry> {
    val styleLabel = stringResource(id = setup.getEffectiveRideStyle(bikeCategory).labelRes)
    val editLabel = stringResource(id = R.string.overview_edit_setup)
    val copyLabel = stringResource(id = R.string.action_copy_pressures)
    val setDefaultLabel = stringResource(id = R.string.overview_set_default_setup)
    val dupLabel = stringResource(id = R.string.overview_duplicate_setup)
    val workshopLabel = stringResource(id = R.string.action_open_workshop_mode)
    val openWindowLabel = stringResource(id = R.string.action_open_new_window)
    val deleteLabel = stringResource(id = R.string.delete_setup_button)

    val editIcon = rememberVectorPainter(Icons.Default.Edit)
    val copyIcon = rememberVectorPainter(Icons.Default.ContentCopy)
    val starIcon = rememberVectorPainter(if (isDefaultSetup) Icons.Default.Star else Icons.Default.StarOutline)
    val workshopIcon = rememberVectorPainter(Icons.Default.Build)
    val openWindowIcon = rememberVectorPainter(Icons.AutoMirrored.Filled.OpenInNew)
    val deleteIcon = rememberVectorPainter(Icons.Default.Delete)

    return remember(setup, styleLabel, setupCount, isDefaultSetup, workshopLabel, openWindowLabel, onEditSetup, onCopyPressures, onSetDefaultSetup, onDuplicateSetup, onDeleteSetup, onOpenInWorkshopMode, onOpenInNewWindow) {
        buildList {
            add(LightMenuHeader(title = setup.name, subtitle = styleLabel))
            add(LightMenuItem(label = editLabel, icon = editIcon, onClick = onEditSetup))
            add(LightMenuItem(label = copyLabel, icon = copyIcon, onClick = onCopyPressures))
            add(LightMenuItem(label = setDefaultLabel, icon = starIcon, checked = isDefaultSetup, onClick = onSetDefaultSetup))
            add(LightMenuItem(label = dupLabel, icon = copyIcon, onClick = onDuplicateSetup))
            if (onOpenInWorkshopMode != null) {
                add(LightMenuItem(label = workshopLabel, icon = workshopIcon, onClick = onOpenInWorkshopMode))
            }
            if (onOpenInNewWindow != null) {
                add(LightMenuItem(label = openWindowLabel, icon = openWindowIcon, onClick = onOpenInNewWindow))
            }
            if (setupCount > 1) {
                add(LightMenuDivider)
                add(LightMenuItem(label = deleteLabel, icon = deleteIcon, destructive = true, onClick = onDeleteSetup))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BikeOverviewCard(
    bikeOverview: BikeOverviewData,
    massUnit: MassUnit = MassUnit.KG,
    pressureUnit: PressureUnit,
    showWetSurface: Boolean,
    showSnowSurface: Boolean,
    isHighlighted: Boolean = false,
    onEditBike: (String?) -> Unit,
    onEditBikeInfo: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDuplicateBike: () -> Unit,
    onDeleteBike: () -> Unit,
    onAddSetup: () -> Unit,
    onSetDefaultSetup: (WheelSetup) -> Unit,
    onDuplicateSetup: (WheelSetup) -> Unit,
    onDeleteSetup: (WheelSetup) -> Unit,
    onCopyPressures: (SetupMultiSurfaceResult) -> Unit,
    onOpenInWorkshopMode: ((String?) -> Unit)? = null,
    onOpenInNewWindow: ((String?) -> Unit)? = null,
    onCardTiltActiveChanged: (Boolean) -> Unit = {}
) {
    val bike = bikeOverview.bike
    val context = LocalContext.current
    var isExpanded by remember(bike.id, bike.isDefault) { mutableStateOf(bike.isDefault) }
    LaunchedEffect(isHighlighted) {
        if (isHighlighted) isExpanded = true
    }

    val bikeMenuEntries = rememberBikeLightMenuEntries(
        bike = bike,
        onEditBikeInfo = onEditBikeInfo,
        onEditBike = onEditBike,
        onAddSetup = onAddSetup,
        onToggleFavorite = onToggleFavorite,
        onDuplicateBike = onDuplicateBike,
        onDeleteBike = onDeleteBike,
        onOpenInWorkshopMode = onOpenInWorkshopMode?.let { open -> { open(null) } },
        onOpenInNewWindow = onOpenInNewWindow?.let { open -> { open(null) } }
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val categoryBaseColor = getCategoryColor(bike.category)
    val baseCardColor = if (isDark) {
        androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.surface, categoryBaseColor, 0.12f)
    } else {
        androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.surface, categoryBaseColor, 0.05f)
    }
    val cardColors = appGlossCardColors(
        base = baseCardColor,
        content = MaterialTheme.colorScheme.onSurface,
        isDark = isDark
    )

    val highlightBorderColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isHighlighted) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(320),
        label = "BikeCardHighlightBorder"
    )

    GlossCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp)
            .border(
                width = if (isHighlighted) 2.5.dp else 0.dp,
                color = highlightBorderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .lockScrollOnActiveCardTilt(onCardTiltActiveChanged),
        shape = RoundedCornerShape(18.dp),
        colors = cardColors,
        tiltOnTouch = true
    ) {
        val headerHeight = 40.dp

        // Motif en-tête adapté à la catégorie du vélo (MTB: topo, Route: chevrons, Gravel: micro-crampons, Commute: métro)
        BikeCardCategoryHeader(
            category = bike.category,
            modifier = Modifier.align(Alignment.TopCenter),
            height = headerHeight,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(300, easing = FastOutSlowInEasing))
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // En-tête du vélo centré verticalement (hauteur et espacements cohérents avec le mode compact)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = bike.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .semantics { heading() }
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(end = if (bike.isDefault) 28.dp else 0.dp)
                ) {
                    LightMenuIconButton(
                        entries = bikeMenuEntries,
                        contentDescription = stringResource(id = R.string.action_more_options)
                    )

                    val arrowRotation by animateFloatAsState(
                        targetValue = if (isExpanded) 180f else 0f,
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        label = "OverviewBikeChevronRotation"
                    )
                    val expandCollapseText = if (isExpanded) stringResource(R.string.overview_collapse_bike) else stringResource(R.string.overview_expand_bike)
                    AppTooltipBox(tooltip = expandCollapseText) {
                        IconButton(
                            onClick = { isExpanded = !isExpanded },
                            modifier = Modifier
                                .size(28.dp)
                                .pointerHoverIcon(PointerIcon.Hand)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = expandCollapseText,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(arrowRotation)
                            )
                        }
                    }
                }
            }
            }

            // Marque, Modèle, Année si renseignés
            val bikeMeta = buildList {
                if (bike.brand.isNotBlank() || bike.model.isNotBlank()) {
                    val bm = listOf(bike.brand, bike.model).filter { it.isNotBlank() }.joinToString(" ")
                    val withYear = if (bike.year != null && bike.year > 0) "$bm (${bike.year})" else bm
                    add(withYear)
                } else if (bike.year != null && bike.year > 0) {
                    add("${bike.year}")
                }
            }.joinToString(" • ")

            if (bikeMeta.isNotBlank()) {
                Text(
                    text = bikeMeta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }

            // Sous-titre vélo : Catégorie (pastille colorée), Taille (pastille grisâtre), Poids
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val catColor = getCategoryColor(bike.category)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = catColor.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, catColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = stringResource(id = bike.category.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = catColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Taille du cadre en pastille (gris clair en dark mode, gris foncé en light mode)
                    if (bike.frameSize.isNotBlank()) {
                        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                        val pillBg = if (isDark) Color(0xFF2E3846) else Color(0xFFE2E8F0)
                        val pillTextColor = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = pillBg
                        ) {
                            Text(
                                text = stringResource(R.string.overview_frame_size, bike.frameSize),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = pillTextColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.overview_bike_weight, String.format(java.util.Locale.US, "%.1f", UnitConverter.fromKg(bike.bikeWeightKg, massUnit)), massUnit.symbol),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!isExpanded) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        val countText = if (bikeOverview.setupsWithPressures.size > 1) {
                            stringResource(R.string.overview_config_count_many, bikeOverview.setupsWithPressures.size)
                        } else {
                            stringResource(R.string.overview_config_count_one)
                        }
                        Text(
                            text = countText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    // Affichage de chaque configuration de roue
                    bikeOverview.setupsWithPressures.forEach { setupResult ->
                        val setup = setupResult.setup
                        val isDefaultSetup = setup.isEffectiveDefault(bike.setups)
                        var isSetupExpanded by rememberSaveable(setup.id, isDefaultSetup) { mutableStateOf(isDefaultSetup) }
                        val setupChevronRotation by animateFloatAsState(
                            targetValue = if (isSetupExpanded) 180f else 0f,
                            animationSpec = tween(250, easing = FastOutSlowInEasing),
                            label = "SetupChevronRotationDetailed"
                        )

                        val haptic = LocalHapticFeedback.current
                        val setupMenuEntries = rememberSetupLightMenuEntries(
                            setup = setup,
                            bikeCategory = bike.category,
                            setupCount = bikeOverview.setupsWithPressures.size,
                            isDefaultSetup = isDefaultSetup,
                            onEditSetup = { onEditBike(setupResult.setup.id) },
                            onCopyPressures = { onCopyPressures(setupResult) },
                            onSetDefaultSetup = { onSetDefaultSetup(setup) },
                            onDuplicateSetup = { onDuplicateSetup(setup) },
                            onDeleteSetup = { onDeleteSetup(setup) },
                            onOpenInWorkshopMode = onOpenInWorkshopMode?.let { open -> { open(setupResult.setup.id) } },
                            onOpenInNewWindow = onOpenInNewWindow?.let { open -> { open(setupResult.setup.id) } }
                        )
                        val hoverInteraction = remember { MutableInteractionSource() }
                        val isHovered by hoverInteraction.collectIsHoveredAsState()
                        val dragText = remember(bikeOverview, setupResult, pressureUnit, showWetSurface, showSnowSurface, context) {
                            formatSetupPressuresShareText(
                                context = context,
                                bikeOverview = bikeOverview,
                                setupResult = setupResult,
                                pressureUnit = pressureUnit,
                                showWetSurface = showWetSurface,
                                showSnowSurface = showSnowSurface
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .then(
                                    if (isDefaultSetup || isHovered) {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = if (isDefaultSetup) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = if (isHovered) 0.85f else 0.45f)
                                            } else {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                            },
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .hoverable(hoverInteraction)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .combinedClickable(
                                    onClick = { isSetupExpanded = !isSetupExpanded },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onCopyPressures(setupResult)
                                    }
                                )
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Titre de la configuration
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Icon(
                                        imageVector = if (isDefaultSetup) Icons.Default.Star else Icons.Default.DonutLarge,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = setup.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LightMenuIconButton(
                                        entries = setupMenuEntries,
                                        contentDescription = stringResource(id = R.string.action_more_options),
                                        icon = Icons.Default.MoreHoriz
                                    )

                                    val setupToggleDesc = if (isSetupExpanded) stringResource(id = R.string.action_collapse) else stringResource(id = R.string.action_expand)
                                    AppTooltipBox(tooltip = setupToggleDesc) {
                                        IconButton(
                                            onClick = { isSetupExpanded = !isSetupExpanded },
                                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowDown,
                                                contentDescription = setupToggleDesc,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .rotate(setupChevronRotation)
                                            )
                                        }
                                    }
                                }
                            }

                            if (!isSetupExpanded) {
                                // Affichage compact sur une ligne de la pression sec
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "☀️ " + stringResource(R.string.overview_dry),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (setupResult.dryResult.hasAnyWarning) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = stringResource(
                                                    when {
                                                        setupResult.dryResult.hasHooklessWarning && setupResult.dryResult.hasCompatibilityWarning -> R.string.warning_badge_both
                                                        setupResult.dryResult.hasHooklessWarning -> R.string.warning_badge_hookless
                                                        setupResult.dryResult.hasCompatibilityWarning -> R.string.warning_badge_compat
                                                        else -> R.string.warning_badge_sidewall
                                                    }
                                                ),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Text(
                                            text = "${stringResource(R.string.widget_front_abbr)} ${pressureUnit.format(setupResult.dryResult.front.pressureMbar)}",
                                            style = MaterialTheme.typography.pressureReading,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "•",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                        Text(
                                            text = "${stringResource(R.string.widget_rear_abbr)} ${pressureUnit.format(setupResult.dryResult.rear.pressureMbar)}",
                                            style = MaterialTheme.typography.pressureReading,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            } else {
                                // Caractéristiques roues & pneus (avec poids bagages si > 0)
                                val effStyle = setup.getEffectiveRideStyle(bike.category)
                                val frontDiam = setup.frontWheel.diameter.getLabelForStyle(effStyle)
                                val rearDiam = setup.rearWheel.diameter.getLabelForStyle(effStyle)
                                val diamLabel = if (setup.frontWheel.diameter == setup.rearWheel.diameter) {
                                    frontDiam
                                } else {
                                    "$frontDiam/$rearDiam"
                                }

                                val isTubeless = setup.frontWheel.rimType == RimType.TUBELESS_STRAIGHT_SIDE ||
                                        setup.frontWheel.rimType == RimType.TUBELESS_CROCHET ||
                                        setup.frontWheel.rimType == RimType.WIDE_AERO_HOOKLESS

                                val specLabel = if (isTubeless) {
                                    "$diamLabel • ${stringResource(R.string.rim_tubeless_badge)}"
                                } else {
                                    when (setup.frontWheel.rimType) {
                                        RimType.TUBULAR -> "$diamLabel • ${stringResource(R.string.rim_tubular)}"
                                        RimType.TUBES -> "$diamLabel • ${stringResource(R.string.rim_tubes_short)}"
                                        else -> diamLabel
                                    }
                                }

                                val fullSpecLabel = if (setup.luggageWeightKg > 0.0) {
                                    val luggageStr = stringResource(R.string.overview_luggage_weight_short, String.format(java.util.Locale.US, "%.1f", UnitConverter.fromKg(setup.luggageWeightKg, massUnit)), massUnit.symbol)
                                    "$specLabel • $luggageStr"
                                } else {
                                    specLabel
                                }

                                val styleColor = getRideStyleColor(effStyle, bike.category)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = styleColor.copy(alpha = 0.10f),
                                        border = BorderStroke(1.dp, styleColor.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = stringResource(id = effStyle.labelRes),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = styleColor.copy(alpha = 0.9f),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        text = fullSpecLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Cartes des conditions de surface calculées globales
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SurfacePressureBadge(
                                        surfaceName = "☀️ " + stringResource(R.string.overview_dry),
                                        frontPressure = pressureUnit.format(setupResult.dryResult.front.pressureMbar),
                                        rearPressure = pressureUnit.format(setupResult.dryResult.rear.pressureMbar),
                                        unitSymbol = pressureUnit.symbol,
                                        isHooklessWarning = setupResult.dryResult.hasHooklessWarning,
                                        isCompatWarning = setupResult.dryResult.hasCompatibilityWarning,
                                        isSidewallWarning = setupResult.dryResult.hasSidewallMaxWarning || setupResult.dryResult.hasSidewallMinWarning,
                                        dragText = dragText,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (showWetSurface) {
                                        SurfacePressureBadge(
                                            surfaceName = "💧 " + stringResource(R.string.overview_wet),
                                            frontPressure = pressureUnit.format(setupResult.wetResult.front.pressureMbar),
                                            rearPressure = pressureUnit.format(setupResult.wetResult.rear.pressureMbar),
                                            unitSymbol = pressureUnit.symbol,
                                            isHooklessWarning = setupResult.wetResult.hasHooklessWarning,
                                            isCompatWarning = setupResult.wetResult.hasCompatibilityWarning,
                                            isSidewallWarning = setupResult.wetResult.hasSidewallMaxWarning || setupResult.wetResult.hasSidewallMinWarning,
                                            dragText = dragText,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    if (showSnowSurface) {
                                        SurfacePressureBadge(
                                            surfaceName = "🟤 " + stringResource(R.string.overview_snow),
                                            frontPressure = pressureUnit.format(setupResult.snowResult.front.pressureMbar),
                                            rearPressure = pressureUnit.format(setupResult.snowResult.rear.pressureMbar),
                                            unitSymbol = pressureUnit.symbol,
                                            isHooklessWarning = setupResult.snowResult.hasHooklessWarning,
                                            isCompatWarning = setupResult.snowResult.hasCompatibilityWarning,
                                            isSidewallWarning = setupResult.snowResult.hasSidewallMaxWarning || setupResult.snowResult.hasSidewallMinWarning,
                                            dragText = dragText,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bouton pour ajouter directement une nouvelle configuration / profil
                    OutlinedButton(
                        onClick = onAddSetup,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(id = R.string.overview_add_config))
                    }
                }
            }
        }

        if (bike.isDefault) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd),
                shape = RoundedCornerShape(bottomStart = 12.dp, topEnd = 18.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = stringResource(id = R.string.overview_badge_favorite),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SurfacePressureBadge(
    surfaceName: String,
    frontPressure: String,
    rearPressure: String,
    unitSymbol: String,
    isHooklessWarning: Boolean,
    isCompatWarning: Boolean = false,
    isSidewallWarning: Boolean = false,
    dragText: String? = null,
    modifier: Modifier = Modifier
) {
    val isWarning = isHooklessWarning || isCompatWarning || isSidewallWarning
    val surfaceColor = MaterialTheme.colorScheme.surface
    val contentColor = MaterialTheme.colorScheme.onSurface
    val borderColor = if (isWarning) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }
    val accentColor = MaterialTheme.colorScheme.primary

    Card(
        modifier = modifier.then(
            if (dragText != null) {
                Modifier
                    .pointerHoverIcon(PointerIcon.Hand)
                    .dragAndDropSource(
                        drawDragDecoration = {
                            val corner = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                            drawRoundRect(color = surfaceColor, cornerRadius = corner)
                            drawRoundRect(
                                color = accentColor,
                                cornerRadius = corner,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    ) { _ ->
                        DragAndDropTransferData(
                            clipData = ClipData(
                                ClipDescription("TirePressureSpecs", arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN)),
                                ClipData.Item(dragText)
                            ),
                            flags = View.DRAG_FLAG_GLOBAL
                        )
                    }
            } else {
                Modifier
            }
        ),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = surfaceColor,
            contentColor = contentColor
        ),
        border = BorderStroke(
            width = if (isWarning) 1.5.dp else 1.dp,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = surfaceName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            val frontAbbr = stringResource(R.string.widget_front_abbr)
            val rearAbbr = stringResource(R.string.widget_rear_abbr)

            // AVANT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = frontAbbr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = frontPressure,
                    style = MaterialTheme.typography.pressureReading
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // ARRIÈRE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rearAbbr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = rearPressure,
                    style = MaterialTheme.typography.pressureReading
                )
            }

            if (isWarning) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        when {
                            isHooklessWarning && isCompatWarning -> R.string.warning_badge_both
                            isHooklessWarning -> R.string.warning_badge_hookless
                            isCompatWarning -> R.string.warning_badge_compat
                            else -> R.string.warning_badge_sidewall
                        }
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BikeOverviewCardSimplified(
    bikeOverview: BikeOverviewData,
    massUnit: MassUnit = MassUnit.KG,
    pressureUnit: PressureUnit,
    showWetSurface: Boolean,
    showSnowSurface: Boolean,
    isHighlighted: Boolean = false,
    onEditBike: (String?) -> Unit,
    onEditBikeInfo: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDuplicateBike: () -> Unit,
    onDeleteBike: () -> Unit,
    onAddSetup: () -> Unit,
    onSetDefaultSetup: (WheelSetup) -> Unit,
    onDuplicateSetup: (WheelSetup) -> Unit,
    onDeleteSetup: (WheelSetup) -> Unit,
    onCopyPressures: (SetupMultiSurfaceResult) -> Unit,
    onOpenInWorkshopMode: ((String?) -> Unit)? = null,
    onOpenInNewWindow: ((String?) -> Unit)? = null,
    onCardTiltActiveChanged: (Boolean) -> Unit = {}
) {
    val bike = bikeOverview.bike
    val context = LocalContext.current

    val bikeMenuEntries = rememberBikeLightMenuEntries(
        bike = bike,
        onEditBikeInfo = onEditBikeInfo,
        onEditBike = onEditBike,
        onAddSetup = onAddSetup,
        onToggleFavorite = onToggleFavorite,
        onDuplicateBike = onDuplicateBike,
        onDeleteBike = onDeleteBike,
        onOpenInWorkshopMode = onOpenInWorkshopMode?.let { open -> { open(null) } },
        onOpenInNewWindow = onOpenInNewWindow?.let { open -> { open(null) } }
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val categoryBaseColor = getCategoryColor(bike.category)
    val baseCardColor = if (isDark) {
        androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.surface, categoryBaseColor, 0.12f)
    } else {
        androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.surface, categoryBaseColor, 0.05f)
    }
    val cardColors = appGlossCardColors(
        base = baseCardColor,
        content = MaterialTheme.colorScheme.onSurface,
        isDark = isDark
    )

    val highlightBorderColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isHighlighted) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(320),
        label = "BikeCardSimplifiedHighlightBorder"
    )

    GlossCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp)
            .border(
                width = if (isHighlighted) 2.5.dp else 0.dp,
                color = highlightBorderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .lockScrollOnActiveCardTilt(onCardTiltActiveChanged),
        shape = RoundedCornerShape(14.dp),
        colors = cardColors,
        tiltOnTouch = true
    ) {
        val headerHeight = 40.dp

        // Motif en-tête adapté à la catégorie du vélo (MTB: topo, Route: chevrons, Gravel: micro-crampons, Commute: métro)
        BikeCardCategoryHeader(
            category = bike.category,
            modifier = Modifier.align(Alignment.TopCenter),
            height = headerHeight,
            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(300, easing = FastOutSlowInEasing))
                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
        ) {
            // En-tête compact du vélo centré verticalement (espacements haut et bas identiques)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = bike.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    val catColor = getCategoryColor(bike.category)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = catColor.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, catColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = stringResource(id = bike.category.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = catColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• ${String.format(java.util.Locale.US, "%.1f", UnitConverter.fromKg(bike.bikeWeightKg, massUnit))} ${massUnit.symbol}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(modifier = Modifier.padding(end = if (bike.isDefault) 24.dp else 0.dp)) {
                    LightMenuIconButton(
                        entries = bikeMenuEntries,
                        contentDescription = stringResource(id = R.string.action_more_options)
                    )
                }
            }
            }

            // Espacement visible entre la fin de l'en-tête (délimité par les lignes topographiques) et le 1er profil
            Spacer(modifier = Modifier.height(6.dp))

            // Liste compacte des configurations et calculs de pression météo
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                bikeOverview.setupsWithPressures.forEach { setupResult ->
                    val setup = setupResult.setup
                    val isDefaultSetup = setup.isEffectiveDefault(bike.setups)
                    var isSetupExpanded by rememberSaveable(setup.id, isDefaultSetup) { mutableStateOf(bike.isDefault && isDefaultSetup) }
                    val setupChevronRotation by animateFloatAsState(
                        targetValue = if (isSetupExpanded) 180f else 0f,
                        animationSpec = tween(250, easing = FastOutSlowInEasing),
                        label = "SetupChevronRotationCompact"
                    )

                    val haptic = LocalHapticFeedback.current
                    val setupMenuEntries = rememberSetupLightMenuEntries(
                        setup = setup,
                        bikeCategory = bike.category,
                        setupCount = bikeOverview.setupsWithPressures.size,
                        isDefaultSetup = isDefaultSetup,
                        onEditSetup = { onEditBike(setupResult.setup.id) },
                        onCopyPressures = { onCopyPressures(setupResult) },
                        onSetDefaultSetup = { onSetDefaultSetup(setup) },
                        onDuplicateSetup = { onDuplicateSetup(setup) },
                        onDeleteSetup = { onDeleteSetup(setup) },
                        onOpenInWorkshopMode = onOpenInWorkshopMode?.let { open -> { open(setupResult.setup.id) } },
                        onOpenInNewWindow = onOpenInNewWindow?.let { open -> { open(setupResult.setup.id) } }
                    )
                    val hoverInteraction = remember { MutableInteractionSource() }
                    val isHovered by hoverInteraction.collectIsHoveredAsState()
                    val dragText = remember(bikeOverview, setupResult, pressureUnit, showWetSurface, showSnowSurface, context) {
                        formatSetupPressuresShareText(
                            context = context,
                            bikeOverview = bikeOverview,
                            setupResult = setupResult,
                            pressureUnit = pressureUnit,
                            showWetSurface = showWetSurface,
                            showSnowSurface = showSnowSurface
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .hoverable(hoverInteraction)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .combinedClickable(
                                onClick = { isSetupExpanded = !isSetupExpanded },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onCopyPressures(setupResult)
                                }
                            ),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = when {
                            isDefaultSetup -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (isHovered) 0.85f else 0.45f))
                            isHovered -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                            else -> null
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // En-tête profil : nom, discipline, bagages (si > 0), options & chevron
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val effStyle = setup.getEffectiveRideStyle(bike.category)
                                val styleColor = getRideStyleColor(effStyle, bike.category)
                                Layout(
                                    modifier = Modifier.weight(1f),
                                    content = {
                                        Icon(
                                            imageVector = if (isDefaultSetup) Icons.Default.Star else Icons.Default.DonutLarge,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = setup.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = styleColor.copy(alpha = 0.10f),
                                            border = BorderStroke(1.dp, styleColor.copy(alpha = 0.35f))
                                        ) {
                                            Text(
                                                text = stringResource(id = effStyle.labelRes),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = styleColor.copy(alpha = 0.9f),
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                        if (setup.luggageWeightKg > 0.0) {
                                            Text(
                                                text = "• " + stringResource(R.string.overview_luggage_weight_short, String.format(java.util.Locale.US, "%.1f", UnitConverter.fromKg(setup.luggageWeightKg, massUnit)), massUnit.symbol),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                ) { measurables, constraints ->
                                    val maxW = constraints.maxWidth
                                    val gap1 = 5.dp.roundToPx()
                                    val gap2 = 6.dp.roundToPx()
                                    val iconPlaceable = measurables[0].measure(Constraints(maxWidth = maxW))
                                    val pillPlaceable = measurables[2].measure(Constraints())
                                    val naturalNameWidth = measurables[1].maxIntrinsicWidth(constraints.maxHeight)
                                    val showPill = iconPlaceable.width + gap1 + naturalNameWidth + gap2 + pillPlaceable.width <= maxW
                                    val maxNameW = if (showPill) {
                                        naturalNameWidth
                                    } else {
                                        (maxW - iconPlaceable.width - gap1).coerceAtLeast(0)
                                    }
                                    val namePlaceable = measurables[1].measure(
                                        Constraints(maxWidth = maxNameW, maxHeight = constraints.maxHeight)
                                    )
                                    val luggagePlaceable = if (showPill && measurables.size > 3) {
                                        val p = measurables[3].measure(Constraints())
                                        if (iconPlaceable.width + gap1 + namePlaceable.width + gap2 + pillPlaceable.width + gap2 + p.width <= maxW) p else null
                                    } else null
                                    val rowHeight = maxOf(
                                        iconPlaceable.height,
                                        namePlaceable.height,
                                        if (showPill) pillPlaceable.height else 0,
                                        luggagePlaceable?.height ?: 0
                                    )
                                    layout(maxW, rowHeight) {
                                        var x = 0
                                        iconPlaceable.placeRelative(x, (rowHeight - iconPlaceable.height) / 2)
                                        x += iconPlaceable.width + gap1
                                        namePlaceable.placeRelative(x, (rowHeight - namePlaceable.height) / 2)
                                        x += namePlaceable.width
                                        if (showPill) {
                                            x += gap2
                                            pillPlaceable.placeRelative(x, (rowHeight - pillPlaceable.height) / 2)
                                            x += pillPlaceable.width
                                            if (luggagePlaceable != null) {
                                                x += gap2
                                                luggagePlaceable.placeRelative(x, (rowHeight - luggagePlaceable.height) / 2)
                                            }
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LightMenuIconButton(
                                        entries = setupMenuEntries,
                                        contentDescription = stringResource(id = R.string.action_more_options),
                                        icon = Icons.Default.MoreHoriz
                                    )

                                    val setupToggleDesc = if (isSetupExpanded) stringResource(id = R.string.action_collapse) else stringResource(id = R.string.action_expand)
                                    AppTooltipBox(tooltip = setupToggleDesc) {
                                        IconButton(
                                            onClick = { isSetupExpanded = !isSetupExpanded },
                                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowDown,
                                                contentDescription = setupToggleDesc,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .rotate(setupChevronRotation)
                                            )
                                        }
                                    }
                                }
                            }

                            if (!isSetupExpanded) {
                                // Affichage compact sur une ligne de la pression sec
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 1.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "☀️ " + stringResource(R.string.overview_dry),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (setupResult.dryResult.hasAnyWarning) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = stringResource(
                                                    when {
                                                        setupResult.dryResult.hasHooklessWarning && setupResult.dryResult.hasCompatibilityWarning -> R.string.warning_badge_both
                                                        setupResult.dryResult.hasHooklessWarning -> R.string.warning_badge_hookless
                                                        setupResult.dryResult.hasCompatibilityWarning -> R.string.warning_badge_compat
                                                        else -> R.string.warning_badge_sidewall
                                                    }
                                                ),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Text(
                                            text = "${stringResource(R.string.widget_front_abbr)} ${pressureUnit.format(setupResult.dryResult.front.pressureMbar)}",
                                            style = MaterialTheme.typography.pressureReading,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "•",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                        Text(
                                            text = "${stringResource(R.string.widget_rear_abbr)} ${pressureUnit.format(setupResult.dryResult.rear.pressureMbar)}",
                                            style = MaterialTheme.typography.pressureReading,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            } else {
                                // Pressions calculées selon les conditions de surface choisies dans les paramètres
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SimplifiedPressureBadge(
                                        surfaceLabel = "☀️ " + stringResource(R.string.overview_dry),
                                        frontPressure = pressureUnit.format(setupResult.dryResult.front.pressureMbar),
                                        rearPressure = pressureUnit.format(setupResult.dryResult.rear.pressureMbar),
                                        unitSymbol = pressureUnit.symbol,
                                        isHooklessWarning = setupResult.dryResult.hasHooklessWarning,
                                        isCompatWarning = setupResult.dryResult.hasCompatibilityWarning,
                                        isSidewallWarning = setupResult.dryResult.hasSidewallMaxWarning || setupResult.dryResult.hasSidewallMinWarning,
                                        dragText = dragText,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (showWetSurface) {
                                        SimplifiedPressureBadge(
                                            surfaceLabel = "💧 " + stringResource(R.string.overview_wet),
                                            frontPressure = pressureUnit.format(setupResult.wetResult.front.pressureMbar),
                                            rearPressure = pressureUnit.format(setupResult.wetResult.rear.pressureMbar),
                                            unitSymbol = pressureUnit.symbol,
                                            isHooklessWarning = setupResult.wetResult.hasHooklessWarning,
                                            isCompatWarning = setupResult.wetResult.hasCompatibilityWarning,
                                            isSidewallWarning = setupResult.wetResult.hasSidewallMaxWarning || setupResult.wetResult.hasSidewallMinWarning,
                                            dragText = dragText,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    if (showSnowSurface) {
                                        SimplifiedPressureBadge(
                                            surfaceLabel = "🟤 " + stringResource(R.string.overview_snow),
                                            frontPressure = pressureUnit.format(setupResult.snowResult.front.pressureMbar),
                                            rearPressure = pressureUnit.format(setupResult.snowResult.rear.pressureMbar),
                                            unitSymbol = pressureUnit.symbol,
                                            isHooklessWarning = setupResult.snowResult.hasHooklessWarning,
                                            isCompatWarning = setupResult.snowResult.hasCompatibilityWarning,
                                            isSidewallWarning = setupResult.snowResult.hasSidewallMaxWarning || setupResult.snowResult.hasSidewallMinWarning,
                                            dragText = dragText,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (bike.isDefault) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd),
                shape = RoundedCornerShape(bottomStart = 10.dp, topEnd = 14.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = stringResource(id = R.string.overview_badge_favorite),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SimplifiedPressureBadge(
    surfaceLabel: String,
    frontPressure: String,
    rearPressure: String,
    unitSymbol: String,
    isHooklessWarning: Boolean,
    isCompatWarning: Boolean = false,
    isSidewallWarning: Boolean = false,
    dragText: String? = null,
    modifier: Modifier = Modifier
) {
    SurfacePressureBadge(
        surfaceName = surfaceLabel,
        frontPressure = frontPressure,
        rearPressure = rearPressure,
        unitSymbol = unitSymbol,
        isHooklessWarning = isHooklessWarning,
        isCompatWarning = isCompatWarning,
        isSidewallWarning = isSidewallWarning,
        dragText = dragText,
        modifier = modifier
    )
}

