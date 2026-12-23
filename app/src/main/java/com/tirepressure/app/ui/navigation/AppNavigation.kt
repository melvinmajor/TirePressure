package com.tirepressure.app.ui.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.HingePolicy
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.window.core.layout.WindowSizeClass
import com.tirepressure.app.R
import com.tirepressure.app.ShortcutNavigationRequest
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.shortcut.AppShortcutActions
import com.tirepressure.app.shortcut.AppShortcutManager
import com.tirepressure.app.core.model.TwoPaneSplitRatio
import com.tirepressure.app.domain.repository.BikeRepository
import com.tirepressure.app.domain.repository.PreferencesRepository
import com.tirepressure.app.ui.bikes.BikeEditScreen
import com.tirepressure.app.ui.bikes.BikeEditViewModel
import com.tirepressure.app.ui.components.GlassAlertDialog
import com.tirepressure.app.ui.components.KeyboardShortcutsDialog
import com.tirepressure.app.ui.components.LocalGlassBackdrop
import com.tirepressure.app.ui.info.AppInfoScreen
import com.tirepressure.app.ui.onboarding.OnboardingScreen
import com.tirepressure.app.ui.overview.OverviewScreen
import com.tirepressure.app.ui.overview.OverviewViewModel
import com.tirepressure.app.ui.overview.TabletopWorkshopScreen
import com.tirepressure.app.ui.overview.copySetupPressuresToClipboard
import com.tirepressure.app.ui.settings.SettingsScreen
import com.tirepressure.app.ui.settings.SettingsViewModel
import io.github.angelomarzocchi.flight.FlightHost
import io.github.angelomarzocchi.flight.FlightNavDisplay
import io.github.angelomarzocchi.glass.glassBackdrop
import io.github.angelomarzocchi.glass.rememberGlassBackdrop
import io.github.angelomarzocchi.lumen.rememberBounceHaptics

internal fun shouldConfirmUnsavedBeforeWorkshop(
    currentDetailScreen: Screen?,
    hasUnsavedBikeEdits: Boolean
): Boolean = currentDetailScreen is Screen.BikeEdit && hasUnsavedBikeEdits

