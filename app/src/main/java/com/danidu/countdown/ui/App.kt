package com.danidu.countdown.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.danidu.countdown.CountdownItem
import com.danidu.countdown.Store
import com.danidu.countdown.widget.CountdownWidgetProvider

private fun requestPin(context: Context, item: CountdownItem) {
    Store.setPending(context, item.id)
    val mgr = AppWidgetManager.getInstance(context)
    if (mgr.isRequestPinAppWidgetSupported) {
        mgr.requestPinAppWidget(
            ComponentName(context, CountdownWidgetProvider::class.java),
            null,
            null,
        )
    } else {
        Toast.makeText(
            context,
            "Long-press the home screen → Widgets → Countdown",
            Toast.LENGTH_LONG,
        ).show()
    }
}

@Composable
fun CountdownApp() {
    val context = LocalContext.current
    var items by remember { mutableStateOf(Store.load(context).sortedBy { it.targetMillis }) }
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CountdownItem?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
        AnimatedContent(
            targetState = adding,
            transitionSpec = {
                if (targetState) {
                    (slideInVertically(tween(420, easing = FastOutSlowInEasing)) { it / 5 } +
                        fadeIn(tween(320))) togetherWith
                        (fadeOut(tween(220)) + scaleOut(tween(300), targetScale = 0.95f))
                } else {
                    ((fadeIn(tween(320)) + scaleIn(tween(360), initialScale = 0.95f)) togetherWith
                        (slideOutVertically(tween(320)) { it / 5 } + fadeOut(tween(240))))
                        .apply { targetContentZIndex = -1f }
                }
            },
            label = "screens",
        ) { isAdding ->
            if (isAdding) {
                AddScreen(
                    initial = editing,
                    onClose = { adding = false },
                    onSave = { title, millis ->
                        val e = editing
                        if (e != null) Store.update(context, e.id, title, millis)
                        else Store.add(context, title, millis)
                        items = Store.load(context).sortedBy { it.targetMillis }
                        CountdownWidgetProvider.refreshAll(context)
                        adding = false
                    },
                )
            } else {
                ListScreen(
                    items = items,
                    onAdd = {
                        editing = null
                        adding = true
                    },
                    onEdit = {
                        editing = it
                        adding = true
                    },
                    onPin = { requestPin(context, it) },
                    onDelete = {
                        Store.remove(context, it.id)
                        items = Store.load(context).sortedBy { c -> c.targetMillis }
                        CountdownWidgetProvider.refreshAll(context)
                    },
                )
            }
        }
    }
}
