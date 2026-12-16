package com.tirepressure.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.tirepressure.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object WidgetUpdateHelper {

    internal val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var singleBikeUpdateJob: Job? = null

    @Volatile
    private var allBikesUpdateJob: Job? = null

    fun trimPendingWork() {
        singleBikeUpdateJob?.cancel()
        singleBikeUpdateJob = null
        allBikesUpdateJob?.cancel()
        allBikesUpdateJob = null
        com.tirepressure.app.wearsync.WearSyncManager.trimPendingWork()
    }

    @Suppress("DEPRECATION")
    fun updateAllWidgets(context: Context) {
        val appContext = context.applicationContext ?: context
        com.tirepressure.app.wearsync.WearSyncManager.scheduleSync(appContext)
        val appWidgetManager = AppWidgetManager.getInstance(appContext) ?: return

        // 1. Single Bike Widgets
        val singleBikeComponent = ComponentName(appContext, SingleBikeWidgetReceiver::class.java)
        val singleBikeIds = appWidgetManager.getAppWidgetIds(singleBikeComponent)
        if (singleBikeIds.isNotEmpty()) {
            singleBikeUpdateJob?.cancel()
            singleBikeUpdateJob = widgetScope.launch {
                for (id in singleBikeIds) {
                    SingleBikeWidgetReceiver.updateWidget(appContext, appWidgetManager, id)
                }
                appWidgetManager.notifyAppWidgetViewDataChanged(singleBikeIds, R.id.widget_setups_list)
            }
        }

        // 2. All Bikes Widgets
        val allBikesComponent = ComponentName(appContext, AllBikesWidgetReceiver::class.java)
        val allBikesIds = appWidgetManager.getAppWidgetIds(allBikesComponent)
        if (allBikesIds.isNotEmpty()) {
            allBikesUpdateJob?.cancel()
            allBikesUpdateJob = widgetScope.launch {
                for (id in allBikesIds) {
                    AllBikesWidgetReceiver.updateWidget(appContext, appWidgetManager, id)
                }
                appWidgetManager.notifyAppWidgetViewDataChanged(allBikesIds, R.id.widget_all_bikes_list)
            }
        }
    }

    fun getWidgetLocalizedContext(context: Context): Pair<Context, java.util.Locale> {
        val targetLocale = com.tirepressure.app.core.util.LocaleHelper.getSavedLocale(context)
        val config = android.content.res.Configuration(context.resources.configuration).apply {
            setLocale(targetLocale)
            setLayoutDirection(targetLocale)
        }
        return Pair(context.createConfigurationContext(config), targetLocale)
    }
}
