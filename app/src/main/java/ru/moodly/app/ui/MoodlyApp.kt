package ru.moodly.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.moodly.app.MoodlyViewModel
import ru.moodly.app.ui.components.MoodlyBackground
import ru.moodly.app.ui.components.ScreenScaffold
import ru.moodly.app.ui.screens.AnalysisScreen
import ru.moodly.app.ui.screens.CalendarScreen
import ru.moodly.app.ui.screens.CheckInScreen
import ru.moodly.app.ui.screens.SettingsScreen
import ru.moodly.app.ui.screens.TodayScreen
import ru.moodly.app.ui.theme.Colors
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun MoodlyApp(
    openCheckInRequest: Boolean,
    onCheckInRequestConsumed: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: MoodlyViewModel = viewModel()
    val entries by viewModel.entries.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var currentTab by rememberSaveable { mutableStateOf("today") }
    var showCheckIn by rememberSaveable { mutableStateOf(false) }
    var checkInEpoch by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    var checkInEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var checkInDraftKey by rememberSaveable { mutableStateOf(0L) }
    var calendarMonthEpoch by rememberSaveable {
        mutableStateOf(YearMonth.now().atDay(1).toEpochDay())
    }
    var calendarSelectedEpoch by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    var notificationPrompt by rememberSaveable { mutableStateOf(false) }

    val checkInDate = LocalDate.ofEpochDay(checkInEpoch)
    val calendarMonth = YearMonth.from(LocalDate.ofEpochDay(calendarMonthEpoch))
    val calendarSelected = LocalDate.ofEpochDay(calendarSelectedEpoch)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.scheduleReminder()
            Toast.makeText(context, "Напоминание включено", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            val prefs = context.getSharedPreferences("moodly_store", android.content.Context.MODE_PRIVATE)
            if (!prefs.getBoolean("notification_prompt_shown", false)) {
                notificationPrompt = true
            }
        }
    }

    LaunchedEffect(openCheckInRequest) {
        if (openCheckInRequest) {
            checkInEpoch = LocalDate.now().toEpochDay()
            checkInEntryId = null
            checkInDraftKey += 1
            showCheckIn = true
            onCheckInRequestConsumed()
        }
    }

    BackHandler(enabled = showCheckIn) { showCheckIn = false }

    MoodlyBackground {
        if (showCheckIn) {
            CheckInScreen(
                date = checkInDate,
                existing = checkInEntryId?.let { id -> entries.firstOrNull { it.id == id } },
                entries = entries,
                draftKey = checkInDraftKey,
                onClose = { showCheckIn = false },
                onSave = { score, emotions, reasons, note ->
                    viewModel.saveEntry(
                        date = checkInDate,
                        moodScore = score,
                        emotions = emotions,
                        reasons = reasons,
                        note = note,
                        entryId = checkInEntryId
                    )
                    showCheckIn = false
                }
            )
        } else {
            ScreenScaffold(
                currentTab = currentTab,
                onTabSelect = { currentTab = it }
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        val order = listOf("today", "calendar", "analysis", "settings")
                        val forward = order.indexOf(targetState) >= order.indexOf(initialState)
                        val direction = if (forward) 1 else -1
                        (
                            slideInHorizontally(
                                animationSpec = tween(320, easing = FastOutSlowInEasing),
                                initialOffsetX = { width -> width / 10 * direction }
                            ) + fadeIn(tween(220))
                        ) togetherWith (
                            slideOutHorizontally(
                                animationSpec = tween(320, easing = FastOutSlowInEasing),
                                targetOffsetX = { width -> -width / 10 * direction }
                            ) + fadeOut(tween(180))
                        )
                    },
                    label = "tabContent"
                ) { tab ->
                    when (tab) {
                        "calendar" -> CalendarScreen(
                            entries = entries,
                            month = calendarMonth,
                            selectedDate = calendarSelected,
                            onMonthChange = {
                                calendarMonthEpoch = it.atDay(1).toEpochDay()
                                calendarSelectedEpoch = it.atDay(
                                    calendarSelected.dayOfMonth.coerceAtMost(it.lengthOfMonth())
                                ).toEpochDay()
                            },
                            onSelectDate = { calendarSelectedEpoch = it.toEpochDay() },
                            onAddForDate = {
                                checkInEntryId = null
                                checkInEpoch = it.toEpochDay()
                                checkInDraftKey += 1
                                showCheckIn = true
                            },
                            onEdit = { entry ->
                                checkInEntryId = entry.id
                                checkInEpoch = entry.date.toEpochDay()
                                checkInDraftKey += 1
                                showCheckIn = true
                            },
                            onDelete = { entry -> viewModel.deleteEntry(entry.id) }
                        )
    
                        "analysis" -> AnalysisScreen(entries = entries)
    
                        "settings" -> SettingsScreen(
                            entries = entries,
                            settings = settings,
                            onToggleReminder = viewModel::setReminderEnabled,
                            onTimeChange = viewModel::setReminderTime,
                            onTestNotification = {
                                viewModel.showTestNotification()
                                Toast.makeText(context, "Тестовое уведомление отправлено", Toast.LENGTH_SHORT).show()
                            },
                            onRequestNotificationPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    context.startActivity(
                                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                    )
                                }
                            },
                            onOpenNotificationSettings = {
                                context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                )
                            },
                            onOpenExactAlarmSettings = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    context.startActivity(
                                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                    )
                                }
                            },
                            onSeedDemo = {
                                viewModel.seedDemoData()
                                Toast.makeText(context, "Демо-данные добавлены", Toast.LENGTH_SHORT).show()
                            },
                            onClearAll = {
                                viewModel.clearAll()
                                Toast.makeText(context, "Все отметки удалены", Toast.LENGTH_SHORT).show()
                            }
                        )
    
                        else -> TodayScreen(
                            entries = entries,
                            reminderEnabled = settings.reminderEnabled,
                            reminderHour = settings.reminderHour,
                            reminderMinute = settings.reminderMinute,
                            onAddToday = {
                                checkInEntryId = null
                                checkInEpoch = LocalDate.now().toEpochDay()
                                checkInDraftKey += 1
                                showCheckIn = true
                            },
                            onEditEntry = { entry ->
                                checkInEntryId = entry.id
                                checkInEpoch = entry.date.toEpochDay()
                                checkInDraftKey += 1
                                showCheckIn = true
                            },
                            onOpenEntry = { date ->
                                calendarMonthEpoch = YearMonth.from(date).atDay(1).toEpochDay()
                                calendarSelectedEpoch = date.toEpochDay()
                                currentTab = "calendar"
                            },
                            onOpenCalendar = { currentTab = "calendar" },
                            onOpenAnalysis = { currentTab = "analysis" },
                            onOpenSettings = { currentTab = "settings" }
                        )
                    }
                }
            }
        }
    }

    if (notificationPrompt) {
        val closeAndRemember = {
            context.getSharedPreferences("moodly_store", android.content.Context.MODE_PRIVATE)
                .edit().putBoolean("notification_prompt_shown", true).apply()
            notificationPrompt = false
        }
        AlertDialog(
            onDismissRequest = closeAndRemember,
            containerColor = Colors.CardElevated,
            titleContentColor = Colors.TextPrimary,
            textContentColor = Colors.TextSecondary,
            title = {
                Text(
                    text = "Не пропускать настроение?",
                    fontSize = 22.sp
                )
            },
            text = {
                Text(
                    text = "Moodly будет мягко напоминать о себе каждый день в " +
                        "${settings.reminderHour.toString().padStart(2, '0')}:" +
                        "${settings.reminderMinute.toString().padStart(2, '0')}. " +
                        "Разрешите уведомления, чтобы не терять отметки."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        context.getSharedPreferences("moodly_store", android.content.Context.MODE_PRIVATE)
                            .edit().putBoolean("notification_prompt_shown", true).apply()
                        notificationPrompt = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                ) {
                    Text("Разрешить", color = Colors.PrimaryBright)
                }
            },
            dismissButton = {
                TextButton(onClick = closeAndRemember) {
                    Text("Позже", color = Colors.TextTertiary)
                }
            }
        )
    }
}
