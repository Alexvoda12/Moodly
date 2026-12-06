package ru.moodly.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ru.moodly.app.R
import ru.moodly.app.data.Mood

object Colors {
    val Background = Color(0xFF0A0918)
    val BackgroundSoft = Color(0xFF12102A)
    val BackgroundLilac = Color(0xFF1D1538)
    val Card = Color(0xFF1C1734)
    val CardElevated = Color(0xFF241D42)
    val CardSoft = Color(0xFF242041)
    val Primary = Color(0xFF8F7CFF)
    val PrimaryBright = Color(0xFFA99AFF)
    val PrimaryDark = Color(0xFF6C5CE7)
    val Mint = Color(0xFF6EE7C7)
    val Pink = Color(0xFFFF8FB1)
    val TextPrimary = Color(0xFFF7F4FF)
    val TextSecondary = Color(0xFFB9B2D4)
    val TextTertiary = Color(0xFF80799C)
    val Divider = Color(0x18FFFFFF)
    val Border = Color(0x14FFFFFF)
    val Track = Color(0xFF2D274C)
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

private val MoodlyTypography = Typography(
    displayLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 48.sp, lineHeight = 52.sp, letterSpacing = (-1.2).sp),
    displayMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 38.sp, lineHeight = 42.sp, letterSpacing = (-0.8).sp),
    displaySmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = (-0.6).sp),
    headlineLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 33.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 29.sp, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp),
    titleSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 19.sp),
    bodyLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 17.sp),
    labelSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.2.sp)
)

private val MoodlyScheme = darkColorScheme(
    primary = Colors.Primary,
    onPrimary = Color.White,
    primaryContainer = Colors.PrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = Colors.Mint,
    onSecondary = Color(0xFF05221A),
    tertiary = Colors.Pink,
    background = Colors.Background,
    onBackground = Colors.TextPrimary,
    surface = Colors.Card,
    onSurface = Colors.TextPrimary,
    surfaceVariant = Colors.CardSoft,
    onSurfaceVariant = Colors.TextSecondary,
    outline = Colors.Divider,
    error = Colors.Danger
)

@Composable
fun MoodlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MoodlyScheme,
        typography = MoodlyTypography,
        content = content
    )
}
