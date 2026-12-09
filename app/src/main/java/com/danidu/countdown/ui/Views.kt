package com.danidu.countdown.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danidu.countdown.CountdownItem
import com.danidu.countdown.Remaining
import com.danidu.countdown.formatTarget
import com.danidu.countdown.remainingOf

/** A number that "rolls" vertically whenever its value changes. */
@Composable
fun RollingNumber(value: Long, pad: Int) {
    val text = value.toString().padStart(pad, '0')
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (slideInVertically(tween(260)) { -it / 2 } + fadeIn(tween(260))) togetherWith
                (slideOutVertically(tween(260)) { it / 2 } + fadeOut(tween(160)))
        },
        label = "digit",
    ) { t ->
        Text(
            text = t,
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Medium,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun TimeBlock(value: Long, pad: Int, label: String) {
    Column(
        modifier = Modifier.widthIn(min = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RollingNumber(value, pad)
        Text(label, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun Dots() {
    Column(
        modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(2) {
            Box(
                Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF55565C)),
            )
        }
    }
}

@Composable
fun CountdownRow(r: Remaining, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.Center,
    ) {
        TimeBlock(r.days, 1, "days")
        Dots()
        TimeBlock(r.hours, 2, "hours")
        Dots()
        TimeBlock(r.minutes, 2, "minutes")
        Dots()
        TimeBlock(r.seconds, 2, "seconds")
    }
}

@Composable
fun CountdownCard(
    item: CountdownItem,
    nowProvider: () -> Long,
    onPin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val r = remainingOf(item.targetMillis, nowProvider())
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardBg,
        border = BorderStroke(1.dp, Stroke),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        item.title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        if (r.done) "Completed · " + formatTarget(item.targetMillis) else formatTarget(item.targetMillis),
                        color = Muted,
                        fontSize = 13.sp,
                    )
                }
                Box(
                    Modifier
                        .bounceClick(onEdit)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text("Edit", color = Color.White, fontSize = 13.sp)
                }
                Box(
                    Modifier
                        .bounceClick(onDelete)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text("Delete", color = Muted, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            CountdownRow(r)
            Spacer(Modifier.height(18.dp))
            PillButton(
                text = "Add to home screen",
                onClick = onPin,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