/**
 * Computes the Material 3 Adaptive [PaneScaffoldDirective] tailored to the device form factor,
 * orientation, and physical [HingeInfo]:
 * - Portrait orientation (`isPortrait`), phones (Compact width < 600dp or Compact height < 480dp),
 *   folded outer displays, half-folded tabletop postures, and horizontal separating/occluding hinges
 *   always use a 1-partition layout (`maxHorizontalPartitions = 1`).
 * - Landscape unfolded foldables, tablets, and desktop windows (width >= 600dp AND height >= 480dp,
 *   without horizontal hinge occlusion or tabletop posture) use a 2-partition List-Detail layout
 *   (`maxHorizontalPartitions = 2`, clamping extra-large 3-partition defaults to 2 partitions).
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun computeAdaptivePaneDirective(
    windowAdaptiveInfo: WindowAdaptiveInfo,
    isPortrait: Boolean = false,
    hasActiveDetailPane: Boolean = true
): PaneScaffoldDirective {
    val isCompactHeight = !windowAdaptiveInfo.windowSizeClass.isHeightAtLeastBreakpoint(
        WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND
    )
    val isTabletop = windowAdaptiveInfo.windowPosture.isTabletop
    val hinges: List<HingeInfo> = windowAdaptiveInfo.windowPosture.hingeList
    val hasHorizontalSeparatingHinge = hinges.any { !it.isVertical && (it.isSeparating || it.isOccluding) }

    return if (!hasActiveDetailPane || isPortrait || isCompactHeight || isTabletop || hasHorizontalSeparatingHinge) {
        calculatePaneScaffoldDirective(
            windowAdaptiveInfo = windowAdaptiveInfo,
            verticalHingePolicy = HingePolicy.NeverAvoid
        ).copy(
            maxHorizontalPartitions = 1,
            maxVerticalPartitions = 1,
            excludedBounds = emptyList()
        )
    } else {
        val baseDirective = calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(
            windowAdaptiveInfo = windowAdaptiveInfo,
            verticalHingePolicy = HingePolicy.AvoidSeparating
        )
        baseDirective.copy(
            maxHorizontalPartitions = baseDirective.maxHorizontalPartitions.coerceAtMost(2),
            maxVerticalPartitions = 1
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun isTabletopPostureActive(windowAdaptiveInfo: WindowAdaptiveInfo): Boolean =
    windowAdaptiveInfo.windowPosture.isTabletop ||
        windowAdaptiveInfo.windowPosture.hingeList.any {
            !it.isVertical && !it.isFlat && (it.isSeparating || it.isOccluding)
        }

internal fun isStrictlyPortraitOrientation(screenWidthDp: Int, screenHeightDp: Int): Boolean =
    screenHeightDp > screenWidthDp

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Resolves the active 2-partition split ratio using [HingeInfo] and device foldable capability:
 * - If the user explicitly selected a ratio in Settings (`isUserOverridden == true`), honor their choice.
 * - Otherwise, if running on a foldable device (detected via `windowPosture.hingeList` [HingeInfo] or
 *   hinge sensor capability), default to `50% – 50%` ([TwoPaneSplitRatio.HALF_HALF]).
 * - Otherwise, on tablets and desktops, default to `40% – 60%` ([TwoPaneSplitRatio.FORTY_SIXTY]).
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun resolveEffectiveTwoPaneSplitRatio(
    windowAdaptiveInfo: WindowAdaptiveInfo,
    isFoldableDevice: Boolean = false,
    userConfiguredRatio: TwoPaneSplitRatio = TwoPaneSplitRatio.FORTY_SIXTY,
    isUserOverridden: Boolean = false
): TwoPaneSplitRatio {
    if (isUserOverridden) return userConfiguredRatio
    val hasHingeInfo = windowAdaptiveInfo.windowPosture.hingeList.isNotEmpty()
    return if (hasHingeInfo || isFoldableDevice) {
        TwoPaneSplitRatio.HALF_HALF
    } else {
        TwoPaneSplitRatio.FORTY_SIXTY
    }
}

/**
 * Returns a stable, Bundle-compatible [String] key identifying the detail pane content.
 * Used both for [AnimatedContent] content keys and [androidx.compose.runtime.saveable.SaveableStateHolder]
 * keys, which only accept types storable in an Android Bundle.
 */
