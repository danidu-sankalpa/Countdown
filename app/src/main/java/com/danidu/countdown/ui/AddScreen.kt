package com.danidu.countdown.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SummaryFormat: DateTimeFormatter
    get() = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy 'at' HH:mm", Locale.getDefault())
private val MonthFormat: DateTimeFormatter
    get() = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())

private fun monthSpec(): AnimatedContentTransitionScope<YearMonth>.() -> ContentTransform = {
    val dir = if (targetState > initialState) 1 else -1
    (slideInHorizontally(tween(320)) { it * dir / 4 } + fadeIn(tween(320))) togetherWith
        (slideOutHorizontally(tween(320)) { -it * dir / 4 } + fadeOut(tween(200)))
}

@Composable
fun AddScreen(onClose: () -> Unit, onSave: (String, Long) -> Unit) {
    BackHandler(onBack = onClose)

    val today = remember { LocalDate.now() }
    val (startDate, startSlot) = remember {
        val n = LocalDateTime.now()
        val nextTotal = ((n.hour * 60 + n.minute) / 15 + 1) * 15
        if (nextTotal >= 24 * 60) {
            Pair(LocalDate.now().plusDays(1), 36) // tomorrow 09:00
        } else {
            Pair(LocalDate.now(), nextTotal / 15)
        }
    }

    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(startDate) }
    var slot by remember { mutableIntStateOf(startSlot) }
    var month by remember { mutableStateOf(YearMonth.from(startDate)) }

    val target = LocalDateTime.of(date, LocalTime.of(slot / 4, (slot % 4) * 15))
    val valid = target.isAfter(LocalDateTime.now())

    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
            Text("New countdown", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 40) title = it },
                placeholder = { Text("Title (e.g. Birthday party)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = Stroke,
                    focusedContainerColor = CardBg,
                    unfocusedContainerColor = CardBg,
                    cursorColor = Accent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedPlaceholderColor = Muted,
                    unfocusedPlaceholderColor = Muted,
                ),
            )

            CalendarCard(
                month = month,
                today = today,
                selected = date,
                onMonthChange = { month = it },
                onSelect = { date = it },
            )

            TimeCard(
                date = date,
                selectedSlot = slot,
                onSelect = { slot = it },
            )
            Spacer(Modifier.height(8.dp))
        }

        Row(
            Modifier.fillMaxWidth().background(CardBg).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(
                targetState = if (valid) "Ends on " + target.format(SummaryFormat) else "Pick a time in the future",
                modifier = Modifier.weight(1f),
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "summary",
            ) { text ->
                Text(text, color = Color.White, fontSize = 13.sp)
            }
            Spacer(Modifier.width(12.dp))
            PillButton(
                text = "Start",
                enabled = valid,
                filled = true,
                onClick = {
                    val millis = target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    onSave(title.trim().ifEmpty { "Countdown" }, millis)
                },
            )
        }
    }
}

@Composable
private fun CalendarCard(
    month: YearMonth,
    today: LocalDate,
    selected: LocalDate,
    onMonthChange: (YearMonth) -> Unit,
    onSelect: (LocalDate) -> Unit,
) {
    val canGoBack = month > YearMonth.from(today)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardBg,
        border = BorderStroke(1.dp, Stroke),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                NavArrow("‹", enabled = canGoBack) { onMonthChange(month.minusMonths(1)) }
                AnimatedContent(
                    targetState = month,
                    modifier = Modifier.weight(1f),
                    transitionSpec = monthSpec(),
                    label = "monthTitle",
                ) { m ->
                    Text(
                        m.format(MonthFormat),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                NavArrow("›", enabled = true) { onMonthChange(month.plusMonths(1)) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
                    Text(
                        it,
                        color = Muted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            AnimatedContent(
                targetState = month,
                transitionSpec = monthSpec(),
                label = "monthGrid",
            ) { m ->
                MonthGrid(m, today, selected, onSelect)
            }
        }
    }
}

@Composable
private fun NavArrow(glyph: String, enabled: Boolean, onClick: () -> Unit) {
    val arrowAlpha by animateFloatAsState(if (enabled) 1f else 0.25f, label = "arrow")
    Box(
        Modifier
            .size(40.dp)
            .then(if (enabled) Modifier.bounceClick(onClick) else Modifier)
            .graphicsLayer { alpha = arrowAlpha },
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, color = Color.White, fontSize = 26.sp)
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    today: LocalDate,
    selected: LocalDate,
    onSelect: (LocalDate) -> Unit,
) {
    val offset = month.atDay(1).dayOfWeek.value % 7 // Sunday = 0
    val days = month.lengthOfMonth()
    val rows = (offset + days + 6) / 7
    Column {
        repeat(rows) { r ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { c ->
                    val d = r * 7 + c - offset + 1
                    Box(Modifier.weight(1f).aspectRatio(1f)) {
                        if (d in 1..days) {
                            val date = month.atDay(d)
                            DayCell(
                                day = d,
                                selected = date == selected,
                                isToday = date == today,
                                enabled = !date.isBefore(today),
                                onClick = { onSelect(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    selected: Boolean,
    isToday: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(if (selected) Accent else Color.Transparent, tween(250), label = "dayBg")
    val fg by animateColorAsState(
        when {
            selected -> OnAccent
            !enabled -> Muted.copy(alpha = 0.5f)
            else -> Color.White
        },
        tween(250),
        label = "dayFg",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.9f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dayScale",
    )
    Box(
        Modifier
            .fillMaxSize()
            .padding(3.dp)
            .then(if (enabled) Modifier.bounceClick(onClick) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            day.toString(),
            color = fg,
            fontSize = 16.sp,
            textDecoration = if (!enabled) TextDecoration.LineThrough else null,
        )
        if (isToday) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(fg),
            )
        }
    }
}

@Composable
private fun TimeCard(date: LocalDate, selectedSlot: Int, onSelect: (Int) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardBg,
        border = BorderStroke(1.dp, Stroke),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Time",
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
            )
            val gridState = rememberLazyGridState(
                initialFirstVisibleItemIndex = ((selectedSlot / 3) * 3 - 3).coerceAtLeast(0),
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                state = gridState,
                modifier = Modifier.height(212.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(96) { i ->
                    val t = LocalTime.of(i / 4, (i % 4) * 15)
                    val enabled = LocalDateTime.of(date, t).isAfter(LocalDateTime.now())
                    TimeSlot(
                        text = "%02d:%02d".format(t.hour, t.minute),
                        selected = i == selectedSlot,
                        enabled = enabled,
                        onClick = { onSelect(i) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeSlot(text: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) Accent else Bg, tween(220), label = "slotBg")
    val fg by animateColorAsState(
        if (selected) OnAccent else if (enabled) Color.White else Muted.copy(alpha = 0.45f),
        tween(220),
        label = "slotFg",
    )
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .then(if (enabled) Modifier.bounceClick(onClick) else Modifier)
            .clip(shape)
            .background(bg)
            .border(1.dp, Stroke, shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
