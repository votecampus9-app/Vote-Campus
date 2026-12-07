package uk.ac.tees.mad.votecampus.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkScheme = darkColorScheme(
    primary = Violet,
    onPrimary = WhiteText,
    primaryContainer = VioletGlow,
    onPrimaryContainer = VioletLight,
    secondary = Mint,
    onSecondary = Ink,
    secondaryContainer = Mint.copy(alpha = 0.15f),
    onSecondaryContainer = Mint,
    background = Ink,
    onBackground = WhiteText,
    surface = InkCard,
    onSurface = WhiteText,
    surfaceVariant = InkLight,
    onSurfaceVariant = SlateText,
    outline = InkBorder,
    error = Coral,
    onError = WhiteText
)

@Composable
fun VoteCampusTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Ink.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = DarkScheme,
        typography = Typography,
        content = content
    )
}
