package ru.moodly.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.moodly.app.data.Mood
import ru.moodly.app.data.MoodEntry
import ru.moodly.app.data.RussianDates
import ru.moodly.app.data.Stats
import ru.moodly.app.ui.components.Dot
import ru.moodly.app.ui.components.EmptyState
import ru.moodly.app.ui.components.HDivider
import ru.moodly.app.ui.components.MoodFace
import ru.moodly.app.ui.components.MoodFaceBadge
import ru.moodly.app.ui.components.MoodlyCard
import ru.moodly.app.ui.components.PrimaryButton
import ru.moodly.app.ui.components.ScreenHeader
import ru.moodly.app.ui.components.SectionHeader
import ru.moodly.app.ui.components.SmallTag
import ru.moodly.app.ui.theme.Colors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(
    entries: List<MoodEntry>,
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    onAddToday: () -> Unit,
    onEditEntry: (MoodEntry) -> Unit,
    onOpenEntry: (LocalDate) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val today = LocalDate.now()
    val todayEntries = entries
        .filter { it.date == today }
        .sortedWith(compareByDescending<MoodEntry> { it.time }.thenByDescending { it.createdAt })
    val todayEntry = todayEntries.firstOrNull()
    val monthEntries = Stats.forMonth(entries, YearMonth.from(today))
    val average = Stats.averageText(monthEntries).replace('.', ',')
    val averageMood = Stats.averageMood(monthEntries)
    val streak = Stats.currentStreak(entries, today)
    val weekDates = RussianDates.weekDates(today)
    val recent = entries
        .sortedWith(compareByDescending<MoodEntry> { it.date }.thenByDescending { it.time })
        .take(5)
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 28.dp)
    ) {
        ScreenHeader(
            eyebrow = RussianDates.todayHeader(today),
            title = null
        )

        Spacer(Modifier.height(20.dp))

        if (todayEntry == null) {
            TodayHeroEmpty(onOpenCheckIn = onAddToday)
        } else {
            TodayHeroFilled(
                entry = todayEntry,
                time = todayEntry.time.format(timeFormatter),
                count = todayEntries.size,
                onEdit = { onEditEntry(todayEntry) },
                onAdd = onAddToday
            )
        }

        Spacer(Modifier.height(26.dp))
        SectionHeader(
            title = "Эта неделя",
            actionLabel = "Календарь",
            onAction = onOpenCalendar
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            weekDates.forEach { date ->
                val dayEntries = entries.filter { it.date == date }
                val entry = dayEntries.maxWithOrNull(
                    compareBy<MoodEntry> { it.time }.thenBy { it.createdAt }
                )
                val isToday = date == today
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(80.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(if (isToday) Colors.Primary.copy(alpha = 0.16f) else Colors.Card)
                        .border(
                            width = 1.dp,
                            color = if (isToday) Colors.Primary.copy(alpha = 0.55f) else Colors.Border,
                            shape = RoundedCornerShape(19.dp)
                        )
                        .clickable { onOpenEntry(date) }
                        .padding(vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = RussianDates.weekdaysShort[date.dayOfWeek.value - 1].take(1),
                        color = if (isToday) Colors.PrimaryBright else Colors.TextTertiary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = date.dayOfMonth.toString(),
                        color = if (isToday) Colors.TextPrimary else Colors.TextSecondary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    if (entry != null) {
                        MoodFace(mood = entry.mood, size = 19.dp)
                    } else {
                        Dot(
                            color = if (isToday) Colors.Primary.copy(alpha = 0.55f) else Colors.TextTertiary.copy(alpha = 0.35f),
                            size = 5.dp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MoodlyCard(
                modifier = Modifier.weight(1f),
                padding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (averageMood != null) {
                        MoodFaceBadge(mood = averageMood, size = 42.dp)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Colors.Primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("—", color = Colors.TextTertiary, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = average,
                            color = Colors.TextPrimary,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "среднее за месяц",
                            color = Colors.TextTertiary,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp
                        )
                    }
                }
            }
            MoodlyCard(
                modifier = Modifier.weight(1f),
                padding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Colors.Warning.copy(alpha = 0.13f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Whatshot,
                            contentDescription = null,
                            tint = Colors.Warning,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = streak.toString(),
                            color = Colors.TextPrimary,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (streak == 0) "начните серию" else RussianDates.pluralDays(streak) + " подряд",
                            color = Colors.TextTertiary,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        InsightCard(monthEntries)
        Spacer(Modifier.height(26.dp))

        SectionHeader(
            title = "Последние отметки",
            actionLabel = if (entries.isEmpty()) null else "Все",
            onAction = onOpenCalendar
        )
        Spacer(Modifier.height(12.dp))

        if (recent.isEmpty()) {
            MoodlyCard(modifier = Modifier.fillMaxWidth()) {
                EmptyState(
                    title = "Здесь появится история",
                    text = "Отметьте настроение сегодня — и начните замечать свои паттерны."
                )
            }
        } else {
            MoodlyCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(0.dp)
            ) {
                Column {
                    recent.forEachIndexed { index, entry ->
                        RecentEntryRow(
                            entry = entry,
                            time = entry.time.format(timeFormatter),
                            onClick = { onOpenEntry(entry.date) }
                        )
                        if (index != recent.lastIndex) {
                            HDivider(Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        ReminderFooter(
            enabled = reminderEnabled,
            hour = reminderHour,
            minute = reminderMinute,
            onClick = onOpenSettings
        )
    }
}

@Composable
private fun TodayHeroEmpty(onOpenCheckIn: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(198.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF30235F), Color(0xFF42318A), Color(0xFF2A2054))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(32.dp))
            .clickable(onClick = onOpenCheckIn)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0x33A99AFF),
                radius = size.width * 0.45f,
                center = Offset(size.width * 0.95f, size.height * 0.1f)
            )
            drawCircle(
                color = Color(0x22FF8FB1),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.8f, size.height * 1.0f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.padding(end = 108.dp)) {
                SmallTag(text = "ЕЖЕДНЕВНАЯ ОТМЕТКА", color = Color.White.copy(alpha = 0.72f))
                Spacer(Modifier.height(11.dp))
                Text(
                    text = "Как настроение?",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Минута на себя — и день станет понятнее.",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            PrimaryButton(
                text = "Отметить настроение",
                onClick = onOpenCheckIn,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 20.dp, end = 18.dp)
                .size(100.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = Color.White.copy(alpha = 0.06f), radius = size.width * 0.48f)
                drawCircle(color = Color.White.copy(alpha = 0.05f), radius = size.width * 0.34f)
            }
            MoodFace(mood = Mood.GREAT, size = 72.dp)
        }
    }
}

@Composable
private fun TodayHeroFilled(
    entry: MoodEntry,
    time: String,
    count: Int,
    onEdit: () -> Unit,
    onAdd: () -> Unit
) {
    val color = Colors.moodColor(entry.mood)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.linearGradient(
                    listOf(Colors.CardElevated, color.copy(alpha = 0.13f), Colors.Card)
                )
            )
            .border(1.dp, color.copy(alpha = 0.22f), RoundedCornerShape(32.dp))
            .clickable(onClick = onEdit)
            .padding(22.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MoodFaceBadge(mood = entry.mood, size = 64.dp)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Сегодня · $time",
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = entry.mood.title,
                        color = Colors.TextPrimary,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = entry.mood.description,
                        color = Colors.TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onEdit)
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Изменить",
                        color = Colors.TextPrimary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            if (entry.emotions.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    entry.emotions.take(3).forEach { emotion ->
                        SmallTag(text = emotion, color = color)
                    }
                }
            }
            if (entry.reasons.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Причина: " + entry.reasons.take(3).joinToString(", "),
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(14.dp))
            HDivider()
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$count ${RussianDates.pluralEntries(count)} сегодня",
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onAdd)
                        .padding(horizontal = 2.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Colors.PrimaryBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Добавить ещё",
                        color = Colors.PrimaryBright,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightCard(monthEntries: List<MoodEntry>) {
    val topReasons = Stats.topReasons(monthEntries)
    val topEmotions = Stats.topEmotions(monthEntries)
    val average = Stats.average(monthEntries)
    val text = when {
        monthEntries.isEmpty() ->
            "Первая отметка запустит личный анализ. В конце месяца здесь появится вывод о том, что чаще всего влияло на ваше настроение."
        average >= 4.2 ->
            "Месяц складывается тепло. Чаще всего вас поддерживали ${topReasons.take(2).joinToString(" и ") { it.first }.lowercase()}. Замечайте эти моменты — они действительно работают."
        average <= 2.7 ->
            "Было несколько сложных дней. Чаще всего на состояние влияли ${topReasons.take(2).joinToString(" и ") { it.first }.lowercase()}. Попробуйте выбрать один маленький шаг заботы о себе."
        else ->
            "Настроение довольно ровное. Самые частые эмоции — ${topEmotions.take(2).joinToString(" и ") { it.first }.lowercase()}. Продолжайте наблюдать: закономерности проявятся через несколько недель."
    }
    MoodlyCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Colors.Primary.copy(alpha = 0.09f),
        borderColor = Colors.Primary.copy(alpha = 0.18f)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Colors.Primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Colors.PrimaryBright,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Наблюдение",
                    color = Colors.PrimaryBright,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = text,
                    color = Colors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun RecentEntryRow(entry: MoodEntry, time: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MoodFaceBadge(mood = entry.mood, size = 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${RussianDates.relativeDay(entry.date)} · $time",
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = entry.emotions.take(3).joinToString(", ").ifBlank { "Без эмоций" },
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = entry.mood.shortTitle,
            color = Colors.moodColor(entry.mood),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Colors.TextTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ReminderFooter(enabled: Boolean, hour: Int, minute: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Dot(if (enabled) Colors.Mint else Colors.TextTertiary, size = 5.dp)
        Spacer(Modifier.width(7.dp))
        Text(
            text = if (enabled) {
                "Напоминание каждый день в ${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
            } else {
                "Напоминания выключены"
            },
            color = Colors.TextTertiary,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
