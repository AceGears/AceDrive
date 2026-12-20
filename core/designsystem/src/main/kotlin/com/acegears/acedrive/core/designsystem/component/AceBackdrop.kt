package com.acegears.acedrive.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.acegears.acedrive.core.designsystem.theme.Ace
import com.acegears.acedrive.core.designsystem.theme.BackdropStyle

/**
 * Full-screen themed background. All styles are static (no per-frame work); when ambient
 * effects are disabled, for example while driving, a plain fill is used instead.
 */
@Composable
fun AceBackdrop(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val ui = Ace.ui
    val p = ui.palette
    val style = if (ui.ambientEffects) ui.spec.backdrop else BackdropStyle.FLAT

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                when (style) {
                    BackdropStyle.FLAT -> onDrawBehind { drawRect(p.background) }

                    BackdropStyle.VIGNETTE -> {
                        val brush = Brush.radialGradient(
                            colors = listOf(p.backgroundAlt, p.background),
                            center = Offset(w / 2f, h * 0.35f),
                            radius = maxOf(w, h) * 0.75f,
                        )
                        onDrawBehind { drawRect(brush) }
                    }

                    BackdropStyle.CARBON_WEAVE -> {
                        val step = 14.dp.toPx()
                        val stroke = 4.dp.toPx()
                        val light = p.backgroundAlt.copy(alpha = 0.55f)
                        val dark = Color.Black.copy(alpha = 0.35f)
                        onDrawBehind {
                            drawRect(p.background)
                            var x = -h
                            while (x < w) {
                                drawLine(light, Offset(x, 0f), Offset(x + h, h), stroke)
                                drawLine(dark, Offset(x + h + step / 2f, 0f), Offset(x + step / 2f, h), stroke)
                                x += step
                            }
                        }
                    }

                    BackdropStyle.GRID -> {
                        val step = 48.dp.toPx()
                        val line = p.accent.copy(alpha = 0.07f)
                        val stroke = 1.dp.toPx()
                        onDrawBehind {
                            drawRect(p.background)
                            var x = 0f
                            while (x < w) {
                                drawLine(line, Offset(x, 0f), Offset(x, h), stroke)
                                x += step
                            }
                            var y = 0f
                            while (y < h) {
                                drawLine(line, Offset(0f, y), Offset(w, y), stroke)
                                y += step
                            }
                        }
                    }

                    BackdropStyle.HORIZON_GLOW -> {
                        val sky = Brush.verticalGradient(listOf(p.background, p.backgroundAlt, p.background))
                        val glow = Brush.radialGradient(
                            colors = listOf(p.accent.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(w / 2f, h * 0.72f),
                            radius = w * 0.6f,
                        )
                        val horizon = p.accentSecondary.copy(alpha = 0.35f)
                        val stroke = 1.5.dp.toPx()
                        onDrawBehind {
                            drawRect(sky)
                            drawRect(glow)
                            drawLine(horizon, Offset(0f, h * 0.72f), Offset(w, h * 0.72f), stroke)
                        }
                    }

                    BackdropStyle.SCANLINES -> {
                        val step = 4.dp.toPx()
                        val line = Color.Black.copy(alpha = 0.28f)
                        val stroke = 1.dp.toPx()
                        onDrawBehind {
                            drawRect(p.background)
                            var y = 0f
                            while (y < h) {
                                drawLine(line, Offset(0f, y), Offset(w, y), stroke)
                                y += step
                            }
                        }
                    }

                    BackdropStyle.BRUSHED_METAL -> {
                        val brush = Brush.linearGradient(
                            colors = listOf(p.background, p.backgroundAlt, p.background, p.backgroundAlt, p.background),
                            start = Offset.Zero,
                            end = Offset(w, h * 0.4f),
                        )
                        onDrawBehind { drawRect(brush) }
                    }

                    BackdropStyle.AURORA -> {
                        val first = Brush.radialGradient(
                            colors = listOf(p.accent.copy(alpha = 0.20f), Color.Transparent),
                            center = Offset(w * 0.15f, h * 0.1f),
                            radius = maxOf(w, h) * 0.6f,
                        )
                        val second = Brush.radialGradient(
                            colors = listOf(p.accentSecondary.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(w * 0.9f, h * 0.95f),
                            radius = maxOf(w, h) * 0.55f,
                        )
                        onDrawBehind {
                            drawRect(p.background)
                            drawRect(first)
                            drawRect(second)
                        }
                    }
                }
            },
        content = content,
    )
}
