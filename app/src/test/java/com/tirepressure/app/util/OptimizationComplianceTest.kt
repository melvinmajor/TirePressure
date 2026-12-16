package com.tirepressure.app.util

import com.tirepressure.app.core.model.AppAccentColor
import com.tirepressure.app.core.model.AppLanguage
import com.tirepressure.app.core.model.AppTheme
import com.tirepressure.app.core.model.FavoriteMode
import com.tirepressure.app.core.model.MassUnit
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.core.model.TwoPaneSplitRatio
import com.tirepressure.app.data.backup.BackupManager
import com.tirepressure.app.domain.model.BikeProfile
import com.tirepressure.app.domain.repository.BikeRepository
import com.tirepressure.app.domain.repository.PreferencesRepository
import com.tirepressure.app.ui.overview.OverviewViewModel
import com.tirepressure.app.ui.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO

@OptIn(ExperimentalCoroutinesApi::class)
class OptimizationComplianceTest {

    private fun resolveProjectRoot(): File {
        val candidates = listOf(File("."), File(".."))
        return candidates.firstOrNull { File(it, "app/build.gradle.kts").exists() }
            ?: error("Could not locate project root from ${File(".").absolutePath}")
    }

    @Test
    fun `proguard rules avoid broad wildcard keep blockers and preserve persisted enums`() {
        val root = resolveProjectRoot()
        val proguard = File(root, "app/proguard-rules.pro").readText()

        assertFalse(
            "Avoid global 'class * { <fields>; }' keep rule that blocks R8 optimization on thousands of fields",
            Regex("""class\s+\*\s*\{[^}]*<fields>;""", RegexOption.DOT_MATCHES_ALL).containsMatchIn(proguard)
        )
        assertFalse(
            "Avoid global Companion keep rule; kotlinx.serialization already bundles scoped rules",
            Regex("""class\s+\*\s*\{[^}]*\*\*\*\s+Companion;""", RegexOption.DOT_MATCHES_ALL).containsMatchIn(proguard)
        )
        assertFalse(
            "Avoid broad '-keep class com.tirepressure.app.domain.model.**' blocking R8 on data classes",
            proguard.contains("-keep class com.tirepressure.app.domain.model.**")
        )
        assertFalse(
            "Avoid broad '-keep class com.tirepressure.app.core.model.**' blocking R8 on enums/models",
            proguard.contains("-keep class com.tirepressure.app.core.model.**")
        )
        assertFalse(
            "Avoid broad '-keep class com.tirepressure.app.data.local.entity.**'",
            proguard.contains("-keep class com.tirepressure.app.data.local.entity.**")
        )

        assertTrue(proguard.contains("-keepclassmembers,allowoptimization enum com.tirepressure.app.core.model.**"))
        assertTrue(proguard.contains("-keepclassmembers,allowoptimization enum com.tirepressure.app.domain.model.**"))
        assertTrue(proguard.contains("-keepclassmembers,allowoptimization enum com.tirepressure.app.widget.WidgetTheme"))
        assertTrue(proguard.contains("-assumenosideeffects class android.util.Log"))
    }

    @Test
    fun `release build config enables R8 minification resource shrinking and optimized defaults`() {
        val root = resolveProjectRoot()
        val gradleBuild = File(root, "app/build.gradle.kts").readText()
        val gradleProps = File(root, "gradle.properties").readText()

        assertTrue("Release build must enable R8 minify", gradleBuild.contains("isMinifyEnabled = true"))
        assertTrue("Release build must enable resource shrinking", gradleBuild.contains("isShrinkResources = true"))
        assertTrue(
            "Release build must use proguard-android-optimize.txt",
            gradleBuild.contains("proguard-android-optimize.txt")
        )
        assertTrue(
            "gradle.properties should enable R8 optimized resource shrinking",
            gradleProps.contains("android.r8.optimizedResourceShrinking=true")
        )
    }

