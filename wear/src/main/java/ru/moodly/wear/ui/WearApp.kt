package ru.moodly.wear.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.ToggleChip
import androidx.wear.compose.material.ToggleChipDefaults
import kotlinx.coroutines.delay
import ru.moodly.wear.R
import ru.moodly.wear.WearViewModel
import ru.moodly.wear.data.Emotions
import ru.moodly.wear.data.Mood
import ru.moodly.wear.data.MoodEntry
import ru.moodly.wear.data.Reasons
import ru.moodly.wear.data.WearSettings
import ru.moodly.wear.notifications.WearReminderScheduler
import ru.moodly.wear.ui.components.MoodFace
import ru.moodly.wear.ui.theme.MoodlyWearTheme
import ru.moodly.wear.ui.theme.WearPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.math.roundToInt

private sealed interface WearScreen {
    data object Home : WearScreen
    data object MoodPicker : WearScreen
    data object Emotions : WearScreen
    data object Reasons : WearScreen
    data object History : WearScreen
    data object Stats : WearScreen
    data object Settings : WearScreen
    data object ReminderTime : WearScreen
}

private val monthsShort = listOf(
    "янв", "фев", "мар", "апр", "мая", "июн",
    "июл", "авг", "сен", "окт", "ноя", "дек"
)

private fun shortDate(date: LocalDate): String =
    "${date.dayOfMonth} ${monthsShort[date.monthValue - 1]}"

private val weekdayShort = listOf("П", "В", "С", "Ч", "П", "С", "В")

private fun historyDate(date: LocalDate): String = when (date) {
    LocalDate.now() -> "Сегодня"
    LocalDate.now().minusDays(1) -> "Вчера"
    else -> shortDate(date)
}

private fun syncLabel(connected: Boolean, lastSync: Long): String = when {
    connected -> "Телефон рядом"
    lastSync > 0L -> "Синхронизировано"
    else -> "Синхронизировать"
}

private fun lastSyncLabel(lastSync: Long): String {
    if (lastSync <= 0L) return "Ещё не синхронизировано"
    val time = Instant.ofEpochMilli(lastSync).atZone(ZoneId.systemDefault()).toLocalTime()
    val hh = time.hour.toString().padStart(2, '0')
    val mm = time.minute.toString().padStart(2, '0')
    return "Обновлено в $hh:$mm"
}

private fun pluralEntries(count: Int): String {
    val n = count % 100
    if (n in 11..14) return "отметок"
    return when (n % 10) {
        1 -> "отметка"
        2, 3, 4 -> "отметки"
        else -> "отметок"
    }
}

