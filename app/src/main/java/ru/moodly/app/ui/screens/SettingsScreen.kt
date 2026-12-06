package ru.moodly.app.ui.screens

import android.app.AlarmManager
import android.app.TimePickerDialog
import android.content.Context
import android.os.Build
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ru.moodly.app.data.AppSettings
import ru.moodly.app.data.MoodEntry
import ru.moodly.app.data.RussianDates
import ru.moodly.app.ui.components.HDivider
import ru.moodly.app.ui.components.MoodlyCard
import ru.moodly.app.ui.components.ScreenHeader
import ru.moodly.app.ui.components.SecondaryButton
import ru.moodly.app.ui.components.SectionHeader
import ru.moodly.app.ui.theme.Colors

@Composable
fun SettingsScreen(
    entries: List<MoodEntry>,
    settings: AppSettings,
    onToggleReminder: (Boolean) -> Unit,
    onTimeChange: (Int, Int) -> Unit,
    onTestNotification: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onSeedDemo: () -> Unit,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationsEnabled by remember { mutableStateOf(checkNotifications(context)) }
    var exactAlarms by remember { mutableStateOf(checkExactAlarms(context)) }
    var showClearDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = checkNotifications(context)
                exactAlarms = checkExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 28.dp)
    ) {
        ScreenHeader(
            eyebrow = "под вас",
            title = "Настройки"
        )
        Spacer(Modifier.height(20.dp))

        MoodlyCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(20.dp),
            containerColor = Colors.CardElevated,
            borderColor = Colors.Primary.copy(alpha = 0.16f)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Colors.Primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = Colors.PrimaryBright,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ежедневное напоминание",
                            color = Colors.TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Мягкий вопрос о настроении",
                            color = Colors.TextTertiary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = settings.reminderEnabled,
                        onCheckedChange = onToggleReminder,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Colors.Primary,
                            uncheckedThumbColor = Colors.TextTertiary,
                            uncheckedTrackColor = Colors.Track,
                            uncheckedBorderColor = Colors.Border
                        )
                    )
                }
                Spacer(Modifier.height(18.dp))
                HDivider()
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Время",
                            color = Colors.TextTertiary,
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = timeText(settings),
                            color = if (settings.reminderEnabled) Colors.TextPrimary else Colors.TextTertiary,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (settings.reminderEnabled) "Каждый день" else "Напоминания выключены",
                            color = Colors.TextTertiary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Colors.Primary.copy(alpha = 0.14f))
                            .clickable {
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute -> onTimeChange(hour, minute) },
                                    settings.reminderHour,
                                    settings.reminderMinute,
                                    true
                                ).show()
                            }
                            .padding(horizontal = 16.dp, vertical = 11.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = Colors.PrimaryBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Изменить",
                                color = Colors.PrimaryBright,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                if (notificationsEnabled) {
                    StatusLine(
                        text = "Уведомления разрешены",
                        color = Colors.Mint,
                        icon = Icons.Rounded.CheckCircle
                    )
                } else {
                    Spacer(Modifier.height(2.dp))
                    PermissionNotice(
                        title = "Уведомления выключены",
                        text = "Без разрешения напоминание не появится на экране.",
                        action = "Разрешить",
                        onAction = onRequestNotificationPermission
                    )
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Spacer(Modifier.height(10.dp))
                    if (exactAlarms) {
                        StatusLine(
                            text = "Точное время включено",
                            color = Colors.Mint,
                            icon = Icons.Rounded.CheckCircle
                        )
                    } else {
                        PermissionNotice(
                            title = "Android может задерживать напоминание",
                            text = "Разрешите точные будильники, чтобы получать его вовремя.",
                            action = "Настроить",
                            onAction = onOpenExactAlarmSettings
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                SecondaryButton(
                    text = "Проверить уведомление",
                    onClick = onTestNotification,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Alarm
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        SettingsLinkRow(
            icon = Icons.Rounded.Notifications,
            title = "Настройки уведомлений Android",
            subtitle = "Звук, вибрация и показ на экране",
            onClick = onOpenNotificationSettings
        )

        Spacer(Modifier.height(26.dp))
        SectionHeader(title = "Данные")
        Spacer(Modifier.height(12.dp))
        MoodlyCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(0.dp)
        ) {
            Column {
                SettingsLinkRow(
                    icon = Icons.Rounded.AddCircle,
                    title = "Добавить демо-данные",
                    subtitle = "Заполнит последние недели примерами",
                    onClick = onSeedDemo,
                    padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                )
                HDivider(Modifier.padding(horizontal = 16.dp))
                SettingsLinkRow(
                    icon = Icons.Rounded.Delete,
                    title = "Удалить все отметки",
                    subtitle = "Останется только настройка напоминания",
                    tint = Colors.Danger,
                    onClick = { showClearDialog = true },
                    padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (entries.isEmpty()) "В истории пока нет отметок"
            else "В истории ${entries.size} ${RussianDates.pluralEntries(entries.size)}",
            modifier = Modifier.padding(horizontal = 4.dp),
            color = Colors.TextTertiary,
            style = MaterialTheme.typography.labelSmall
        )

        Spacer(Modifier.height(26.dp))
        SectionHeader(title = "О приложении")
        Spacer(Modifier.height(12.dp))
        MoodlyCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(18.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Colors.Primary, Colors.PrimaryDark)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "M",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.width(13.dp))
                    Column {
                        Text(
                            text = "Moodly",
                            color = Colors.TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Дневник настроения · версия 1.0",
                            color = Colors.TextTertiary,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "made by DeepDev",
                            color = Colors.PrimaryBright,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Moodly помогает замечать, как меняется состояние, что вас радует и что забирает силы. Один короткий вопрос в день — и через месяц видна картина.",
                    color = Colors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(14.dp))
                HDivider()
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Colors.Mint,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Все отметки хранятся только на этом устройстве. Приложение не заменяет консультацию специалиста.",
                        color = Colors.TextTertiary,
                        style = MaterialTheme.typography.labelSmall,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Info,
                contentDescription = null,
                tint = Colors.TextTertiary.copy(alpha = 0.6f),
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Сделано с заботой о вашем состоянии",
                color = Colors.TextTertiary.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = Colors.CardElevated,
            titleContentColor = Colors.TextPrimary,
            textContentColor = Colors.TextSecondary,
            title = { Text("Удалить всю историю?") },
            text = {
                Text(
                    "Все отметки настроения будут удалены без возможности восстановления. " +
                        "Настройка напоминания останется."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showClearDialog = false
                    }
                ) {
                    Text("Удалить", color = Colors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Отмена", color = Colors.TextTertiary)
                }
            }
        )
    }
}

@Composable
private fun PermissionNotice(
    title: String,
    text: String,
    action: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Colors.Warning.copy(alpha = 0.08f))
            .border(1.dp, Colors.Warning.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.NotificationsOff,
            contentDescription = null,
            tint = Colors.Warning,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = text,
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.labelSmall,
                lineHeight = 15.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Colors.Warning.copy(alpha = 0.15f))
                .clickable(onClick = onAction)
                .padding(horizontal = 11.dp, vertical = 7.dp)
        ) {
            Text(
                text = action,
                color = Colors.Warning,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StatusLine(
    text: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            color = Colors.TextTertiary,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun SettingsLinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tint: Color = Colors.TextSecondary,
    padding: PaddingValues = PaddingValues(16.dp)
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(padding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Colors.TextPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = subtitle,
                color = Colors.TextTertiary,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Icon(
            Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Colors.TextTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun timeText(settings: AppSettings): String {
    return "${settings.reminderHour.toString().padStart(2, '0')}:" +
        settings.reminderMinute.toString().padStart(2, '0')
}

private fun checkNotifications(context: Context): Boolean {
    return NotificationManagerCompat.from(context).areNotificationsEnabled()
}

private fun checkExactAlarms(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    return alarmManager.canScheduleExactAlarms()
}
