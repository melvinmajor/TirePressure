package com.tirepressure.app.ui

import android.content.res.Configuration
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.tirepressure.app.core.model.AppAccentColor
import com.tirepressure.app.core.model.AppLanguage
import com.tirepressure.app.core.model.AppTheme
import com.tirepressure.app.core.model.FavoriteMode
import com.tirepressure.app.core.model.MassUnit
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.core.model.TwoPaneSplitRatio
import com.tirepressure.app.core.util.UnitConverter
import com.tirepressure.app.data.backup.BackupManager
import com.tirepressure.app.domain.model.BikeCategory
import com.tirepressure.app.domain.model.BikeProfile
import com.tirepressure.app.domain.model.WheelSetup
import com.tirepressure.app.domain.repository.BikeRepository
import com.tirepressure.app.domain.repository.PreferencesRepository
import com.tirepressure.app.ui.info.shouldShowKeyboardShortcutsAction
import com.tirepressure.app.ui.navigation.computeAdaptivePaneDirective
import com.tirepressure.app.ui.navigation.isStrictlyPortraitOrientation
import com.tirepressure.app.ui.navigation.isTabletopPostureActive
import com.tirepressure.app.ui.navigation.resolveEffectiveTwoPaneSplitRatio
import com.tirepressure.app.ui.overview.OverviewViewModel
import com.tirepressure.app.ui.overview.computeWorkshopPressureFontSizeSp
import com.tirepressure.app.ui.overview.workshopAccentReadableContentColor
import com.tirepressure.app.ui.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * JUnit TestRule that configures [Dispatchers.Main] with an [UnconfinedTestDispatcher]
 * for deterministic ViewModel and coroutine preference testing.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalMaterial3AdaptiveApi::class)
class SettingsAndOverviewPreferencesTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakePrefsRepo: FakePreferencesRepository
    private lateinit var fakeBikeRepo: FakeBikeRepository
    private lateinit var backupManager: BackupManager
    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var overviewViewModel: OverviewViewModel

    @Before
    fun setUp() {
        fakePrefsRepo = FakePreferencesRepository()
        fakeBikeRepo = FakeBikeRepository()
        backupManager = BackupManager(fakeBikeRepo, fakePrefsRepo)
        settingsViewModel = SettingsViewModel(
            preferencesRepository = fakePrefsRepo,
            bikeRepository = fakeBikeRepo,
            backupManager = backupManager,
            sharingStarted = SharingStarted.Eagerly
        )
        overviewViewModel = OverviewViewModel(
            bikeRepository = fakeBikeRepo,
            preferencesRepository = fakePrefsRepo,
            sharingStarted = SharingStarted.Eagerly
        )
    }

    @Test
    fun `app language change updates preferences and SettingsUiState`() = runTest {
        assertEquals(AppLanguage.SYSTEM, settingsViewModel.uiState.value.language)
        assertEquals("", AppLanguage.SYSTEM.code)

        val expectedCodes = mapOf(
            AppLanguage.ENGLISH to "en",
            AppLanguage.FRENCH to "fr",
            AppLanguage.DUTCH to "nl",
            AppLanguage.GERMAN to "de",
            AppLanguage.ITALIAN to "it",
            AppLanguage.SPANISH to "es",
            AppLanguage.PORTUGUESE to "pt"
        )

        expectedCodes.forEach { (lang, code) ->
            settingsViewModel.setLanguage(lang)
            assertEquals(lang, settingsViewModel.uiState.value.language)
            assertEquals(lang, fakePrefsRepo.appLanguageFlow.value)
            assertEquals(code, lang.code)
        }

        settingsViewModel.setLanguage(AppLanguage.SYSTEM)
        assertEquals(AppLanguage.SYSTEM, settingsViewModel.uiState.value.language)
    }

    @Test
    fun `pressure and weight unit changes synchronize across Settings and Overview`() = runTest {
        assertEquals(PressureUnit.BAR, settingsViewModel.uiState.value.pressureUnit)
        assertEquals(MassUnit.KG, settingsViewModel.uiState.value.massUnit)
        assertEquals(PressureUnit.BAR, overviewViewModel.uiState.value.pressureUnit)
        assertEquals(MassUnit.KG, overviewViewModel.uiState.value.massUnit)

        // Change pressure unit to PSI and KPA
        settingsViewModel.setPressureUnit(PressureUnit.PSI)
        assertEquals(PressureUnit.PSI, settingsViewModel.uiState.value.pressureUnit)
        assertEquals(PressureUnit.PSI, overviewViewModel.uiState.value.pressureUnit)
        assertEquals(29.0, UnitConverter.fromMbar(2000.0, PressureUnit.PSI), 0.1)

        settingsViewModel.setPressureUnit(PressureUnit.KPA)
        assertEquals(PressureUnit.KPA, settingsViewModel.uiState.value.pressureUnit)
        assertEquals(PressureUnit.KPA, overviewViewModel.uiState.value.pressureUnit)
        assertEquals(200.0, UnitConverter.fromMbar(2000.0, PressureUnit.KPA), 0.1)

        // Change weight unit to LB and back to KG
        settingsViewModel.setMassUnit(MassUnit.LB)
        assertEquals(MassUnit.LB, settingsViewModel.uiState.value.massUnit)
        assertEquals(MassUnit.LB, overviewViewModel.uiState.value.massUnit)
        val lbs = UnitConverter.fromKg(75.0, MassUnit.LB)
        assertEquals(75.0, UnitConverter.toKg(lbs, MassUnit.LB), 0.01)

        // Update rider weight and verify Overview recalculates pressures
        fakeBikeRepo.insertBike(
            BikeProfile(
                id = "road-1",
                name = "Aero Road",
                category = BikeCategory.ROAD,
                bikeWeightKg = 7.8,
                setups = listOf(WheelSetup(name = "Race"))
            )
        )
        val initialFrontBar = overviewViewModel.uiState.value.bikesWithPressures
            .first().setupsWithPressures.first().dryResult.front.pressureBar

        settingsViewModel.setRiderWeight(90.0)
        assertEquals(90.0, settingsViewModel.uiState.value.riderWeightKg, 0.001)
        assertEquals(90.0, overviewViewModel.uiState.value.riderWeightKg, 0.001)

        val heavierFrontBar = overviewViewModel.uiState.value.bikesWithPressures
            .first().setupsWithPressures.first().dryResult.front.pressureBar
        assertTrue(
            "Heavier rider weight must increase calculated tire pressure",
            heavierFrontBar > initialFrontBar
        )
    }

    @Test
    fun `selected calculated surface conditions change updates Settings and Overview`() = runTest {
        fakeBikeRepo.insertBike(
            BikeProfile(
                id = "gravel-1",
                name = "Gravel Explorer",
                category = BikeCategory.GRAVEL,
                bikeWeightKg = 9.0,
                setups = listOf(WheelSetup(name = "Mixed"))
            )
        )

        assertTrue(settingsViewModel.uiState.value.showWetSurface)
        assertTrue(settingsViewModel.uiState.value.showSnowSurface)
        assertTrue(overviewViewModel.uiState.value.showWetSurface)
        assertTrue(overviewViewModel.uiState.value.showSnowSurface)

        // Disable wet surface
        settingsViewModel.setShowWetSurface(false)
        assertFalse(settingsViewModel.uiState.value.showWetSurface)
        assertFalse(overviewViewModel.uiState.value.showWetSurface)

        // Disable snow surface
        settingsViewModel.setShowSnowSurface(false)
        assertFalse(settingsViewModel.uiState.value.showSnowSurface)
        assertFalse(overviewViewModel.uiState.value.showSnowSurface)

        // Re-enable both
        settingsViewModel.setShowWetSurface(true)
        settingsViewModel.setShowSnowSurface(true)
        assertTrue(overviewViewModel.uiState.value.showWetSurface)
        assertTrue(overviewViewModel.uiState.value.showSnowSurface)

        // Verify multi-surface pressure ordering: Dry > Wet > Snow
        val setupResult = overviewViewModel.uiState.value.bikesWithPressures.first().setupsWithPressures.first()
        assertTrue(setupResult.dryResult.front.pressureBar > setupResult.wetResult.front.pressureBar)
        assertTrue(setupResult.wetResult.front.pressureBar > setupResult.snowResult.front.pressureBar)
    }

    @Test
    fun `appearance and accent color changes update SettingsUiState`() = runTest {
        assertEquals(AppTheme.SYSTEM, settingsViewModel.uiState.value.theme)
        for (theme in AppTheme.entries) {
            settingsViewModel.setTheme(theme)
            assertEquals(theme, settingsViewModel.uiState.value.theme)
            assertEquals(theme, fakePrefsRepo.themeFlow.value)
        }

        assertEquals(AppAccentColor.ELECTRIC_LIME, settingsViewModel.uiState.value.accentColor)
        for (accent in AppAccentColor.entries) {
            settingsViewModel.setAccentColor(accent)
            assertEquals(accent, settingsViewModel.uiState.value.accentColor)
            assertEquals(accent, fakePrefsRepo.accentColorFlow.value)
            // Verify non-zero primary color ints for both dark and light modes
            assertTrue(accent.getPrimaryColorInt(isDark = true) != 0)
            assertTrue(accent.getPrimaryColorInt(isDark = false) != 0)
        }
    }

    @Test
    fun `default overview layout change synchronizes across Settings and Overview`() = runTest {
        assertFalse(settingsViewModel.uiState.value.defaultOverviewCompact)
        assertFalse(overviewViewModel.uiState.value.defaultOverviewCompact)

        settingsViewModel.setDefaultOverviewCompact(true)
        assertTrue(settingsViewModel.uiState.value.defaultOverviewCompact)
        assertTrue(overviewViewModel.uiState.value.defaultOverviewCompact)
        assertTrue(fakePrefsRepo.defaultOverviewCompactFlow.value)

        settingsViewModel.setDefaultOverviewCompact(false)
        assertFalse(settingsViewModel.uiState.value.defaultOverviewCompact)
        assertFalse(overviewViewModel.uiState.value.defaultOverviewCompact)
    }

    @Test
    fun `default 2-partition layout split ratio defaults to 40 - 60 and persists 1_2 - 1_2 change`() = runTest {
        // Default must be 40% - 60%
        assertEquals(
            TwoPaneSplitRatio.FORTY_SIXTY,
            settingsViewModel.uiState.value.twoPaneSplitRatio
        )
        assertEquals(0.4f, settingsViewModel.uiState.value.twoPaneSplitRatio.listWeight, 0.0001f)
        assertEquals(0.6f, settingsViewModel.uiState.value.twoPaneSplitRatio.detailWeight, 0.0001f)

        // Switch to 1/2 - 1/2
        settingsViewModel.setTwoPaneSplitRatio(TwoPaneSplitRatio.HALF_HALF)
        assertEquals(
            TwoPaneSplitRatio.HALF_HALF,
            settingsViewModel.uiState.value.twoPaneSplitRatio
        )
        assertEquals(TwoPaneSplitRatio.HALF_HALF, fakePrefsRepo.twoPaneSplitRatioFlow.value)
        assertEquals(0.5f, settingsViewModel.uiState.value.twoPaneSplitRatio.listWeight, 0.0001f)
        assertEquals(0.5f, settingsViewModel.uiState.value.twoPaneSplitRatio.detailWeight, 0.0001f)

        // Simulate app restart by creating a new SettingsViewModel backed by the same persisted repository
        val restartedViewModel = SettingsViewModel(
            preferencesRepository = fakePrefsRepo,
            bikeRepository = fakeBikeRepo,
            backupManager = backupManager,
            sharingStarted = SharingStarted.Eagerly
        )
        assertEquals(
            TwoPaneSplitRatio.HALF_HALF,
            restartedViewModel.uiState.value.twoPaneSplitRatio
        )

        // Switch back to 40% - 60%
        restartedViewModel.setTwoPaneSplitRatio(TwoPaneSplitRatio.FORTY_SIXTY)
        assertEquals(
            TwoPaneSplitRatio.FORTY_SIXTY,
            restartedViewModel.uiState.value.twoPaneSplitRatio
        )
    }

    @Test
    fun `computeAdaptivePaneDirective applies 1 or 2 partitions by device form factor`() {
        // 1. Phone in portrait (390x844dp -> Compact width, Expanded height -> 1 partition)
        val phonePortraitInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(390, 844),
            windowPosture = Posture()
        )
        val phonePortraitDirective = computeAdaptivePaneDirective(phonePortraitInfo, isPortrait = true)
        assertEquals(1, phonePortraitDirective.maxHorizontalPartitions)

        // 2. Phone in landscape (844x390dp -> Expanded width, Compact height < 480dp -> 1 partition)
        val phoneLandscapeInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(844, 390),
            windowPosture = Posture()
        )
        val phoneLandscapeDirective = computeAdaptivePaneDirective(phoneLandscapeInfo, isPortrait = false)
        assertEquals(1, phoneLandscapeDirective.maxHorizontalPartitions)

        // 3. Unfolded foldable or tablet in Portrait -> must stay 1 partition
        val foldablePortraitInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(720, 840),
            windowPosture = Posture(
                hingeList = listOf(
                    HingeInfo(
                        bounds = Rect(358f, 0f, 362f, 840f),
                        isFlat = true,
                        isVertical = true,
                        isSeparating = false,
                        isOccluding = false
                    )
                )
            )
        )
        val foldablePortraitDirective = computeAdaptivePaneDirective(foldablePortraitInfo, isPortrait = true)
        assertEquals(1, foldablePortraitDirective.maxHorizontalPartitions)

        val tabletPortraitInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(800, 1280),
            windowPosture = Posture()
        )
        val tabletPortraitDirective = computeAdaptivePaneDirective(tabletPortraitInfo, isPortrait = true)
        assertEquals(1, tabletPortraitDirective.maxHorizontalPartitions)

        // 4. Unfolded foldable in landscape with vertical HingeInfo (840x720dp -> 2 partitions)
        val foldableLandscapeInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(840, 720),
            windowPosture = Posture(
                hingeList = listOf(
                    HingeInfo(
                        bounds = Rect(418f, 0f, 422f, 720f),
                        isFlat = true,
                        isVertical = true,
                        isSeparating = false,
                        isOccluding = false
                    )
                )
            )
        )
        val foldableLandscapeDirective = computeAdaptivePaneDirective(foldableLandscapeInfo, isPortrait = false)
        assertEquals(2, foldableLandscapeDirective.maxHorizontalPartitions)
        assertEquals(1, foldableLandscapeDirective.maxVerticalPartitions)

        // 5. Tablet in landscape (1280x800dp -> Expanded width, Medium height -> 2 partitions)
        val tabletLandscapeInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(1280, 800),
            windowPosture = Posture()
        )
        val tabletLandscapeDirective = computeAdaptivePaneDirective(tabletLandscapeInfo, isPortrait = false)
        assertEquals(2, tabletLandscapeDirective.maxHorizontalPartitions)

        // 6. Extra-large desktop / tablet window (1700x1000dp -> clamped to 2 partitions)
        val extraLargeInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(1700, 1000),
            windowPosture = Posture()
        )
        val extraLargeDirective = computeAdaptivePaneDirective(extraLargeInfo, isPortrait = false)
        assertEquals(2, extraLargeDirective.maxHorizontalPartitions)

        // 7. Half-folded tabletop posture or horizontal separating hinge -> 1 horizontal partition
        val tabletopInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(840, 720),
            windowPosture = Posture(isTabletop = true)
        )
        val tabletopDirective = computeAdaptivePaneDirective(tabletopInfo, isPortrait = false)
        assertEquals(1, tabletopDirective.maxHorizontalPartitions)

        val horizontalHingeInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(840, 720),
            windowPosture = Posture(
                hingeList = listOf(
                    HingeInfo(
                        bounds = Rect(0f, 358f, 840f, 362f),
                        isFlat = false,
                        isVertical = false,
                        isSeparating = true,
                        isOccluding = false
                    )
                )
            )
        )
        val horizontalHingeDirective = computeAdaptivePaneDirective(horizontalHingeInfo, isPortrait = false)
        assertEquals(1, horizontalHingeDirective.maxHorizontalPartitions)
    }

    @Test
    fun `resolveEffectiveTwoPaneSplitRatio defaults to 50 - 50 on foldables with HingeInfo and 40 - 60 on tablets unless overridden by user`() = runTest {
        val foldableWithHinge = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(840, 720),
            windowPosture = Posture(
                hingeList = listOf(
                    HingeInfo(
                        bounds = Rect(418f, 0f, 422f, 720f),
                        isFlat = true,
                        isVertical = true,
                        isSeparating = false,
                        isOccluding = false
                    )
                )
            )
        )
        val tabletWithoutHinge = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(1280, 800),
            windowPosture = Posture()
        )

        // Foldable detected via HingeInfo defaults to 50% - 50%
        val foldableDefault = resolveEffectiveTwoPaneSplitRatio(
            windowAdaptiveInfo = foldableWithHinge,
            isFoldableDevice = false,
            userConfiguredRatio = TwoPaneSplitRatio.FORTY_SIXTY,
            isUserOverridden = false
        )
        assertEquals(TwoPaneSplitRatio.HALF_HALF, foldableDefault)
        assertEquals(0.5f, foldableDefault.listWeight, 0.0001f)
        assertEquals("50% - 50%", foldableDefault.displayName)

        // Tablet/desktop without HingeInfo defaults to 40% - 60%
        val tabletDefault = resolveEffectiveTwoPaneSplitRatio(
            windowAdaptiveInfo = tabletWithoutHinge,
            isFoldableDevice = false,
            userConfiguredRatio = TwoPaneSplitRatio.FORTY_SIXTY,
            isUserOverridden = false
        )
        assertEquals(TwoPaneSplitRatio.FORTY_SIXTY, tabletDefault)
        assertEquals(0.4f, tabletDefault.listWeight, 0.0001f)

        // User override on foldable (choosing 40% - 60%) takes precedence over default 50% - 50%
        val foldableOverride = resolveEffectiveTwoPaneSplitRatio(
            windowAdaptiveInfo = foldableWithHinge,
            isFoldableDevice = true,
            userConfiguredRatio = TwoPaneSplitRatio.FORTY_SIXTY,
            isUserOverridden = true
        )
        assertEquals(TwoPaneSplitRatio.FORTY_SIXTY, foldableOverride)

        // User override on tablet (choosing 50% - 50%) takes precedence over default 40% - 60%
        settingsViewModel.setTwoPaneSplitRatio(TwoPaneSplitRatio.HALF_HALF)
        assertTrue(settingsViewModel.uiState.value.isTwoPaneSplitRatioUserOverridden)
        val tabletOverride = resolveEffectiveTwoPaneSplitRatio(
            windowAdaptiveInfo = tabletWithoutHinge,
            isFoldableDevice = false,
            userConfiguredRatio = settingsViewModel.uiState.value.twoPaneSplitRatio,
            isUserOverridden = settingsViewModel.uiState.value.isTwoPaneSplitRatioUserOverridden
        )
        assertEquals(TwoPaneSplitRatio.HALF_HALF, tabletOverride)
    }

    @Test
    fun `confirmReset restores all settings and 2-partition split ratio to defaults`() = runTest {
        settingsViewModel.setLanguage(AppLanguage.FRENCH)
        settingsViewModel.setTheme(AppTheme.DARK)
        settingsViewModel.setAccentColor(AppAccentColor.PURPLE)
        settingsViewModel.setPressureUnit(PressureUnit.PSI)
        settingsViewModel.setMassUnit(MassUnit.LB)
        settingsViewModel.setShowWetSurface(false)
        settingsViewModel.setShowSnowSurface(false)
        settingsViewModel.setDefaultOverviewCompact(true)
        settingsViewModel.setTwoPaneSplitRatio(TwoPaneSplitRatio.HALF_HALF)

        var resetCallbackInvoked = false
        settingsViewModel.confirmReset { resetCallbackInvoked = true }

        assertTrue(resetCallbackInvoked)
        val state = settingsViewModel.uiState.value
        assertEquals(AppLanguage.SYSTEM, state.language)
        assertEquals(AppTheme.SYSTEM, state.theme)
        assertEquals(AppAccentColor.ELECTRIC_LIME, state.accentColor)
        assertEquals(PressureUnit.BAR, state.pressureUnit)
        assertEquals(MassUnit.KG, state.massUnit)
        assertTrue(state.showWetSurface)
        assertTrue(state.showSnowSurface)
        assertFalse(state.defaultOverviewCompact)
        assertEquals(TwoPaneSplitRatio.FORTY_SIXTY, state.twoPaneSplitRatio)
    }

    @Test
    fun `overview favorites filter toggles and resets automatically when no favorite bike remains`() = runTest {
        val favBike = BikeProfile(
            id = "bike-fav",
            name = "Favorite Gravel",
            category = BikeCategory.GRAVEL,
            isDefault = true,
            setups = listOf(WheelSetup(name = "Main"))
        )
        val regularBike = BikeProfile(
            id = "bike-reg",
            name = "Commuter",
            category = BikeCategory.COMMUTE,
            isDefault = false,
            setups = listOf(WheelSetup(name = "Main"))
        )
        fakeBikeRepo.insertBike(favBike)
        fakeBikeRepo.insertBike(regularBike)

        assertFalse(overviewViewModel.uiState.value.filterFavoritesOnly)
        overviewViewModel.setFavoritesFilter(true)
        assertTrue(overviewViewModel.uiState.value.filterFavoritesOnly)

        // Removing the favorite flag on the last favorite bike resets the filter automatically
        fakeBikeRepo.updateBike(favBike.copy(isDefault = false))
        assertFalse(overviewViewModel.uiState.value.filterFavoritesOnly)
    }

    @Test
    fun `setDefaultSetup marks target setup as default and pins it first in overview`() = runTest {
        val setupA = WheelSetup(id = "setup-a", name = "Road Wheels", isDefault = true)
        val setupB = WheelSetup(id = "setup-b", name = "Gravel Wheels", isDefault = false)
        val bike = BikeProfile(
            id = "bike-multi",
            name = "Allroad",
            category = BikeCategory.GRAVEL,
            setups = listOf(setupA, setupB)
        )
        fakeBikeRepo.insertBike(bike)

        val initialSetups = overviewViewModel.uiState.value.bikesWithPressures.first().setupsWithPressures.map { it.setup }
        assertEquals(listOf("setup-a", "setup-b"), initialSetups.map { it.id })
        assertTrue(setupA.isEffectiveDefault(bike.setups))
        assertFalse(setupB.isEffectiveDefault(bike.setups))

        overviewViewModel.setDefaultSetup(bike, "setup-b")

        val updatedBike = fakeBikeRepo.getBikeById("bike-multi")!!
        val reordered = overviewViewModel.uiState.value.bikesWithPressures.first().setupsWithPressures.map { it.setup }
        assertEquals("setup-b", updatedBike.primarySetup.id)
        assertEquals(listOf("setup-b", "setup-a"), reordered.map { it.id })
        assertTrue(reordered.first().isDefault)
        assertFalse(reordered.last().isDefault)

        // Deleting the default setup promotes the remaining setup to default automatically
        overviewViewModel.requestDeleteSetup(updatedBike, updatedBike.setups.first { it.id == "setup-b" })
        overviewViewModel.confirmDeleteSetup()
        val afterDeleteBike = fakeBikeRepo.getBikeById("bike-multi")!!
        assertEquals(1, afterDeleteBike.setups.size)
        assertEquals("setup-a", afterDeleteBike.setups.first().id)
        assertTrue(afterDeleteBike.setups.first().isDefault)
    }

    @Test
    fun `update banner appears when lastSeenVersionCode is older and dismisses on open or close`() = runTest {
        val currentCode = com.tirepressure.app.core.AppVersion.VERSION_CODE
        assertTrue(currentCode > 0)
        assertFalse(overviewViewModel.uiState.value.showUpdateBanner)
        assertFalse(overviewViewModel.uiState.value.showWhatsNewDialog)

        // Simulate upgrading user whose last seen version is older than current build
        fakePrefsRepo.lastSeenVersionCodeFlow.value = (currentCode - 1).coerceAtLeast(0)
        assertTrue(overviewViewModel.uiState.value.showUpdateBanner)

        // Opening What's New shows dialog, hides banner, and marks current version as seen
        overviewViewModel.openWhatsNewDialog()
        assertTrue(overviewViewModel.uiState.value.showWhatsNewDialog)
        assertFalse(overviewViewModel.uiState.value.showUpdateBanner)
        assertEquals(currentCode, fakePrefsRepo.lastSeenVersionCodeFlow.value)

        overviewViewModel.dismissWhatsNewDialog()
        assertFalse(overviewViewModel.uiState.value.showWhatsNewDialog)

        // Dismissing the banner directly also persists lastSeenVersionCode
        fakePrefsRepo.lastSeenVersionCodeFlow.value = (currentCode - 1).coerceAtLeast(0)
        assertTrue(overviewViewModel.uiState.value.showUpdateBanner)

        overviewViewModel.dismissUpdateBanner()
        assertFalse(overviewViewModel.uiState.value.showUpdateBanner)
        assertEquals(currentCode, fakePrefsRepo.lastSeenVersionCodeFlow.value)

        // Brand-new users completing onboarding should not see the update banner afterward
        fakePrefsRepo.setOnboardingCompleted(false)
        fakePrefsRepo.setLastSeenVersionCode(0)
        fakePrefsRepo.setOnboardingCompleted(true)
        assertEquals(currentCode, fakePrefsRepo.lastSeenVersionCodeFlow.value)
        assertFalse(overviewViewModel.uiState.value.showUpdateBanner)
    }

    @Test
    fun `computeAdaptivePaneDirective avoids separating vertical hinge in Book posture`() {
        val hingeBounds = Rect(418f, 0f, 422f, 720f)
        val bookPostureInfo = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(840, 720),
            windowPosture = Posture(
                isTabletop = false,
                hingeList = listOf(
                    HingeInfo(
                        bounds = hingeBounds,
                        isFlat = false,
                        isVertical = true,
                        isSeparating = true,
                        isOccluding = false
                    )
                )
            )
        )

        val directive = computeAdaptivePaneDirective(bookPostureInfo, isPortrait = false)
        assertEquals(2, directive.maxHorizontalPartitions)
        assertTrue(
            "Book posture separating hinge should populate excludedBounds",
            directive.excludedBounds.contains(hingeBounds)
        )

        val overviewOnlyDirective = computeAdaptivePaneDirective(
            bookPostureInfo,
            isPortrait = false,
            hasActiveDetailPane = false
        )
        assertEquals(1, overviewOnlyDirective.maxHorizontalPartitions)
        assertTrue(
            "Single-pane overview mode should not exclude hinge bounds",
            overviewOnlyDirective.excludedBounds.isEmpty()
        )

        val portraitDirective = computeAdaptivePaneDirective(bookPostureInfo, isPortrait = true)
        assertEquals(1, portraitDirective.maxHorizontalPartitions)
        assertTrue(
            "Portrait 1-partition mode should not exclude hinge bounds",
            portraitDirective.excludedBounds.isEmpty()
        )
    }

    @Test
    fun `isTabletopPostureActive distinguishes foldable postures`() {
        val flatUnfolded = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(840, 720),
            windowPosture = Posture(
                isTabletop = false,
                hingeList = listOf(
                    HingeInfo(
                        bounds = Rect(418f, 0f, 422f, 720f),
                        isFlat = true,
                        isVertical = true,
                        isSeparating = false,
                        isOccluding = false
                    )
                )
            )
        )
        assertFalse(isTabletopPostureActive(flatUnfolded))

        val bookPosture = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(840, 720),
            windowPosture = Posture(
                isTabletop = false,
                hingeList = listOf(
                    HingeInfo(
                        bounds = Rect(418f, 0f, 422f, 720f),
                        isFlat = false,
                        isVertical = true,
                        isSeparating = true,
                        isOccluding = false
                    )
                )
            )
        )
        assertFalse(isTabletopPostureActive(bookPosture))

        val tabletopFlag = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(840, 720),
            windowPosture = Posture(isTabletop = true)
        )
        assertTrue(isTabletopPostureActive(tabletopFlag))

        val horizontalHalfFold = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(720, 840),
            windowPosture = Posture(
                isTabletop = false,
                hingeList = listOf(
                    HingeInfo(
                        bounds = Rect(0f, 418f, 720f, 422f),
                        isFlat = false,
                        isVertical = false,
                        isSeparating = true,
                        isOccluding = false
                    )
                )
            )
        )
        assertTrue(isTabletopPostureActive(horizontalHalfFold))

        val tablet = WindowAdaptiveInfo(
            windowSizeClass = WindowSizeClass(1280, 800),
            windowPosture = Posture()
        )
        assertFalse(isTabletopPostureActive(tablet))
    }

    @Test
    fun `SettingsViewModel readAndValidateImportJson parses valid JSON and reports invalid JSON`() = runTest {
        fakeBikeRepo.insertBike(
            BikeProfile(
                id = "b-drop",
                name = "Gravel Test",
                category = BikeCategory.GRAVEL,
                bikeWeightKg = 9.5,
                setups = listOf(WheelSetup(name = "All-Road", isDefault = true))
            )
        )
        val validJson = backupManager.exportToJson()

        settingsViewModel.readAndValidateImportJson(validJson)
        val pending = settingsViewModel.uiState.value.pendingImportPayload
        assertNotNull(pending)
        assertEquals(1, pending!!.bikes.size)
        assertEquals("Gravel Test", pending.bikes.first().name)

        settingsViewModel.cancelImport()
        assertNull(settingsViewModel.uiState.value.pendingImportPayload)

        settingsViewModel.readAndValidateImportJson("{ not valid json")
        assertNull(settingsViewModel.uiState.value.pendingImportPayload)
        assertNotNull(settingsViewModel.uiState.value.errorMessage)
    }

    @Test
    fun `keyboard shortcuts button shown only for physical keyboard or desktop`() {
        assertFalse(
            shouldShowKeyboardShortcutsAction(
                hasFeaturePc = false,
                uiModeType = Configuration.UI_MODE_TYPE_NORMAL,
                configKeyboard = Configuration.KEYBOARD_NOKEYS,
                hardKeyboardHidden = Configuration.HARDKEYBOARDHIDDEN_YES,
                hasConnectedPhysicalAlphabeticKeyboard = false
            )
        )
        assertTrue(
            shouldShowKeyboardShortcutsAction(
                hasFeaturePc = false,
                uiModeType = Configuration.UI_MODE_TYPE_NORMAL,
                configKeyboard = Configuration.KEYBOARD_QWERTY,
                hardKeyboardHidden = Configuration.HARDKEYBOARDHIDDEN_NO,
                hasConnectedPhysicalAlphabeticKeyboard = false
            )
        )
        assertTrue(
            shouldShowKeyboardShortcutsAction(
                hasFeaturePc = false,
                uiModeType = Configuration.UI_MODE_TYPE_NORMAL,
                configKeyboard = Configuration.KEYBOARD_NOKEYS,
                hardKeyboardHidden = Configuration.HARDKEYBOARDHIDDEN_YES,
                hasConnectedPhysicalAlphabeticKeyboard = true
            )
        )
        assertTrue(
            shouldShowKeyboardShortcutsAction(
                hasFeaturePc = true,
                uiModeType = Configuration.UI_MODE_TYPE_NORMAL,
                configKeyboard = Configuration.KEYBOARD_NOKEYS,
                hardKeyboardHidden = Configuration.HARDKEYBOARDHIDDEN_YES,
                hasConnectedPhysicalAlphabeticKeyboard = false
            )
        )
        assertTrue(
            shouldShowKeyboardShortcutsAction(
                hasFeaturePc = false,
                uiModeType = Configuration.UI_MODE_TYPE_DESK,
                configKeyboard = Configuration.KEYBOARD_NOKEYS,
                hardKeyboardHidden = Configuration.HARDKEYBOARDHIDDEN_YES,
                hasConnectedPhysicalAlphabeticKeyboard = false
            )
        )
    }

    @Test
    fun `workshop accent readable content color always selects pure Black or White`() {
        AppAccentColor.entries.forEach { accent ->
            val darkPrimary = accent.getPrimary(isDark = true)
            val lightPrimary = accent.getPrimary(isDark = false)
            val darkFg = workshopAccentReadableContentColor(darkPrimary)
            val lightFg = workshopAccentReadableContentColor(lightPrimary)
            assertEquals("Dark $accent must use Black text", Color.Black, darkFg)
            assertEquals("Light $accent must use White text", Color.White, lightFg)
        }
    }

    @Test
    fun `computeWorkshopPressureFontSizeSp scales up short values and fits long kPa digits`() {
        val cardWidthDp = 320f
        val cardHeightDp = 260f
        val psiSize = computeWorkshopPressureFontSizeSp(cardWidthDp, cardHeightDp, "24.1")
        val kpaDecimalSize = computeWorkshopPressureFontSizeSp(cardWidthDp, cardHeightDp, "450.5")
        val kpaIntSize = computeWorkshopPressureFontSizeSp(cardWidthDp, cardHeightDp, "700")

        assertTrue("PSI size ($psiSize) should be larger than 5-char kPa size ($kpaDecimalSize)", psiSize > kpaDecimalSize)
        assertTrue("Long kPa text width should stay within card width", kpaDecimalSize * 3.22f <= cardWidthDp)
        assertTrue("Integer kPa text width should stay within card width", kpaIntSize * 2.10f <= cardWidthDp)
    }

    @Test
    fun `isStrictlyPortraitOrientation treats 1x1 square foldables as eligible for dual pane`() {
        assertFalse(isStrictlyPortraitOrientation(screenWidthDp = 823, screenHeightDp = 823))
        assertFalse(isStrictlyPortraitOrientation(screenWidthDp = 981, screenHeightDp = 736))
        assertTrue(isStrictlyPortraitOrientation(screenWidthDp = 736, screenHeightDp = 981))
    }

    private class FakeBikeRepository : BikeRepository {
        private val bikes = mutableListOf<BikeProfile>()
        private val flow = MutableStateFlow<List<BikeProfile>>(emptyList())

        override fun getAllBikes(): Flow<List<BikeProfile>> = flow
        override suspend fun getAllBikesList(): List<BikeProfile> = bikes.toList()
        override suspend fun getBikeById(id: String): BikeProfile? = bikes.find { it.id == id }
        override suspend fun insertBike(bike: BikeProfile) {
            bikes.add(bike)
            flow.value = bikes.toList()
        }
        override suspend fun updateBike(bike: BikeProfile) {
            bikes.removeAll { it.id == bike.id }
            bikes.add(bike)
            flow.value = bikes.toList()
        }
        override suspend fun deleteBike(id: String) {
            bikes.removeAll { it.id == id }
            flow.value = bikes.toList()
        }
        override suspend fun setDefaultBike(id: String) {}
        override suspend fun toggleFavoriteBike(id: String) {}
        override suspend fun reconcileFavorites(mode: FavoriteMode) {}
        override suspend fun duplicateBike(id: String): BikeProfile? = null
        override suspend fun replaceAll(bikes: List<BikeProfile>) {
            this.bikes.clear()
            this.bikes.addAll(bikes)
            flow.value = this.bikes.toList()
        }
        override suspend fun clearAll() {
            bikes.clear()
            flow.value = emptyList()
        }
    }

    private class FakePreferencesRepository : PreferencesRepository {
        override val themeFlow = MutableStateFlow(AppTheme.SYSTEM)
        override val appLanguageFlow = MutableStateFlow(AppLanguage.SYSTEM)
        override val massUnitFlow = MutableStateFlow(MassUnit.KG)
        override val pressureUnitFlow = MutableStateFlow(PressureUnit.BAR)
        override val riderWeightFlow = MutableStateFlow(75.0)
        override val isOnboardingCompletedFlow = MutableStateFlow(true)
        override val selectedBikeIdFlow = MutableStateFlow<String?>(null)
        override val showWetSurfaceFlow = MutableStateFlow(true)
        override val showSnowSurfaceFlow = MutableStateFlow(true)
        override val defaultOverviewCompactFlow = MutableStateFlow(false)
        override val favoriteModeFlow = MutableStateFlow(FavoriteMode.GLOBAL)
        override val accentColorFlow = MutableStateFlow(AppAccentColor.ELECTRIC_LIME)
        override val twoPaneSplitRatioFlow = MutableStateFlow(TwoPaneSplitRatio.FORTY_SIXTY)
        override val isTwoPaneSplitRatioOverriddenFlow = MutableStateFlow(false)
        override val lastSeenVersionCodeFlow = MutableStateFlow(com.tirepressure.app.core.AppVersion.VERSION_CODE)

        override suspend fun setTheme(theme: AppTheme) { themeFlow.value = theme }
        override suspend fun setAppLanguage(language: AppLanguage) { appLanguageFlow.value = language }
        override suspend fun setMassUnit(unit: MassUnit) { massUnitFlow.value = unit }
        override suspend fun setPressureUnit(unit: PressureUnit) { pressureUnitFlow.value = unit }
        override suspend fun setRiderWeight(weightKg: Double) { riderWeightFlow.value = weightKg }
        override suspend fun setOnboardingCompleted(completed: Boolean) {
            isOnboardingCompletedFlow.value = completed
            if (completed) {
                lastSeenVersionCodeFlow.value = com.tirepressure.app.core.AppVersion.VERSION_CODE
            }
        }
        override suspend fun setSelectedBikeId(id: String?) { selectedBikeIdFlow.value = id }
        override suspend fun setShowWetSurface(show: Boolean) { showWetSurfaceFlow.value = show }
        override suspend fun setShowSnowSurface(show: Boolean) { showSnowSurfaceFlow.value = show }
        override suspend fun setDefaultOverviewCompact(compact: Boolean) { defaultOverviewCompactFlow.value = compact }
        override suspend fun setFavoriteMode(mode: FavoriteMode) { favoriteModeFlow.value = mode }
        override suspend fun setAccentColor(color: AppAccentColor) { accentColorFlow.value = color }
        override suspend fun setTwoPaneSplitRatio(ratio: TwoPaneSplitRatio) {
            twoPaneSplitRatioFlow.value = ratio
            isTwoPaneSplitRatioOverriddenFlow.value = true
        }
        override suspend fun clearTwoPaneSplitRatioOverride() {
            twoPaneSplitRatioFlow.value = TwoPaneSplitRatio.FORTY_SIXTY
            isTwoPaneSplitRatioOverriddenFlow.value = false
        }
        override suspend fun setLastSeenVersionCode(versionCode: Int) { lastSeenVersionCodeFlow.value = versionCode }
        override suspend fun clear() {
            themeFlow.value = AppTheme.SYSTEM
            appLanguageFlow.value = AppLanguage.SYSTEM
            massUnitFlow.value = MassUnit.KG
            pressureUnitFlow.value = PressureUnit.BAR
            riderWeightFlow.value = 75.0
            isOnboardingCompletedFlow.value = false
            selectedBikeIdFlow.value = null
            showWetSurfaceFlow.value = true
            showSnowSurfaceFlow.value = true
            defaultOverviewCompactFlow.value = false
            favoriteModeFlow.value = FavoriteMode.GLOBAL
            accentColorFlow.value = AppAccentColor.ELECTRIC_LIME
            twoPaneSplitRatioFlow.value = TwoPaneSplitRatio.FORTY_SIXTY
            isTwoPaneSplitRatioOverriddenFlow.value = false
            lastSeenVersionCodeFlow.value = 0
        }
    }
}

