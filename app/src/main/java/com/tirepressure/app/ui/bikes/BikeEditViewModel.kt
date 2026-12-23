package com.tirepressure.app.ui.bikes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tirepressure.app.core.model.MassUnit
import com.tirepressure.app.core.util.UnitConverter
import com.tirepressure.app.domain.calculator.PneumaticTirePressureCalculator
import com.tirepressure.app.domain.calculator.TirePressureValidator
import com.tirepressure.app.domain.model.*
import com.tirepressure.app.domain.repository.BikeRepository
import com.tirepressure.app.ui.overview.AddSetupDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class BikeEditEditableSnapshot(
    val name: String,
    val brand: String,
    val model: String,
    val yearInput: String,
    val frameSize: String,
    val bikeCategory: BikeCategory,
    val bikeWeightInput: String,
    val isDefault: Boolean,
    val setups: List<WheelSetup>
)

sealed interface ValidationJumpTarget {
    data object GeneralInfo : ValidationJumpTarget
    data class SetupLuggage(val setupIndex: Int) : ValidationJumpTarget
    data class FrontWheel(val setupIndex: Int) : ValidationJumpTarget
    data class RearWheel(val setupIndex: Int) : ValidationJumpTarget
}

data class BikeEditValidationSummary(
    val bikeWeightError: ValidationError? = null,
    val setupErrors: Map<Int, List<ValidationError>> = emptyMap(),
    val incompatibleSetupIndex: Int = -1,
    val incompatibleIsRearOnly: Boolean = false
) {
    val hasRimTireMismatch: Boolean
        get() = incompatibleSetupIndex >= 0

    val hasNumericBoundsError: Boolean
        get() = bikeWeightError != null || setupErrors.isNotEmpty()

    val hasBlockingError: Boolean
        get() = hasRimTireMismatch || hasNumericBoundsError

    fun errorsForSetup(index: Int): List<ValidationError> = setupErrors[index].orEmpty()

    fun firstOffendingTarget(): ValidationJumpTarget? {
        if (bikeWeightError != null) return ValidationJumpTarget.GeneralInfo
        val firstBoundsEntry = setupErrors.entries.minByOrNull { it.key }
        if (firstBoundsEntry != null) {
            val idx = firstBoundsEntry.key
            val errs = firstBoundsEntry.value
            return when {
                errs.any { it.field == "luggageWeight" } -> ValidationJumpTarget.SetupLuggage(idx)
                errs.any { it.field.startsWith("front") } -> ValidationJumpTarget.FrontWheel(idx)
                else -> ValidationJumpTarget.RearWheel(idx)
            }
        }
        if (incompatibleSetupIndex >= 0) {
            return if (incompatibleIsRearOnly) {
                ValidationJumpTarget.RearWheel(incompatibleSetupIndex)
            } else {
                ValidationJumpTarget.FrontWheel(incompatibleSetupIndex)
            }
        }
        return null
    }
}

