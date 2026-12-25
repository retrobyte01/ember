package app.ember.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.ember.ui.theme.Ember

@Composable
fun EmberCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorderColor: Color? = null,
    containerColor: Color? = null,
    shape: Shape? = null,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val spec = Ember.spec
    val colors = spec.colors
    val cardShape = shape ?: RoundedCornerShape(spec.cardRadius)
    val bg = containerColor ?: if (elevated) colors.surfaceElevated else colors.surface

    val borderStroke = when {
        accentBorderColor != null -> BorderStroke(1.dp, accentBorderColor)
        spec.borderWidth > 0.dp -> BorderStroke(spec.borderWidth, colors.border)
        else -> null
    }

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(bg)
            .then(if (borderStroke != null) Modifier.border(borderStroke, cardShape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}
