package ru.moodly.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ru.moodly.app.ui.MoodlyApp
import ru.moodly.app.ui.theme.MoodlyTheme

class MainActivity : ComponentActivity() {

    private var openCheckIn by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        setContent {
            MoodlyTheme {
                MoodlyApp(
                    openCheckInRequest = openCheckIn,
                    onCheckInRequestConsumed = { openCheckIn = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_CHECKIN, false) == true) {
            openCheckIn = true
            intent.removeExtra(EXTRA_OPEN_CHECKIN)
        }
    }

    companion object {
        const val EXTRA_OPEN_CHECKIN = "ru.moodly.app.extra.OPEN_CHECKIN"
    }
}
