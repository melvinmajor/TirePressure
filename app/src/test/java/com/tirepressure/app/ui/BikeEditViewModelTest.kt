package com.tirepressure.app.ui

import com.tirepressure.app.core.model.MassUnit
import com.tirepressure.app.domain.model.BikeCategory
import com.tirepressure.app.domain.model.BikeProfile
import com.tirepressure.app.domain.model.RideStyle
import com.tirepressure.app.domain.model.TireConfig
import com.tirepressure.app.domain.model.WheelSetup
import com.tirepressure.app.domain.repository.BikeRepository
import com.tirepressure.app.ui.bikes.BikeEditViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BikeEditViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeBikeRepo: FakeBikeRepository
    private lateinit var viewModel: BikeEditViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeBikeRepo = FakeBikeRepository()
        viewModel = BikeEditViewModel(fakeBikeRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testConfigurationChangePreservesData() = runTest {
        // Initial load for new bike
        viewModel.loadBikeIfNeeded("new", MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()

        // User enters some data
        viewModel.setName("Trek Emonda")
        viewModel.setBrand("Trek")
        viewModel.setModel("SLR 7")
        viewModel.setBikeCategory(BikeCategory.ROAD)

        assertEquals("Trek Emonda", viewModel.uiState.value.name)
        assertEquals("Trek", viewModel.uiState.value.brand)

        // Simulate configuration change (device rotation / fold) where loadBikeIfNeeded is called again
        viewModel.loadBikeIfNeeded("new", MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()

        // Verify data was NOT lost / NOT reset
        assertEquals("Trek Emonda", viewModel.uiState.value.name)
        assertEquals("Trek", viewModel.uiState.value.brand)
        assertEquals("SLR 7", viewModel.uiState.value.model)
        assertEquals(BikeCategory.ROAD, viewModel.uiState.value.bikeCategory)
    }

    @Test
    fun testSaveBikePersistsToRepository() = runTest {
        viewModel.loadBikeIfNeeded("new", MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.setName("Specialized Tarmac")
        viewModel.setBrand("Specialized")

        var saved = false
        viewModel.saveBike(
            massUnit = MassUnit.KG,
            nameRequiredError = "Name required",
            onSaved = { saved = true }
        )
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue("onSaved callback should be called", saved)
        val bikes = fakeBikeRepo.getAllBikesList()
        assertEquals(1, bikes.size)
        assertEquals("Specialized Tarmac", bikes[0].name)
        assertEquals("Specialized", bikes[0].brand)
    }

    @Test
    fun testAddSetupDialogDraftPreservation() = runTest {
        viewModel.loadBikeIfNeeded("new", MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.startAddSetup("Configuration")
        assertTrue(viewModel.uiState.value.showAddSetupDialog)
        assertNotNull(viewModel.uiState.value.addSetupDraft)

        val draft = viewModel.uiState.value.addSetupDraft!!
        viewModel.updateAddSetupDraft(draft.copy(setupName = "Montagne"))
        assertEquals("Montagne", viewModel.uiState.value.addSetupDraft?.setupName)

        // Cancel dialog
        viewModel.cancelAddSetup()
        assertFalse(viewModel.uiState.value.showAddSetupDialog)
        assertNull(viewModel.uiState.value.addSetupDraft)
    }

    @Test
    fun testLoadBikeSelectsInitialSetupAndUpdatesOnNewSetupId() = runTest {
        val bike = BikeProfile(
            id = "bike-1",
            name = "Gravel Bike",
            category = BikeCategory.GRAVEL,
            bikeWeightKg = 9.5,
            setups = listOf(
                WheelSetup(id = "setup-1", name = "Road Wheelset", isDefault = true),
                WheelSetup(id = "setup-2", name = "Gravel 40mm"),
                WheelSetup(id = "setup-3", name = "Winter Mud")
            )
        )
        fakeBikeRepo.insertBike(bike)

        viewModel.loadBikeIfNeeded(bike.id, MassUnit.KG, "Default Setup", initialSetupId = "setup-2")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.selectedSetupIndex)

        // Switching to a different setup of the same loaded bike updates selectedSetupIndex
        viewModel.loadBikeIfNeeded(bike.id, MassUnit.KG, "Default Setup", initialSetupId = "setup-3")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.selectedSetupIndex)
    }

    @Test
    fun testTireWidthUnitSavedAndFormattedWithMaxTwoDecimals() = runTest {
        assertEquals(
            "2.35 in",
            TireConfig(widthMm = 2.35 * 25.4, isWidthInInches = true).formatWidthWithUnit(RideStyle.ROAD, " in", "mm")
        )
        assertEquals(
            "59.69mm",
            TireConfig(widthMm = 2.35 * 25.4, isWidthInInches = false).formatWidthWithUnit(RideStyle.XC_MTB, " in", "mm")
        )

        viewModel.loadBikeIfNeeded("new", MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.setName("Trail MTB")
        viewModel.setBikeCategory(BikeCategory.MTB)
        val currentSetup = viewModel.uiState.value.setups.first()
        viewModel.updateSetups(
            listOf(
                currentSetup.copy(
                    frontTire = currentSetup.frontTire.copy(widthMm = 55.0, isWidthInInches = false),
                    rearTire = currentSetup.rearTire.copy(widthMm = 55.0, isWidthInInches = false)
                )
            )
        )

        var saved = false
        viewModel.saveBike(
            massUnit = MassUnit.KG,
            nameRequiredError = "Name required",
            onSaved = { saved = true }
        )
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(saved)
        val savedBike = fakeBikeRepo.getAllBikesList().single()
        assertEquals(false, savedBike.setups.first().frontTire.isWidthInInches)
        assertEquals(false, savedBike.setups.first().rearTire.isWidthInInches)
        assertEquals("55mm", savedBike.setups.first().frontTire.formatWidthWithUnit(RideStyle.XC_MTB, " in", "mm"))
    }

    @Test
    fun testHasUnsavedChangesTracksEditsRevertsAndSave() = runTest {
        val bike = BikeProfile(
            id = "bike-dirty-check",
            name = "Endurace",
            category = BikeCategory.ROAD,
            bikeWeightKg = 8.0,
            setups = listOf(WheelSetup(id = "s1", name = "Race", isDefault = true))
        )
        fakeBikeRepo.insertBike(bike)

        // Freshly loaded existing bike has no unsaved edits
        viewModel.loadBikeIfNeeded(bike.id, MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.hasUnsavedChanges)

        // UI-only expand/collapse toggles must not count as unsaved edits
        viewModel.toggleGeneralInfoExpanded()
        assertFalse(viewModel.uiState.value.hasUnsavedChanges)

        // Editing bike name or tire width marks state as dirty
        viewModel.setName("Endurace CF SLX")
        assertTrue(viewModel.uiState.value.hasUnsavedChanges)

        // Reverting back to initial name clears unsaved flag
        viewModel.setName("Endurace")
        assertFalse(viewModel.uiState.value.hasUnsavedChanges)

        // Editing setup tire width marks state as dirty
        val setup = viewModel.uiState.value.setups.first()
        viewModel.updateSetups(listOf(setup.copy(frontTire = setup.frontTire.copy(widthMm = 32.0))))
        assertTrue(viewModel.uiState.value.hasUnsavedChanges)

        // Saving clears unsaved state via reset
        var saved = false
        viewModel.saveBike(
            massUnit = MassUnit.KG,
            nameRequiredError = "Name required",
            onSaved = { saved = true }
        )
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(saved)
        assertFalse(viewModel.uiState.value.hasUnsavedChanges)
    }

    @Test
    fun testSaveBikeBlockedOnRimTireMismatchAndAllowedOnceFixedOrForHooklessLimitOnly() = runTest {
        viewModel.loadBikeIfNeeded("new", MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.setName("Wide Aero Mismatch")
        viewModel.setBikeCategory(BikeCategory.GRAVEL)

        // Configure invalid Wide Aero Hookless (32mm rim with 28mm tire)
        val initialSetup = viewModel.uiState.value.setups.first()
        viewModel.updateSetups(
            listOf(
                initialSetup.copy(
                    frontTire = TireConfig(28.0),
                    rearTire = TireConfig(28.0),
                    frontWheel = initialSetup.frontWheel.copy(
                        innerRimWidthMm = 32.0,
                        rimType = com.tirepressure.app.domain.model.RimType.WIDE_AERO_HOOKLESS
                    ),
                    rearWheel = initialSetup.rearWheel.copy(
                        innerRimWidthMm = 32.0,
                        rimType = com.tirepressure.app.domain.model.RimType.WIDE_AERO_HOOKLESS
                    )
                )
            )
        )
        assertTrue(viewModel.uiState.value.hasRimTireMismatch)
        assertEquals(0, viewModel.revealIncompatibleSetup())
        assertTrue(viewModel.uiState.value.isFrontWheelExpanded)

        var saved = false
        viewModel.saveBike(
            massUnit = MassUnit.KG,
            nameRequiredError = "Name required",
            onSaved = { saved = true }
        )
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse("saveBike must block persistence when rim/tire mismatch exists", saved)
        assertTrue(fakeBikeRepo.getAllBikesList().isEmpty())
        assertTrue(viewModel.uiState.value.isFrontWheelExpanded)

        // Fixing tire width to 40mm clears mismatch and allows save
        val mismatchSetup = viewModel.uiState.value.setups.first()
        viewModel.updateSetups(
            listOf(
                mismatchSetup.copy(
                    frontTire = TireConfig(40.0),
                    rearTire = TireConfig(40.0)
                )
            )
        )
        assertFalse(viewModel.uiState.value.hasRimTireMismatch)
        assertNull(viewModel.revealIncompatibleSetup())

        viewModel.saveBike(
            massUnit = MassUnit.KG,
            nameRequiredError = "Name required",
            onSaved = { saved = true }
        )
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue("saveBike must succeed once rim/tire mismatch is resolved", saved)
        assertEquals(1, fakeBikeRepo.getAllBikesList().size)

        // Hookless pressure limit alone (with compatible rim/tire) must NOT block saving
        viewModel.loadBikeIfNeeded("new", MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.setName("Compatible Hookless 28mm")
        viewModel.setBikeCategory(BikeCategory.ROAD)
        assertFalse(viewModel.uiState.value.hasRimTireMismatch)

        var hooklessSaved = false
        viewModel.saveBike(
            massUnit = MassUnit.KG,
            nameRequiredError = "Name required",
            onSaved = { hooklessSaved = true }
        )
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue("Hookless pressure cap alone must not block saving", hooklessSaved)
        assertEquals(2, fakeBikeRepo.getAllBikesList().size)
    }

    @Test
    fun testNumericBoundsSidewallAndBiasPersistence() = runTest {
        viewModel.loadBikeIfNeeded("new", MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.setName("Validated Gravel")

        // Out-of-range bike weight blocks saving and targets GeneralInfo
        viewModel.setBikeWeightInput("0.5")
        var saved = false
        viewModel.saveBike(MassUnit.KG, "Name required", onSaved = { saved = true })
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(saved)
        assertEquals(
            com.tirepressure.app.ui.bikes.ValidationJumpTarget.GeneralInfo,
            viewModel.revealFirstValidationIssue(MassUnit.KG)
        )

        // Restore bike weight, break luggage weight
        viewModel.setBikeWeightInput("9.0")
        val s0 = viewModel.uiState.value.setups.first()
        viewModel.updateSetups(listOf(s0.copy(luggageWeightKg = 80.0)))
        assertEquals(
            com.tirepressure.app.ui.bikes.ValidationJumpTarget.SetupLuggage(0),
            viewModel.revealFirstValidationIssue(MassUnit.KG)
        )

        // Break tire width & sidewall min >= max
        viewModel.updateSetups(listOf(s0.copy(luggageWeightKg = 0.0, frontTire = TireConfig(5.0))))
        assertTrue(viewModel.uiState.value.validate(MassUnit.KG).hasNumericBoundsError)
        viewModel.updateSetups(listOf(s0.copy(luggageWeightKg = 0.0, frontTire = TireConfig(40.0, minPressureBar = 4.5, maxPressureBar = 3.5))))
        assertTrue(viewModel.uiState.value.validate(MassUnit.KG).hasNumericBoundsError)

        // Valid independent front/rear sidewall limits + pressure bias persist cleanly
        viewModel.updateSetups(
            listOf(
                s0.copy(
                    luggageWeightKg = 0.0,
                    pressureBiasPercent = -6,
                    frontTire = TireConfig(40.0, minPressureBar = 2.0, maxPressureBar = 4.0),
                    rearTire = TireConfig(40.0, minPressureBar = 2.5, maxPressureBar = 4.5)
                )
            )
        )
        viewModel.saveBike(MassUnit.KG, "Name required", onSaved = { saved = true })
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(saved)
        val stored = fakeBikeRepo.getAllBikesList().single()
        assertEquals(-6, stored.setups.first().pressureBiasPercent)
        assertEquals(4.0, stored.setups.first().frontTire.maxPressureBar!!, 0.001)
        assertEquals(4.5, stored.setups.first().rearTire.maxPressureBar!!, 0.001)

        // Reopening a bike with distinct front/rear sidewall limits sets isSameWheels = false
        viewModel.loadBikeIfNeeded(stored.id, MassUnit.KG, "Default Setup")
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isSameWheels)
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
        override suspend fun reconcileFavorites(mode: com.tirepressure.app.core.model.FavoriteMode) {}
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
}

