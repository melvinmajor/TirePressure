package com.tirepressure.app.ui.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tirepressure.app.core.model.MassUnit
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.core.util.UnitConverter
import com.tirepressure.app.domain.calculator.PneumaticTirePressureCalculator
import com.tirepressure.app.domain.calculator.TirePressureCalculator
import com.tirepressure.app.domain.model.*
import com.tirepressure.app.domain.repository.BikeRepository
import com.tirepressure.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class EditBikeDraft(
    val bikeId: String,
    val name: String,
    val brand: String = "",
    val model: String = "",
    val yearInput: String = "",
    val frameSize: String = "",
    val weightInput: String = "",
    val category: BikeCategory = BikeCategory.ROAD,
    val isDefault: Boolean = false,
    val nameError: String? = null
)

data class AddSetupDraft(
    val bikeId: String,
    val bikeName: String,
    val bikeWeightKg: Double = 8.0,
    val bikeCategory: BikeCategory = BikeCategory.ROAD,
    val setupName: String = "",
    val useExistingTemplate: Boolean = true,
    val selectedTemplateIndex: Int = 0,
    val setupRideStyle: RideStyle? = null
)

data class OverviewUiState(
    val bikesWithPressures: List<BikeOverviewData> = emptyList(),
    val riderWeightKg: Double = 75.0,
    val massUnit: MassUnit = MassUnit.KG,
    val pressureUnit: PressureUnit = PressureUnit.BAR,
    val showWetSurface: Boolean = true,
    val showSnowSurface: Boolean = false,
    val defaultOverviewCompact: Boolean = false,
    val filterFavoritesOnly: Boolean = false,
    val showUpdateBanner: Boolean = false,
    val showWhatsNewDialog: Boolean = false,
    val isLoading: Boolean = false,
    val bikeToDelete: BikeProfile? = null,
    val setupToDelete: Pair<BikeProfile, WheelSetup>? = null,
    val editingBikeDraft: EditBikeDraft? = null,
    val addSetupDraft: AddSetupDraft? = null
)

private data class OverviewDisplayOptions(
    val showWet: Boolean,
    val showSnow: Boolean,
    val defaultCompact: Boolean,
    val filterFavoritesOnly: Boolean,
    val showUpdateBanner: Boolean,
    val bannerEpoch: Int
)

private data class BannerSignal(
    val show: Boolean,
    val epoch: Int
)

private data class OverviewTransientState(
    val showWhatsNewDialog: Boolean = false,
    val dismissedBannerEpoch: Int? = null,
    val bikeToDelete: BikeProfile? = null,
    val setupToDelete: Pair<BikeProfile, WheelSetup>? = null,
    val editingBikeDraft: EditBikeDraft? = null,
    val addSetupDraft: AddSetupDraft? = null
)

private data class BaseOverviewPayload(
    val uiState: OverviewUiState,
    val bannerEpoch: Int
)

