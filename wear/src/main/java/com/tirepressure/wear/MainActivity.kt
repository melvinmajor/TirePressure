package com.tirepressure.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation3.rememberSwipeDismissableSceneStrategy
import androidx.wear.tiles.TileService
import com.tirepressure.wear.data.PhoneSyncRequester
import com.tirepressure.wear.data.WatchSelectionState
import com.tirepressure.wear.data.WatchSnapshotLoadState
import com.tirepressure.wear.data.WatchSnapshotRepository
import com.tirepressure.wear.data.resolveActiveBike
import com.tirepressure.wear.data.resolveActiveSetup
import com.tirepressure.wear.data.resolveActiveSurface
import com.tirepressure.wear.data.resolveEffectiveAccentHex
import com.tirepressure.wear.tile.TirePressureTileService
import com.tirepressure.wear.ui.components.LocalWearGlassBackdrop
import com.tirepressure.wear.ui.screens.AccentPickerScreen
import com.tirepressure.wear.ui.screens.BikePickerScreen
import com.tirepressure.wear.ui.screens.PressureGlanceScreen
import com.tirepressure.wear.ui.screens.SettingsScreen
import com.tirepressure.wear.ui.screens.SetupPickerScreen
import com.tirepressure.wear.ui.screens.SyncPromptScreen
import com.tirepressure.wear.ui.theme.WearBgBlack
import com.tirepressure.wear.ui.theme.WearTirePressureTheme
import com.tirepressure.wear.ui.theme.resolvedAccentColor
import io.github.angelomarzocchi.flight.FlightHost
import io.github.angelomarzocchi.flight.FlightNavDisplay
import io.github.angelomarzocchi.glass.glassBackdrop
import io.github.angelomarzocchi.glass.rememberGlassBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import java.util.concurrent.atomic.AtomicBoolean

@Serializable
sealed interface WearRoute : NavKey {
    @Serializable
    data object Home : WearRoute

    @Serializable
    data object BikePicker : WearRoute

    @Serializable
    data object SetupPicker : WearRoute

    @Serializable
    data object Settings : WearRoute

    @Serializable
    data object AccentPicker : WearRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        val repository = WatchSnapshotRepository(applicationContext)
        val syncRequester = PhoneSyncRequester(applicationContext)

        val initialLoadDone = AtomicBoolean(false)
        splashScreen.setKeepOnScreenCondition { !initialLoadDone.get() }
        lifecycleScope.launch {
            withTimeoutOrNull(1_500L) {
                repository.snapshotLoadStateFlow.first { it is WatchSnapshotLoadState.Loaded }
            }
            initialLoadDone.set(true)
        }

        setContent {
            val loadState by repository.snapshotLoadStateFlow.collectAsStateWithLifecycle(
                initialValue = WatchSnapshotLoadState.Loading
            )
            val selection by repository.selectionFlow.collectAsStateWithLifecycle(
                initialValue = WatchSelectionState()
            )
            var isPhoneConnected by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()
            val lifecycleOwner = LocalLifecycleOwner.current

            val refreshConnection: suspend () -> Unit = {
                isPhoneConnected = syncRequester.isPhoneConnected()
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        scope.launch { refreshConnection() }
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(Unit) {
                refreshConnection()
                syncRequester.requestSync()
            }

            WearTirePressureAppUi(
                loadState = loadState,
                selection = selection,
                isPhoneConnected = isPhoneConnected,
                onRefreshConnection = refreshConnection,
                onSelectBike = { bikeId ->
                    repository.selectBike(bikeId)
                    TileService.getUpdater(applicationContext).requestUpdate(TirePressureTileService::class.java)
                },
                onSelectSetup = { setupId ->
                    repository.selectSetup(setupId)
                    TileService.getUpdater(applicationContext).requestUpdate(TirePressureTileService::class.java)
                },
                onCycleSurface = {
                    repository.cycleSurface()
                    TileService.getUpdater(applicationContext).requestUpdate(TirePressureTileService::class.java)
                },
                onRequestSync = {
                    val sent = syncRequester.requestSync()
                    isPhoneConnected = sent || syncRequester.isPhoneConnected()
                    if (!sent) {
                        syncRequester.openPhoneAppOrListing()
                    }
                },
                onManualSync = {
                    val sent = syncRequester.requestSync()
                    isPhoneConnected = sent || syncRequester.isPhoneConnected()
                },
                onSelectAccentOverride = { colorId ->
                    repository.setAccentOverride(colorId)
                    TileService.getUpdater(applicationContext).requestUpdate(TirePressureTileService::class.java)
                }
            )
        }
    }
}

