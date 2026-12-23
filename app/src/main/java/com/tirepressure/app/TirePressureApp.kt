package com.tirepressure.app

import android.app.Application
import android.content.ComponentCallbacks2
import com.tirepressure.app.data.backup.BackupManager
import com.tirepressure.app.data.local.AppDatabase
import com.tirepressure.app.data.repository.BikeRepositoryImpl
import com.tirepressure.app.data.repository.PreferencesRepositoryImpl
import com.tirepressure.app.domain.calculator.PneumaticTirePressureCalculator
import com.tirepressure.app.domain.calculator.TirePressureCalculator
import com.tirepressure.app.domain.repository.BikeRepository
import com.tirepressure.app.domain.repository.PreferencesRepository
import io.github.angelomarzocchi.glass.prepareGlass
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TirePressureApp : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var database: AppDatabase
        private set

    lateinit var bikeRepository: BikeRepository
        private set

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var backupManager: BackupManager
        private set

    val calculator: TirePressureCalculator by lazy {
        PneumaticTirePressureCalculator()
    }

    override fun onCreate() {
        super.onCreate()
        val locale = com.tirepressure.app.core.util.LocaleHelper.getSavedLocale(this)
        com.tirepressure.app.core.util.LocaleHelper.applyLocale(this, locale)

        database = AppDatabase.getInstance(this)
        preferencesRepository = PreferencesRepositoryImpl(this)
        bikeRepository = BikeRepositoryImpl(database.bikeDao(), this, preferencesRepository)
        backupManager = BackupManager(bikeRepository, preferencesRepository)

        applicationScope.launch {
            prepareGlass()
        }
        applicationScope.launch(Dispatchers.IO) {
            runCatching {
                val bikes = bikeRepository.getAllBikes().first()
                com.tirepressure.app.shortcut.AppShortcutManager.refreshShortcuts(this@TirePressureApp, bikes)
            }
        }
        com.tirepressure.app.wearsync.WearSyncManager.scheduleSync(this)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            com.tirepressure.app.widget.WidgetUpdateHelper.trimPendingWork()
        }
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        val locale = com.tirepressure.app.core.util.LocaleHelper.getSavedLocale(this)
        com.tirepressure.app.core.util.LocaleHelper.applyLocale(this, locale)
        com.tirepressure.app.widget.WidgetUpdateHelper.updateAllWidgets(this)
        applicationScope.launch(Dispatchers.IO) {
            runCatching {
                val bikes = bikeRepository.getAllBikes().first()
                com.tirepressure.app.shortcut.AppShortcutManager.refreshShortcuts(this@TirePressureApp, bikes)
            }
        }
    }
}