data class BikeEditUiState(
    val initialBikeId: String? = null,
    val loadedSetupId: String? = null,
    val isLoaded: Boolean = false,
    val currentId: String = UUID.randomUUID().toString(),
    val name: String = "",
    val brand: String = "",
    val model: String = "",
    val yearInput: String = "",
    val frameSize: String = "",
    val bikeCategory: BikeCategory = BikeCategory.ROAD,
    val bikeWeightInput: String = "8.0",
    val isDefault: Boolean = false,
    val isGeneralInfoExpanded: Boolean = true,
    val isSetupsExpanded: Boolean = true,
    val isDiameterExpanded: Boolean = true,
    val isFrontWheelExpanded: Boolean = true,
    val isRearWheelExpanded: Boolean = true,
    val setups: List<WheelSetup> = listOf(WheelSetup(name = "Configuration principale", isDefault = true)),
    val selectedSetupIndex: Int = 0,
    val isSameWheels: Boolean = true,
    val showAddSetupDialog: Boolean = false,
    val addSetupDraft: AddSetupDraft? = null,
    val showDeleteBikeConfirmation: Boolean = false,
    val setupToDeleteId: String? = null,
    val nameError: String? = null,
    val initialSnapshot: BikeEditEditableSnapshot? = null
) {
    fun toEditableSnapshot(): BikeEditEditableSnapshot = BikeEditEditableSnapshot(
        name = name,
        brand = brand,
        model = model,
        yearInput = yearInput,
        frameSize = frameSize,
        bikeCategory = bikeCategory,
        bikeWeightInput = bikeWeightInput,
        isDefault = isDefault,
        setups = setups
    )

    val hasUnsavedChanges: Boolean
        get() {
            val baseline = initialSnapshot ?: return false
            return isLoaded && toEditableSnapshot() != baseline
        }

    val incompatibleSetupIndex: Int
        get() {
            val calculator = PneumaticTirePressureCalculator()
            return setups.indexOfFirst { setup ->
                if (setup.frontTire.widthMm <= 0.0 || setup.rearTire.widthMm <= 0.0 ||
                    setup.frontWheel.innerRimWidthMm <= 0.0 || setup.rearWheel.innerRimWidthMm <= 0.0
                ) {
                    return@indexOfFirst false
                }
                val effStyle = setup.getEffectiveRideStyle(bikeCategory)
                val result = calculator.calculate(
                    PressureCalculationInput(
                        riderWeightKg = 75.0,
                        bikeWeightKg = bikeWeightInput.toDoubleOrNull()?.coerceAtLeast(4.0) ?: 10.0,
                        luggageWeightKg = setup.luggageWeightKg.coerceAtLeast(0.0),
                        rideStyle = effStyle,
                        surfaceCondition = SurfaceCondition.DRY,
                        frontTire = setup.frontTire,
                        rearTire = setup.rearTire,
                        frontWheel = setup.frontWheel,
                        rearWheel = setup.rearWheel,
                        pressureBiasPercent = setup.pressureBiasPercent
                    )
                )
                result.hasCompatibilityWarning
            }
        }

    val hasRimTireMismatch: Boolean
        get() = incompatibleSetupIndex >= 0

    fun validate(massUnit: MassUnit): BikeEditValidationSummary {
        val bikeWeightKg = bikeWeightInput.toDoubleOrNull()?.let { UnitConverter.toKg(it, massUnit) }
        val bikeWeightError = TirePressureValidator.validateBikeWeightKg(bikeWeightKg)
        val setupErrors = linkedMapOf<Int, List<ValidationError>>()
        val calculator = PneumaticTirePressureCalculator()
        var incompatIdx = -1
        var incompatRearOnly = false

        setups.forEachIndexed { idx, setup ->
            val errs = mutableListOf<ValidationError>()
            TirePressureValidator.validateLuggageWeightKg(setup.luggageWeightKg)?.let { errs.add(it) }
            errs.addAll(TirePressureValidator.validateWheelBounds("front", setup.frontTire, setup.frontWheel))
            errs.addAll(TirePressureValidator.validateWheelBounds("rear", setup.rearTire, setup.rearWheel))
            if (errs.isNotEmpty()) {
                setupErrors[idx] = errs
            }

            if (incompatIdx < 0 &&
                setup.frontTire.widthMm > 0.0 && setup.rearTire.widthMm > 0.0 &&
                setup.frontWheel.innerRimWidthMm > 0.0 && setup.rearWheel.innerRimWidthMm > 0.0
            ) {
                val effStyle = setup.getEffectiveRideStyle(bikeCategory)
                val result = calculator.calculate(
                    PressureCalculationInput(
                        riderWeightKg = 75.0,
                        bikeWeightKg = bikeWeightKg?.coerceAtLeast(4.0) ?: 10.0,
                        luggageWeightKg = setup.luggageWeightKg.coerceAtLeast(0.0),
                        rideStyle = effStyle,
                        surfaceCondition = SurfaceCondition.DRY,
                        frontTire = setup.frontTire,
                        rearTire = setup.rearTire,
                        frontWheel = setup.frontWheel,
                        rearWheel = setup.rearWheel,
                        pressureBiasPercent = setup.pressureBiasPercent
                    )
                )
                if (result.hasCompatibilityWarning) {
                    incompatIdx = idx
                    incompatRearOnly = !result.front.isIncompatibleRimTire && result.rear.isIncompatibleRimTire
                }
            }
        }

        return BikeEditValidationSummary(
            bikeWeightError = bikeWeightError,
            setupErrors = setupErrors,
            incompatibleSetupIndex = incompatIdx,
            incompatibleIsRearOnly = incompatRearOnly
        )
    }
}

