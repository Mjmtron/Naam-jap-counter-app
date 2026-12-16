package com.naamjap.counter.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.naamjap.counter.R
import com.naamjap.counter.data.db.NaamDatabase
import com.naamjap.counter.data.model.DailyNaam
import com.naamjap.counter.ui.main.MainActivity
import com.naamjap.counter.utils.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NaamWidget : AppWidgetProvider() {

    companion object {
        const val ACTION_TAP = "com.naamjap.counter.WIDGET_TAP"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, NaamWidget::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, NaamWidget::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                for (appWidgetId in appWidgetIds) {
                    updateWidgetSync(context, appWidgetManager, appWidgetId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TAP) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = NaamDatabase.getInstance(context)
                    val dao = db.dailyNaamDao()
                    val today = DateUtils.today()
                    val existing = dao.getRecordForDate(today)
                    
                    if (existing == null) {
                        dao.insertRecord(DailyNaam(today, 1L))
                    } else {
                        dao.updateNaamCount(today, 1L)
                    }
                    
                    // Refresh all widgets after tap
                    updateAllWidgets(context)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private suspend fun updateWidgetSync(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val db = NaamDatabase.getInstance(context)
        val dao = db.dailyNaamDao()
        val today = DateUtils.today()
        val todayCount = dao.getRecordForDate(today)?.naamCount ?: 0L
        val totalCount = dao.getTotalNaam()

        val views = RemoteViews(context.packageName, R.layout.widget_naam)

        views.setTextViewText(R.id.widget_today_count, todayCount.toString())
        views.setTextViewText(R.id.widget_total_count, totalCount.toString())
        views.setTextViewText(R.id.widget_mala_count, "${todayCount / 108} mala")

        // Tap the +JAP button to add naam
        val tapIntent = Intent(context, NaamWidget::class.java).apply {
            action = ACTION_TAP
        }
        val tapPending = PendingIntent.getBroadcast(
            context, appWidgetId, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_btn_jap, tapPending)

        // Tap anywhere else to open app
        val openIntent = Intent(context, MainActivity::class.java)
        val openPending = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openPending)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
