package com.acegears.acedrive.core.designsystem.component

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.acegears.acedrive.core.designsystem.theme.Ace
import com.acegears.acedrive.core.designsystem.theme.CardStyle

/** The themed container every dashboard widget and panel sits in. */
@Composable
fun AceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val ui = Ace.ui
    val p = ui.palette
    val shape = ui.cardShape
    val view = LocalView.current

    var m = modifier
    if (ui.spec.cardStyle == CardStyle.ELEVATED) m = m.shadow(8.dp, shape, clip = false)
    m = m.clip(shape)
    m = when (ui.spec.cardStyle) {
        CardStyle.ELEVATED, CardStyle.FLAT -> m.background(p.surface)
        CardStyle.GLASS -> m
            .background(p.surface.copy(alpha = 0.66f))
            .border(1.dp, p.textPrimary.copy(alpha = 0.10f), shape)
        CardStyle.OUTLINED -> m
            .background(p.surface.copy(alpha = 0.72f))
            .border(1.5.dp, p.accent.copy(alpha = 0.55f), shape)
        CardStyle.BEVELED -> m
            .background(Brush.verticalGradient(listOf(p.surfaceHigh, p.surface)))
            .border(1.dp, p.outline, shape)
    }
    if (onClick != null) {
        m = m.clickable {
            if (ui.haptics) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            onClick()
        }
    }
    Column(modifier = m.padding(contentPadding), content = content)
}

/** Small heading used above card content; follows the theme's label casing. */
@Composable
fun AceLabel(text: String, modifier: Modifier = Modifier) {
    val ui = Ace.ui
    Text(
        text = if (ui.spec.uppercaseLabels) text.uppercase() else text,
        style = MaterialTheme.typography.labelLarge,
        color = ui.palette.textSecondary,
        modifier = modifier,
    )
}
