package ru.moodly.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.moodly.app.data.MoodEntry
import ru.moodly.app.data.RussianDates
import ru.moodly.app.data.Stats
import ru.moodly.app.ui.components.Dot
import ru.moodly.app.ui.components.EmptyState
import ru.moodly.app.ui.components.HDivider
import ru.moodly.app.ui.components.MoodFace
import ru.moodly.app.ui.components.MoodFaceBadge
import ru.moodly.app.ui.components.MoodLineChart
import ru.moodly.app.ui.components.MoodlyCard
import ru.moodly.app.ui.components.PrimaryButton
import ru.moodly.app.ui.components.ScreenHeader
import ru.moodly.app.ui.components.SecondaryButton
import ru.moodly.app.ui.components.SectionHeader
import ru.moodly.app.ui.components.SmallTag
import ru.moodly.app.ui.theme.Colors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    entries: List<MoodEntry>,
    month: YearMonth,
    selectedDate: LocalDate,
    onMonthChange: (YearMonth) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onAddForDate: (LocalDate) -> Unit,
    onEdit: (LocalDate) -> Unit,
    onDelete: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val monthEntries = Stats.forMonth(entries, month)
    val selectedEntry = entries.firstOrNull { it.date == selectedDate }
    val average = Stats.averageText(monthEntries).replace('.', ',')
    val streak = Stats.currentStreak(entries, today)
    var showDeleteDialog by remember { mutableStateOf(false) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 28.dp)
    ) {
        ScreenHeader(
            eyebrow = "ваша история",
            title = "Календарь"
        )
        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MonthArrow(
                icon = Icons.Rounded.ChevronLeft,
                enabled = true,
                onClick = { onMonthChange(month.minusMonths(1)) }
            )
            Text(
                text = RussianDates.monthTitle(month),
                modifier = Modifier.weight(1f),
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            MonthArrow(
                icon = Icons.Rounded.ChevronRight,
                enabled = month < YearMonth.now(),
                onClick = { onMonthChange(month.plusMonths(1)) }
            )
        }
        if (month != YearMonth.now()) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Colors.Primary.copy(alpha = 0.13f))
                        .clickable {
                            onMonthChange(YearMonth.now())
                            onSelectDate(today)
                        }
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "Вернуться к сегодня",
                        color = Colors.PrimaryBright,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        MoodlyCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatColumn(
                    value = average,
                    label = "среднее",
                    modifier = Modifier.weight(1f)
                )
                VerticalRule()
                StatColumn(
                    value = monthEntries.size.toString(),
                    label = RussianDates.pluralEntries(monthEntries.size),
                    modifier = Modifier.weight(1f)
                )
                VerticalRule()
                StatColumn(
                    value = streak.toString(),
                    label = "дней подряд",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        MoodlyCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(14.dp)
        ) {
            Column {
                Row(modifier = Modifier.fillMaxWidth()) {
                    RussianDates.weekdaysShort.forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            color = Colors.TextTertiary,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(9.dp))
                CalendarGrid(
                    month = month,
                    entries = entries,
                    selectedDate = selectedDate,
                    today = today,
                    onSelectDate = onSelectDate
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        SelectedDayCard(
            date = selectedDate,
            entry = selectedEntry,
            today = today,
            time = selectedEntry?.time?.format(timeFormatter),
            onAdd = { onAddForDate(selectedDate) },
            onEdit = { onEdit(selectedDate) },
            onDelete = { showDeleteDialog = true }
        )

        Spacer(Modifier.height(26.dp))
        SectionHeader(
            title = "График настроения",
            actionLabel = if (monthEntries.isEmpty()) null else "среднее $average",
            onAction = null
        )
        Spacer(Modifier.height(12.dp))
        MoodlyCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(16.dp)
        ) {
            Column {
                MoodLineChart(entries = entries, month = month)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Dot(Colors.Mint, size = 5.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "пунктир — среднее за месяц",
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "1 — тяжело · 5 — отлично",
                    modifier = Modifier.fillMaxWidth(),
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.End
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Colors.CardElevated,
            titleContentColor = Colors.TextPrimary,
            textContentColor = Colors.TextSecondary,
            title = { Text("Удалить отметку?") },
            text = {
                Text(
                    "Запись за ${RussianDates.dayMonth(selectedDate)} будет удалена. " +
                        "Это действие нельзя отменить."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(selectedDate)
                        showDeleteDialog = false
                    }
                ) {
                    Text("Удалить", color = Colors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена", color = Colors.TextTertiary)
                }
            }
        )
    }
}

@Composable
private fun MonthArrow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Colors.Card)
            .border(1.dp, Colors.Border, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) Colors.TextPrimary else Colors.TextTertiary.copy(alpha = 0.4f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CalendarGrid(
    month: YearMonth,
    entries: List<MoodEntry>,
    selectedDate: LocalDate,
    today: LocalDate,
    onSelectDate: (LocalDate) -> Unit
) {
    val leading = RussianDates.leadingEmptyDays(month)
    val cells = mutableListOf<LocalDate?>()
    repeat(leading) { cells.add(null) }
    RussianDates.daysInMonth(month).forEach { cells.add(it) }
    while (cells.size % 7 != 0) cells.add(null)
    val rows = cells.chunked(7)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { date ->
                    if (date == null) {
                        Spacer(Modifier.weight(1f).height(58.dp))
                    } else {
                        val entry = entries.firstOrNull { it.date == date }
                        val isSelected = date == selectedDate
                        val isToday = date == today
                        val isFuture = date.isAfter(today)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    when {
                                        isSelected -> Colors.Primary.copy(alpha = 0.19f)
                                        entry != null -> Colors.moodColor(entry.mood).copy(alpha = 0.07f)
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        isSelected -> Colors.Primary.copy(alpha = 0.7f)
                                        isToday -> Colors.Primary.copy(alpha = 0.3f)
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(15.dp)
                                )
                                .clickable { onSelectDate(date) }
                                .padding(vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                color = when {
                                    isSelected -> Colors.TextPrimary
                                    isFuture -> Colors.TextTertiary.copy(alpha = 0.45f)
                                    else -> Colors.TextSecondary
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            Spacer(Modifier.height(5.dp))
                            if (entry != null) {
                                MoodFace(mood = entry.mood, size = 18.dp)
                            } else {
                                Dot(
                                    color = if (isToday) Colors.Primary.copy(alpha = 0.55f)
                                    else Color.Transparent,
                                    size = 4.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedDayCard(
    date: LocalDate,
    entry: MoodEntry?,
    today: LocalDate,
    time: String?,
    onAdd: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    MoodlyCard(
        modifier = Modifier.fillMaxWidth(),
        padding = PaddingValues(18.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = RussianDates.dayMonthWithWeekday(date),
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = RussianDates.relativeDay(date),
                        color = Colors.TextPrimary,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                if (entry != null) {
                    SmallTag(
                        text = entry.mood.shortTitle,
                        color = Colors.moodColor(entry.mood)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            if (entry == null) {
                EmptyState(
                    title = if (date.isAfter(today)) "Этот день ещё впереди" else "Нет отметки за этот день",
                    text = if (date.isAfter(today)) {
                        "Вернитесь сюда, когда день наступит."
                    } else {
                        "Можно добавить настроение задним числом — это займёт минуту."
                    }
                )
                if (!date.isAfter(today)) {
                    Spacer(Modifier.height(8.dp))
                    PrimaryButton(
                        text = "Добавить отметку",
                        onClick = onAdd,
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.Add
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MoodFaceBadge(mood = entry.mood, size = 68.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = entry.mood.title,
                            color = Colors.TextPrimary,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (time != null) {
                            Text(
                                text = "Отмечено в $time",
                                color = Colors.TextTertiary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                if (entry.emotions.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "ЭМОЦИИ",
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(7.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        entry.emotions.forEach {
                            SmallTag(
                                text = it,
                                color = Colors.moodColor(entry.mood)
                            )
                        }
                    }
                }
                if (entry.reasons.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "ПРИЧИНЫ",
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(7.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        entry.reasons.forEach {
                            SmallTag(text = it, color = Colors.PrimaryBright)
                        }
                    }
                }
                if (entry.note.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Colors.CardSoft)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "«${entry.note}»",
                            color = Colors.TextSecondary,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                HDivider()
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton(
                        text = "Изменить",
                        onClick = onEdit,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Edit
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Colors.Danger.copy(alpha = 0.09f))
                            .border(1.dp, Colors.Danger.copy(alpha = 0.15f), CircleShape)
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Удалить",
                            tint = Colors.Danger,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatColumn(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = Colors.TextPrimary,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = Colors.TextTertiary,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun VerticalRule() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(Colors.Divider)
    )
}
