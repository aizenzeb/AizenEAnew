package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AizenDarkColorScheme = darkColorScheme(
    primary = DeepCrimson,
    onPrimary = Color.White,
    secondary = ObsidianGlass,
    onSecondary = PearlWhite,
    tertiary = GoldAccent,
    background = MatteBlack,
    onBackground = PearlWhite,
    surface = ObsidianGlass,
    onSurface = PearlWhite,
    error = BearishSMC,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark Theme for hedge-fund institutional atmosphere
    dynamicColor: Boolean = false, // Disable dynamic colors to keep luxury consistency
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AizenDarkColorScheme,
        typography = Typography,
        content = content
    )
}