@Composable
fun WearApp(
    viewModel: WearViewModel = viewModel(),
    openCheckIn: Boolean = false,
    onOpenCheckInConsumed: () -> Unit = {}
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val phoneConnected by viewModel.phoneConnected.collectAsStateWithLifecycle()
    val lastSync by viewModel.lastSync.collectAsStateWithLifecycle()

    var screen by remember { mutableStateOf<WearScreen>(WearScreen.Home) }
    var draftMood by remember { mutableStateOf<Mood?>(null) }
    var selectedEmotions by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedReasons by remember { mutableStateOf<Set<String>>(emptySet()) }

    val todayEntries = entries
        .filter { it.date == LocalDate.now() }
        .sortedWith(compareByDescending<MoodEntry> { it.time }.thenByDescending { it.createdAt })
    val todayEntry = todayEntries.firstOrNull()

    // A reminder notification opens the app with this flag so the user lands
    // directly on the first check-in step instead of the home screen.
    LaunchedEffect(openCheckIn) {
        if (openCheckIn) {
            draftMood = null
            selectedEmotions = emptySet()
            selectedReasons = emptySet()
            screen = WearScreen.MoodPicker
            onOpenCheckInConsumed()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshConnection()
        while (true) {
            delay(15_000)
            viewModel.refreshConnection()
        }
    }

    BackHandler(enabled = screen != WearScreen.Home) {
        screen = when (screen) {
            WearScreen.Emotions -> WearScreen.MoodPicker
            WearScreen.Reasons -> WearScreen.Emotions
            WearScreen.ReminderTime -> WearScreen.Settings
            else -> WearScreen.Home
        }
    }

    MoodlyWearTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WearPalette.Background)
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                timeText = { TimeText() }
            ) {
                when (screen) {
                    WearScreen.Home -> HomeScreen(
                        today = todayEntry,
                        todayCount = todayEntries.size,
                        onCheckIn = {
                            draftMood = null
                            selectedEmotions = emptySet()
                            selectedReasons = emptySet()
                            screen = WearScreen.MoodPicker
                        },
                        onHistory = { screen = WearScreen.History },
                        onStats = { screen = WearScreen.Stats },
                        onSettings = { screen = WearScreen.Settings }
                    )

                    WearScreen.MoodPicker -> MoodPickerScreen(
                        onPick = { mood ->
                            draftMood = mood
                            screen = WearScreen.Emotions
                        }
                    )

                    WearScreen.Emotions -> EmotionScreen(
                        entries = entries,
                        mood = draftMood ?: Mood.OKAY,
                        selected = selectedEmotions,
                        onToggle = { emotion ->
                            selectedEmotions = selectedEmotions.toggle(emotion)
                        },
                        onNext = { screen = WearScreen.Reasons }
                    )

                    WearScreen.Reasons -> ReasonsScreen(
                        entries = entries,
                        selected = selectedReasons,
                        onToggle = { reason ->
                            selectedReasons = selectedReasons.toggle(reason)
                        },
                        onSave = {
                            viewModel.saveEntry(
                                mood = draftMood ?: Mood.OKAY,
                                emotions = selectedEmotions.toList(),
                                reasons = selectedReasons.toList()
                            )
                            screen = WearScreen.Home
                            draftMood = null
                        }
                    )

                    WearScreen.History -> HistoryScreen(
                        entries = entries,
                        phoneConnected = phoneConnected,
                        lastSync = lastSync,
                        onSync = { viewModel.syncNow() }
                    )

                    WearScreen.Stats -> StatsScreen(entries = entries)

                    WearScreen.Settings -> SettingsScreen(
                        settings = settings,
                        lastSync = lastSync,
                        onToggleReminder = viewModel::setReminderEnabled,
                        onEditTime = { screen = WearScreen.ReminderTime },
                        onTestNotification = viewModel::showTestReminder,
                        onSync = { viewModel.syncNow() }
                    )

                    WearScreen.ReminderTime -> ReminderTimeScreen(
                        settings = settings,
                        onTimeChange = viewModel::setReminderTime,
                        onDone = { screen = WearScreen.Settings }
                    )
                }
            }
        }
    }
}

private fun Set<String>.toggle(value: String): Set<String> =
    if (value in this) this - value else this + value

@Composable
private fun HomeScreen(
    today: MoodEntry?,
    todayCount: Int,
    onCheckIn: () -> Unit,
    onHistory: () -> Unit,
    onStats: () -> Unit,
    onSettings: () -> Unit
) {
    val mood = today?.mood

    // A fixed column is deliberate here: the home screen must show the primary
    // action without scrolling, and a scaling list would push it off a 454px watch.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(22.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Статистика",
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onStats)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextSecondary
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "История",
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onHistory)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextSecondary
            )
            Spacer(modifier = Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onSettings),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_wear_settings),
                    contentDescription = "Настройки",
                    tint = WearPalette.TextSecondary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (mood != null) {
            MoodFace(mood = mood, size = 56.dp)
        } else {
            EmptyFace(size = 56.dp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = mood?.title ?: "Как ты?",
            style = MaterialTheme.typography.title2,
            fontWeight = FontWeight.Bold,
            color = WearPalette.TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (todayCount > 0) {
            Text(
                text = "$todayCount ${pluralEntries(todayCount)} сегодня",
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextTertiary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
        }
        CompactChip(
            label = {
                Text(
                    text = if (todayCount == 0) "Отметить" else "Добавить",
                    fontWeight = FontWeight.Bold
                )
            },
            onClick = onCheckIn,
            modifier = Modifier.width(150.dp),
            colors = ChipDefaults.primaryChipColors()
        )
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun EmptyFace(size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(WearPalette.Card),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "?",
            style = MaterialTheme.typography.display3,
            fontWeight = FontWeight.Bold,
            color = WearPalette.TextTertiary
        )
    }
}

@Composable
private fun SyncRow(
    label: String,
    connected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (connected) WearPalette.Mint else WearPalette.TextTertiary)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.caption2,
            color = if (connected) WearPalette.Mint else WearPalette.TextSecondary
        )
    }
}

