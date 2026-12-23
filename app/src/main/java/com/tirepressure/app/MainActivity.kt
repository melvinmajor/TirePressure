package com.tirepressure.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import android.view.KeyEvent
import android.view.KeyboardShortcutGroup
import android.view.KeyboardShortcutInfo
import android.view.Menu
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.tirepressure.app.ui.theme.setupEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tirepressure.app.core.AppVersion
import com.tirepressure.app.core.model.AppLanguage
import com.tirepressure.app.core.util.LocaleHelper
import com.tirepressure.app.data.backup.BackupResult
import com.tirepressure.app.ui.navigation.AppNavigation
import com.tirepressure.app.ui.navigation.Screen
import com.tirepressure.app.ui.overview.OverviewViewModel
import com.tirepressure.app.ui.bikes.BikeEditViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tirepressure.app.ui.settings.SettingsViewModel
import com.tirepressure.app.ui.theme.TirePressureTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.Locale

internal fun Context.launchInAdjacentWindow(
    bikeId: String? = null,
    setupId: String? = null,
    targetScreen: String? = null
) {
    val intent = Intent(this, MainActivity::class.java).apply {
        addFlags(
            Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or
                Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK
        )
        if (bikeId != null) putExtra(MainActivity.EXTRA_INITIAL_BIKE_ID, bikeId)
        if (setupId != null) putExtra(MainActivity.EXTRA_INITIAL_SETUP_ID, setupId)
        if (targetScreen != null) putExtra(MainActivity.EXTRA_INITIAL_SCREEN, targetScreen)
    }
    startActivity(intent)
}

