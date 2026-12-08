package ru.moodly.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.moodly.app.data.Emotions
import ru.moodly.app.data.Mood
import ru.moodly.app.data.MoodEntry
import ru.moodly.app.data.Reasons
import ru.moodly.app.data.RussianDates
import ru.moodly.app.data.Stats
import ru.moodly.app.ui.components.HDivider
import ru.moodly.app.ui.components.MoodChip
import ru.moodly.app.ui.components.MoodFace
import ru.moodly.app.ui.components.MoodlyCard
import ru.moodly.app.ui.components.PrimaryButton
import ru.moodly.app.ui.components.SmallTag
import ru.moodly.app.ui.theme.Colors
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckInScreen(
    date: LocalDate,
    existing: MoodEntry?,
    entries: List<MoodEntry>,
    draftKey: Long,
    onClose: () -> Unit,
    onSave: (Int, List<String>, List<String>, String) -> Unit
) {
    val orderedEmotions = remember(entries) {
        Stats.orderByFrequency(Emotions.all, entries) { it.emotions }
    }
    val orderedReasons = remember(entries) {
        Stats.orderByFrequency(Reasons.all, entries) { it.reasons }
    }
    val stateKey = existing?.let { "edit-${it.id}-$draftKey" } ?: "new-$draftKey"
    var step by rememberSaveable(stateKey) { mutableIntStateOf(0) }
    var moodScore by rememberSaveable(stateKey) { mutableIntStateOf(existing?.moodScore ?: 0) }
    val selectedEmotions = remember(stateKey) {
        mutableStateListOf<String>().apply { addAll(existing?.emotions.orEmpty()) }
    }
    val selectedReasons = remember(stateKey) {
        mutableStateListOf<String>().apply { addAll(existing?.reasons.orEmpty()) }
    }
    var note by rememberSaveable(stateKey) { mutableStateOf(existing?.note.orEmpty()) }
    var showInfo by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()

    val canContinue = when (step) {
        0 -> moodScore != 0
        1 -> selectedEmotions.isNotEmpty()
        else -> selectedReasons.isNotEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Colors.Border, CircleShape)
                    .clickable {
                        if (step > 0) step-- else onClose()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.ArrowBack,
                    contentDescription = "Назад",
                    tint = Colors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Отметки настроения",
                    color = Colors.TextPrimary,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = if (existing == null) "Новая запись" else "Редактирование",
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Colors.Border, CircleShape)
                    .clickable { showInfo = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Info,
                    contentDescription = "Информация",
                    tint = Colors.TextSecondary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Шаг ${step + 1} из 3",
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.weight(1f)
            )
            SmallTag(
                text = RussianDates.relativeDay(date) + " · " + RussianDates.dayMonth(date),
                color = Colors.PrimaryBright
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                index < step -> Colors.Primary
                                index == step -> Colors.Primary.copy(alpha = 0.65f)
                                else -> Colors.Track
                            }
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp)
        ) {
            when (step) {
                0 -> MoodStep(
                    selected = moodScore,
                    onSelect = { moodScore = it }
                )
                1 -> EmotionStep(
                    options = orderedEmotions,
                    selected = selectedEmotions,
                    onToggle = { emotion ->
                        if (emotion in selectedEmotions) selectedEmotions.remove(emotion)
                        else selectedEmotions.add(emotion)
                    }
                )
                else -> ReasonStep(
                    options = orderedReasons,
                    selected = selectedReasons,
                    onToggle = { reason ->
                        if (reason in selectedReasons) selectedReasons.remove(reason)
                        else selectedReasons.add(reason)
                    },
                    note = note,
                    onNoteChange = {
                        if (it.length <= 500) note = it
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
            val definition = when (step) {
                0 -> "Настроение — это общее долговременное психическое состояние. Оно отличается от эмоции и может держаться часами или днями."
                1 -> "Эмоция — это кратковременная реакция, например радость, гнев или грусть, на событие или значимый опыт. Можно выбрать несколько."
                else -> "Причина помогает заметить, что именно влияет на ваше состояние. Со временем Moodly покажет повторяющиеся закономерности."
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(56.dp)
                        .clip(CircleShape)
                        .background(Colors.Primary.copy(alpha = 0.45f))
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = definition,
                    color = Colors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xE60A0918))
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .navigationBarsPadding()
        ) {
            PrimaryButton(
                text = if (step == 2) "Сохранить" else "Следующая",
                onClick = {
                    if (step < 2) {
                        step++
                    } else {
                        onSave(
                            moodScore,
                            selectedEmotions.toList(),
                            selectedReasons.toList(),
                            note
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canContinue
            )
        }
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            containerColor = Colors.CardElevated,
            titleContentColor = Colors.TextPrimary,
            textContentColor = Colors.TextSecondary,
            title = { Text("Как это работает?") },
            text = {
                Text(
                    "Отмечайте настроение, эмоции и возможные причины столько раз в день, " +
                        "сколько нужно: утром, днём или вечером. Каждая отметка сохраняется отдельно " +
                        "со своим временем. В календаре и анализе Moodly соберёт историю, покажет " +
                        "график и поможет заметить, что чаще всего влияет на ваше состояние. " +
                        "Это не медицинский инструмент."
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) {
                    Text("Понятно", color = Colors.PrimaryBright)
                }
            }
        )
    }
}

@Composable
private fun MoodStep(selected: Int, onSelect: (Int) -> Unit) {
    MoodlyCard(
        modifier = Modifier.fillMaxWidth(),
        padding = androidx.compose.foundation.layout.PaddingValues(20.dp)
    ) {
        Column {
            Text(
                text = "Как самочувствие?",
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Выберите состояние, которое ближе всего прямо сейчас.",
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(10.dp))
            Mood.entries.forEachIndexed { index, mood ->
                MoodOptionRow(
                    mood = mood,
                    selected = selected == mood.score,
                    onClick = { onSelect(mood.score) }
                )
                if (index != Mood.entries.lastIndex) {
                    HDivider(Modifier.padding(start = 36.dp))
                }
            }
        }
    }
}

@Composable
private fun MoodOptionRow(mood: Mood, selected: Boolean, onClick: () -> Unit) {
    val color = Colors.moodColor(mood)
    val background by animateColorAsState(
        targetValue = if (selected) color.copy(alpha = 0.08f) else Color.Transparent,
        label = "moodRow"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) Colors.Primary else Color.Transparent)
                .border(
                    width = if (selected) 0.dp else 1.5.dp,
                    color = if (selected) Colors.Primary else Colors.TextTertiary,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        MoodFace(mood = mood, size = 48.dp)
        Spacer(Modifier.width(14.dp))
        Text(
            text = mood.title,
            color = Colors.TextPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmotionStep(
    options: List<String>,
    selected: List<String>,
    onToggle: (String) -> Unit
) {
    MoodlyCard(
        modifier = Modifier.fillMaxWidth(),
        padding = androidx.compose.foundation.layout.PaddingValues(20.dp)
    ) {
        Column {
            Text(
                text = "Какие эмоции лучше всего описывают ваше самочувствие?",
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Можно выбрать несколько — доверьтесь первому импульсу.",
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(18.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                options.forEach { emotion ->
                    MoodChip(
                        text = emotion,
                        selected = emotion in selected,
                        onClick = { onToggle(emotion) }
                    )
                }
            }
            if (selected.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Выбрано: ${selected.size}",
                    color = Colors.PrimaryBright,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReasonStep(
    options: List<String>,
    selected: List<String>,
    onToggle: (String) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit
) {
    MoodlyCard(
        modifier = Modifier.fillMaxWidth(),
        padding = androidx.compose.foundation.layout.PaddingValues(20.dp)
    ) {
        Column {
            Text(
                text = "Из-за чего вы себя так чувствуете?",
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Выберите всё, что имеет значение. Можно несколько вариантов.",
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                options.forEach { reason ->
                    MoodChip(
                        text = reason,
                        selected = reason in selected,
                        onClick = { onToggle(reason) }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            HDivider()
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Хотите что-то добавить?",
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp),
                placeholder = {
                    Text(
                        text = "Опишите ситуацию или ощущение…",
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                shape = RoundedCornerShape(20.dp),
                textStyle = MaterialTheme.typography.bodyMedium,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Colors.CardSoft,
                    unfocusedContainerColor = Colors.CardSoft,
                    focusedBorderColor = Colors.Primary,
                    unfocusedBorderColor = Colors.Border,
                    focusedTextColor = Colors.TextPrimary,
                    unfocusedTextColor = Colors.TextPrimary,
                    cursorColor = Colors.PrimaryBright
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${note.length}/500",
                modifier = Modifier.fillMaxWidth(),
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.End
            )
        }
    }
}
