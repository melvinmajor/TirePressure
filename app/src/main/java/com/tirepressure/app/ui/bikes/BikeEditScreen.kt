package com.tirepressure.app.ui.bikes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import com.tirepressure.app.ui.components.ScrollTopFade
import com.tirepressure.app.ui.components.ScrollBottomFade
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.window.core.layout.WindowSizeClass
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tirepressure.app.R
import com.tirepressure.app.core.model.MassUnit
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.core.util.UnitConverter
import com.tirepressure.app.domain.calculator.PneumaticTirePressureCalculator
import com.tirepressure.app.domain.calculator.TirePressureValidator
import com.tirepressure.app.domain.model.*
import com.tirepressure.app.ui.bikes.ValidationJumpTarget
import kotlin.math.roundToInt
import com.tirepressure.app.domain.repository.BikeRepository
import com.tirepressure.app.domain.repository.PreferencesRepository
import com.tirepressure.app.ui.components.AppTooltipBox
import com.tirepressure.app.ui.components.LocalGlassBackdrop
import com.tirepressure.app.ui.components.LocalScreenGlassBackdrop
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import io.github.angelomarzocchi.glass.glassBackdrop
import io.github.angelomarzocchi.glass.rememberGlassBackdrop
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import io.github.angelomarzocchi.lumen.GlossCard
import io.github.angelomarzocchi.lumen.GlossCardColors
import io.github.angelomarzocchi.lumen.GlossCardDefaults
import io.github.angelomarzocchi.lumen.rememberBounceHaptics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.tirepressure.app.ui.components.AddSetupDialog
import com.tirepressure.app.ui.components.GlassAlertDialog
import com.tirepressure.app.ui.components.NumberInputField
import com.tirepressure.app.ui.components.PillSelector
import com.tirepressure.app.ui.components.getIcon
import androidx.compose.foundation.BorderStroke
import com.tirepressure.app.ui.components.SectionCard
import com.tirepressure.app.ui.components.WarningCard
import com.tirepressure.app.ui.components.YearInputField
import com.tirepressure.app.ui.components.LightMenuOverlayHost
import androidx.compose.ui.draw.clipToBounds
import com.tirepressure.app.ui.components.AppDropdownField
import com.tirepressure.app.ui.components.formatRimTypeDropdownTrailing
import com.tirepressure.app.ui.components.slowDropdownMarquee
import io.github.angelomarzocchi.lumen.LightMenuDivider
import io.github.angelomarzocchi.lumen.LightMenuEntry
import io.github.angelomarzocchi.lumen.LightMenuHeader
import io.github.angelomarzocchi.lumen.LightMenuItem
import com.tirepressure.app.ui.components.keepVisibleAboveKeyboard
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.draw.blur
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.tirepressure.app.ui.components.formatDecimal
import com.tirepressure.app.ui.theme.getCategoryColor
import com.tirepressure.app.ui.theme.getRideStyleColor
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty
import com.tirepressure.app.ui.overview.AddSetupDraft

private class VmState<T>(
    private val getter: () -> T,
    private val setter: (T) -> Unit
) : MutableState<T> {
    override var value: T
        get() = getter()
        set(v) = setter(v)
    override fun component1(): T = getter()
    override fun component2(): (T) -> Unit = setter
}

