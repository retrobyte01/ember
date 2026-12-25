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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.liquidGlassRimBrush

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

    val isGlass = spec.useGlassBackdrop
    val isLight = spec.isLightAppearance

    val borderStroke = when {
        accentBorderColor != null -> BorderStroke(1.dp, accentBorderColor)
        isGlass -> BorderStroke(
            width = 0.8.dp,
            brush = liquidGlassRimBrush(isLight = isLight, strong = elevated)
        )
        spec.borderWidth > 0.dp -> BorderStroke(spec.borderWidth, colors.border)
        else -> null
    }

    val shadowMod = if (isGlass) {
        Modifier.shadow(
            elevation = if (elevated) 14.dp else 8.dp,
            shape = cardShape,
            ambientColor = if (isLight) Color(0x20152038) else Color(0x66000000),
            spotColor = if (isLight) Color(0x26152038) else Color(0x88000000),
            clip = false
        )
    } else Modifier

    val fillBrush = if (isGlass && containerColor == null) {
        if (isLight) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (elevated) 0.78f else 0.64f),
                    Color.White.copy(alpha = if (elevated) 0.56f else 0.44f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xFF282A33).copy(alpha = if (elevated) 0.66f else 0.52f),
                    Color(0xFF17181E).copy(alpha = if (elevated) 0.54f else 0.40f)
                )
            )
        }
    } else {
        Brush.linearGradient(listOf(bg, bg))
    }

    Box(
        modifier = modifier
            .then(shadowMod)
            .clip(cardShape)
            .background(fillBrush)
            .then(if (borderStroke != null) Modifier.border(borderStroke, cardShape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}
