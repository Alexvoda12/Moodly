package ru.moodly.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.moodly.app.data.Mood
import ru.moodly.app.data.MoodEntry
import ru.moodly.app.ui.theme.Colors
import java.time.YearMonth
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun MoodLineChart(
    entries: List<MoodEntry>,
    month: YearMonth,
    modifier: Modifier = Modifier
) {
    val monthEntries = entries
        .filter { YearMonth.from(it.date) == month }
        .sortedBy { it.date.dayOfMonth }
    // Several check-ins can share a day. The chart shows one point per day, using
    // the day's average mood, so a busy day does not turn into a vertical stack.
    val dailyAverages = monthEntries
        .groupBy { it.date.dayOfMonth }
        .toSortedMap()
        .map { (day, dayEntries) ->
            day to dayEntries.map { it.moodScore }.average().toFloat()
        }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .width(16.dp)
                    .height(162.dp)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                for (score in 5 downTo 1) {
                    Text(
                        text = score.toString(),
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            Box(modifier = Modifier.weight(1f).height(162.dp)) {
                if (dailyAverages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(162.dp)) {
                        EmptyState(
                            title = "Пока нет данных",
                            text = "Добавьте первую отметку, и здесь появится график."
                        )
                    }
                } else {
                    Canvas(modifier = Modifier.fillMaxWidth().height(162.dp)) {
                        val left = 4.dp.toPx()
                        val right = size.width - 4.dp.toPx()
                        val top = 8.dp.toPx()
                        val bottom = size.height - 8.dp.toPx()
                        val width = right - left
                        val height = bottom - top
                        val daysInMonth = max(month.lengthOfMonth(), 2)
                        fun x(day: Int): Float = left + (day - 1).toFloat() / (daysInMonth - 1) * width
                        fun y(score: Float): Float = bottom - (score - 1f) / 4f * height

                        for (score in 1..5) {
                            drawLine(
                                color = Colors.Divider,
                                start = Offset(left, y(score.toFloat())),
                                end = Offset(right, y(score.toFloat())),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        val points = dailyAverages.map { (day, average) ->
                            Offset(x(day), y(average))
                        }
                        if (points.size > 1) {
                            val fillPath = Path().apply {
                                moveTo(points.first().x, bottom)
                                lineTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    val prev = points[i - 1]
                                    val cur = points[i]
                                    val midX = (prev.x + cur.x) / 2f
                                    cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                                }
                                lineTo(points.last().x, bottom)
                                close()
                            }
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Colors.Primary.copy(alpha = 0.32f),
                                        Colors.Primary.copy(alpha = 0.01f)
                                    ),
                                    startY = top,
                                    endY = bottom
                                )
                            )

                            val line = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    val prev = points[i - 1]
                                    val cur = points[i]
                                    val midX = (prev.x + cur.x) / 2f
                                    cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                                }
                            }
                            drawPath(
                                path = line,
                                color = Colors.PrimaryBright,
                                style = Stroke(
                                    width = 2.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        val avg = monthEntries.sumOf { it.moodScore }.toFloat() / monthEntries.size
                        drawLine(
                            color = Colors.Mint.copy(alpha = 0.5f),
                            start = Offset(left, y(avg)),
                            end = Offset(right, y(avg)),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 7f))
                        )

                        points.forEachIndexed { index, point ->
                            val mood = Mood.fromScore(
                                dailyAverages[index].second.roundToInt().coerceIn(1, 5)
                            )
                            drawCircle(color = Colors.Background, radius = 5.8.dp.toPx(), center = point)
                            drawCircle(
                                color = Colors.moodColor(mood),
                                radius = 3.8.dp.toPx(),
                                center = point
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf(1, 7, 14, 21, month.lengthOfMonth()).forEach {
                Text(
                    text = it.toString(),
                    color = Colors.TextTertiary,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
fun DistributionRow(
    label: String,
    count: Int,
    total: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val fraction = if (total == 0) 0f else count.toFloat() / total
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                color = Colors.TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "$count",
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.labelMedium
            )
        }
        Spacer(Modifier.height(6.dp))
        Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
            drawRoundRect(
                color = Colors.Track,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f)
            )
            if (fraction > 0f) {
                drawRoundRect(
                    color = color,
                    size = androidx.compose.ui.geometry.Size(
                        width = size.width * fraction.coerceIn(0.04f, 1f),
                        height = size.height
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f)
                )
            }
        }
    }
}