@Composable
private fun MoodPickerScreen(onPick: (Mood) -> Unit) {
    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = rememberScalingLazyListState(),
        contentPadding = PaddingValues(
            start = 10.dp,
            end = 10.dp,
            top = 36.dp,
            bottom = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Как ты?",
                style = MaterialTheme.typography.title1,
                fontWeight = FontWeight.Bold,
                color = WearPalette.TextPrimary
            )
        }
        item {
            Text(
                text = "Выбери настроение",
                style = MaterialTheme.typography.caption2,
                color = WearPalette.TextSecondary
            )
        }
        Mood.entries.forEach { mood ->
            item {
                Chip(
                    label = { Text(mood.title) },
                    secondaryLabel = { Text(mood.description) },
                    icon = { MoodFace(mood = mood, size = 24.dp) },
                    onClick = { onPick(mood) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ChipDefaults.chipColors(
                        backgroundColor = WearPalette.moodColor(mood).copy(alpha = 0.22f),
                        contentColor = WearPalette.TextPrimary,
                        iconColor = Color.White,
                        secondaryContentColor = WearPalette.TextSecondary
                    )
                )
            }
        }
    }
}

private val negativeEmotionNames = setOf(
    "Грусть", "Злость", "Раздражение", "Беспокойство", "Испуг", "Отвращение",
    "Ревность", "Вина", "Смущение", "Разочарование", "Стресс", "Безысходность",
    "Одиночество", "Усталость", "Подавленность", "Тревога", "Апатия", "Скука"
)

private fun orderedEmotions(entries: List<MoodEntry>, mood: Mood): List<String> {
    val counts = entries.flatMap { it.emotions }.groupingBy { it }.eachCount()
    // With no history yet, keep the old mood-aware order as the tie-breaker.
    val preferred = if (mood.score >= 4) {
        Emotions.all
    } else {
        val negative = Emotions.all.filter { it in negativeEmotionNames }
        negative + Emotions.all.filter { it !in negativeEmotionNames }
    }
    return preferred.sortedWith(
        compareByDescending<String> { counts[it] ?: 0 }
            .thenBy { preferred.indexOf(it) }
    )
}

private fun orderedReasons(entries: List<MoodEntry>): List<String> {
    val counts = entries.flatMap { it.reasons }.groupingBy { it }.eachCount()
    return Reasons.all.sortedWith(
        compareByDescending<String> { counts[it] ?: 0 }
            .thenBy { Reasons.all.indexOf(it) }
    )
}

@Composable
private fun EmotionScreen(
    entries: List<MoodEntry>,
    mood: Mood,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onNext: () -> Unit
) {
    val emotions = remember(entries, mood) { orderedEmotions(entries, mood) }
    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = rememberScalingLazyListState(),
        contentPadding = PaddingValues(
            start = 10.dp,
            end = 10.dp,
            top = 36.dp,
            bottom = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Что чувствуешь?",
                style = MaterialTheme.typography.title2,
                fontWeight = FontWeight.Bold,
                color = WearPalette.TextPrimary
            )
        }
        item {
            Text(
                text = if (selected.isEmpty()) "Можно пропустить" else "Выбрано: ${selected.size}",
                style = MaterialTheme.typography.caption2,
                color = WearPalette.TextSecondary
            )
        }
        item {
            Chip(
                label = { Text("Далее", fontWeight = FontWeight.Bold) },
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
                colors = ChipDefaults.primaryChipColors()
            )
        }
        emotions.forEach { emotion ->
            item {
                Chip(
                    label = {
                        Text(
                            text = if (emotion in selected) "✓ $emotion" else emotion
                        )
                    },
                    onClick = { onToggle(emotion) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (emotion in selected) {
                        ChipDefaults.primaryChipColors()
                    } else {
                        ChipDefaults.secondaryChipColors()
                    }
                )
            }
        }
        item {
            Chip(
                label = { Text("Далее", fontWeight = FontWeight.Bold) },
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
                colors = ChipDefaults.primaryChipColors()
            )
        }
    }
}

@Composable
private fun ReasonsScreen(
    entries: List<MoodEntry>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onSave: () -> Unit
) {
    val reasons = remember(entries) { orderedReasons(entries) }
    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = rememberScalingLazyListState(),
        contentPadding = PaddingValues(
            start = 10.dp,
            end = 10.dp,
            top = 36.dp,
            bottom = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Что повлияло?",
                style = MaterialTheme.typography.title2,
                fontWeight = FontWeight.Bold,
                color = WearPalette.TextPrimary
            )
        }
        item {
            Text(
                text = if (selected.isEmpty()) "Можно пропустить" else "Выбрано: ${selected.size}",
                style = MaterialTheme.typography.caption2,
                color = WearPalette.TextSecondary
            )
        }
        item {
            Chip(
                label = { Text("Сохранить", fontWeight = FontWeight.Bold) },
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                colors = ChipDefaults.primaryChipColors()
            )
        }
        reasons.forEach { reason ->
            item {
                Chip(
                    label = {
                        Text(
                            text = if (reason in selected) "✓ $reason" else reason
                        )
                    },
                    onClick = { onToggle(reason) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (reason in selected) {
                        ChipDefaults.primaryChipColors()
                    } else {
                        ChipDefaults.secondaryChipColors()
                    }
                )
            }
        }
        item {
            Chip(
                label = { Text("Сохранить", fontWeight = FontWeight.Bold) },
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                colors = ChipDefaults.primaryChipColors()
            )
        }
    }
}

