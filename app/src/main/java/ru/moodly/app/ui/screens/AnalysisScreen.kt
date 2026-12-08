package ru.moodly.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.moodly.app.data.Mood
import ru.moodly.app.data.MoodEntry
import ru.moodly.app.data.RussianDates
import ru.moodly.app.data.Stats
import ru.moodly.app.ui.components.DistributionRow
import ru.moodly.app.ui.components.EmptyState
import ru.moodly.app.ui.components.MoodFaceBadge
import ru.moodly.app.ui.components.MoodlyCard
import ru.moodly.app.ui.components.ScreenHeader
import ru.moodly.app.ui.components.SecondaryButton
import ru.moodly.app.ui.components.SectionHeader
import ru.moodly.app.ui.components.SmallTag
import ru.moodly.app.ui.theme.Colors
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalysisScreen(entries: List<MoodEntry>) {
    var monthEpoch by rememberSaveable {
        mutableLongStateOf(YearMonth.now().atDay(1).toEpochDay())
    }
    val month = YearMonth.from(LocalDate.ofEpochDay(monthEpoch))
    val monthEntries = Stats.forMonth(entries, month)
    val previousMonth = month.minusMonths(1)
    val previousEntries = Stats.forMonth(entries, previousMonth)
    val avg = Stats.average(monthEntries)
    val prevAvg = Stats.average(previousEntries)
    val delta = if (previousEntries.isEmpty()) null else avg - prevAvg
    val averageMood = Stats.averageMood(monthEntries)
    val goodDays = monthEntries.filter { it.moodScore >= 4 }
    val difficultDays = monthEntries.filter { it.moodScore <= 2 }
    val topGoodReasons = Stats.topReasons(goodDays).take(4)
    val topGoodEmotions = Stats.topEmotions(goodDays).take(4)
    val topHardReasons = Stats.topReasons(difficultDays).take(4)
    val topHardEmotions = Stats.topEmotions(difficultDays).take(4)
    val bestDay = monthEntries.maxWithOrNull(
        compareBy<MoodEntry> { it.moodScore }.thenBy { it.date }.thenBy { it.time }
    )
    val worstDay = monthEntries.minWithOrNull(
        compareBy<MoodEntry> { it.moodScore }.thenBy { it.date }.thenBy { it.time }
    )
    val isCurrentMonth = month == YearMonth.now()
    val monthName = RussianDates.monthsGenitive[month.monthValue - 1]
    val context = LocalContext.current

    val summary = buildString {
        append("В $monthName вы сделали ${monthEntries.size} ${RussianDates.pluralEntries(monthEntries.size)}. ")
        if (averageMood != null) {
            append("Средний балл — ${Stats.averageText(monthEntries).replace('.', ',')} из 5, это «${averageMood.title.lowercase()}». ")
        }
        if (topGoodReasons.isNotEmpty()) {
            append("В хорошие дни вас чаще всего поддерживали ")
            append(topGoodReasons.take(2).joinToString(" и ") { it.first.lowercase() })
            append(". ")
        }
        if (topHardReasons.isNotEmpty()) {
            append("В сложные дни чаще всего влияли ")
            append(topHardReasons.take(2).joinToString(" и ") { it.first.lowercase() })
            append(". ")
        } else if (monthEntries.isNotEmpty()) {
            append("Сложных дней почти не было — сохраняйте то, что помогает держаться на плаву. ")
        }
        if (bestDay != null) {
            append("Самый светлый момент — ${RussianDates.dayMonth(bestDay.date)} в ${shortTime(bestDay)}.")
        }
    }

    val insight = when {
        monthEntries.isEmpty() ->
            "Добавьте несколько отметок, и здесь появятся закономерности: какие эмоции преобладают, что радует и что забирает силы."
        averageMood == null -> ""
        avg >= 4.2 && topGoodReasons.isNotEmpty() ->
            "Месяц получился тёплым. Чаще всего хорошее настроение было связано с ${topGoodReasons.take(2).joinToString(" и ") { it.first.lowercase() }}. Это ваши ресурсы — их стоит замечать и беречь."
        avg <= 2.7 && topHardReasons.isNotEmpty() ->
            "Было заметно больше трудных дней. Чаще всего состояние ухудшали ${topHardReasons.take(2).joinToString(" и ") { it.first.lowercase() }}. Попробуйте выбрать один маленький шаг, чтобы снизить нагрузку."
        else ->
            "Настроение месяца довольно ровное. В хорошие дни вас поддерживали ${topGoodReasons.take(2).joinToString(" и ") { it.first.lowercase() }}. В трудные — чаще всего давили ${topHardReasons.take(2).joinToString(" и ") { it.first.lowercase() }}."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 28.dp)
    ) {
        ScreenHeader(
            eyebrow = "итоги и закономерности",
            title = "Анализ"
        )
        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnalysisMonthArrow(
                icon = Icons.Rounded.ChevronLeft,
                enabled = true,
                onClick = { monthEpoch = month.minusMonths(1).atDay(1).toEpochDay() }
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = RussianDates.monthTitle(month),
                    color = Colors.TextPrimary,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = if (isCurrentMonth) "предварительный анализ" else "итог месяца",
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            AnalysisMonthArrow(
                icon = Icons.Rounded.ChevronRight,
                enabled = month < YearMonth.now(),
                onClick = { monthEpoch = month.plusMonths(1).atDay(1).toEpochDay() }
            )
        }

        Spacer(Modifier.height(18.dp))
        AverageHero(
            month = month,
            averageMood = averageMood,
            averageText = Stats.averageText(monthEntries).replace('.', ','),
            count = monthEntries.size,
            delta = delta,
            hasPrevious = previousEntries.isNotEmpty(),
            isCurrent = isCurrentMonth
        )

        if (monthEntries.isEmpty()) {
            Spacer(Modifier.height(20.dp))
            MoodlyCard(modifier = Modifier.fillMaxWidth()) {
                EmptyState(
                    title = "Пока пусто",
                    text = "Когда появятся отметки, здесь будет анализ настроения, эмоций и причин."
                )
            }
            return@Column
        }

        Spacer(Modifier.height(16.dp))
        InsightCard(insight = insight, isCurrent = isCurrentMonth)

        Spacer(Modifier.height(26.dp))
        SectionHeader(title = "Распределение настроений")
        Spacer(Modifier.height(12.dp))
        MoodlyCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Mood.entries.forEach { mood ->
                    val count = monthEntries.count { it.moodScore == mood.score }
                    DistributionRow(
                        label = mood.title,
                        count = count,
                        total = monthEntries.size,
                        color = Colors.moodColor(mood)
                    )
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        SectionHeader(title = "Что влияло на настроение")
        Spacer(Modifier.height(12.dp))
        ImpactCard(
            title = "В хорошие моменты",
            subtitle = if (goodDays.isEmpty()) "Пока не было отметок выше «хорошо»" else "Больше всего радовали",
            reasons = topGoodReasons,
            emotions = topGoodEmotions,
            color = Colors.moodGood,
            icon = Icons.Rounded.WbSunny
        )
        Spacer(Modifier.height(10.dp))
        ImpactCard(
            title = "В сложные моменты",
            subtitle = if (difficultDays.isEmpty()) "Сложных отметок почти не было — отличный результат" else "Чаще всего тревожило",
            reasons = topHardReasons,
            emotions = topHardEmotions,
            color = Colors.moodBad,
            icon = Icons.Rounded.Cloud
        )

        if (bestDay != null && worstDay != null) {
            Spacer(Modifier.height(26.dp))
            SectionHeader(title = "Моменты месяца")
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExtremeDayCard(
                    modifier = Modifier.weight(1f),
                    label = "Самый светлый",
                    entry = bestDay,
                    accent = Colors.Mint
                )
                ExtremeDayCard(
                    modifier = Modifier.weight(1f),
                    label = "Самый трудный",
                    entry = worstDay,
                    accent = Colors.moodBad
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        SectionHeader(title = if (isCurrentMonth) "Промежуточный итог" else "Итог месяца")
        Spacer(Modifier.height(12.dp))
        MoodlyCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = Colors.CardElevated,
            borderColor = Colors.Primary.copy(alpha = 0.18f)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isCurrentMonth) "Отчёт обновляется до конца месяца" else "Ваш месяц в одном абзаце",
                        color = Colors.PrimaryBright,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = summary,
                    color = Colors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 23.sp
                )
                if (bestDay != null && worstDay != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Самый трудный момент — ${RussianDates.dayMonth(worstDay.date)} " +
                            "в ${shortTime(worstDay)}. Это нормально: одна отметка не определяет месяц.",
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(18.dp))
                SecondaryButton(
                    text = "Поделиться отчётом",
                    onClick = {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Мой $monthName в Moodly\n\n$summary\n\nСреднее настроение: " +
                                    "${Stats.averageText(monthEntries).replace('.', ',')} из 5."
                            )
                        }
                        context.startActivity(Intent.createChooser(share, "Поделиться отчётом"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Share
                )
            }
        }
    }
}

