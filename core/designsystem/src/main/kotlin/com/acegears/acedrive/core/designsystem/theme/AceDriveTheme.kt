package com.acegears.acedrive.core.designsystem.theme

import android.graphics.Typeface
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em

/** The active theme plus the user and safety modifiers applied to it. */
@Immutable
data class AceUi(
    val spec: AceThemeSpec,
    val palette: AcePalette,
    val reducedMotion: Boolean,
    val ambientEffects: Boolean,
    val haptics: Boolean,
) {
    val cardShape: CornerBasedShape get() = shapeOf(spec.cornerRadius)

    fun shapeOf(radius: Dp): CornerBasedShape =
        if (spec.cutCorners) CutCornerShape(radius) else RoundedCornerShape(radius)

    /** The theme's motion, or an instant change when reduced motion is on. */
    fun <T> motion(): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else tween(spec.motion.durationMs, easing = spec.motion.easing)
}

private val LocalAceUi = staticCompositionLocalOf<AceUi> { error("AceDriveTheme is not applied") }

object Ace {
    val ui: AceUi
        @Composable @ReadOnlyComposable get() = LocalAceUi.current
}

@Composable
fun AceDriveTheme(
    spec: AceThemeSpec,
    highContrast: Boolean = false,
    reducedMotion: Boolean = false,
    ambientEffects: Boolean = true,
    haptics: Boolean = true,
    textScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val palette = remember(spec, highContrast) {
        if (highContrast) spec.palette.highContrast(spec.isDark) else spec.palette
    }
    val ui = remember(spec, palette, reducedMotion, ambientEffects, haptics) {
        AceUi(spec, palette, reducedMotion, ambientEffects, haptics)
    }
    val colorScheme = remember(palette, spec.isDark) { palette.toColorScheme(spec.isDark) }
    val typography = remember(spec.type, spec.letterSpacingEm) { aceTypography(spec.type, spec.letterSpacingEm) }
    val shapes = remember(ui) {
        Shapes(
            extraSmall = ui.shapeOf(spec.cornerRadius * 0.3f),
            small = ui.shapeOf(spec.cornerRadius * 0.5f),
            medium = ui.shapeOf(spec.cornerRadius * 0.75f),
            large = ui.shapeOf(spec.cornerRadius),
            extraLarge = ui.shapeOf(spec.cornerRadius * 1.25f),
        )
    }
    val density = LocalDensity.current
    val scaledDensity = remember(density, textScale) { Density(density.density, density.fontScale * textScale) }

    CompositionLocalProvider(LocalAceUi provides ui, LocalDensity provides scaledDensity) {
        MaterialTheme(colorScheme = colorScheme, typography = typography, shapes = shapes, content = content)
    }
}

private fun AcePalette.toColorScheme(isDark: Boolean): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = surfaceHigh,
        onPrimaryContainer = textPrimary,
        secondary = accentSecondary,
        onSecondary = onAccent,
        secondaryContainer = surfaceHigh,
        onSecondaryContainer = textPrimary,
        tertiary = accentSecondary,
        onTertiary = onAccent,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = textSecondary,
        surfaceContainerLowest = background,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHigh,
        outline = outline,
        outlineVariant = outline,
        error = critical,
    )
}

private fun aceTypography(type: TypeStyle, letterSpacingEm: Float): Typography {
    val family = when (type) {
        TypeStyle.GEOMETRIC -> FontFamily.SansSerif
        TypeStyle.MONO -> FontFamily.Monospace
        TypeStyle.SERIF -> FontFamily.Serif
        TypeStyle.CONDENSED -> FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))
    }
    val base = Typography()
    fun TextStyle.themed(): TextStyle = copy(fontFamily = family, letterSpacing = letterSpacingEm.em)
    return Typography(
        displayLarge = base.displayLarge.themed(),
        displayMedium = base.displayMedium.themed(),
        displaySmall = base.displaySmall.themed(),
        headlineLarge = base.headlineLarge.themed(),
        headlineMedium = base.headlineMedium.themed(),
        headlineSmall = base.headlineSmall.themed(),
        titleLarge = base.titleLarge.themed(),
        titleMedium = base.titleMedium.themed(),
        titleSmall = base.titleSmall.themed(),
        bodyLarge = base.bodyLarge.themed(),
        bodyMedium = base.bodyMedium.themed(),
        bodySmall = base.bodySmall.themed(),
        labelLarge = base.labelLarge.themed(),
        labelMedium = base.labelMedium.themed(),
        labelSmall = base.labelSmall.themed(),
    )
}
