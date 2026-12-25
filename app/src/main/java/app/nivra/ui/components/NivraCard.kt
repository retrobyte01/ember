package app.nivra.ui.components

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.nivra.ui.theme.Nivra

@Composable
fun NivraCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorderColor: Color? = null,
    containerColor: Color? = null,
    shape: Shape? = null,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val spec = Nivra.spec
    val colors = spec.colors
    val cardShape = shape ?: RoundedCornerShape(spec.cardRadius)
    val bg = containerColor ?: if (elevated) colors.surfaceElevated else colors.surface

    val borderStroke = when {
        accentBorderColor != null -> BorderStroke(1.dp, accentBorderColor)
        spec.useGlassBackdrop -> BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.glassHighlight,
                    colors.border,
                    colors.border.copy(alpha = 0.25f)
                )
            )
        )
        spec.borderWidth > 0.dp -> BorderStroke(spec.borderWidth, colors.border)
        else -> null
    }

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(
                if (spec.useGlassBackdrop && containerColor == null) {
                    Brush.verticalGradient(
                        listOf(
                            colors.surfaceElevated.copy(alpha = if (elevated) 0.30f else 0.16f),
                            bg.copy(alpha = if (elevated) 0.20f else 0.08f)
                        )
                    )
                } else {
                    Brush.linearGradient(listOf(bg, bg))
                }
            )
            .then(if (borderStroke != null) Modifier.border(borderStroke, cardShape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}
