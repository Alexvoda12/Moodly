package ru.moodly.wear

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import ru.moodly.wear.data.WearSettingsStore
import ru.moodly.wear.ui.WearApp

// This is a ComponentActivity, not a FragmentActivity; the lint check only knows
// about the old FragmentActivity.requestPermissions bug and does not apply here.
@SuppressLint("InvalidFragmentVersionForActivityResult")
class MainActivity : ComponentActivity() {

    private var openCheckIn by mutableStateOf(false)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openCheckIn = intent?.getBooleanExtra(EXTRA_OPEN_CHECKIN, false) == true
        intent?.removeExtra(EXTRA_OPEN_CHECKIN)
        setContent {
            WearApp(
                openCheckIn = openCheckIn,
                onOpenCheckInConsumed = { openCheckIn = false }
            )
        }
        requestNotificationPermissionIfNeeded()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_CHECKIN, false)) {
            openCheckIn = true
        }
        intent.removeExtra(EXTRA_OPEN_CHECKIN)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val prefs = getSharedPreferences(WearSettingsStore.PREFS_NAME, MODE_PRIVATE)
        if (prefs.getBoolean(KEY_NOTIFICATION_PROMPT_SHOWN, false)) return
        prefs.edit().putBoolean(KEY_NOTIFICATION_PROMPT_SHOWN, true).apply()
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    companion object {
        const val EXTRA_OPEN_CHECKIN = "ru.moodly.wear.extra.OPEN_CHECKIN"
        private const val KEY_NOTIFICATION_PROMPT_SHOWN = "notification_prompt_shown"
    }
}
