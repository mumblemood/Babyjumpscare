package de.babyjumpscare.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = Lilac,
    onPrimary = Night,
    primaryContainer = SurfaceHigh,
    onPrimaryContainer = Moon,
    secondary = Rose,
    onSecondary = Night,
    secondaryContainer = SurfaceHigh,
    onSecondaryContainer = Moon,
    tertiary = Mint,
    onTertiary = Night,
    background = Night,
    onBackground = Moon,
    surface = Surface,
    onSurface = Moon,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = Muted,
    outline = Muted,
)

@Composable
fun BabyjumpscareTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content,
    )
}
