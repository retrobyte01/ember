package app.nivra.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.ui.icons.NivraIcon
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.liquidGlassRimBrush
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
fun NivraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: NivraIconKind? = null,
    enabled: Boolean = true,
    containerColor: Color = Nivra.colors.primary,
    contentColor: Color = Nivra.colors.onPrimary
) {
    val spec = Nivra.spec
    val shape = RoundedCornerShape(spec.buttonRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(containerColor)
            .then(
                if (spec.useGlassBackdrop) {
                    Modifier.border(
                        BorderStroke(0.8.dp, liquidGlassRimBrush(isLight = spec.isLightAppearance, strong = true)),
                        shape
                    )
                } else Modifier
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            NivraIcon(kind = icon, tint = contentColor, size = 18.dp)
            Box(Modifier.size(10.dp))
        }
        Text(
            text = text,
            fontFamily = InterFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = contentColor
        )
    }
}

@Composable
fun NivraSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: NivraIconKind? = null,
    tint: Color = Nivra.colors.primary,
    outlined: Boolean = false
) {
    val spec = Nivra.spec
    val colors = spec.colors
    val shape = RoundedCornerShape(spec.buttonRadius)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .then(
                if (outlined) {
                    Modifier
                        .background(
                            if (spec.useGlassBackdrop) colors.surface else colors.surface
                        )
                        .border(
                            if (spec.useGlassBackdrop) BorderStroke(0.8.dp, liquidGlassRimBrush(spec.isLightAppearance))
                            else BorderStroke(1.dp, colors.border),
                            shape
                        )
                } else Modifier
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            NivraIcon(kind = icon, tint = tint, size = 18.dp)
            Box(Modifier.size(8.dp))
        }
        Text(
            text = text,
            fontFamily = InterFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = tint
        )
    }
}

@Composable
fun NivraFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDesc: String = "Add transaction or IOU"
) {
    val spec = Nivra.spec
    val colors = spec.colors
    val hazeState = Nivra.hazeState
    val shape = RoundedCornerShape(spec.fabRadius)

    if (spec.useGlassBackdrop) {
        val isLight = spec.isLightAppearance
        val tintColor = colors.primary.copy(alpha = if (isLight) 0.84f else 0.78f)
        Box(
            modifier = modifier
                .size(60.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = colors.primary.copy(alpha = 0.45f),
                    spotColor = colors.primary.copy(alpha = 0.55f),
                    clip = false
                )
                .clip(shape)
                .then(
                    if (hazeState != null) {
                        Modifier.hazeEffect(
                            state = hazeState,
                            style = HazeStyle(
                                backgroundColor = colors.background,
                                tint = HazeTint(tintColor),
                                blurRadius = 20.dp,
                                noiseFactor = 0.03f
                            )
                        )
                    } else Modifier
                )
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.primary.copy(alpha = 0.92f),
                            colors.primary.copy(alpha = 0.76f)
                        )
                    )
                )
                .border(
                    BorderStroke(1.dp, liquidGlassRimBrush(isLight = true, strong = true)),
                    shape
                )
                .semantics { contentDescription = contentDesc }
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            NivraIcon(
                kind = NivraIconKind.PLUS,
                tint = Color.White,
                size = 24.dp
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(58.dp)
                .clip(shape)
                .background(colors.primary)
                .semantics { contentDescription = contentDesc }
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            NivraIcon(
                kind = NivraIconKind.PLUS,
                tint = colors.onPrimary,
                size = 24.dp
            )
        }
    }
}
