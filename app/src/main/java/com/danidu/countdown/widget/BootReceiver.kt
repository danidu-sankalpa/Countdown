package com.danidu.countdown.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        CountdownWidgetProvider.refreshAll(context)
        CountdownWidgetProvider.scheduleNext(context)
    }
}
