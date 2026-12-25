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
    val shape = RoundedCornerShape(Nivra.spec.buttonRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(containerColor)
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
                if (outlined) Modifier
                    .background(colors.surface)
                    .border(BorderStroke(1.dp, colors.border), shape)
                else Modifier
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
    val shape = RoundedCornerShape(spec.fabRadius)
    Box(
        modifier = modifier
            .size(58.dp)
            .clip(shape)
            .background(colors.primary)
            .then(
                if (spec.useGlassBackdrop) Modifier.border(1.dp, Color.White.copy(alpha = 0.45f), shape)
                else Modifier
            )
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
