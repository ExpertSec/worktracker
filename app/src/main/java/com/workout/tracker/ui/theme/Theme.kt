package com.workout.tracker.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Colors
val Background    = Color(0xFF0D0F14)
val Surface       = Color(0xFF161A23)
val SurfaceElev   = Color(0xFF1E2330)
val Accent        = Color(0xFFFF5722)
val AccentSoft    = Color(0xFFFF8A50)
val Success       = Color(0xFF4CAF50)
val TextPrimary   = Color(0xFFEEF0F5)
val TextSecondary = Color(0xFF7A8094)
val Divider       = Color(0xFF252A38)

val CardioColor   = Color(0xFF00BCD4)
val StrengthColor = Color(0xFFFF5722)
val FlexColor     = Color(0xFF9C27B0)

fun categoryColor(category: String): Color = when (category.lowercase()) {
    "cardio"      -> CardioColor
    "strength"    -> StrengthColor
    "flexibility" -> FlexColor
    else          -> Accent
}

private val DarkColorScheme = darkColorScheme(
    primary          = Accent,
    secondary        = AccentSoft,
    background       = Background,
    surface          = Surface,
    onPrimary        = Color.White,
    onBackground     = TextPrimary,
    onSurface        = TextPrimary,
    error            = Color(0xFFCF6679),
)

val Typography = Typography(
    displayLarge  = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold,      color = TextPrimary, letterSpacing = (-0.5).sp),
    titleLarge    = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold,  color = TextPrimary),
    titleMedium   = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold,  color = TextPrimary),
    bodyLarge     = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal,    color = TextPrimary),
    bodyMedium    = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal,    color = TextSecondary),
    labelLarge    = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold,  color = TextPrimary, letterSpacing = 0.5.sp),
)

@Composable
fun WorkoutTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = Typography,
        content     = content,
    )
}
