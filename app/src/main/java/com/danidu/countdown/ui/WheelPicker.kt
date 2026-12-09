package com.danidu.countdown.ui

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/**
 * iOS-style wheel: 5 rows visible, the middle row is the selected one, snaps to rows.
 * [count] real items (index 0 until count); two blank rows are added at both ends.
 */
@Composable
fun WheelPicker(
    count: Int,
    initialIndex: Int,
    label: (Int) -> String,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowHeight = 44.dp
    val state = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val fling = rememberSnapFlingBehavior(state)
    val haptic = LocalHapticFeedback.current
    val currentOnChange by rememberUpdatedState(onChange)

    val center by remember {
        derivedStateOf {
            val first = state.firstVisibleItemIndex
            val offset = state.firstVisibleItemScrollOffset
            val size = state.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 1
            val c = if (offset * 2 > size) first + 1 else first
            c.coerceIn(0, count - 1)
        }
    }

    LaunchedEffect(state) {
        var last = center
        snapshotFlow { center }.collect { c ->
            if (c != last) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                last = c
            }
            currentOnChange(c)
        }
    }

    LazyColumn(
        state = state,
        flingBehavior = fling,
        modifier = modifier.height(rowHeight * 5),
    ) {
        items(count + 4) { p ->
            val real = p - 2
            Box(
                Modifier.fillMaxWidth().height(rowHeight),
                contentAlignment = Alignment.Center,
            ) {
                if (real in 0 until count) {
                    val dist = abs(real - center)
                    Text(
                        text = label(real),
                        color = if (dist == 0) Color.White else Muted,
                        fontSize = 22.sp,
                        fontWeight = if (dist == 0) FontWeight.Medium else FontWeight.Normal,
                        modifier = Modifier.alpha(
                            when (dist) {
                                0 -> 1f
                                1 -> 0.6f
                                2 -> 0.3f
                                else -> 0.15f
                            },
                        ),
                    )
                }
            }
        }
    }
}
