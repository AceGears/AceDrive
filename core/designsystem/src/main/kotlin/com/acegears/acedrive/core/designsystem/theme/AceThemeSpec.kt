package com.acegears.acedrive.core.designsystem.theme

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

@Immutable
data class AcePalette(
    val background: Color,
    val backgroundAlt: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val outline: Color,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val positive: Color,
    val warning: Color,
    val critical: Color,
) {
    /** Maximises text and outline contrast for the high-contrast accessibility setting. */
    fun highContrast(isDark: Boolean): AcePalette {
        val ink = if (isDark) Color.White else Color.Black
        return copy(
            textPrimary = ink,
            textSecondary = ink,
            outline = ink.copy(alpha = 0.7f),
            surface = if (isDark) Color.Black else Color.White,
            background = if (isDark) Color.Black else Color.White,
            backgroundAlt = if (isDark) Color.Black else Color.White,
        )
    }
}

/** What is painted behind the whole interface. Only [FLAT] is used while driving. */
enum class BackdropStyle { FLAT, VIGNETTE, CARBON_WEAVE, GRID, HORIZON_GLOW, SCANLINES, BRUSHED_METAL, AURORA }

enum class CardStyle { ELEVATED, GLASS, OUTLINED, BEVELED, FLAT }

enum class GaugeStyle { ARC, SEGMENTED, NEEDLE, BAR, DIGITAL }

enum class TypeStyle { GEOMETRIC, CONDENSED, MONO, SERIF }

@Immutable
data class AceMotion(val durationMs: Int, val easing: Easing)

/**
 * A complete theme. Themes differ in material, shape, type, motion and gauge design,
 * not only in colour.
 */
@Immutable
data class AceThemeSpec(
    val id: String,
    val displayName: String,
    val tagline: String,
    val isDark: Boolean,
    val palette: AcePalette,
    val cornerRadius: Dp,
    val cutCorners: Boolean,
    val cardStyle: CardStyle,
    val backdrop: BackdropStyle,
    val gauge: GaugeStyle,
    val type: TypeStyle,
    val letterSpacingEm: Float,
    val uppercaseLabels: Boolean,
    val motion: AceMotion,
)
