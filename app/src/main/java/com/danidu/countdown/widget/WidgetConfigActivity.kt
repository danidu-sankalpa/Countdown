package com.danidu.countdown.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danidu.countdown.CountdownItem
import com.danidu.countdown.MainActivity
import com.danidu.countdown.Store
import com.danidu.countdown.formatTarget
import com.danidu.countdown.ui.Bg
import com.danidu.countdown.ui.CardBg
import com.danidu.countdown.ui.CountdownTheme
import com.danidu.countdown.ui.Muted
import com.danidu.countdown.ui.PillButton
import com.danidu.countdown.ui.Stroke
import com.danidu.countdown.ui.bounceClick

/** Shown when a widget is added from the home screen: pick which countdown it displays. */
class WidgetConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(Activity.RESULT_CANCELED)

        val widgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val items = Store.load(this).sortedBy { it.targetMillis }

        // Came from "Add to home screen" inside the app: no need to ask again.
        val pending = Store.takePending(this)
        if (pending != null && items.any { it.id == pending }) {
            finishWith(widgetId, pending)
            return
        }

        setContent {
            CountdownTheme {
                ConfigScreen(
                    items = items,
                    onPick = { finishWith(widgetId, it.id) },
                    onOpenApp = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    },
                )
            }
        }
    }

    private fun finishWith(widgetId: Int, itemId: Long) {
        Store.setWidget(this, widgetId, itemId)
        CountdownWidgetProvider.update(this, AppWidgetManager.getInstance(this), widgetId)
        CountdownWidgetProvider.scheduleNext(this)
        setResult(
            Activity.RESULT_OK,
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId),
        )
        finish()
    }
}

@Composable
private fun ConfigScreen(
    items: List<CountdownItem>,
    onPick: (CountdownItem) -> Unit,
    onOpenApp: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
        Column(Modifier.padding(20.dp)) {
            Text("Choose a countdown", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("It will show on your home screen", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))
            if (items.isEmpty()) {
                Text("You have no countdowns yet.", color = Color.White, fontSize = 16.sp)
                Spacer(Modifier.height(16.dp))
                PillButton(text = "Open app and add one", onClick = onOpenApp, filled = true)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(items, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().bounceClick { onPick(item) },
                            shape = RoundedCornerShape(22.dp),
                            color = CardBg,
                            border = BorderStroke(1.dp, Stroke),
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text(item.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                                Text(formatTarget(item.targetMillis), color = Muted, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
