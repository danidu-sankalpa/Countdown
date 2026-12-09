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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.danidu.countdown.CountdownItem
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SummaryFormat: DateTimeFormatter
    get() = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy 'at' h:mm a", Locale.getDefault())
private val MonthFormat: DateTimeFormatter
    get() = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())

private fun monthSpec(): AnimatedContentTransitionScope<YearMonth>.() -> ContentTransform = {
    val dir = if (targetState > initialState) 1 else -1
    (slideInHorizontally(tween(300)) { it * dir / 4 } + fadeIn(tween(300))) togetherWith
        (slideOutHorizontally(tween(300)) { -it * dir / 4 } + fadeOut(tween(180)))
}

@Composable
fun AddScreen(initial: CountdownItem?, onClose: () -> Unit, onSave: (String, Long) -> Unit) {
    BackHandler(onBack = onClose)

    val today = remember { LocalDate.now() }
    val start = remember {
        if (initial != null) {
            Instant.ofEpochMilli(initial.targetMillis).atZone(ZoneId.systemDefault()).toLocalDateTime()
        } else {
            val n = LocalDateTime.now()
            val nextTotal = ((n.hour * 60 + n.minute) / 15 + 1) * 15
            if (nextTotal >= 24 * 60) {
                LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.of(9, 0))
            } else {
                LocalDateTime.of(LocalDate.now(), LocalTime.of(nextTotal / 60, nextTotal % 60))
            }
        }
    }

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var date by remember { mutableStateOf(start.toLocalDate()) }
    var month by remember { mutableStateOf(YearMonth.from(start.toLocalDate())) }
    var hour12 by remember { mutableIntStateOf(((start.hour + 11) % 12) + 1) }
    var minute by remember { mutableIntStateOf(start.minute) }
    var pm by remember { mutableStateOf(start.hour >= 12) }

    val hour24 = (hour12 % 12) + (if (pm) 12 else 0)
    val target = LocalDateTime.of(date, LocalTime.of(hour24, minute))
    val valid = target.isAfter(LocalDateTime.now())

    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
            Text(
                if (initial == null) "New countdown" else "Edit countdown",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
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
                startHour12 = ((start.hour + 11) % 12) + 1,
                startMinute = start.minute,
                startPm = start.hour >= 12,
                onHour = { hour12 = it },
                onMinute = { minute = it },
                onPm = { pm = it },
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
                text = if (initial == null) "Start" else "Save",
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

// ---------------------------------------------------------------- calendar

@Composable
private fun CalendarCard(
    month: YearMonth,
    today: LocalDate,
    selected: LocalDate,
    onMonthChange: (YearMonth) -> Unit,
    onSelect: (LocalDate) -> Unit,
) {
    var picking by remember { mutableStateOf(false) }
    val canGoBack = month > YearMonth.from(today)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardBg,
        border = BorderStroke(1.dp, Stroke),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                NavArrow("\u2039", enabled = canGoBack && !picking) { onMonthChange(month.minusMonths(1)) }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Row(
                        Modifier
                            .bounceClick { picking = !picking }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AnimatedContent(
                            targetState = month,
                            transitionSpec = monthSpec(),
                            label = "monthTitle",
                        ) { m ->
                            Text(
                                m.format(MonthFormat),
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (picking) "\u25B4" else "\u25BE", color = Muted, fontSize = 14.sp)
                    }
                }
                NavArrow("\u203A", enabled = !picking) { onMonthChange(month.plusMonths(1)) }
            }
            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = picking,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                label = "calMode",
            ) { isPicking ->
                if (isPicking) {
                    YearMonthPicker(
                        month = month,
                        today = today,
                        onPick = {
                            onMonthChange(it)
                            picking = false
                        },
                    )
                } else {
                    Column {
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
        }
    }
}

/** Pick a year (scrollable chips) and then a month. */
@Composable
private fun YearMonthPicker(month: YearMonth, today: LocalDate, onPick: (YearMonth) -> Unit) {
    var year by remember { mutableIntStateOf(month.year) }
    val firstYear = today.year
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (month.year - firstYear - 1).coerceAtLeast(0),
    )
    val currentMonth = YearMonth.from(today)

    Column {
        Text("Year", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(60) { i ->
                val y = firstYear + i
                PickChip(text = y.toString(), selected = y == year, enabled = true) { year = y }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Month", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) { r ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { c ->
                        val m = r * 3 + c + 1
                        val ym = YearMonth.of(year, m)
                        Box(Modifier.weight(1f)) {
                            PickChip(
                                text = Month.of(m).getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault()),
                                selected = ym == month,
                                enabled = !ym.isBefore(currentMonth),
                                fill = true,
                            ) { onPick(ym) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickChip(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    fill: Boolean = false,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(if (selected) Accent else Bg, tween(200), label = "chipBg")
    val fg by animateColorAsState(
        if (selected) OnAccent else if (enabled) Color.White else Muted.copy(alpha = 0.4f),
        tween(200),
        label = "chipFg",
    )
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier
            .then(if (fill) Modifier.fillMaxWidth() else Modifier)
            .then(if (enabled) Modifier.bounceClick(onClick) else Modifier)
            .clip(shape)
            .background(bg)
            .border(1.dp, Stroke, shape)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium)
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

// ---------------------------------------------------------------- time wheels

@Composable
private fun TimeCard(
    startHour12: Int,
    startMinute: Int,
    startPm: Boolean,
    onHour: (Int) -> Unit,
    onMinute: (Int) -> Unit,
    onPm: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardBg,
        border = BorderStroke(1.dp, Stroke),
    ) {
        Column(Modifier.padding(vertical = 16.dp, horizontal = 12.dp)) {
            Text(
                "Time",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                // highlight pill behind the middle row
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF26272B)),
                )
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    // hours 1..12 (loops)
                    WheelPicker(
                        count = 1200,
                        initialIndex = 600 + (startHour12 - 1),
                        label = { ((it % 12) + 1).toString() },
                        onChange = { onHour((it % 12) + 1) },
                        modifier = Modifier.weight(1f),
                    )
                    Text(":", color = Color.White, fontSize = 22.sp, modifier = Modifier.width(16.dp), textAlign = TextAlign.Center)
                    // minutes 00..59 (loops) - any minute can be picked
                    WheelPicker(
                        count = 6000,
                        initialIndex = 3000 + startMinute,
                        label = { "%02d".format(it % 60) },
                        onChange = { onMinute(it % 60) },
                        modifier = Modifier.weight(1f),
                    )
                    // am / pm
                    WheelPicker(
                        count = 2,
                        initialIndex = if (startPm) 1 else 0,
                        label = { if (it == 0) "am" else "pm" },
                        onChange = { onPm(it == 1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
