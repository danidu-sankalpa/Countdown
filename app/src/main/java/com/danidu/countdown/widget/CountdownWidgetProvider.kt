package com.danidu.countdown.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.danidu.countdown.CountdownItem
import com.danidu.countdown.MainActivity
import com.danidu.countdown.R
import com.danidu.countdown.Store
import com.danidu.countdown.remainingOf

class CountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { update(context, appWidgetManager, it) }
        scheduleNext(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        appWidgetIds.forEach { Store.removeWidget(context, it) }
    }

    override fun onEnabled(context: Context) {
        scheduleNext(context)
    }

    override fun onDisabled(context: Context) {
        cancelTick(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TICK) {
            refreshAll(context)
            scheduleNext(context)
        }
    }

    companion object {
        const val ACTION_TICK = "com.danidu.countdown.TICK"

        private fun widgetIds(context: Context): IntArray =
            AppWidgetManager.getInstance(context)
                .getAppWidgetIds(ComponentName(context, CountdownWidgetProvider::class.java))

        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            widgetIds(context).forEach { update(context, mgr, it) }
        }

        /**
         * Which countdown this widget shows. If the widget has none yet (e.g. it was added
         * before any countdown existed, or the launcher skipped the picker), use the one just
         * chosen in the app, otherwise the soonest upcoming one, and remember it.
         */
        private fun resolveItem(context: Context, widgetId: Int): CountdownItem? {
            val items = Store.load(context)
            if (items.isEmpty()) return null
            val mappedId = Store.getWidget(context, widgetId)
            items.firstOrNull { it.id == mappedId }?.let { return it }

            val pending = Store.takePending(context)
            val now = System.currentTimeMillis()
            val chosen = items.firstOrNull { it.id == pending }
                ?: items.filter { it.targetMillis > now }.minByOrNull { it.targetMillis }
                ?: items.maxByOrNull { it.id }!!
            Store.setWidget(context, widgetId, chosen.id)
            return chosen
        }

        fun update(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val item: CountdownItem? = resolveItem(context, widgetId)
            val views = RemoteViews(context.packageName, R.layout.widget_countdown)

            if (item == null) {
                views.setTextViewText(R.id.widget_title, "Open app and add a countdown")
                views.setTextViewText(R.id.w_days, "0")
                views.setTextViewText(R.id.w_hours, "00")
                views.setTextViewText(R.id.w_minutes, "00")
            } else {
                val r = remainingOf(item.targetMillis)
                views.setTextViewText(R.id.widget_title, if (r.done) item.title + " \u00b7 done" else item.title)
                views.setTextViewText(R.id.w_days, r.days.toString())
                views.setTextViewText(R.id.w_hours, r.hours.toString().padStart(2, '0'))
                views.setTextViewText(R.id.w_minutes, r.minutes.toString().padStart(2, '0'))
            }

            val open = PendingIntent.getActivity(
                context,
                widgetId,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            mgr.updateAppWidget(widgetId, views)
        }

        private fun tickIntent(context: Context): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                0,
                Intent(context, CountdownWidgetProvider::class.java).setAction(ACTION_TICK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

        /** Refresh again at the start of the next minute. */
        fun scheduleNext(context: Context) {
            if (widgetIds(context).isEmpty()) return
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val next = (System.currentTimeMillis() / 60_000L + 1) * 60_000L
            am.setAndAllowWhileIdle(AlarmManager.RTC, next, tickIntent(context))
        }

        fun cancelTick(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.cancel(tickIntent(context))
        }
    }
}