@Composable
fun WearTirePressureAppUi(
    loadState: WatchSnapshotLoadState,
    selection: WatchSelectionState,
    isPhoneConnected: Boolean = false,
    onRefreshConnection: suspend () -> Unit = {},
    onSelectBike: suspend (String) -> Unit,
    onSelectSetup: suspend (String) -> Unit,
    onCycleSurface: suspend () -> Unit,
    onRequestSync: suspend () -> Unit,
    onManualSync: suspend () -> Unit = onRequestSync,
    onSelectAccentOverride: suspend (String?) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val snapshot = (loadState as? WatchSnapshotLoadState.Loaded)?.snapshot
    val effectiveAccentHex = resolveEffectiveAccentHex(snapshot?.accentHex, selection.accentOverrideId)
    val accentColor = resolvedAccentColor(effectiveAccentHex)
    val glassBackdrop = rememberGlassBackdrop()

    WearTirePressureTheme(accentColor = accentColor) {
        CompositionLocalProvider(LocalWearGlassBackdrop provides glassBackdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WearBgBlack)
                    .glassBackdrop(glassBackdrop)
            ) {
                if (loadState is WatchSnapshotLoadState.Loading) {
                    return@Box
                }

                val activeBike = resolveActiveBike(snapshot, selection.selectedBikeId)
                val activeSetup = resolveActiveSetup(activeBike, selection.selectedSetupId)
                val activeSurface = resolveActiveSurface(activeSetup, selection.selectedSurfaceCondition)

                val backStack = rememberNavBackStack(WearRoute.Home)
                val sceneStrategy = rememberSwipeDismissableSceneStrategy<NavKey>()

                AppScaffold {
                    FlightHost {
                        FlightNavDisplay(
                            backStack = backStack,
                            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                            sceneStrategies = listOf(sceneStrategy),
                            entryProvider = entryProvider {
                                entry<WearRoute.Home> {
                                    if (snapshot == null || activeBike == null || activeSetup == null || activeSurface == null) {
                                        var syncRequested by remember { mutableStateOf(false) }
                                        SyncPromptScreen(
                                            accentColor = accentColor,
                                            syncRequested = syncRequested,
                                            onRequestSyncClick = {
                                                scope.launch {
                                                    syncRequested = true
                                                    onRequestSync()
                                                    delay(2_500)
                                                    syncRequested = false
                                                }
                                            },
                                            onSettingsClick = {
                                                backStack.add(WearRoute.Settings)
                                            }
                                        )
                                    } else {
                                        PressureGlanceScreen(
                                            bike = activeBike,
                                            setup = activeSetup,
                                            surface = activeSurface,
                                            unitSymbol = snapshot.pressureUnitSymbol,
                                            accentColor = accentColor,
                                            hasMultipleBikes = snapshot.bikes.size > 1,
                                            hasMultipleSetups = activeBike.setups.size > 1,
                                            syncedAtEpochMs = snapshot.syncedAtEpochMs,
                                            onHeaderClick = {
                                                when {
                                                    activeBike.setups.size > 1 -> backStack.add(WearRoute.SetupPicker)
                                                    snapshot.bikes.size > 1 -> backStack.add(WearRoute.BikePicker)
                                                }
                                            },
                                            onCycleSurfaceClick = {
                                                scope.launch { onCycleSurface() }
                                            },
                                            onSettingsClick = {
                                                backStack.add(WearRoute.Settings)
                                            }
                                        )
                                    }
                                }

                                entry<WearRoute.BikePicker> {
                                    if (snapshot != null && activeBike != null && activeSetup != null) {
                                        BikePickerScreen(
                                            bikes = snapshot.bikes,
                                            selectedBikeId = activeBike.id,
                                            unitSymbol = snapshot.pressureUnitSymbol,
                                            accentColor = accentColor,
                                            activeSetupName = activeSetup.name,
                                            hasMultipleSetups = activeBike.setups.size > 1,
                                            onSwitchSetupClick = {
                                                if (backStack.dropLast(1).lastOrNull() == WearRoute.SetupPicker) {
                                                    backStack.removeLastOrNull()
                                                } else {
                                                    backStack.add(WearRoute.SetupPicker)
                                                }
                                            },
                                            onBikeSelected = { bikeId ->
                                                scope.launch {
                                                    onSelectBike(bikeId)
                                                    while (backStack.size > 1) {
                                                        backStack.removeLastOrNull()
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }

                                entry<WearRoute.SetupPicker> {
                                    if (snapshot != null && activeBike != null && activeSetup != null) {
                                        SetupPickerScreen(
                                            bike = activeBike,
                                            selectedSetupId = activeSetup.id,
                                            unitSymbol = snapshot.pressureUnitSymbol,
                                            accentColor = accentColor,
                                            hasMultipleBikes = snapshot.bikes.size > 1,
                                            onSwitchBikeClick = {
                                                if (backStack.dropLast(1).lastOrNull() == WearRoute.BikePicker) {
                                                    backStack.removeLastOrNull()
                                                } else {
                                                    backStack.add(WearRoute.BikePicker)
                                                }
                                            },
                                            onSetupSelected = { setupId ->
                                                scope.launch {
                                                    onSelectSetup(setupId)
                                                    while (backStack.size > 1) {
                                                        backStack.removeLastOrNull()
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }

                                entry<WearRoute.Settings> {
                                    LaunchedEffect(Unit) {
                                        onRefreshConnection()
                                    }
                                    SettingsScreen(
                                        syncedAtEpochMs = snapshot?.syncedAtEpochMs,
                                        selectedAccentOverrideId = selection.accentOverrideId,
                                        accentColor = accentColor,
                                        isPhoneConnected = isPhoneConnected,
                                        phoneAppVersion = snapshot?.phoneAppVersion,
                                        onManualSyncClick = onManualSync,
                                        onOpenAccentPicker = {
                                            backStack.add(WearRoute.AccentPicker)
                                        }
                                    )
                                }

                                entry<WearRoute.AccentPicker> {
                                    AccentPickerScreen(
                                        phoneSyncedAccentHex = snapshot?.accentHex,
                                        selectedAccentOverrideId = selection.accentOverrideId,
                                        accentColor = accentColor,
                                        onSelectAccentOverride = { colorId ->
                                            scope.launch {
                                                onSelectAccentOverride(colorId)
                                                if (backStack.size > 1) backStack.removeLastOrNull()
                                            }
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