    @Test
    fun `fdroid integrity requirements hold for gradle wrapper dependenciesInfo and debug symbols`() {
        val root = resolveProjectRoot()
        val wrapperProps = File(root, "gradle/wrapper/gradle-wrapper.properties").readText()
        val gradleBuild = File(root, "app/build.gradle.kts").readText()
        val gitignore = File(root, ".gitignore").readText()

        assertTrue(
            "gradle-wrapper.properties must specify a 64-hex distributionSha256Sum for F-Droid security verification",
            Regex("""distributionSha256Sum=[0-9a-fA-F]{64}""").containsMatchIn(wrapperProps)
        )
        assertTrue(
            "app/build.gradle.kts must configure dependenciesInfo block",
            gradleBuild.contains("dependenciesInfo")
        )
        assertTrue(
            "dependenciesInfo must disable includeInApk for F-Droid compatibility",
            gradleBuild.contains("includeInApk = false")
        )
        assertTrue(
            "dependenciesInfo must disable includeInBundle for F-Droid compatibility",
            gradleBuild.contains("includeInBundle = false")
        )
        assertTrue(
            ".gitignore must exclude files/native-debug-symbols.zip to avoid F-Droid scanner errors",
            gitignore.contains("files/native-debug-symbols.zip")
        )
    }

    @Test
    fun `foss flavor isolates play-services-wearable and settings guards wear module`() {
        val root = resolveProjectRoot()
        val gradleBuild = File(root, "app/build.gradle.kts").readText()
        val settingsGradle = File(root, "settings.gradle.kts").readText()

        assertTrue("app/build.gradle.kts must declare foss flavor", gradleBuild.contains("create(\"foss\")"))
        assertTrue("app/build.gradle.kts must declare play flavor", gradleBuild.contains("create(\"play\")"))
        assertTrue(
            "play-services-wearable must be restricted strictly to playImplementation",
            gradleBuild.contains("\"playImplementation\"(libs.play.services.wearable)")
        )
        assertFalse(
            "play-services-wearable must never appear in general implementation",
            Regex("""\bimplementation\s*\(\s*libs\.play\.services\.wearable""").containsMatchIn(gradleBuild)
        )
        assertTrue(
            "settings.gradle.kts must conditionally include :wear only when directory exists for F-Droid rm: - wear",
            settingsGradle.contains("file(\"wear\").isDirectory")
        )

        listOf("app/src/main", "app/src/foss").forEach { relDir ->
            val srcDir = File(root, relDir)
            if (srcDir.exists()) {
                val gmsRefs = srcDir.walkTopDown()
                    .filter { it.isFile && it.extension in setOf("kt", "java", "xml") }
                    .filter { it.readText().contains("com.google.android.gms") }
                    .map { it.name }
                    .toList()
                assertTrue(
                    "GMS references found in FOSS-shared path $relDir: $gmsRefs",
                    gmsRefs.isEmpty()
                )
            }
        }
    }

    @Test
    fun `no oversized raster drawables in unqualified mdpi folder and nodpi bitmaps stay under 2 MB decoded`() {
        val root = resolveProjectRoot()
        val rasterExts = setOf("png", "jpg", "jpeg", "webp")

        val unqualifiedDrawableDir = File(root, "app/src/main/res/drawable")
        val unqualifiedRasters = unqualifiedDrawableDir.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in rasterExts }
            .orEmpty()
        assertTrue(
            "Raster drawables must not live in unqualified res/drawable/ (causes 3x-4x mdpi upscaling in RAM): ${unqualifiedRasters.map { it.name }}",
            unqualifiedRasters.isEmpty()
        )

