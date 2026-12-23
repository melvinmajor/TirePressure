package com.tirepressure.app.shortcut

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.tirepressure.app.MainActivity
import com.tirepressure.app.R
import com.tirepressure.app.core.util.LocaleHelper
import com.tirepressure.app.domain.model.BikeProfile

object AppShortcutActions {
    const val FOCUS_BIKE = "focus_bike"
    const val WORKSHOP = "workshop"
    const val OVERVIEW_COMPACT = "overview_compact"
    const val OVERVIEW_DETAILED = "overview_detailed"
}

data class ShortcutSpec(
    val id: String,
    val action: String,
    val bikeId: String? = null,
    val bikeName: String? = null,
    val rank: Int
)

/**
 * Pure JVM planner computing the exact 4-slot device-adaptive launcher shortcuts:
 * - Slot 1: Favorite / primary bike (when at least 1 bike exists)
 * - Slot 2: Workshop Mode on tablets/foldables (when >= 1 bike exists),
 *           OR 2nd bike on standard smartphones (when >= 2 bikes exist; Workshop is NEVER shown on phones)
 * - Slot 3: Overview Compact view (all devices)
 * - Slot 4: Overview Detailed view (all devices)
 */
object AppShortcutPlanner {
    fun buildShortcutSpecs(
        bikes: List<BikeProfile>,
        supportsWorkshopMode: Boolean
    ): List<ShortcutSpec> {
        val orderedBikes = bikes.sortedByDescending { it.isDefault }
        val specs = mutableListOf<ShortcutSpec>()
        var rank = 0

        orderedBikes.firstOrNull()?.let { primary ->
            specs.add(
                ShortcutSpec(
                    id = "bike_${primary.id}",
                    action = AppShortcutActions.FOCUS_BIKE,
                    bikeId = primary.id,
                    bikeName = primary.name,
                    rank = rank++
                )
            )
        }

        if (supportsWorkshopMode && orderedBikes.isNotEmpty()) {
            specs.add(
                ShortcutSpec(
                    id = "workshop",
                    action = AppShortcutActions.WORKSHOP,
                    rank = rank++
                )
            )
        } else if (!supportsWorkshopMode && orderedBikes.size >= 2) {
            val secondary = orderedBikes[1]
            specs.add(
                ShortcutSpec(
                    id = "bike_${secondary.id}",
                    action = AppShortcutActions.FOCUS_BIKE,
                    bikeId = secondary.id,
                    bikeName = secondary.name,
                    rank = rank++
                )
            )
        }

        specs.add(
            ShortcutSpec(
                id = "overview_compact",
                action = AppShortcutActions.OVERVIEW_COMPACT,
                rank = rank++
            )
        )
        specs.add(
            ShortcutSpec(
                id = "overview_detailed",
                action = AppShortcutActions.OVERVIEW_DETAILED,
                rank = rank
            )
        )
        return specs
    }
}

object AppShortcutManager {

    fun estimateSupportsWorkshopMode(context: Context): Boolean {
        val smallestWidthDp = context.resources.configuration.smallestScreenWidthDp
        val hasHingeSensor = context.packageManager.hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE)
        return smallestWidthDp >= 600 || hasHingeSensor
    }

    fun refreshShortcuts(
        context: Context,
        bikes: List<BikeProfile>,
        supportsWorkshopMode: Boolean = estimateSupportsWorkshopMode(context)
    ) {
        val locale = LocaleHelper.getSavedLocale(context)
        val localizedContext = LocaleHelper.wrapContext(context, locale)
        val specs = AppShortcutPlanner.buildShortcutSpecs(bikes, supportsWorkshopMode)

        val shortcuts = specs.map { spec ->
            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                putExtra(MainActivity.EXTRA_SHORTCUT_ACTION, spec.action)
                if (spec.bikeId != null) {
                    putExtra(MainActivity.EXTRA_FOCUS_BIKE_ID, spec.bikeId)
                }
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

            val (label, iconRes) = when (spec.action) {
                AppShortcutActions.FOCUS_BIKE -> {
                    val name = spec.bikeName?.takeIf { it.isNotBlank() }
                        ?: localizedContext.getString(R.string.overview_title)
                    name to R.drawable.ic_shortcut_bike
                }
                AppShortcutActions.WORKSHOP ->
                    localizedContext.getString(R.string.shortcut_launcher_workshop) to R.drawable.ic_shortcut_workshop
                AppShortcutActions.OVERVIEW_COMPACT ->
                    localizedContext.getString(R.string.shortcut_launcher_overview_compact) to R.drawable.ic_shortcut_compact
                else ->
                    localizedContext.getString(R.string.shortcut_launcher_overview_detailed) to R.drawable.ic_shortcut_detailed
            }

            ShortcutInfoCompat.Builder(context, spec.id)
                .setShortLabel(label.take(25))
                .setLongLabel(label)
                .setIcon(IconCompat.createWithResource(context, iconRes))
                .setIntent(intent)
                .setRank(spec.rank)
                .build()
        }

        runCatching {
            ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
        }
    }
}
