package com.tirepressure.app.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tirepressure.app.core.model.AppAccentColor
import com.tirepressure.app.core.model.AppLanguage
import com.tirepressure.app.core.model.AppTheme
import com.tirepressure.app.core.model.FavoriteMode
import com.tirepressure.app.core.model.MassUnit
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.core.model.TwoPaneSplitRatio
import com.tirepressure.app.data.backup.BackupManager
import com.tirepressure.app.data.backup.BackupPayload
import com.tirepressure.app.data.backup.BackupResult
import com.tirepressure.app.domain.repository.BikeRepository
import com.tirepressure.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.tirepressure.app.R
import java.io.InputStream
import java.io.OutputStream

data class UiText(
    val resId: Int? = null,
    val formatArgs: List<Any> = emptyList(),
    val rawText: String? = null
) {
    fun asString(context: android.content.Context): String {
        return if (resId != null) {
            context.getString(resId, *formatArgs.toTypedArray())
        } else {
            rawText.orEmpty()
        }
    }
}

data class SettingsUiState(
    val theme: AppTheme = AppTheme.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val favoriteMode: FavoriteMode = FavoriteMode.GLOBAL,
    val accentColor: AppAccentColor = AppAccentColor.ELECTRIC_LIME,
    val riderWeightKg: Double = 75.0,
    val massUnit: MassUnit = MassUnit.KG,
    val pressureUnit: PressureUnit = PressureUnit.BAR,
    val showWetSurface: Boolean = true,
    val showSnowSurface: Boolean = true,
    val defaultOverviewCompact: Boolean = false,
    val twoPaneSplitRatio: TwoPaneSplitRatio = TwoPaneSplitRatio.FORTY_SIXTY,
    val isTwoPaneSplitRatioUserOverridden: Boolean = false,
    val isUnitsExpanded: Boolean = true,
    val isDisplayExpanded: Boolean = false,
    val isWidgetsExpanded: Boolean = false,
    val isBackupExpanded: Boolean = false,
    val showResetConfirmation: Boolean = false,
    val pendingImportPayload: BackupPayload? = null,
    val statusMessage: UiText? = null,
    val errorMessage: UiText? = null,
    val isLoaded: Boolean = false
)

