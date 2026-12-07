package ru.moodly.wear.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Typography
import ru.moodly.wear.R
import ru.moodly.wear.data.Mood

object WearPalette {
    val Background = Color(0xFF0A0918)
    val BackgroundSoft = Color(0xFF12102A)
    val Card = Color(0xFF1C1734)
    val CardElevated = Color(0xFF241D42)
    val Primary = Color(0xFF8F7CFF)
    val PrimaryBright = Color(0xFFA99AFF)
    val Mint = Color(0xFF6EE7C7)
    val Pink = Color(0xFFFF8FB1)
    val TextPrimary = Color(0xFFF7F4FF)
    val TextSecondary = Color(0xFFB9B2D4)
    val TextTertiary = Color(0xFF80799C)
    val Divider = Color(0x18FFFFFF)
    val Warning = Color(0xFFFFB86B)
    val Danger = Color(0xFFFF6B7A)

    val moodGreat = Color(0xFF4E9CFF)
    val moodGood = Color(0xFF37C172)
    val moodOkay = Color(0xFFF4C84A)
    val moodBad = Color(0xFFFF9F43)
    val moodAwful = Color(0xFFFF6B6B)

    fun moodColor(score: Int): Color = when (score) {
        5 -> moodGreat
        4 -> moodGood
        3 -> moodOkay
        2 -> moodBad
        else -> moodAwful
    }

    fun moodColor(mood: Mood): Color = moodColor(mood.score)
}

val Manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold)
)

private val WearMaterialColors = Colors(
    primary = WearPalette.Primary,
    primaryVariant = WearPalette.PrimaryBright,
    secondary = WearPalette.Mint,
    secondaryVariant = WearPalette.CardElevated,
    background = WearPalette.Background,
    surface = WearPalette.Card,
    error = WearPalette.Danger,
    onPrimary = WearPalette.Background,
    onSecondary = WearPalette.Background,
    onBackground = WearPalette.TextPrimary,
    onSurface = WearPalette.TextPrimary,
    onSurfaceVariant = WearPalette.TextSecondary,
    onError = WearPalette.Background
)

private val WearTypography = Typography(defaultFontFamily = Manrope)

@Composable
fun MoodlyWearTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = WearMaterialColors,
        typography = WearTypography,
        content = content
    )
}
