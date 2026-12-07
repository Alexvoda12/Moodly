package ru.moodly.wear.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import kotlinx.coroutines.delay
import ru.moodly.wear.WearViewModel
import ru.moodly.wear.data.Mood
import ru.moodly.wear.data.MoodEntry
import ru.moodly.wear.ui.components.MoodFace
import ru.moodly.wear.ui.theme.MoodlyWearTheme
import ru.moodly.wear.ui.theme.WearPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private sealed interface WearScreen {
    data object Home : WearScreen
    data object MoodPicker : WearScreen
    data object Emotions : WearScreen
    data object Reasons : WearScreen
    data object History : WearScreen
}

private val monthsShort = listOf(
    "янв", "фев", "мар", "апр", "мая", "июн",
    "июл", "авг", "сен", "окт", "ноя", "дек"
)

private fun shortDate(date: LocalDate): String =
    "${date.dayOfMonth} ${monthsShort[date.monthValue - 1]}"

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

@Composable
fun WearApp(viewModel: WearViewModel = viewModel()) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val phoneConnected by viewModel.phoneConnected.collectAsStateWithLifecycle()
    val lastSync by viewModel.lastSync.collectAsStateWithLifecycle()

    var screen by remember { mutableStateOf<WearScreen>(WearScreen.Home) }
    var draftMood by remember { mutableStateOf<Mood?>(null) }
    var selectedEmotions by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedReasons by remember { mutableStateOf<Set<String>>(emptySet()) }

    val todayEntry = entries.firstOrNull { it.date == LocalDate.now() }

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
                        phoneConnected = phoneConnected,
                        onCheckIn = {
                            draftMood = null
                            selectedEmotions = todayEntry?.emotions?.toSet() ?: emptySet()
                            selectedReasons = todayEntry?.reasons?.toSet() ?: emptySet()
                            screen = WearScreen.MoodPicker
                        },
                        onHistory = { screen = WearScreen.History },
                        onSync = { viewModel.syncNow() }
                    )

                    WearScreen.MoodPicker -> MoodPickerScreen(
                        onPick = { mood ->
                            draftMood = mood
                            screen = WearScreen.Emotions
                        }
                    )

                    WearScreen.Emotions -> EmotionScreen(
                        mood = draftMood ?: Mood.OKAY,
                        selected = selectedEmotions,
                        onToggle = { emotion ->
                            selectedEmotions = selectedEmotions.toggle(emotion)
                        },
                        onNext = { screen = WearScreen.Reasons }
                    )

                    WearScreen.Reasons -> ReasonsScreen(
                        mood = draftMood ?: Mood.OKAY,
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
    phoneConnected: Boolean,
    onCheckIn: () -> Unit,
    onHistory: () -> Unit,
    onSync: () -> Unit
) {
    val mood = today?.mood

    // A fixed column is deliberate here: the home screen must show the primary
    // action without scrolling, and a scaling list would push it off a 454px watch.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(44.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Сегодня · ${shortDate(LocalDate.now())}".uppercase(),
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextSecondary
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "История",
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onHistory)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                style = MaterialTheme.typography.caption3,
                color = WearPalette.TextSecondary
            )
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        if (phoneConnected) WearPalette.Mint else WearPalette.TextTertiary
                    )
                    .clickable(onClick = onSync)
            )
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
        Chip(
            label = {
                Text(
                    text = if (mood == null) "Отметить" else "Изменить",
                    fontWeight = FontWeight.Bold
                )
            },
            onClick = onCheckIn,
            modifier = Modifier.width(150.dp),
            colors = ChipDefaults.primaryChipColors()
        )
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

private val quickPositiveEmotions = listOf(
    "Радость", "Спокойствие", "Благодарность",
    "Уверенность", "Вдохновение", "Удовлетворение"
)

private val quickNegativeEmotions = listOf(
    "Тревога", "Усталость", "Раздражение",
    "Грусть", "Беспокойство", "Апатия"
)

private val quickReasons = listOf(
    "Сон", "Работа", "Семья", "Друзья", "Здоровье", "Упражнение",
    "Деньги", "Погода", "Отдых", "Хобби", "Будущее", "Всё сразу"
)

@Composable
private fun EmotionScreen(
    mood: Mood,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onNext: () -> Unit
) {
    val emotions = if (mood.score >= 4) {
        quickPositiveEmotions + quickNegativeEmotions
    } else {
        quickNegativeEmotions + quickPositiveEmotions
    }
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
    mood: Mood,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onSave: () -> Unit
) {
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
        quickReasons.forEach { reason ->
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
    val history = entries.sortedByDescending { it.date }.take(7)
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
                text = "Последние дни",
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