@Composable
private fun HistoryScreen(
    entries: List<MoodEntry>,
    phoneConnected: Boolean,
    lastSync: Long,
    onSync: () -> Unit
) {
    val history = entries
        .sortedWith(
            compareByDescending<MoodEntry> { it.date }
                .thenByDescending { it.time }
                .thenByDescending { it.createdAt }
        )
        .take(12)
    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = rememberScalingLazyListState(),
        contentPadding = PaddingValues(
            start = 10.dp,
            end = 10.dp,
            top = 36.dp,
            bottom = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Последние отметки",
                style = MaterialTheme.typography.title2,
                fontWeight = FontWeight.Bold,
                color = WearPalette.TextPrimary
            )
        }
        item {
            SyncRow(
                label = syncLabel(phoneConnected, lastSync),
                connected = phoneConnected,
                onClick = onSync
            )
        }
        if (history.isEmpty()) {
            item {
                Text(
                    text = "Пока нет записей",
                    style = MaterialTheme.typography.body2,
                    color = WearPalette.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            items(history.size) { index ->
                HistoryRow(history[index])
            }
        }
        item {
            Text(
                text = lastSyncLabel(lastSync),
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextTertiary
            )
        }
    }
}

@Composable
private fun HistoryRow(entry: MoodEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MoodFace(mood = entry.mood, size = 30.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = historyDate(entry.date),
                style = MaterialTheme.typography.body1,
                color = WearPalette.TextPrimary
            )
            Text(
                text = entry.mood.shortTitle,
                style = MaterialTheme.typography.caption2,
                color = WearPalette.TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = entry.time.toString().take(5),
            style = MaterialTheme.typography.caption2,
            color = WearPalette.TextTertiary
        )
    }
}

