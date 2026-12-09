package com.danidu.countdown.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danidu.countdown.CountdownItem
import kotlinx.coroutines.delay

/** Fades + slides an item in, slightly staggered by its position. */
@Composable
fun AppearingItem(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index.coerceAtMost(6) * 70L)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(400)) +
            slideInVertically(tween(450, easing = FastOutSlowInEasing)) { it / 4 },
    ) {
        content()
    }
}

@Composable
fun ListScreen(
    items: List<CountdownItem>,
    onAdd: () -> Unit,
    onEdit: (CountdownItem) -> Unit,
    onPin: (CountdownItem) -> Unit,
    onDelete: (CountdownItem) -> Unit,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            val t = System.currentTimeMillis()
            now = t
            delay(1000 - t % 1000 + 5)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp)) {
                Text("Countdowns", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (items.isEmpty()) "Nothing here yet" else "${items.size} running",
                    color = Muted,
                    fontSize = 14.sp,
                )
            }
            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(bottom = 120.dp), contentAlignment = Alignment.Center) {
                    AppearingItem(index = 0) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No countdowns yet", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                            Text("Tap \"New\" to add your first one", color = Muted, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                        AppearingItem(index = index, modifier = Modifier.animateItem()) {
                            CountdownCard(
                                item = item,
                                nowProvider = { now },
                                onPin = { onPin(item) },
                                onEdit = { onEdit(item) },
                                onDelete = { onDelete(item) },
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAdd,
            containerColor = Accent,
            contentColor = OnAccent,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("New", fontWeight = FontWeight.SemiBold)
        }
    }
}
