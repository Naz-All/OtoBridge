package dev.caraalink.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** OtoBridge's warm palette: ivory and ink by day, charcoal by night, with one brick-red accent. */
@Immutable
data class OtoColors(
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val faint: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val good: Color,
    val goodSoft: Color,
    val warn: Color,
    val onWarn: Color,
    val warnSoft: Color,
    val dark: Boolean,
)

val LightOto = OtoColors(
    background = Color(0xFFF7F4EE), surface = Color(0xFFFFFFFF), surfaceAlt = Color(0xFFF0EBE2), border = Color(0xFFE6DFD3),
    text = Color(0xFF1E1B16), muted = Color(0xFF6B645A), faint = Color(0xFFA39B8E),
    accent = Color(0xFFC4553A), onAccent = Color(0xFFFFFFFF), accentSoft = Color(0xFFF7E4DC),
    good = Color(0xFF2E7D55), goodSoft = Color(0xFFE2F0E6),
    warn = Color(0xFFB86E12), onWarn = Color(0xFFFFFFFF), warnSoft = Color(0xFFFAEBD3),
    dark = false,
)

val DarkOto = OtoColors(
    background = Color(0xFF1B1916), surface = Color(0xFF25221E), surfaceAlt = Color(0xFF2E2A25), border = Color(0xFF3A352E),
    text = Color(0xFFF3EFE7), muted = Color(0xFFA8A094), faint = Color(0xFF6F685E),
    accent = Color(0xFFE07B5F), onAccent = Color(0xFF2A120A), accentSoft = Color(0xFF3B2721),
    good = Color(0xFF6CC28E), goodSoft = Color(0xFF1F3327),
    warn = Color(0xFFF0B45A), onWarn = Color(0xFF2A1B05), warnSoft = Color(0xFF3A2C16),
    dark = true,
)

val LocalOto = staticCompositionLocalOf { LightOto }

/** The current palette: `Oto.colors.accent` and so on. */
object Oto {
    val colors: OtoColors
        @Composable @ReadOnlyComposable get() = LocalOto.current
}

/** Serif headings over a plain sans body. The phone's own serif (Noto Serif) is used, so nothing is bundled. */
private val Headings = FontFamily.Serif
private val Base = Typography()
private val Type = Base.copy(
    displaySmall = Base.displaySmall.copy(fontFamily = Headings, fontWeight = FontWeight.Medium),
    headlineLarge = Base.headlineLarge.copy(fontFamily = Headings, fontWeight = FontWeight.Medium),
    headlineMedium = Base.headlineMedium.copy(fontFamily = Headings, fontWeight = FontWeight.Medium, fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = Base.headlineSmall.copy(fontFamily = Headings, fontWeight = FontWeight.Medium),
    titleLarge = Base.titleLarge.copy(fontFamily = Headings, fontWeight = FontWeight.Medium),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = Base.bodyLarge.copy(lineHeight = 24.sp),
    labelLarge = Base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

private fun scheme(c: OtoColors) = if (c.dark) {
    darkColorScheme(
        primary = c.accent, onPrimary = c.onAccent, primaryContainer = c.accentSoft, onPrimaryContainer = c.text,
        secondary = c.good, onSecondary = c.background, tertiary = c.warn, onTertiary = c.onWarn,
        error = c.warn, onError = c.onWarn,
        background = c.background, onBackground = c.text, surface = c.background, onSurface = c.text,
        surfaceVariant = c.surfaceAlt, onSurfaceVariant = c.muted,
        surfaceContainerLowest = c.background, surfaceContainerLow = c.surface, surfaceContainer = c.surface,
        surfaceContainerHigh = c.surfaceAlt, surfaceContainerHighest = c.surfaceAlt,
        outline = c.border, outlineVariant = c.border,
    )
} else {
    lightColorScheme(
        primary = c.accent, onPrimary = c.onAccent, primaryContainer = c.accentSoft, onPrimaryContainer = c.text,
        secondary = c.good, onSecondary = c.surface, tertiary = c.warn, onTertiary = c.onWarn,
        error = c.warn, onError = c.onWarn,
        background = c.background, onBackground = c.text, surface = c.background, onSurface = c.text,
        surfaceVariant = c.surfaceAlt, onSurfaceVariant = c.muted,
        surfaceContainerLowest = c.surface, surfaceContainerLow = c.surface, surfaceContainer = c.surface,
        surfaceContainerHigh = c.surfaceAlt, surfaceContainerHighest = c.surfaceAlt,
        outline = c.border, outlineVariant = c.border,
    )
}

/** Follows the phone's light or dark mode. */
@Composable
fun OtoBridgeTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkOto else LightOto
    CompositionLocalProvider(LocalOto provides colors) {
        MaterialTheme(colorScheme = scheme(colors), typography = Type, content = content)
    }
}