        val nodpiDir = File(root, "app/src/main/res/drawable-nodpi")
        assertTrue("res/drawable-nodpi/ must exist", nodpiDir.exists() && nodpiDir.isDirectory)
        val nodpiRasters = nodpiDir.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in rasterExts }
            .orEmpty()
        val expectedBaseNames = setOf("app_logo", "widget_all_bikes_preview", "widget_single_bike_preview")
        assertTrue(
            "Expected $expectedBaseNames in res/drawable-nodpi/, found ${nodpiRasters.map { it.name }}",
            expectedBaseNames.all { base -> nodpiRasters.any { it.nameWithoutExtension == base } }
        )

        val maxDecodedBytes = 2L * 1024 * 1024
        nodpiRasters.forEach { file ->
            val img = ImageIO.read(file)
            assertTrue("Could not decode raster image ${file.name}", img != null)
            val decodedBytes = img.width.toLong() * img.height.toLong() * 4L
            assertTrue(
                "Bitmap ${file.name} (${img.width}x${img.height}) decodes to $decodedBytes bytes, exceeding $maxDecodedBytes",
                decodedBytes <= maxDecodedBytes
            )
        }
    }

    @Test
    fun `no raw collectAsState GlobalScope or main-thread widget receiver runBlocking`() {
        val root = resolveProjectRoot()
        val ktFiles = File(root, "app/src/main/java").walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()
        assertTrue(ktFiles.isNotEmpty())

        ktFiles.forEach { file ->
            val text = file.readText()
            assertFalse(
                "${file.name} uses raw collectAsState(); use collectAsStateWithLifecycle()",
                Regex("""\.collectAsState\s*\(""").containsMatchIn(text)
            )
            assertFalse(
                "${file.name} references GlobalScope; use structured lifecycle/application scope",
                text.contains("GlobalScope.")
            )
            if (file.name.endsWith("WidgetReceiver.kt")) {
                assertFalse(
                    "${file.name} must not block main thread with runBlocking",
                    text.contains("runBlocking")
                )
            }
            assertFalse(
                "${file.name} uses 1-arg dragAndDropSource { which caches background colors in an offscreen GraphicsLayer; pass explicit drawDragDecoration",
                Regex("""\.dragAndDropSource\s*\{""").containsMatchIn(text)
            )
        }
    }

    @Test
    fun `fastlane changelogs for current version stay within Google Play 500 character limit`() {
        val root = resolveProjectRoot()
        val gradleBuild = File(root, "app/build.gradle.kts").readText()
        val versionCodeMatch = Regex("""versionCode\s*=\s*(\d+)""").find(gradleBuild)
            ?: error("Could not find versionCode in app/build.gradle.kts")
        val versionCode = versionCodeMatch.groupValues[1]

        listOf("en-US", "fr-FR").forEach { locale ->
            val changelog = File(root, "fastlane/metadata/android/$locale/changelogs/$versionCode.txt")
            assertTrue("Missing changelog ${changelog.path}", changelog.exists())
            val text = changelog.readText().trim()
            assertTrue("Changelog ${changelog.path} must not be blank", text.isNotEmpty())
            assertTrue(
                "Changelog ${changelog.path} length is ${text.length}, exceeding Play Store 500-char limit",
                text.length <= 500
            )
        }
    }

    @Test
    fun `view models pause upstream flow collection when no UI observer is subscribed`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val bikeRepo = CountingBikeRepository()
            val prefsRepo = CountingPreferencesRepository()
            val backupManager = BackupManager(bikeRepo, prefsRepo)

            val overviewVm = OverviewViewModel(bikeRepo, prefsRepo)
            val settingsVm = SettingsViewModel(prefsRepo, bikeRepo, backupManager)

            runCurrent()
            assertEquals(0, bikeRepo.bikesSource.subscriptionCount.value)
            assertEquals(0, prefsRepo.themeSource.subscriptionCount.value)

            val overviewJob = backgroundScope.launch { overviewVm.uiState.collect {} }
            val settingsJob = backgroundScope.launch { settingsVm.uiState.collect {} }
            runCurrent()
            assertEquals(1, bikeRepo.bikesSource.subscriptionCount.value)
            assertEquals(1, prefsRepo.themeSource.subscriptionCount.value)

            overviewJob.cancel()
            settingsJob.cancel()
            runCurrent()
            advanceTimeBy(5_100)
            runCurrent()
            assertEquals(0, bikeRepo.bikesSource.subscriptionCount.value)
            assertEquals(0, prefsRepo.themeSource.subscriptionCount.value)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class CountingBikeRepository : BikeRepository {
        val bikesSource = MutableStateFlow<List<BikeProfile>>(emptyList())
        override fun getAllBikes(): Flow<List<BikeProfile>> = bikesSource
        override suspend fun getAllBikesList(): List<BikeProfile> = bikesSource.value
        override suspend fun getBikeById(id: String): BikeProfile? = bikesSource.value.find { it.id == id }
        override suspend fun insertBike(bike: BikeProfile) {}
        override suspend fun updateBike(bike: BikeProfile) {}
        override suspend fun deleteBike(id: String) {}
        override suspend fun setDefaultBike(id: String) {}
        override suspend fun toggleFavoriteBike(id: String) {}
        override suspend fun reconcileFavorites(mode: FavoriteMode) {}
        override suspend fun duplicateBike(id: String): BikeProfile? = null
        override suspend fun replaceAll(bikes: List<BikeProfile>) {}
        override suspend fun clearAll() {}
    }

    private class CountingPreferencesRepository : PreferencesRepository {
        val themeSource = MutableStateFlow(AppTheme.SYSTEM)
        override val themeFlow: Flow<AppTheme> = themeSource
        override val appLanguageFlow: Flow<AppLanguage> = MutableStateFlow(AppLanguage.SYSTEM)
        override val massUnitFlow: Flow<MassUnit> = MutableStateFlow(MassUnit.KG)
        override val pressureUnitFlow: Flow<PressureUnit> = MutableStateFlow(PressureUnit.BAR)
        override val riderWeightFlow: Flow<Double> = MutableStateFlow(75.0)
        override val isOnboardingCompletedFlow: Flow<Boolean> = MutableStateFlow(true)
        override val selectedBikeIdFlow: Flow<String?> = MutableStateFlow(null)
        override val showWetSurfaceFlow: Flow<Boolean> = MutableStateFlow(true)
        override val showSnowSurfaceFlow: Flow<Boolean> = MutableStateFlow(true)
        override val defaultOverviewCompactFlow: Flow<Boolean> = MutableStateFlow(false)
        override val twoPaneSplitRatioFlow: Flow<TwoPaneSplitRatio> = MutableStateFlow(TwoPaneSplitRatio.FORTY_SIXTY)
        override val isTwoPaneSplitRatioOverriddenFlow: Flow<Boolean> = MutableStateFlow(false)
        override val lastSeenVersionCodeFlow: Flow<Int> = MutableStateFlow(0)
        override val favoriteModeFlow: Flow<FavoriteMode> = MutableStateFlow(FavoriteMode.GLOBAL)
        override val accentColorFlow: Flow<AppAccentColor> = MutableStateFlow(AppAccentColor.ELECTRIC_LIME)

        override suspend fun setTheme(theme: AppTheme) { themeSource.value = theme }
        override suspend fun setAppLanguage(language: AppLanguage) {}
        override suspend fun setMassUnit(unit: MassUnit) {}
        override suspend fun setPressureUnit(unit: PressureUnit) {}
        override suspend fun setRiderWeight(weightKg: Double) {}
        override suspend fun setOnboardingCompleted(completed: Boolean) {}
        override suspend fun setLastSeenVersionCode(versionCode: Int) {}
        override suspend fun setSelectedBikeId(id: String?) {}
        override suspend fun setShowWetSurface(show: Boolean) {}
        override suspend fun setShowSnowSurface(show: Boolean) {}
        override suspend fun setDefaultOverviewCompact(compact: Boolean) {}
        override suspend fun setTwoPaneSplitRatio(ratio: TwoPaneSplitRatio) {}
        override suspend fun clearTwoPaneSplitRatioOverride() {}
        override suspend fun setFavoriteMode(mode: FavoriteMode) {}
        override suspend fun setAccentColor(color: AppAccentColor) {}
        override suspend fun clear() {}
    }
}
