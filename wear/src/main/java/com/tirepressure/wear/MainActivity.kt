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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation3.rememberSwipeDismissableSceneStrategy
import androidx.wear.tiles.TileService
import com.tirepressure.wear.data.PhoneSyncRequester
import com.tirepressure.wear.data.WatchSelectionState
import com.tirepressure.wear.data.WatchSnapshotRepository
import com.tirepressure.wear.data.WatchSyncSnapshot
import com.tirepressure.wear.data.resolveActiveBike
import com.tirepressure.wear.data.resolveActiveSetup
import com.tirepressure.wear.data.resolveActiveSurface
import com.tirepressure.wear.tile.TirePressureTileService
import com.tirepressure.wear.ui.components.LocalWearGlassBackdrop
import com.tirepressure.wear.ui.screens.BikePickerScreen
import com.tirepressure.wear.ui.screens.PressureGlanceScreen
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
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
sealed interface WearRoute : NavKey {
    @Serializable
    data object Home : WearRoute

    @Serializable
    data object BikePicker : WearRoute

    @Serializable
    data object SetupPicker : WearRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        val repository = WatchSnapshotRepository(applicationContext)
        val syncRequester = PhoneSyncRequester(applicationContext)

        setContent {
            val snapshot by repository.snapshotFlow.collectAsStateWithLifecycle(initialValue = null)
            val selection by repository.selectionFlow.collectAsStateWithLifecycle(initialValue = WatchSelectionState())

            LaunchedEffect(Unit) {
                syncRequester.requestSync()
            }

            WearTirePressureAppUi(
                snapshot = snapshot,
                selection = selection,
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
                    if (!sent) {
                        syncRequester.openPhoneAppOrListing()
                    }
                }
            )
        }
    }
}

@Composable
fun WearTirePressureAppUi(
    snapshot: WatchSyncSnapshot?,
    selection: WatchSelectionState,
    onSelectBike: suspend (String) -> Unit,
    onSelectSetup: suspend (String) -> Unit,
    onCycleSurface: suspend () -> Unit,
    onRequestSync: suspend () -> Unit
) {
    val scope = rememberCoroutineScope()
    val accentColor = resolvedAccentColor(snapshot?.accentHex)
    val glassBackdrop = rememberGlassBackdrop()

    WearTirePressureTheme(accentColor = accentColor) {
        CompositionLocalProvider(LocalWearGlassBackdrop provides glassBackdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WearBgBlack)
                    .glassBackdrop(glassBackdrop)
            ) {
                val activeBike = resolveActiveBike(snapshot, selection.selectedBikeId)
                val activeSetup = resolveActiveSetup(activeBike, selection.selectedSetupId)
                val activeSurface = resolveActiveSurface(activeSetup, selection.selectedSurfaceCondition)

                if (snapshot == null || activeBike == null || activeSetup == null || activeSurface == null) {
                    var syncRequested by remember { mutableStateOf(false) }
                    AppScaffold {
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
                            }
                        )
                    }
                } else {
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
                                        PressureGlanceScreen(
                                            bike = activeBike,
                                            setup = activeSetup,
                                            surface = activeSurface,
                                            unitSymbol = snapshot.pressureUnitSymbol,
                                            accentColor = accentColor,
                                            hasMultipleBikes = snapshot.bikes.size > 1,
                                            hasMultipleSetups = activeBike.setups.size > 1,
                                            onHeaderClick = {
                                                when {
                                                    activeBike.setups.size > 1 -> backStack.add(WearRoute.SetupPicker)
                                                    snapshot.bikes.size > 1 -> backStack.add(WearRoute.BikePicker)
                                                }
                                            },
                                            onCycleSurfaceClick = {
                                                scope.launch { onCycleSurface() }
                                            }
                                        )
                                    }

                                    entry<WearRoute.BikePicker> {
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

                                    entry<WearRoute.SetupPicker> {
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
                            )
                        }
                    }
                }
            }
        }
    }
}