private fun <T> vmState(getter: () -> T, setter: (T) -> Unit): MutableState<T> =
    VmState(getter, setter)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun BikeEditScreen(
    bikeId: String,
    initialSetupId: String? = null,
    viewModel: BikeEditViewModel,
    preferencesRepository: PreferencesRepository,
    isDualPane: Boolean = false,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val massUnit by preferencesRepository.massUnitFlow.collectAsStateWithLifecycle(initialValue = MassUnit.KG)

    val defaultSetupName = stringResource(id = R.string.config_default_name)
    val defaultSetupPrefix = stringResource(id = R.string.setup_default_prefix)
    val riderWeightKg by preferencesRepository.riderWeightFlow.collectAsStateWithLifecycle(initialValue = 75.0)
    val pressureUnit by preferencesRepository.pressureUnitFlow.collectAsStateWithLifecycle(initialValue = PressureUnit.BAR)

    LaunchedEffect(bikeId, initialSetupId, massUnit) {
        viewModel.loadBikeIfNeeded(bikeId, massUnit, defaultSetupName, initialSetupId)
    }

    val isLoaded = state.isLoaded
    val currentId = state.currentId

    var name by remember(state, viewModel) { vmState({ state.name }, { viewModel.setName(it) }) }
    var brand by remember(state, viewModel) { vmState({ state.brand }, { viewModel.setBrand(it) }) }
    var model by remember(state, viewModel) { vmState({ state.model }, { viewModel.setModel(it) }) }
    var yearInput by remember(state, viewModel) { vmState({ state.yearInput }, { viewModel.setYearInput(it) }) }
    var frameSize by remember(state, viewModel) { vmState({ state.frameSize }, { viewModel.setFrameSize(it) }) }
    var bikeCategory by remember(state, viewModel) { vmState({ state.bikeCategory }, { viewModel.setBikeCategory(it) }) }
    var bikeWeightInput by remember(state, viewModel) { vmState({ state.bikeWeightInput }, { viewModel.setBikeWeightInput(it) }) }
    var isDefault by remember(state, viewModel) { vmState({ state.isDefault }, { viewModel.setIsDefault(it) }) }

    var isGeneralInfoExpanded by remember(state, viewModel) { vmState({ state.isGeneralInfoExpanded }, { viewModel.toggleGeneralInfoExpanded() }) }
    var isSetupsExpanded by remember(state, viewModel) { vmState({ state.isSetupsExpanded }, { viewModel.toggleSetupsExpanded() }) }
    var isDiameterExpanded by remember(state, viewModel) { vmState({ state.isDiameterExpanded }, { viewModel.toggleDiameterExpanded() }) }
    var isFrontWheelExpanded by remember(state, viewModel) { vmState({ state.isFrontWheelExpanded }, { viewModel.toggleFrontWheelExpanded() }) }
    var isRearWheelExpanded by remember(state, viewModel) { vmState({ state.isRearWheelExpanded }, { viewModel.toggleRearWheelExpanded() }) }

    var setups by remember(state, viewModel) { vmState({ state.setups }, { viewModel.updateSetups(it) }) }
    var selectedSetupIndex by remember(state, viewModel) { vmState({ state.selectedSetupIndex }, { viewModel.setSelectedSetupIndex(it) }) }
    var isSameWheels by remember(state, viewModel) { vmState({ state.isSameWheels }, { viewModel.setIsSameWheels(it) }) }

    var showAddSetupDialog by remember(state, viewModel) { vmState({ state.showAddSetupDialog }, { viewModel.setShowAddSetupDialog(it) }) }
    var showDeleteBikeConfirmation by remember(state, viewModel) { vmState({ state.showDeleteBikeConfirmation }, { viewModel.setShowDeleteBikeConfirmation(it) }) }
    var setupToDeleteId by remember(state, viewModel) { vmState({ state.setupToDeleteId }, { viewModel.setSetupToDeleteId(it) }) }
    val setupToDeleteConfirmation = setups.find { it.id == setupToDeleteId }

    var nameError by remember(state, viewModel) { vmState({ state.nameError }, { viewModel.setNameError(it) }) }

    val parentGlassBackdrop = LocalGlassBackdrop.current
    val nameRequiredErrorMsg = stringResource(id = R.string.bike_name_required_error)
    val isDeleteDialogOpen = showDeleteBikeConfirmation || setupToDeleteConfirmation != null || showAddSetupDialog
    val blurRadius by animateDpAsState(
        targetValue = if (isDeleteDialogOpen && parentGlassBackdrop == null) 14.dp else 0.dp,
        animationSpec = tween(250),
        label = "EditScreenDialogBlur"
    )

    BackHandler(enabled = !isDeleteDialogOpen) {
        viewModel.reset()
        onNavigateBack()
    }

    val localGlassBackdrop = rememberGlassBackdrop()
    val effectiveGlassBackdrop = parentGlassBackdrop ?: localGlassBackdrop

    val activeSetup = setups.getOrNull(selectedSetupIndex) ?: setups.firstOrNull() ?: WheelSetup(id = "default", name = "Default")
    val validationSummary = remember(state, massUnit) { state.validate(massUnit) }
    val hasRimTireMismatch = validationSummary.hasRimTireMismatch
    val hasBlockingValidationError = validationSummary.hasBlockingError
    val activeSetupErrors = validationSummary.errorsForSetup(selectedSetupIndex)
    val bikeWeightHasError = validationSummary.bikeWeightError != null
    val activeLuggageHasError = activeSetupErrors.any { it.field == "luggageWeight" }
    val activeFrontErrors = activeSetupErrors.filter { it.field.startsWith("front") }
    val activeRearErrors = activeSetupErrors.filter { it.field.startsWith("rear") }
    val listState = rememberLazyListState()
    val haptics = rememberBounceHaptics()
    val calculator = remember { PneumaticTirePressureCalculator() }
    val liveCalculationResult = remember(bikeCategory, bikeWeightInput, massUnit, activeSetup, riderWeightKg) {
        if (activeSetup.frontTire.widthMm <= 0.0 || activeSetup.rearTire.widthMm <= 0.0 ||
            activeSetup.frontWheel.innerRimWidthMm <= 0.0 || activeSetup.rearWheel.innerRimWidthMm <= 0.0
        ) {
            return@remember null
        }
        try {
            val weightKg = UnitConverter.toKg((bikeWeightInput.toDoubleOrNull() ?: 10.0).coerceAtLeast(1.0), massUnit)
            val effectiveStyle = activeSetup.getEffectiveRideStyle(bikeCategory)
            val input = PressureCalculationInput(
                riderWeightKg = riderWeightKg,
                bikeWeightKg = weightKg,
                luggageWeightKg = activeSetup.luggageWeightKg.coerceAtLeast(0.0),
                rideStyle = effectiveStyle,
                frontTire = activeSetup.frontTire,
                rearTire = activeSetup.rearTire,
                frontWheel = activeSetup.frontWheel,
                rearWheel = activeSetup.rearWheel,
                surfaceCondition = SurfaceCondition.DRY,
                pressureBiasPercent = activeSetup.pressureBiasPercent
            )
            calculator.calculate(input)
        } catch (e: Exception) {
            null
        }
    }
    val blockingBannerText = stringResource(
        id = if (validationSummary.hasNumericBoundsError) {
            R.string.bike_save_blocked_validation_bounds
        } else {
            R.string.bike_save_blocked_compat_mismatch
        }
    )
    val jumpToValidationIssue: () -> Unit = {
        haptics.bounce(0.85f, true)
        val target = viewModel.revealFirstValidationIssue(massUnit)
        val targetItemIndex = when (target) {
            ValidationJumpTarget.GeneralInfo -> 0
            is ValidationJumpTarget.SetupLuggage -> 1
            is ValidationJumpTarget.FrontWheel -> 3
            is ValidationJumpTarget.RearWheel -> 5
            null -> 3
        }
        coroutineScope.launch {
            listState.animateScrollToItem(targetItemIndex)
        }
    }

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
                            Text(
                                text = stringResource(if (bikeId == "new") R.string.bike_edit_title_new else R.string.bike_edit_title_edit),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.semantics { heading() }
                            )
                        },
                        navigationIcon = {
                            AppTooltipBox(
                                tooltip = stringResource(id = R.string.action_cancel),
                                showAbove = false
                            ) {
                                IconButton(
                                    onClick = {
                                        viewModel.reset()
                                        onNavigateBack()
                                    },
                                    modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(id = R.string.action_cancel))
                                }
                            }
                },
                actions = {
                    if (bikeId != "new") {
                        AppTooltipBox(
                            tooltip = stringResource(id = R.string.delete_bike_button),
                            showAbove = false
                        ) {
                            IconButton(
                                onClick = { showDeleteBikeConfirmation = true },
                                modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(id = R.string.delete_bike_button),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    AppTooltipBox(
                        tooltip = if (hasBlockingValidationError) blockingBannerText else stringResource(id = R.string.action_save),
                        showAbove = false
                    ) {
                        IconButton(
                            onClick = {
                                if (hasBlockingValidationError) {
                                    jumpToValidationIssue()
                                    return@IconButton
                                }
                                if (name.isBlank()) {
                                    nameError = nameRequiredErrorMsg
                                    isGeneralInfoExpanded = true
                                    coroutineScope.launch { listState.animateScrollToItem(0) }
                                    return@IconButton
                                }
                                viewModel.saveBike(
                                    massUnit = massUnit,
                                    nameRequiredError = nameRequiredErrorMsg,
                                    onSaved = onNavigateBack
                                )
                            },
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                        ) {
                            AnimatedContent(
                                targetState = hasBlockingValidationError,
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.72f, animationSpec = tween(220)) + fadeIn(tween(220)))
                                        .togetherWith(scaleOut(targetScale = 0.72f, animationSpec = tween(180)) + fadeOut(tween(180)))
                                },
                                label = "SaveActionIconTransition"
                            ) { blocked ->
                                if (blocked) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = blockingBannerText,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = stringResource(id = R.string.action_save)
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            if (isLoaded) {
                liveCalculationResult?.let { result ->
                    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

                    val accentGlossColors = GlossCardColors(
                        top = primaryColor,
                        middle = primaryColor,
                        bottom = primaryColor.copy(alpha = if (isDark) 0.88f else 0.82f),
                        slab = Color.White.copy(alpha = if (isDark) 0.35f else 0.50f),
                        content = onPrimaryColor,
                        shadow = primaryColor.copy(alpha = if (isDark) 0.45f else 0.25f),
                        contactShadow = Color.Black.copy(alpha = if (isDark) 0.30f else 0.15f)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlossCard(
                            modifier = Modifier
                                .widthIn(max = 728.dp)
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = if (isDark) 0.40f else 0.55f),
                                            Color.White.copy(alpha = if (isDark) 0.15f else 0.20f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = RoundedCornerShape(20.dp)
                                ),
                            shape = RoundedCornerShape(20.dp),
                            colors = accentGlossColors,
                            tiltOnTouch = true
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(id = R.string.bike_edit_live_preview_title),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = onPrimaryColor.copy(alpha = 0.82f),
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "${activeSetup.name} • ☀️ ${stringResource(R.string.overview_dry)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = onPrimaryColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = stringResource(R.string.widget_front_abbr),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = onPrimaryColor.copy(alpha = 0.82f),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${pressureUnit.format(result.front.pressureMbar)} ${pressureUnit.symbol}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = onPrimaryColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = stringResource(R.string.widget_rear_abbr),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = onPrimaryColor.copy(alpha = 0.82f),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${pressureUnit.format(result.rear.pressureMbar)} ${pressureUnit.symbol}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = onPrimaryColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                if (result.hasHooklessWarning) {
                                    val capBar = result.activeHooklessMaxThresholdBar
                                    val hooklessText = if (capBar != null) {
                                        val capLabel = "${pressureUnit.format(capBar * 1000.0)} ${pressureUnit.symbol}"
                                        stringResource(R.string.warning_hookless_capped_detail, capLabel)
                                    } else {
                                        stringResource(R.string.warning_badge_hookless)
                                    }
                                    WarningCard(
                                        message = hooklessText,
                                        compact = true
                                    )
                                }
                                if (result.hasSidewallMaxWarning) {
                                    val maxBar = result.activeSidewallMaxThresholdBar
                                    if (maxBar != null) {
                                        val maxLabel = "${pressureUnit.format(maxBar * 1000.0)} ${pressureUnit.symbol}"
                                        WarningCard(
                                            message = stringResource(R.string.warning_sidewall_max_capped, maxLabel),
                                            compact = true
                                        )
                                    }
                                }
                                if (result.hasSidewallMinWarning) {
                                    val minBar = result.activeSidewallMinThresholdBar
                                    if (minBar != null) {
                                        val minLabel = "${pressureUnit.format(minBar * 1000.0)} ${pressureUnit.symbol}"
                                        WarningCard(
                                            message = stringResource(R.string.warning_sidewall_min_raised, minLabel),
                                            compact = true
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (!isLoaded) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = hasBlockingValidationError,
                enter = expandVertically(tween(240, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(160))
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    WarningCard(
                        message = blockingBannerText,
                        compact = true,
                        onClick = jumpToValidationIssue
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
            // 1. Informations Générales (Réductible par défaut et non éditable pour un vélo existant)
            item {
                SectionCard(
                    title = stringResource(id = R.string.bike_general_info_section),
                    icon = Icons.AutoMirrored.Filled.DirectionsBike,
                    isCollapsible = true,
                    isExpanded = isGeneralInfoExpanded,
                    onToggleExpand = { isGeneralInfoExpanded = !isGeneralInfoExpanded },
                    hasError = bikeWeightHasError && bikeId == "new",
                    collapsedSummary = {
                        Text(
                            text = "${name.ifBlank { "..." }} • ${stringResource(id = bikeCategory.labelRes)} • $bikeWeightInput ${massUnit.symbol}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                ) {
                    if (bikeId != "new") {
                        // Notice expliquant que les caractéristiques partagées du vélo s'éditent via le menu d'accueil
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(id = R.string.bike_general_info_readonly_notice),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = name,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text(stringResource(id = R.string.bike_name_label)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = brand.ifBlank { "—" },
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(stringResource(id = R.string.bike_brand_label)) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = model.ifBlank { "—" },
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(stringResource(id = R.string.bike_model_label)) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = yearInput.ifBlank { "—" },
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(stringResource(id = R.string.bike_year_label)) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = frameSize.ifBlank { "—" },
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(stringResource(id = R.string.bike_size_label)) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = stringResource(id = bikeCategory.labelRes),
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(stringResource(id = R.string.bike_category_label)) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = "$bikeWeightInput ${massUnit.symbol}",
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(stringResource(id = R.string.bike_weight)) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        // Vélo neuf : Champs éditables
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                nameError = null
                            },
                            label = { Text(stringResource(id = R.string.bike_name_label)) },
                            placeholder = { Text(stringResource(id = R.string.bike_name_placeholder)) },
                            isError = nameError != null,
                            supportingText = { nameError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .keepVisibleAboveKeyboard()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Catégorie
                        val isLargeScreen = currentWindowAdaptiveInfoV2().windowSizeClass
                            .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.bike_category_label),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!isLargeScreen) {
                                Text(
                                    text = stringResource(id = bikeCategory.labelRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        PillSelector(
                            items = BikeCategory.entries,
                            selectedItem = bikeCategory,
                            iconProvider = { it.getIcon() },
                            onItemSelected = { newCat ->
                                bikeCategory = newCat
                                val catWeightInUserUnit = UnitConverter.fromKg(newCat.defaultWeightKg, massUnit)
                                bikeWeightInput = String.format(java.util.Locale.US, "%.1f", catWeightInUserUnit)
                                val updatedSetups = setups.mapIndexed { idx, s ->
                                    if (idx == 0 && s.rideStyle == null) {
                                        val defStyle = newCat.defaultRideStyle
                                        val validDiameters = WheelDiameter.getOptionsForStyle(defStyle)
                                        s.copy(
                                            frontTire = s.frontTire.copy(
                                                widthMm = defStyle.defaultTireWidthMm,
                                                isWidthInInches = defStyle.isMtbInches
                                            ),
                                            rearTire = s.rearTire.copy(
                                                widthMm = defStyle.defaultTireWidthMm,
                                                isWidthInInches = defStyle.isMtbInches
                                            ),
                                            frontWheel = s.frontWheel.copy(
                                                diameter = defStyle.defaultDiameter,
                                                innerRimWidthMm = defStyle.defaultInnerRimWidthMm,
                                                rimType = defStyle.defaultRimType
                                            ),
                                            rearWheel = s.rearWheel.copy(
                                                diameter = defStyle.defaultDiameter,
                                                innerRimWidthMm = defStyle.defaultInnerRimWidthMm,
                                                rimType = defStyle.defaultRimType
                                            )
                                        )
                                    } else s
                                }
                                setups = updatedSetups
                            },
                            labelProvider = { context.getString(it.labelRes) }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = brand,
                                onValueChange = { brand = it },
                                label = { Text(stringResource(id = R.string.bike_brand_label)) },
                                placeholder = { Text(stringResource(id = R.string.bike_brand_placeholder)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .keepVisibleAboveKeyboard()
                            )
                            OutlinedTextField(
                                value = model,
                                onValueChange = { model = it },
                                label = { Text(stringResource(id = R.string.bike_model_label)) },
                                placeholder = { Text(stringResource(id = R.string.bike_model_placeholder)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .keepVisibleAboveKeyboard()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            YearInputField(
                                value = yearInput,
                                onValueChange = { yearInput = it },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = frameSize,
                                onValueChange = { frameSize = it },
                                label = { Text(stringResource(id = R.string.bike_size_label)) },
                                placeholder = { Text(stringResource(id = R.string.bike_size_placeholder)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .keepVisibleAboveKeyboard()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val minBikeW = formatDecimal(UnitConverter.fromKg(TirePressureValidator.MIN_BIKE_WEIGHT_KG, massUnit), 1)
                        val maxBikeW = formatDecimal(UnitConverter.fromKg(TirePressureValidator.MAX_BIKE_WEIGHT_KG, massUnit), 1)
                        NumberInputField(
                            value = bikeWeightInput,
                            onValueChange = { bikeWeightInput = it },
                            label = stringResource(id = R.string.bike_weight),
                            suffix = massUnit.symbol,
                            isError = bikeWeightHasError,
                            errorMessage = if (bikeWeightHasError) {
                                stringResource(id = R.string.validation_bike_weight_range, minBikeW, maxBikeW, massUnit.symbol)
                            } else null
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = isDefault,
                                onCheckedChange = { isDefault = it }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(id = R.string.bike_is_default_checkbox),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // 2. Gestion des Configurations Multiples (Réductible)
            item {
                SectionCard(
                    title = stringResource(id = R.string.bike_setups_section_title, setups.size),
                    icon = Icons.Default.Settings,
                    subtitle = stringResource(id = R.string.bike_setups_section_desc),
                    isCollapsible = true,
                    isExpanded = isSetupsExpanded,
                    onToggleExpand = { isSetupsExpanded = !isSetupsExpanded },
                    hasError = activeLuggageHasError,
                    collapsedSummary = {
                        Text(
                            text = "${activeSetup.name} (${stringResource(activeSetup.getEffectiveRideStyle(bikeCategory).labelRes)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                ) {
                    // Sélecteur déroulant de configuration (lisible même avec de nombreux profils ou des noms longs)
                    val selectorUnitInch = stringResource(id = R.string.unit_inch_abbr)
                    val selectorUnitMm = stringResource(id = R.string.unit_mm)
                    val setupSelectorTitle = stringResource(id = R.string.bike_setup_selector_label)
                    val setupMenuEntries = listOf(
                        LightMenuHeader(
                            title = setupSelectorTitle,
                            subtitle = name.takeIf { it.isNotBlank() }
                        )
                    ) +
                        setups.mapIndexed { idx, setupItem ->
                            val itemStyle = setupItem.getEffectiveRideStyle(bikeCategory)
                            val frontWidthText = setupItem.frontTire.formatWidthWithUnit(
                                effectiveRideStyle = itemStyle,
                                inchUnitLabel = " $selectorUnitInch",
                                mmUnitLabel = selectorUnitMm
                            )
                            val rearWidthText = setupItem.rearTire.formatWidthWithUnit(
                                effectiveRideStyle = itemStyle,
                                inchUnitLabel = " $selectorUnitInch",
                                mmUnitLabel = selectorUnitMm
                            )
                            val itemLabel = if (setupItem.isDefault) "★ ${setupItem.name}" else setupItem.name
                            LightMenuItem(
                                label = itemLabel,
                                trailing = "$frontWidthText / $rearWidthText",
                                checked = idx == selectedSetupIndex,
                                onClick = { selectedSetupIndex = idx }
                            )
                        }
                    val activeEffStyle = activeSetup.getEffectiveRideStyle(bikeCategory)
                    val activeStyleColor = getRideStyleColor(activeEffStyle, bikeCategory)
                    val frontActiveLabel = activeSetup.frontTire.formatWidthWithUnit(
                        effectiveRideStyle = activeEffStyle,
                        inchUnitLabel = " $selectorUnitInch",
                        mmUnitLabel = selectorUnitMm
                    )
                    val rearActiveLabel = activeSetup.rearTire.formatWidthWithUnit(
                        effectiveRideStyle = activeEffStyle,
                        inchUnitLabel = " $selectorUnitInch",
                        mmUnitLabel = selectorUnitMm
                    )
                    Column {
                        Text(
                            text = setupSelectorTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AppDropdownField(
                            entries = setupMenuEntries,
                            value = if (activeSetup.isDefault) "★ ${activeSetup.name}" else activeSetup.name,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (activeSetup.isDefault) "★ ${activeSetup.name}" else activeSetup.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clipToBounds()
                                    .slowDropdownMarquee()
                            )
                            Text(
                                text = "${stringResource(id = activeEffStyle.labelRes)} • $frontActiveLabel / $rearActiveLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = activeStyleColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clipToBounds()
                                    .slowDropdownMarquee()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.startAddSetup(defaultSetupPrefix) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(id = R.string.action_add), maxLines = 1)
                        }

                        if (setups.size > 1) {
                            OutlinedButton(
                                onClick = { setupToDeleteId = activeSetup.id },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(id = R.string.action_delete), color = MaterialTheme.colorScheme.error, maxLines = 1)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = activeSetup.name,
                        onValueChange = { newName ->
                            setups = setups.mapIndexed { idx, s ->
                                if (idx == selectedSetupIndex) s.copy(name = newName) else s
                            }
                        },
                        label = { Text(stringResource(id = R.string.bike_setup_name_label)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .keepVisibleAboveKeyboard()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Discipline / Usage spécifique à ce profil
                    val currentSetupStyle = activeSetup.getEffectiveRideStyle(bikeCategory)
                    val styleHeaderTitle = stringResource(id = R.string.bike_setup_style_label)
                    val defaultCategoryName = stringResource(id = bikeCategory.labelRes)
                    val defaultStyleName = stringResource(id = bikeCategory.defaultRideStyle.labelRes)
                    val defaultOptionLabel = stringResource(id = R.string.bike_setup_style_default, defaultCategoryName, defaultStyleName)
                    val defaultBadgeLabel = stringResource(id = R.string.setup_default_badge)
                    val isDefaultStyleSelected = activeSetup.rideStyle == null
                    val styleMenuEntries = buildList<LightMenuEntry> {
                        add(LightMenuHeader(title = styleHeaderTitle))
                        add(
                            LightMenuItem(
                                label = defaultOptionLabel,
                                checked = isDefaultStyleSelected,
                                onClick = {
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) s.copy(rideStyle = null) else s
                                    }
                                }
                            )
                        )
                        add(LightMenuDivider)
                        RideStyle.entries.forEach { st ->
                            val stLabel = stringResource(id = st.labelRes)
                            add(
                                LightMenuItem(
                                    label = stLabel,
                                    trailing = if (st == bikeCategory.defaultRideStyle) defaultBadgeLabel else null,
                                    checked = !isDefaultStyleSelected && activeSetup.rideStyle == st,
                                    onClick = {
                                        setups = setups.mapIndexed { idx, s ->
                                            if (idx == selectedSetupIndex) s.copy(rideStyle = st) else s
                                        }
                                    }
                                )
                            )
                        }
                    }
                    Column {
                        Text(
                            text = styleHeaderTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val styleColor = getRideStyleColor(currentSetupStyle, bikeCategory)
                        val isDefaultStyle = activeSetup.rideStyle == null || activeSetup.rideStyle == bikeCategory.defaultRideStyle
                        AppDropdownField(
                            entries = styleMenuEntries,
                            value = stringResource(id = currentSetupStyle.labelRes),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = styleColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, styleColor.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = stringResource(id = currentSetupStyle.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = styleColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isDefaultStyle) {
                                    defaultOptionLabel
                                } else {
                                    stringResource(id = R.string.bike_setup_style_custom, stringResource(id = currentSetupStyle.labelRes))
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    var luggageWeightInput by rememberSaveable(selectedSetupIndex, activeSetup.id, massUnit) {
                        val currentLuggage = UnitConverter.fromKg(activeSetup.luggageWeightKg, massUnit)
                        mutableStateOf(formatDecimal(currentLuggage, 1))
                    }
                    LaunchedEffect(activeSetup.luggageWeightKg, massUnit) {
                        val typed = luggageWeightInput.toDoubleOrNull() ?: 0.0
                        val expected = UnitConverter.fromKg(activeSetup.luggageWeightKg, massUnit)
                        if (Math.abs(typed - expected) > 0.05) {
                            luggageWeightInput = formatDecimal(expected, 1)
                        }
                    }

                    val maxLuggageW = formatDecimal(UnitConverter.fromKg(TirePressureValidator.MAX_LUGGAGE_WEIGHT_KG, massUnit), 1)
                    NumberInputField(
                        value = luggageWeightInput,
                        onValueChange = { wStr ->
                            luggageWeightInput = wStr
                            val typedVal = if (wStr.isBlank()) 0.0 else (wStr.toDoubleOrNull() ?: 0.0)
                            val wKg = UnitConverter.toKg(typedVal, massUnit)
                            setups = setups.mapIndexed { idx, s ->
                                if (idx == selectedSetupIndex) s.copy(luggageWeightKg = wKg) else s
                            }
                        },
                        label = stringResource(id = R.string.luggage_weight),
                        suffix = massUnit.symbol,
                        isError = activeLuggageHasError,
                        errorMessage = if (activeLuggageHasError) {
                            stringResource(id = R.string.validation_luggage_weight_range, maxLuggageW, massUnit.symbol)
                        } else null
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Personal feel bias slider (-10% Plush .. 0% Balanced .. +10% Firm)
                    val currentBias = activeSetup.pressureBiasPercent.coerceIn(-10, 10)
                    val biasText = when {
                        currentBias > 0 -> "+$currentBias%"
                        else -> "$currentBias%"
                    }
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.setup_feel_bias_title),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (currentBias != 0) {
                                    Text(
                                        text = stringResource(id = R.string.setup_feel_bias_reset),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .pointerHoverIcon(PointerIcon.Hand)
                                            .clickable {
                                                haptics.press()
                                                setups = setups.mapIndexed { idx, s ->
                                                    if (idx == selectedSetupIndex) s.copy(pressureBiasPercent = 0) else s
                                                }
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = biasText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentBias != 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Slider(
                            value = currentBias.toFloat(),
                            onValueChange = { raw ->
                                val rounded = raw.roundToInt().coerceIn(-10, 10)
                                if (rounded != activeSetup.pressureBiasPercent) {
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) s.copy(pressureBiasPercent = rounded) else s
                                    }
                                }
                            },
                            valueRange = -10f..10f,
                            steps = 19,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(id = R.string.setup_feel_bias_plush),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(id = R.string.setup_feel_bias_balanced),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(id = R.string.setup_feel_bias_firm),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }


            // 3. Diamètre de Roue (Réductible, de la plus petite à la plus grande taille)
            item {
                SectionCard(
                    title = stringResource(id = R.string.wheel_diameter),
                    icon = Icons.Default.DonutLarge,
                    isCollapsible = true,
                    isExpanded = isDiameterExpanded,
                    onToggleExpand = { isDiameterExpanded = !isDiameterExpanded },
                    collapsedSummary = {
                        val currentSetupStyle = activeSetup.getEffectiveRideStyle(bikeCategory)
                        val fLabel = activeSetup.frontWheel.diameter.getLabelForStyle(currentSetupStyle)
                        val rLabel = activeSetup.rearWheel.diameter.getLabelForStyle(currentSetupStyle)
                        Text(
                            text = if (fLabel == rLabel) fLabel else "$fLabel / $rLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                ) {
                    val currentSetupStyle = activeSetup.getEffectiveRideStyle(bikeCategory)
                    val availableDiameters = WheelDiameter.getOptionsForStyle(currentSetupStyle)
                    val frontDiameter = if (activeSetup.frontWheel.diameter in availableDiameters)
                        activeSetup.frontWheel.diameter
                    else
                        availableDiameters.first()
                    val rearDiameter = if (activeSetup.rearWheel.diameter in availableDiameters)
                        activeSetup.rearWheel.diameter
                    else
                        availableDiameters.first()

                    val isMulletAllowed = (bikeCategory == BikeCategory.MTB || bikeCategory == BikeCategory.COMMUTE) && !isSameWheels

                    var isMulletMode by remember(selectedSetupIndex, activeSetup.frontWheel.diameter, activeSetup.rearWheel.diameter) {
                        mutableStateOf(isMulletAllowed && activeSetup.frontWheel.diameter != activeSetup.rearWheel.diameter)
                    }

                    if (isMulletAllowed) {
                        // Bascule Même taille vs Mullet / MX
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !isMulletMode,
                                onClick = {
                                    isMulletMode = false
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) {
                                            s.copy(rearWheel = s.rearWheel.copy(diameter = s.frontWheel.diameter))
                                        } else s
                                    }
                                },
                                label = { Text(stringResource(id = R.string.mullet_mode_same)) }
                            )
                            FilterChip(
                                selected = isMulletMode,
                                onClick = {
                                    isMulletMode = true
                                    if (frontDiameter == rearDiameter && availableDiameters.size > 1) {
                                        val secondDiam = availableDiameters.getOrNull(1) ?: rearDiameter
                                        setups = setups.mapIndexed { idx, s ->
                                            if (idx == selectedSetupIndex) {
                                                s.copy(rearWheel = s.rearWheel.copy(diameter = secondDiam))
                                            } else s
                                        }
                                    }
                                },
                                label = { Text(stringResource(id = R.string.mullet_mode_mixed)) }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    AnimatedContent(
                        targetState = isMulletMode && isMulletAllowed,
                        transitionSpec = {
                            expandVertically(animationSpec = tween(300, easing = FastOutSlowInEasing)) + fadeIn(tween(250)) togetherWith
                            shrinkVertically(animationSpec = tween(300, easing = FastOutSlowInEasing)) + fadeOut(tween(200))
                        },
                        label = "MulletDiameterTransition"
                    ) { mulletActive ->
                        if (!mulletActive) {
                            PillSelector(
                                items = availableDiameters,
                                selectedItem = frontDiameter,
                                onItemSelected = { newDiam ->
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) {
                                            s.copy(
                                                frontWheel = s.frontWheel.copy(diameter = newDiam),
                                                rearWheel = s.rearWheel.copy(diameter = newDiam)
                                            )
                                        } else s
                                    }
                                },
                                labelProvider = { it.getLabelForStyle(currentSetupStyle) },
                                captionProvider = { "${it.diameterMm.toInt()} mm" }
                            )
                        } else {
                            Column {
                                Text(
                                    text = stringResource(id = R.string.mullet_front_diameter),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                PillSelector(
                                    items = availableDiameters,
                                    selectedItem = frontDiameter,
                                    onItemSelected = { newDiam ->
                                        setups = setups.mapIndexed { idx, s ->
                                            if (idx == selectedSetupIndex) {
                                                s.copy(frontWheel = s.frontWheel.copy(diameter = newDiam))
                                            } else s
                                        }
                                    },
                                    labelProvider = { it.getLabelForStyle(currentSetupStyle) },
                                    captionProvider = { "${it.diameterMm.toInt()} mm" }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = stringResource(id = R.string.mullet_rear_diameter),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                PillSelector(
                                    items = availableDiameters,
                                    selectedItem = rearDiameter,
                                    onItemSelected = { newDiam ->
                                        setups = setups.mapIndexed { idx, s ->
                                            if (idx == selectedSetupIndex) {
                                                s.copy(rearWheel = s.rearWheel.copy(diameter = newDiam))
                                            } else s
                                        }
                                    },
                                    labelProvider = { it.getLabelForStyle(currentSetupStyle) },
                                    captionProvider = { "${it.diameterMm.toInt()} mm" }
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(id = R.string.mullet_badge),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 4. Roue Avant (Réductible)
            item {
                SectionCard(
                    title = stringResource(id = R.string.wheel_front),
                    icon = Icons.Default.DonutLarge,
                    isCollapsible = true,
                    isExpanded = isFrontWheelExpanded,
                    onToggleExpand = { isFrontWheelExpanded = !isFrontWheelExpanded },
                    hasError = liveCalculationResult?.front?.isIncompatibleRimTire == true || activeFrontErrors.isNotEmpty(),
                    collapsedSummary = {
                        val cStr = stringResource(id = activeSetup.frontTire.casing.labelRes)
                        val rStr = stringResource(id = activeSetup.frontWheel.rimType.labelRes)
                        val widthText = activeSetup.frontTire.formatWidthWithUnit(
                            effectiveRideStyle = activeSetup.getEffectiveRideStyle(bikeCategory),
                            inchUnitLabel = " ${stringResource(id = R.string.unit_inch_abbr)}",
                            mmUnitLabel = stringResource(id = R.string.unit_mm)
                        )
                        Text(
                            text = "$widthText • $rStr • $cStr",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                ) {
                    WheelTireFormBlock(
                        wheelKey = "${activeSetup.id}_front",
                        tireWidthMm = activeSetup.frontTire.widthMm,
                        isInchUnit = activeSetup.frontTire.resolveUseInches(activeSetup.getEffectiveRideStyle(bikeCategory)),
                        onIsInchUnitChange = { useInch ->
                            setups = setups.mapIndexed { idx, s ->
                                if (idx == selectedSetupIndex) {
                                    s.copy(
                                        frontTire = s.frontTire.copy(isWidthInInches = useInch),
                                        rearTire = if (isSameWheels) s.rearTire.copy(isWidthInInches = useInch) else s.rearTire
                                    )
                                } else s
                            }
                        },
                        onTireWidthChangeMm = { w ->
                            setups = setups.mapIndexed { idx, s ->
                                if (idx == selectedSetupIndex) {
                                    s.copy(
                                        frontTire = s.frontTire.copy(widthMm = w),
                                        rearTire = if (isSameWheels) s.rearTire.copy(widthMm = w) else s.rearTire
                                    )
                                } else s
                            }
                        },
                        innerRimWidthMm = activeSetup.frontWheel.innerRimWidthMm,
                        onInnerRimWidthChangeMm = { r ->
                            setups = setups.mapIndexed { idx, s ->
                                if (idx == selectedSetupIndex) {
                                    s.copy(
                                        frontWheel = s.frontWheel.copy(innerRimWidthMm = r),
                                        rearWheel = if (isSameWheels) s.rearWheel.copy(innerRimWidthMm = r) else s.rearWheel
                                    )
                                } else s
                            }
                        },
                        rimType = activeSetup.frontWheel.rimType,
                        pressureUnit = pressureUnit,
                        onRimTypeChange = { rt ->
                            setups = setups.mapIndexed { idx, s ->
                                if (idx == selectedSetupIndex) {
                                    s.copy(
                                        frontWheel = s.frontWheel.copy(rimType = rt),
                                        rearWheel = if (isSameWheels) s.rearWheel.copy(rimType = rt) else s.rearWheel
                                    )
                                } else s
                            }
                        },
                        casing = activeSetup.frontTire.casing,
                        onCasingChange = { c ->
                            setups = setups.mapIndexed { idx, s ->
                                if (idx == selectedSetupIndex) {
                                    s.copy(
                                        frontTire = s.frontTire.copy(casing = c),
                                        rearTire = if (isSameWheels) s.rearTire.copy(casing = c) else s.rearTire
                                    )
                                } else s
                            }
                        },
                        minPressureBar = activeSetup.frontTire.minPressureBar,
                        maxPressureBar = activeSetup.frontTire.maxPressureBar,
                        onMinPressureBarChange = { newMin ->
                            setups = setups.mapIndexed { idx, s ->
                                if (idx == selectedSetupIndex) {
                                    s.copy(
                                        frontTire = s.frontTire.copy(minPressureBar = newMin),
                                        rearTire = if (isSameWheels) s.rearTire.copy(minPressureBar = newMin) else s.rearTire
                                    )
                                } else s
                            }
                        },
                        onMaxPressureBarChange = { newMax ->
                            setups = setups.mapIndexed { idx, s ->
                                if (idx == selectedSetupIndex) {
                                    s.copy(
                                        frontTire = s.frontTire.copy(maxPressureBar = newMax),
                                        rearTire = if (isSameWheels) s.rearTire.copy(maxPressureBar = newMax) else s.rearTire
                                    )
                                } else s
                            }
                        },
                        validationErrors = activeFrontErrors,
                        wheelResult = liveCalculationResult?.front
                    )
                }
            }

            // Bascule Roue arrière identique à l'avant
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.bike_same_wheels_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(id = R.string.bike_same_wheels_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Switch(
                            checked = isSameWheels,
                            onCheckedChange = { checked ->
                                isSameWheels = checked
                                if (checked) {
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) {
                                            s.copy(
                                                rearTire = s.frontTire,
                                                rearWheel = s.frontWheel
                                            )
                                        } else s
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // 5. Roue Arrière (Réductible si indépendante, ou badge synchronisé)
            item {
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isSameWheels,
                    enter = expandVertically(tween(300, easing = FastOutSlowInEasing)) + fadeIn(tween(250)),
                    exit = shrinkVertically(tween(300, easing = FastOutSlowInEasing)) + fadeOut(tween(200))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                setups = setups.mapIndexed { idx, s ->
                                    if (idx == selectedSetupIndex) {
                                        s.copy(
                                            rearTire = s.frontTire,
                                            rearWheel = s.frontWheel
                                        )
                                    } else s
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(id = R.string.copy_front_to_rear))
                        }

                        SectionCard(
                            title = stringResource(id = R.string.wheel_rear),
                            icon = Icons.Default.DonutLarge,
                            isCollapsible = true,
                            isExpanded = isRearWheelExpanded,
                            onToggleExpand = { isRearWheelExpanded = !isRearWheelExpanded },
                            hasError = liveCalculationResult?.rear?.isIncompatibleRimTire == true || activeRearErrors.isNotEmpty(),
                            collapsedSummary = {
                                val cStr = stringResource(id = activeSetup.rearTire.casing.labelRes)
                                val rStr = stringResource(id = activeSetup.rearWheel.rimType.labelRes)
                                val widthText = activeSetup.rearTire.formatWidthWithUnit(
                                    effectiveRideStyle = activeSetup.getEffectiveRideStyle(bikeCategory),
                                    inchUnitLabel = " ${stringResource(id = R.string.unit_inch_abbr)}",
                                    mmUnitLabel = stringResource(id = R.string.unit_mm)
                                )
                                Text(
                                    text = "$widthText • $rStr • $cStr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        ) {
                            WheelTireFormBlock(
                                wheelKey = "${activeSetup.id}_rear",
                                tireWidthMm = activeSetup.rearTire.widthMm,
                                isInchUnit = activeSetup.rearTire.resolveUseInches(activeSetup.getEffectiveRideStyle(bikeCategory)),
                                onIsInchUnitChange = { useInch ->
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) {
                                            s.copy(rearTire = s.rearTire.copy(isWidthInInches = useInch))
                                        } else s
                                    }
                                },
                                onTireWidthChangeMm = { w ->
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) s.copy(rearTire = s.rearTire.copy(widthMm = w)) else s
                                    }
                                },
                                innerRimWidthMm = activeSetup.rearWheel.innerRimWidthMm,
                                onInnerRimWidthChangeMm = { r ->
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) s.copy(rearWheel = s.rearWheel.copy(innerRimWidthMm = r)) else s
                                    }
                                },
                                rimType = activeSetup.rearWheel.rimType,
                                pressureUnit = pressureUnit,
                                onRimTypeChange = { rt ->
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) s.copy(rearWheel = s.rearWheel.copy(rimType = rt)) else s
                                    }
                                },
                                casing = activeSetup.rearTire.casing,
                                onCasingChange = { c ->
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) s.copy(rearTire = s.rearTire.copy(casing = c)) else s
                                    }
                                },
                                minPressureBar = activeSetup.rearTire.minPressureBar,
                                maxPressureBar = activeSetup.rearTire.maxPressureBar,
                                onMinPressureBarChange = { newMin ->
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) s.copy(rearTire = s.rearTire.copy(minPressureBar = newMin)) else s
                                    }
                                },
                                onMaxPressureBarChange = { newMax ->
                                    setups = setups.mapIndexed { idx, s ->
                                        if (idx == selectedSetupIndex) s.copy(rearTire = s.rearTire.copy(maxPressureBar = newMax)) else s
                                    }
                                },
                                validationErrors = activeRearErrors,
                                wheelResult = liveCalculationResult?.rear
                            )
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = isSameWheels,
                    enter = expandVertically(tween(300, easing = FastOutSlowInEasing)) + fadeIn(tween(250)),
                    exit = shrinkVertically(tween(300, easing = FastOutSlowInEasing)) + fadeOut(tween(200))
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(id = R.string.bike_same_wheels_badge),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

        }

        ScrollTopFade(visible = listState.canScrollBackward)
        ScrollBottomFade(
            visible = listState.canScrollForward,
            showIndicator = true,
            indicatorText = stringResource(id = R.string.settings_scroll_more)
        )
        }
    }
}

    if (showDeleteBikeConfirmation) {
        GlassAlertDialog(
            onDismissRequest = { showDeleteBikeConfirmation = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text(stringResource(R.string.delete_bike_dialog_title)) },
            text = { Text(stringResource(R.string.delete_bike_dialog_msg, name.ifBlank { stringResource(R.string.overview_title) })) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteBike(onNavigateBack)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteBikeConfirmation = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    setupToDeleteConfirmation?.let { setupToDel ->
        GlassAlertDialog(
            onDismissRequest = { setupToDeleteId = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text(stringResource(R.string.delete_setup_dialog_title)) },
            text = { Text(stringResource(R.string.delete_setup_dialog_msg, setupToDel.name)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.confirmDeleteSetup()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { setupToDeleteId = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showAddSetupDialog) {
        val currentBikeWeightKg = UnitConverter.toKg(bikeWeightInput.toDoubleOrNull() ?: UnitConverter.fromKg(8.0, massUnit), massUnit)
        val draft = state.addSetupDraft ?: AddSetupDraft(
            bikeId = currentId,
            bikeName = name.ifBlank { stringResource(R.string.overview_title) },
            bikeWeightKg = currentBikeWeightKg,
            bikeCategory = bikeCategory,
            setupName = "$defaultSetupPrefix ${setups.size + 1}",
            useExistingTemplate = setups.isNotEmpty(),
            selectedTemplateIndex = 0,
            setupRideStyle = if (setups.isNotEmpty()) setups[0].getEffectiveRideStyle(bikeCategory) else bikeCategory.defaultRideStyle
        )
        AddSetupDialog(
            draft = draft,
            existingSetups = setups,
            massUnit = massUnit,
            onDraftChange = { viewModel.updateAddSetupDraft(it) },
            onDismiss = { viewModel.cancelAddSetup() },
            onConfirm = { newSetupName, templateSetup, overrideRideStyle ->
                viewModel.confirmAddSetup(newSetupName, templateSetup, overrideRideStyle, defaultSetupPrefix)
            }
        )
    }
        }
        }
    }
}

@Composable
private fun WheelTireFormBlock(
    wheelKey: String,
    tireWidthMm: Double,
    isInchUnit: Boolean,
    onIsInchUnitChange: (Boolean) -> Unit,
    onTireWidthChangeMm: (Double) -> Unit,
    innerRimWidthMm: Double,
    onInnerRimWidthChangeMm: (Double) -> Unit,
    rimType: RimType,
    pressureUnit: PressureUnit,
    onRimTypeChange: (RimType) -> Unit,
    casing: TireCasing,
    onCasingChange: (TireCasing) -> Unit,
    minPressureBar: Double? = null,
    maxPressureBar: Double? = null,
    onMinPressureBarChange: (Double?) -> Unit = {},
    onMaxPressureBarChange: (Double?) -> Unit = {},
    validationErrors: List<ValidationError> = emptyList(),
    wheelResult: WheelPressureResult? = null
) {
    var tireTextInput by rememberSaveable(wheelKey) {
        val str = if (isInchUnit) {
            UnitConverter.formatDecimal(tireWidthMm / 25.4, 2)
        } else {
            UnitConverter.formatDecimal(tireWidthMm, 2)
        }
        mutableStateOf(str)
    }

    var innerRimTextInput by rememberSaveable(wheelKey) {
        mutableStateOf(UnitConverter.formatDecimal(innerRimWidthMm, 2))
    }

    var minSidewallText by rememberSaveable(wheelKey, pressureUnit) {
        mutableStateOf(minPressureBar?.let { pressureUnit.format(it * 1000.0) } ?: "")
    }
    var maxSidewallText by rememberSaveable(wheelKey, pressureUnit) {
        mutableStateOf(maxPressureBar?.let { pressureUnit.format(it * 1000.0) } ?: "")
    }

    LaunchedEffect(minPressureBar, pressureUnit) {
        val typedBar = minSidewallText.toDoubleOrNull()?.let { UnitConverter.toMbar(it, pressureUnit) / 1000.0 }
        if (minPressureBar == null && minSidewallText.isNotBlank() && typedBar != null) {
            minSidewallText = ""
        } else if (minPressureBar != null && (typedBar == null || Math.abs(typedBar - minPressureBar) > 0.02)) {
            minSidewallText = pressureUnit.format(minPressureBar * 1000.0)
        }
    }
    LaunchedEffect(maxPressureBar, pressureUnit) {
        val typedBar = maxSidewallText.toDoubleOrNull()?.let { UnitConverter.toMbar(it, pressureUnit) / 1000.0 }
        if (maxPressureBar == null && maxSidewallText.isNotBlank() && typedBar != null) {
            maxSidewallText = ""
        } else if (maxPressureBar != null && (typedBar == null || Math.abs(typedBar - maxPressureBar) > 0.02)) {
            maxSidewallText = pressureUnit.format(maxPressureBar * 1000.0)
        }
    }

    // Synchronisation de la valeur de pneu externe uniquement lors d'un vrai changement externe (ex: preset, copie, changement d'unité)
    LaunchedEffect(tireWidthMm, isInchUnit) {
        val typedNum = tireTextInput.toDoubleOrNull()
        val typedMm = if (typedNum != null) {
            if (isInchUnit) typedNum * 25.4 else typedNum
        } else null

        if (typedMm == null || Math.abs(typedMm - tireWidthMm) > 0.02) {
            tireTextInput = if (isInchUnit) {
                UnitConverter.formatDecimal(tireWidthMm / 25.4, 2)
            } else {
                UnitConverter.formatDecimal(tireWidthMm, 2)
            }
        }
    }

    // Synchronisation de la largeur interne de jante externe
    LaunchedEffect(innerRimWidthMm) {
        val typedNum = innerRimTextInput.toDoubleOrNull()
        if (typedNum == null || Math.abs(typedNum - innerRimWidthMm) > 0.02) {
            innerRimTextInput = UnitConverter.formatDecimal(innerRimWidthMm, 2)
        }
    }

    val isCompatMismatch = wheelResult?.isIncompatibleRimTire == true
    val tireWidthError = validationErrors.firstOrNull { it.field.endsWith("TireWidth") }
    val rimWidthError = validationErrors.firstOrNull { it.field.endsWith("RimWidth") }
    val sidewallError = validationErrors.firstOrNull { it.field.endsWith("SidewallPressure") }
    val tireIsError = isCompatMismatch || tireWidthError != null
    val rimIsError = isCompatMismatch || rimWidthError != null
    val sidewallIsError = sidewallError != null

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // En-tête avec sélecteur d'unité de largeur (mm ou pouces) - Persiste dans TireConfig.isWidthInInches
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (tireIsError) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = stringResource(id = R.string.warning_title),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = stringResource(id = R.string.tire_width),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (tireIsError) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (tireIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = !isInchUnit,
                    onClick = {
                        if (isInchUnit) {
                            onIsInchUnitChange(false)
                            tireTextInput = UnitConverter.formatDecimal(tireWidthMm, 2)
                        }
                    },
                    label = { Text(stringResource(id = R.string.unit_mm), style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(28.dp)
                )
                FilterChip(
                    selected = isInchUnit,
                    onClick = {
                        if (!isInchUnit) {
                            onIsInchUnitChange(true)
                            tireTextInput = UnitConverter.formatDecimal(tireWidthMm / 25.4, 2)
                        }
                    },
                    label = { Text(stringResource(id = R.string.unit_inch), style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(28.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tireRangeMsg = tireWidthError?.let {
                val minT = if (isInchUnit) formatDecimal(TirePressureValidator.MIN_TIRE_WIDTH_MM / 25.4, 2) else formatDecimal(TirePressureValidator.MIN_TIRE_WIDTH_MM, 0)
                val maxT = if (isInchUnit) formatDecimal(TirePressureValidator.MAX_TIRE_WIDTH_MM / 25.4, 2) else formatDecimal(TirePressureValidator.MAX_TIRE_WIDTH_MM, 0)
                val unit = if (isInchUnit) stringResource(id = R.string.unit_inch_abbr) else stringResource(id = R.string.unit_mm)
                stringResource(id = R.string.validation_tire_width_range, minT, maxT, unit)
            }
            val rimRangeMsg = rimWidthError?.let { err ->
                if (err.code == ValidationErrorCode.RIM_WIDER_THAN_TIRE) {
                    stringResource(id = R.string.validation_rim_wider_than_tire)
                } else {
                    stringResource(
                        id = R.string.validation_rim_width_range,
                        formatDecimal(TirePressureValidator.MIN_RIM_WIDTH_MM, 0),
                        formatDecimal(TirePressureValidator.MAX_RIM_WIDTH_MM, 0)
                    )
                }
            }
            NumberInputField(
                value = tireTextInput,
                onValueChange = { newVal ->
                    tireTextInput = newVal
                    val num = newVal.toDoubleOrNull()
                    if (num != null && num >= 0.0) {
                        val mm = if (isInchUnit) UnitConverter.round(num * 25.4, 4) else num
                        onTireWidthChangeMm(mm)
                    } else if (newVal.isBlank()) {
                        onTireWidthChangeMm(0.0)
                    }
                },
                label = if (isInchUnit) "${stringResource(id = R.string.tire_width)} (${stringResource(id = R.string.unit_inch_abbr)})" else "${stringResource(id = R.string.tire_width)} (mm)",
                suffix = if (isInchUnit) "\"" else "mm",
                isError = tireIsError,
                errorMessage = tireRangeMsg,
                modifier = Modifier.weight(1f)
            )
            NumberInputField(
                value = innerRimTextInput,
                onValueChange = { newVal ->
                    innerRimTextInput = newVal
                    val num = newVal.toDoubleOrNull()
                    if (num != null && num >= 0.0) {
                        onInnerRimWidthChangeMm(num)
                    } else if (newVal.isBlank()) {
                        onInnerRimWidthChangeMm(0.0)
                    }
                },
                label = stringResource(id = R.string.inner_rim_width),
                suffix = "mm",
                isError = rimIsError,
                errorMessage = rimRangeMsg,
                modifier = Modifier.weight(1f)
            )
        }

        if (wheelResult?.hasAnyWarning == true) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (wheelResult.isIncompatibleRimTire) {
                    val compatMsg = if (rimType == RimType.WIDE_AERO_HOOKLESS && innerRimWidthMm < 25.0) {
                        stringResource(R.string.warning_compat_wide_aero)
                    } else {
                        val minMm = wheelResult.compatibleTireMinMm?.let { formatDecimal(it, 1) } ?: "—"
                        val maxMm = wheelResult.compatibleTireMaxMm?.let { formatDecimal(it, 1) } ?: "—"
                        stringResource(R.string.warning_compat_detail, minMm, maxMm)
                    }
                    WarningCard(
                        message = compatMsg,
                        compact = true
                    )
                }
                if (wheelResult.isHooklessExceeded) {
                    val capBar = wheelResult.hooklessMaxThresholdBar
                    val hooklessMsg = if (capBar != null) {
                        stringResource(
                            R.string.warning_hookless_capped_detail,
                            "${pressureUnit.format(capBar * 1000.0)} ${pressureUnit.symbol}"
                        )
                    } else {
                        stringResource(R.string.warning_badge_hookless)
                    }
                    WarningCard(
                        message = hooklessMsg,
                        compact = true
                    )
                }
                if (wheelResult.isSidewallMaxExceeded && wheelResult.sidewallMaxBar != null) {
                    WarningCard(
                        message = stringResource(
                            R.string.warning_sidewall_max_capped,
                            "${pressureUnit.format(wheelResult.sidewallMaxBar * 1000.0)} ${pressureUnit.symbol}"
                        ),
                        compact = true
                    )
                }
                if (wheelResult.isSidewallMinUnderflow && wheelResult.sidewallMinBar != null) {
                    WarningCard(
                        message = stringResource(
                            R.string.warning_sidewall_min_raised,
                            "${pressureUnit.format(wheelResult.sidewallMinBar * 1000.0)} ${pressureUnit.symbol}"
                        ),
                        compact = true
                    )
                }
            }
        }

        val tubelessBadge = stringResource(id = R.string.rim_tubeless_badge)

        // Type de jante
        Column {
            val rimHeaderTitle = stringResource(id = R.string.rim_type)
            val rimMenuEntries = listOf(LightMenuHeader(title = rimHeaderTitle)) +
                RimType.entries.map { type ->
                    LightMenuItem(
                        label = stringResource(id = type.labelRes),
                        trailing = formatRimTypeDropdownTrailing(type, pressureUnit, tubelessBadge),
                        checked = type == rimType,
                        onClick = { onRimTypeChange(type) }
                    )
                }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (isCompatMismatch) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = stringResource(id = R.string.warning_title),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = rimHeaderTitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isCompatMismatch) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isCompatMismatch) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            AppDropdownField(
                entries = rimMenuEntries,
                value = stringResource(id = rimType.labelRes),
                isError = isCompatMismatch,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Carcasse du pneu
        Column {
            val casingHeaderTitle = stringResource(id = R.string.tire_casing)
            val casingMenuEntries = listOf(LightMenuHeader(title = casingHeaderTitle)) +
                TireCasing.entries.map { c ->
                    LightMenuItem(
                        label = stringResource(id = c.labelRes),
                        checked = c == casing,
                        onClick = { onCasingChange(c) }
                    )
                }
            Text(
                text = casingHeaderTitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            AppDropdownField(
                entries = casingMenuEntries,
                value = stringResource(id = casing.labelRes),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Optional printed tire sidewall Min / Max limits
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (sidewallIsError) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = stringResource(id = R.string.warning_title),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = stringResource(id = R.string.tire_sidewall_limits_title),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (sidewallIsError) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (sidewallIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NumberInputField(
                    value = minSidewallText,
                    onValueChange = { newVal ->
                        minSidewallText = newVal
                        if (newVal.isBlank()) {
                            onMinPressureBarChange(null)
                        } else {
                            val num = newVal.toDoubleOrNull()
                            if (num != null) {
                                onMinPressureBarChange(UnitConverter.toMbar(num, pressureUnit) / 1000.0)
                            }
                        }
                    },
                    label = stringResource(id = R.string.tire_sidewall_min_label),
                    suffix = pressureUnit.symbol,
                    isError = sidewallIsError,
                    modifier = Modifier.weight(1f)
                )
                NumberInputField(
                    value = maxSidewallText,
                    onValueChange = { newVal ->
                        maxSidewallText = newVal
                        if (newVal.isBlank()) {
                            onMaxPressureBarChange(null)
                        } else {
                            val num = newVal.toDoubleOrNull()
                            if (num != null) {
                                onMaxPressureBarChange(UnitConverter.toMbar(num, pressureUnit) / 1000.0)
                            }
                        }
                    },
                    label = stringResource(id = R.string.tire_sidewall_max_label),
                    suffix = pressureUnit.symbol,
                    isError = sidewallIsError,
                    modifier = Modifier.weight(1f)
                )
            }
            if (sidewallError != null) {
                Spacer(modifier = Modifier.height(4.dp))
                val msg = if (sidewallError.code == ValidationErrorCode.SIDEWALL_MIN_GE_MAX) {
                    stringResource(id = R.string.validation_sidewall_min_ge_max)
                } else {
                    val minP = pressureUnit.format(TirePressureValidator.MIN_SIDEWALL_BAR * 1000.0)
                    val maxP = pressureUnit.format(TirePressureValidator.MAX_SIDEWALL_BAR * 1000.0)
                    stringResource(id = R.string.validation_sidewall_pressure_range, minP, maxP, pressureUnit.symbol)
                }
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}