@Composable
private fun AverageHero(
    month: YearMonth,
    averageMood: Mood?,
    averageText: String,
    count: Int,
    delta: Float?,
    hasPrevious: Boolean,
    isCurrent: Boolean
) {
    val moodColor = averageMood?.let { Colors.moodColor(it) } ?: Colors.Primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF2B2156), Color(0xFF3B2B73), Color(0xFF241C46))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(30.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = moodColor.copy(alpha = 0.13f),
                radius = size.width * 0.5f,
                center = Offset(size.width * 0.1f, size.height * 0.1f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.03f),
                radius = size.width * 0.35f,
                center = Offset(size.width * 0.9f, size.height * 0.9f)
            )
        }
        Row(
            modifier = Modifier.padding(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AverageRing(
                average = averageMood,
                text = averageText,
                color = moodColor
            )
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = RussianDates.monthsNominative[month.monthValue - 1],
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.8.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = averageMood?.title ?: "Нет данных",
                    color = Colors.TextPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$count ${RussianDates.pluralEntries(count)}",
                    color = Colors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(8.dp))
                when {
                    !hasPrevious -> SmallTag(
                        text = if (isCurrent) "первый месяц наблюдений" else "нет прошлого месяца",
                        color = Colors.PrimaryBright
                    )
                    delta != null && delta >= 0.05f -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = Colors.Mint,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "+${formatDelta(delta)} к прошлому месяцу",
                            color = Colors.Mint,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    delta != null && delta <= -0.05f -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.TrendingDown,
                            contentDescription = null,
                            tint = Colors.moodBad,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${formatDelta(delta)} к прошлому месяцу",
                            color = Colors.moodBad,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    else -> SmallTag(
                        text = "на уровне прошлого месяца",
                        color = Colors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AverageRing(average: Mood?, text: String, color: Color) {
    Box(
        modifier = Modifier.size(102.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            drawArc(
                color = Color.White.copy(alpha = 0.1f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            val sweep = ((average?.score ?: 0) / 5f) * 360f
            if (sweep > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (average == null) "—" else text,
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "из 5",
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun InsightCard(insight: String, isCurrent: Boolean) {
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
                    .background(Colors.Primary.copy(alpha = 0.17f)),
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
                    text = if (isCurrent) "Главное сейчас" else "Главное за месяц",
                    color = Colors.PrimaryBright,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = insight,
                    color = Colors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImpactCard(
    title: String,
    subtitle: String,
    reasons: List<Pair<String, Int>>,
    emotions: List<Pair<String, Int>>,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    MoodlyCard(
        modifier = Modifier.fillMaxWidth(),
        padding = PaddingValues(18.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text(
                        text = title,
                        color = Colors.TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (reasons.isNotEmpty()) {
                Spacer(Modifier.height(15.dp))
                Text(
                    text = "ПРИЧИНЫ",
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(7.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    reasons.forEach { (name, count) ->
                        SmallTag(text = "$name · $count", color = color)
                    }
                }
            }
            if (emotions.isNotEmpty()) {
                Spacer(Modifier.height(13.dp))
                Text(
                    text = "ЭМОЦИИ",
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(7.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    emotions.forEach { (name, count) ->
                        SmallTag(text = "$name · $count", color = Colors.PrimaryBright)
                    }
                }
            }
            if (reasons.isEmpty() && emotions.isEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Пока недостаточно отметок для этой категории.",
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ExtremeDayCard(
    modifier: Modifier,
    label: String,
    entry: MoodEntry,
    accent: Color
) {
    MoodlyCard(
        modifier = modifier,
        padding = PaddingValues(15.dp)
    ) {
        Column {
            Text(
                text = label,
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MoodFaceBadge(mood = entry.mood, size = 44.dp)
                Spacer(Modifier.width(9.dp))
                Column {
                    Text(
                        text = "${RussianDates.dayMonth(entry.date)} · ${shortTime(entry)}",
                        color = Colors.TextPrimary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = entry.mood.shortTitle,
                        color = accent,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            }
            if (entry.emotions.isNotEmpty()) {
                Spacer(Modifier.height(9.dp))
                Text(
                    text = entry.emotions.take(2).joinToString(", "),
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AnalysisMonthArrow(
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

private fun formatDelta(delta: Float): String {
    return String.format(Locale.getDefault(), "%.1f", kotlin.math.abs(delta)).replace('.', ',')
}

private fun shortTime(entry: MoodEntry): String =
    String.format(Locale.getDefault(), "%02d:%02d", entry.time.hour, entry.time.minute)