@Composable
private fun StatsScreen(entries: List<MoodEntry>) {
    val stats = remember(entries) { computeStats(entries) }

    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = rememberScalingLazyListState(),
        contentPadding = PaddingValues(
            start = 10.dp,
            end = 10.dp,
            top = 36.dp,
            bottom = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Статистика",
                style = MaterialTheme.typography.title2,
                fontWeight = FontWeight.Bold,
                color = WearPalette.TextPrimary
            )
        }
        item {
            MoodChartCard(
                days = stats.week,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (stats.total == 0) {
                    EmptyFace(size = 46.dp)
                } else {
                    MoodFace(
                        mood = Mood.fromScore(stats.average.roundToInt()),
                        size = 46.dp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = stats.averageLabel,
                        style = MaterialTheme.typography.title1,
                        fontWeight = FontWeight.ExtraBold,
                        color = WearPalette.TextPrimary
                    )
                    Text(
                        text = "среднее за месяц",
                        style = MaterialTheme.typography.caption2,
                        color = WearPalette.TextSecondary
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetricCard(
                    value = stats.streak.toString(),
                    label = "Дней подряд",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    value = stats.total.toString(),
                    label = "Отметок",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (stats.topEmotions.isNotEmpty()) {
            item {
                Text(
                    text = "Частые эмоции",
                    style = MaterialTheme.typography.caption2,
                    color = WearPalette.TextSecondary
                )
            }
            stats.topEmotions.forEachIndexed { index, (emotion, count) ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.caption3,
                            color = WearPalette.TextTertiary,
                            modifier = Modifier.width(14.dp)
                        )
                        Text(
                            text = emotion,
                            style = MaterialTheme.typography.body1,
                            color = WearPalette.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.caption2,
                            color = WearPalette.TextTertiary
                        )
                    }
                }
            }
        }
        if (stats.total == 0) {
            item {
                Text(
                    text = "Отметьте настроение, чтобы увидеть статистику",
                    style = MaterialTheme.typography.caption2,
                    color = WearPalette.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WearPalette.Card)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.title2,
            fontWeight = FontWeight.ExtraBold,
            color = WearPalette.TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.caption3,
            color = WearPalette.TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun MoodChartCard(days: List<DayStat>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(WearPalette.Card)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "График настроения",
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextSecondary
            )
            Text(
                text = "7 дней",
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextTertiary
            )
        }
        Spacer(Modifier.height(4.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            val chartWidth = size.width
            val chartHeight = size.height
            val stepX = chartWidth / days.size
            val topPad = 5.dp.toPx()
            val bottomPad = 2.dp.toPx()
            val bottomY = chartHeight - bottomPad
            val usable = chartHeight - topPad - bottomPad

            fun yFor(score: Float): Float =
                topPad + usable - (score - 1f) / 4f * usable

            listOf(1, 3, 5).forEach { score ->
                val y = yFor(score.toFloat())
                drawLine(
                    color = WearPalette.TextTertiary.copy(alpha = 0.18f),
                    start = Offset(0f, y),
                    end = Offset(chartWidth, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val points = days.mapIndexedNotNull { index, day ->
                day.score?.let { score ->
                    index to Offset(stepX * (index + 0.5f), yFor(score))
                }
            }

            var previous: Pair<Int, Offset>? = null
            for (point in points) {
                val prev = previous
                if (prev != null && point.first == prev.first + 1) {
                    val fill = Path().apply {
                        moveTo(prev.second.x, prev.second.y)
                        lineTo(point.second.x, point.second.y)
                        lineTo(point.second.x, bottomY)
                        lineTo(prev.second.x, bottomY)
                        close()
                    }
                    drawPath(fill, color = WearPalette.Primary.copy(alpha = 0.12f))
                    drawLine(
                        color = WearPalette.PrimaryBright,
                        start = prev.second,
                        end = point.second,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                previous = point
            }

            days.forEachIndexed { index, day ->
                val x = stepX * (index + 0.5f)
                val score = day.score
                if (score == null || day.mood == null) {
                    drawCircle(
                        color = WearPalette.TextTertiary.copy(alpha = 0.45f),
                        radius = 1.5.dp.toPx(),
                        center = Offset(x, bottomY)
                    )
                } else {
                    val y = yFor(score)
                    drawCircle(
                        color = WearPalette.CardElevated,
                        radius = 5.dp.toPx(),
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = WearPalette.moodColor(day.mood),
                        radius = 3.5.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { day ->
                Text(
                    text = day.label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.caption3,
                    color = if (day.isToday) WearPalette.Mint else WearPalette.TextTertiary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private data class DayStat(
    val label: String,
    val mood: Mood?,
    val score: Float?,
    val isToday: Boolean
)

private data class WearStats(
    val total: Int,
    val average: Double,
    val averageLabel: String,
    val streak: Int,
    val week: List<DayStat>,
    val topEmotions: List<Pair<String, Int>>
)

private fun computeStats(entries: List<MoodEntry>): WearStats {
    val today = LocalDate.now()
    val monthStart = today.minusDays(29)
    val monthEntries = entries.filter {
        !it.date.isBefore(monthStart) && !it.date.isAfter(today)
    }
    val average = if (monthEntries.isEmpty()) {
        0.0
    } else {
        monthEntries.map { it.moodScore }.average()
    }

    val week = (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        val dayEntries = entries.filter { it.date == date }
        val score = dayEntries
            .takeIf { it.isNotEmpty() }
            ?.map { it.moodScore }
            ?.average()
            ?.toFloat()
        val mood = score?.let { Mood.fromScore(it.roundToInt().coerceIn(1, 5)) }
        DayStat(
            label = weekdayShort[date.dayOfWeek.value - 1],
            mood = mood,
            score = score,
            isToday = date == today
        )
    }

    val dates = entries.map { it.date }.toSet()
    var cursor = if (today in dates) today else today.minusDays(1)
    var streak = 0
    while (cursor in dates) {
        streak += 1
        cursor = cursor.minusDays(1)
    }

    val topEmotions = monthEntries
        .flatMap { it.emotions }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(3)
        .map { it.key to it.value }

    return WearStats(
        total = monthEntries.size,
        average = average,
        averageLabel = if (monthEntries.isEmpty()) {
            "—"
        } else {
            String.format(Locale.US, "%.1f", average).replace('.', ',')
        },
        streak = streak,
        week = week,
        topEmotions = topEmotions
    )
}

@Composable
private fun SettingsScreen(
    settings: WearSettings,
    lastSync: Long,
    onToggleReminder: (Boolean) -> Unit,
    onEditTime: () -> Unit,
    onTestNotification: () -> Unit,
    onSync: () -> Unit
) {
    val context = LocalContext.current
    var notificationsGranted by remember {
        mutableStateOf(WearReminderScheduler.canPostNotifications(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsGranted = granted
    }
    val requestNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val hh = settings.reminderHour.toString().padStart(2, '0')
    val mm = settings.reminderMinute.toString().padStart(2, '0')

    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = rememberScalingLazyListState(),
        contentPadding = PaddingValues(
            start = 10.dp,
            end = 10.dp,
            top = 24.dp,
            bottom = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Настройки",
                style = MaterialTheme.typography.title2,
                fontWeight = FontWeight.Bold,
                color = WearPalette.TextPrimary
            )
        }
        item {
            ToggleChip(
                checked = settings.reminderEnabled,
                onCheckedChange = { enabled ->
                    onToggleReminder(enabled)
                    if (enabled && !notificationsGranted) requestNotifications()
                },
                label = { Text("Напоминание") },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.switchIcon(settings.reminderEnabled),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Chip(
                label = { Text("Время: $hh:$mm") },
                onClick = onEditTime,
                modifier = Modifier.fillMaxWidth(),
                colors = ChipDefaults.secondaryChipColors()
            )
        }
        if (!notificationsGranted) {
            item {
                Chip(
                    label = { Text("Разрешить уведомления") },
                    onClick = requestNotifications,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ChipDefaults.primaryChipColors()
                )
            }
        }
        item {
            Chip(
                label = { Text("Тест напоминания") },
                onClick = {
                    if (notificationsGranted) {
                        onTestNotification()
                    } else {
                        requestNotifications()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ChipDefaults.secondaryChipColors()
            )
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Синхронизация",
                style = MaterialTheme.typography.caption2,
                color = WearPalette.TextSecondary
            )
        }
        item {
            Text(
                text = lastSyncLabel(lastSync),
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextTertiary
            )
        }
        item {
            Chip(
                label = { Text("Синхронизировать") },
                onClick = onSync,
                modifier = Modifier.fillMaxWidth(),
                colors = ChipDefaults.secondaryChipColors()
            )
        }
        item {
            Text(
                text = "Moodly Wear",
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextTertiary
            )
        }
    }
}

@Composable
private fun ReminderTimeScreen(
    settings: WearSettings,
    onTimeChange: (Int, Int) -> Unit,
    onDone: () -> Unit
) {
    val hh = settings.reminderHour.toString().padStart(2, '0')
    val mm = settings.reminderMinute.toString().padStart(2, '0')

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Время напоминания",
            style = MaterialTheme.typography.caption2,
            color = WearPalette.TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$hh:$mm",
            style = MaterialTheme.typography.title1,
            fontWeight = FontWeight.ExtraBold,
            color = WearPalette.TextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                16.dp,
                Alignment.CenterHorizontally
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeStepper(
                label = "Часы",
                value = hh,
                onMinus = {
                    onTimeChange(
                        (settings.reminderHour + 23) % 24,
                        settings.reminderMinute
                    )
                },
                onPlus = {
                    onTimeChange(
                        (settings.reminderHour + 1) % 24,
                        settings.reminderMinute
                    )
                }
            )
            TimeStepper(
                label = "Минуты",
                value = mm,
                onMinus = {
                    onTimeChange(
                        settings.reminderHour,
                        (settings.reminderMinute + 55) % 60
                    )
                },
                onPlus = {
                    onTimeChange(
                        settings.reminderHour,
                        (settings.reminderMinute + 5) % 60
                    )
                }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        CompactChip(
            label = { Text("Готово", fontWeight = FontWeight.Bold) },
            onClick = onDone,
            modifier = Modifier.width(110.dp),
            colors = ChipDefaults.primaryChipColors()
        )
    }
}

@Composable
private fun TimeStepper(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.caption3,
            color = WearPalette.TextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepButton(label = "−", onClick = onMinus)
            Text(
                text = value,
                style = MaterialTheme.typography.title2,
                fontWeight = FontWeight.Bold,
                color = WearPalette.TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(30.dp)
            )
            StepButton(label = "+", onClick = onPlus)
        }
    }
}

@Composable
private fun StepButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(WearPalette.CardElevated)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.title2,
            fontWeight = FontWeight.Bold,
            color = WearPalette.TextPrimary
        )
    }
}
