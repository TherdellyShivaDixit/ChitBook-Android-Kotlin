package com.chitbook.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val WarmBg = Color(0xFFF7F5F0)
val CardWhite = Color(0xFFFFFFFF)
val BorderSubtle = Color(0xFFE0DDD4)
val CharcoalText = Color(0xFF1C1C1A)
val MutedText = Color(0xFF5C5B55)
val SageGreen = Color(0xFF2E6F40)
val SageGreenBg = Color(0xFFE6F3EA)
val AmberText = Color(0xFF9A5B04)
val AmberBg = Color(0xFFFEF2DC)
val AgentBlue = Color(0xFF1E4E79)
val AgentBlueBg = Color(0xFFE5EFF8)
val DangerRed = Color(0xFFB3261E)

private val ChitBookColorScheme = lightColorScheme(
    primary = CharcoalText,
    onPrimary = Color.White,
    secondary = SageGreen,
    onSecondary = Color.White,
    background = WarmBg,
    onBackground = CharcoalText,
    surface = CardWhite,
    onSurface = CharcoalText,
    surfaceVariant = Color(0xFFEEECE5),
    onSurfaceVariant = MutedText,
    outline = BorderSubtle,
    error = DangerRed
)

// Elder-friendly high-readability typography
private val ElderTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        color = CharcoalText,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = CharcoalText,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
        color = CharcoalText,
        lineHeight = 25.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Normal,
        color = CharcoalText,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        color = MutedText,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 20.sp
    )
)

@Composable
fun ChitBookTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChitBookColorScheme,
        typography = ElderTypography,
        content = content
    )
}