internal fun Screen?.detailStateKey(): String = when (this) {
    null -> "overview_detail_placeholder"
    is Screen.BikeEdit -> "bike_edit_${bikeId}_${initialSetupId ?: "default"}"
    is Screen.Settings -> "settings"
    is Screen.AppInfo -> "app_info"
    is Screen.Overview -> "overview"
    is Screen.Onboarding -> "onboarding_$step"
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AppNavigation(
    overviewViewModel: OverviewViewModel,
    settingsViewModel: SettingsViewModel,
    bikeEditViewModel: BikeEditViewModel,
    bikeRepository: BikeRepository,
    preferencesRepository: PreferencesRepository,
    isOnboardingCompleted: Boolean,
    initialDetailScreen: Screen? = null,
    shortcutRequest: ShortcutNavigationRequest? = null,
    onShortcutConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val isPortrait = isStrictlyPortraitOrientation(
        screenWidthDp = configuration.screenWidthDp,
        screenHeightDp = configuration.screenHeightDp
    )
    val directive = remember(windowAdaptiveInfo, isPortrait) {
        computeAdaptivePaneDirective(
            windowAdaptiveInfo = windowAdaptiveInfo,
            isPortrait = isPortrait
        )
    }

    val overviewState by overviewViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val bikeEditState by bikeEditViewModel.uiState.collectAsStateWithLifecycle()

    val backStack = rememberNavBackStack(
        if (isOnboardingCompleted) Screen.Overview else Screen.Onboarding(1)
    )

    LaunchedEffect(isOnboardingCompleted) {
        if (!isOnboardingCompleted && backStack.lastOrNull() !is Screen.Onboarding) {
            backStack.clear()
            backStack.add(Screen.Onboarding(1))
        }
    }

    var lastAppliedInitialKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(isOnboardingCompleted, initialDetailScreen) {
        if (isOnboardingCompleted && initialDetailScreen != null) {
            val targetKey = initialDetailScreen.detailStateKey()
            if (lastAppliedInitialKey != targetKey) {
                lastAppliedInitialKey = targetKey
                if (initialDetailScreen is Screen.BikeEdit) {
                    bikeEditViewModel.reset()
                }
                if (backStack.lastOrNull() != initialDetailScreen) {
                    backStack.clear()
                    backStack.add(Screen.Overview)
                    backStack.add(initialDetailScreen)
                }
            }
        }
    }

    val isScaffoldDualPane = directive.maxHorizontalPartitions > 1
    val hasHingeSensor = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE)
    }
    var seenHingeInfo by rememberSaveable { mutableStateOf(false) }
    if (windowAdaptiveInfo.windowPosture.hingeList.isNotEmpty()) {
        seenHingeInfo = true
    }
    val isFoldableDevice = seenHingeInfo ||
        windowAdaptiveInfo.windowPosture.hingeList.isNotEmpty() ||
        hasHingeSensor
    val supportsTwoPaneLayout = isScaffoldDualPane ||
        configuration.smallestScreenWidthDp >= WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND ||
        windowAdaptiveInfo.windowPosture.isTabletop ||
        isFoldableDevice

    val effectiveTwoPaneSplitRatio = remember(
        windowAdaptiveInfo,
        isFoldableDevice,
        settingsState.twoPaneSplitRatio,
        settingsState.isTwoPaneSplitRatioUserOverridden
    ) {
        resolveEffectiveTwoPaneSplitRatio(
            windowAdaptiveInfo = windowAdaptiveInfo,
            isFoldableDevice = isFoldableDevice,
            userConfiguredRatio = settingsState.twoPaneSplitRatio,
            isUserOverridden = settingsState.isTwoPaneSplitRatioUserOverridden
        )
    }
    val animatedListProportion by animateFloatAsState(
        targetValue = effectiveTwoPaneSplitRatio.listWeight,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "TwoPaneSplitProportion"
    )

    val isOnOnboarding = backStack.lastOrNull() is Screen.Onboarding

    fun navigateToDetail(target: Screen) {
        val currentTop = backStack.lastOrNull() as? Screen
        if (currentTop == target) return

        if (target is Screen.BikeEdit) {
            bikeEditViewModel.reset()
        }
        backStack.add(target)
    }

    fun popDetail() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.size - 1)
        }
    }

    if (isOnOnboarding) {
        FlightHost(modifier = modifier.fillMaxSize()) {
            FlightNavDisplay(
                backStack = backStack,
                modifier = Modifier.fillMaxSize(),
                entryProvider = entryProvider {
                    entry<Screen.Onboarding> { key ->
                        OnboardingScreen(
                            step = key.step,
                            preferencesRepository = preferencesRepository,
                            onNavigateToStep2 = {
                                if (backStack.lastOrNull() != Screen.Onboarding(2)) {
                                    backStack.add(Screen.Onboarding(2))
                                }
                            },
                            onNavigateBack = {
                                if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                            },
                            onOnboardingFinished = {
                                backStack.clear()
                                backStack.add(Screen.Overview)
                            }
                        )
                    }
                    entry<Screen.Overview> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                        )
                    }
                }
            )
        }
    } else {
        val currentDetailScreen = (backStack.lastOrNull() as? Screen)
            ?.takeIf { it !is Screen.Overview && it !is Screen.Onboarding }
        val isDualPaneActive = isScaffoldDualPane && currentDetailScreen != null

        val isTabletopActive = isTabletopPostureActive(windowAdaptiveInfo)
        var tabletopDismissedForCurrentFold by rememberSaveable { mutableStateOf(false) }
        var isWorkshopOpenedManually by rememberSaveable { mutableStateOf(false) }
        var workshopInitialBikeId by rememberSaveable { mutableStateOf<String?>(null) }
        var workshopInitialSetupId by rememberSaveable { mutableStateOf<String?>(null) }
        var pendingWorkshopRequest by remember { mutableStateOf<Pair<String?, String?>?>(null) }
        var focusedBikeEvent by remember { mutableStateOf<Pair<Long, String>?>(null) }
        var forcedViewModeEvent by remember { mutableStateOf<Pair<Long, Boolean>?>(null) }

        LaunchedEffect(overviewState.bikesWithPressures, supportsTwoPaneLayout, settingsState.language) {
            AppShortcutManager.refreshShortcuts(
                context = context,
                bikes = overviewState.bikesWithPressures.map { it.bike },
                supportsWorkshopMode = supportsTwoPaneLayout
            )
        }

        LaunchedEffect(isTabletopActive) {
            if (!isTabletopActive) {
                tabletopDismissedForCurrentFold = false
            }
        }
        fun commitOpenWorkshopMode(bikeId: String? = null, setupId: String? = null) {
            if (currentDetailScreen is Screen.BikeEdit) {
                bikeEditViewModel.reset()
            }
            while (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
            workshopInitialBikeId = bikeId
            workshopInitialSetupId = setupId
            tabletopDismissedForCurrentFold = false
            isWorkshopOpenedManually = true
        }
        fun openWorkshopMode(bikeId: String? = null, setupId: String? = null) {
            if (shouldConfirmUnsavedBeforeWorkshop(currentDetailScreen, bikeEditState.hasUnsavedChanges)) {
                pendingWorkshopRequest = bikeId to setupId
            } else {
                commitOpenWorkshopMode(bikeId, setupId)
            }
        }
        fun exitWorkshopMode() {
            isWorkshopOpenedManually = false
            if (isTabletopActive) {
                tabletopDismissedForCurrentFold = true
            }
        }

        LaunchedEffect(shortcutRequest?.nonce, isOnboardingCompleted) {
            val req = shortcutRequest ?: return@LaunchedEffect
            if (!isOnboardingCompleted) return@LaunchedEffect
            when (req.action) {
                AppShortcutActions.WORKSHOP -> {
                    if (supportsTwoPaneLayout && overviewState.bikesWithPressures.isNotEmpty()) {
                        commitOpenWorkshopMode()
                    }
                }
                AppShortcutActions.FOCUS_BIKE -> {
                    exitWorkshopMode()
                    if (currentDetailScreen is Screen.BikeEdit) {
                        bikeEditViewModel.reset()
                    }
                    while (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                    val targetBikeId = req.bikeId
                    if (targetBikeId != null) {
                        val isTargetFavorite = overviewState.bikesWithPressures.any { it.bike.id == targetBikeId && it.bike.isDefault }
                        if (overviewState.filterFavoritesOnly && !isTargetFavorite) {
                            overviewViewModel.setFavoritesFilter(false)
                        }
                        focusedBikeEvent = req.nonce to targetBikeId
                    }
                }
                AppShortcutActions.OVERVIEW_COMPACT -> {
                    exitWorkshopMode()
                    if (currentDetailScreen is Screen.BikeEdit) {
                        bikeEditViewModel.reset()
                    }
                    while (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                    forcedViewModeEvent = req.nonce to true
                }
                AppShortcutActions.OVERVIEW_DETAILED -> {
                    exitWorkshopMode()
                    if (currentDetailScreen is Screen.BikeEdit) {
                        bikeEditViewModel.reset()
                    }
                    while (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                    forcedViewModeEvent = req.nonce to false
                }
            }
            onShortcutConsumed()
        }
        val horizontalHinge = remember(windowAdaptiveInfo) {
            windowAdaptiveInfo.windowPosture.hingeList.firstOrNull { !it.isVertical }
        }
        val showTabletopWorkshop = ((isTabletopActive && !tabletopDismissedForCurrentFold) || isWorkshopOpenedManually) &&
            currentDetailScreen == null &&
            overviewState.bikesWithPressures.isNotEmpty()

        var showKeyboardShortcutsDialog by rememberSaveable { mutableStateOf(false) }

        BackHandler(enabled = showTabletopWorkshop || currentDetailScreen != null || showKeyboardShortcutsDialog || pendingWorkshopRequest != null) {
            when {
                pendingWorkshopRequest != null -> pendingWorkshopRequest = null
                showKeyboardShortcutsDialog -> showKeyboardShortcutsDialog = false
                showTabletopWorkshop -> exitWorkshopMode()
                else -> popDetail()
            }
        }

        val paneExpansionState = rememberPaneExpansionState()
        paneExpansionState.setFirstPaneProportion(animatedListProportion)

        val scaffoldDirective = remember(windowAdaptiveInfo, isPortrait, currentDetailScreen != null) {
            computeAdaptivePaneDirective(
                windowAdaptiveInfo = windowAdaptiveInfo,
                isPortrait = isPortrait,
                hasActiveDetailPane = currentDetailScreen != null
            )
        }

        val scaffoldValue = remember(isScaffoldDualPane, currentDetailScreen != null) {
            when {
                currentDetailScreen == null -> ThreePaneScaffoldValue(
                    primary = PaneAdaptedValue.Hidden,
                    secondary = PaneAdaptedValue.Expanded,
                    tertiary = PaneAdaptedValue.Hidden
                )
                isScaffoldDualPane -> ThreePaneScaffoldValue(
                    primary = PaneAdaptedValue.Expanded,
                    secondary = PaneAdaptedValue.Expanded,
                    tertiary = PaneAdaptedValue.Hidden
                )
                else -> ThreePaneScaffoldValue(
                    primary = PaneAdaptedValue.Expanded,
                    secondary = PaneAdaptedValue.Hidden,
                    tertiary = PaneAdaptedValue.Hidden
                )
            }
        }

        var isAppInfoPopupActive by remember { mutableStateOf(false) }
        val isAnyTwoPaneDialogActive = overviewState.bikeToDelete != null ||
            overviewState.setupToDelete != null ||
            overviewState.editingBikeDraft != null ||
            overviewState.addSetupDraft != null ||
            overviewState.showWhatsNewDialog ||
            isAppInfoPopupActive ||
            showKeyboardShortcutsDialog ||
            pendingWorkshopRequest != null ||
            settingsState.showResetConfirmation ||
            settingsState.pendingImportPayload != null ||
            bikeEditState.showDeleteBikeConfirmation ||
            bikeEditState.setupToDeleteId != null ||
            bikeEditState.showAddSetupDialog
        val twoPaneBlurRadius by animateDpAsState(
            targetValue = if (isAnyTwoPaneDialogActive) 14.dp else 0.dp,
            animationSpec = tween(250),
            label = "TwoPaneDialogBlur"
        )
        val rootGlassBackdrop = rememberGlassBackdrop()
        val tabletopHaptics = rememberBounceHaptics()
        val rootFocusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) {
            runCatching { rootFocusRequester.requestFocus() }
        }

        var isDraggingBackupFile by remember { mutableStateOf(false) }
        val dropTarget = remember(context, settingsViewModel) {
            object : DragAndDropTarget {
                override fun onStarted(event: DragAndDropEvent) {
                    isDraggingBackupFile = true
                }

                override fun onEntered(event: DragAndDropEvent) {
                    isDraggingBackupFile = true
                }

                override fun onExited(event: DragAndDropEvent) {
                    isDraggingBackupFile = false
                }

                override fun onEnded(event: DragAndDropEvent) {
                    isDraggingBackupFile = false
                }

                override fun onDrop(event: DragAndDropEvent): Boolean {
                    isDraggingBackupFile = false
                    val dragEvent = event.toAndroidDragEvent()
                    val clipData = dragEvent.clipData ?: return false
                    val activity = context.findActivity()
                    for (i in 0 until clipData.itemCount) {
                        val item = clipData.getItemAt(i)
                        val uri = item.uri
                        if (uri != null) {
                            val permission = activity?.requestDragAndDropPermissions(dragEvent)
                            try {
                                val jsonText = context.contentResolver.openInputStream(uri)
                                    ?.bufferedReader()
                                    ?.use { it.readText() }
                                if (!jsonText.isNullOrBlank()) {
                                    settingsViewModel.readAndValidateImportJson(jsonText)
                                    navigateToDetail(Screen.Settings)
                                    return true
                                }
                            } catch (_: Exception) {
                                // Ignore unreadable dropped URIs
                            } finally {
                                permission?.release()
                            }
                        } else {
                            val text = item.text?.toString()
                            if (!text.isNullOrBlank() && text.trimStart().startsWith("{")) {
                                settingsViewModel.readAndValidateImportJson(text)
                                navigateToDetail(Screen.Settings)
                                return true
                            }
                        }
                    }
                    return false
                }
            }
        }

        CompositionLocalProvider(LocalGlassBackdrop provides rootGlassBackdrop) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .focusRequester(rootFocusRequester)
                    .focusable()
                    .onPreviewKeyEvent { keyEvent ->
                        if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when {
                            keyEvent.key == Key.Escape -> {
                                when {
                                    pendingWorkshopRequest != null -> {
                                        pendingWorkshopRequest = null
                                        true
                                    }
                                    showKeyboardShortcutsDialog -> {
                                        showKeyboardShortcutsDialog = false
                                        true
                                    }
                                    overviewState.bikeToDelete != null -> {
                                        overviewViewModel.cancelDeleteBike()
                                        true
                                    }
                                    overviewState.setupToDelete != null -> {
                                        overviewViewModel.cancelDeleteSetup()
                                        true
                                    }
                                    overviewState.editingBikeDraft != null -> {
                                        overviewViewModel.cancelEditBikeInfo()
                                        true
                                    }
                                    overviewState.addSetupDraft != null -> {
                                        overviewViewModel.cancelAddSetup()
                                        true
                                    }
                                    overviewState.showWhatsNewDialog -> {
                                        overviewViewModel.dismissWhatsNewDialog()
                                        true
                                    }
                                    settingsState.showResetConfirmation -> {
                                        settingsViewModel.cancelReset()
                                        true
                                    }
                                    settingsState.pendingImportPayload != null -> {
                                        settingsViewModel.cancelImport()
                                        true
                                    }
                                    bikeEditState.showDeleteBikeConfirmation -> {
                                        bikeEditViewModel.setShowDeleteBikeConfirmation(false)
                                        true
                                    }
                                    bikeEditState.setupToDeleteId != null -> {
                                        bikeEditViewModel.setSetupToDeleteId(null)
                                        true
                                    }
                                    bikeEditState.showAddSetupDialog -> {
                                        bikeEditViewModel.cancelAddSetup()
                                        true
                                    }
                                    currentDetailScreen != null -> {
                                        popDetail()
                                        true
                                    }
                                    showTabletopWorkshop -> {
                                        exitWorkshopMode()
                                        true
                                    }
                                    else -> false
                                }
                            }
                            keyEvent.key == Key.F1 || (keyEvent.isCtrlPressed && keyEvent.key == Key.Slash) -> {
                                showKeyboardShortcutsDialog = !showKeyboardShortcutsDialog
                                true
                            }
                            keyEvent.isCtrlPressed && keyEvent.key == Key.N -> {
                                isWorkshopOpenedManually = false
                                navigateToDetail(Screen.BikeEdit("new"))
                                true
                            }
                            keyEvent.isCtrlPressed && keyEvent.key == Key.Comma -> {
                                isWorkshopOpenedManually = false
                                navigateToDetail(Screen.Settings)
                                true
                            }
                            keyEvent.isCtrlPressed && keyEvent.key == Key.S -> {
                                if (currentDetailScreen is Screen.BikeEdit) {
                                    bikeEditViewModel.saveBike(
                                        massUnit = settingsState.massUnit,
                                        nameRequiredError = context.getString(R.string.bike_name_required_error),
                                        onSaved = { popDetail() }
                                    )
                                    true
                                } else {
                                    false
                                }
                            }
                            keyEvent.isCtrlPressed && keyEvent.key == Key.One -> {
                                overviewViewModel.setPressureUnit(PressureUnit.BAR)
                                true
                            }
                            keyEvent.isCtrlPressed && keyEvent.key == Key.Two -> {
                                overviewViewModel.setPressureUnit(PressureUnit.PSI)
                                true
                            }
                            keyEvent.isCtrlPressed && keyEvent.key == Key.Three -> {
                                overviewViewModel.setPressureUnit(PressureUnit.KPA)
                                true
                            }
                            keyEvent.isCtrlPressed && keyEvent.key == Key.F -> {
                                overviewViewModel.toggleFavoritesFilter()
                                true
                            }
                            else -> false
                        }
                    }
                    .dragAndDropTarget(
                        shouldStartDragAndDrop = { event ->
                            event.toAndroidDragEvent().clipDescription?.label?.toString() != "TirePressureSpecs"
                        },
                        target = dropTarget
                    )
            ) {
            if (showTabletopWorkshop) {
                TabletopWorkshopScreen(
                    state = overviewState,
                    horizontalHinge = horizontalHinge,
                    initialBikeId = workshopInitialBikeId,
                    initialSetupId = workshopInitialSetupId,
                    onPressureUnitSelected = { overviewViewModel.setPressureUnit(it) },
                    onCopyPressures = { bikeOverview, setupResult ->
                        copySetupPressuresToClipboard(
                            context = context,
                            bikeOverview = bikeOverview,
                            setupResult = setupResult,
                            pressureUnit = overviewState.pressureUnit,
                            showWetSurface = overviewState.showWetSurface,
                            showSnowSurface = overviewState.showSnowSurface,
                            haptics = tabletopHaptics
                        )
                    },
                    onEditSetup = { bikeId, setupId ->
                        isWorkshopOpenedManually = false
                        if (isTabletopActive) {
                            tabletopDismissedForCurrentFold = true
                        }
                        navigateToDetail(Screen.BikeEdit(bikeId, setupId))
                    },
                    onExitWorkshopMode = { exitWorkshopMode() },
                    modifier = Modifier
                        .fillMaxSize()
                        .glassBackdrop(rootGlassBackdrop)
                        .blur(twoPaneBlurRadius)
                )
            } else {
            ListDetailPaneScaffold(
                directive = scaffoldDirective,
                value = scaffoldValue,
                    listPane = {
                        AnimatedPane(
                            modifier = if (isDualPaneActive) {
                                Modifier
                                    .preferredWidth(animatedListProportion)
                                    .fillMaxHeight()
                            } else {
                                Modifier.fillMaxSize()
                            }
                        ) {
                            OverviewScreen(
                                viewModel = overviewViewModel,
                                isDualPane = isDualPaneActive,
                                supportsWorkshopMode = supportsTwoPaneLayout,
                                focusedBikeEvent = focusedBikeEvent,
                                forcedViewModeEvent = forcedViewModeEvent,
                                onOpenWorkshopMode = { bikeId, setupId ->
                                    openWorkshopMode(bikeId, setupId)
                                },
                                onNavigateToAddBike = {
                                    navigateToDetail(Screen.BikeEdit("new"))
                                },
                                onNavigateToEditBike = { bikeId, setupId ->
                                    navigateToDetail(Screen.BikeEdit(bikeId, setupId))
                                },
                                onNavigateToSettings = {
                                    navigateToDetail(Screen.Settings)
                                },
                                onNavigateToAppInfo = {
                                    navigateToDetail(Screen.AppInfo)
                                }
                            )
                        }
                    },
                    detailPane = {
                        AnimatedPane(
                            modifier = if (isDualPaneActive) {
                                Modifier
                                    .preferredWidth(1f - animatedListProportion)
                                    .fillMaxHeight()
                            } else {
                                Modifier.fillMaxSize()
                            }
                        ) {
                            val detailSaveableStateHolder = rememberSaveableStateHolder()
                            AnimatedContent(
                                targetState = currentDetailScreen,
                                transitionSpec = {
                                    val isOpeningDetail = initialState == null && targetState != null
                                    val isClosingToPlaceholder = initialState != null && targetState == null
                                    when {
                                        isOpeningDetail -> {
                                            (slideInHorizontally(
                                                animationSpec = tween(300, easing = FastOutSlowInEasing),
                                                initialOffsetX = { fullWidth -> fullWidth / 6 }
                                            ) + fadeIn(
                                                animationSpec = tween(250, easing = FastOutSlowInEasing)
                                            ) + scaleIn(
                                                animationSpec = tween(300, easing = FastOutSlowInEasing),
                                                initialScale = 0.96f
                                            )) togetherWith (fadeOut(
                                                animationSpec = tween(180, easing = FastOutSlowInEasing)
                                            ) + scaleOut(
                                                animationSpec = tween(250, easing = FastOutSlowInEasing),
                                                targetScale = 0.96f
                                            ))
                                        }
                                        isClosingToPlaceholder -> {
                                            (fadeIn(
                                                animationSpec = tween(250, easing = FastOutSlowInEasing)
                                            ) + scaleIn(
                                                animationSpec = tween(300, easing = FastOutSlowInEasing),
                                                initialScale = 0.96f
                                            )) togetherWith (slideOutHorizontally(
                                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                                                targetOffsetX = { fullWidth -> fullWidth / 6 }
                                            ) + fadeOut(
                                                animationSpec = tween(200, easing = FastOutSlowInEasing)
                                            ) + scaleOut(
                                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                                                targetScale = 0.96f
                                            ))
                                        }
                                        else -> {
                                            (slideInHorizontally(
                                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                                                initialOffsetX = { fullWidth -> fullWidth / 10 }
                                            ) + fadeIn(
                                                animationSpec = tween(240, easing = FastOutSlowInEasing)
                                            ) + scaleIn(
                                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                                                initialScale = 0.98f
                                            )) togetherWith (slideOutHorizontally(
                                                animationSpec = tween(240, easing = FastOutSlowInEasing),
                                                targetOffsetX = { fullWidth -> -fullWidth / 12 }
                                            ) + fadeOut(
                                                animationSpec = tween(180, easing = FastOutSlowInEasing)
                                            ) + scaleOut(
                                                animationSpec = tween(240, easing = FastOutSlowInEasing),
                                                targetScale = 0.98f
                                            ))
                                        }
                                    }.using(SizeTransform(clip = true))
                                },
                                contentKey = { it.detailStateKey() },
                                modifier = Modifier.fillMaxSize(),
                                label = "DetailPaneAnimatedContent"
                            ) { targetDetail ->
                                // SaveableStateProvider keys must be Bundle-compatible (String), never a Screen object,
                                // otherwise Compose throws "Type of the key ... is not supported" and the app crashes.
                                detailSaveableStateHolder.SaveableStateProvider(
                                    key = targetDetail.detailStateKey()
                                ) {
                                    when (targetDetail) {
                                        null -> Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(MaterialTheme.colorScheme.background)
                                        )
                                        is Screen.BikeEdit -> key(targetDetail.bikeId, targetDetail.initialSetupId) {
                                            BikeEditScreen(
                                                bikeId = targetDetail.bikeId,
                                                initialSetupId = targetDetail.initialSetupId,
                                                viewModel = bikeEditViewModel,
                                                preferencesRepository = preferencesRepository,
                                                isDualPane = isDualPaneActive,
                                                onNavigateBack = {
                                                    popDetail()
                                                }
                                            )
                                        }
                                        is Screen.Settings -> SettingsScreen(
                                            viewModel = settingsViewModel,
                                            supportsTwoPaneLayout = supportsTwoPaneLayout,
                                            effectiveTwoPaneSplitRatio = effectiveTwoPaneSplitRatio,
                                            onNavigateBack = {
                                                popDetail()
                                            },
                                            onNavigateToOnboarding = {
                                                backStack.clear()
                                                backStack.add(Screen.Onboarding(1))
                                            }
                                        )
                                        is Screen.AppInfo -> AppInfoScreen(
                                            isDualPane = isDualPaneActive,
                                            onPopupActiveChanged = { isAppInfoPopupActive = it },
                                            onNavigateBack = {
                                                popDetail()
                                            }
                                        )
                                        else -> Unit
                                    }
                                }
                            }
                        }
                    },
                paneExpansionState = paneExpansionState,
                modifier = Modifier
                    .fillMaxSize()
                    .glassBackdrop(rootGlassBackdrop)
                    .background(MaterialTheme.colorScheme.background)
                    .blur(twoPaneBlurRadius)
            )
            }

            if (isDraggingBackupFile) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    shadowElevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.drag_drop_backup_hint),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (showKeyboardShortcutsDialog) {
                KeyboardShortcutsDialog(
                    onDismiss = { showKeyboardShortcutsDialog = false }
                )
            }

            pendingWorkshopRequest?.let { (requestedBikeId, requestedSetupId) ->
                GlassAlertDialog(
                    onDismissRequest = { pendingWorkshopRequest = null },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = { Text(stringResource(id = R.string.unsaved_changes_workshop_title)) },
                    text = { Text(stringResource(id = R.string.unsaved_changes_workshop_message)) },
                    confirmButton = {
                        Button(
                            onClick = {
                                pendingWorkshopRequest = null
                                commitOpenWorkshopMode(requestedBikeId, requestedSetupId)
                            }
                        ) {
                            Text(stringResource(id = R.string.unsaved_changes_workshop_confirm))
                        }
                    },
                    dismissButton = {
                        OutlinedButton(onClick = { pendingWorkshopRequest = null }) {
                            Text(stringResource(id = R.string.unsaved_changes_workshop_stay))
                        }
                    }
                )
            }
            }
        }
    }
}