class BikeEditViewModel(
    private val bikeRepository: BikeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BikeEditUiState())
    val uiState: StateFlow<BikeEditUiState> = _uiState.asStateFlow()

    fun loadBikeIfNeeded(
        bikeId: String,
        massUnit: MassUnit,
        defaultSetupName: String,
        initialSetupId: String? = null
    ) {
        val current = _uiState.value
        if (current.initialBikeId == bikeId && current.isLoaded) {
            if (initialSetupId != null && initialSetupId != current.loadedSetupId) {
                val targetIndex = current.setups.indexOfFirst { it.id == initialSetupId }
                if (targetIndex >= 0) {
                    val targetSetup = current.setups[targetIndex]
                    _uiState.update {
                        it.copy(
                            loadedSetupId = initialSetupId,
                            selectedSetupIndex = targetIndex,
                            isSameWheels = computeIsSameWheels(targetSetup, it.bikeCategory)
                        )
                    }
                }
            }
            return
        }

        if (bikeId == "new") {
            val defaultWeightInUserUnit = UnitConverter.fromKg(BikeCategory.ROAD.defaultWeightKg, massUnit)
            val weightStr = String.format(java.util.Locale.US, "%.1f", defaultWeightInUserUnit)
            val defaultStyle = BikeCategory.ROAD.defaultRideStyle
            val initialSetup = WheelSetup(
                name = defaultSetupName,
                isDefault = true,
                frontTire = TireConfig(
                    widthMm = defaultStyle.defaultTireWidthMm,
                    casing = defaultStyle.defaultTireCasing,
                    isWidthInInches = defaultStyle.isMtbInches
                ),
                rearTire = TireConfig(
                    widthMm = defaultStyle.defaultTireWidthMm,
                    casing = defaultStyle.defaultTireCasing,
                    isWidthInInches = defaultStyle.isMtbInches
                )
            )
            val loadedState = BikeEditUiState(
                initialBikeId = "new",
                loadedSetupId = null,
                isLoaded = true,
                currentId = UUID.randomUUID().toString(),
                name = "",
                brand = "",
                model = "",
                yearInput = "",
                frameSize = "",
                bikeCategory = BikeCategory.ROAD,
                bikeWeightInput = weightStr,
                isDefault = false,
                isGeneralInfoExpanded = true,
                isSetupsExpanded = true,
                isDiameterExpanded = true,
                isFrontWheelExpanded = true,
                isRearWheelExpanded = true,
                setups = listOf(initialSetup),
                selectedSetupIndex = 0,
                isSameWheels = true
            )
            _uiState.value = loadedState.copy(initialSnapshot = loadedState.toEditableSnapshot())
        } else {
            viewModelScope.launch {
                val existing = bikeRepository.getBikeById(bikeId)
                if (existing != null) {
                    val convertedWeight = UnitConverter.fromKg(existing.bikeWeightKg, massUnit)
                    val weightStr = String.format(java.util.Locale.US, "%.1f", convertedWeight)
                    val existingSetups = if (existing.setups.isNotEmpty()) existing.setups else listOf(WheelSetup(name = defaultSetupName, isDefault = true))
                    val targetIndex = if (initialSetupId != null) {
                        existingSetups.indexOfFirst { it.id == initialSetupId }.takeIf { it >= 0 } ?: 0
                    } else {
                        0
                    }
                    val activeSetup = existingSetups[targetIndex]
                    val sameWheels = computeIsSameWheels(activeSetup, existing.category)

                    val loadedState = BikeEditUiState(
                        initialBikeId = bikeId,
                        loadedSetupId = initialSetupId,
                        isLoaded = true,
                        currentId = existing.id,
                        name = existing.name,
                        brand = existing.brand,
                        model = existing.model,
                        yearInput = existing.year?.toString() ?: "",
                        frameSize = existing.frameSize,
                        bikeCategory = existing.category,
                        bikeWeightInput = weightStr,
                        isDefault = existing.isDefault,
                        isGeneralInfoExpanded = false,
                        isSetupsExpanded = true,
                        isDiameterExpanded = true,
                        isFrontWheelExpanded = true,
                        isRearWheelExpanded = true,
                        setups = existingSetups,
                        selectedSetupIndex = targetIndex,
                        isSameWheels = sameWheels
                    )
                    _uiState.value = loadedState.copy(initialSnapshot = loadedState.toEditableSnapshot())
                } else {
                    _uiState.update {
                        val updated = it.copy(isLoaded = true, initialBikeId = bikeId, loadedSetupId = initialSetupId)
                        updated.copy(initialSnapshot = updated.toEditableSnapshot())
                    }
                }
            }
        }
    }

    private fun computeIsSameWheels(setup: WheelSetup, bikeCategory: BikeCategory): Boolean {
        val style = setup.getEffectiveRideStyle(bikeCategory)
        return setup.frontWheel.diameter == setup.rearWheel.diameter &&
                setup.frontWheel.innerRimWidthMm == setup.rearWheel.innerRimWidthMm &&
                setup.frontWheel.rimType == setup.rearWheel.rimType &&
                setup.frontTire.widthMm == setup.rearTire.widthMm &&
                setup.frontTire.casing == setup.rearTire.casing &&
                setup.frontTire.minPressureBar == setup.rearTire.minPressureBar &&
                setup.frontTire.maxPressureBar == setup.rearTire.maxPressureBar &&
                setup.frontTire.resolveUseInches(style) == setup.rearTire.resolveUseInches(style)
    }

    fun setName(name: String) {
        _uiState.update { it.copy(name = name, nameError = null) }
    }

    fun setBrand(brand: String) {
        _uiState.update { it.copy(brand = brand) }
    }

    fun setModel(model: String) {
        _uiState.update { it.copy(model = model) }
    }

    fun setYearInput(year: String) {
        _uiState.update { it.copy(yearInput = year) }
    }

    fun setFrameSize(frameSize: String) {
        _uiState.update { it.copy(frameSize = frameSize) }
    }

    fun setBikeCategory(category: BikeCategory) {
        _uiState.update { current ->
            val updatedSetups = current.setups.mapIndexed { idx, s ->
                if (idx == 0 && s.rideStyle == null) {
                    val defStyle = category.defaultRideStyle
                    val validDiameters = WheelDiameter.getOptionsForStyle(defStyle)
                    s.copy(
                        frontWheel = s.frontWheel.copy(
                            diameter = if (s.frontWheel.diameter in validDiameters) s.frontWheel.diameter else defStyle.defaultDiameter,
                            innerRimWidthMm = defStyle.defaultInnerRimWidthMm,
                            rimType = defStyle.defaultRimType
                        ),
                        rearWheel = s.rearWheel.copy(
                            diameter = if (s.rearWheel.diameter in validDiameters) s.rearWheel.diameter else defStyle.defaultDiameter,
                            innerRimWidthMm = defStyle.defaultInnerRimWidthMm,
                            rimType = defStyle.defaultRimType
                        ),
                        frontTire = s.frontTire.copy(
                            widthMm = defStyle.defaultTireWidthMm,
                            casing = defStyle.defaultTireCasing,
                            isWidthInInches = defStyle.isMtbInches
                        ),
                        rearTire = s.rearTire.copy(
                            widthMm = defStyle.defaultTireWidthMm,
                            casing = defStyle.defaultTireCasing,
                            isWidthInInches = defStyle.isMtbInches
                        )
                    )
                } else s
            }
            current.copy(bikeCategory = category, setups = updatedSetups)
        }
    }

    fun setBikeWeightInput(weight: String) {
        _uiState.update { it.copy(bikeWeightInput = weight) }
    }

    fun setIsDefault(isDefault: Boolean) {
        _uiState.update { it.copy(isDefault = isDefault) }
    }

    fun toggleGeneralInfoExpanded() {
        _uiState.update { it.copy(isGeneralInfoExpanded = !it.isGeneralInfoExpanded) }
    }

    fun toggleSetupsExpanded() {
        _uiState.update { it.copy(isSetupsExpanded = !it.isSetupsExpanded) }
    }

    fun toggleDiameterExpanded() {
        _uiState.update { it.copy(isDiameterExpanded = !it.isDiameterExpanded) }
    }

    fun toggleFrontWheelExpanded() {
        _uiState.update { it.copy(isFrontWheelExpanded = !it.isFrontWheelExpanded) }
    }

    fun toggleRearWheelExpanded() {
        _uiState.update { it.copy(isRearWheelExpanded = !it.isRearWheelExpanded) }
    }

    fun setSelectedSetupIndex(index: Int) {
        _uiState.update { current ->
            val setup = current.setups.getOrNull(index) ?: return@update current.copy(selectedSetupIndex = index)
            current.copy(
                selectedSetupIndex = index,
                isSameWheels = computeIsSameWheels(setup, current.bikeCategory)
            )
        }
    }

    fun setIsSameWheels(same: Boolean) {
        _uiState.update { it.copy(isSameWheels = same) }
    }

    fun updateSetups(newSetups: List<WheelSetup>) {
        _uiState.update { it.copy(setups = newSetups) }
    }

    fun setShowAddSetupDialog(show: Boolean) {
        _uiState.update { it.copy(showAddSetupDialog = show) }
    }

    fun startAddSetup(defaultSetupPrefix: String) {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                showAddSetupDialog = true,
                addSetupDraft = AddSetupDraft(
                    bikeId = current.currentId,
                    bikeName = current.name.ifBlank { "Vélo" },
                    bikeWeightKg = 8.0,
                    bikeCategory = current.bikeCategory,
                    setupName = "$defaultSetupPrefix ${current.setups.size + 1}",
                    useExistingTemplate = current.setups.isNotEmpty(),
                    selectedTemplateIndex = 0,
                    setupRideStyle = if (current.setups.isNotEmpty()) current.setups[0].getEffectiveRideStyle(current.bikeCategory)
                    else current.bikeCategory.defaultRideStyle
                )
            )
        }
    }

    fun updateAddSetupDraft(draft: AddSetupDraft) {
        _uiState.update { it.copy(addSetupDraft = draft) }
    }

    fun cancelAddSetup() {
        _uiState.update { it.copy(showAddSetupDialog = false, addSetupDraft = null) }
    }

    fun confirmAddSetup(
        newSetupName: String,
        templateSetup: WheelSetup?,
        overrideRideStyle: RideStyle?,
        defaultSetupPrefix: String
    ) {
        val current = _uiState.value
        val newSetup = if (templateSetup != null) {
            templateSetup.copy(
                id = UUID.randomUUID().toString(),
                name = newSetupName.ifBlank { "$defaultSetupPrefix ${current.setups.size + 1}" },
                rideStyle = overrideRideStyle ?: templateSetup.rideStyle ?: current.bikeCategory.defaultRideStyle,
                isDefault = false
            )
        } else {
            val targetStyle = overrideRideStyle ?: current.bikeCategory.defaultRideStyle
            WheelSetup(
                id = UUID.randomUUID().toString(),
                name = newSetupName.ifBlank { "$defaultSetupPrefix ${current.setups.size + 1}" },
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
                    diameter = targetStyle.defaultDiameter,
                    innerRimWidthMm = targetStyle.defaultInnerRimWidthMm,
                    rimType = targetStyle.defaultRimType
                ),
                rearWheel = WheelConfig(
                    diameter = targetStyle.defaultDiameter,
                    innerRimWidthMm = targetStyle.defaultInnerRimWidthMm,
                    rimType = targetStyle.defaultRimType
                ),
                luggageWeightKg = 0.0,
                isDefault = false
            )
        }
        val updatedSetups = current.setups + newSetup
        _uiState.update {
            it.copy(
                setups = updatedSetups,
                selectedSetupIndex = updatedSetups.size - 1,
                showAddSetupDialog = false,
                addSetupDraft = null
            )
        }
    }

    fun setShowDeleteBikeConfirmation(show: Boolean) {
        _uiState.update { it.copy(showDeleteBikeConfirmation = show) }
    }

    fun setSetupToDeleteId(id: String?) {
        _uiState.update { it.copy(setupToDeleteId = id) }
    }

    fun confirmDeleteSetup() {
        val current = _uiState.value
        val toDelete = current.setupToDeleteId ?: return
        if (current.setups.size <= 1) {
            _uiState.update { it.copy(setupToDeleteId = null) }
            return
        }
        val updated = current.setups
            .filter { it.id != toDelete }
            .withSingleDefault()
        _uiState.update {
            it.copy(
                setups = updated,
                selectedSetupIndex = 0,
                setupToDeleteId = null
            )
        }
    }

    fun setNameError(error: String?) {
        _uiState.update { it.copy(nameError = error) }
    }

    fun revealFirstValidationIssue(massUnit: MassUnit): ValidationJumpTarget? {
        val current = _uiState.value
        val target = current.validate(massUnit).firstOffendingTarget() ?: return null
        when (target) {
            ValidationJumpTarget.GeneralInfo -> {
                _uiState.update { it.copy(isGeneralInfoExpanded = true) }
            }
            is ValidationJumpTarget.SetupLuggage -> {
                val targetSetup = current.setups.getOrNull(target.setupIndex)
                val sameWheels = targetSetup?.let { computeIsSameWheels(it, current.bikeCategory) } ?: current.isSameWheels
                _uiState.update {
                    it.copy(
                        selectedSetupIndex = target.setupIndex,
                        isSetupsExpanded = true,
                        isSameWheels = sameWheels
                    )
                }
            }
            is ValidationJumpTarget.FrontWheel -> {
                val targetSetup = current.setups.getOrNull(target.setupIndex)
                val sameWheels = targetSetup?.let { computeIsSameWheels(it, current.bikeCategory) } ?: current.isSameWheels
                _uiState.update {
                    it.copy(
                        selectedSetupIndex = target.setupIndex,
                        isSetupsExpanded = true,
                        isFrontWheelExpanded = true,
                        isSameWheels = sameWheels
                    )
                }
            }
            is ValidationJumpTarget.RearWheel -> {
                val targetSetup = current.setups.getOrNull(target.setupIndex)
                val sameWheels = targetSetup?.let { computeIsSameWheels(it, current.bikeCategory) } ?: current.isSameWheels
                _uiState.update {
                    it.copy(
                        selectedSetupIndex = target.setupIndex,
                        isSetupsExpanded = true,
                        isRearWheelExpanded = true,
                        isSameWheels = sameWheels
                    )
                }
            }
        }
        return target
    }

    fun revealIncompatibleSetup(): Int? {
        val current = _uiState.value
        val mismatchIndex = current.incompatibleSetupIndex
        if (mismatchIndex < 0) return null
        val targetSetup = current.setups.getOrNull(mismatchIndex)
        val sameWheels = targetSetup?.let { computeIsSameWheels(it, current.bikeCategory) } ?: current.isSameWheels
        _uiState.update {
            it.copy(
                selectedSetupIndex = mismatchIndex,
                isSetupsExpanded = true,
                isFrontWheelExpanded = true,
                isRearWheelExpanded = if (!sameWheels) true else it.isRearWheelExpanded,
                isSameWheels = sameWheels
            )
        }
        return mismatchIndex
    }

    fun saveBike(
        massUnit: MassUnit,
        nameRequiredError: String,
        onSaved: () -> Unit
    ) {
        val current = _uiState.value
        if (current.name.isBlank()) {
            _uiState.update { it.copy(nameError = nameRequiredError) }
            return
        }
        if (revealFirstValidationIssue(massUnit) != null) return
        viewModelScope.launch {
            val typedBikeWeight = current.bikeWeightInput.toDoubleOrNull() ?: UnitConverter.fromKg(8.0, massUnit)
            val bikeWeightKg = UnitConverter.toKg(typedBikeWeight, massUnit)
            val normalizedSetups = current.setups.map { s ->
                val effStyle = s.getEffectiveRideStyle(current.bikeCategory)
                s.copy(
                    pressureBiasPercent = s.pressureBiasPercent.coerceIn(-10, 10),
                    frontTire = s.frontTire.copy(
                        isWidthInInches = s.frontTire.resolveUseInches(effStyle)
                    ),
                    rearTire = s.rearTire.copy(
                        isWidthInInches = s.rearTire.resolveUseInches(effStyle)
                    )
                )
            }
            val bike = BikeProfile(
                id = current.currentId,
                name = current.name.trim(),
                brand = current.brand.trim(),
                model = current.model.trim(),
                year = current.yearInput.toIntOrNull(),
                frameSize = current.frameSize.trim(),
                category = current.bikeCategory,
                bikeWeightKg = bikeWeightKg,
                setups = normalizedSetups,
                isDefault = current.isDefault,
                updatedAt = System.currentTimeMillis()
            )
            val existing = bikeRepository.getBikeById(bike.id)
            if (existing == null) {
                bikeRepository.insertBike(bike)
            } else {
                bikeRepository.updateBike(bike)
            }
            reset()
            onSaved()
        }
    }

    fun deleteBike(onDeleted: () -> Unit) {
        val current = _uiState.value
        viewModelScope.launch {
            bikeRepository.deleteBike(current.currentId)
            reset()
            onDeleted()
        }
    }

    fun reset() {
        _uiState.value = BikeEditUiState()
    }
}
