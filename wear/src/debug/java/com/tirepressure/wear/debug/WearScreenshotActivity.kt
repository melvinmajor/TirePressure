package com.tirepressure.wear.debug

import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.tiles.renderer.TileRenderer
import com.tirepressure.wear.data.WatchBikeSnapshot
import com.tirepressure.wear.data.WatchSelectionState
import com.tirepressure.wear.data.WatchSetupSnapshot
import com.tirepressure.wear.data.WatchSurfacePressure
import com.tirepressure.wear.data.WatchSyncSnapshot
import com.tirepressure.wear.data.resolveEffectiveAccentHex
import com.tirepressure.wear.tile.buildTileLayout
import com.tirepressure.wear.tile.buildTileResources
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
import io.github.angelomarzocchi.glass.glassBackdrop
import io.github.angelomarzocchi.glass.rememberGlassBackdrop
import java.util.Calendar

/**
 * Debug-only launcher used to render deterministic Wear OS screens and the ProtoLayout Tile
 * on an emulator for store/documentation screenshots. Excluded from release builds.
 */
class WearScreenshotActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val screen = intent.getStringExtra(EXTRA_SCREEN) ?: SCREEN_GLANCE_DRY
        val sampleNowMs = sampleNowEpochMs()
        val snapshot = createSampleSnapshot(sampleNowMs)

        if (screen == SCREEN_TILE || screen == SCREEN_TILE_OVERRIDE) {
            renderTileScreen(snapshot, overrideId = if (screen == SCREEN_TILE_OVERRIDE) "blue" else null)
            return
        }

        setContent {
            val overrideId = if (screen == SCREEN_ACCENT_PICKER_OVERRIDE) "blue" else null
            val effectiveAccentHex = resolveEffectiveAccentHex(snapshot.accentHex, overrideId)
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
                        AppScaffold {
                            val roadBike = snapshot.bikes[0]
                            val raceSetup = roadBike.setups[0]
                            val critSetup = roadBike.setups[2]
                            when (screen) {
                                SCREEN_GLANCE_DRY -> {
                                    PressureGlanceScreen(
                                        bike = roadBike,
                                        setup = raceSetup,
                                        surface = raceSetup.surfaces[0],
                                        unitSymbol = snapshot.pressureUnitSymbol,
                                        accentColor = accentColor,
                                        hasMultipleBikes = true,
                                        hasMultipleSetups = true,
                                        syncedAtEpochMs = snapshot.syncedAtEpochMs,
                                        nowEpochMsOverride = sampleNowMs,
                                        onHeaderClick = {},
                                        onCycleSurfaceClick = {},
                                        onSettingsClick = {}
                                    )
                                }

                                SCREEN_GLANCE_WARNING -> {
                                    PressureGlanceScreen(
                                        bike = roadBike,
                                        setup = critSetup,
                                        surface = critSetup.surfaces[1],
                                        unitSymbol = snapshot.pressureUnitSymbol,
                                        accentColor = accentColor,
                                        hasMultipleBikes = true,
                                        hasMultipleSetups = true,
                                        syncedAtEpochMs = snapshot.syncedAtEpochMs,
                                        nowEpochMsOverride = sampleNowMs,
                                        onHeaderClick = {},
                                        onCycleSurfaceClick = {},
                                        onSettingsClick = {}
                                    )
                                }

                                SCREEN_GLANCE_SETTINGS_BTN -> {
                                    PressureGlanceScreen(
                                        bike = roadBike,
                                        setup = raceSetup,
                                        surface = raceSetup.surfaces[0],
                                        unitSymbol = snapshot.pressureUnitSymbol,
                                        accentColor = accentColor,
                                        hasMultipleBikes = true,
                                        hasMultipleSetups = true,
                                        syncedAtEpochMs = snapshot.syncedAtEpochMs,
                                        nowEpochMsOverride = sampleNowMs,
                                        initialScrollToBottom = true,
                                        onHeaderClick = {},
                                        onCycleSurfaceClick = {},
                                        onSettingsClick = {}
                                    )
                                }

                                SCREEN_SETTINGS_TOP -> {
                                    SettingsScreen(
                                        syncedAtEpochMs = snapshot.syncedAtEpochMs,
                                        selectedAccentOverrideId = null,
                                        accentColor = accentColor,
                                        isPhoneConnected = true,
                                        phoneAppVersion = snapshot.phoneAppVersion,
                                        nowEpochMsOverride = sampleNowMs,
                                        initialScrollIndex = 0,
                                        onManualSyncClick = {},
                                        onOpenAccentPicker = {}
                                    )
                                }

                                SCREEN_SETTINGS_VERSION -> {
                                    SettingsScreen(
                                        syncedAtEpochMs = snapshot.syncedAtEpochMs,
                                        selectedAccentOverrideId = null,
                                        accentColor = accentColor,
                                        isPhoneConnected = true,
                                        phoneAppVersion = snapshot.phoneAppVersion,
                                        nowEpochMsOverride = sampleNowMs,
                                        initialScrollIndex = 3,
                                        onManualSyncClick = {},
                                        onOpenAccentPicker = {}
                                    )
                                }

                                SCREEN_ACCENT_PICKER_TOP -> {
                                    AccentPickerScreen(
                                        phoneSyncedAccentHex = snapshot.accentHex,
                                        selectedAccentOverrideId = null,
                                        accentColor = accentColor,
                                        initialScrollIndex = 0,
                                        onSelectAccentOverride = {}
                                    )
                                }

                                SCREEN_ACCENT_PICKER_OVERRIDE -> {
                                    AccentPickerScreen(
                                        phoneSyncedAccentHex = snapshot.accentHex,
                                        selectedAccentOverrideId = "blue",
                                        accentColor = accentColor,
                                        initialScrollIndex = 3,
                                        onSelectAccentOverride = {}
                                    )
                                }

                                SCREEN_BIKE_PICKER -> {
                                    BikePickerScreen(
                                        bikes = snapshot.bikes,
                                        selectedBikeId = roadBike.id,
                                        unitSymbol = snapshot.pressureUnitSymbol,
                                        accentColor = accentColor,
                                        activeSetupName = raceSetup.name,
                                        hasMultipleSetups = true,
                                        onSwitchSetupClick = {},
                                        onBikeSelected = {}
                                    )
                                }

                                SCREEN_SETUP_PICKER -> {
                                    SetupPickerScreen(
                                        bike = roadBike,
                                        selectedSetupId = raceSetup.id,
                                        unitSymbol = snapshot.pressureUnitSymbol,
                                        accentColor = accentColor,
                                        hasMultipleBikes = true,
                                        onSwitchBikeClick = {},
                                        onSetupSelected = {}
                                    )
                                }

                                SCREEN_SYNC -> {
                                    SyncPromptScreen(
                                        accentColor = accentColor,
                                        syncRequested = false,
                                        onRequestSyncClick = {},
                                        onSettingsClick = {}
                                    )
                                }

                                else -> {
                                    PressureGlanceScreen(
                                        bike = roadBike,
                                        setup = raceSetup,
                                        surface = raceSetup.surfaces[0],
                                        unitSymbol = snapshot.pressureUnitSymbol,
                                        accentColor = accentColor,
                                        hasMultipleBikes = true,
                                        hasMultipleSetups = true,
                                        syncedAtEpochMs = snapshot.syncedAtEpochMs,
                                        nowEpochMsOverride = sampleNowMs,
                                        onHeaderClick = {},
                                        onCycleSurfaceClick = {},
                                        onSettingsClick = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun renderTileScreen(snapshot: WatchSyncSnapshot, overrideId: String? = null) {
        val container = FrameLayout(this).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        setContentView(container)

        val selection = WatchSelectionState(
            selectedBikeId = snapshot.bikes.first().id,
            selectedSetupId = snapshot.bikes.first().setups.first().id,
            selectedSurfaceCondition = "DRY",
            accentOverrideId = overrideId
        )
        val root = buildTileLayout(this, snapshot, selection)
        val layout = LayoutElementBuilders.Layout.Builder()
            .setRoot(root)
            .build()
        val resources = buildTileResources(snapshot, selection)

        val renderer = TileRenderer.Builder(
            this,
            ContextCompat.getMainExecutor(this)
        ) { _ -> }.build()

        renderer.inflateAsync(layout, resources, container)
    }

    private fun createSampleSnapshot(sampleNowMs: Long): WatchSyncSnapshot {
        val aeroadSetups = listOf(
            WatchSetupSnapshot(
                id = "setup-race-28",
                name = "Race 28mm",
                isDefault = true,
                rideStyleLabel = "Race",
                frontTireLabel = "28 mm",
                rearTireLabel = "28 mm",
                surfaces = listOf(
                    WatchSurfacePressure("DRY", "4.44", "4.73", false, false, false, false),
                    WatchSurfacePressure("WET", "4.13", "4.40", false, false, false, false)
                )
            ),
            WatchSetupSnapshot(
                id = "setup-endurance-32",
                name = "Endurance 32mm",
                isDefault = false,
                rideStyleLabel = "Endurance",
                frontTireLabel = "32 mm",
                rearTireLabel = "32 mm",
                surfaces = listOf(
                    WatchSurfacePressure("DRY", "3.85", "4.12", false, false, false, false),
                    WatchSurfacePressure("WET", "3.58", "3.83", false, false, false, false)
                )
            ),
            WatchSetupSnapshot(
                id = "setup-crit-25",
                name = "Crit 25mm",
                isDefault = false,
                rideStyleLabel = "Race",
                frontTireLabel = "25 mm",
                rearTireLabel = "25 mm",
                surfaces = listOf(
                    WatchSurfacePressure("DRY", "5.15", "5.42", true, true, false, false),
                    WatchSurfacePressure("WET", "4.82", "5.08", false, true, false, false)
                )
            )
        )

        val grailSetups = listOf(
            WatchSetupSnapshot(
                id = "setup-gravel-40",
                name = "All-Road 40mm",
                isDefault = true,
                rideStyleLabel = "Gravel",
                frontTireLabel = "40 mm",
                rearTireLabel = "40 mm",
                surfaces = listOf(
                    WatchSurfacePressure("DRY", "2.62", "2.81", false, false, false, false),
                    WatchSurfacePressure("WET", "2.41", "2.59", false, false, false, false)
                )
            )
        )

        val bronsonSetups = listOf(
            WatchSetupSnapshot(
                id = "setup-trail-24",
                name = "Trail 2.4\"",
                isDefault = true,
                rideStyleLabel = "Trail",
                frontTireLabel = "2.4\"",
                rearTireLabel = "2.4\"",
                surfaces = listOf(
                    WatchSurfacePressure("DRY", "1.48", "1.65", false, false, false, false),
                    WatchSurfacePressure("WET", "1.34", "1.50", false, false, false, false),
                    WatchSurfacePressure("SNOW", "1.18", "1.32", false, false, false, false)
                )
            )
        )

        return WatchSyncSnapshot(
            syncedAtEpochMs = sampleNowMs - 2 * 60_000L,
            pressureUnitSymbol = "bar",
            accentColorId = "LIME",
            accentHex = 0xFFD4FF00L,
            languageCode = "en",
            bikes = listOf(
                WatchBikeSnapshot("bike-aeroad", "Canyon Aeroad", "ROAD", true, aeroadSetups),
                WatchBikeSnapshot("bike-grail", "Canyon Grail", "GRAVEL", false, grailSetups),
                WatchBikeSnapshot("bike-bronson", "Santa Cruz Bronson", "MTB_TRAIL", false, bronsonSetups)
            ),
            phoneAppVersion = "1.5.1.0"
        )
    }

    companion object {
        const val EXTRA_SCREEN = "screen"
        const val SCREEN_GLANCE_DRY = "glance_dry"
        const val SCREEN_GLANCE_WARNING = "glance_warning"
        const val SCREEN_GLANCE_SETTINGS_BTN = "glance_settings_btn"
        const val SCREEN_SETTINGS_TOP = "settings_top"
        const val SCREEN_SETTINGS_VERSION = "settings_version"
        const val SCREEN_ACCENT_PICKER_TOP = "accent_picker_top"
        const val SCREEN_ACCENT_PICKER_OVERRIDE = "accent_picker_override"
        const val SCREEN_BIKE_PICKER = "bike_picker"
        const val SCREEN_SETUP_PICKER = "setup_picker"
        const val SCREEN_TILE = "tile"
        const val SCREEN_TILE_OVERRIDE = "tile_override"
        const val SCREEN_SYNC = "sync"

        private fun sampleNowEpochMs(): Long =
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 41)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
    }
}