private data class SettingsTransientState(
    val isUnitsExpanded: Boolean = true,
    val isDisplayExpanded: Boolean = false,
    val isWidgetsExpanded: Boolean = false,
    val isBackupExpanded: Boolean = false,
    val showResetConfirmation: Boolean = false,
    val pendingImportPayload: BackupPayload? = null,
    val statusMessage: UiText? = null,
    val errorMessage: UiText? = null
)

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val bikeRepository: BikeRepository,
    private val backupManager: BackupManager,
    sharingStarted: SharingStarted = SharingStarted.WhileSubscribed(5_000)
) : ViewModel() {

    private val _transientState = MutableStateFlow(SettingsTransientState())

    private val flowA = combine(
        preferencesRepository.themeFlow,
        preferencesRepository.appLanguageFlow,
        preferencesRepository.riderWeightFlow,
        preferencesRepository.massUnitFlow,
        preferencesRepository.pressureUnitFlow
    ) { theme, language, riderWeight, massUnit, pressureUnit ->
        SettingsBase(theme, language, riderWeight, massUnit, pressureUnit)
    }

    private val flowB = combine(
        preferencesRepository.showWetSurfaceFlow,
        preferencesRepository.showSnowSurfaceFlow,
        preferencesRepository.defaultOverviewCompactFlow,
        preferencesRepository.favoriteModeFlow,
        preferencesRepository.accentColorFlow
    ) { wet, snow, defaultCompact, favMode, accent ->
        SettingsExtras(wet, snow, defaultCompact, favMode, accent)
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        flowA,
        flowB,
        preferencesRepository.twoPaneSplitRatioFlow,
        preferencesRepository.isTwoPaneSplitRatioOverriddenFlow,
        _transientState
    ) { base, extras, splitRatio, isOverridden, transient ->
        SettingsUiState(
            theme = base.theme,
            language = base.language,
            riderWeightKg = base.riderWeight,
            massUnit = base.massUnit,
            pressureUnit = base.pressureUnit,
            showWetSurface = extras.showWet,
            showSnowSurface = extras.showSnow,
            defaultOverviewCompact = extras.defaultCompact,
            favoriteMode = extras.favMode,
            accentColor = extras.accent,
            twoPaneSplitRatio = splitRatio,
            isTwoPaneSplitRatioUserOverridden = isOverridden,
            isUnitsExpanded = transient.isUnitsExpanded,
            isDisplayExpanded = transient.isDisplayExpanded,
            isWidgetsExpanded = transient.isWidgetsExpanded,
            isBackupExpanded = transient.isBackupExpanded,
            showResetConfirmation = transient.showResetConfirmation,
            pendingImportPayload = transient.pendingImportPayload,
            statusMessage = transient.statusMessage,
            errorMessage = transient.errorMessage,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = sharingStarted,
        initialValue = SettingsUiState()
    )

    fun setShowWetSurface(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowWetSurface(show)
        }
    }

    fun setShowSnowSurface(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowSnowSurface(show)
        }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            preferencesRepository.setTheme(theme)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setAppLanguage(language)
        }
    }

    fun setFavoriteMode(mode: FavoriteMode) {
        viewModelScope.launch {
            preferencesRepository.setFavoriteMode(mode)
            bikeRepository.reconcileFavorites(mode)
        }
    }

    fun setAccentColor(color: AppAccentColor) {
        viewModelScope.launch {
            preferencesRepository.setAccentColor(color)
        }
    }

    fun toggleUnitsExpanded() {
        _transientState.update { it.copy(isUnitsExpanded = !it.isUnitsExpanded) }
    }

    fun toggleDisplayExpanded() {
        _transientState.update { it.copy(isDisplayExpanded = !it.isDisplayExpanded) }
    }

    fun toggleWidgetsExpanded() {
        _transientState.update { it.copy(isWidgetsExpanded = !it.isWidgetsExpanded) }
    }

    fun toggleBackupExpanded() {
        _transientState.update { it.copy(isBackupExpanded = !it.isBackupExpanded) }
    }

    fun setRiderWeight(weightKg: Double) {
        viewModelScope.launch {
            preferencesRepository.setRiderWeight(weightKg)
        }
    }

    fun setMassUnit(unit: MassUnit) {
        viewModelScope.launch {
            preferencesRepository.setMassUnit(unit)
        }
    }

    fun setPressureUnit(unit: PressureUnit) {
        viewModelScope.launch {
            preferencesRepository.setPressureUnit(unit)
        }
    }

    fun setDefaultOverviewCompact(compact: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDefaultOverviewCompact(compact)
        }
    }

    fun setTwoPaneSplitRatio(ratio: TwoPaneSplitRatio) {
        viewModelScope.launch {
            preferencesRepository.setTwoPaneSplitRatio(ratio)
        }
    }

    fun requestReset() {
        _transientState.update { it.copy(showResetConfirmation = true) }
    }

    fun cancelReset() {
        _transientState.update { it.copy(showResetConfirmation = false) }
    }

    fun confirmReset(onResetCompleted: (() -> Unit)? = null) {
        viewModelScope.launch {
            bikeRepository.clearAll()
            preferencesRepository.clear()
            _transientState.update {
                it.copy(
                    showResetConfirmation = false,
                    statusMessage = UiText(resId = R.string.settings_reset_success)
                )
            }
            onResetCompleted?.invoke()
        }
    }

    fun clearMessages() {
        _transientState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    fun exportBackup(outputStream: OutputStream) {
        viewModelScope.launch {
            try {
                val jsonString = backupManager.exportToJson()
                outputStream.bufferedWriter().use { it.write(jsonString) }
                _transientState.update { it.copy(statusMessage = UiText(resId = R.string.settings_backup_export_success)) }
            } catch (e: Exception) {
                _transientState.update { it.copy(errorMessage = UiText(resId = R.string.settings_backup_export_error, formatArgs = listOf(e.localizedMessage ?: ""))) }
            }
        }
    }

    fun readAndValidateImport(inputStream: InputStream) {
        viewModelScope.launch {
            try {
                val jsonString = inputStream.bufferedReader().use { it.readText() }
                readAndValidateImportJson(jsonString)
            } catch (e: Exception) {
                _transientState.update { it.copy(errorMessage = UiText(resId = R.string.settings_backup_import_read_error, formatArgs = listOf(e.localizedMessage ?: ""))) }
            }
        }
    }

    fun readAndValidateImportJson(jsonString: String) {
        when (val result = backupManager.validateAndParseJson(jsonString)) {
            is BackupResult.Success -> {
                _transientState.update { it.copy(pendingImportPayload = result.data) }
            }
            is BackupResult.Error -> {
                _transientState.update { it.copy(errorMessage = UiText(rawText = result.message)) }
            }
        }
    }

    fun cancelImport() {
        _transientState.update { it.copy(pendingImportPayload = null) }
    }

    fun confirmImport(merge: Boolean) {
        val payload = _transientState.value.pendingImportPayload ?: return
        viewModelScope.launch {
            when (val result = backupManager.restorePayload(payload, merge)) {
                is BackupResult.Success -> {
                    _transientState.update {
                        it.copy(
                            pendingImportPayload = null,
                            statusMessage = UiText(resId = R.string.settings_backup_import_success, formatArgs = listOf(result.data))
                        )
                    }
                }
                is BackupResult.Error -> {
                    _transientState.update {
                        it.copy(
                            pendingImportPayload = null,
                            errorMessage = UiText(rawText = result.message)
                        )
                    }
                }
            }
        }
    }
}

private data class SettingsBase(
    val theme: AppTheme,
    val language: AppLanguage,
    val riderWeight: Double,
    val massUnit: MassUnit,
    val pressureUnit: PressureUnit
)

private data class SettingsExtras(
    val showWet: Boolean,
    val showSnow: Boolean,
    val defaultCompact: Boolean,
    val favMode: FavoriteMode,
    val accent: AppAccentColor
)