class OverviewViewModel(
    private val bikeRepository: BikeRepository,
    private val preferencesRepository: PreferencesRepository,
    private val calculator: TirePressureCalculator = PneumaticTirePressureCalculator(),
    sharingStarted: SharingStarted = SharingStarted.WhileSubscribed(5_000)
) : ViewModel() {

    private val _filterFavoritesOnly = MutableStateFlow(false)
    private val _transientState = MutableStateFlow(OverviewTransientState())

    @Volatile
    private var latestBannerEpoch: Int = 0

    private val bannerSignalFlow: Flow<BannerSignal> = combine(
        preferencesRepository.isOnboardingCompletedFlow,
        preferencesRepository.lastSeenVersionCodeFlow
    ) { onboardingDone, lastSeenCode ->
        onboardingDone && lastSeenCode < com.tirepressure.app.core.AppVersion.VERSION_CODE
    }
        .distinctUntilChanged()
        .runningFold(BannerSignal(show = false, epoch = 0)) { acc, show ->
            BannerSignal(show = show, epoch = acc.epoch + 1)
        }
        .drop(1)
        .onEach { latestBannerEpoch = it.epoch }

    private val baseOverviewFlow: Flow<BaseOverviewPayload> = combine(
        bikeRepository.getAllBikes(),
        preferencesRepository.riderWeightFlow,
        preferencesRepository.massUnitFlow,
        preferencesRepository.pressureUnitFlow,
        combine(
            preferencesRepository.showWetSurfaceFlow,
            preferencesRepository.showSnowSurfaceFlow,
            preferencesRepository.defaultOverviewCompactFlow,
            _filterFavoritesOnly,
            bannerSignalFlow
        ) { wet, snow, defaultCompact, favOnly, bannerSignal ->
            OverviewDisplayOptions(
                wet,
                snow,
                defaultCompact,
                favOnly,
                bannerSignal.show,
                bannerSignal.epoch
            )
        }
    ) { bikes, riderWeight, massUnit, pressureUnit, options ->
        val showWet = options.showWet
        val showSnow = options.showSnow
        val defaultCompact = options.defaultCompact
        val hasFavorites = bikes.any { it.isDefault }
        val effectiveFavoritesOnly = options.filterFavoritesOnly && hasFavorites
        if (options.filterFavoritesOnly && !hasFavorites) {
            _filterFavoritesOnly.value = false
        }
        val list = bikes.map { bike ->
            val setupsWithPressures = bike.sortedSetups.map { setup ->
                val effectiveStyle = setup.getEffectiveRideStyle(bike.category)
                val baseInput = PressureCalculationInput(
                    riderWeightKg = riderWeight,
                    bikeWeightKg = bike.bikeWeightKg,
                    luggageWeightKg = setup.luggageWeightKg,
                    rideStyle = effectiveStyle,
                    frontTire = setup.frontTire,
                    rearTire = setup.rearTire,
                    frontWheel = setup.frontWheel,
                    rearWheel = setup.rearWheel
                )

                val dryRes = calculator.calculate(baseInput.copy(surfaceCondition = SurfaceCondition.DRY))
                val wetRes = calculator.calculate(baseInput.copy(surfaceCondition = SurfaceCondition.WET))
                val snowRes = calculator.calculate(baseInput.copy(surfaceCondition = SurfaceCondition.SNOW))

                SetupMultiSurfaceResult(
                    setup = setup,
                    dryResult = dryRes,
                    wetResult = wetRes,
                    snowResult = snowRes
                )
            }

            BikeOverviewData(
                bike = bike,
                setupsWithPressures = setupsWithPressures
            )
        }

        BaseOverviewPayload(
            uiState = OverviewUiState(
                bikesWithPressures = list,
                riderWeightKg = riderWeight,
                massUnit = massUnit,
                pressureUnit = pressureUnit,
                showWetSurface = showWet,
                showSnowSurface = showSnow,
                defaultOverviewCompact = defaultCompact,
                filterFavoritesOnly = effectiveFavoritesOnly,
                showUpdateBanner = options.showUpdateBanner,
                isLoading = false
            ),
            bannerEpoch = options.bannerEpoch
        )
    }

    val uiState: StateFlow<OverviewUiState> = combine(
        baseOverviewFlow,
        _transientState
    ) { payload, transient ->
        val bannerDismissedForCurrentEpoch = transient.dismissedBannerEpoch == payload.bannerEpoch
        payload.uiState.copy(
            showUpdateBanner = payload.uiState.showUpdateBanner && !bannerDismissedForCurrentEpoch,
            showWhatsNewDialog = transient.showWhatsNewDialog,
            bikeToDelete = transient.bikeToDelete,
            setupToDelete = transient.setupToDelete,
            editingBikeDraft = transient.editingBikeDraft,
            addSetupDraft = transient.addSetupDraft
        )
    }.stateIn(
        scope = viewModelScope,
        started = sharingStarted,
        initialValue = OverviewUiState()
    )

    fun startEditBikeInfo(bike: BikeProfile, massUnit: MassUnit) {
        val initialWeightInUserUnit = UnitConverter.fromKg(bike.bikeWeightKg, massUnit)
        val weightStr = String.format(java.util.Locale.US, "%.1f", initialWeightInUserUnit).replace(',', '.')
        _transientState.update {
            it.copy(
                editingBikeDraft = EditBikeDraft(
                    bikeId = bike.id,
                    name = bike.name,
                    brand = bike.brand,
                    model = bike.model,
                    yearInput = bike.year?.toString() ?: "",
                    frameSize = bike.frameSize,
                    weightInput = weightStr,
                    category = bike.category,
                    isDefault = bike.isDefault
                )
            )
        }
    }

    fun updateEditBikeDraft(draft: EditBikeDraft) {
        _transientState.update { it.copy(editingBikeDraft = draft) }
    }

    fun cancelEditBikeInfo() {
        _transientState.update { it.copy(editingBikeDraft = null) }
    }

    fun confirmEditBikeInfo(updatedBike: BikeProfile) {
        viewModelScope.launch {
            bikeRepository.updateBike(updatedBike)
            _transientState.update { it.copy(editingBikeDraft = null) }
        }
    }

    fun startAddSetup(bike: BikeProfile, defaultSetupPrefix: String) {
        _transientState.update {
            it.copy(
                addSetupDraft = AddSetupDraft(
                    bikeId = bike.id,
                    bikeName = bike.name,
                    bikeWeightKg = bike.bikeWeightKg,
                    bikeCategory = bike.category,
                    setupName = "$defaultSetupPrefix ${bike.setups.size + 1}",
                    useExistingTemplate = bike.setups.isNotEmpty(),
                    selectedTemplateIndex = 0,
                    setupRideStyle = if (bike.setups.isNotEmpty()) bike.setups[0].getEffectiveRideStyle(bike.category)
                    else bike.category.defaultRideStyle
                )
            )
        }
    }

    fun updateAddSetupDraft(draft: AddSetupDraft) {
        _transientState.update { it.copy(addSetupDraft = draft) }
    }

    fun cancelAddSetup() {
        _transientState.update { it.copy(addSetupDraft = null) }
    }

    fun setPressureUnit(unit: PressureUnit) {
        viewModelScope.launch {
            preferencesRepository.setPressureUnit(unit)
        }
    }

    fun requestDeleteBike(bike: BikeProfile) {
        _transientState.update { it.copy(bikeToDelete = bike) }
    }

    fun cancelDeleteBike() {
        _transientState.update { it.copy(bikeToDelete = null) }
    }

    fun confirmDeleteBike() {
        val bike = _transientState.value.bikeToDelete ?: return
        viewModelScope.launch {
            bikeRepository.deleteBike(bike.id)
            _transientState.update { it.copy(bikeToDelete = null) }
        }
    }

    fun updateBike(bike: BikeProfile) {
        viewModelScope.launch {
            bikeRepository.updateBike(bike)
        }
    }

    fun toggleFavoriteBike(bike: BikeProfile) {
        viewModelScope.launch {
            bikeRepository.toggleFavoriteBike(bike.id)
        }
    }

    fun duplicateBike(bike: BikeProfile, copySuffix: String = " (copy)") {
        viewModelScope.launch {
            val duplicate = bike.copy(
                id = UUID.randomUUID().toString(),
                name = "${bike.name} $copySuffix".trim(),
                isDefault = false,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            bikeRepository.insertBike(duplicate)
        }
    }

    fun addSetupToBike(
        bike: BikeProfile,
        setupName: String,
        templateSetup: WheelSetup? = null,
        overrideRideStyle: RideStyle? = null,
        defaultNamePrefix: String = "Setup"
    ) {
        viewModelScope.launch {
            val newSetup = if (templateSetup != null) {
                templateSetup.copy(
                    id = UUID.randomUUID().toString(),
                    name = setupName.ifBlank { "$defaultNamePrefix ${bike.setups.size + 1}" },
                    rideStyle = overrideRideStyle ?: templateSetup.rideStyle ?: bike.category.defaultRideStyle,
                    isDefault = false
                )
            } else {
                val targetStyle = overrideRideStyle ?: bike.category.defaultRideStyle
                val validDiameters = WheelDiameter.getOptionsForStyle(targetStyle)
                WheelSetup(
                    id = UUID.randomUUID().toString(),
                    name = setupName.ifBlank { "$defaultNamePrefix ${bike.setups.size + 1}" },
                    rideStyle = targetStyle,
                    frontTire = TireConfig(
                        widthMm = targetStyle.defaultTireWidthMm,
                        casing = targetStyle.defaultTireCasing,
                        isWidthInInches = targetStyle.isMtbInches
                    ),
                    rearTire = TireConfig(
                        widthMm = targetStyle.defaultTireWidthMm,
                        casing = targetStyle.defaultTireCasing,
                        isWidthInInches = targetStyle.isMtbInches
                    ),
                    frontWheel = WheelConfig(
                        diameter = validDiameters.first(),
                        innerRimWidthMm = targetStyle.defaultInnerRimWidthMm,
                        rimType = targetStyle.defaultRimType
                    ),
                    rearWheel = WheelConfig(
                        diameter = validDiameters.first(),
                        innerRimWidthMm = targetStyle.defaultInnerRimWidthMm,
                        rimType = targetStyle.defaultRimType
                    ),
                    luggageWeightKg = 0.0,
                    isDefault = false
                )
            }
            val updatedBike = bike.copy(
                setups = bike.setups + newSetup,
                updatedAt = System.currentTimeMillis()
            )
            bikeRepository.updateBike(updatedBike)
        }
    }

    fun duplicateSetup(bike: BikeProfile, setup: WheelSetup, copySuffix: String = " (copy)") {
        viewModelScope.launch {
            val dupSetup = setup.copy(
                id = UUID.randomUUID().toString(),
                name = "${setup.name} $copySuffix".trim(),
                isDefault = false
            )
            val updatedBike = bike.copy(
                setups = bike.setups + dupSetup,
                updatedAt = System.currentTimeMillis()
            )
            bikeRepository.updateBike(updatedBike)
        }
    }

    fun requestDeleteSetup(bike: BikeProfile, setup: WheelSetup) {
        _transientState.update { it.copy(setupToDelete = Pair(bike, setup)) }
    }

    fun cancelDeleteSetup() {
        _transientState.update { it.copy(setupToDelete = null) }
    }

    fun confirmDeleteSetup() {
        val pair = _transientState.value.setupToDelete ?: return
        val (bike, setup) = pair
        if (bike.setups.size <= 1) {
            _transientState.update { it.copy(setupToDelete = null) }
            return
        }
        viewModelScope.launch {
            val updated = bike.copy(
                setups = bike.setups.filterNot { it.id == setup.id }.withSingleDefault(),
                updatedAt = System.currentTimeMillis()
            )
            bikeRepository.updateBike(updated)
            _transientState.update { it.copy(setupToDelete = null) }
        }
    }

    fun setDefaultSetup(bike: BikeProfile, setupId: String) {
        viewModelScope.launch {
            val updated = bike.copy(
                setups = bike.setups.withSingleDefault(setupId),
                updatedAt = System.currentTimeMillis()
            )
            bikeRepository.updateBike(updated)
        }
    }

    fun toggleFavoritesFilter() {
        _filterFavoritesOnly.update { !it }
    }

    fun setFavoritesFilter(onlyFavorites: Boolean) {
        _filterFavoritesOnly.value = onlyFavorites
    }

    fun openWhatsNewDialog() {
        _transientState.update { it.copy(showWhatsNewDialog = true, dismissedBannerEpoch = latestBannerEpoch) }
        viewModelScope.launch {
            preferencesRepository.setLastSeenVersionCode(com.tirepressure.app.core.AppVersion.VERSION_CODE)
        }
    }

    fun dismissWhatsNewDialog() {
        _transientState.update { it.copy(showWhatsNewDialog = false, dismissedBannerEpoch = latestBannerEpoch) }
        viewModelScope.launch {
            preferencesRepository.setLastSeenVersionCode(com.tirepressure.app.core.AppVersion.VERSION_CODE)
        }
    }

    fun dismissUpdateBanner() {
        _transientState.update { it.copy(dismissedBannerEpoch = latestBannerEpoch) }
        viewModelScope.launch {
            preferencesRepository.setLastSeenVersionCode(com.tirepressure.app.core.AppVersion.VERSION_CODE)
        }
    }

    fun deleteSetup(bike: BikeProfile, setupId: String) {
        if (bike.setups.size <= 1) return // Conserver au moins une configuration
        viewModelScope.launch {
            val updated = bike.copy(
                setups = bike.setups.filterNot { it.id == setupId }.withSingleDefault(),
                updatedAt = System.currentTimeMillis()
            )
            bikeRepository.updateBike(updated)
        }
    }
}

