package dev.kubetv.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class KubeTvExtendedColors(
    val focusHalo: Color = EmeraldGlow,
    val cardElevated: Color = Obsidian800,
    val cardBorder: Color = Obsidian600,
    val dangerContainer: Color = DangerSurface,
    val dangerContent: Color = DangerRed,
    val textMuted: Color = TextMuted,
)

val LocalKubeTvColors = staticCompositionLocalOf { KubeTvExtendedColors() }
val LocalIsTvMode = staticCompositionLocalOf { false }

private val KubeTvDarkScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmerald,
    primaryContainer = Obsidian700,
    onPrimaryContainer = EmeraldGlow,
    secondary = CyanSecondary,
    onSecondary = OnCyan,
    tertiary = AmberTertiary,
    onTertiary = OnAmber,
    background = Obsidian950,
    onBackground = TextPrimary,
    surface = Obsidian900,
    onSurface = TextPrimary,
    surfaceVariant = Obsidian800,
    onSurfaceVariant = TextSecondary,
    outline = Obsidian600,
    error = DangerRed,
    errorContainer = DangerSurface,
    onError = Color.White,
)

@Composable
fun KubeTvTheme(
    isTvMode: Boolean = false,
    accentOverride: Color? = null,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (accentOverride != null) {
        KubeTvDarkScheme.copy(
            primary = accentOverride,
            onPrimaryContainer = accentOverride,
        )
    } else {
        KubeTvDarkScheme
    }

    val extendedColors = KubeTvExtendedColors(
        focusHalo = accentOverride ?: EmeraldGlow,
    )

    CompositionLocalProvider(
        LocalKubeTvColors provides extendedColors,
        LocalIsTvMode provides isTvMode,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = kubeTvTypography(isTvMode),
            content = content,
        )
    }
}
