package com.acegears.acedrive.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** The built-in theme catalogue. */
object AceThemes {

    private val Positive = Color(0xFF3DDC84)
    private val Warning = Color(0xFFFFB020)
    private val Critical = Color(0xFFFF4D4F)
    private val Stately = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    val Obsidian = AceThemeSpec(
        id = "obsidian",
        displayName = "Obsidian",
        tagline = "Black glass and brushed silver",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF0A0A0C), backgroundAlt = Color(0xFF17171C),
            surface = Color(0xFF16161A), surfaceHigh = Color(0xFF222228), outline = Color(0xFF2E2E36),
            accent = Color(0xFFC8CCD4), accentSecondary = Color(0xFF8E94A3), onAccent = Color(0xFF0A0A0C),
            textPrimary = Color(0xFFF2F3F5), textSecondary = Color(0xFF9A9DA6),
            positive = Positive, warning = Warning, critical = Critical,
        ),
        cornerRadius = 20.dp, cutCorners = false,
        cardStyle = CardStyle.ELEVATED, backdrop = BackdropStyle.VIGNETTE, gauge = GaugeStyle.ARC,
        type = TypeStyle.GEOMETRIC, letterSpacingEm = 0f, uppercaseLabels = false,
        motion = AceMotion(280, FastOutSlowInEasing),
    )

    val CarbonGt = AceThemeSpec(
        id = "carbon_gt",
        displayName = "Carbon GT",
        tagline = "Pit-lane weave, race red",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF0B0B0B), backgroundAlt = Color(0xFF1A1A1A),
            surface = Color(0xFF151515), surfaceHigh = Color(0xFF262626), outline = Color(0xFF3A3A3A),
            accent = Color(0xFFE10600), accentSecondary = Color(0xFFFFB800), onAccent = Color.White,
            textPrimary = Color(0xFFF5F5F5), textSecondary = Color(0xFFA3A3A3),
            positive = Positive, warning = Warning, critical = Color(0xFFFF6B6B),
        ),
        cornerRadius = 10.dp, cutCorners = true,
        cardStyle = CardStyle.BEVELED, backdrop = BackdropStyle.CARBON_WEAVE, gauge = GaugeStyle.SEGMENTED,
        type = TypeStyle.CONDENSED, letterSpacingEm = 0.04f, uppercaseLabels = true,
        motion = AceMotion(160, LinearOutSlowInEasing),
    )

    val CyberDrive = AceThemeSpec(
        id = "cyberdrive",
        displayName = "CyberDrive",
        tagline = "Wireframe grid, cyan signal",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF05070D), backgroundAlt = Color(0xFF0A1020),
            surface = Color(0xFF0C1220), surfaceHigh = Color(0xFF14203A), outline = Color(0xFF1E3A5F),
            accent = Color(0xFF00E5FF), accentSecondary = Color(0xFFFF2BD6), onAccent = Color(0xFF00131A),
            textPrimary = Color(0xFFE6FBFF), textSecondary = Color(0xFF7FB6C4),
            positive = Color(0xFF39FF88), warning = Color(0xFFFFE14D), critical = Color(0xFFFF3D6E),
        ),
        cornerRadius = 2.dp, cutCorners = false,
        cardStyle = CardStyle.OUTLINED, backdrop = BackdropStyle.GRID, gauge = GaugeStyle.SEGMENTED,
        type = TypeStyle.MONO, letterSpacingEm = 0.02f, uppercaseLabels = true,
        motion = AceMotion(120, LinearEasing),
    )

    val LuxuryExecutive = AceThemeSpec(
        id = "luxury_executive",
        displayName = "Luxury Executive",
        tagline = "Walnut, leather and champagne",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF14110F), backgroundAlt = Color(0xFF241D18),
            surface = Color(0xFF1E1A17), surfaceHigh = Color(0xFF2C2621), outline = Color(0xFF453A30),
            accent = Color(0xFFC9A66B), accentSecondary = Color(0xFF8C6B45), onAccent = Color(0xFF1A140E),
            textPrimary = Color(0xFFF4EDE4), textSecondary = Color(0xFFB0A394),
            positive = Color(0xFF8FBF8F), warning = Color(0xFFE0B060), critical = Color(0xFFD9695F),
        ),
        cornerRadius = 28.dp, cutCorners = false,
        cardStyle = CardStyle.ELEVATED, backdrop = BackdropStyle.VIGNETTE, gauge = GaugeStyle.NEEDLE,
        type = TypeStyle.SERIF, letterSpacingEm = 0.01f, uppercaseLabels = false,
        motion = AceMotion(420, Stately),
    )

    val NeonHorizon = AceThemeSpec(
        id = "neon_horizon",
        displayName = "Neon Horizon",
        tagline = "Dusk skyline, magenta glow",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF0D0221), backgroundAlt = Color(0xFF261447),
            surface = Color(0xFF1A0B3B), surfaceHigh = Color(0xFF2A1458), outline = Color(0xFF45268A),
            accent = Color(0xFFFF3CAC), accentSecondary = Color(0xFF2DE2E6), onAccent = Color(0xFF1A0320),
            textPrimary = Color(0xFFFDF2FF), textSecondary = Color(0xFFB9A4DB),
            positive = Color(0xFF2DE2A6), warning = Color(0xFFFFC857), critical = Color(0xFFFF5470),
        ),
        cornerRadius = 16.dp, cutCorners = false,
        cardStyle = CardStyle.GLASS, backdrop = BackdropStyle.HORIZON_GLOW, gauge = GaugeStyle.ARC,
        type = TypeStyle.GEOMETRIC, letterSpacingEm = 0.03f, uppercaseLabels = true,
        motion = AceMotion(240, FastOutSlowInEasing),
    )

    val RetroDigital = AceThemeSpec(
        id = "retro_digital",
        displayName = "Retro Digital",
        tagline = "Eighties LCD cluster",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF081005), backgroundAlt = Color(0xFF0E1A09),
            surface = Color(0xFF0D1808), surfaceHigh = Color(0xFF15260E), outline = Color(0xFF2B4A1C),
            accent = Color(0xFF7CFF4F), accentSecondary = Color(0xFFFFB000), onAccent = Color(0xFF061003),
            textPrimary = Color(0xFFB8FF9E), textSecondary = Color(0xFF6FA85A),
            positive = Color(0xFF7CFF4F), warning = Color(0xFFFFB000), critical = Color(0xFFFF5A36),
        ),
        cornerRadius = 4.dp, cutCorners = false,
        cardStyle = CardStyle.OUTLINED, backdrop = BackdropStyle.SCANLINES, gauge = GaugeStyle.DIGITAL,
        type = TypeStyle.MONO, letterSpacingEm = 0.06f, uppercaseLabels = true,
        motion = AceMotion(60, LinearEasing),
    )

    val Midnight = AceThemeSpec(
        id = "midnight",
        displayName = "Midnight",
        tagline = "Deep blue, easy on night eyes",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF040915), backgroundAlt = Color(0xFF0B1A3A),
            surface = Color(0xFF0C1730), surfaceHigh = Color(0xFF142445), outline = Color(0xFF223865),
            accent = Color(0xFF5B8CFF), accentSecondary = Color(0xFF8FD3FF), onAccent = Color(0xFF030A1C),
            textPrimary = Color(0xFFDCE6FF), textSecondary = Color(0xFF8496BF),
            positive = Color(0xFF58D6A0), warning = Color(0xFFE8B45A), critical = Color(0xFFF0707A),
        ),
        cornerRadius = 24.dp, cutCorners = false,
        cardStyle = CardStyle.GLASS, backdrop = BackdropStyle.AURORA, gauge = GaugeStyle.ARC,
        type = TypeStyle.GEOMETRIC, letterSpacingEm = 0f, uppercaseLabels = false,
        motion = AceMotion(320, FastOutSlowInEasing),
    )

    val Arctic = AceThemeSpec(
        id = "arctic",
        displayName = "Arctic",
        tagline = "Bright, crisp daylight",
        isDark = false,
        palette = AcePalette(
            background = Color(0xFFF3F6F9), backgroundAlt = Color(0xFFE4EBF2),
            surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFE9EEF3), outline = Color(0xFFC5CFDA),
            accent = Color(0xFF0B6BCB), accentSecondary = Color(0xFF008C8C), onAccent = Color.White,
            textPrimary = Color(0xFF0F1720), textSecondary = Color(0xFF4A5663),
            positive = Color(0xFF1B8A4B), warning = Color(0xFFB86E00), critical = Color(0xFFC62828),
        ),
        cornerRadius = 18.dp, cutCorners = false,
        cardStyle = CardStyle.ELEVATED, backdrop = BackdropStyle.FLAT, gauge = GaugeStyle.BAR,
        type = TypeStyle.GEOMETRIC, letterSpacingEm = 0f, uppercaseLabels = false,
        motion = AceMotion(260, FastOutSlowInEasing),
    )

    val Solaris = AceThemeSpec(
        id = "solaris",
        displayName = "Solaris",
        tagline = "Amber dusk and warm gold",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF150D04), backgroundAlt = Color(0xFF3A2208),
            surface = Color(0xFF231708), surfaceHigh = Color(0xFF35230D), outline = Color(0xFF574019),
            accent = Color(0xFFFFB02E), accentSecondary = Color(0xFFFF7A1A), onAccent = Color(0xFF1F1200),
            textPrimary = Color(0xFFFFF3DC), textSecondary = Color(0xFFC4A67A),
            positive = Color(0xFFA6D96A), warning = Color(0xFFFFD166), critical = Color(0xFFFF6B4A),
        ),
        cornerRadius = 22.dp, cutCorners = false,
        cardStyle = CardStyle.BEVELED, backdrop = BackdropStyle.HORIZON_GLOW, gauge = GaugeStyle.NEEDLE,
        type = TypeStyle.GEOMETRIC, letterSpacingEm = 0.01f, uppercaseLabels = false,
        motion = AceMotion(300, FastOutSlowInEasing),
    )

    val Emerald = AceThemeSpec(
        id = "emerald",
        displayName = "Emerald",
        tagline = "Green ambient light",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF03100B), backgroundAlt = Color(0xFF0B2A20),
            surface = Color(0xFF0A211A), surfaceHigh = Color(0xFF123228), outline = Color(0xFF1F5040),
            accent = Color(0xFF2EE6A6), accentSecondary = Color(0xFF9CF6D0), onAccent = Color(0xFF00170F),
            textPrimary = Color(0xFFE3FFF5), textSecondary = Color(0xFF86BBA8),
            positive = Color(0xFF2EE6A6), warning = Color(0xFFF2C14E), critical = Color(0xFFF2677A),
        ),
        cornerRadius = 20.dp, cutCorners = false,
        cardStyle = CardStyle.GLASS, backdrop = BackdropStyle.AURORA, gauge = GaugeStyle.SEGMENTED,
        type = TypeStyle.GEOMETRIC, letterSpacingEm = 0.01f, uppercaseLabels = false,
        motion = AceMotion(340, Stately),
    )

    val Titanium = AceThemeSpec(
        id = "titanium",
        displayName = "Titanium",
        tagline = "Machined metal, safety orange",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF191C20), backgroundAlt = Color(0xFF2B3036),
            surface = Color(0xFF262A2F), surfaceHigh = Color(0xFF353A41), outline = Color(0xFF4C535C),
            accent = Color(0xFF9FB3C8), accentSecondary = Color(0xFFFF6B35), onAccent = Color(0xFF101418),
            textPrimary = Color(0xFFECEFF2), textSecondary = Color(0xFFA3ACB6),
            positive = Color(0xFF6CCF8E), warning = Color(0xFFFFB454), critical = Color(0xFFFF6B5E),
        ),
        cornerRadius = 8.dp, cutCorners = false,
        cardStyle = CardStyle.BEVELED, backdrop = BackdropStyle.BRUSHED_METAL, gauge = GaugeStyle.BAR,
        type = TypeStyle.CONDENSED, letterSpacingEm = 0.03f, uppercaseLabels = true,
        motion = AceMotion(200, LinearOutSlowInEasing),
    )

    val MinimalPro = AceThemeSpec(
        id = "minimal_pro",
        displayName = "Minimal Pro",
        tagline = "Nothing but the essentials",
        isDark = true,
        palette = AcePalette(
            background = Color(0xFF000000), backgroundAlt = Color(0xFF000000),
            surface = Color(0xFF0E0E0E), surfaceHigh = Color(0xFF1C1C1C), outline = Color(0xFF2A2A2A),
            accent = Color(0xFFFFFFFF), accentSecondary = Color(0xFF8A8A8A), onAccent = Color.Black,
            textPrimary = Color(0xFFFFFFFF), textSecondary = Color(0xFF9E9E9E),
            positive = Positive, warning = Warning, critical = Critical,
        ),
        cornerRadius = 12.dp, cutCorners = false,
        cardStyle = CardStyle.FLAT, backdrop = BackdropStyle.FLAT, gauge = GaugeStyle.DIGITAL,
        type = TypeStyle.GEOMETRIC, letterSpacingEm = 0f, uppercaseLabels = false,
        motion = AceMotion(180, FastOutSlowInEasing),
    )

    val all: List<AceThemeSpec> = listOf(
        Obsidian, CarbonGt, CyberDrive, LuxuryExecutive, NeonHorizon, RetroDigital,
        Midnight, Arctic, Solaris, Emerald, Titanium, MinimalPro,
    )

    fun byId(id: String): AceThemeSpec = all.firstOrNull { it.id == id } ?: Obsidian
}