data class ShortcutNavigationRequest(
    val nonce: Long,
    val action: String,
    val bikeId: String? = null
)

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_INITIAL_BIKE_ID = "com.tirepressure.app.extra.INITIAL_BIKE_ID"
        const val EXTRA_INITIAL_SETUP_ID = "com.tirepressure.app.extra.INITIAL_SETUP_ID"
        const val EXTRA_INITIAL_SCREEN = "com.tirepressure.app.extra.INITIAL_SCREEN"
        const val EXTRA_SHORTCUT_ACTION = "com.tirepressure.app.extra.SHORTCUT_ACTION"
        const val EXTRA_FOCUS_BIKE_ID = "com.tirepressure.app.extra.FOCUS_BIKE_ID"

        private const val EXTRA_DEBUG_SEED_JSON = "debug_seed_json"
        private const val EXTRA_DEBUG_DISMISS_WHATS_NEW = "debug_dismiss_whats_new"
        private const val EXTRA_DEBUG_FORCE_SPLIT_DEFAULT = "debug_force_split_default"
        private const val EXTRA_DEBUG_THEME = "debug_theme"
        private const val EXTRA_DEBUG_COMPACT = "debug_compact"
        private const val EXTRA_DEBUG_PRESSURE_UNIT = "debug_pressure_unit"
    }

    private var systemConfigState by mutableStateOf<Configuration?>(null)
    private var initialDetailScreenState by mutableStateOf<Screen?>(null)
    private var shortcutRequestNonce = 0L
    private var shortcutRequestState by mutableStateOf<ShortcutNavigationRequest?>(null)

    private fun parseShortcutRequest(intent: Intent?): ShortcutNavigationRequest? {
        val action = intent?.getStringExtra(EXTRA_SHORTCUT_ACTION)?.takeIf { it.isNotBlank() } ?: return null
        val bikeId = intent.getStringExtra(EXTRA_FOCUS_BIKE_ID)?.takeIf { it.isNotBlank() }
        shortcutRequestNonce += 1L
        return ShortcutNavigationRequest(
            nonce = shortcutRequestNonce,
            action = action,
            bikeId = bikeId
        )
    }

    private fun parseInitialDetailScreen(intent: Intent?): Screen? {
        if (intent == null) return null
        val bikeId = intent.getStringExtra(EXTRA_INITIAL_BIKE_ID)
        if (!bikeId.isNullOrBlank()) {
            return Screen.BikeEdit(
                bikeId = bikeId,
                initialSetupId = intent.getStringExtra(EXTRA_INITIAL_SETUP_ID)
            )
        }
        return when (intent.getStringExtra(EXTRA_INITIAL_SCREEN)) {
            "settings" -> Screen.Settings
            "app_info" -> Screen.AppInfo
            else -> null
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val locale = LocaleHelper.getSavedLocale(newBase)
        super.attachBaseContext(LocaleHelper.wrapContext(newBase, locale))
    }

    override fun onResume() {
        super.onResume()
        val locale = LocaleHelper.getSavedLocale(this)
        LocaleHelper.applyLocale(this, locale)
        systemConfigState = Configuration(resources.configuration)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        systemConfigState = Configuration(newConfig)
        val locale = LocaleHelper.getSavedLocale(this)
        LocaleHelper.applyLocale(this, locale)
    }

    override fun onProvideKeyboardShortcuts(
        data: MutableList<KeyboardShortcutGroup>?,
        menu: Menu?,
        deviceId: Int
    ) {
        super.onProvideKeyboardShortcuts(data, menu, deviceId)
        val shortcuts = listOf(
            KeyboardShortcutInfo(getString(R.string.shortcut_new_bike), KeyEvent.KEYCODE_N, KeyEvent.META_CTRL_ON),
            KeyboardShortcutInfo(getString(R.string.shortcut_open_settings), KeyEvent.KEYCODE_COMMA, KeyEvent.META_CTRL_ON),
            KeyboardShortcutInfo(getString(R.string.shortcut_save_bike), KeyEvent.KEYCODE_S, KeyEvent.META_CTRL_ON),
            KeyboardShortcutInfo(getString(R.string.shortcut_unit_bar), KeyEvent.KEYCODE_1, KeyEvent.META_CTRL_ON),
            KeyboardShortcutInfo(getString(R.string.shortcut_unit_psi), KeyEvent.KEYCODE_2, KeyEvent.META_CTRL_ON),
            KeyboardShortcutInfo(getString(R.string.shortcut_unit_kpa), KeyEvent.KEYCODE_3, KeyEvent.META_CTRL_ON),
            KeyboardShortcutInfo(getString(R.string.shortcut_toggle_favorites), KeyEvent.KEYCODE_F, KeyEvent.META_CTRL_ON),
            KeyboardShortcutInfo(getString(R.string.shortcut_show_help), KeyEvent.KEYCODE_SLASH, KeyEvent.META_CTRL_ON),
            KeyboardShortcutInfo(getString(R.string.shortcut_dismiss), KeyEvent.KEYCODE_ESCAPE, 0)
        )
        data?.add(KeyboardShortcutGroup(getString(R.string.app_name), shortcuts))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setupEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as TirePressureApp
        handleDebugIntentIfNeeded(intent, app)

        val initialLocale = LocaleHelper.getSavedLocale(this)
        LocaleHelper.applyLocale(this, initialLocale)
        systemConfigState = Configuration(resources.configuration)
        initialDetailScreenState = parseInitialDetailScreen(intent)
        shortcutRequestState = parseShortcutRequest(intent)

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return SettingsViewModel(
                            preferencesRepository = app.preferencesRepository,
                            bikeRepository = app.bikeRepository,
                            backupManager = app.backupManager
                        ) as T
                    }
                }
            )

            val overviewViewModel: OverviewViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return OverviewViewModel(
                            bikeRepository = app.bikeRepository,
                            preferencesRepository = app.preferencesRepository,
                            calculator = app.calculator
                        ) as T
                    }
                }
            )

            val bikeEditViewModel: BikeEditViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return BikeEditViewModel(
                            bikeRepository = app.bikeRepository
                        ) as T
                    }
                }
            )

            val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val isOnboardingCompleted by app.preferencesRepository.isOnboardingCompletedFlow.collectAsStateWithLifecycle(initialValue = null)

            // Résolution dynamique de la locale pour le support bilingue (EN / FR)
            val currentLocale = remember(settingsState.language) {
                LocaleHelper.resolveLocale(this@MainActivity, settingsState.language)
            }

            androidx.compose.runtime.LaunchedEffect(currentLocale) {
                LocaleHelper.applyLocale(this@MainActivity, currentLocale)
            }

            val activeConfig = systemConfigState ?: LocalConfiguration.current
            val isSystemDark = (activeConfig.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val isAppDark = when (settingsState.theme) {
                com.tirepressure.app.core.model.AppTheme.LIGHT -> false
                com.tirepressure.app.core.model.AppTheme.DARK -> true
                com.tirepressure.app.core.model.AppTheme.SYSTEM -> isSystemDark
            }

            val configuration = remember(
                currentLocale,
                activeConfig.uiMode,
                isAppDark,
                activeConfig.orientation,
                activeConfig.screenWidthDp,
                activeConfig.screenHeightDp,
                activeConfig.smallestScreenWidthDp,
                activeConfig.screenLayout,
                activeConfig.densityDpi
            ) {
                Configuration(activeConfig).apply {
                    setLocale(currentLocale)
                    setLayoutDirection(currentLocale)
                    val nightMask = if (isAppDark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
                    uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or nightMask
                }
            }

            val context = LocalContext.current
            val localizedContext = remember(context, configuration) {
                val configCtx = context.createConfigurationContext(configuration)
                object : android.content.ContextWrapper(context) {
                    override fun getResources(): Resources = configCtx.resources
                }
            }

            CompositionLocalProvider(
                LocalConfiguration provides configuration,
                LocalContext provides localizedContext
            ) {
                val completed = isOnboardingCompleted
                if (completed != null && settingsState.isLoaded) {
                    TirePressureTheme(
                        appTheme = settingsState.theme,
                        accentColor = settingsState.accentColor,
                        isSystemDark = isSystemDark
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                AppNavigation(
                                    overviewViewModel = overviewViewModel,
                                    settingsViewModel = settingsViewModel,
                                    bikeEditViewModel = bikeEditViewModel,
                                    bikeRepository = app.bikeRepository,
                                    preferencesRepository = app.preferencesRepository,
                                    isOnboardingCompleted = completed,
                                    initialDetailScreen = initialDetailScreenState,
                                    shortcutRequest = shortcutRequestState,
                                    onShortcutConsumed = { shortcutRequestState = null }
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (isSystemDark) androidx.compose.ui.graphics.Color.Black
                                else androidx.compose.ui.graphics.Color(0xFFF4F5F8)
                            )
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        initialDetailScreenState = parseInitialDetailScreen(intent)
        parseShortcutRequest(intent)?.let { shortcutRequestState = it }
        handleDebugIntentIfNeeded(intent, application as TirePressureApp)
    }

    private fun handleDebugIntentIfNeeded(intent: Intent?, app: TirePressureApp) {
        if (!BuildConfig.DEBUG || intent == null) return
        val seedPath = intent.getStringExtra(EXTRA_DEBUG_SEED_JSON)
        val dismissWhatsNew = intent.getBooleanExtra(EXTRA_DEBUG_DISMISS_WHATS_NEW, false)
        val forceSplitDefault = intent.getBooleanExtra(EXTRA_DEBUG_FORCE_SPLIT_DEFAULT, false)
        val debugTheme = intent.getStringExtra(EXTRA_DEBUG_THEME)
        val hasDebugCompact = intent.hasExtra(EXTRA_DEBUG_COMPACT)
        val debugCompact = intent.getBooleanExtra(EXTRA_DEBUG_COMPACT, false)
        val debugPressureUnit = intent.getStringExtra(EXTRA_DEBUG_PRESSURE_UNIT)
        if (seedPath.isNullOrBlank() &&
            !dismissWhatsNew &&
            !forceSplitDefault &&
            debugTheme.isNullOrBlank() &&
            !hasDebugCompact &&
            debugPressureUnit.isNullOrBlank()
        ) return

        runBlocking(Dispatchers.IO) {
            if (!seedPath.isNullOrBlank()) {
                val jsonFile = File(seedPath)
                if (jsonFile.exists()) {
                    val result = app.backupManager.validateAndParseJson(jsonFile.readText())
                    if (result is BackupResult.Success) {
                        app.backupManager.restorePayload(result.data, merge = false)
                        app.preferencesRepository.setOnboardingCompleted(true)
                        result.data.preferences?.language?.let { lang ->
                            LocaleHelper.saveLanguage(this@MainActivity, lang)
                        }
                    }
                }
            }
            if (dismissWhatsNew) {
                app.preferencesRepository.setLastSeenVersionCode(AppVersion.VERSION_CODE)
            }
            if (forceSplitDefault) {
                app.preferencesRepository.clearTwoPaneSplitRatioOverride()
            }
            if (!debugTheme.isNullOrBlank()) {
                runCatching { com.tirepressure.app.core.model.AppTheme.valueOf(debugTheme.uppercase()) }
                    .getOrNull()?.let { app.preferencesRepository.setTheme(it) }
            }
            if (hasDebugCompact) {
                app.preferencesRepository.setDefaultOverviewCompact(debugCompact)
            }
            if (!debugPressureUnit.isNullOrBlank()) {
                runCatching { com.tirepressure.app.core.model.PressureUnit.valueOf(debugPressureUnit.uppercase()) }
                    .getOrNull()?.let { app.preferencesRepository.setPressureUnit(it) }
            }
        }
        val locale = LocaleHelper.getSavedLocale(this)
        LocaleHelper.applyLocale(this, locale)
        systemConfigState = Configuration(resources.configuration)
    }
}
